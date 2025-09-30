/**
 * Super-light 2D pose simulator for FTC-style drive/strafe/turn commands.
 * This is NOT physics-accurate. It's for teaching how pose integration works.
 */
public class PinpointPoseSim {

    public static class Pose2D {
        public double x;      // inches
        public double y;      // inches
        public double heading;// degrees (CCW+)
        public Pose2D(double x, double y, double headingDeg) {
            this.x=x; this.y=y; this.heading=headingDeg;
        }
        @Override public String toString() {
            return String.format("(x=%.1f in, y=%.1f in, θ=%.1f°)", x, y, heading);
        }
    }

    /** Integrate one time step. drive/strafe/turn are in [-1..1]. */
    public static void step(Pose2D p, double drive, double strafe, double turn, double dt) {
        // Convert "power" to speed (teaching simplification)
        double maxLinearIps = 24.0;    // inches per second at full power (tune if you like)
        double maxDegPerSec  = 90.0;   // deg/s at full turn power (tune if you like)

        double vForward = drive  * maxLinearIps;
        double vStrafe  = strafe * maxLinearIps;
        double omegaDeg = turn   * maxDegPerSec;

        // Heading in radians
        double theta = Math.toRadians(p.heading);

        // Rotate body-frame velocities into field frame
        double vx =  vForward * Math.cos(theta) - vStrafe * Math.sin(theta);
        double vy =  vForward * Math.sin(theta) + vStrafe * Math.cos(theta);

        // Integrate
        p.x += vx * dt;
        p.y += vy * dt;
        p.heading += omegaDeg * dt;
        // wrap heading to [-180,180)
        while (p.heading >= 180) p.heading -= 360;
        while (p.heading < -180) p.heading += 360;
    }

    public static void main(String[] args) {
        Pose2D pose = new Pose2D(0, 0, 0);
        double dt = 0.1; // 100ms per control loop

        System.out.println("PinpointPoseSim — integrating 50 steps of commands");
        System.out.println("Sequence: forward 1s → strafe left 1s → turn CW 1s → diagonal 2s\n");

        // forward 1s
        for (int i=0;i<10;i++) step(pose, +0.5, 0.0, 0.0, dt);
        System.out.println("After forward: " + pose);

        // strafe left 1s
        for (int i=0;i<10;i++) step(pose, 0.0, +0.5, 0.0, dt);
        System.out.println("After strafe:  " + pose);

        // turn CW 1s
        for (int i=0;i<10;i++) step(pose, 0.0, 0.0, -0.5, dt);
        System.out.println("After turn:    " + pose);

        // diagonal while turning 2s
        for (int i=0;i<20;i++) step(pose, +0.4, +0.2, +0.25, dt);
        System.out.println("After combo:   " + pose);
    }
}
