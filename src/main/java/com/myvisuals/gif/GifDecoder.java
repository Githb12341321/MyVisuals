package com.myvisuals.gif;

import net.minecraft.client.texture.NativeImage;
import net.minecraft.util.Identifier;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.metadata.IIOMetadata;
import javax.imageio.stream.ImageInputStream;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.util.Iterator;

/**
 * Декодер GIF-файлов на базе стандартного javax.imageio без сторонних библиотек.
 * Извлекает кадры, задержки (delayTime), прозрачность и преобразует в NativeImage.
 */
public class GifDecoder {

    public static GifAnimation decode(File file) {
        if (file == null || !file.exists() || !file.isFile()) return null;
        try (ImageInputStream stream = ImageIO.createImageInputStream(file)) {
            String rawName = file.getName();
            String id = sanitizeId(rawName.contains(".") ? rawName.substring(0, rawName.lastIndexOf('.')) : rawName);
            String name = formatDisplayName(rawName);
            return decode(stream, id, name, file);
        } catch (Throwable t) {
            t.printStackTrace();
            return null;
        }
    }

    public static GifAnimation decode(InputStream is, String id, String displayName) {
        if (is == null) return null;
        try (ImageInputStream stream = ImageIO.createImageInputStream(is)) {
            return decode(stream, sanitizeId(id), displayName, null);
        } catch (Throwable t) {
            t.printStackTrace();
            return null;
        }
    }

    private static GifAnimation decode(ImageInputStream stream, String id, String name, File sourceFile) {
        try {
            Iterator<ImageReader> readers = ImageIO.getImageReadersByFormatName("gif");
            if (!readers.hasNext()) return null;
            ImageReader reader = readers.next();
            reader.setInput(stream, false);

            int numFrames = reader.getNumImages(true);
            if (numFrames <= 0) return null;

            int gifWidth = Math.max(16, reader.getWidth(0));
            int gifHeight = Math.max(16, reader.getHeight(0));

            GifAnimation animation = new GifAnimation(id, name, sourceFile);

            BufferedImage master = new BufferedImage(gifWidth, gifHeight, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2d = master.createGraphics();

            for (int i = 0; i < numFrames; i++) {
                BufferedImage frameImg = reader.read(i);
                int delay = 100;

                try {
                    IIOMetadata metadata = reader.getImageMetadata(i);
                    String metaFormat = metadata.getNativeMetadataFormatName();
                    Node tree = metadata.getAsTree(metaFormat);
                    delay = extractDelay(tree);
                } catch (Throwable ignored) {
                }

                g2d.drawImage(frameImg, 0, 0, null);

                NativeImage nativeImage = new NativeImage(gifWidth, gifHeight, false);
                for (int y = 0; y < gifHeight; y++) {
                    for (int x = 0; x < gifWidth; x++) {
                        nativeImage.setColorArgb(x, y, master.getRGB(x, y));
                    }
                }

                Identifier frameId = Identifier.of("myvisuals", "gif_" + id.toLowerCase() + "_" + i);
                animation.addFrame(new GifFrame(frameId, nativeImage, delay, gifWidth, gifHeight));
            }

            g2d.dispose();
            reader.dispose();
            return animation;
        } catch (Throwable t) {
            t.printStackTrace();
            return null;
        }
    }

    private static int extractDelay(Node tree) {
        if (tree == null) return 100;
        NodeList children = tree.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (child.getNodeName().equalsIgnoreCase("GraphicControlExtension")) {
                NamedNodeMap attr = child.getAttributes();
                if (attr != null) {
                    Node delayNode = attr.getNamedItem("delayTime");
                    if (delayNode != null) {
                        try {
                            int d = Integer.parseInt(delayNode.getNodeValue()) * 10;
                            return d > 0 ? d : 100;
                        } catch (Exception ignored) {
                        }
                    }
                }
            }
            int d = extractDelay(child);
            if (d != 100) return d;
        }
        return 100;
    }

    public static String sanitizeId(String name) {
        String s = name.toLowerCase().replaceAll("[^a-z0-9_.-]", "_").replaceAll("_+", "_");
        if (s.isEmpty()) s = "custom";
        return s;
    }

    public static String formatDisplayName(String filename) {
        String clean = filename;
        int dot = clean.lastIndexOf('.');
        if (dot > 0) clean = clean.substring(0, dot);
        clean = clean.replace('_', ' ').replace('-', ' ').trim();
        if (clean.isEmpty()) return "Без названия";
        return Character.toUpperCase(clean.charAt(0)) + (clean.length() > 1 ? clean.substring(1) : "");
    }
}
