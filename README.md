# Skip 15

Puts a notification with -15s and +15s buttons on your lock screen. It skips
whatever is playing: Spotify, podcast apps, YouTube Music and so on.

## Build the APK

**With a computer:** open this folder in Android Studio, let it sync, then
Build > Build App Bundle(s) / APK(s) > Build APK(s). The file ends up in
`app/build/outputs/apk/debug/app-debug.apk`.

**Without a computer:** put this folder in a GitHub repo. The included
workflow builds the APK on every push; download it from the Actions tab
(the "Skip15-apk" artifact).

## Install and set up

1. Copy the APK to your phone, tap it, and allow "install unknown apps".
2. Open Skip 15 and tap "Allow notifications".
3. Tap "Give notification access" and turn on Skip 15.
   - If Android says it's a *restricted setting*: go to Settings > Apps >
     Skip 15, tap the ⋮ menu top right, choose "Allow restricted settings",
     then try again.
4. Play something in Spotify and lock the phone. The Skip 15 notification
   shows below Spotify's player.

If it doesn't show on the lock screen, check Settings > Notifications >
Lock screen is set to show all notifications (some phones hide silent ones).

To skip by a different amount, change `SKIP_MS` in `SkipNotification.kt`.
