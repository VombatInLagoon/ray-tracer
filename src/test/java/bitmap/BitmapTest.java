package bitmap;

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

}
