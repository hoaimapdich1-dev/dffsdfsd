# Dialer Redirect (Android 12+)

A transparent personal dialer sample. It has a keypad, local call history, and editable destination number. Before placing a call it explicitly displays both the number entered and the actual destination. The actual call uses Android ACTION_CALL and the device's SIM after the user grants CALL_PHONE permission.

## Build
1. Install Android Studio (current stable) and Android SDK Platform 35.
2. Open this folder (`DialerRedirect`) in Android Studio.
3. Allow Gradle sync to complete. Use JDK 17 if prompted.
4. Connect an Android 12+ phone with USB debugging enabled, or use an emulator with telephony support.
5. Select Build > Build Bundle(s) / APK(s) > Build APK(s).
6. APK output: `app/build/outputs/apk/debug/app-debug.apk`.

## Important
- This sample does not impersonate Google's proprietary Phone app or conceal the real destination.
- Calls are real carrier calls to the destination configured in Settings. Carrier charges apply.
- If CALL_PHONE permission is denied, the app opens the system dialer prefilled with the destination; the user must tap Call there.
- Emergency numbers and premium/service numbers should not be used for testing. Test with a number you own or have permission to call.
- The history records the entered number and configured destination when ACTION_CALL is launched; it does not read carrier call state or guarantee that the call connected.
