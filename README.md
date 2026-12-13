# Physics2D

[![Build](https://github.com/trackme518/Physics2D/actions/workflows/build.yml/badge.svg)](https://github.com/trackme518/Physics2D/actions/workflows/build.yml)

2D rigid body physics for Processing, based on [Box2D](https://github.com/erincatto/box2d).

Physics2D brings the fast, battle tested Box2D engine to Processing sketches
with a small, beginner friendly API. Create boxes, circles, polygons and
joints, let the solver handle collisions, and draw the whole world with one
line of code.

```java
import physics2d.*;

Physics2D physics;

void setup() {
  size(800, 600);
  physics = new Physics2D(this);
  physics.box(400, 560, 700, 40, new BodyOptions().type(BodyType.STATIC));
  physics.circle(400, 100, 30);
}

void draw() {
  background(24);
  physics.step();
  physics.draw();
}
```

## Installation

1. Install [Processing 4](https://processing.org/download) (Java 17 or newer).
2. Copy or clone this repository into your sketchbook libraries folder:

   ```
   ~/Documents/Processing/libraries/Physics2D
   ```

   The folder must contain `library.properties` directly, like this:

   ```
   Physics2D/
     library.properties
     library/
       Physics2D.jar
       box2d-jni-2.0.0.jar
       box2d-jni-2.0.0-natives-*.jar
     examples/
     reference/
   ```

3. Restart Processing. Open `File > Examples > Contributed Libraries > Physics2D`
   or start a new sketch and add `import physics2d.*;`.

Windows, Linux and macOS are supported on x86_64 and arm64. The matching native
library is picked automatically. Android is not supported by this library
version.

## Coordinates and units

Physics2D uses the same coordinate system as your sketch: the origin is the top
left corner, x points right and y points down. All lengths are pixels, so
`physics.box(400, 300, 80, 40)` puts an 80 x 40 pixel box in the middle of an
800 x 600 sketch.

The default gravity is `980` pixels per second squared, which looks natural at
60 frames per second. Change it with `physics.setGravity(0, 500)`.

Angles are in radians. Positive angles rotate clockwise on screen, matching
Processing's `rotate()`.

## Creating bodies

All creation methods return a `Body`, which can be styled and modified:

```java
Body box = physics.box(200, 100, 60, 60);
Body ball = physics.circle(400, 100, 25);
Body triangle = physics.polygon(100, 300, 180, 300, 140, 380);
Body capsule = physics.capsule(500, 300, 600, 340, 15);
```

Static bodies (ground, walls, platforms):

```java
BodyOptions ground = new BodyOptions().type(BodyType.STATIC);
physics.box(400, 560, 700, 40, ground);
```

`BodyOptions` controls material and behaviour:

```java
BodyOptions options = new BodyOptions()
  .density(2)
  .friction(0.8f)
  .restitution(0.6f)      // bounciness
  .linearDamping(0.1f)
  .gravityScale(0.5f)
  .sensor(false)
  .lockRotation(true)
  .bullet(true);           // continuous collisions for fast bodies

Body ball = physics.circle(200, 100, 20, options);
```

Options can also be set after creation:

```java
ball.setFriction(0.3f);
ball.setRestitution(0.9f);
ball.setDensity(3);
ball.setVelocity(120, -300);
ball.applyImpulse(0, -500);
ball.applyForce(100, 0);
```

Compound bodies are built by adding shapes to an empty body:

```java
Body hammer = physics.body(300, 200, new BodyOptions());
hammer.addBox(100, 20);              // handle
hammer.addBox(40, 40, 40, 0, 0);     // head
```

### Terrain

Edges and chains are static by default and are ideal for ground and levels:

```java
physics.edge(0, 500, 800, 500);
physics.chain(0, 500, 200, 400, 400, 520, 600, 430);
physics.chainLoop(100, 100, 300, 100, 300, 250, 100, 250);
```

## Drawing

`physics.draw()` fills and outlines every body. The default look depends on the
body type: grey for static, light blue for kinematic, orange for dynamic and
translucent green for sensors. Override it per body:

```java
Body ball = physics.circle(200, 100, 20);
ball.setFill(color(255, 120, 80));
ball.setStroke(color(30));
ball.setStrokeWeight(2);
// or: ball.noFill(); ball.noStroke();
```

Joints are drawn as thin lines. Turn that off with
`physics.setDrawJoints(false)`, or hide bodies with
`physics.setDrawBodies(false)`.

You are not limited to the built in renderer. `Body` exposes position, angle
and velocity, so you can draw your own art:

```java
for (Body body : physics.getBodies()) {
  pushMatrix();
  translate(body.getX(), body.getY());
  rotate(body.getAngle());
  image(sprite, 0, 0);
  popMatrix();
}
```

## Joints

```java
RevoluteJoint pin = physics.revolute(bodyA, bodyB, 400, 300);
DistanceJoint rope = physics.distance(bodyA, 100, 100, bodyB, 300, 100);
WeldJoint weld = physics.weld(bodyA, bodyB, 300, 200);
PrismaticJoint slider = physics.prismatic(bodyA, bodyB, 300, 200, 0, 1);
WheelJoint wheel = physics.wheel(chassis, wheelBody, 0, 1);
```

Motors, limits and springs are configured on the returned joint:

```java
pin.enableMotor(true, 3.0f, 10000000);
pin.enableLimit(-PI / 2, PI / 2);
pin.enableSpring(4, 0.7f, 0);

rope.enableSpring(6, 0.5f);
slider.enableLimit(-100, 100);
wheel.enableSpring(true).setSpring(4, 0.7f).enableMotor(true, 5, 10000000);
```

Motors and forces use pixel units, so values are much larger than in the
meter-sized Box2D examples. If a motor appears to do nothing, increase its
maximum torque or force by one or two orders of magnitude, and disable sleeping
on bodies that a motor should keep moving (`new BodyOptions().allowSleep(false)`).

## Collisions and sensors

Enable contact events on bodies and attach a listener:

```java
physics.setContactListener(new ContactListener() {
  @Override
  public void beginContact(Body a, Body b) {
    println("collision!");
  }

  @Override
  public void endContact(Body a, Body b) {
  }

  @Override
  public void beginSensor(Body sensor, Body other) {
    println("something entered the sensor");
  }

  @Override
  public void endSensor(Body sensor, Body other) {
  }
});
```

A sensor body does not collide with anything, it only reports overlaps:

```java
Body trigger = physics.box(400, 300, 300, 150,
  new BodyOptions().type(BodyType.KINEMATIC).sensor(true));
```

## Mouse dragging

```java
physics.enableMouseDrag();
```

Press and drag any dynamic body. The drag does not interfere with normal
collision response.

## Removing bodies and resetting

```java
body.destroy();          // removes the body and its joints
joint.destroy();         // removes only the joint
physics.clear();         // removes everything
physics.bodyAt(x, y);    // body under a point, or null
```

`Physics2D` registers itself for Processing's `dispose` event, so the native
world and all bodies are cleaned up automatically when the sketch closes. You
can also call `physics.dispose()` yourself.

## Advanced use

The wrapped Box2D Java bindings are available in the `box2d` package, and the
raw ids are exposed:

```java
long worldId = physics.getNativeId();
long bodyId = body.getNativeId();
long jointId = joint.getNativeId();

box2d.B2_World.step(worldId, 1.0f / 60.0f, 4);
```

The complete Box2D API is documented in the javadoc under `reference/index.html`
and at [box2d.org/documentation](https://box2d.org/documentation/).

> **Note:** functions of the `box2d` binding that return structs use thread
> local storage. Copy the values you need before calling the next binding
> function, and never call `destroy()` on an object you did not create with
> `new`.

## Examples

| Sketch | What it shows |
| --- | --- |
| `Boxes` | Dropping boxes, mouse dragging, clearing the world |
| `Pyramid` | Stacking and a wrecking ball |
| `Bridge` | A suspension bridge made of revolute joints |
| `Windmill` | A motorised revolute joint |
| `Vehicle` | Wheel joints, a spring suspension, driving over terrain |
| `Sensor` | Contact and sensor events |

Run an example by opening it from the Processing examples menu or with
`Processing cli --sketch=examples/Boxes --run`.

## Building

The build runs on GitHub Actions (`.github/workflows/build.yml`):

- **Test matrix:** Linux x64 and arm64, Windows x64 and arm64, macOS Intel and
  macOS Apple Silicon.
- Each job compiles `src/physics2d` against Processing core 4.5.8 from Maven
  Central, then runs the headless test suite with the matching native Box2D
  library.
- After the tests pass, one Linux job builds `library/Physics2D.jar`,
  regenerates the javadoc in `reference/` and produces the release files:
  `Physics2D.zip`, `Physics2D.txt` and `Physics2D.pdex`.
- Pushing to `main`, opening a pull request or running the workflow manually
  triggers a build. Pushing a `v*` tag also publishes a GitHub release with
  those three files.

The prebuilt `library/Physics2D.jar` and the packaged Box2D bindings are
committed, so the library works without running the workflow.

For local development the same steps are available as scripts:

```bash
./build.sh    # compile sources + regenerate reference
./test.sh     # build + run the headless tests
./release.sh  # build + create dist/Physics2D.zip, .txt and .pdex
```

`build.sh` requires a local Processing installation; set `PROCESSING_HOME` if
Processing is not in the default location. The CI workflow does not need
Processing to be installed because it downloads only the core jar.

## Credits

- Physics2D wrapper: V. Leischner, MIT license.
- [Box2D](https://github.com/erincatto/box2d) by Erin Catto, MIT license.
- [box2d-jni](https://github.com/fabmax/box2d-jni) by Max Thiele, MIT license.

See [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) for the full notices.
