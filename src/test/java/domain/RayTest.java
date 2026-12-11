package domain;

import org.junit.Before;
import org.junit.Test;

import static junit.framework.TestCase.assertTrue;

public class RayTest {

	private Ray ray;

	@Before
	public void setUp()throws Exception{
		ray = new Ray(new Vector(1,2,3), new Vector(4,5,6));
	}

    // The old test was commented out, so JUnit reported this
    // class as an initialization error (no runnable tests). The
    // commented expectation was also wrong: intersectionPoint()
    // moves along the *normalized* direction, not the raw one.
    @Test
    public void directionIsNormalized(){
        assertTrue(ray.getDirection().isNormal());
    }

    @Test
    public void intersectionPoint(){
        // origin (1,2,3) + 2 * normalized (4,5,6)
        final double len = Math.sqrt(4*4 + 5*5 + 6*6);
        final Vector expected = new Vector(1 + 2*4/len, 2 + 2*5/len, 3 + 2*6/len);
        assertTrue(expected.equals(ray.intersectionPoint(2)));
    }
}