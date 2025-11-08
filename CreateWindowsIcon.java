import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import javax.imageio.ImageIO;

public class CreateWindowsIcon {
    public static void main(String[] args) {
        try {
            // Create a high-quality shield icon for Windows
            int[] sizes = {16, 32, 48, 64, 128, 256};
            
            for (int size : sizes) {
                BufferedImage icon = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g2d = icon.createGraphics();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                
                // Draw circular gradient background
                GradientPaint gp = new GradientPaint(0, 0, new Color(52, 152, 219), 
                                                      size, size, new Color(155, 89, 182));
                g2d.setPaint(gp);
                g2d.fillOval(size/16, size/16, size - size/8, size - size/8);
                
                // Draw shield shape
                g2d.setColor(Color.WHITE);
                int[] xPoints = {
                    size/2, 
                    size/2 - size/5, 
                    size/2 - size/5, 
                    size/2, 
                    size/2 + size/5, 
                    size/2 + size/5
                };
                int[] yPoints = {
                    size/4, 
                    size/3, 
                    size*2/3, 
                    size*3/4, 
                    size*2/3, 
                    size/3
                };
                g2d.fillPolygon(xPoints, yPoints, 6);
                
                // Draw checkmark
                g2d.setColor(new Color(46, 204, 113));
                g2d.setStroke(new BasicStroke(Math.max(size/25, 2), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2d.drawLine(size/2 - size/12, size/2, size/2 - size/40, size/2 + size/12);
                g2d.drawLine(size/2 - size/40, size/2 + size/12, size/2 + size/8, size/2 - size/12);
                
                g2d.dispose();
                
                // Save as PNG
                File outputFile = new File("app-icon-" + size + ".png");
                ImageIO.write(icon, "PNG", outputFile);
                System.out.println("✅ Created: app-icon-" + size + ".png");
            }
            
            System.out.println("\n✅ All icon sizes created successfully!");
            System.out.println("📝 Note: To create .ico file, use online converter or ImageMagick");
            System.out.println("   Command: convert app-icon-*.png app-icon.ico");
            
        } catch (Exception e) {
            System.err.println("❌ Error creating icons: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
