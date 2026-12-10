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

import com.unity3d.ads.UnityAds;
import com.unity3d.ads.UnityAdsLoadOptions;
import com.unity3d.ads.UnityAdsShowOptions;
import com.unity3d.ads.IUnityAdsInitializationListener;
import com.unity3d.ads.IUnityAdsLoadListener;
import com.unity3d.ads.IUnityAdsShowListener;

public class MainActivity extends Activity {
    private EditText gameIdInput, adUnitInput;
    private TextView status, log, countsView;
    private Button loadButton, showButton, startButton, stopButton;
    private boolean initialized = false, initializing = false, adLoaded = false;
    private boolean autoRunning = false, adShowing = false;
    private int completed = 0, skipped = 0, failed = 0, mockCount = 0;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable nextCycle = () -> {
        if (autoRunning && !adShowing) loadAd();
    };
    private final Runnable mockPlay = new Runnable() {
        @Override public void run() {
            if (!autoRunning) return;
            setStatus("Mock Ad Playing…");
            append("Mock ad " + (mockCount + 1) + " started (simulation only).");
            handler.postDelayed(() -> {
                if (!autoRunning) return;
                mockCount++;
                setStatus("Mock Ad Auto-Closed • simulation");
                append("Mock ad " + mockCount + " auto-closed by the mock player.");
                handler.postDelayed(this, 1200);
            }, 2000);
        }
    };

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        buildUi();
    }

    @Override protected void onDestroy() {
        autoRunning = false;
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
        title.setText("UNITY ADS\\nTEST TOOL");
        title.setTextSize(27);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setTextColor(Color.WHITE);
        root.addView(title);

        TextView note = new TextView(this);
        note.setText("Automated integration testing • Test Mode is always ON");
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

        startButton = button("INITIALIZE UNITY TEST SDK", root);
        startButton.setOnClickListener(v -> startAutoTest());

        Button mockButton = button("START MOCK AUTO-CLOSE CYCLE", root);
        mockButton.setOnClickListener(v -> startMockCycle());

        stopButton = button("STOP TEST", root);
        stopButton.setEnabled(false);
        stopButton.setOnClickListener(v -> stopAutoTest());

        loadButton = button("LOAD ONE TEST AD (MANUAL)", root);
        loadButton.setEnabled(false);
        loadButton.setOnClickListener(v -> loadAd());

        showButton = button("SHOW ONE TEST AD (MANUAL)", root);
        showButton.setEnabled(false);
        showButton.setOnClickListener(v -> showAd());

        countsView = new TextView(this);
        countsView.setTextColor(Color.WHITE);
        countsView.setTextSize(14);
        countsView.setPadding(0, dp(18), 0, dp(8));
        countsView.setText("Completed: 0    Skipped: 0    Failed: 0");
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
        log.setText("Ready. Initialize the SDK for one real test-ad session, or run the mock cycle.\\n");
        root.addView(log);

        TextView disclaimer = new TextView(this);
        disclaimer.setTextColor(Color.LTGRAY);
        disclaimer.setTextSize(11);
        disclaimer.setPadding(0, dp(18), 0, 0);
        disclaimer.setText("TEST MODE ONLY. This tool tests Unity Ads integrated into this app through the SDK. It does not automate ads in other apps, click ad creatives, or force-close ad screens. The Unity Ads SDK controls ad presentation and closure. Repeated test playback may be limited by the SDK or test inventory.");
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
    private void append(String s) { log.append("• " + s + "\\n"); }
    private String gameId() { return gameIdInput.getText().toString().trim(); }
    private String adUnit() { return adUnitInput.getText().toString().trim(); }

    private void startAutoTest() {
        if (autoRunning || initializing) return;
        if (gameId().isEmpty() || adUnit().isEmpty()) {
            setStatus("Enter both Game ID and Ad Unit ID first");
            return;
        }
        autoRunning = true;
        startButton.setEnabled(false);
        stopButton.setEnabled(true);
        loadButton.setEnabled(false);
        showButton.setEnabled(false);
        append("Automatic TEST MODE cycle started.");
        if (initialized) {
            setStatus("Auto test running • loading first test ad");
            loadAd();
        } else {
            initializeAds();
        }
    }

    private void stopAutoTest() {
        autoRunning = false;
        handler.removeCallbacks(nextCycle);
        startButton.setEnabled(true);
        stopButton.setEnabled(false);
        setStatus("Auto test stopped");
        append("Stopped by user. No further test ads will be loaded or shown.");
    }

    private void initializeAds() {
        if (gameId().isEmpty()) { setStatus("Enter Game ID first"); return; }
        if (initializing) return;
        initializing = true;
        setStatus("Initializing in TEST MODE…");
        UnityAds.initialize(getApplicationContext(), gameId(), true, new IUnityAdsInitializationListener() {
            @Override public void onInitializationComplete() {
                runOnUiThread(() -> {
                    initializing = false;
                    initialized = true;
                    setStatus("Initialized • TEST MODE ON");
                    append("Unity Ads initialized successfully in test mode.");
                    startButton.setEnabled(true);\n                    loadButton.setEnabled(true);
                });
            }
            @Override public void onInitializationFailed(UnityAds.UnityAdsInitializationError error, String message) {
                runOnUiThread(() -> {
                    initializing = false;
                    setStatus("Initialization failed: " + message);
                    append("Init error: " + error + " / " + message);
                    startButton.setEnabled(true);\n                    if (autoRunning) stopAutoTest();
                });
            }
        });
    }

    private void loadAd() {
        if (!initialized) { setStatus("Initialize first"); return; }
        if (adUnit().isEmpty()) { setStatus("Enter Ad Unit ID first"); if (autoRunning) stopAutoTest(); return; }
        adLoaded = false;
        showButton.setEnabled(false);
        loadButton.setEnabled(false);
        setStatus(autoRunning ? "Loading next TEST ad…" : "Loading test ad…");
        UnityAds.load(adUnit(), new UnityAdsLoadOptions(), new IUnityAdsLoadListener() {
            @Override public void onUnityAdsAdLoaded(String placementId) {
                runOnUiThread(() -> {
                    adLoaded = true;
                    setStatus("Test ad loaded");
                    append("Loaded ad unit: " + placementId);
                    if (autoRunning) showAd(); else showButton.setEnabled(true);
                });
            }
            @Override public void onUnityAdsFailedToLoad(String placementId, UnityAds.UnityAdsLoadError error, String message) {
                runOnUiThread(() -> {
                    adLoaded = false;
                    failed++;
                    updateCounts();
                    setStatus("Load failed: " + message);
                    append("Load error: " + error + " / " + message);
                    if (autoRunning) {
                        append("Retrying in 10 seconds if test mode remains active.");
                        handler.removeCallbacks(nextCycle);
                        handler.postDelayed(nextCycle, 10000);
                    } else {
                        loadButton.setEnabled(true);
                    }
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
                    setStatus("Show failed: " + message);
                    append("Show error: " + error + " / " + message);
                    if (autoRunning) {
                        append("Retrying in 10 seconds.");
                        handler.removeCallbacks(nextCycle);
                        handler.postDelayed(nextCycle, 10000);
                    } else {
                        loadButton.setEnabled(true);
                    }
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
                    setStatus("Ad closed by SDK • " + state);
                    append("Ad closed by Unity SDK with state: " + state);
                    if (autoRunning) {
                        setStatus("Next test ad in 3 seconds…");
                        handler.removeCallbacks(nextCycle);
                        handler.postDelayed(nextCycle, 3000);
                    } else {
                        loadButton.setEnabled(true);
                    }
                });
            }
        });
    }

    private void updateCounts() {
        countsView.setText("Completed: " + completed + "    Skipped: " + skipped + "    Failed: " + failed);
    }
}
