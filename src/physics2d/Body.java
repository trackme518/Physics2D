package physics2d;

import box2d.B2_Body;
import box2d.B2_Chain;
import box2d.B2_Geometry;
import box2d.B2_Rot;
import box2d.B2_Shape;
import box2d.b2BodyId;
import box2d.b2BodyType;
import box2d.b2Capsule;
import box2d.b2ChainDef;
import box2d.b2Circle;
import box2d.b2Hull;
import box2d.b2Polygon;
import box2d.b2Rot;
import box2d.b2Segment;
import box2d.b2ShapeDef;
import box2d.b2ShapeId;
import box2d.b2ShapeIdArray;
import box2d.b2SurfaceMaterial;
import box2d.b2Vec2;
import box2d.b2Vec2Array;
import processing.core.PGraphics;
import processing.core.PVector;

import java.util.ArrayList;
import java.util.List;

/**
 * A rigid body in the physics world. Bodies are created through {@link Physics2D}
 * and can consist of several shapes:
 *
 * <pre>
 * Body body = physics.body(200, 200, new BodyOptions());
 * body.addBox(80, 20, -30, 0, 0);
 * body.addCircle(15, 30, 0);
 * </pre>
 *
 * <p>Coordinates are Processing pixel coordinates. The origin is the top left
 * corner of the sketch, x points right and y points down.</p>
 */
public class Body {

    static final int STATIC_FILL = 0xFFD6D6D6;
    static final int KINEMATIC_FILL = 0xFFA8C8F0;
    static final int DYNAMIC_FILL = 0xFFF2B267;
    static final int SENSOR_FILL = 0x5500C878;
    static final int STATIC_STROKE = 0xFF8A8A8A;
    static final int DYNAMIC_STROKE = 0xFF3C3C3C;

    private final Physics2D physics;
    private final long bodyId;
    private final b2BodyId bodyIdNative;
    private BodyType type;
    private final List<ShapeData> shapes = new ArrayList<>();
    private final List<Long> shapeIds = new ArrayList<>();

    private float density;
    private float friction;
    private float restitution;
    private float rollingResistance;
    private boolean sensor;
    private Object userData;

    private Integer fillColor = null;
    private Integer strokeColor = null;
    private Float strokeWeight = null;

    private boolean removed = false;

    Body(Physics2D physics, long bodyId, BodyType type, BodyOptions options) {
        this.physics = physics;
        this.bodyId = bodyId;
        this.type = type;
        this.density = options.density;
        this.friction = options.friction;
        this.restitution = options.restitution;
        this.rollingResistance = options.rollingResistance;
        this.sensor = options.sensor;

        // Box2D ids are 64 bit handles: index1 << 32 | world0 << 16 | generation.
        // The joint definitions need the unpacked struct, so keep one around.
        b2BodyId id = new b2BodyId();
        id.setIndex1((int) (bodyId >>> 32));
        id.setWorld0((short) ((bodyId >>> 16) & 0xFFFF));
        id.setGeneration((short) (bodyId & 0xFFFF));
        this.bodyIdNative = id;
    }

    // ------------------------------------------------------------------
    // Native access
    // ------------------------------------------------------------------

    /** The raw Box2D body id. For advanced use with the {@code box2d} package. */
    public long getNativeId() {
        return bodyId;
    }

    b2BodyId nativeId() {
        return bodyIdNative;
    }

    private void checkAlive() {
        if (removed) {
            throw new IllegalStateException("This body has been destroyed");
        }
    }

    private void registerShapeId(long shapeId) {
        shapeIds.add(shapeId);
        physics.registerShape(shapeId, this);
    }

    // ------------------------------------------------------------------
    // Shapes
    // ------------------------------------------------------------------

    private b2ShapeDef createShapeDef() {
        b2ShapeDef def = new b2ShapeDef();
        B2_Shape.defaultShapeDef(def);
        def.setDensity(density);
        def.setEnableContactEvents(true);
        // Sensor events need to be enabled on both the sensor and the visitor.
        def.setEnableSensorEvents(true);
        b2SurfaceMaterial material = def.getMaterial();
        material.setFriction(friction);
        material.setRestitution(restitution);
        material.setRollingResistance(rollingResistance);
        if (sensor) {
            def.setIsSensor(true);
        }
        return def;
    }

