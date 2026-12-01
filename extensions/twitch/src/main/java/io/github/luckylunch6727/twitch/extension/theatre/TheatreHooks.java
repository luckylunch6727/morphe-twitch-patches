package io.github.luckylunch6727.twitch.extension.theatre;

import android.view.View;

import io.github.luckylunch6727.twitch.extension.danmaku.DanmakuController;
import io.github.luckylunch6727.twitch.extension.shared.Features;
import io.github.luckylunch6727.twitch.extension.shared.Logger;
import io.github.luckylunch6727.twitch.extension.shared.Settings;

/**
 * Injection points in the theatre (the player screen). Every method catches everything,
 * so a problem in this code can never crash the app.
 */
@SuppressWarnings("unused")
public final class TheatreHooks {
    private TheatreHooks() {
    }

    /**
     * Injection point. Called while rendering the theatre, with the orientation of the rendered state.
     *
     * @return If the chat must be rendered as hidden.
     */
    public static boolean shouldHideLandscapeChat(boolean isPortrait) {
        try {
            return !isPortrait && Features.hideLandscapeChat() && Settings.HIDE_LANDSCAPE_CHAT.get();
        } catch (Throwable t) {
            Logger.e("shouldHideLandscapeChat failed", t);
            return false;
        }
    }

    /**
     * Injection point. Called after the theatre was rendered.
     *
     * @param root Root view of the theatre layout (contains player_pane and the chat containers).
     */
    public static void afterRender(View root, boolean isPortrait) {
        if (root == null) return;
        try {
            Settings.init(root.getContext());
            if (Features.hideLandscapeChat()) {
                LandscapeChatHider.apply(root, isPortrait);
            }
        } catch (Throwable t) {
            Logger.e("Hide landscape chat failed", t);
        }
        try {
            if (Features.danmaku()) {
                DanmakuController.get().onTheatreRender(root, isPortrait);
            }
        } catch (Throwable t) {
            Logger.e("Danmaku render hook failed", t);
        }
    }

    /**
     * Injection point. Called after the player overlay set up the landscape chat mode button.
     */
    public static void onChatModeButtonBound(View button) {
        try {
            if (button != null && Features.hideLandscapeChat()) {
                Settings.init(button.getContext());
                LandscapeChatHider.applyToChatModeButton(button);
            }
        } catch (Throwable t) {
            Logger.e("onChatModeButtonBound failed", t);
        }
    }

    /**
     * Injection point. Start of TheatreModeFragment.onViewCreated().
     */
    public static void onTheatreViewCreated(Object fragment, View view) {
        try {
            if (view != null) Settings.init(view.getContext());
            if (Features.danmaku()) DanmakuController.get().onTheatreViewCreated(fragment);
        } catch (Throwable t) {
            Logger.e("onTheatreViewCreated failed", t);
        }
    }

    /**
     * Injection point. Start of TheatreModeFragment.onDestroyView().
     */
    public static void onTheatreViewDestroyed(Object fragment) {
        try {
            if (Features.danmaku()) DanmakuController.get().onTheatreViewDestroyed(fragment);
        } catch (Throwable t) {
            Logger.e("onTheatreViewDestroyed failed", t);
        }
    }
}
