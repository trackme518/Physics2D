import physics2d.*;

Physics2D physics;
RevoluteJoint motor;

void setup() {
  size(800, 600);
  physics = new Physics2D(this);

  // The static axle.
  Body axleBody = physics.box(width / 2, 300, 30, 30, new BodyOptions().type(BodyType.STATIC));
  axleBody.setFill(color(120)).setStroke(color(60));

  // A cross shaped rotor made from two boxes on one body. The arms have
  // different lengths so the rotation is easy to see.
  Body rotor = physics.body(width / 2, 300, new BodyOptions().density(2).allowSleep(false));
  rotor.addBox(240, 16);
  rotor.addBox(16, 200);
  rotor.setFill(color(255, 170, 80)).setStroke(color(50));

  motor = physics.revolute(axleBody, rotor, width / 2, 300);
  // Torques are in pixel units. A rotor this large needs a large value.
  motor.enableMotor(true, 2.5f, 100000000);

  fill(255, 180);
  text("Space toggles the motor, up / down changes the speed", 20, 30);
}

void draw() {
  background(24);
  physics.step();
  physics.draw();

  fill(255, 160);
  text("motor speed: " + motor.getSpeed(), 20, 52);
}

void keyPressed() {
  if (key == ' ') {
    motor.enableMotor(!motor.isMotorEnabled());
  } else if (keyCode == UP) {
    motor.setMotorSpeed(motor.getMotorSpeed() + 0.5f);
  } else if (keyCode == DOWN) {
    motor.setMotorSpeed(motor.getMotorSpeed() - 0.5f);
  }
}
