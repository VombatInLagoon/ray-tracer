package materials;

import bitmap.IBitmap;
import domain.Color;
import exceptions.InvalidPixelException;


/** this class extends base material class and is used when we want to 
 * project a picture on a shape as its material.
 * @author majid
 *
 */
public class TextureMaterial extends BaseMaterial {

    private IBitmap texture;

    public TextureMaterial(final IBitmap text, final double reflection, final double diffuse)
    {
        super(diffuse, reflection);
        this.texture = text;
    }

    @Override 
    public boolean hasTexture() {
        return true;
    }

    @Override 
    public Color getColor(final double ui, final double vi) throws InvalidPixelException {
        // Clamp to the last valid pixel: u or v of exactly 1.0 used
        // to give floor(1.0 * width) == width, one past the edge.
        double uu = Math.min(this.texture.getWidth() - 1, Math.floor(ui * this.texture.getWidth()));
        double vv = Math.min(this.texture.getHeight() - 1, Math.floor(vi * this.texture.getHeight()));
        uu = Math.max(0, uu);
        vv = Math.max(0, vv);
        return texture.readPixel((int)uu, (int)vv);
    }
}

