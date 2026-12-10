package com.hiddenrecord.unityadstester;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.graphics.Typeface;
import android.graphics.Color;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.content.res.ColorStateList;
import android.content.Context;
import android.content.Intent;
import android.media.projection.MediaProjectionManager;
import android.view.accessibility.AccessibilityManager;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.provider.Settings;

import com.unity3d.ads.UnityAds;
import com.unity3d.ads.UnityAdsLoadOptions;
import com.unity3d.ads.UnityAdsShowOptions;
import com.unity3d.ads.IUnityAdsInitializationListener;
import com.unity3d.ads.IUnityAdsLoadListener;
import com.unity3d.ads.IUnityAdsShowListener;

public class MainActivity extends Activity {
    private EditText gameIdInput, adUnitInput;
    private TextView status, log, countsView;
    private Button initButton, loadButton, showButton, mockButton, stopButton, accessibilityButton, screenCaptureButton;
    private TextView permissionStatus;
    private static final int SCREEN_CAPTURE_REQUEST = 7401;
    private boolean screenCaptureApproved = false;
    private boolean initialized = false, initializing = false, adLoaded = false, adShowing = false;
    private boolean mockRunning = false;
    private int completed = 0, skipped = 0, failed = 0, mockCount = 0;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private final Runnable mockCycle = new Runnable() {
        @Override public void run() {
            if (!mockRunning) return;
            setStatus("Mock Ad Playing…");
            append("Mock ad " + (mockCount + 1) + " started (simulation only).");
            handler.postDelayed(() -> {
                if (!mockRunning) return;
                mockCount++;
                setStatus("Mock Ad Auto-Closed • simulation");
                append("Mock ad " + mockCount + " auto-closed by mock player.");
                handler.postDelayed(this, 1200);
            }, 2000);
        }
    };

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        buildUi();
    }

    @Override protected void onDestroy() {
        mockRunning = false;
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density); }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22), dp(26), dp(22), dp(24));
        root.setBackgroundColor(Color.rgb(13, 18, 30));
        scroll.addView(root);

        TextView title = new TextView(this);
        title.setText("UNITY ADS\nTEST TOOL");
        title.setTextSize(27);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setTextColor(Color.WHITE);
        root.addView(title);

        TextView note = new TextView(this);
        note.setText("SDK integration testing • Test Mode is always ON");
        note.setTextColor(Color.rgb(90, 210, 170));
        note.setTextSize(14);
        note.setPadding(0, dp(8), 0, dp(22));
        root.addView(note);

        addLabel(root, "UNITY GAME ID");
        gameIdInput = input(root, "Paste your Android Game ID");
        addLabel(root, "AD UNIT ID");
        adUnitInput = input(root, "Paste your Ad Unit ID");

        status = new TextView(this);
        status.setText("Status: Not initialized");
        status.setTextColor(Color.WHITE);
        status.setTextSize(15);
        status.setPadding(0, dp(20), 0, dp(14));
        root.addView(status);

        permissionStatus = new TextView(this);
        permissionStatus.setTextColor(Color.rgb(180, 220, 230));
        permissionStatus.setTextSize(13);
        permissionStatus.setPadding(0, dp(14), 0, dp(4));
        root.addView(permissionStatus);
        accessibilityButton = button("OPEN ACCESSIBILITY SETTINGS", root);
        accessibilityButton.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        screenCaptureButton = button("REQUEST SCREEN CAPTURE PERMISSION", root);
        screenCaptureButton.setOnClickListener(v -> requestScreenCapture());
        updatePermissionStatus();

        initButton = button("INITIALIZE UNITY TEST SDK", root);
        initButton.setOnClickListener(v -> initializeAds());

        loadButton = button("LOAD ONE TEST AD", root);
        loadButton.setEnabled(false);
        loadButton.setOnClickListener(v -> loadAd());

        showButton = button("SHOW ONE TEST AD", root);
        showButton.setEnabled(false);
        showButton.setOnClickListener(v -> showAd());

        mockButton = button("START MOCK AUTO-CLOSE CYCLE", root);
        mockButton.setOnClickListener(v -> startMockCycle());

        stopButton = button("STOP MOCK CYCLE", root);
        stopButton.setEnabled(false);
        stopButton.setOnClickListener(v -> stopMockCycle());

        countsView = new TextView(this);
        countsView.setTextColor(Color.WHITE);
        countsView.setTextSize(14);
        countsView.setPadding(0, dp(18), 0, dp(8));
        countsView.setText("Completed: 0    Skipped: 0    Failed: 0    Mock: 0");
        root.addView(countsView);

        TextView logTitle = new TextView(this);
        logTitle.setText("ACTIVITY LOG");
        logTitle.setTextColor(Color.LTGRAY);
        logTitle.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        logTitle.setPadding(0, dp(14), 0, dp(8));
        root.addView(logTitle);

        log = new TextView(this);
        log.setTextColor(Color.rgb(205, 215, 225));
        log.setTextSize(12);
        log.setBackgroundColor(Color.rgb(25, 32, 43));
        log.setPadding(dp(12), dp(12), dp(12), dp(12));
        log.setText("Ready. Initialize SDK for one real test-ad session, or run Mock Auto-Close.\n");
        root.addView(log);

        TextView disclaimer = new TextView(this);
        disclaimer.setTextColor(Color.LTGRAY);
        disclaimer.setTextSize(11);
        disclaimer.setPadding(0, dp(18), 0, 0);
        disclaimer.setText("TEST MODE ONLY. Real ads are loaded and shown only by the Unity Ads SDK, one session at a time. The SDK controls presentation and closure. Mock mode simulates Play → Auto-Close → Next without displaying or clicking real ads.");
        root.addView(disclaimer);
        setContentView(scroll);
    }

    private void addLabel(LinearLayout root, String value) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextColor(Color.LTGRAY); t.setTextSize(12);
        t.setPadding(0, dp(10), 0, dp(6)); root.addView(t);
    }

    private EditText input(LinearLayout root, String hint) {
        EditText e = new EditText(this);
        e.setSingleLine(true); e.setTextColor(Color.WHITE);
        e.setHintTextColor(Color.GRAY); e.setHint(hint);
        e.setPadding(dp(12), dp(8), dp(12), dp(8));
        e.setBackgroundTintList(ColorStateList.valueOf(Color.rgb(90, 150, 190)));
        root.addView(e, new LinearLayout.LayoutParams(-1, dp(52)));
        return e;
    }

    private Button button(String label, LinearLayout root) {
        Button b = new Button(this); b.setText(label); b.setAllCaps(false);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(52));
        p.topMargin = dp(10); root.addView(b, p); return b;
    }

    private void setStatus(String s) { status.setText("Status: " + s); }
    private void append(String s) { log.append("• " + s + "\n"); }
    private String gameId() { return gameIdInput.getText().toString().trim(); }
    private String adUnit() { return adUnitInput.getText().toString().trim(); }

    @Override protected void onResume() {
        super.onResume();
        if (permissionStatus != null) updatePermissionStatus();
    }

    private void updatePermissionStatus() {
        AccessibilityManager manager = (AccessibilityManager) getSystemService(Context.ACCESSIBILITY_SERVICE);
        boolean enabled = false;
        if (manager != null) {
            String ownId = getPackageName() + "/" + PermissionStatusAccessibilityService.class.getName();
            for (AccessibilityServiceInfo info : manager.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)) {
                if (ownId.equals(info.getId())) enabled = true;
            }
        }
        permissionStatus.setText("PERMISSIONS\nAccessibility: " + (enabled ? "ON" : "OFF")
                + "\nScreen capture: " + (screenCaptureApproved ? "APPROVED (this session)" : "NOT APPROVED")
                + "\nAccessibility is status-only; it does not inspect or click ads.");
    }

    private void requestScreenCapture() {
        MediaProjectionManager manager = (MediaProjectionManager) getSystemService(Context.MEDIA_PROJECTION_SERVICE);
        if (manager != null) startActivityForResult(manager.createScreenCaptureIntent(), SCREEN_CAPTURE_REQUEST);
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == SCREEN_CAPTURE_REQUEST) {
            screenCaptureApproved = resultCode == RESULT_OK && data != null;
            updatePermissionStatus();
            append(screenCaptureApproved ? "Screen capture permission approved for this session." : "Screen capture permission was not granted.");
        }
    }

    private void initializeAds() {
        if (initialized || initializing) {
            setStatus(initialized ? "SDK already initialized" : "Initialization in progress");
            return;
        }
        if (gameId().isEmpty()) { setStatus("Enter Game ID first"); return; }
        initializing = true;
        initButton.setEnabled(false);
        setStatus("Initializing in TEST MODE…");
        UnityAds.initialize(getApplicationContext(), gameId(), true, new IUnityAdsInitializationListener() {
            @Override public void onInitializationComplete() {
                runOnUiThread(() -> {
                    initializing = false;
                    initialized = true;
                    initButton.setEnabled(true);
                    loadButton.setEnabled(true);
                    setStatus("Initialized • TEST MODE ON");
                    append("Unity Ads initialized successfully in test mode.");
                });
            }
            @Override public void onInitializationFailed(UnityAds.UnityAdsInitializationError error, String message) {
                runOnUiThread(() -> {
                    initializing = false;
                    initButton.setEnabled(true);
                    setStatus("Initialization failed: " + message);
                    append("Init error: " + error + " / " + message);
                });
            }
        });
    }

    private void loadAd() {
        if (!initialized) { setStatus("Initialize SDK first"); return; }
        if (adUnit().isEmpty()) { setStatus("Enter Ad Unit ID first"); return; }
        adLoaded = false;
        loadButton.setEnabled(false);
        showButton.setEnabled(false);
        setStatus("Loading one test ad…");
        UnityAds.load(adUnit(), new UnityAdsLoadOptions(), new IUnityAdsLoadListener() {
            @Override public void onUnityAdsAdLoaded(String placementId) {
                runOnUiThread(() -> {
                    adLoaded = true;
                    loadButton.setEnabled(true);
                    showButton.setEnabled(true);
                    setStatus("Test ad loaded");
                    append("Loaded ad unit: " + placementId);
                });
            }
            @Override public void onUnityAdsFailedToLoad(String placementId, UnityAds.UnityAdsLoadError error, String message) {
                runOnUiThread(() -> {
                    adLoaded = false;
                    failed++;
                    updateCounts();
                    loadButton.setEnabled(true);
                    setStatus("Load failed: " + message);
                    append("Load error: " + error + " / " + message);
                });
            }
        });
    }

    private void showAd() {
        if (!adLoaded || adShowing) { setStatus("No loaded test ad available"); return; }
        adLoaded = false;
        adShowing = true;
        showButton.setEnabled(false);
        loadButton.setEnabled(false);
        setStatus("Showing test ad…");
        UnityAds.show(this, adUnit(), new UnityAdsShowOptions(), new IUnityAdsShowListener() {
            @Override public void onUnityAdsShowFailure(String placementId, UnityAds.UnityAdsShowError error, String message) {
                runOnUiThread(() -> {
                    adShowing = false;
                    failed++;
                    updateCounts();
                    loadButton.setEnabled(true);
                    setStatus("Show failed: " + message);
                    append("Show error: " + error + " / " + message);
                });
            }
            @Override public void onUnityAdsShowStart(String placementId) {
                runOnUiThread(() -> { setStatus("Test ad is playing"); append("Ad started: " + placementId); });
            }
            @Override public void onUnityAdsShowClick(String placementId) {
                runOnUiThread(() -> append("SDK reported ad click callback."));
            }
            @Override public void onUnityAdsShowComplete(String placementId, UnityAds.UnityAdsShowCompletionState state) {
                runOnUiThread(() -> {
                    adShowing = false;
                    if (state == UnityAds.UnityAdsShowCompletionState.COMPLETED) completed++; else skipped++;
                    updateCounts();
                    loadButton.setEnabled(true);
                    setStatus("Ad show ended • " + state);
                    append("Unity SDK reported show completion state: " + state);
                });
            }
        });
    }

    private void startMockCycle() {
        if (mockRunning) return;
        mockRunning = true;
        mockCount = 0;
        mockButton.setEnabled(false);
        stopButton.setEnabled(true);
        setStatus("Mock auto-close cycle running");
        append("Mock cycle started. No real ads are displayed or clicked.");
        handler.post(mockCycle);
    }

    private void stopMockCycle() {
        mockRunning = false;
        handler.removeCallbacks(mockCycle);
        mockButton.setEnabled(true);
        stopButton.setEnabled(false);
        setStatus("Mock cycle stopped");
        append("Mock cycle stopped by user.");
        updateCounts();
    }

    private void updateCounts() {
        countsView.setText("Completed: " + completed + "    Skipped: " + skipped + "    Failed: " + failed + "    Mock: " + mockCount);
    }
}
