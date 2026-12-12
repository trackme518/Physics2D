package physics2d;

/**
 * Callbacks for collision and sensor events. All methods are optional, override
 * only the ones you need:
 *
 * <pre>
 * physics.setContactListener(new ContactListener() {
 *     public void beginContact(Body a, Body b) {
 *         println("hit!");
 *     }
 * });
 * </pre>
 */
public interface ContactListener {

    /** Called once when two solid shapes start touching. */
    default void beginContact(Body bodyA, Body bodyB) {
    }

    /** Called once when two solid shapes stop touching. */
    default void endContact(Body bodyA, Body bodyB) {
    }

    /**
     * Called once when a sensor starts overlapping another body.
     *
     * @param sensor the body whose {@link BodyOptions#sensor(boolean)} is true
     * @param other  the body that entered the sensor
     */
    default void beginSensor(Body sensor, Body other) {
    }

    /**
     * Called once when a sensor stops overlapping another body.
     *
     * @param sensor the body whose {@link BodyOptions#sensor(boolean)} is true
     * @param other  the body that left the sensor
     */
    default void endSensor(Body sensor, Body other) {
    }
}
