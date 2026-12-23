import javax.swing.*;
import java.awt.*;

public class GrievanceHybridLauncher {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GrievanceRedressalApp.theme();
            JPanel panel = new JPanel(new GridLayout(0,1,0,12));
            panel.setBorder(BorderFactory.createEmptyBorder(20,24,20,24));
            JLabel header = new JLabel("Campus desk");
            header.setFont(new Font("Segoe UI",Font.BOLD,24));
            header.setForeground(new Color(0x405D30));
            panel.add(header);
            panel.add(new JLabel("Choose how to open the complaint system"));
            JDialog dialog = new JDialog((Frame)null,"Campus desk",true);
            String[] choices = {"Desktop app","Web portal","Desktop and web"};
            for (String choice : choices) {
                JButton button = new JButton(choice);
                button.addActionListener(event -> {
                    dialog.dispose();
                    if (!choice.equals(choices[0])) {
                        try {
                            GrievanceWebServer.startWebServer();
                        } catch (Exception ex) {
                            JOptionPane.showMessageDialog(null,ex.getMessage(),"Web server unavailable",JOptionPane.ERROR_MESSAGE);
                            if (choice.equals(choices[2])) GrievanceRedressalApp.main(args);
                            return;
                        }
                    }
                    if (!choice.equals(choices[1])) GrievanceRedressalApp.main(args);
                    else {
                        JOptionPane.showMessageDialog(null,"Open http://localhost:8080 in your browser.\nClose this dialog to stop the web server.",
                                "Campus desk",JOptionPane.PLAIN_MESSAGE);
                        GrievanceWebServer.stopWebServer();
                    }
                });
                panel.add(button);
            }
            dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
            dialog.setContentPane(panel);
            dialog.pack();
            dialog.setLocationRelativeTo(null);
            dialog.setVisible(true);
        });
    }
}
