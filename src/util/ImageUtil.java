package util;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;

/**
 * Product pictures live in the "images" folder next to the project.
 * The database stores only the file name (for example product_1731580000000.jpg).
 */
public class ImageUtil {

    private static final File FOLDER = new File("images");
    private static final Map<String, ImageIcon> CACHE = new HashMap<>();

    private ImageUtil() { }

    /** Copies a picture into the images folder and returns the stored file name. */
    public static String saveImage(File source) throws IOException {
        String name = source.getName().toLowerCase();
        if (!(name.endsWith(".png") || name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".gif"))) {
            throw new IllegalArgumentException("Choose a PNG, JPG or GIF image.");
        }
        if (ImageIO.read(source) == null) {
            throw new IllegalArgumentException("This file is not a valid image.");
        }
        FOLDER.mkdirs();
        String stored = "product_" + System.currentTimeMillis() + name.substring(name.lastIndexOf('.'));
        Files.copy(source.toPath(), new File(FOLDER, stored).toPath(), StandardCopyOption.REPLACE_EXISTING);
        return stored;
    }

    /** Returns a square icon of the given size. Shows a "No image" box if there is no picture. */
    public static ImageIcon loadIcon(String fileName, int size) {
        String key = (fileName == null ? "" : fileName) + "@" + size;
        ImageIcon cached = CACHE.get(key);
        if (cached != null) return cached;

        BufferedImage picture = null;
        if (fileName != null && !fileName.isEmpty()) {
            try {
                picture = ImageIO.read(new File(FOLDER, fileName));
            } catch (Exception ignored) { }
        }

        BufferedImage canvas = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = canvas.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        if (picture == null) {
            g.setColor(new Color(235, 230, 225));
            g.fillRect(0, 0, size, size);
            g.setColor(Color.GRAY);
            g.drawRect(0, 0, size - 1, size - 1);
            String text = "No image";
            FontMetrics fm = g.getFontMetrics();
            g.drawString(text, (size - fm.stringWidth(text)) / 2, size / 2 + fm.getAscent() / 2 - 2);
        } else {
            double scale = Math.min((double) size / picture.getWidth(), (double) size / picture.getHeight());
            int w = Math.max(1, (int) (picture.getWidth() * scale));
            int h = Math.max(1, (int) (picture.getHeight() * scale));
            g.drawImage(picture, (size - w) / 2, (size - h) / 2, w, h, null);   // keeps the picture's shape
        }
        g.dispose();

        ImageIcon icon = new ImageIcon(canvas);
        CACHE.put(key, icon);
        return icon;
    }
}
