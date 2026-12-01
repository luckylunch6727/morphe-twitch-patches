package io.github.luckylunch6727.twitch.patches.theatre

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.addMethod
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.luckylunch6727.twitch.patches.shared.Constants.THEATRE_HOOKS_CLASS
import io.github.luckylunch6727.twitch.patches.shared.sharedExtensionPatch

private const val BASE_VIEW_DELEGATE_CLASS = "Ltv/twitch/android/core/mvp/viewdelegate/BaseViewDelegate;"
private const val VIEW_DELEGATE_STATE_CLASS = "Ltv/twitch/android/core/mvp/viewdelegate/ViewDelegateState;"

/** `isPortrait` field of `TheatreViewState`, such as `Ldd40;->a:Z`. */
internal fun BytecodePatchContext.theatreIsPortraitField(): FieldReference =
    TheatreViewStateToStringFingerprint.instructionMatches[1].fieldReference

/**
 * Calls `TheatreHooks.afterRender(View root, boolean isPortrait)` every time the theatre is rendered.
 * The call is added to the bridge method that the presenter calls, right after the real render method.
 */
val theatreRenderHookPatch = bytecodePatch {
    dependsOn(sharedExtensionPatch)

    execute {
        val isPortraitField = theatreIsPortraitField()
        val stateType = TheatreViewStateToStringFingerprint.originalClassDef.type

        // The root view of a view delegate. It is the only View field of BaseViewDelegate.
        val rootViewField = classDefBy(BASE_VIEW_DELEGATE_CLASS).fields
            .singleOrNull { it.type == "Landroid/view/View;" }
            ?: throw PatchException("BaseViewDelegate root view field not found")

        val renderMethod = TheatreRenderFingerprint.originalMethod
        val delegateClass = TheatreRenderFingerprint.classDef

        val helper = delegateClass.addMethod(
            name = "patch_afterRender",
            parameters = listOf(stateType),
            smali = """
                iget-object v0, p0, $rootViewField
                iget-boolean v1, p1, $isPortraitField
                invoke-static { v0, v1 }, $THEATRE_HOOKS_CLASS->afterRender(Landroid/view/View;Z)V
                return-void
            """,
        )

        // Bridge method: v(ViewDelegateState) { check-cast; invoke-virtual render; return-void }
        val bridge = delegateClass.methods.singleOrNull { method ->
            method.parameterTypes.map { it.toString() } == listOf(VIEW_DELEGATE_STATE_CLASS) &&
                method.implementation?.instructions?.any { instruction ->
                    instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                        instruction.getReference<MethodReference>()?.let {
                            it.name == renderMethod.name && it.parameterTypes.map { p -> p.toString() } == listOf(stateType)
                        } == true
                } == true
        } ?: throw PatchException("Theatre render bridge method not found")

        bridge.apply {
            val instructions = implementation!!.instructions.toList()
            val callIndex = instructions.indexOfFirst { instruction ->
                instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                    instruction.getReference<MethodReference>()?.name == renderMethod.name
            }
            val call = getInstruction<FiveRegisterInstruction>(callIndex)
            // The same registers hold the delegate and the state that were passed to the render method.
            addInstruction(
                callIndex + 1,
                "invoke-virtual { v${call.registerC}, v${call.registerD} }, $helper",
            )
        }
    }
}

/**
 * Calls `TheatreHooks.onTheatreViewCreated(fragment, view)` and `onTheatreViewDestroyed(fragment)`.
 */
val theatreFragmentHookPatch = bytecodePatch {
    dependsOn(sharedExtensionPatch)

    execute {
        TheatreFragmentOnViewCreatedFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0, p1 }, $THEATRE_HOOKS_CLASS->onTheatreViewCreated(Ljava/lang/Object;Landroid/view/View;)V
            """,
        )

        TheatreFragmentOnDestroyViewFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0 }, $THEATRE_HOOKS_CLASS->onTheatreViewDestroyed(Ljava/lang/Object;)V
            """,
        )
    }
}
