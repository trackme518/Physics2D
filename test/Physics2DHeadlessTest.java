import physics2d.*;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Headless smoke test for the Physics2D wrapper. Run with:
 *
 * java -cp "build/classes:build/lib/*" Physics2DHeadlessTest
 */
public class Physics2DHeadlessTest {

    static int failures = 0;

    static void check(boolean condition, String message) {
        if (condition) {
            System.out.println("  ok   " + message);
        } else {
            failures++;
            System.out.println("  FAIL " + message);
        }
    }

    public static void main(String[] args) {
        fallingBoxFallsDown();
        boxRestsOnGround();
        contactEventsFire();
        sensorEventsFire();
        revoluteJointHoldsBodies();
        distanceJointKeepsDistance();
        polygonCentroid();
        bodyAtFindsBody();
        chainCollides();
        wheelJointHoldsWheel();
        clearAndDispose();

        System.out.println();
        if (failures == 0) {
            System.out.println("ALL TESTS PASSED");
        } else {
            System.out.println(failures + " TEST(S) FAILED");
            System.exit(1);
        }
    }

    static void fallingBoxFallsDown() {
        System.out.println("fallingBoxFallsDown");
        Physics2D physics = new Physics2D();
        Body box = physics.box(100, 100, 40, 40);
        float startY = box.getY();
        for (int i = 0; i < 60; i++) {
            physics.step();
        }
        check(box.getY() > startY + 100, "box fell down, y = " + box.getY());
        physics.dispose();
    }

    static void boxRestsOnGround() {
        System.out.println("boxRestsOnGround");
        Physics2D physics = new Physics2D();
        physics.box(400, 590, 800, 40, new BodyOptions().type(BodyType.STATIC));
        Body box = physics.box(400, 100, 40, 40);
        for (int i = 0; i < 300; i++) {
            physics.step();
        }
        check(Math.abs(box.getY() - 550) < 3, "box rests on ground, y = " + box.getY());
        check(Math.abs(box.getAngle()) < 0.1f, "box stays upright, angle = " + box.getAngle());
        physics.dispose();
    }

    static void contactEventsFire() {
        System.out.println("contactEventsFire");
        Physics2D physics = new Physics2D();
        AtomicInteger begins = new AtomicInteger();
        AtomicInteger ends = new AtomicInteger();
        physics.setContactListener(new ContactListener() {
            @Override
            public void beginContact(Body bodyA, Body bodyB) {
                begins.incrementAndGet();
            }

            @Override
            public void endContact(Body bodyA, Body bodyB) {
                ends.incrementAndGet();
            }
        });
        physics.box(400, 590, 800, 40, new BodyOptions().type(BodyType.STATIC));
        physics.box(400, 100, 40, 40);
        for (int i = 0; i < 200; i++) {
            physics.step();
        }
        check(begins.get() >= 1, "beginContact fired " + begins.get() + " times");
        physics.dispose();
    }

    static void sensorEventsFire() {
        System.out.println("sensorEventsFire");
        Physics2D physics = new Physics2D();
        AtomicInteger begins = new AtomicInteger();
        physics.setContactListener(new ContactListener() {
            @Override
            public void beginSensor(Body sensor, Body other) {
                begins.incrementAndGet();
            }
        });
        physics.circle(400, 300, 80, new BodyOptions().sensor(true));
        physics.circle(400, 300, 20);
        for (int i = 0; i < 30; i++) {
            physics.step();
        }
        check(begins.get() >= 1, "beginSensor fired " + begins.get() + " times");
        physics.dispose();
    }

    static void revoluteJointHoldsBodies() {
        System.out.println("revoluteJointHoldsBodies");
        Physics2D physics = new Physics2D();
        Body anchor = physics.box(400, 200, 40, 40, new BodyOptions().type(BodyType.STATIC));
        Body arm = physics.box(400, 300, 200, 20);
        RevoluteJoint joint = physics.revolute(anchor, arm, 400, 200);
        for (int i = 0; i < 120; i++) {
            physics.step();
        }
        check(!joint.isDestroyed(), "joint is alive");
        check(physics.getJointCount() == 1, "joint count is 1");
        // The arm must stay attached: distance between anchors is tiny.
        float dist = processing.core.PVector.dist(joint.getAnchorA(), joint.getAnchorB());
        check(dist < 2.0f, "joint anchors coincide, distance = " + dist);
        physics.dispose();
    }

