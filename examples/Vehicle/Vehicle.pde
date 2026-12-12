import physics2d.*;

Physics2D physics;
float motorSpeed = 3;

void setup() {
  size(900, 600);
  physics = new Physics2D(this);
  physics.enableMouseDrag();

  // Terrain: a chain of static segments with a little valley.
  float[] terrain = {
    -50, 470,   150, 430,   320, 500,   500, 460,   680, 510,   950, 450
  };
  Body ground = physics.chain(terrain);
  ground.setStroke(color(90));
  ground.setStrokeWeight(4);

  // Chassis and two wheels.
  Body chassis = physics.box(220, 430, 180, 40);
  chassis.setFill(color(255, 200, 80)).setStroke(color(40));

  Body rearWheel = wheel(150, 465, 26);
  Body frontWheel = wheel(290, 465, 26);

  WheelJoint rear = physics.wheel(chassis, rearWheel, 0, 1);
  WheelJoint front = physics.wheel(chassis, frontWheel, 0, 1);
  rear.enableSpring(true).setSpring(4, 0.7f).enableMotor(true, motorSpeed, 4000);
  front.enableSpring(true).setSpring(4, 0.7f);

  fill(255, 180);
  text("Left / right arrows control the car", 20, 30);
}

Body wheel(float x, float y, float radius) {
  Body wheel = physics.circle(x, y, radius, new BodyOptions().friction(1.2f).density(2));
  wheel.setFill(color(70)).setStroke(color(30));
  return wheel;
}

void draw() {
  background(24);
  physics.step();
  physics.draw();
}

void keyPressed() {
  for (Joint joint : physics.getJoints()) {
    if (joint instanceof WheelJoint) {
      WheelJoint wheelJoint = (WheelJoint) joint;
      if (keyCode == LEFT) {
        motorSpeed -= 1;
      } else if (keyCode == RIGHT) {
        motorSpeed += 1;
      }
      wheelJoint.setMotorSpeed(motorSpeed);
    }
  }
}
