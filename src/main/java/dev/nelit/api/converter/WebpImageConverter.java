package dev.nelit.api.converter;

import com.luciad.imageio.webp.WebPWriteParam;
import dev.nelit.api.exception.photo.PhotoInvalidException;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.stereotype.Component;

import javax.imageio.*;
import javax.imageio.stream.ImageInputStream;
import javax.imageio.stream.ImageOutputStream;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Iterator;
import java.util.Set;
import java.util.concurrent.Semaphore;

@Component
public class WebpImageConverter implements ImageConverter {

    private static final long MAX_PIXELS = 40_000_000L;
    private static final int MAX_SIDE = 2560;
    private static final float QUALITY = 0.8f;
    private static final Set<String> FORMATS = Set.of("jpeg", "png", "webp", "gif", "bmp");

    private final Semaphore slots = new Semaphore(2);

    static {
        ImageIO.setUseCache(false);
    }

    @Override
    public ConvertedImage convert(byte[] source) {
        slots.acquireUninterruptibly();
        try {
            int[] size = readSize(source);
            BufferedImage image = Thumbnails.of(new ByteArrayInputStream(source))
                .scale(scaleFor(size[0], size[1]))
                .asBufferedImage();
            return new ConvertedImage(encode(normalize(image)), "image/webp", "webp");
        } catch (IOException | RuntimeException e) {
            throw new PhotoInvalidException();
        } finally {
            slots.release();
        }
    }

    private int[] readSize(byte[] source) throws IOException {
        try (ImageInputStream stream = ImageIO.createImageInputStream(new ByteArrayInputStream(source))) {
            if (stream == null) {
                throw new PhotoInvalidException();
            }
            Iterator<ImageReader> readers = ImageIO.getImageReaders(stream);
            if (!readers.hasNext()) {
                throw new PhotoInvalidException();
            }
            ImageReader reader = readers.next();
            try {
                if (!FORMATS.contains(reader.getFormatName().toLowerCase())) {
                    throw new PhotoInvalidException();
                }
                reader.setInput(stream, true, true);
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                if ((long) width * height > MAX_PIXELS) {
                    throw new PhotoInvalidException();
                }
                return new int[]{width, height};
            } finally {
                reader.dispose();
            }
        }
    }

    private double scaleFor(int width, int height) {
        int side = Math.max(width, height);
        return side > MAX_SIDE ? (double) MAX_SIDE / side : 1.0;
    }

    private BufferedImage normalize(BufferedImage image) {
        int type = image.getColorModel().hasAlpha() ? BufferedImage.TYPE_INT_ARGB : BufferedImage.TYPE_INT_RGB;
        if (image.getType() == type) {
            return image;
        }
        BufferedImage copy = new BufferedImage(image.getWidth(), image.getHeight(), type);
        Graphics2D g = copy.createGraphics();
        g.drawImage(image, 0, 0, null);
        g.dispose();
        return copy;
    }

    private byte[] encode(BufferedImage image) throws IOException {
        ImageWriter writer = ImageIO.getImageWritersByMIMEType("image/webp").next();
        try (ByteArrayOutputStream out = new ByteArrayOutputStream();
             ImageOutputStream stream = ImageIO.createImageOutputStream(out)) {
            WebPWriteParam param = new WebPWriteParam(writer.getLocale());
            param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
            param.setCompressionType(param.getCompressionTypes()[WebPWriteParam.LOSSY_COMPRESSION]);
            param.setCompressionQuality(QUALITY);
            writer.setOutput(stream);
            writer.write(null, new IIOImage(image, null, null), param);
            stream.flush();
            return out.toByteArray();
        } finally {
            writer.dispose();
        }
    }
}
