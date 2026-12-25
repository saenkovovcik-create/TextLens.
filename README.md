# TextLens

Android application for recognizing text from photos and images.

## MVP features
- Select an image from the device using the Android photo picker.
- Recognize printed text on-device with Google ML Kit Text Recognition.
- Copy recognized text to the clipboard.
- Save recognized text as a UTF-8 .txt file.

## Technical details
- Java, Android SDK 35, minimum Android 10 (API 29).
- Google ML Kit Latin text recognition.
- No account, server, or network permission required for the MVP.

## Build
Run `gradle assembleDebug` with JDK 17 and Gradle 8.9.
The debug APK is produced at `app/build/outputs/apk/debug/app-debug.apk`.

Current MVP recognizes Latin-script text. Additional script models and language support can be added in a later iteration.
