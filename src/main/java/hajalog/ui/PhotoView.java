package hajalog.ui;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** 사진 미리보기. 틀에 꽉 차게 가운데를 잘라 보여 주고, 읽을 수 없으면 안내 글자를 보여 준다. */
public class PhotoView extends JComponent {

    private BufferedImage image;
    private String placeholder = "사진 없음";

    public PhotoView(int width, int height) {
        Dimension d = new Dimension(width, height);
        setPreferredSize(d);
        setMinimumSize(d);
        setMaximumSize(d);
    }

    public void show(Path file) {
        image = null;
        placeholder = "사진 없음";
        if (file != null && Files.exists(file)) {
            try {
                image = ImageIO.read(file.toFile());
            } catch (IOException ignored) {
                // 아래에서 안내 글자로 대신한다
            }
            if (image == null) placeholder = "미리보기 없음";
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        int w = getWidth(), h = getHeight();
        Shape clip = new java.awt.geom.RoundRectangle2D.Float(0, 0, w, h, 10, 10);
        g2.setClip(clip);
        if (image != null) {
            double scale = Math.max((double) w / image.getWidth(), (double) h / image.getHeight());
            int iw = (int) (image.getWidth() * scale), ih = (int) (image.getHeight() * scale);
            g2.drawImage(image, (w - iw) / 2, (h - ih) / 2, iw, ih, null);
        } else {
            g2.setColor(new Color(0xEFEAE2));
            g2.fillRect(0, 0, w, h);
            g2.setColor(Theme.MUTE);
            g2.setFont(Theme.font(Font.PLAIN, 12));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(placeholder, (w - fm.stringWidth(placeholder)) / 2, (h + fm.getAscent() - fm.getDescent()) / 2);
        }
        g2.setClip(null);
        g2.setColor(Theme.LINE);
        g2.drawRoundRect(0, 0, w - 1, h - 1, 10, 10);
        g2.dispose();
    }
}
