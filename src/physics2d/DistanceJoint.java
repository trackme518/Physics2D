package physics2d;

import box2d.B2_DistanceJoint;

/**
 * A joint that keeps two anchor points within a certain distance. Useful for
 * ropes, bridges and springs.
 */
public class DistanceJoint extends Joint {

    DistanceJoint(Physics2D physics, Body bodyA, Body bodyB, long jointId,
                  float localAX, float localAY, float localBX, float localBY) {
        super(physics, bodyA, bodyB, jointId, localAX, localAY, localBX, localBY);
    }

    /** The desired distance between the two anchors. */
    public DistanceJoint setLength(float length) {
        B2_DistanceJoint.setRestLength(jointId, length);
        return this;
    }

    public float getLength() {
        return B2_DistanceJoint.getRestLength(jointId);
    }

    /** Current distance between the anchors. */
    public float getCurrentLength() {
        return B2_DistanceJoint.getCurrentLength(jointId);
    }

    /** Turn the joint into a spring. */
    public DistanceJoint enableSpring(float hertz, float dampingRatio) {
        B2_DistanceJoint.enableSpring(jointId, true);
        B2_DistanceJoint.setSpringHertz(jointId, hertz);
        B2_DistanceJoint.setSpringDampingRatio(jointId, dampingRatio);
        wakeBodies();
        return this;
    }

    public DistanceJoint disableSpring() {
        B2_DistanceJoint.enableSpring(jointId, false);
        wakeBodies();
        return this;
    }

    /** Limit the distance between a minimum and a maximum. */
    public DistanceJoint enableLimit(float minLength, float maxLength) {
        B2_DistanceJoint.enableLimit(jointId, true);
        B2_DistanceJoint.setLimits(jointId, minLength, maxLength);
        wakeBodies();
        return this;
    }
}
