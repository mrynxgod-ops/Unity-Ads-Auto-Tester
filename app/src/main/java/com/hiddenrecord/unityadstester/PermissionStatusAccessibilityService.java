package com.hiddenrecord.unityadstester;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;

/** Status-only service. It never reads screen content or interacts with UI. */
public class PermissionStatusAccessibilityService extends AccessibilityService {
    @Override public void onAccessibilityEvent(AccessibilityEvent event) {
        // Intentionally empty: used only to expose the user's enabled/disabled setting.
    }
    @Override public void onInterrupt() { }
}