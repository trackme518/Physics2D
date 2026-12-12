import physics2d.*;

Physics2D physics;

void setup() {
  size(900, 650);
  physics = new Physics2D(this);
  physics.box(width / 2, height - 20, width, 40, new BodyOptions().type(BodyType.STATIC));

  // Classic Box2D pyramid.
  int rows = 12;
  float boxWidth = 46;
  float boxHeight = 26;
  for (int row = 0; row < rows; row++) {
    for (int col = 0; col <= row; col++) {
      float x = width / 2 + (col - row * 0.5f) * (boxWidth + 3);
      float y = height - 60 - (rows - 1 - row) * (boxHeight + 3);
      physics.box(x, y, boxWidth, boxHeight)
        .setFill(color(120, 170 + row * 6, 235))
        .setStroke(color(40));
    }
  }

  // A wrecking ball to knock it over.
  Body ball = physics.circle(120, 120, 34, new BodyOptions().restitution(0.3f).density(8));
  ball.setFill(color(240, 90, 70));
  ball.setStroke(color(40));
}

void draw() {
  background(24);
  physics.step();
  physics.draw();

  fill(255, 180);
  text("The pyramid settles - press any key to drop another ball", 20, 30);
}

void keyPressed() {
  Body ball = physics.circle(random(60, width - 60), -40, random(20, 40),
    new BodyOptions().restitution(0.3f).density(6));
  ball.setFill(color(240, 90, 70));
  ball.setStroke(color(40));
}
