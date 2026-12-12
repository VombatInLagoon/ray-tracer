package domain;

/**
 * The camera class which has three Vectors and five integer variables 
 * as camera properties and one method to handle the rays in the scene 
 * from the camera perspective
 * @author amin
 */
public class Camera {
    private Vector location;
    private Vector lookAt;
    private Vector up;
    private int zoom = 100;
    private int width = 400;
    private int height = 400;
    private int xpix = 400;
    private int ypix = 400;

    public Camera(final Vector location, final Vector lookAt, final Vector up){
        this.location = location;
        this.lookAt = lookAt;
        this.up = up;
    }

    public Camera withZoom(final int zoom) {
        this.zoom = zoom;
        return this;
    }

    public Camera withWidth(final int width) {
        this.width = width;
        return this;
    }

    public Camera withHeight(final int height) {
        this.height = height;
        return this;
    }

    public Camera withXpix(final int xpix) {
        this.xpix = xpix;
        return this;
    }

    public Camera withYpix(final int ypix) {
        this.ypix = ypix;
        return this;
    }

    public Ray getRay(final float vectx, final float vecty){
        final Vector cVect = lookAt.vectorReduction(location).normalize();
        final Vector crVect = up.crossProduct(cVect).normalize();
        final Vector cdVect = crVect.crossProduct(cVect).normalize();

        final Vector ccVect = location.vectorAddition(cVect.vectorMultiply(zoom)).
            vectorReduction(crVect.vectorMultiply(width/2)).
            vectorReduction(cdVect.vectorMultiply(height/2));

        // Use floating-point division: integer division truncated the
        // pixel size (and divided by zero when xpix/ypix were unset).
        final Vector Pxy = ccVect.vectorAddition(crVect.vectorMultiply((width / (double) xpix) *
                                                   (vectx+0.5))).vectorAddition(cdVect.vectorMultiply
                                                   ((height / (double) ypix)*(vecty+0.5)));

        final Vector dir = Pxy.vectorReduction(location);
        return new Ray(location, dir.normalize());
    }
}

