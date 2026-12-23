// Vercel project root is src/web. Only the three browser assets are published.
const origin = new URL(process.env.RENDER_ORIGIN || '');
if (origin.protocol !== 'https:' || !origin.hostname.endsWith('.onrender.com') ||
    origin.username || origin.password || origin.port || origin.pathname !== '/' ||
    origin.search || origin.hash) {
  throw new Error('RENDER_ORIGIN must be the HTTPS origin of your Render web service');
}

const rewrites = [
  { source: '/api/:path*', destination: origin.origin + '/api/:path*' },
  ...['login', 'register', 'student-dashboard', 'admin-dashboard', 'submit-complaint']
    .map(page => ({ source: '/' + page, destination: '/index.html' }))
];

export const config = {
  framework: null,
  buildCommand: 'mkdir -p dist && cp index.html app.css app.js dist/',
  outputDirectory: 'dist',
  rewrites
};
