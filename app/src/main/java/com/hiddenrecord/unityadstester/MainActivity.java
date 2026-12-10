package com.hiddenrecord.unityadstester;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.*;
import com.unity3d.ads.*;
import com.unity3d.ads.IUnityAdsInitializationListener;
import com.unity3d.ads.IUnityAdsLoadListener;
import com.unity3d.ads.IUnityAdsShowListener;

public class MainActivity extends Activity {
    private static final int BG=Color.rgb(8,12,24), PANEL=Color.rgb(17,25,43), TEXT=Color.rgb(239,245,255), MUTED=Color.rgb(145,162,187), CYAN=Color.rgb(51,221,218), PURPLE=Color.rgb(143,103,255), GREEN=Color.rgb(87,220,151), RED=Color.rgb(255,104,124);
    private final Handler handler=new Handler(Looper.getMainLooper());
    private EditText gameIdField,adUnitField;
    private TextView statusText,statusDetail,countdownText,shownText,completeText,errorText,logText;
    private Button startButton,stopButton,loadButton,showButton;
    private boolean initialized=false,initializing=false,loaded=false,showing=false,cycleRunning=false;
    private int shown=0,completed=0,errors=0;
    private String currentGameId="",currentAdUnit="";
    private final Runnable nextAd=()->{if(cycleRunning) loadAd(true);};

