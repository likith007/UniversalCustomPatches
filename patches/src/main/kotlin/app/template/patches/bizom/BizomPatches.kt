package app.template.patches.bizom

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_BIZOM_NEXT
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction21c
import com.android.tools.smali.dexlib2.iface.reference.StringReference

@Suppress("unused")
val bizomBypassChecksPatch = bytecodePatch(
    name = "Bypass developer, auto-time and mock location checks",
    description = "Disables Bizom Next checks for developer options, auto time/zone, and mock location by matching stable Android strings/APIs.",
) {
    compatibleWith(COMPATIBILITY_BIZOM_NEXT)

    execute {
        // Patch 1 & 2: same er9.invokeSuspend method in 3.0.47.010. Locate by stable strings/APIs.
        val settingsMethod = DeveloperSettingsFingerprint.method

        // Patch 1: Developer options - force Settings$Global.getInt(..., "development_settings_enabled", ...) result to 0.
        run {
            val insns = settingsMethod.instructions
            val devStringIndex = insns.indexOfFirst { it.isConstString("development_settings_enabled") }
            if (devStringIndex < 0) error("development_settings_enabled string not found")

            val getIntIndex = (devStringIndex + 1 until insns.size).firstOrNull { i ->
                insns[i].opcode == Opcode.INVOKE_STATIC &&
                    insns[i].toString().contains("Landroid/provider/Settings\$Global;->getInt")
            } ?: error("Settings\$Global;->getInt not found after development_settings_enabled")

            val moveResultIndex = (getIntIndex + 1 until insns.size).firstOrNull {
                insns[it].opcode == Opcode.MOVE_RESULT
            } ?: error("MOVE_RESULT not found after development_settings_enabled getInt")

            val resultReg = (insns[moveResultIndex] as OneRegisterInstruction).registerA
            settingsMethod.addInstructions(moveResultIndex + 1, "const/4 v$resultReg, 0x0")
        }

        // Patch 2: Auto time/zone - jump to the method's safe return-object target.
        run {
            val insns = settingsMethod.instructions
            val autoTzStringIndex = insns.indexOfFirst { it.isConstString("auto_time_zone") }
            if (autoTzStringIndex < 0) error("auto_time_zone string not found")

            val ifNezIndex = (autoTzStringIndex + 1 until insns.size).firstOrNull { i ->
                insns[i].opcode == Opcode.IF_NEZ
            } ?: error("IF_NEZ not found after auto_time_zone")

            val ifEqzIndex = (ifNezIndex + 1 until insns.size).firstOrNull { i ->
                insns[i].opcode == Opcode.IF_EQZ
            } ?: error("IF_EQZ not found after auto_time_zone IF_NEZ")

            val target = insns[ifEqzIndex].toString().substringAfterLast(",").trim()
            if (!target.startsWith(":")) error("Unexpected IF_EQZ target: $target")

            settingsMethod.addInstructions(ifNezIndex, "goto $target")
        }

        // Patch 3: App-owned mock location checks.
        listOf(MockLocationJ0dFingerprint, MockLocationMbrFingerprint).forEach { fp ->
            val m = fp.method
            val invokeIndexes = m.instructions.indices.filter { i ->
                val insn = m.instructions[i]
                insn.opcode == Opcode.INVOKE_VIRTUAL &&
                    insn.toString().contains("Landroid/location/Location;->isFromMockProvider()Z")
            }
            if (invokeIndexes.isEmpty()) {
                error("isFromMockProvider invoke not found in ${m.definingClass}.${m.name}")
            }

            // Patch from last to first so earlier indices remain valid.
            invokeIndexes.asReversed().forEach { invokeIndex ->
                val moveResultIndex = (invokeIndex + 1 until m.instructions.size).firstOrNull {
                    m.instructions[it].opcode == Opcode.MOVE_RESULT
                } ?: error("MOVE_RESULT not found after isFromMockProvider in ${m.definingClass}.${m.name}")

                val reg = (m.instructions[moveResultIndex] as OneRegisterInstruction).registerA
                m.addInstructions(moveResultIndex + 1, "const/4 v$reg, 0x0")
            }
        }
    }
}

private fun Instruction.isConstString(value: String): Boolean {
    if (opcode != Opcode.CONST_STRING && opcode != Opcode.CONST_STRING_JUMBO) return false
    val ref = (this as? Instruction21c)?.reference as? StringReference ?: return false
    return ref.string == value
}
