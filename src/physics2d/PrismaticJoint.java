package physics2d;

import box2d.B2_PrismaticJoint;

/**
 * A slider joint. Body B can move along a single axis relative to body A.
 * Useful for elevators, pistons and suspension.
 */
public class PrismaticJoint extends Joint {

    PrismaticJoint(Physics2D physics, Body bodyA, Body bodyB, long jointId,
                   float localAX, float localAY, float localBX, float localBY) {
        super(physics, bodyA, bodyB, jointId, localAX, localAY, localBX, localBY);
    }

    public PrismaticJoint enableMotor(boolean enable, float motorSpeed, float maxForce) {
        B2_PrismaticJoint.enableMotor(jointId, enable);
        B2_PrismaticJoint.setTargetMotorSpeed(jointId, motorSpeed);
        B2_PrismaticJoint.setMaxMotorForce(jointId, maxForce);
        wakeBodies();
        return this;
    }

    public PrismaticJoint setMaxMotorForce(float maxForce) {
        B2_PrismaticJoint.setMaxMotorForce(jointId, maxForce);
        wakeBodies();
        return this;
    }

    public PrismaticJoint setMotorSpeed(float motorSpeed) {
        B2_PrismaticJoint.setTargetMotorSpeed(jointId, motorSpeed);
        wakeBodies();
        return this;
    }

    /** Limit the translation along the axis. */
    public PrismaticJoint enableLimit(float lowerTranslation, float upperTranslation) {
        B2_PrismaticJoint.enableLimit(jointId, true);
        B2_PrismaticJoint.setLimits(jointId, lowerTranslation, upperTranslation);
        wakeBodies();
        return this;
    }

    /** Enable a spring along the sliding axis. */
    public PrismaticJoint enableSpring(float hertz, float dampingRatio, float targetTranslation) {
        B2_PrismaticJoint.enableSpring(jointId, true);
        B2_PrismaticJoint.setSpringHertz(jointId, hertz);
        B2_PrismaticJoint.setSpringDampingRatio(jointId, dampingRatio);
        B2_PrismaticJoint.setTargetTranslation(jointId, targetTranslation);
        wakeBodies();
        return this;
    }

    public float getTranslation() {
        return B2_PrismaticJoint.getTargetTranslation(jointId);
    }
}
