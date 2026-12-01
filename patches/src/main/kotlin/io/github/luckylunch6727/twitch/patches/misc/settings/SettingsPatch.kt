package io.github.luckylunch6727.twitch.patches.misc.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.addMethod
import com.android.tools.smali.dexlib2.Opcode
import io.github.luckylunch6727.twitch.patches.shared.Constants.SETTINGS_MENU_HOOK_CLASS
import io.github.luckylunch6727.twitch.patches.shared.sharedExtensionPatch

/**
 * Adds a row to the app's settings menu that opens the settings of this patch bundle.
 * Internal patch, shown to users only through the feature patches that depend on it.
 */
val settingsPatch = bytecodePatch {
    dependsOn(sharedExtensionPatch)

    execute {
        SettingsMenuRenderFingerprint.let { fingerprint ->
            val containerField = fingerprint.originalClassDef.fields
                .singleOrNull { it.type == "Landroid/view/ViewGroup;" }
                ?: throw PatchException("Settings menu container field not found")

            val helper = fingerprint.classDef.addMethod(
                name = "patch_addSettingsEntry",
                smali = """
                    iget-object v0, p0, $containerField
                    invoke-static { v0 }, $SETTINGS_MENU_HOOK_CLASS->addEntry(Landroid/view/ViewGroup;)V
                    return-void
                """,
            )

            fingerprint.method.apply {
                // Add the row after the app has filled the menu, on every return path.
                val returnIndices = implementation!!.instructions
                    .mapIndexedNotNull { index, instruction ->
                        index.takeIf { instruction.opcode == Opcode.RETURN_VOID }
                    }
                if (returnIndices.isEmpty()) throw PatchException("No return in settings menu render")

                returnIndices.asReversed().forEach { index ->
                    addInstruction(index, "invoke-virtual { p0 }, $helper")
                }
            }
        }
    }
}
