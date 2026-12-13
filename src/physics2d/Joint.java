package physics2d;

import box2d.B2_Joint;
import processing.core.PVector;

/**
 * Base class for all joints. A joint constrains the relative motion of two bodies.
 */
public abstract class Joint {

    protected final Physics2D physics;
    protected final Body bodyA;
    protected final Body bodyB;
    protected final long jointId;
    protected final float localAX;
    protected final float localAY;
    protected final float localBX;
    protected final float localBY;

    private boolean destroyed = false;

    Joint(Physics2D physics, Body bodyA, Body bodyB, long jointId,
          float localAX, float localAY, float localBX, float localBY) {
        this.physics = physics;
        this.bodyA = bodyA;
        this.bodyB = bodyB;
        this.jointId = jointId;
        this.localAX = localAX;
        this.localAY = localAY;
        this.localBX = localBX;
        this.localBY = localBY;
    }

    /** The raw Box2D joint id. For advanced use with the {@code box2d} package. */
    public long getNativeId() {
        return jointId;
    }

    public Body getBodyA() {
        return bodyA;
    }

    public Body getBodyB() {
        return bodyB;
    }

    /** The joint anchor on body A in sketch coordinates. */
    public PVector getAnchorA() {
        return bodyA.getWorldPoint(localAX, localAY);
    }

    /** The joint anchor on body B in sketch coordinates. */
    public PVector getAnchorB() {
        return bodyB.getWorldPoint(localBX, localBY);
    }

    /** Remove this joint from the world. The bodies stay alive. */
    public void destroy() {
        if (!destroyed) {
            B2_Joint.destroyJoint(jointId);
            destroyed = true;
            physics.onJointDestroyed(this);
        }
    }

    public boolean isDestroyed() {
        return destroyed;
    }

    /**
     * Wake both bodies so a changed motor, spring or limit takes effect right
     * away. Box2D lets bodies sleep, and sleeping bodies ignore changed joint
     * settings until something else wakes them.
     */
    protected void wakeBodies() {
        if (bodyA.getType() != BodyType.STATIC) {
            bodyA.setAwake(true);
        }
        if (bodyB.getType() != BodyType.STATIC) {
            bodyB.setAwake(true);
        }
    }

    void markDestroyed() {
        destroyed = true;
    }
}
