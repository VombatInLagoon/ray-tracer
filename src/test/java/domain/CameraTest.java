package domain;

import org.junit.Before;
import org.junit.Test;

import static junit.framework.TestCase.assertTrue;
import static org.junit.Assert.assertFalse;

/**
 * The bitmap case for camera class which will bitmap the Camera constructors and the get ray method.
 * by using different initialization arguments.
 * @author amin
 *
 */
public class CameraTest {

	public Vector position;
	public Vector lookat;
	public Vector upward;
	public Camera testCamera;


	@Before
	public void setUp() {
		position = new Vector(2, 2, -5);
		lookat = new Vector(2, 2, 0);
		upward = new Vector(0, 1, 0);
	}

	@Test
	public void getRayCameraInArbitraryLocation() {
		//@formatter:off
        // Expected direction to full precision: the old test
        // rounded it to 4 decimals, which is further from the true
        // ray (-0.4818327, 0.4818327, 0.7318978) than Vector's
        // 0.00001 equality tolerance.
        final Ray ray = new Ray(new Vector(2, 2, -5),
                                new Vector(-0.4818327, 0.4818327, 0.7318978));

        final Camera camera = new Camera(position, lookat, upward);
        // The expected ray is the one for zoom 300 on a 400x400
        // frame: direction (-197.5, 197.5, 300) normalized. The old
        // test never configured the camera at all, so getRay()
        // divided by zero.
        camera.withZoom(300).withWidth(400).withHeight(400)
                .withXpix(400).withYpix(400);
        assertTrue(ray.equals(camera.getRay(2, 2)));
        //@formatter:on
	}

}