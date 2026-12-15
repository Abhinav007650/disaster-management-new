package com.disastermanagement;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.net.URL;

/**
 * Reusable panel that paints a background image with configurable opacity.
 */
public class BackgroundPanel extends JPanel {

    private Image bgImage;
    private final int overlayAlpha; // 102 gives 60% image visibility (255 - 102 = 153 -> 153/255 = 60%)

    public BackgroundPanel(String resourcePath, int overlayAlpha) {
        super();
        this.overlayAlpha = overlayAlpha;
        try {
            URL imgUrl = getClass().getResource(resourcePath);
            if (imgUrl != null) {
                this.bgImage = new ImageIcon(imgUrl).getImage();
            } else {
                File file = new File("src/main/resources" + resourcePath);
                if (file.exists()) {
                    this.bgImage = new ImageIcon(file.getAbsolutePath()).getImage();
                }
            }
        } catch (Exception ignored) {}
    }

    public BackgroundPanel(LayoutManager layout, String resourcePath, int overlayAlpha) {
        super(layout);
        this.overlayAlpha = overlayAlpha;
        try {
            URL imgUrl = getClass().getResource(resourcePath);
            if (imgUrl != null) {
                this.bgImage = new ImageIcon(imgUrl).getImage();
            } else {
                File file = new File("src/main/resources" + resourcePath);
                if (file.exists()) {
                    this.bgImage = new ImageIcon(file.getAbsolutePath()).getImage();
                }
            }
        } catch (Exception ignored) {}
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (bgImage != null) {
            Graphics2D g2d = (Graphics2D) g.create();
            // Render background image
            g2d.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
            // Apply overlay tint
            if (overlayAlpha > 0) {
                g2d.setColor(new Color(255, 255, 255, overlayAlpha));
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
            g2d.dispose();
        }
    }
}
