package com.comicapp.comicapp.util;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Base64;
import java.util.Locale;

/**
 * Utilitas untuk menyimpan gambar cover komik sebagai base64 di database
 * dan menampilkannya kembali di web (data URI) maupun Swing (ImageIcon).
 */
public final class ImageUtil {

    private ImageUtil() {
    }

    /**
     * Mengubah byte gambar menjadi data URI base64 yang siap disimpan di kolom TEXT.
     */
    public static String toDataUri(byte[] data, String contentType) {
        return "data:" + contentType + ";base64," + Base64.getEncoder().encodeToString(data);
    }

    /**
     * Membaca file gambar lokal menjadi data URI base64 (dipakai aplikasi Swing).
     */
    public static String readAsDataUri(File file) throws IOException {
        String contentType = contentTypeFor(file);
        if (contentType == null) {
            throw new IOException("Format gambar harus JPG, JPEG, PNG, atau GIF.");
        }
        return toDataUri(Files.readAllBytes(file.toPath()), contentType);
    }

    /**
     * Menentukan MIME type gambar dari ekstensi file.
     */
    public static String contentTypeFor(File file) {
        String name = file.getName().toLowerCase(Locale.ROOT);
        if (name.endsWith(".jpg") || name.endsWith(".jpeg")) {
            return "image/jpeg";
        }
        if (name.endsWith(".png")) {
            return "image/png";
        }
        if (name.endsWith(".gif")) {
            return "image/gif";
        }
        return null;
    }

    /**
     * Mendekode data URI base64 menjadi BufferedImage, atau null bila tidak valid.
     */
    public static BufferedImage decode(String dataUri) {
        if (dataUri == null || dataUri.isBlank()) {
            return null;
        }
        try {
            String base64 = dataUri;
            int comma = dataUri.indexOf(',');
            if (dataUri.startsWith("data:") && comma >= 0) {
                base64 = dataUri.substring(comma + 1);
            }
            byte[] bytes = Base64.getDecoder().decode(base64);
            return ImageIO.read(new ByteArrayInputStream(bytes));
        } catch (RuntimeException | IOException ex) {
            return null;
        }
    }

    /**
     * Membuat ImageIcon yang diskalakan proporsional tanpa melebihi batas kotak.
     */
    public static ImageIcon toIcon(String dataUri, int maxWidth, int maxHeight) {
        BufferedImage image = decode(dataUri);
        if (image == null) {
            return null;
        }
        double ratio = Math.min(1.0,
                Math.min((double) maxWidth / image.getWidth(), (double) maxHeight / image.getHeight()));
        int width = Math.max(1, (int) Math.round(image.getWidth() * ratio));
        int height = Math.max(1, (int) Math.round(image.getHeight() * ratio));

        BufferedImage scaled = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = scaled.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(image, 0, 0, width, height, null);
        g.dispose();
        return new ImageIcon(scaled);
    }
}
