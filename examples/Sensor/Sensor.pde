import physics2d.*;

Physics2D physics;
Body sensor;
int inside = 0;

void setup() {
  size(800, 600);
  physics = new Physics2D(this);

  // Walls and floor.
  BodyOptions walls = new BodyOptions().type(BodyType.STATIC);
  physics.box(width / 2, height - 20, width, 40, walls);
  physics.box(-20, height / 2, 40, height, walls);
  physics.box(width + 20, height / 2, 40, height, walls);

  // A sensor does not collide, it only reports who is inside.
  sensor = physics.box(width / 2, 350, 360, 180, new BodyOptions()
    .type(BodyType.KINEMATIC)
    .sensor(true));
  sensor.setFill(color(0, 220, 140, 60));
  sensor.setStroke(color(0, 220, 140));

  physics.setContactListener(new ContactListener() {
    @Override
    public void beginSensor(Body sensorBody, Body other) {
      if (sensorBody == sensor) {
        inside++;
        other.setFill(color(255, 120, 60));
      }
    }

    @Override
    public void endSensor(Body sensorBody, Body other) {
      if (sensorBody == sensor) {
        inside = Math.max(0, inside - 1);
        other.setFill(color(80, 170, 255));
      }
    }
  });
}

void draw() {
  background(24);

  if (frameCount % 20 == 0) {
    Body ball = physics.circle(random(120, width - 120), -20, random(10, 22));
    ball.setFill(color(80, 170, 255));
    ball.setStroke(color(30));
  }

  physics.step();

  // Clean up bodies that fell out of the world.
  for (Body body : physics.getBodies()) {
    if (body.getY() > height + 200) {
      body.destroy();
    }
  }

  physics.draw();

  fill(255, 180);
  text("bodies inside the sensor: " + inside, 20, 30);
}
