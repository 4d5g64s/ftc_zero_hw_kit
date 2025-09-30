import java.util.Scanner;

public class AprilTagDriveDemo {

    // Gains and limits taken from FTC sample "RobotAutoDriveToAprilTagOmni.java"
    static final double DESIRED_DISTANCE = 12.0;   // inches
    static final double SPEED_GAIN       = 0.02;   // forward/backward
    static final double STRAFE_GAIN      = 0.015;  // left/right from tag yaw
    static final double TURN_GAIN        = 0.01;   // heading correction

    static final double MAX_AUTO_SPEED   = 0.5;
    static final double MAX_AUTO_STRAFE  = 0.5;
    static final double MAX_AUTO_TURN    = 0.3;

    /** Clip helper */
    static double clip(double v, double lo, double hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    /** Compute drive/strafe/turn given Tag observations. Angles in degrees, range in inches. */
    static double[] compute(double tagRange, double tagBearingDeg, double tagYawDeg) {
        double rangeError   = tagRange - DESIRED_DISTANCE;
        double headingError = tagBearingDeg;
        double yawError     = tagYawDeg;

        double drive  = clip(rangeError * SPEED_GAIN , -MAX_AUTO_SPEED ,  MAX_AUTO_SPEED);
        double turn   = clip(headingError * TURN_GAIN, -MAX_AUTO_TURN  ,  MAX_AUTO_TURN );
        double strafe = clip(-yawError * STRAFE_GAIN, -MAX_AUTO_STRAFE,  MAX_AUTO_STRAFE);

        return new double[]{drive, strafe, turn};
    }

    public static void main(String[] args) {
        System.out.println("AprilTag Drive Demo");
        System.out.println("Enter observations like: <range_in> <bearing_deg> <yaw_deg>");
        System.out.println("Example: 20 5 -10  (20in away, 5deg to the right, -10deg yaw)");
        System.out.println("Type 'q' to quit.\n");

        try (Scanner sc = new Scanner(System.in)) {
            while (true) {
                System.out.print("tagRange tagBearingDeg tagYawDeg > ");
                if (!sc.hasNext()) break;
                if (sc.hasNext("q")) break;
                if (!sc.hasNextDouble()) { sc.next(); continue; }
                double r  = sc.nextDouble();
                if (!sc.hasNextDouble()) { System.out.println("need 3 numbers"); continue; }
                double br = sc.nextDouble();
                if (!sc.hasNextDouble()) { System.out.println("need 3 numbers"); continue; }
                double yw = sc.nextDouble();

                double[] out = compute(r, br, yw);
                System.out.printf("drive=%.3f  strafe=%.3f  turn=%.3f%n", out[0], out[1], out[2]);
            }
        }
        System.out.println("Bye");
    }
}
