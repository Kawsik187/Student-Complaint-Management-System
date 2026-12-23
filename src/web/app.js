'use strict';
const $ = selector => document.querySelector(selector);
const page = $('#page'), modal = $('dialog'), params = new URLSearchParams(location.search);
const path = location.pathname, admin = path === '/admin-dashboard';
const esc = value => String(value ?? '').replaceAll('&','&amp;').replaceAll('<','&lt;')
  .replaceAll('>','&gt;').replaceAll('"','&quot;').replaceAll("'",'&#39;');
const label = value => value.charAt(0) + value.slice(1).replaceAll('_',' ').toLowerCase();
const options = (values,current) => values.map(v =>
  `<option value="${esc(v)}" ${v===current?'selected':''}>${esc(v.includes(' ') || v==='MBA' ? v : label(v))}</option>`).join('');
let config, records = [], visible = [];

function notice(text,error=false) {
  $('#notice').className = error ? 'error' : '';
  $('#notice').textContent = text;
}
async function request(api,data) {
  const res = await fetch('/api/'+api, {
    headers:{Accept:'application/json'},
    ...(data ? {method:'POST',body:new URLSearchParams(data)} : {})
  });
  if (res.redirected) {
    location.assign(res.url);
    return;
  }
  if (res.status===401) location.assign('/login');
  if (!res.headers.get('content-type')?.includes('application/json'))
    throw Error('The server is starting or unavailable. Please try again shortly.');
  const result = await res.json();
  if (!res.ok) throw Error(result.error || 'Please retry');
  if (result.redirect) {
    location.assign(result.redirect);
    return;
  }
  return result;
}
function form(action,fields,submit,cancel='') {
  return `<form action="/api/${action}" method="post">${fields}<p role="alert"></p>
    <button class="primary">${submit}</button>${cancel}</form>`;
}
document.addEventListener('submit',async event => {
  event.preventDefault();
  const target = event.target, button = target.querySelector('.primary');
  if (button.disabled) return;
  const data = new FormData(target);
  button.disabled = true;
  try {
    const result = await request(target.action.split('/').pop(),data);
    if (result?.success) {
      modal.close();
      await refresh();
      notice('Changes saved for '+data.get('complaintId'));
    }
  } catch (error) {
    target.querySelector('[role=alert]').textContent = error.message;
  } finally { button.disabled = false; }
});
function signIn() {
  page.innerHTML = `<div class="auth">${$('#intro').innerHTML}<section class="box">
    <h2>Sign in</h2><p>Use your student or administrator ID.</p>${form('login',`
    <label>Account ID<input name="studentId" autocomplete="username" required></label>
    <label>Password<input name="password" type="password" autocomplete="current-password" required></label>`,'Sign in')}
    <p>New student? <a href="/register">Create an account</a></p></section></div>`;
  if (params.has('error')) notice('Check your ID and password, then try again.',true);
  if (params.has('registered')) notice('Account created. Sign in with your student ID.');
}
function register() {
  page.innerHTML = `<section class="box narrow"><h2>Create a student account</h2>
    ${form('register',`
      <label>Student ID<input name="studentId" maxlength="64" required autocomplete="username"></label>
      <label>Full name<input name="name" required autocomplete="name"></label>
      <label>Email<input type="email" name="email" required autocomplete="email"></label>
      <label>Department<select name="department" required><option value="">Choose a department</option>${options(config.departments)}</select></label>
      <label>Phone number<input type="tel" name="contactNumber" required autocomplete="tel"></label>
      <label>Password · 6 characters minimum<input name="password" type="password" minlength="6" required autocomplete="new-password"></label>`,
      'Create account','<a href="/login">Back to sign in</a>')}</section>`;
}
function submitPage() {
  page.innerHTML = `<section class="box narrow"><h2>New complaint</h2>
    <p>Describe the issue and where it happened.</p>${form('submit-complaint',`
      <label>Title<input name="title" required maxlength="150"></label>
      <label>Category<select name="category">${options(config.categories)}</select></label>
      <label>Priority<select name="priority"></select></label>
      <small>Some categories have a minimum priority. You can raise it if needed.</small>
      <label>Description<textarea rows="6" name="description" maxlength="5000" required></textarea></label>`,
      'Submit complaint','<a href="/student-dashboard">Cancel</a>')}</section>`;
  const category = $('[name=category]');
  category.onchange = () => {
    const min = config.priorities[category.selectedIndex];
    $('[name=priority]').innerHTML = ['High','Medium','Low'].slice(0,min)
      .map((v,i)=>`<option value="${i+1}" ${i+1===min?'selected':''}>${v}</option>`).join('');
  };
  category.onchange();
}
function show(title,content) {
  $('dialog section').innerHTML = `<h2 id="dialogTitle">${esc(title)}</h2>${content}`;
  $('dialog > p').textContent = '';
  modal.showModal();
}
$('.close').onclick = () => modal.close();
const entry = text => '<div class="entry">'+esc(text)+'</div>';
async function directory() {
  const users = await request(admin?'all-students':'profile');
  show(admin?'Student directory':'My profile',users.map(s =>
    entry([s.name+' · '+s.studentId,s.department,s.email,s.contactNumber].join('\n'))).join('') || 'No students registered');
}
async function refresh() {
  records = await request(admin?'all-complaints':'my-complaints');
  records.sort((a,b) => b.date.localeCompare(a.date) || b.id.localeCompare(a.id,undefined,{numeric:true}));
  const done = records.filter(c=>['RESOLVED','CLOSED'].includes(c.status)).length;
  const active = records.filter(c=>['IN_PROGRESS','UNDER_REVIEW'].includes(c.status)).length;
  const counts = [records.length-active-done, active, done];
  $('#stats').innerHTML = ['Awaiting review','In progress or review','Resolved or closed'].map((v,i)=>
    `<span><strong>${counts[i]}</strong>${v}</span>`).join('') + '<div class="bar">'+counts.map((n,i)=>
      n ? `<i style="flex:${n};background:${['#557599','#cf9033','#60834a'][i]}"></i>` : '').join('')+'</div>';
  filter();
}
function filter() {
  const q = $('#search').value.trim().toLowerCase();
  visible = records.filter(c => [c.id,c.title,c.description,c.studentName,c.studentId,c.assignedDepartment,c.feedback]
    .join(' ').toLowerCase().includes(q) && ['status','category','priority'].every(k=>!$('#'+k).value || $('#'+k).value===c[k]));
  $('#count').textContent = visible.length+' of '+records.length+' complaints';
  $('#export').disabled = !visible.length;
  $('#list').innerHTML = visible.map((c,i)=>`
    <details><summary><span class="meta">${esc(c.id)}</span>
    <span class="subject"><b>${esc(c.title)}</b><small>${admin?esc(c.studentName)+' · ':''}${esc(label(c.category))} · ${esc(c.date)}</small></span>
    <span class="priority meta ${esc(c.priority)}">${esc(label(c.priority))} priority</span>
    <span class="badge ${esc(c.status)}">${esc(label(c.status))}</span></summary>
    <div class="body"><p>${esc(c.description)}</p><p>Assigned to ${esc(label(c.assignedDepartment))}</p>
    ${admin?`<p>${esc([c.studentId,c.studentDepartment,c.studentEmail,c.studentContact].join(' · '))}</p>`:''}
    ${c.resolved?'<p>Resolved '+esc(c.resolved)+'</p>':''}
    ${c.feedback?'<h3>Department response</h3><p>'+esc(c.feedback)+'</p>':''}
    ${admin?`<div class="actions"><button class="primary" data-edit="${i}">Update status</button><button class="danger" data-remove="${i}">Delete</button></div>`:''}
    </div></details>`).join('') || entry(records.length?'No matches. Try clearing your filters.':'No complaints yet.');
}
function edit(c) {
  show('Update '+c.id,form('update-status',`<input type="hidden" name="complaintId" value="${esc(c.id)}">
    <label>Status<select name="status">${options(config.statuses,c.status)}</select></label>
    <label>Response to student<textarea rows="5" name="feedback">${esc(c.feedback)}</textarea></label>`,'Save changes'));
}
function remove(c) {
  show('Delete '+c.id+'?',form('delete-complaint',`<input type="hidden" name="complaintId" value="${esc(c.id)}">
    <p>This permanently deletes “${esc(c.title)}” and notifies the student.</p>`,'Delete complaint'));
}
function exportCsv() {
  const keys = ['id','studentId','studentName','title','description','category','priority','status','assignedDepartment','date','resolved','feedback'];
  const cell = value => '"'+String(value??'').replace(/^(?=[=+@\-\t\r])/,"'").replaceAll('"','""')+'"';
  const csv = [keys.join(','),...visible.map(c=>keys.map(k=>cell(c[k])).join(','))].join('\r\n');
  const a = document.createElement('a');
  a.href = URL.createObjectURL(new Blob(['\uFEFF',csv],{type:'text/csv;charset=utf-8'}));
  a.download = 'complaints.csv';
  a.click();
  setTimeout(()=>URL.revokeObjectURL(a.href),1000);
}
async function dashboard() {
  $('#nav').innerHTML = '<button id="profile">'+(admin?'Students':'My profile')+'</button>'+
    (admin?'':'<button id="updates">Notifications</button>')+'<button id="logout">Sign out</button>';
  page.innerHTML = `<div class="line"><h1>${admin?'Complaint queue':'My complaints'}</h1>
    <div class="actions"><button id="refresh">Refresh</button><button id="export">Export CSV</button>
    ${admin?'':'<a class="button primary" href="/submit-complaint">New complaint</a>'}</div></div>
    <div class="stats" id="stats"></div>
    <div class="filters"><input id="search" type="search" placeholder="Search complaints" aria-label="Search complaints">
    ${[['status',config.statuses],['category',config.categories],['priority',['HIGH','MEDIUM','LOW']]].map(([key,values],i)=>
      `<select id="${key}" aria-label="${key}"><option value="">All ${['statuses','categories','priorities'][i]}</option>${options(values)}</select>`).join('')}
    <button id="clear">Clear</button></div>
    <p id="count" aria-live="polite"></p><div class="list" id="list"></div>`;
  $('#logout').onclick = () => request('logout',{});
  $('#profile').onclick = directory;
  if (!admin) $('#updates').onclick = async () => show('Notifications',(await request('notifications')).map(entry).join('') || 'No notifications yet');
  $('.filters').oninput = filter;
  $('#clear').onclick = () => {
    document.querySelectorAll('.filters input,.filters select').forEach(el=>el.value='');
    filter();
  };
  $('#refresh').onclick = async () => { await refresh(); notice('Complaints refreshed'); };
  $('#export').onclick = exportCsv;
  $('#list').onclick = event => {
    const {edit:index,remove:del} = event.target.dataset;
    if (index!==undefined) edit(visible[index]);
    if (del!==undefined) remove(visible[del]);
  };
  if (params.has('submitted')) notice('Complaint '+params.get('submitted')+' submitted');
  await refresh();
}
window.addEventListener('unhandledrejection',event => notice(event.reason.message,true));
window.addEventListener('pageshow',event=>{ if(event.persisted) location.reload(); });
async function init() {
  config = await request('options');
  const dashboardPath = config.role==='admin' ? '/admin-dashboard' : '/student-dashboard';
  const protectedPage = path.endsWith('-dashboard') || path==='/submit-complaint';
  if (!config.role && protectedPage) return location.replace('/login');
  if (config.role && path!==dashboardPath && !(path==='/submit-complaint' && config.role==='student'))
    return location.replace(dashboardPath);
  if (path==='/register') register();
  else if (path==='/submit-complaint') submitPage();
  else if (path.endsWith('-dashboard')) await dashboard();
  else signIn();
  document.title = $('h1,h2').textContent+' · Campus desk';
}
init().catch(error => {
  page.textContent = '';
  notice(error.message,true);
  const retry = document.createElement('button');
  retry.textContent = 'Retry';
  retry.onclick = () => location.reload();
  page.append(retry);
});
