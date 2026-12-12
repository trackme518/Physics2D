import physics2d.*;

Physics2D physics;

void setup() {
  size(900, 600);
  physics = new Physics2D(this);
  physics.enableMouseDrag();

  // Ground and two walls.
  BodyOptions staticBody = new BodyOptions().type(BodyType.STATIC);
  physics.box(width / 2, height - 20, width, 40, staticBody);
  physics.box(-20, height / 2, 40, height, staticBody);
  physics.box(width + 20, height / 2, 40, height, staticBody);

  // A small pile of boxes.
  for (int i = 0; i < 6; i++) {
    physics.box(200 + i * 80, 120 + i * 30, 60, 60)
      .setFill(color(230, 150 + i * 15, 90))
      .setStroke(color(60));
  }
}

void draw() {
  background(24);

  // Keep dropping a box roughly twice per second.
  if (frameCount % 30 == 0) {
    physics.box(random(80, width - 80), -40, random(20, 60), random(20, 60));
  }

  physics.step();
  physics.draw();

  fill(255, 180);
  text("Drag bodies with the mouse - press C to clear", 20, 30);
}

void keyPressed() {
  if (key == 'c' || key == 'C') {
    physics.clear();
    physics.box(width / 2, height - 20, width, 40, new BodyOptions().type(BodyType.STATIC));
    physics.box(-20, height / 2, 40, height, new BodyOptions().type(BodyType.STATIC));
    physics.box(width + 20, height / 2, 40, height, new BodyOptions().type(BodyType.STATIC));
  }
}