    @Override public void onCreate(Bundle b){super.onCreate(b);buildUi();setStatus("READY","Enter your Android Game ID and Ad Unit ID.",CYAN);}
    @Override protected void onDestroy(){cycleRunning=false;handler.removeCallbacksAndMessages(null);super.onDestroy();}
    private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
    private GradientDrawable bg(int color,int radius,int stroke){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));if(stroke!=0)d.setStroke(dp(1),stroke);return d;}
    private TextView label(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    private LinearLayout panel(LinearLayout root,int marginTop){LinearLayout p=new LinearLayout(this);p.setOrientation(1);p.setPadding(dp(16),dp(16),dp(16),dp(16));p.setBackground(bg(PANEL,18,Color.rgb(34,49,75)));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(marginTop);root.addView(p,lp);return p;}
    private Button button(String s,int color,int fg){Button b=new Button(this);b.setText(s);b.setTextSize(12);b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);b.setTextColor(fg);b.setAllCaps(false);b.setBackground(bg(color,13,0));b.setStateListAnimator(null);return b;}
    private EditText field(String hint){EditText e=new EditText(this);e.setSingleLine(true);e.setTextSize(14);e.setTextColor(TEXT);e.setHintTextColor(MUTED);e.setHint(hint);e.setPadding(dp(12),0,dp(12),0);e.setBackground(bg(Color.rgb(10,17,31),11,Color.rgb(50,70,100)));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(48));p.topMargin=dp(6);e.setLayoutParams(p);return e;}
    private void buildUi(){
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(BG);
        LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(20),dp(24),dp(20),dp(28));scroll.addView(root);
        LinearLayout brand=new LinearLayout(this);brand.setGravity(Gravity.CENTER_VERTICAL);
        TextView icon=label("U",24,BG,true);icon.setGravity(Gravity.CENTER);icon.setBackground(bg(CYAN,14,0));brand.addView(icon,new LinearLayout.LayoutParams(dp(44),dp(44)));
        LinearLayout name=new LinearLayout(this);name.setOrientation(1);name.setPadding(dp(12),0,0,0);name.addView(label("UNITY LAB",11,CYAN,true));name.addView(label("ADS CONTROL CENTER",16,TEXT,true));brand.addView(name,new LinearLayout.LayoutParams(0,-2,1));
        TextView badge=label("TEST MODE",10,GREEN,true);badge.setPadding(dp(9),dp(7),dp(9),dp(7));badge.setBackground(bg(Color.rgb(18,57,54),20,Color.rgb(36,116,100)));brand.addView(badge);root.addView(brand);
        TextView title=label("Ad Session\nDashboard",30,TEXT,true);title.setPadding(0,dp(25),0,dp(6));root.addView(title);root.addView(label("Repeatable Unity SDK checks using test inventory.",13,MUTED,false));
        LinearLayout stat=panel(root,18);stat.addView(label("SESSION STATUS",10,MUTED,true));statusText=label("READY",13,CYAN,true);statusText.setPadding(0,dp(8),0,0);stat.addView(statusText);statusDetail=label("Enter your IDs to configure a test session.",12,TEXT,false);statusDetail.setPadding(0,dp(5),0,0);stat.addView(statusDetail);countdownText=label("NO ACTIVE SESSION",11,MUTED,true);countdownText.setPadding(0,dp(12),0,0);stat.addView(countdownText);
        LinearLayout stats=new LinearLayout(this);stats.setOrientation(0);LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,-2);sp.topMargin=dp(12);root.addView(stats,sp);shownText=statTile(stats,"ADS SHOWN",CYAN);completeText=statTile(stats,"COMPLETED",GREEN);errorText=statTile(stats,"ERRORS",RED);
        LinearLayout cfg=panel(root,14);cfg.addView(label("UNITY PROJECT",14,TEXT,true));TextView hint=label("Paste the Android IDs from your Unity Dashboard.",12,MUTED,false);hint.setPadding(0,dp(5),0,dp(12));cfg.addView(hint);
        cfg.addView(label("ANDROID GAME ID",10,MUTED,true));gameIdField=field("Paste Game ID");cfg.addView(gameIdField);
        TextView adLabel=label("REWARDED AD UNIT ID",10,MUTED,true);adLabel.setPadding(0,dp(12),0,0);cfg.addView(adLabel);adUnitField=field("Paste Ad Unit ID");cfg.addView(adUnitField);
        startButton=button("START TEST SESSION",CYAN,BG);LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,dp(52));bp.topMargin=dp(16);cfg.addView(startButton,bp);startButton.setOnClickListener(v->startCycle());
        stopButton=button("STOP SESSION",Color.rgb(65,40,62),Color.rgb(255,160,183));LinearLayout.LayoutParams xp=new LinearLayout.LayoutParams(-1,dp(48));xp.topMargin=dp(8);cfg.addView(stopButton,xp);stopButton.setEnabled(false);stopButton.setAlpha(.45f);stopButton.setOnClickListener(v->stopCycle("Session stopped by user."));
        LinearLayout manual=panel(root,14);manual.addView(label("MANUAL SDK CHECK",13,TEXT,true));TextView mh=label("Load or show one test ad without a repeat session.",12,MUTED,false);mh.setPadding(0,dp(5),0,dp(9));manual.addView(mh);
        loadButton=button("LOAD ONE TEST AD",PURPLE,Color.WHITE);manual.addView(loadButton,new LinearLayout.LayoutParams(-1,dp(44)));loadButton.setOnClickListener(v->manualLoad());
        showButton=button("SHOW LOADED TEST AD",Color.rgb(47,64,94),TEXT);LinearLayout.LayoutParams sh=new LinearLayout.LayoutParams(-1,dp(44));sh.topMargin=dp(8);manual.addView(showButton,sh);showButton.setEnabled(false);showButton.setAlpha(.45f);showButton.setOnClickListener(v->showAd(false));
        LinearLayout logs=panel(root,14);logs.addView(label("ACTIVITY LOG",13,TEXT,true));logText=label("• App ready. Test Mode is locked ON.\n",11,MUTED,false);logText.setPadding(0,dp(9),0,0);logs.addView(logText);
        TextView foot=label("TEST INVENTORY ONLY  •  NO AD CLICKS  •  NO PRODUCTION REVENUE",9,MUTED,true);foot.setGravity(Gravity.CENTER);foot.setPadding(0,dp(17),0,0);root.addView(foot);
        setContentView(scroll);
    }
    private TextView statTile(LinearLayout row,String title,int accent){LinearLayout tile=new LinearLayout(this);tile.setOrientation(1);tile.setPadding(dp(10),dp(12),dp(5),dp(12));tile.setBackground(bg(PANEL,14,Color.rgb(34,49,75)));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);if(row.getChildCount()>0)p.leftMargin=dp(7);row.addView(tile,p);tile.addView(label(title,9,MUTED,true));TextView val=label("0",22,accent,true);val.setPadding(0,dp(5),0,0);tile.addView(val);return val;}
    private void setStatus(String s,String detail,int color){statusText.setText(s);statusText.setTextColor(color);statusDetail.setText(detail);}
    private void log(String s){logText.append("• "+s+"\n");}
    private String gameId(){return gameIdField.getText().toString().trim();}
    private String adUnit(){return adUnitField.getText().toString().trim();}
    private boolean validate(){if(gameId().isEmpty()){setStatus("GAME ID REQUIRED","Paste your Android Game ID first.",RED);return false;}if(adUnit().isEmpty()){setStatus("AD UNIT REQUIRED","Paste your Rewarded Ad Unit ID first.",RED);return false;}return true;}
    private void startCycle(){if(cycleRunning||initializing||showing||!validate())return;currentGameId=gameId();currentAdUnit=adUnit();cycleRunning=true;startButton.setEnabled(false);startButton.setAlpha(.45f);stopButton.setEnabled(true);stopButton.setAlpha(1f);setStatus("STARTING TEST SESSION","Initializing Unity Ads with Test Mode enabled.",CYAN);log("Test session started. Test Mode ON.");initializeSdk();}
    private void stopCycle(String why){cycleRunning=false;handler.removeCallbacks(nextAd);startButton.setEnabled(true);startButton.setAlpha(1f);stopButton.setEnabled(false);stopButton.setAlpha(.45f);countdownText.setText("SESSION INACTIVE");setStatus("STOPPED",why,MUTED);log(why);}
    private void manualLoad(){if(!validate()||initializing||showing)return;currentGameId=gameId();currentAdUnit=adUnit();if(initialized)loadAd(false);else initializeSdk();}
    private void initializeSdk(){if(initialized){if(cycleRunning)loadAd(true);else loadAd(false);return;}if(initializing)return;initializing=true;UnityAds.initialize(getApplicationContext(),currentGameId,true,new IUnityAdsInitializationListener(){
        @Override public void onInitializationComplete(){runOnUiThread(()->{initializing=false;initialized=true;log("Unity SDK initialized (Test Mode ON).");if(cycleRunning)loadAd(true);else {setStatus("SDK INITIALIZED","Loading the requested test ad.",GREEN);loadAd(false);}});}
        @Override public void onInitializationFailed(UnityAds.UnityAdsInitializationError e,String msg){runOnUiThread(()->{initializing=false;errors++;updateStats();log("Initialization failed: "+e+" — "+msg);if(cycleRunning)stopCycle("Initialization failed. Check IDs and connection.");else setStatus("INIT ERROR",msg,RED);});}
    });}
    private void loadAd(boolean autoShow){if(!initialized||currentAdUnit.isEmpty())return;loaded=false;loadButton.setEnabled(false);showButton.setEnabled(false);setStatus("LOADING TEST AD","Requesting test inventory from Unity Ads.",PURPLE);UnityAds.load(currentAdUnit,new UnityAdsLoadOptions(),new IUnityAdsLoadListener(){
        @Override public void onUnityAdsAdLoaded(String placement){runOnUiThread(()->{loaded=true;loadButton.setEnabled(true);showButton.setEnabled(true);showButton.setAlpha(1f);log("Test ad loaded: "+placement);setStatus("TEST AD READY","Ad loaded successfully.",GREEN);if(autoShow&&cycleRunning)showAd(true);});}
        @Override public void onUnityAdsFailedToLoad(String placement,UnityAds.UnityAdsLoadError e,String msg){runOnUiThread(()->{loaded=false;errors++;updateStats();loadButton.setEnabled(true);log("Load failed: "+e+" — "+msg);if(autoShow&&cycleRunning)stopCycle("Test ad failed to load. Check the Ad Unit ID.");else setStatus("LOAD ERROR",msg,RED);});}
    });}
    private void showAd(boolean repeat){if(!loaded||showing)return;loaded=false;showing=true;showButton.setEnabled(false);showButton.setAlpha(.45f);loadButton.setEnabled(false);setStatus("TEST AD ON SCREEN","Use the ad's own SDK controls to close or complete it.",CYAN);UnityAds.show(this,currentAdUnit,new UnityAdsShowOptions(),new IUnityAdsShowListener(){
        @Override public void onUnityAdsShowFailure(String placement,UnityAds.UnityAdsShowError e,String msg){runOnUiThread(()->{showing=false;errors++;updateStats();loadButton.setEnabled(true);log("Show failed: "+e+" — "+msg);if(repeat&&cycleRunning)stopCycle("Unity SDK could not show the test ad.");else setStatus("SHOW ERROR",msg,RED);});}
        @Override public void onUnityAdsShowStart(String placement){runOnUiThread(()->{shown++;updateStats();log("Test ad presented: "+placement);setStatus("TEST AD PLAYING","The Unity Ads SDK controls the ad presentation.",CYAN);});}
        @Override public void onUnityAdsShowClick(String placement){runOnUiThread(()->log("SDK click callback received; no click automation is used."));}
        @Override public void onUnityAdsShowComplete(String placement,UnityAds.UnityAdsShowCompletionState state){runOnUiThread(()->{showing=false;if(state==UnityAds.UnityAdsShowCompletionState.COMPLETED)completed++;updateStats();loadButton.setEnabled(true);log("Ad ended. SDK completion state: "+state);if(repeat&&cycleRunning)countdown();else setStatus("AD SESSION ENDED","You can load another single test ad.",GREEN);});}
    });}
    private void countdown(){if(!cycleRunning)return;setStatus("NEXT TEST AD IN 3s","Previous test ad ended. Preparing the next test request.",CYAN);countdownText.setText("3");handler.postDelayed(()->{if(!cycleRunning)return;countdownText.setText("2");handler.postDelayed(()->{if(!cycleRunning)return;countdownText.setText("1");handler.postDelayed(nextAd,1000);},1000);},1000);}
    private void updateStats(){shownText.setText(String.valueOf(shown));completeText.setText(String.valueOf(completed));errorText.setText(String.valueOf(errors));}
}