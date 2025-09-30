# FTC Zero-Hardware Teaching Kit (Java, runs without robot hardware)

This folder contains **three small Java console demos** you can run on any computer with a JDK (recommended Java 17).
They mirror the logic in your FTC samples so kids can learn the math and dataflow **without** Control Hub/REV hardware.

## What's inside
- `AprilTagDriveDemo.java` — Computes drive/strafe/turn from AprilTag errors (range, bearing, yaw) using the same gains as your sample.
- `PinpointPoseSim.java` — A super-light simulator that integrates a 2D pose `(x, y, heading)` from drive/strafe/turn commands to mimic odometry.
- `VisionColorDemo.java` — Loads an image, applies an FTC-style ROI (unity-center coordinates), and finds the closest color swatch.
- `test_images/test_scene.png` — A simple test picture with colored blocks for the vision demo.

Each file has a `main()` so you can **Run** it directly.

---

## How to run in **Android Studio** (no hardware needed)
1. Open Android Studio → **New Project** → **More Templates** → **No Activity** (or **Plain Java** template if present).  
   (If you don't see a plain Java template, you can also do **File → New → Project from Existing Sources…**, point to this folder.)
2. Set the project SDK to **JDK 17** (File → Project Structure → SDKs).
3. In the **Project** view, right‑click `src` → **Mark Directory as → Sources Root** (if not already).
4. Copy all `.java` files in `src/` into your project's `src` (or `app/src/main/java` if you used an Android template).
5. Right‑click `AprilTagDriveDemo.java` → **Run**. Repeat for the others.
6. For `VisionColorDemo.java`, pass an image path as program argument or use the included `test_images/test_scene.png`:
   - Run/Debug Configurations → Program arguments: `test_images/test_scene.png`

> Tip: Even though this runs as a desktop Java app, the math/variables match your FTC code structure, so switching later to OpModes is straightforward.

---

## What to teach
- **Link errors to outputs**: How range/bearing/yaw become drive/turn/strafe via gains & clipping.
- **Pose thinking**: How integrating small motions produces an `(x,y,heading)` estimate (and why drift happens).
- **Vision ROI**: What “unity-center” coordinates mean (−1..+1) and how swatch matching works.

Enjoy!
