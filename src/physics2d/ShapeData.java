package physics2d;

/**
 * Geometry of a single shape attached to a {@link Body}. Purely a Java-side
 * record used for drawing and hit testing; the actual shape lives in Box2D.
 */
final class ShapeData {

    static final int CIRCLE = 0;
    static final int POLYGON = 1;
    static final int CAPSULE = 2;
    static final int SEGMENT = 3;
    static final int CHAIN = 4;

    final int type;
    /** Packed Box2D shape id. */
    final long shapeId;
    /**
     * Local geometry:
     * circle {cx, cy, r}, polygon {x0, y0, x1, y1, ...},
     * capsule {x1, y1, x2, y2, r}, segment {x1, y1, x2, y2},
     * chain {x0, y0, x1, y1, ...}.
     */
    final float[] local;
    final boolean loop;

    ShapeData(int type, long shapeId, float[] local, boolean loop) {
        this.type = type;
        this.shapeId = shapeId;
        this.local = local;
        this.loop = loop;
    }
}
