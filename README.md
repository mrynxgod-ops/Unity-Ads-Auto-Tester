# Unity Lab — Ads Test Dashboard (Android)

A neon-dark Android utility for testing your own Unity Ads integration with Unity Ads SDK 4.22.0.

## Features
- Android Game ID and Rewarded Ad Unit ID fields.
- Neon dashboard with session status, counters and activity log.
- Start / Stop test session.
- Unity Ads initialization with Test Mode hard-coded to ON.
- Loads and presents test inventory through the Unity Ads SDK.
- When the SDK reports that an ad has ended, waits 3 seconds and requests the next test ad while the test session remains active.
- Manual single-ad load/show controls.

## Test-only behavior
This app initializes Unity Ads with `testMode = true`. It has no production-ad toggle, automated ad clicking, accessibility-based screen interaction, screen capture, or forced ad dismissal. The Unity SDK and its ad UI control presentation and close/completion flow. The repeat cycle is for test inventory and integration QA only; stop it at any time.

Do not use this tool to generate artificial production impressions or revenue.

## Build APK
GitHub Actions builds `app-debug.apk` on each push to `main`.
1. Open the repository Actions tab.
2. Select the latest **Build Android APK** run.
3. Wait for a green successful status.
4. Download artifact **Unity-Ads-Test-Tool-debug** and extract `app-debug.apk`.

## Setup
1. In Unity Dashboard, copy your Android Game ID and matching Rewarded Ad Unit ID.
2. Install the APK on an Android test device with internet access.
3. Paste both IDs and tap **START TEST SESSION**.
4. Use the ad's own controls to close or complete each test ad. When the SDK sends its completion callback, the next test ad is requested after a 3-second countdown.

The app does not click ads or automate production-ad viewing.
