import physics2d.*;

Physics2D physics;

void setup() {
  size(900, 600);
  physics = new Physics2D(this);
  physics.enableMouseDrag();

  // Two static anchors.
  BodyOptions anchorOptions = new BodyOptions().type(BodyType.STATIC);
  Body leftAnchor = physics.box(100, 260, 30, 30, anchorOptions);
  Body rightAnchor = physics.box(800, 260, 30, 30, anchorOptions);

  // Planks connected by revolute joints form a suspension bridge.
  int plankCount = 16;
  float plankWidth = (800 - 100) / (float) plankCount;
  Body previous = leftAnchor;
  float previousX = 100;
  float previousY = 260;

  for (int i = 0; i < plankCount; i++) {
    float x = 100 + (i + 0.5f) * plankWidth;
    float y = 260 + sin((i + 0.5f) / plankCount * PI) * 60;
    Body plank = physics.box(x, y, plankWidth - 2, 14);
    plank.setFill(color(190, 150, 110)).setStroke(color(60));
    physics.revolute(previous, plank, previousX, previousY);
    previous = plank;
    previousX = x;
    previousY = y;
    if (i == plankCount - 1) {
      physics.revolute(plank, rightAnchor, 800, 260);
    }
  }

  textSize(14);
}

void draw() {
  background(24);

  if (frameCount % 45 == 0) {
    Body ball = physics.circle(random(150, 750), -30, random(14, 30),
      new BodyOptions().density(3).restitution(0.2f));
    ball.setFill(color(100, 200, 255));
    ball.setStroke(color(30));
  }

  physics.step();
  physics.draw();

  fill(255, 180);
  text("A bridge made of 16 bodies and 17 revolute joints", 20, 30);
}
