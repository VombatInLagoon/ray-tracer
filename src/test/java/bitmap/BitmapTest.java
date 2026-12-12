package bitmap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;

import exceptions.InvalidPPMFileException;
import org.junit.Before;
import domain.Color;
import org.junit.Ignore;
import org.junit.Test;

public class BitmapTest {

	private transient Bitmap bmp;

	@Before
	public void setUp() throws InvalidPPMFileException {
		// The old setUp read a PPM path from stdin, which hung the
		// whole suite under Maven/CI. The pixel test below only
		// needs a bitmap big enough for (3, 2), so build one
		// directly instead of loading a file.
		bmp = new Bitmap(10, 10);
	}

	@Ignore
	@Test
	public void writeToFile() throws IOException {
		bmp.writeBitmapToFile(BitmapVariant.PPM_ASCII, "Tempbitmap.PPM");
		//assert(bmp.compareTwoFiles(ppmFile , "Tempbitmap.PPM"));
		final File temp = new File("Tempbitmap.PPM");
		temp.delete();
	}

	@Test
	public void setPixel() throws Exception{

		final Color tempColor = new Color((byte)25,(byte)40,(byte)90);
		bmp.writePixel(3, 2,tempColor );
		assert(tempColor.equals(bmp.readPixel(3, 2)));
	}

	@Test
	public void loadTextureByLegacyScenePath() {
		// Scene files name textures like this; it resolves as
		// a plain file from the project root.
		final IBitmap loaded = new Bitmap(0, 0)
				.createBitmapFromFile("src/main/resources/ppm/web.ppm");
		assertEquals(256, loaded.getWidth());
		assertEquals(256, loaded.getHeight());
	}

	@Test
	public void loadTextureFromClasspath() {
		// "ppm/web.ppm" is not a file relative to the working
		// directory, so this only works through the classpath
		// fallback -- the same fallback that finds the texture
		// when the GUI is launched outside the project root.
		assertTrue(!new File("ppm/web.ppm").isFile());
		final IBitmap loaded = new Bitmap(0, 0)
				.createBitmapFromFile("ppm/web.ppm");
		assertEquals(256, loaded.getWidth());
		assertEquals(256, loaded.getHeight());
	}

}
