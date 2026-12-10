package com.hiddenrecord.unityadstester;

import android.app.Activity;
import android.os.Bundle;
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
    private Button loadButton, showButton;
    private boolean initialized = false, adLoaded = false;
    private int completed = 0, skipped = 0, failed = 0;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        buildUi();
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
        note.setText("Safe integration testing • Test Mode is always ON");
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

        Button init = button("1. INITIALIZE (TEST MODE)", root);
        init.setOnClickListener(v -> initializeAds());

        loadButton = button("2. LOAD TEST AD", root);
        loadButton.setEnabled(false);
        loadButton.setOnClickListener(v -> loadAd());

        showButton = button("3. SHOW TEST AD", root);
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
        log.setText("Ready. Enter your IDs to begin testing.\n");
        root.addView(log);

        TextView disclaimer = new TextView(this);
        disclaimer.setTextColor(Color.LTGRAY);
        disclaimer.setTextSize(11);
        disclaimer.setPadding(0, dp(18), 0, 0);
        disclaimer.setText("This app only tests ads integrated into this app using Unity's SDK. It does not click ads, generate artificial impressions, automate ads in other apps, or force-close ad screens.");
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

    private void initializeAds() {
        if (gameId().isEmpty()) { setStatus("Enter Game ID first"); return; }
        setStatus("Initializing in TEST MODE…");
        UnityAds.initialize(getApplicationContext(), gameId(), true, new IUnityAdsInitializationListener() {
            @Override public void onInitializationComplete() {
                runOnUiThread(() -> {
                    initialized = true; setStatus("Initialized • TEST MODE ON");
                    loadButton.setEnabled(true); append("Unity Ads initialized successfully in test mode.");
                });
            }
            @Override public void onInitializationFailed(UnityAds.UnityAdsInitializationError error, String message) {
                runOnUiThread(() -> {
                    setStatus("Initialization failed: " + message);
                    append("Init error: " + error + " / " + message);
                });
            }
        });
    }

    private void loadAd() {
        if (!initialized) { setStatus("Initialize first"); return; }
        if (adUnit().isEmpty()) { setStatus("Enter Ad Unit ID first"); return; }
        adLoaded = false; showButton.setEnabled(false); setStatus("Loading test ad…");
        UnityAds.load(adUnit(), new UnityAdsLoadOptions(), new IUnityAdsLoadListener() {
            @Override public void onUnityAdsAdLoaded(String placementId) {
                runOnUiThread(() -> {
                    adLoaded = true; showButton.setEnabled(true);
                    setStatus("Test ad loaded"); append("Loaded ad unit: " + placementId);
                });
            }
            @Override public void onUnityAdsFailedToLoad(String placementId, UnityAds.UnityAdsLoadError error, String message) {
                runOnUiThread(() -> {
                    setStatus("Load failed: " + message);
                    append("Load error: " + error + " / " + message);
                });
            }
        });
    }

    private void showAd() {
        if (!adLoaded) { setStatus("Load an ad first"); return; }
        adLoaded = false; showButton.setEnabled(false); setStatus("Showing test ad…");
        UnityAds.show(this, adUnit(), new UnityAdsShowOptions(), new IUnityAdsShowListener() {
            @Override public void onUnityAdsShowFailure(String placementId, UnityAds.UnityAdsShowError error, String message) {
                runOnUiThread(() -> {
                    failed++; updateCounts(); setStatus("Show failed: " + message);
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
                    if (state == UnityAds.UnityAdsShowCompletionState.COMPLETED) completed++; else skipped++;
                    updateCounts(); setStatus("Ad closed • " + state);
                    append("Ad closed with state: " + state);
                    loadButton.setEnabled(true);
                });
            }
        });
    }

    private void updateCounts() {
        countsView.setText("Completed: " + completed + "    Skipped: " + skipped + "    Failed: " + failed);
    }
}
