package io.github.luckylunch6727.twitch.patches.misc.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral

/**
 * Render method of the settings menu (the menu opened from the profile avatar).
 * It clears the account settings container and inflates one `settings_menu_group` per group.
 */
internal object SettingsMenuRenderFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ltv/twitch/android/core/mvp/viewdelegate/ViewDelegateState;"),
    filters = listOf(
        methodCall(definingClass = "Landroid/view/ViewGroup;", name = "removeAllViews"),
        resourceLiteral(ResourceType.LAYOUT, "settings_menu_group"),
    ),
)
