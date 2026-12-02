package app.template.patches.bizom

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_BIZOM_NEXT
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val bizomBypassChecksPatch = bytecodePatch(
    name = "Bypass developer, auto-time and mock location checks",
    description = "Disables Bizom Next checks for developer options, auto time/zone, and mock location by matching stable Android strings/APIs.",
) {
    compatibleWith(COMPATIBILITY_BIZOM_NEXT)

    execute {
        // Patch 1: Developer options check. Find Settings$Global.getInt after development_settings_enabled string.
        DeveloperSettingsFingerprint.method.apply {
            val devStringIndex = DeveloperSettingsFingerprint.instructionMatches.first().index
            val getIntIndex = (devStringIndex + 1 until instructions.size).first { i ->
                instructions[i].opcode == Opcode.INVOKE_STATIC &&
                    instructions[i].toString().contains("Landroid/provider/Settings\$Global;->getInt")
            }
            val moveResultIndex = (getIntIndex + 1 until instructions.size).first {
                instructions[it].opcode == Opcode.MOVE_RESULT
            }
            val resultReg = (instructions[moveResultIndex] as OneRegisterInstruction).registerA
            addInstructions(moveResultIndex + 1, "const/4 v$resultReg, 0x0")
        }

        // Patch 2: Auto time/zone bypass in same method. Jump directly to return-object label target.
        AutoTimeZoneFingerprint.method.apply {
            val autoTzStringIndex = AutoTimeZoneFingerprint.instructionMatches.first().index
            val ifNezIndex = (autoTzStringIndex + 1 until instructions.size).first { i ->
                instructions[i].opcode == Opcode.IF_NEZ
            }
            val ifEqzIndex = (ifNezIndex + 1 until instructions.size).first { i ->
                instructions[i].opcode == Opcode.IF_EQZ
            }
            val target = instructions[ifEqzIndex].toString().substringAfterLast(",").trim()
            addInstructions(ifNezIndex, "goto $target")
        }

        // Patch 3: App-owned mock location check returning mocked location model.
        MockLocationJ0dFingerprint.method.apply {
            val invokeIndex = MockLocationJ0dFingerprint.instructionMatches
                .first { it.instruction.toString().contains("isFromMockProvider") }.index
            val moveResultIndex = (invokeIndex + 1 until instructions.size).first {
                instructions[it].opcode == Opcode.MOVE_RESULT
            }
            val reg = (instructions[moveResultIndex] as OneRegisterInstruction).registerA
            addInstructions(moveResultIndex + 1, "const/4 v$reg, 0x0")
        }

        // Patch 3b: Second app-owned mock location check found in this version.
        MockLocationMbrFingerprint.method.apply {
            val invokeIndex = MockLocationMbrFingerprint.instructionMatches
                .first { it.instruction.toString().contains("isFromMockProvider") }.index
            val moveResultIndex = (invokeIndex + 1 until instructions.size).first {
                instructions[it].opcode == Opcode.MOVE_RESULT
            }
            val reg = (instructions[moveResultIndex] as OneRegisterInstruction).registerA
            addInstructions(moveResultIndex + 1, "const/4 v$reg, 0x0")
        }
    }
}
