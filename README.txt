Vega Live Wallpaper - Android Live Wallpaper APK Project
====================================================

This folder contains a complete Android project wrapping your HTML script
(app/src/main/assets/index.html) as BOTH:
  1. A native Android Live Wallpaper (Home & Lock screen via HtmlLiveWallpaperService)
  2. A fullscreen preview app with a "Set as Live Wallpaper" button (MainActivity)

HOW TO BUILD THE .APK:

Option 1 - Without Android Studio (Free via GitHub Actions):
  1. Create a GitHub repository and upload all files from this ZIP.
  2. Open the "Actions" tab in GitHub and run "Build Android APK".
  3. Download the compiled "app-debug.apk" artifact and install it on Android.

Option 2 - Android Studio (PC / Mac):
  1. Open this folder in Android Studio.
  2. Let Gradle sync.
  3. Click Build -> Build Bundle(s) / APK(s) -> Build APK(s).

Option 3 - Mobile HTML-to-APK builders (Sketchware / Website 2 APK):
  Use app/src/main/assets/index.html directly as your single-file entry page.
