package tracer;

import bitmap.Bitmap;
import bitmap.BitmapVariant;
import domain.Color;
import domain.Scene;
import exceptions.InvalidPixelException;
import exceptions.PpmToJpgConversionException;
import org.slf4j.LoggerFactory;
import org.slf4j.Logger;
import utils.XmlParser;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Observable;
import java.util.Observer;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

public class TracerGUIObserver implements Observer {

    private final Logger logger = LoggerFactory.getLogger(TracerGUIObserver.class);

    TracerParam param;

    private final Bitmap bitmap = new Bitmap();

    @Override
    public void update(Observable obj, Object arg) {
        if (arg instanceof TracerParam) {

            param = (TracerParam) arg;

            logger.info("The scene file is {} ", param.getSceneFile());

            final XmlParser parser = new XmlParser();

            // Build the bitmap
            bitmap
                    .withWidth(param.getWidth())
                    .withHeight(param.getHeight())
                    .withPixels(new Color[param.getWidth()][param.getHeight()]);

            final Scene scene = parser.parseXmlFile(param.getSceneFile());

            // Build rest of the camera
            scene.getCamera()
                    .withHeight(param.getHeight())
                    .withWidth(param.getWidth())
                    .withZoom(param.getZoom())
                    .withXpix(param.getXpix())
                    .withYpix(param.getYpix());

            // RayTracer(renderShadow, renderReflection): pass the flags
            // in that order. The old call passed (diffuse, shadows),
            // so the diffuse toggle drove shadow lighting and the
            // shadow toggle drove reflection.
            final RayTracer rayTracer = new RayTracer(param.getRenderShadows(), param.getRenderReflection());

            // Single thread tracer
            if (param.getNoOfThreads() == 1){
                try {
                    rayTracer.rayTraceScene(scene, bitmap, param.getDepth(), param.getEnableTimer(),
                            0, bitmap.getHeight());
                } catch (InvalidPixelException e) {
                    e.printStackTrace();
                }
            }

            // Multiple threads tracer. The threads share a row
            // counter and each grabs the next unrendered row, so
            // the work balances itself even when some rows are
            // much more expensive than others. Start every thread
            // before joining any of them, otherwise they run one
            // after another instead of in parallel.
            else {
                final AtomicInteger nextRow = new AtomicInteger(0);
                final List<TracerThread> threads = new ArrayList<>();
                for (int threadNumber = 1; threadNumber <= param.getNoOfThreads(); threadNumber++) {
                    threads.add(new TracerThread(threadNumber, rayTracer, scene, bitmap,
                            param.getDepth(), nextRow));
                }
                final double startTime = System.currentTimeMillis();
                threads.forEach(TracerThread::start);
                for (final TracerThread thread : threads) {
                    try {
                        thread.join();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        e.printStackTrace();
                    }
                }
                if (param.getEnableTimer()) {
                    logger.info("Trace time: {} ms ({} threads)",
                            System.currentTimeMillis() - startTime, param.getNoOfThreads());
                }
            }
        }
        bitmap.writeBitmapToFile(BitmapVariant.PPM_ASCII, param.getOutputFile());
        convertPPMToJPG();
    }

    private void convertPPMToJPG() {
        BufferedImage image;
        File outfile;
        try {
            image = new BufferedImage(bitmap.getWidth(), bitmap.getHeight(), BufferedImage.TYPE_INT_RGB);

            IntStream.range(0, bitmap.getWidth()).forEach(i ->
                    IntStream.range(0, bitmap.getHeight()).forEach(j -> {
                        Color color = bitmap.readPixel(i, j);
                        int rgb = makeRgb(color.getRed(), color.getGreen(), color.getBlue());
                        image.setRGB(i, j, rgb);
                    }));

            outfile = new File("output.jpeg");

            ImageOutputStream imageOutputStream = ImageIO.createImageOutputStream(outfile);
            Iterator<ImageWriter> iterator = ImageIO.getImageWritersByFormatName("jpeg");
            ImageWriter writer = iterator.next();
            ImageWriteParam imageWriteParam = writer.getDefaultWriteParam();
            imageWriteParam.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
            imageWriteParam.setCompressionQuality(0.95f);
            writer.setOutput(imageOutputStream);
            writer.write(null, new IIOImage(image,null,null), imageWriteParam);
            writer.dispose();
        } catch (IOException e) {
            logger.error("Error converting PPM to JPG!");
            throw new PpmToJpgConversionException(e.getMessage());
        }
    }

    private static int makeRgb( final int red, final int green, final int blue ) {
        return 0xff000000 | ( red << 16 ) | ( green << 8 ) | blue;
    }
}
