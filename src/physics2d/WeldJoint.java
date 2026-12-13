package physics2d;

import box2d.B2_WeldJoint;

/**
 * A weld joint. The two bodies are locked together at the anchor, with optional
 * softness so the connection can flex a little.
 */
public class WeldJoint extends Joint {

    WeldJoint(Physics2D physics, Body bodyA, Body bodyB, long jointId,
              float localAX, float localAY, float localBX, float localBY) {
        super(physics, bodyA, bodyB, jointId, localAX, localAY, localBX, localBY);
    }

    /** Make the weld soft: lower hertz means a springier connection. */
    public WeldJoint setStiffness(float linearHertz, float angularHertz, float dampingRatio) {
        B2_WeldJoint.setLinearHertz(jointId, linearHertz);
        B2_WeldJoint.setAngularHertz(jointId, angularHertz);
        B2_WeldJoint.setLinearDampingRatio(jointId, dampingRatio);
        B2_WeldJoint.setAngularDampingRatio(jointId, dampingRatio);
        wakeBodies();
        return this;
    }
}
