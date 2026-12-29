# AATube

By John & ChatGPT

A small Android WebView app for browsing mobile YouTube. The optional filter blocks selected ad domains, hides sponsored cards and tries to skip eligible ads. Some ads may still play. Turn the filter off if playback breaks.

## First release

Download AATube.apk from Releases and open it on your Android phone (Android 8 or newer). It uses the same package and signing certificate as Cove. The only requested permission is internet access.

## Testing

Check playback, fullscreen, Back and the filter toggle on the phone. For the experimental parked launcher, connect by USB while parked and look for AATube in Android Auto. Android Auto may omit sideloaded video apps even on Android 15 or later. Phone and car playback are unverified.

## Build on Windows

Place Corretto 17 in jdk17.0.21_1, Android SDK Platform 35 in android-35 and Android Build Tools 35 in android-15 at the repository root. Set the COVE_PASS environment variable to a private keystore password and run ./build.ps1 in PowerShell. The script creates player.jks if missing and writes AATube.apk in the repository root. Keep the keystore and password private. A new key cannot update the original signed release.
