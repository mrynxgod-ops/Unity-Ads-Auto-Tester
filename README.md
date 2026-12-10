# Unity Ads Test Tool (Android)

A small Android app for validating a Unity Ads integration using **Test Mode only**.

## Features
- Enter your Android Unity Game ID and Ad Unit ID.
- Initialize the Unity Ads SDK with `testMode = true` (hard-coded; there is no live-ad toggle).
- Load and show a test ad from inside this app.
- Read SDK callbacks for initialization, load, show, completion, skip, and errors.
- GitHub Actions builds a debug APK and uploads it as a workflow artifact.

## Important
This is an integration test utility, not an ad-viewing or revenue-generation bot. It does not click ads, create artificial impressions, automate ads in other apps, or force-close ads. Use it only to test your own Unity Ads integration. Test mode prevents test activity from affecting live ad metrics. See [Unity's Android SDK guide](https://docs.unity.com/en-us/ads-android/4.22.0/sdk-integration) and [API reference](https://docs.unity.com/en-us/grow/ads/android-sdk/android-api).

## Build the APK
1. Open the **Actions** tab in this repository.
2. Select **Build Android APK**.
3. Tap **Run workflow** (or push a commit to `main`).
4. Open the completed workflow run and download the `Unity-Ads-Test-Tool-debug` artifact.
5. Extract the ZIP to get `app-debug.apk`.

## Use
1. Install the APK on an Android device with internet access.
2. Enter the Android Game ID from your Unity Dashboard.
3. Enter the matching Ad Unit ID.
4. Tap **Initialize (Test Mode)**, then **Load Test Ad**, then **Show Test Ad**.

The app records completion and skip callbacks. It cannot force an ad to close; the SDK/ad controls that behavior.
