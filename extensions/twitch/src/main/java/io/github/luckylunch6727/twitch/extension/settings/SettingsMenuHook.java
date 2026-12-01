package io.github.luckylunch6727.twitch.extension.settings;

import android.content.Context;
import android.content.res.TypedArray;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import io.github.luckylunch6727.twitch.extension.shared.Logger;
import io.github.luckylunch6727.twitch.extension.shared.Settings;
import io.github.luckylunch6727.twitch.extension.shared.Utils;

@SuppressWarnings("unused")
public final class SettingsMenuHook {
    private static final String ENTRY_TAG = "morphe_twitch_settings_entry";

    private SettingsMenuHook() {
    }

    /**
     * Injection point. Called after the app has filled the settings menu.
     */
    public static void addEntry(ViewGroup container) {
        try {
            if (container == null || container.findViewWithTag(ENTRY_TAG) != null) return;
            Context context = container.getContext();
            Settings.init(context);

            ViewGroup group = inflateGroup(context, container);
            TextView row = new TextView(context);
            row.setTag(ENTRY_TAG);
            row.setText(Utils.str("Morphe Twitch パッチの設定", "Morphe Twitch patches settings"));
            row.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinHeight(Utils.dp(context, 56));
            int horizontal = Utils.dp(context, 16);
            row.setPadding(horizontal, 0, horizontal, 0);
            applyThemeStyle(context, row);
            row.setOnClickListener(v -> SettingsDialog.show(v.getContext()));

            group.addView(row, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            container.addView(group);
        } catch (Throwable t) {
            Logger.e("Could not add the settings entry", t);
        }
    }

    /** Uses the app's own group layout so the row looks like the other groups. */
    private static ViewGroup inflateGroup(Context context, ViewGroup container) {
        int layout = Utils.resourceId(context, "layout", "settings_menu_group");
        if (layout != 0) {
            View view = LayoutInflater.from(context).inflate(layout, container, false);
            if (view instanceof ViewGroup) return (ViewGroup) view;
        }
        LinearLayout fallback = new LinearLayout(context);
        fallback.setOrientation(LinearLayout.VERTICAL);
        return fallback;
    }

    private static void applyThemeStyle(Context context, TextView row) {
        TypedArray attributes = context.obtainStyledAttributes(new int[]{
                android.R.attr.textColorPrimary,
                android.R.attr.selectableItemBackground,
        });
        try {
            if (attributes.hasValue(0)) row.setTextColor(attributes.getColorStateList(0));
            row.setBackground(attributes.getDrawable(1));
        } finally {
            attributes.recycle();
        }
    }
}
