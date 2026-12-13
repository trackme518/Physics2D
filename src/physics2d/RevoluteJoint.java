package physics2d;

import box2d.B2_RevoluteJoint;

/**
 * A pin joint. The two bodies share a single anchor point but can rotate freely
 * around it. Use the motor methods to build wheels and windmills.
 */
public class RevoluteJoint extends Joint {

    RevoluteJoint(Physics2D physics, Body bodyA, Body bodyB, long jointId,
                  float localAX, float localAY, float localBX, float localBY) {
        super(physics, bodyA, bodyB, jointId, localAX, localAY, localBX, localBY);
    }

    /** Convenience method: enable the motor and set its speed and strength. */
    public RevoluteJoint enableMotor(boolean enable, float motorSpeed, float maxTorque) {
        B2_RevoluteJoint.enableMotor(jointId, enable);
        B2_RevoluteJoint.setTargetMotorSpeed(jointId, motorSpeed);
        B2_RevoluteJoint.setMaxMotorTorque(jointId, maxTorque);
        wakeBodies();
        return this;
    }

    public RevoluteJoint enableMotor(boolean enable) {
        B2_RevoluteJoint.enableMotor(jointId, enable);
        wakeBodies();
        return this;
    }

    public boolean isMotorEnabled() {
        return B2_RevoluteJoint.isMotorEnabled(jointId);
    }

    public RevoluteJoint setMotorSpeed(float motorSpeed) {
        B2_RevoluteJoint.setTargetMotorSpeed(jointId, motorSpeed);
        wakeBodies();
        return this;
    }

    public float getMotorSpeed() {
        return B2_RevoluteJoint.getTargetMotorSpeed(jointId);
    }

    public RevoluteJoint setMaxMotorTorque(float maxTorque) {
        B2_RevoluteJoint.setMaxMotorTorque(jointId, maxTorque);
        wakeBodies();
        return this;
    }

    /** Limit the joint angle in radians. */
    public RevoluteJoint enableLimit(float lowerAngle, float upperAngle) {
        B2_RevoluteJoint.enableLimit(jointId, true);
        B2_RevoluteJoint.setLimits(jointId, lowerAngle, upperAngle);
        wakeBodies();
        return this;
    }

    /** Enable a rotational spring towards the given target angle. */
    public RevoluteJoint enableSpring(float hertz, float dampingRatio, float targetAngle) {
        B2_RevoluteJoint.enableSpring(jointId, true);
        B2_RevoluteJoint.setSpringHertz(jointId, hertz);
        B2_RevoluteJoint.setSpringDampingRatio(jointId, dampingRatio);
        B2_RevoluteJoint.setTargetAngle(jointId, targetAngle);
        wakeBodies();
        return this;
    }

    /** Current joint angle in radians. */
    public float getAngle() {
        return B2_RevoluteJoint.getCurrentAngle(jointId);
    }

    /** Current angular speed in radians per second. */
    public float getSpeed() {
        return B2_RevoluteJoint.getCurrentSpeed(jointId);
    }
}
