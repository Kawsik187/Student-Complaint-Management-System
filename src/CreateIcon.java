import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class CreateIcon {
    public static void main(String[] args) {
        try {
            // Create icon image
            BufferedImage icon = new BufferedImage(256, 256, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2d = icon.createGraphics();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            
            // Draw circular gradient background
            GradientPaint gp = new GradientPaint(0, 0, new Color(52, 152, 219), 256, 256, new Color(155, 89, 182));
            g2d.setPaint(gp);
            g2d.fillOval(16, 16, 224, 224);
            
            // Add outer ring for depth
            g2d.setColor(new Color(255, 255, 255, 150));
            g2d.setStroke(new BasicStroke(8));
            g2d.drawOval(16, 16, 224, 224);
            
            // Draw shield shape for "protection/complaint resolution"
            g2d.setColor(Color.WHITE);
            int[] xPoints = {128, 88, 88, 128, 168, 168};
            int[] yPoints = {60, 80, 160, 190, 160, 80};
            g2d.fillPolygon(xPoints, yPoints, 6);
            
            // Draw checkmark inside shield
            g2d.setColor(new Color(46, 204, 113));
            g2d.setStroke(new BasicStroke(12, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2d.drawLine(104, 120, 120, 140);
            g2d.drawLine(120, 140, 152, 100);
            
            g2d.dispose();
            
            // Save as PNG
            ImageIO.write(icon, "png", new File("../app-icon.png"));
            System.out.println("✅ Icon created: app-icon.png");
            
        } catch (Exception e) {
            System.err.println("❌ Error creating icon: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