    private long createPolygonShape(b2Polygon polygon) {
        b2ShapeDef def = createShapeDef();
        try {
            return B2_Shape.createPolygonShape(bodyId, def, polygon);
        } finally {
            def.destroy();
        }
    }

    private long createCircleShape(b2Circle circle) {
        b2ShapeDef def = createShapeDef();
        try {
            return B2_Shape.createCircleShape(bodyId, def, circle);
        } finally {
            def.destroy();
        }
    }

    private long createCapsuleShape(b2Capsule capsule) {
        b2ShapeDef def = createShapeDef();
        try {
            return B2_Shape.createCapsuleShape(bodyId, def, capsule);
        } finally {
            def.destroy();
        }
    }

    private long createSegmentShape(b2Segment segment) {
        b2ShapeDef def = createShapeDef();
        try {
            return B2_Shape.createSegmentShape(bodyId, def, segment);
        } finally {
            def.destroy();
        }
    }

    private static float[] vertexArray(b2Polygon polygon) {
        int count = polygon.getCount();
        float[] local = new float[count * 2];
        for (int i = 0; i < count; i++) {
            b2Vec2 v = polygon.getVertices(i);
            local[i * 2] = v.getX();
            local[i * 2 + 1] = v.getY();
        }
        return local;
    }

    /** Add a box of the given width and height, centered on the body origin. */
    public Body addBox(float width, float height) {
        return addBox(width, height, 0, 0, 0);
    }

    /**
     * Add a box shape.
     *
     * @param width  full width
     * @param height full height
     * @param offsetX local x offset of the box center
     * @param offsetY local y offset of the box center
     * @param angle  local rotation in radians
     */
    public Body addBox(float width, float height, float offsetX, float offsetY, float angle) {
        checkAlive();
        b2Polygon polygon = new b2Polygon();
        b2Vec2 center = Util.vec(offsetX, offsetY);
        b2Rot rotation = Util.rot(angle);
        try {
            B2_Geometry.makeOffsetBox(width * 0.5f, height * 0.5f, center, rotation, polygon);
            long shapeId = createPolygonShape(polygon);
            ShapeData data = new ShapeData(ShapeData.POLYGON, shapeId, vertexArray(polygon), false);
            shapes.add(data);
            registerShapeId(shapeId);
        } finally {
            center.destroy();
            rotation.destroy();
            polygon.destroy();
        }
        return this;
    }

    /** Add a circle shape centered on the body origin. */
    public Body addCircle(float radius) {
        return addCircle(radius, 0, 0);
    }

    /** Add a circle shape. */
    public Body addCircle(float radius, float offsetX, float offsetY) {
        checkAlive();
        b2Circle circle = new b2Circle();
        try {
            circle.getCenter().setX(offsetX);
            circle.getCenter().setY(offsetY);
            circle.setRadius(radius);
            long shapeId = createCircleShape(circle);
            shapes.add(new ShapeData(ShapeData.CIRCLE, shapeId, new float[]{offsetX, offsetY, radius}, false));
            registerShapeId(shapeId);
        } finally {
            circle.destroy();
        }
        return this;
    }

