package com.example.fontoverlay;

import android.accessibilityservice.AccessibilityService;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.FrameLayout;
import android.widget.TextView;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.widget.TextViewCompat;

public class FontOverlayService extends AccessibilityService {
    private WindowManager windowManager;
    private FrameLayout overlayContainer;
    private Typeface customFont;

    @Override
    public void onServiceConnected() {
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        customFont = ResourcesCompat.getFont(this, R.font.cooljazz);

        overlayContainer = new FrameLayout(this);
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE |
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.START;
        windowManager.addView(overlayContainer, params);
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (overlayContainer == null) return;
        AccessibilityNodeInfo rootNode = getRootInActiveWindow();
        if (rootNode == null) return;

        overlayContainer.removeAllViews();
        drawTextNodes(rootNode);
    }

    private void drawTextNodes(AccessibilityNodeInfo node) {
        if (node == null) return;

        if (node.getText() != null && node.getText().length() > 0 && node.isVisibleToUser()) {
            Rect bounds = new Rect();
            node.getBoundsInScreen(bounds);

            if (bounds.width() > 0 && bounds.height() > 0) {
                TextView tv = new TextView(this);
                tv.setText(node.getText().toString());
                tv.setBackgroundColor(Color.BLACK);
                tv.setTextColor(Color.WHITE);
                if (customFont != null) tv.setTypeface(customFont);

                TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(
                        tv, 6, 40, 1, TypedValue.COMPLEX_UNIT_SP);

                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                        bounds.width(), bounds.height());
                lp.leftMargin = bounds.left;
                lp.topMargin = bounds.top;
                overlayContainer.addView(tv, lp);
            }
        }

        for (int i = 0; i < node.getChildCount(); i++) {
            drawTextNodes(node.getChild(i));
        }
    }

    @Override
    public void onInterrupt() {}

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (windowManager != null && overlayContainer != null) {
            windowManager.removeView(overlayContainer);
        }
    }
}