    static void distanceJointKeepsDistance() {
        System.out.println("distanceJointKeepsDistance");
        Physics2D physics = new Physics2D();
        Body a = physics.box(300, 200, 30, 30, new BodyOptions().type(BodyType.STATIC));
        Body b = physics.box(400, 200, 30, 30);
        DistanceJoint joint = physics.distance(a, 300, 200, b, 400, 200);
        for (int i = 0; i < 180; i++) {
            physics.step();
        }
        float dist = processing.core.PVector.dist(joint.getAnchorA(), joint.getAnchorB());
        check(dist > 90 && dist < 110, "distance joint keeps length, distance = " + dist);
        physics.dispose();
    }

    static void polygonCentroid() {
        System.out.println("polygonCentroid");
        Physics2D physics = new Physics2D();
        Body triangle = physics.polygon(300, 100, 400, 100, 350, 200);
        float cx = triangle.getX();
        float cy = triangle.getY();
        check(Math.abs(cx - 350) < 1 && Math.abs(cy - 133.3f) < 2,
                "triangle body at centroid: " + cx + ", " + cy);
        physics.dispose();
    }

    static void bodyAtFindsBody() {
        System.out.println("bodyAtFindsBody");
        Physics2D physics = new Physics2D();
        Body box = physics.box(400, 300, 100, 100);
        Body hit = physics.bodyAt(400, 300);
        check(hit == box, "bodyAt finds the box");
        check(physics.bodyAt(10, 10) == null, "bodyAt returns null in empty space");
        physics.dispose();
    }

    static void chainCollides() {
        System.out.println("chainCollides");
        Physics2D physics = new Physics2D();
        Body ground = physics.chain(-100, 500, 900, 500);
        check(ground.getShapeCount() == 1, "chain body has one chain shape");
        Body box = physics.box(400, 300, 40, 40);
        for (int i = 0; i < 300; i++) {
            physics.step();
        }
        check(box.getY() > 460 && box.getY() < 500, "box rests on the chain, y = " + box.getY());
        physics.dispose();
    }

    static void wheelJointHoldsWheel() {
        System.out.println("wheelJointHoldsWheel");
        Physics2D physics = new Physics2D();
        Body chassis = physics.box(400, 200, 160, 40, new BodyOptions().type(BodyType.STATIC));
        Body wheel = physics.circle(320, 230, 24, new BodyOptions().friction(1.5f));
        WheelJoint joint = physics.wheel(chassis, wheel, 0, 1);
        joint.enableSpring(true).setSpring(5, 0.7f);
        for (int i = 0; i < 120; i++) {
            physics.step();
        }
        float dx = Math.abs(joint.getAnchorA().x - joint.getAnchorB().x);
        check(dx < 30, "wheel stays near the axle, dx = " + dx);
        check(physics.getJointCount() == 1, "wheel joint counted");
        physics.dispose();
    }

    static void clearAndDispose() {
        System.out.println("clearAndDispose");
        Physics2D physics = new Physics2D();
        for (int i = 0; i < 20; i++) {
            physics.circle(100 + i * 20, 100, 10);
        }
        Body a = physics.box(300, 300, 40, 40);
        Body b = physics.box(360, 300, 40, 40);
        physics.revolute(a, b, 330, 300);
        physics.step();
        physics.clear();
        check(physics.getBodyCount() == 0, "clear removes all bodies");
        check(physics.getJointCount() == 0, "clear removes all joints");
        physics.dispose();
        check(physics.isDisposed(), "world is disposed");
        // A second dispose must be harmless.
        physics.dispose();
    }
}
