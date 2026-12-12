package physics2d;

import box2d.B2_Body;
import box2d.B2_DistanceJoint;
import box2d.B2_Geometry;
import box2d.B2_PrismaticJoint;
import box2d.B2_RevoluteJoint;
import box2d.B2_WeldJoint;
import box2d.B2_WheelJoint;
import box2d.B2_World;
import box2d.b2BodyDef;
import box2d.b2BodyType;
import box2d.b2ContactBeginTouchEvent;
import box2d.b2ContactEndTouchEvent;
import box2d.b2ContactEvents;
import box2d.B2_Math;
import box2d.b2DistanceJointDef;
import box2d.b2Hull;
import box2d.b2JointDef;
import box2d.b2Polygon;
import box2d.b2PrismaticJointDef;
import box2d.b2RevoluteJointDef;
import box2d.b2SensorBeginTouchEvent;
import box2d.b2SensorEndTouchEvent;
import box2d.b2SensorEvents;
import box2d.b2ShapeId;
import box2d.b2Transform;
import box2d.b2Vec2;
import box2d.b2Vec2Array;
import box2d.b2WeldJointDef;
import box2d.b2WheelJointDef;
import box2d.b2WorldDef;
import processing.core.PApplet;
import processing.core.PGraphics;
import processing.core.PVector;
import processing.event.MouseEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The physics world. Create one instance in {@code setup()}, call
 * {@link #step()} once per frame and {@link #draw()} to render everything:
 *
 * <pre>
 * Physics2D physics;
 *
 * void setup() {
 *   size(800, 600);
 *   physics = new Physics2D(this);
 *   physics.box(400, 560, 700, 40, new BodyOptions().type(BodyType.STATIC));
 *   physics.circle(400, 100, 30);
 * }
 *
 * void draw() {
 *   background(24);
 *   physics.step();
 *   physics.draw();
 * }
 * </pre>
 *
 * <p>All coordinates and sizes are in pixels, like every other Processing
 * function. The y axis points down, matching the sketch, and gravity defaults
 * to 980 pixels per second squared.</p>
 */
public class Physics2D {

    /** Default world gravity in pixels per second squared (downwards). */
    public static final float DEFAULT_GRAVITY = 980.0f;

    private static final float DEFAULT_PIXELS_PER_METER = 100.0f;
    private static float pixelsPerMeter = DEFAULT_PIXELS_PER_METER;
    private static boolean lengthUnitsInitialized = false;

    private final PApplet parent;
    private long worldId;

    private final List<Body> bodies = new ArrayList<>();
    private final List<Joint> joints = new ArrayList<>();
    private final Map<Long, Body> shapeOwners = new HashMap<>();

    private ContactListener contactListener;

    private float timeStep = 1.0f / 60.0f;
    private int subStepCount = 4;

    private boolean drawBodies = true;
    private boolean drawJoints = true;

    private boolean mouseDragEnabled = false;
    private float mouseDragStrength = 20.0f;
    private Body dragBody;
    private float dragLocalX;
    private float dragLocalY;

    private boolean disposed = false;

    /**
     * Tell Box2D how many pixels a meter is. Box2D tolerances are tuned for
     * meters, so this improves stacking accuracy when working in pixels.
     * The default is 100. This is a global setting and must be called before
     * the first {@code Physics2D} is created.
     */
    public static void setPixelsPerMeter(float pixelsPerMeter) {
        if (lengthUnitsInitialized) {
            throw new IllegalStateException("setPixelsPerMeter() must be called before creating a Physics2D");
        }
        if (pixelsPerMeter <= 0) {
            throw new IllegalArgumentException("pixelsPerMeter must be positive");
        }
        Physics2D.pixelsPerMeter = pixelsPerMeter;
    }

    private static synchronized void initLengthUnits() {
        if (!lengthUnitsInitialized) {
            B2_Math.setLengthUnitsPerMeter(pixelsPerMeter);
            lengthUnitsInitialized = true;
        }
    }

    /** Create a physics world for the given sketch. */
    public Physics2D(PApplet parent) {
        this.parent = parent;
        initLengthUnits();
        this.worldId = createNativeWorld(0, DEFAULT_GRAVITY);
        if (parent != null) {
            parent.registerMethod("mouseEvent", this);
            parent.registerMethod("dispose", this);
        }
    }

    /** Create a physics world without a sketch, useful for headless use. */
    public Physics2D() {
        this(null);
    }

    private static long createNativeWorld(float gravityX, float gravityY) {
        b2WorldDef def = new b2WorldDef();
        b2Vec2 gravity = Util.vec(gravityX, gravityY);
        try {
            B2_World.defaultWorldDef(def);
            def.setGravity(gravity);
            return B2_World.createWorld(def);
        } finally {
            gravity.destroy();
            def.destroy();
        }
    }

    private void checkAlive() {
        if (disposed) {
            throw new IllegalStateException("This Physics2D world has been disposed");
        }
    }

    // ------------------------------------------------------------------
    // Simulation
    // ------------------------------------------------------------------

    /** Advance the simulation by one fixed time step. Call once per frame. */
    public void step() {
        step(timeStep);
    }

    /** Advance the simulation by the given time in seconds. */
    public void step(float dt) {
        checkAlive();
        if (dt <= 0) {
            return;
        }
        B2_World.step(worldId, dt, subStepCount);
        processContactEvents();
    }

    /** Time step in seconds, default is 1/60. */
    public Physics2D setTimeStep(float timeStep) {
        this.timeStep = Math.max(0.0001f, timeStep);
        return this;
    }

    public float getTimeStep() {
        return timeStep;
    }

    /** Number of solver sub steps, default is 4. Higher is more accurate but slower. */
    public Physics2D setSubStepCount(int subStepCount) {
        this.subStepCount = Math.max(1, subStepCount);
        return this;
    }

    public int getSubStepCount() {
        return subStepCount;
    }

    /** Set world gravity in pixels per second squared. */
    public Physics2D setGravity(float x, float y) {
        checkAlive();
        b2Vec2 gravity = Util.vec(x, y);
        try {
            B2_World.setGravity(worldId, gravity);
        } finally {
            gravity.destroy();
        }
        return this;
    }

    public Physics2D setGravity(float y) {
        return setGravity(0, y);
    }

    /** World gravity in pixels per second squared. */
    public PVector getGravity() {
        checkAlive();
        b2Vec2 gravity = B2_World.getGravity(worldId);
        return new PVector(gravity.getX(), gravity.getY());
    }

    // ------------------------------------------------------------------
    // Bodies
    // ------------------------------------------------------------------

    /** Create an empty body with no shapes. */
    public Body body(float x, float y) {
        return body(x, y, new BodyOptions());
    }

    /** Create an empty body with no shapes. */
    public Body body(float x, float y, BodyOptions options) {
        checkAlive();
        if (options == null) {
            options = new BodyOptions();
        }
        b2BodyDef def = new b2BodyDef();
        try {
            B2_Body.defaultBodyDef(def);
            def.setType(toNative(options.type));
            def.getPosition().setX(x);
            def.getPosition().setY(y);
            def.getRotation().setC((float) Math.cos(options.angle));
            def.getRotation().setS((float) Math.sin(options.angle));
            def.setLinearDamping(options.linearDamping);
            def.setAngularDamping(options.angularDamping);
            def.setGravityScale(options.gravityScale);
            def.setIsBullet(options.bullet);
            def.setIsAwake(options.awake);
            def.setEnableSleep(options.allowSleep);
            if (options.lockRotation) {
                def.getMotionLocks().setAngularZ(true);
            }
            long id = B2_Body.createBody(worldId, def);
            Body body = new Body(this, id, options.type, options);
            bodies.add(body);
            return body;
        } finally {
            def.destroy();
        }
    }

    private static b2BodyType toNative(BodyType type) {
        return switch (type) {
            case STATIC -> b2BodyType.b2_staticBody;
            case KINEMATIC -> b2BodyType.b2_kinematicBody;
            case DYNAMIC -> b2BodyType.b2_dynamicBody;
        };
    }

    /** Add a dynamic box centered on x, y. */
    public Body box(float x, float y, float width, float height) {
        return box(x, y, width, height, 0, new BodyOptions());
    }

    /** Add a box centered on x, y. */
    public Body box(float x, float y, float width, float height, BodyOptions options) {
        return box(x, y, width, height, 0, options);
    }

    /** Add a rotated box centered on x, y. */
    public Body box(float x, float y, float width, float height, float angle) {
        return box(x, y, width, height, angle, new BodyOptions());
    }

    /** Add a rotated box centered on x, y. */
    public Body box(float x, float y, float width, float height, float angle, BodyOptions options) {
        Body body = body(x, y, options);
        body.addBox(width, height, 0, 0, angle);
        return body;
    }

    /** Add a dynamic circle. */
    public Body circle(float x, float y, float radius) {
        return circle(x, y, radius, new BodyOptions());
    }

    /** Add a circle. */
    public Body circle(float x, float y, float radius, BodyOptions options) {
        Body body = body(x, y, options);
        body.addCircle(radius);
        return body;
    }

    /**
     * Add a convex polygon from sketch coordinates {x0, y0, x1, y1, ...}.
     * The body is placed at the centroid of the polygon.
     */
    public Body polygon(float... vertices) {
        return polygon(new BodyOptions(), vertices);
    }

    /**
     * Add a convex polygon from sketch coordinates {x0, y0, x1, y1, ...}.
     * The body is placed at the centroid of the polygon.
     */
    public Body polygon(BodyOptions options, float... vertices) {
        checkAlive();
        if (vertices.length < 6) {
            throw new IllegalArgumentException("A polygon needs at least 3 points");
        }
        int pointCount = vertices.length / 2;
        b2Vec2Array points = new b2Vec2Array(pointCount);
        b2Vec2 temp = new b2Vec2();
        b2Hull hull = new b2Hull();
        b2Polygon polygon = new b2Polygon();
        float cx;
        float cy;
        try {
            for (int i = 0; i < pointCount; i++) {
                temp.setX(vertices[i * 2]);
                temp.setY(vertices[i * 2 + 1]);
                points.set(i, temp);
            }
            B2_Geometry.computeHull(points, hull);
            if (hull.getCount() < 3) {
                throw new IllegalArgumentException("The points do not form a valid convex polygon");
            }
            B2_Geometry.makePolygon(hull, 0, polygon);
            cx = polygon.getCentroid().getX();
            cy = polygon.getCentroid().getY();
        } finally {
            points.destroy();
            temp.destroy();
            hull.destroy();
            polygon.destroy();
        }

        float[] local = new float[vertices.length];
        for (int i = 0; i < vertices.length; i += 2) {
            local[i] = vertices[i] - cx;
            local[i + 1] = vertices[i + 1] - cy;
        }
        Body body = body(cx, cy, options);
        body.addPolygon(local);
        return body;
    }

    /** Add a capsule between two sketch points. */
    public Body capsule(float x1, float y1, float x2, float y2, float radius) {
        return capsule(x1, y1, x2, y2, radius, new BodyOptions());
    }

    /** Add a capsule between two sketch points. */
    public Body capsule(float x1, float y1, float x2, float y2, float radius, BodyOptions options) {
        Body body = body((x1 + x2) * 0.5f, (y1 + y2) * 0.5f, options);
        body.addCapsule(x1 - (x1 + x2) * 0.5f, y1 - (y1 + y2) * 0.5f,
                x2 - (x1 + x2) * 0.5f, y2 - (y1 + y2) * 0.5f, radius);
        return body;
    }

    /** Add a static line segment. */
    public Body edge(float x1, float y1, float x2, float y2) {
        Body body = body(0, 0, new BodyOptions().type(BodyType.STATIC));
        body.addSegment(x1, y1, x2, y2);
        return body;
    }

    /** Add a static open chain of line segments. */
    public Body chain(float... points) {
        return chain(new BodyOptions().type(BodyType.STATIC), false, points);
    }

    /** Add a static closed chain of line segments. */
    public Body chainLoop(float... points) {
        return chain(new BodyOptions().type(BodyType.STATIC), true, points);
    }

    /** Add a chain of line segments. */
    public Body chain(BodyOptions options, boolean loop, float... points) {
        Body body = body(0, 0, options);
        body.addChain(loop, points);
        return body;
    }

    // ------------------------------------------------------------------
    // Joints
    // ------------------------------------------------------------------

    private void setFrame(b2JointDef base, boolean frameA, float localX, float localY, float angle) {
        b2Transform frame = frameA ? base.getLocalFrameA() : base.getLocalFrameB();
        frame.getP().setX(localX);
        frame.getP().setY(localY);
        frame.getQ().setC((float) Math.cos(angle));
        frame.getQ().setS((float) Math.sin(angle));
    }

    private void checkBodies(Body bodyA, Body bodyB) {
        checkAlive();
        if (bodyA == null || bodyB == null) {
            throw new IllegalArgumentException("Both bodies must not be null");
        }
        if (bodyA.isRemoved() || bodyB.isRemoved()) {
            throw new IllegalArgumentException("Both bodies must still be alive");
        }
    }

    /** Pin two bodies together at the given sketch point. */
    public RevoluteJoint revolute(Body bodyA, Body bodyB, float x, float y) {
        checkBodies(bodyA, bodyB);
        PVector localA = bodyA.getLocalPoint(x, y);
        PVector localB = bodyB.getLocalPoint(x, y);
        b2RevoluteJointDef def = new b2RevoluteJointDef();
        try {
            B2_RevoluteJoint.defaultRevoluteJointDef(def);
            b2JointDef base = def.getBase();
            base.setBodyIdA(bodyA.nativeId());
            base.setBodyIdB(bodyB.nativeId());
            setFrame(base, true, localA.x, localA.y, 0);
            setFrame(base, false, localB.x, localB.y, 0);
            long id = B2_RevoluteJoint.createRevoluteJoint(worldId, def);
            RevoluteJoint joint = new RevoluteJoint(this, bodyA, bodyB, id,
                    localA.x, localA.y, localB.x, localB.y);
            joints.add(joint);
            return joint;
        } finally {
            def.destroy();
        }
    }

    /** Keep two anchor points within a fixed distance. */
    public DistanceJoint distance(Body bodyA, float ax, float ay, Body bodyB, float bx, float by) {
        checkBodies(bodyA, bodyB);
        PVector localA = bodyA.getLocalPoint(ax, ay);
        PVector localB = bodyB.getLocalPoint(bx, by);
        float length = Math.max(0.001f, PVector.dist(new PVector(ax, ay), new PVector(bx, by)));
        b2DistanceJointDef def = new b2DistanceJointDef();
        try {
            B2_DistanceJoint.defaultDistanceJointDef(def);
            b2JointDef base = def.getBase();
            base.setBodyIdA(bodyA.nativeId());
            base.setBodyIdB(bodyB.nativeId());
            setFrame(base, true, localA.x, localA.y, 0);
            setFrame(base, false, localB.x, localB.y, 0);
            def.setLength(length);
            long id = B2_DistanceJoint.createDistanceJoint(worldId, def);
            DistanceJoint joint = new DistanceJoint(this, bodyA, bodyB, id,
                    localA.x, localA.y, localB.x, localB.y);
            joints.add(joint);
            return joint;
        } finally {
            def.destroy();
        }
    }

    /** Weld two bodies together at the given sketch point. */
    public WeldJoint weld(Body bodyA, Body bodyB, float x, float y) {
        checkBodies(bodyA, bodyB);
        PVector localA = bodyA.getLocalPoint(x, y);
        PVector localB = bodyB.getLocalPoint(x, y);
        b2WeldJointDef def = new b2WeldJointDef();
        try {
            B2_WeldJoint.defaultWeldJointDef(def);
            b2JointDef base = def.getBase();
            base.setBodyIdA(bodyA.nativeId());
            base.setBodyIdB(bodyB.nativeId());
            setFrame(base, true, localA.x, localA.y, 0);
            setFrame(base, false, localB.x, localB.y, 0);
            long id = B2_WeldJoint.createWeldJoint(worldId, def);
            WeldJoint joint = new WeldJoint(this, bodyA, bodyB, id,
                    localA.x, localA.y, localB.x, localB.y);
            joints.add(joint);
            return joint;
        } finally {
            def.destroy();
        }
    }

    /** Let body B slide along an axis through the given sketch point. */
    public PrismaticJoint prismatic(Body bodyA, Body bodyB, float x, float y,
                                    float axisX, float axisY) {
        checkBodies(bodyA, bodyB);
        PVector localA = bodyA.getLocalPoint(x, y);
        PVector localB = bodyB.getLocalPoint(x, y);
        float angle = (float) Math.atan2(axisY, axisX);
        b2PrismaticJointDef def = new b2PrismaticJointDef();
        try {
            B2_PrismaticJoint.defaultPrismaticJointDef(def);
            b2JointDef base = def.getBase();
            base.setBodyIdA(bodyA.nativeId());
            base.setBodyIdB(bodyB.nativeId());
            setFrame(base, true, localA.x, localA.y, angle);
            setFrame(base, false, localB.x, localB.y, angle);
            long id = B2_PrismaticJoint.createPrismaticJoint(worldId, def);
            PrismaticJoint joint = new PrismaticJoint(this, bodyA, bodyB, id,
                    localA.x, localA.y, localB.x, localB.y);
            joints.add(joint);
            return joint;
        } finally {
            def.destroy();
        }
    }

    /**
     * Attach a wheel body to a chassis. The axle is placed at the center of the
     * wheel and the suspension axis points along the given direction.
     */
    public WheelJoint wheel(Body chassis, Body wheel, float axisX, float axisY) {
        PVector center = wheel.getPosition();
        return wheel(chassis, wheel, center.x, center.y, axisX, axisY);
    }

    /** Attach a wheel body to a chassis at an explicit axle position. */
    public WheelJoint wheel(Body chassis, Body wheel, float anchorX, float anchorY,
                            float axisX, float axisY) {
        checkBodies(chassis, wheel);
        PVector localA = chassis.getLocalPoint(anchorX, anchorY);
        PVector localB = wheel.getLocalPoint(anchorX, anchorY);
        float angle = (float) Math.atan2(axisY, axisX);
        b2WheelJointDef def = new b2WheelJointDef();
        try {
            B2_WheelJoint.defaultWheelJointDef(def);
            b2JointDef base = def.getBase();
            base.setBodyIdA(chassis.nativeId());
            base.setBodyIdB(wheel.nativeId());
            setFrame(base, true, localA.x, localA.y, angle);
            setFrame(base, false, localB.x, localB.y, angle);
            long id = B2_WheelJoint.createWheelJoint(worldId, def);
            WheelJoint joint = new WheelJoint(this, chassis, wheel, id,
                    localA.x, localA.y, localB.x, localB.y);
            joints.add(joint);
            return joint;
        } finally {
            def.destroy();
        }
    }

    // ------------------------------------------------------------------
    // Contacts
    // ------------------------------------------------------------------

    /** Set a listener for collision and sensor events. */
    public Physics2D setContactListener(ContactListener listener) {
        this.contactListener = listener;
        return this;
    }

    private void processContactEvents() {
        if (contactListener == null) {
            return;
        }

        b2ContactEvents contactEvents = B2_World.getContactEvents(worldId);
        int beginCount = contactEvents.getBeginCount();
        if (beginCount > 0) {
            long base = contactEvents.getBeginEvents().getAddress();
            for (int i = 0; i < beginCount; i++) {
                b2ContactBeginTouchEvent event = b2ContactBeginTouchEvent.arrayGet(base, i);
                Body bodyA = ownerOf(event.getShapeIdA());
                Body bodyB = ownerOf(event.getShapeIdB());
                if (bodyA != null && bodyB != null && bodyA != bodyB) {
                    contactListener.beginContact(bodyA, bodyB);
                }
            }
        }

        int endCount = contactEvents.getEndCount();
        if (endCount > 0) {
            long base = contactEvents.getEndEvents().getAddress();
            for (int i = 0; i < endCount; i++) {
                b2ContactEndTouchEvent event = b2ContactEndTouchEvent.arrayGet(base, i);
                Body bodyA = ownerOf(event.getShapeIdA());
                Body bodyB = ownerOf(event.getShapeIdB());
                if (bodyA != null && bodyB != null && bodyA != bodyB) {
                    contactListener.endContact(bodyA, bodyB);
                }
            }
        }

        b2SensorEvents sensorEvents = B2_World.getSensorEvents(worldId);
        int sensorBeginCount = sensorEvents.getBeginCount();
        if (sensorBeginCount > 0) {
            long base = sensorEvents.getBeginEvents().getAddress();
            for (int i = 0; i < sensorBeginCount; i++) {
                b2SensorBeginTouchEvent event = b2SensorBeginTouchEvent.arrayGet(base, i);
                Body sensor = ownerOf(event.getSensorShapeId());
                Body other = ownerOf(event.getVisitorShapeId());
                if (sensor != null && other != null && sensor != other) {
                    contactListener.beginSensor(sensor, other);
                }
            }
        }

        int sensorEndCount = sensorEvents.getEndCount();
        if (sensorEndCount > 0) {
            long base = sensorEvents.getEndEvents().getAddress();
            for (int i = 0; i < sensorEndCount; i++) {
                b2SensorEndTouchEvent event = b2SensorEndTouchEvent.arrayGet(base, i);
                Body sensor = ownerOf(event.getSensorShapeId());
                Body other = ownerOf(event.getVisitorShapeId());
                if (sensor != null && other != null && sensor != other) {
                    contactListener.endSensor(sensor, other);
                }
            }
        }
    }

    private Body ownerOf(b2ShapeId shapeId) {
        return shapeOwners.get(Util.pack(shapeId));
    }

    void registerShape(long shapeId, Body body) {
        shapeOwners.put(shapeId, body);
    }

    void unregisterShape(long shapeId) {
        shapeOwners.remove(shapeId);
    }

    // ------------------------------------------------------------------
    // Queries
    // ------------------------------------------------------------------

    /** The topmost body containing the given sketch point, or null. */
    public Body bodyAt(float x, float y) {
        checkAlive();
        b2Vec2 point = Util.vec(x, y);
        try {
            for (int i = bodies.size() - 1; i >= 0; i--) {
                Body body = bodies.get(i);
                if (body.contains(point)) {
                    return body;
                }
            }
            return null;
        } finally {
            point.destroy();
        }
    }

    /** A copy of all bodies in this world. */
    public List<Body> getBodies() {
        return new ArrayList<>(bodies);
    }

    /** A copy of all joints in this world. */
    public List<Joint> getJoints() {
        return new ArrayList<>(joints);
    }

    public int getBodyCount() {
        return bodies.size();
    }

    public int getJointCount() {
        return joints.size();
    }

    /** The raw Box2D world id. For advanced use with the {@code box2d} package. */
    public long getNativeId() {
        return worldId;
    }

    // ------------------------------------------------------------------
    // Removal
    // ------------------------------------------------------------------

    /** Remove a body and all joints attached to it. */
    public void remove(Body body) {
        if (body == null || !bodies.remove(body)) {
            return;
        }
        for (int i = joints.size() - 1; i >= 0; i--) {
            Joint joint = joints.get(i);
            if (joint.getBodyA() == body || joint.getBodyB() == body) {
                joint.markDestroyed();
                joints.remove(i);
            }
        }
        body.removeNative(true);
    }

    void onJointDestroyed(Joint joint) {
        joints.remove(joint);
    }

    /** Remove all bodies and joints from the world. */
    public void clear() {
        for (Joint joint : joints) {
            joint.markDestroyed();
        }
        joints.clear();
        for (Body body : bodies) {
            body.removeNative(false);
        }
        bodies.clear();
        shapeOwners.clear();
    }

    // ------------------------------------------------------------------
    // Drawing
    // ------------------------------------------------------------------

    public Physics2D setDrawBodies(boolean drawBodies) {
        this.drawBodies = drawBodies;
        return this;
    }

    public Physics2D setDrawJoints(boolean drawJoints) {
        this.drawJoints = drawJoints;
        return this;
    }

    /** Draw all bodies (and optionally joints) of this world. */
    public void draw() {
        if (parent == null) {
            throw new IllegalStateException("draw() requires a Physics2D created with a PApplet");
        }
        PGraphics g = parent.g;
        if (drawBodies) {
            for (Body body : bodies) {
                body.draw(g);
            }
        }
        if (drawJoints && !joints.isEmpty()) {
            g.pushStyle();
            g.noFill();
            g.stroke(70, 70, 70, 160);
            g.strokeWeight(1.25f);
            for (Joint joint : joints) {
                PVector a = joint.getAnchorA();
                PVector b = joint.getAnchorB();
                g.line(a.x, a.y, b.x, b.y);
            }
            g.noStroke();
            g.fill(70, 70, 70, 200);
            for (Joint joint : joints) {
                PVector a = joint.getAnchorA();
                PVector b = joint.getAnchorB();
                g.ellipse(a.x, a.y, 5, 5);
                g.ellipse(b.x, b.y, 5, 5);
            }
            g.popStyle();
        }
    }

    // ------------------------------------------------------------------
    // Mouse dragging
    // ------------------------------------------------------------------

    /** Let the user drag dynamic bodies around with the mouse. */
    public Physics2D enableMouseDrag() {
        if (parent == null) {
            throw new IllegalStateException("Mouse dragging requires a Physics2D created with a PApplet");
        }
        mouseDragEnabled = true;
        return this;
    }

    public Physics2D disableMouseDrag() {
        mouseDragEnabled = false;
        dragBody = null;
        return this;
    }

    /** How strongly the mouse drags a body, default 20. */
    public Physics2D setMouseDragStrength(float strength) {
        this.mouseDragStrength = Math.max(0.1f, strength);
        return this;
    }

    /**
     * Called by Processing while a mouse drag is enabled. You do not need to
     * call this yourself.
     */
    public void mouseEvent(MouseEvent event) {
        if (!mouseDragEnabled || parent == null) {
            return;
        }
        int action = event.getAction();
        if (action == MouseEvent.PRESS) {
            Body body = bodyAt(parent.mouseX, parent.mouseY);
            if (body != null && body.getType() == BodyType.DYNAMIC) {
                dragBody = body;
                body.setAwake(true);
                PVector local = body.getLocalPoint(parent.mouseX, parent.mouseY);
                dragLocalX = local.x;
                dragLocalY = local.y;
            }
        } else if (action == MouseEvent.DRAG) {
            if (dragBody == null) {
                return;
            }
            if (dragBody.isRemoved()) {
                dragBody = null;
                return;
            }
            PVector point = dragBody.getWorldPoint(dragLocalX, dragLocalY);
            dragBody.setVelocity((parent.mouseX - point.x) * mouseDragStrength,
                    (parent.mouseY - point.y) * mouseDragStrength);
        } else if (action == MouseEvent.RELEASE) {
            dragBody = null;
        }
    }

    // ------------------------------------------------------------------
    // Lifetime
    // ------------------------------------------------------------------

    /** Destroy the world. Called automatically when the sketch closes. */
    public void dispose() {
        if (disposed) {
            return;
        }
        clear();
        B2_World.destroyWorld(worldId);
        disposed = true;
    }

    public boolean isDisposed() {
        return disposed;
    }
}
