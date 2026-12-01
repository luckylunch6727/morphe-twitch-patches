package io.github.luckylunch6727.twitch.extension.settings;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

import io.github.luckylunch6727.twitch.extension.shared.Features;
import io.github.luckylunch6727.twitch.extension.shared.Logger;
import io.github.luckylunch6727.twitch.extension.shared.Settings;
import io.github.luckylunch6727.twitch.extension.shared.Utils;

import static io.github.luckylunch6727.twitch.extension.shared.Utils.str;

/**
 * Settings screen built in code, so the patches do not need to add any app resources.
 */
public final class SettingsDialog {
    private SettingsDialog() {
    }

    public static void show(Context context) {
        try {
            Settings.init(context);
            LinearLayout content = new LinearLayout(context);
            content.setOrientation(LinearLayout.VERTICAL);
            int padding = Utils.dp(context, 20);
            content.setPadding(padding, Utils.dp(context, 8), padding, Utils.dp(context, 8));

            boolean any = false;

            if (Features.hideLandscapeChat()) {
                any = true;
                addHeader(content, str("横画面のチャット", "Landscape chat"));
                addSwitch(content, str("横画面でチャットを隠す", "Hide chat in landscape"),
                        str("横に並ぶチャット、重ねて表示するチャット、入力欄、チャットボタンを出しません。縦画面は変わりません。",
                                "Hides column chat, overlaid chat, chat input and the chat button. Portrait is not changed."),
                        Settings.HIDE_LANDSCAPE_CHAT);
            }

            if (Features.danmaku()) {
                any = true;
                addHeader(content, str("弾幕", "Danmaku chat"));
                addSwitch(content, str("弾幕を表示する", "Show danmaku"),
                        str("チャットに匿名で接続し、メッセージを右から左へ流します。",
                                "Connects to chat anonymously and scrolls messages from right to left."),
                        Settings.DANMAKU_ENABLED);
                addSwitch(content, str("縦画面でも流す", "Also in portrait"), null, Settings.DANMAKU_IN_PORTRAIT);
                addSlider(content, str("文字サイズ", "Text size"), "sp", Settings.DANMAKU_TEXT_SIZE_SP);
                addSlider(content, str("速度", "Speed"), "%", Settings.DANMAKU_SPEED_PERCENT);
                addSlider(content, str("不透明度", "Opacity"), "%", Settings.DANMAKU_OPACITY_PERCENT);
                addChoice(content, str("表示領域", "Area"), Settings.DANMAKU_AREA, new String[]{
                        str("全体", "Whole player"),
                        str("上半分", "Top half"),
                        str("上1/3", "Top third"),
                });
                addSlider(content, str("最大同時表示数", "Max messages on screen"), "", Settings.DANMAKU_MAX_COUNT);
            }

            if (!any) {
                addDescription(content, str("このパッチ集の機能が1つも適用されていません。",
                        "No feature of this patch bundle is applied."));
            }

            ScrollView scroll = new ScrollView(context);
            scroll.addView(content);

            new AlertDialog.Builder(context)
                    .setTitle(str("Morphe Twitch パッチ", "Morphe Twitch patches"))
                    .setView(scroll)
                    .setPositiveButton(str("閉じる", "Close"), null)
                    .show();
        } catch (Throwable t) {
            Logger.e("Could not show settings", t);
        }
    }

    private static void addHeader(LinearLayout parent, String text) {
        Context context = parent.getContext();
        TextView header = new TextView(context);
        header.setText(text);
        header.setTypeface(Typeface.DEFAULT_BOLD);
        header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        header.setPadding(0, Utils.dp(context, 16), 0, Utils.dp(context, 4));
        parent.addView(header);
    }

    private static void addDescription(LinearLayout parent, String text) {
        Context context = parent.getContext();
        TextView description = new TextView(context);
        description.setText(text);
        description.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        description.setAlpha(0.7f);
        description.setPadding(0, 0, 0, Utils.dp(context, 8));
        parent.addView(description);
    }

    private static void addSwitch(LinearLayout parent, String title, String description,
                                  Settings.BooleanSetting setting) {
        Context context = parent.getContext();
        Switch toggle = new Switch(context);
        toggle.setText(title);
        toggle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        toggle.setMinHeight(Utils.dp(context, 48));
        toggle.setChecked(setting.get());
        toggle.setOnCheckedChangeListener((button, checked) -> setting.set(checked));
        parent.addView(toggle, matchWidth());
        if (description != null) addDescription(parent, description);
    }

    private static void addSlider(LinearLayout parent, String title, String unit, Settings.IntSetting setting) {
        Context context = parent.getContext();
        TextView label = new TextView(context);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        label.setPadding(0, Utils.dp(context, 8), 0, 0);
        label.setText(title + ": " + setting.get() + unit);
        parent.addView(label);

        SeekBar bar = new SeekBar(context);
        bar.setMax(setting.max - setting.min);
        bar.setProgress(setting.get() - setting.min);
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                label.setText(title + ": " + (progress + setting.min) + unit);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                setting.set(seekBar.getProgress() + setting.min);
            }
        });
        parent.addView(bar, matchWidth());
    }

    private static void addChoice(LinearLayout parent, String title, Settings.IntSetting setting, String[] labels) {
        Context context = parent.getContext();
        TextView label = new TextView(context);
        label.setText(title);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        label.setPadding(0, Utils.dp(context, 8), 0, 0);
        parent.addView(label);

        RadioGroup group = new RadioGroup(context);
        group.setOrientation(RadioGroup.HORIZONTAL);
        for (int i = 0; i < labels.length; i++) {
            RadioButton button = new RadioButton(context);
            button.setId(View.generateViewId());
            button.setText(labels[i]);
            button.setTag(i);
            group.addView(button);
            if (setting.get() == i) button.setChecked(true);
        }
        group.setOnCheckedChangeListener((radioGroup, checkedId) -> {
            View checked = radioGroup.findViewById(checkedId);
            if (checked != null && checked.getTag() instanceof Integer) {
                setting.set((Integer) checked.getTag());
            }
        });
        parent.addView(group, matchWidth());
    }

    private static LinearLayout.LayoutParams matchWidth() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }
}
