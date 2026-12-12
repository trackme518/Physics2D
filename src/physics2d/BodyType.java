package physics2d;

/**
 * The three types of rigid bodies supported by Box2D.
 */
public enum BodyType {
    /** Zero mass, does not move unless you move it yourself. Use for ground, walls, platforms. */
    STATIC,

    /** Zero mass, but moves at a velocity you set. Use for moving platforms and character controllers. */
    KINEMATIC,

    /** Positive mass, moved by forces, gravity and collisions. This is the default. */
    DYNAMIC
}
