package physics2d;

import box2d.B2_WheelJoint;

/**
 * A wheel joint: a revolute joint with a spring along a suspension axis.
 * Body B is the wheel, body A the chassis.
 */
public class WheelJoint extends Joint {

    WheelJoint(Physics2D physics, Body bodyA, Body bodyB, long jointId,
               float localAX, float localAY, float localBX, float localBY) {
        super(physics, bodyA, bodyB, jointId, localAX, localAY, localBX, localBY);
    }

    public WheelJoint enableMotor(boolean enable, float motorSpeed, float maxTorque) {
        B2_WheelJoint.enableMotor(jointId, enable);
        B2_WheelJoint.setTargetMotorSpeed(jointId, motorSpeed);
        B2_WheelJoint.setMaxMotorTorque(jointId, maxTorque);
        wakeBodies();
        return this;
    }

    public WheelJoint setMotorSpeed(float motorSpeed) {
        B2_WheelJoint.setTargetMotorSpeed(jointId, motorSpeed);
        wakeBodies();
        return this;
    }

    public WheelJoint setMaxMotorTorque(float maxTorque) {
        B2_WheelJoint.setMaxMotorTorque(jointId, maxTorque);
        wakeBodies();
        return this;
    }

    public WheelJoint enableSpring(boolean enable) {
        B2_WheelJoint.enableSpring(jointId, enable);
        wakeBodies();
        return this;
    }

    public WheelJoint setSpring(float hertz, float dampingRatio) {
        B2_WheelJoint.setSpringHertz(jointId, hertz);
        B2_WheelJoint.setSpringDampingRatio(jointId, dampingRatio);
        wakeBodies();
        return this;
    }

    public WheelJoint enableLimit(float lowerTranslation, float upperTranslation) {
        B2_WheelJoint.enableLimit(jointId, true);
        B2_WheelJoint.setLimits(jointId, lowerTranslation, upperTranslation);
        wakeBodies();
        return this;
    }

    public float getMotorTorque() {
        return B2_WheelJoint.getCurrentMotorTorque(jointId);
    }
}
