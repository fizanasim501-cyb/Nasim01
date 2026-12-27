# CNC Plasma Pro — Android starter (v0.1)

Included: bilingual starter screen, Android file picker, NC/G-code text preview, basic X/Y/Z programmed coordinate min/max and X/Y extents in mm, and G0/G1/G2/G3 block count.

## Build APK
Open this folder in Android Studio, install Android SDK 35 if prompted, allow Gradle sync, then choose **Build > Build Bundle(s) / APK(s) > Build APK(s)**.

## Safety
This is a starter viewer, not production CAM software. It does not yet calculate true arc extrema, kerf/tool compensation, lead-ins, scaling, work offsets, or controller-specific behavior. Verify every toolpath and dimension in trusted simulation/CAM software before cutting.