    /** Add a convex polygon shape from local vertices {x0, y0, x1, y1, ...}. */
    public Body addPolygon(float... vertices) {
        checkAlive();
        if (vertices.length < 6) {
            throw new IllegalArgumentException("A polygon needs at least 3 points");
        }
        int pointCount = vertices.length / 2;
        b2Vec2Array points = new b2Vec2Array(pointCount);
        b2Vec2 temp = new b2Vec2();
        b2Hull hull = new b2Hull();
        b2Polygon polygon = new b2Polygon();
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
            long shapeId = createPolygonShape(polygon);
            shapes.add(new ShapeData(ShapeData.POLYGON, shapeId, vertexArray(polygon), false));
            registerShapeId(shapeId);
        } finally {
            points.destroy();
            temp.destroy();
            hull.destroy();
            polygon.destroy();
        }
        return this;
    }

    /** Add a capsule between two local points. */
    public Body addCapsule(float x1, float y1, float x2, float y2, float radius) {
        checkAlive();
        b2Capsule capsule = new b2Capsule();
        try {
            capsule.getCenter1().setX(x1);
            capsule.getCenter1().setY(y1);
            capsule.getCenter2().setX(x2);
            capsule.getCenter2().setY(y2);
            capsule.setRadius(radius);
            long shapeId = createCapsuleShape(capsule);
            shapes.add(new ShapeData(ShapeData.CAPSULE, shapeId, new float[]{x1, y1, x2, y2, radius}, false));
            registerShapeId(shapeId);
        } finally {
            capsule.destroy();
        }
        return this;
    }

    /** Add a single line segment. Segments are usually used on static bodies. */
    public Body addSegment(float x1, float y1, float x2, float y2) {
        checkAlive();
        b2Segment segment = new b2Segment();
        try {
            segment.getPoint1().setX(x1);
            segment.getPoint1().setY(y1);
            segment.getPoint2().setX(x2);
            segment.getPoint2().setY(y2);
            long shapeId = createSegmentShape(segment);
            shapes.add(new ShapeData(ShapeData.SEGMENT, shapeId, new float[]{x1, y1, x2, y2}, false));
            registerShapeId(shapeId);
        } finally {
            segment.destroy();
        }
        return this;
    }

    /**
     * Add a chain of line segments. Unaffected by gravity and collisions with
     * other static bodies, ideal for terrain.
     *
     * @param loop whether the last point connects back to the first
     * @param points local points {x0, y0, x1, y1, ...}
     */
    public Body addChain(boolean loop, float... points) {
        checkAlive();
        int pointCount = points.length / 2;
        if (pointCount < (loop ? 3 : 2)) {
            throw new IllegalArgumentException("A chain needs at least " + (loop ? 3 : 2) + " points");
        }
        b2ChainDef def = new b2ChainDef();
        b2Vec2Array vertices = new b2Vec2Array(pointCount);
        b2Vec2 temp = new b2Vec2();
        try {
            B2_Chain.defaultChainDef(def);
            for (int i = 0; i < pointCount; i++) {
                temp.setX(points[i * 2]);
                temp.setY(points[i * 2 + 1]);
                vertices.set(i, temp);
            }
            def.setPoints(vertices.get(0));
            def.setPointCount(pointCount);
            def.setIsLoop(loop);
            def.setEnableSensorEvents(true);
            if (!loop) {
                // Open chains need valid ghost points just outside the endpoints.
                float g1x = points[0];
                float g1y = points[1];
                float dx = g1x - points[2];
                float dy = g1y - points[3];
                float len = (float) Math.sqrt(dx * dx + dy * dy);
                float s1 = len > 0.001f ? 20.0f / len : 0.0f;
                def.getGhost1().setX(g1x + dx * s1);
                def.getGhost1().setY(g1y + dy * s1);

                int last = pointCount - 1;
                float g2x = points[last * 2];
                float g2y = points[last * 2 + 1];
                float ex = g2x - points[(last - 1) * 2];
                float ey = g2y - points[(last - 1) * 2 + 1];
                float endLen = (float) Math.sqrt(ex * ex + ey * ey);
                float s2 = endLen > 0.001f ? 20.0f / endLen : 0.0f;
                def.getGhost2().setX(g2x + ex * s2);
                def.getGhost2().setY(g2y + ey * s2);
            }
            long chainId = B2_Chain.createChain(bodyId, def);

            // Register every segment shape so contact events can find this body.
            int segmentCount = B2_Chain.getSegmentCount(chainId);
            b2ShapeIdArray segmentIds = new b2ShapeIdArray(segmentCount);
            try {
                B2_Chain.getSegments(chainId, segmentIds);
                for (int i = 0; i < segmentCount; i++) {
                    registerShapeId(Util.pack(segmentIds.get(i)));
                }
            } finally {
                segmentIds.destroy();
            }
            shapes.add(new ShapeData(ShapeData.CHAIN, chainId, points.clone(), loop));
        } finally {
            vertices.destroy();
            temp.destroy();
            def.destroy();
        }
        return this;
    }

    // ------------------------------------------------------------------
    // Materials
    // ------------------------------------------------------------------

    private void forEachShapeId(java.util.function.LongConsumer action) {
        for (long shapeId : shapeIds) {
            action.accept(shapeId);
        }
    }

    /** Set the friction of all shapes of this body. */
    public Body setFriction(float friction) {
        checkAlive();
        this.friction = friction;
        forEachShapeId(id -> B2_Shape.setFriction(id, friction));
        return this;
    }

    public float getFriction() {
        return friction;
    }

    /** Set the restitution (bounciness) of all shapes of this body. */
    public Body setRestitution(float restitution) {
        checkAlive();
        this.restitution = restitution;
        forEachShapeId(id -> B2_Shape.setRestitution(id, restitution));
        return this;
    }

    public float getRestitution() {
        return restitution;
    }

    /** Set the density of all shapes and update the body mass. */
    public Body setDensity(float density) {
        checkAlive();
        this.density = density;
        forEachShapeId(id -> B2_Shape.setDensity(id, density, true));
        return this;
    }

    public float getDensity() {
        return density;
    }

    /** Whether this body was created as a sensor. Sensors cannot be changed after creation. */
    public boolean isSensor() {
        return sensor;
    }

    // ------------------------------------------------------------------
    // Transform and motion
    // ------------------------------------------------------------------

    public BodyType getType() {
        return type;
    }

    /** Change the body type. This is expensive, avoid calling it every frame. */
    public Body setType(BodyType type) {
        checkAlive();
        b2BodyType nativeType = switch (type) {
            case STATIC -> b2BodyType.b2_staticBody;
            case KINEMATIC -> b2BodyType.b2_kinematicBody;
            case DYNAMIC -> b2BodyType.b2_dynamicBody;
        };
        B2_Body.setType(bodyId, nativeType);
        this.type = type;
        return this;
    }

    public PVector getPosition() {
        checkAlive();
        b2Vec2 position = B2_Body.getPosition(bodyId);
        return new PVector(position.getX(), position.getY());
    }

    public float getX() {
        checkAlive();
        return B2_Body.getPosition(bodyId).getX();
    }

    public float getY() {
        checkAlive();
        return B2_Body.getPosition(bodyId).getY();
    }

    /** Rotation in radians. Positive values rotate clockwise on screen. */
    public float getAngle() {
        checkAlive();
        b2Rot rotation = B2_Body.getRotation(bodyId);
        return B2_Rot.getAngle(rotation);
    }

    public Body setPosition(float x, float y) {
        return setTransform(x, y, getAngle());
    }

    public Body setAngle(float angle) {
        PVector position = getPosition();
        return setTransform(position.x, position.y, angle);
    }

    public Body setTransform(float x, float y, float angle) {
        checkAlive();
        b2Vec2 position = Util.vec(x, y);
        b2Rot rotation = Util.rot(angle);
        try {
            B2_Body.setTransform(bodyId, position, rotation);
        } finally {
            position.destroy();
            rotation.destroy();
        }
        return this;
    }

    /** Convert a local point of this body to world (sketch) coordinates. */
    public PVector getWorldPoint(float localX, float localY) {
        checkAlive();
        b2Vec2 local = Util.vec(localX, localY);
        try {
            b2Vec2 world = B2_Body.getWorldPoint(bodyId, local);
            return new PVector(world.getX(), world.getY());
        } finally {
            local.destroy();
        }
    }

    /** Convert a world (sketch) point to body local coordinates. */
    public PVector getLocalPoint(float worldX, float worldY) {
        checkAlive();
        b2Vec2 world = Util.vec(worldX, worldY);
        try {
            b2Vec2 local = B2_Body.getLocalPoint(bodyId, world);
            return new PVector(local.getX(), local.getY());
        } finally {
            world.destroy();
        }
    }

    public PVector getVelocity() {
        checkAlive();
        b2Vec2 velocity = B2_Body.getLinearVelocity(bodyId);
        return new PVector(velocity.getX(), velocity.getY());
    }

    public Body setVelocity(float vx, float vy) {
        checkAlive();
        b2Vec2 velocity = Util.vec(vx, vy);
        try {
            B2_Body.setLinearVelocity(bodyId, velocity);
        } finally {
            velocity.destroy();
        }
        return this;
    }

    public float getAngularVelocity() {
        checkAlive();
        return B2_Body.getAngularVelocity(bodyId);
    }

    public Body setAngularVelocity(float radiansPerSecond) {
        checkAlive();
        B2_Body.setAngularVelocity(bodyId, radiansPerSecond);
        return this;
    }

    /** Apply a force at the body center. Forces are cleared after every step. */
    public Body applyForce(float fx, float fy) {
        checkAlive();
        b2Vec2 force = Util.vec(fx, fy);
        try {
            B2_Body.applyForceToCenter(bodyId, force, true);
        } finally {
            force.destroy();
        }
        return this;
    }

    /** Apply a force at a world point. Forces are cleared after every step. */
    public Body applyForce(float fx, float fy, float worldX, float worldY) {
        checkAlive();
        b2Vec2 force = Util.vec(fx, fy);
        b2Vec2 point = Util.vec(worldX, worldY);
        try {
            B2_Body.applyForce(bodyId, force, point, true);
        } finally {
            force.destroy();
            point.destroy();
        }
        return this;
    }

    /** Apply an instantaneous impulse at the body center. */
    public Body applyImpulse(float ix, float iy) {
        checkAlive();
        b2Vec2 impulse = Util.vec(ix, iy);
        try {
            B2_Body.applyLinearImpulseToCenter(bodyId, impulse, true);
        } finally {
            impulse.destroy();
        }
        return this;
    }

    /** Apply an instantaneous impulse at a world point. */
    public Body applyImpulse(float ix, float iy, float worldX, float worldY) {
        checkAlive();
        b2Vec2 impulse = Util.vec(ix, iy);
        b2Vec2 point = Util.vec(worldX, worldY);
        try {
            B2_Body.applyLinearImpulse(bodyId, impulse, point, true);
        } finally {
            impulse.destroy();
            point.destroy();
        }
        return this;
    }

    public Body applyTorque(float torque) {
        checkAlive();
        B2_Body.applyTorque(bodyId, torque, true);
        return this;
    }

    public Body applyAngularImpulse(float impulse) {
        checkAlive();
        B2_Body.applyAngularImpulse(bodyId, impulse, true);
        return this;
    }

    public float getMass() {
        checkAlive();
        return B2_Body.getMass(bodyId);
    }

    public boolean isAwake() {
        checkAlive();
        return B2_Body.isAwake(bodyId);
    }

    public Body setAwake(boolean awake) {
        checkAlive();
        B2_Body.setAwake(bodyId, awake);
        return this;
    }

    public boolean isSleeping() {
        return !isAwake();
    }

    public boolean isBullet() {
        checkAlive();
        return B2_Body.isBullet(bodyId);
    }

    public Body setBullet(boolean bullet) {
        checkAlive();
        B2_Body.setBullet(bodyId, bullet);
        return this;
    }

    // ------------------------------------------------------------------
    // User data and styling
    // ------------------------------------------------------------------

    /** Attach any object to this body, for example a particle or a color. */
    public Body setUserData(Object userData) {
        this.userData = userData;
        return this;
    }

    public Object getUserData() {
        return userData;
    }

    /** Set the fill color used by {@link Physics2D#draw()}. */
    public Body setFill(int color) {
        fillColor = color;
        return this;
    }

    /** Draw this body without a fill. */
    public Body noFill() {
        fillColor = 0;
        return this;
    }

    /** Set the outline color used by {@link Physics2D#draw()}. */
    public Body setStroke(int color) {
        strokeColor = color;
        return this;
    }

    /** Draw this body without an outline. */
    public Body noStroke() {
        strokeColor = 0;
        return this;
    }

    public Body setStrokeWeight(float weight) {
        strokeWeight = weight;
        return this;
    }

    private int defaultFill() {
        if (sensor) {
            return SENSOR_FILL;
        }
        return switch (type) {
            case STATIC -> STATIC_FILL;
            case KINEMATIC -> KINEMATIC_FILL;
            case DYNAMIC -> DYNAMIC_FILL;
        };
    }

    // ------------------------------------------------------------------
    // Queries
    // ------------------------------------------------------------------

    boolean contains(b2Vec2 point) {
        for (ShapeData shape : shapes) {
            if (shape.type == ShapeData.CHAIN) {
                continue;
            }
            if (B2_Shape.testPoint(shape.shapeId, point)) {
                return true;
            }
        }
        return false;
    }

    /** Number of shapes attached to this body. */
    public int getShapeCount() {
        return shapes.size();
    }

    // ------------------------------------------------------------------
    // Drawing
    // ------------------------------------------------------------------

    void draw(PGraphics g) {
        if (removed) {
            return;
        }
        float x = getX();
        float y = getY();
        float angle = getAngle();
        float c = (float) Math.cos(angle);
        float s = (float) Math.sin(angle);

        int fill = fillColor != null ? fillColor : defaultFill();
        int stroke = strokeColor != null ? strokeColor : (type == BodyType.STATIC ? STATIC_STROKE : DYNAMIC_STROKE);
        float weight = strokeWeight != null ? strokeWeight : 1.5f;

        g.pushStyle();
        g.strokeCap(PGraphics.ROUND);
        g.strokeJoin(PGraphics.ROUND);

        for (ShapeData shape : shapes) {
            float[] v = shape.local;
            switch (shape.type) {
                case ShapeData.POLYGON -> {
                    g.fill(fill);
                    g.stroke(stroke);
                    g.strokeWeight(weight);
                    g.beginShape();
                    for (int i = 0; i < v.length; i += 2) {
                        g.vertex(x + v[i] * c - v[i + 1] * s, y + v[i] * s + v[i + 1] * c);
                    }
                    g.endShape(PGraphics.CLOSE);
                }
                case ShapeData.CIRCLE -> {
                    float cx = x + v[0] * c - v[1] * s;
                    float cy = y + v[0] * s + v[1] * c;
                    g.fill(fill);
                    g.stroke(stroke);
                    g.strokeWeight(weight);
                    g.ellipse(cx, cy, v[2] * 2, v[2] * 2);
                }
                case ShapeData.CAPSULE -> {
                    float x1 = x + v[0] * c - v[1] * s;
                    float y1 = y + v[0] * s + v[1] * c;
                    float x2 = x + v[2] * c - v[3] * s;
                    float y2 = y + v[2] * s + v[3] * c;
                    g.stroke(fill);
                    g.strokeWeight(v[4] * 2);
                    g.line(x1, y1, x2, y2);
                    g.stroke(stroke);
                    g.strokeWeight(weight);
                    g.noFill();
                    g.ellipse(x1, y1, v[4] * 2, v[4] * 2);
                    g.ellipse(x2, y2, v[4] * 2, v[4] * 2);
                }
                case ShapeData.SEGMENT -> {
                    g.noFill();
                    g.stroke(stroke);
                    g.strokeWeight(strokeWeight != null ? strokeWeight : 3);
                    g.line(x + v[0] * c - v[1] * s, y + v[0] * s + v[1] * c,
                            x + v[2] * c - v[3] * s, y + v[2] * s + v[3] * c);
                }
                case ShapeData.CHAIN -> {
                    g.noFill();
                    g.stroke(stroke);
                    g.strokeWeight(strokeWeight != null ? strokeWeight : 3);
                    g.beginShape();
                    for (int i = 0; i < v.length; i += 2) {
                        g.vertex(x + v[i] * c - v[i + 1] * s, y + v[i] * s + v[i + 1] * c);
                    }
                    g.endShape(shape.loop ? PGraphics.CLOSE : PGraphics.OPEN);
                }
                default -> {
                }
            }
        }
        g.popStyle();
    }

    // ------------------------------------------------------------------
    // Lifetime
    // ------------------------------------------------------------------

    /** Remove this body (and all its joints) from the world. */
    public void destroy() {
        physics.remove(this);
    }

    public boolean isRemoved() {
        return removed;
    }

    void removeNative(boolean removeFromWorldMap) {
        if (removed) {
            return;
        }
        if (removeFromWorldMap) {
            for (long shapeId : shapeIds) {
                physics.unregisterShape(shapeId);
            }
        }
        shapeIds.clear();
        shapes.clear();
        if (bodyIdNative != null) {
            bodyIdNative.destroy();
        }
        B2_Body.destroyBody(bodyId);
        removed = true;
    }
}
