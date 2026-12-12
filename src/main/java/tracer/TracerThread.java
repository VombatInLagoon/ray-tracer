package tracer;

import bitmap.Bitmap;
import domain.Scene;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * this class is implementing runnable interface to enable multi-threading.
 * @author majid
 *
 * Each TracerThread renders rows of the image until no rows are
 * left. The threads share one AtomicInteger row counter, so a
 * thread that finishes a cheap row immediately takes the next
 * unrendered one instead of idling while another thread works
 * through an expensive fixed band of the image.
 *
 * Constructing a TracerThread does not start it: the caller
 * starts every thread first and only then joins them, so the
 * threads actually run in parallel. (The old constructor called
 * start() and then join(), which blocked until that thread had
 * finished, so the "parallel" threads ran one after another.)
 */
public class TracerThread implements Runnable {
    private final String threadName;
    private final RayTracer rayTracer;
    private final Scene scene;
    private final Bitmap viewport;
    private final int depth;
    private final AtomicInteger nextRow;
    private Thread thread;

    public TracerThread(int threadName, RayTracer tracer, Scene scene,
                        Bitmap bitmap, int depth, AtomicInteger nextRow) {
        this.threadName = Integer.toString(threadName);
        this.rayTracer = tracer;
        this.scene = scene;
        this.viewport = bitmap;
        this.depth = depth;
        this.nextRow = nextRow;
    }

    public void start() {
        thread = new Thread(this, "Thread " + threadName);
        thread.start();
    }

    public void join() throws InterruptedException {
        thread.join();
    }

    @Override
    public void run() {
        int row;
        while ((row = nextRow.getAndIncrement()) < viewport.getHeight()) {
            // Render one row at a time. The per-band timer is
            // off here; the caller times the whole render.
            rayTracer.rayTraceScene(scene, viewport, depth, false, row, row + 1);
        }
    }
}
