package physics2d;

import box2d.b2Rot;
import box2d.b2ShapeId;
import box2d.b2Vec2;

/**
 * Small helpers for the low level Box2D bindings.
 */
final class Util {

    private Util() {
    }

    static b2Vec2 vec(float x, float y) {
        b2Vec2 v = new b2Vec2();
        v.setX(x);
        v.setY(y);
        return v;
    }

    static b2Rot rot(float angle) {
        b2Rot r = new b2Rot();
        r.setC((float) Math.cos(angle));
        r.setS((float) Math.sin(angle));
        return r;
    }

    /** Packs a Box2D id struct into the 64 bit handle used by the binding functions. */
    static long pack(b2ShapeId id) {
        return ((id.getIndex1() & 0xFFFFFFFFL) << 32)
                | ((long) (id.getWorld0() & 0xFFFF) << 16)
                | (id.getGeneration() & 0xFFFFL);
    }
}
