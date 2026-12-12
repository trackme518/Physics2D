package physics2d;

/**
 * Creation options for a body. Every setting has a sensible default, so you only
 * have to set what you care about:
 *
 * <pre>
 * Body ball = physics.circle(200, 100, 20, new BodyOptions().restitution(0.8f).friction(0.2f));
 * </pre>
 *
 * All setters return {@code this}, so they can be chained.
 */
public class BodyOptions {

    BodyType type = BodyType.DYNAMIC;
    float density = 1.0f;
    float friction = 0.6f;
    float restitution = 0.0f;
    float rollingResistance = 0.0f;
    boolean sensor = false;
    boolean lockRotation = false;
    boolean bullet = false;
    boolean awake = true;
    boolean allowSleep = true;
    float linearDamping = 0.0f;
    float angularDamping = 0.0f;
    float gravityScale = 1.0f;
    float angle = 0.0f;

    /** @return a copy of these options */
    public BodyOptions copy() {
        BodyOptions o = new BodyOptions();
        o.type = type;
        o.density = density;
        o.friction = friction;
        o.restitution = restitution;
        o.rollingResistance = rollingResistance;
        o.sensor = sensor;
        o.lockRotation = lockRotation;
        o.bullet = bullet;
        o.awake = awake;
        o.allowSleep = allowSleep;
        o.linearDamping = linearDamping;
        o.angularDamping = angularDamping;
        o.gravityScale = gravityScale;
        o.angle = angle;
        return o;
    }

    /** Static, kinematic or dynamic body. Default is {@link BodyType#DYNAMIC}. */
    public BodyOptions type(BodyType type) {
        this.type = type == null ? BodyType.DYNAMIC : type;
        return this;
    }

    /** Mass per area. Default is 1. */
    public BodyOptions density(float density) {
        this.density = density;
        return this;
    }

    /** Surface friction, usually between 0 and 1. Default is 0.6. */
    public BodyOptions friction(float friction) {
        this.friction = friction;
        return this;
    }

    /** Bounciness, 0 means no bounce, 1 means a perfectly elastic collision. Default is 0. */
    public BodyOptions restitution(float restitution) {
        this.restitution = restitution;
        return this;
    }

    /** Resistance against rolling. Only relevant for circles and capsules. Default is 0. */
    public BodyOptions rollingResistance(float rollingResistance) {
        this.rollingResistance = rollingResistance;
        return this;
    }

    /** Make the body a sensor: it reports overlaps but does not collide. Default is false. */
    public BodyOptions sensor(boolean sensor) {
        this.sensor = sensor;
        return this;
    }

    /** Prevent the body from rotating. Default is false. */
    public BodyOptions lockRotation(boolean lockRotation) {
        this.lockRotation = lockRotation;
        return this;
    }

    /** Enable continuous collision detection for fast moving bodies. Default is false. */
    public BodyOptions bullet(boolean bullet) {
        this.bullet = bullet;
        return this;
    }

    /** Whether the body starts awake. Default is true. */
    public BodyOptions awake(boolean awake) {
        this.awake = awake;
        return this;
    }

    /** Whether the body is allowed to fall asleep when it stops moving. Default is true. */
    public BodyOptions allowSleep(boolean allowSleep) {
        this.allowSleep = allowSleep;
        return this;
    }

    /** Linear velocity damping, 0 means no damping. Default is 0. */
    public BodyOptions linearDamping(float linearDamping) {
        this.linearDamping = linearDamping;
        return this;
    }

    /** Angular velocity damping, 0 means no damping. Default is 0. */
    public BodyOptions angularDamping(float angularDamping) {
        this.angularDamping = angularDamping;
        return this;
    }

    /** Per body multiplier for world gravity, 0 makes the body float. Default is 1. */
    public BodyOptions gravityScale(float gravityScale) {
        this.gravityScale = gravityScale;
        return this;
    }

    /** Initial rotation in radians. Default is 0. */
    public BodyOptions angle(float angle) {
        this.angle = angle;
        return this;
    }
}
