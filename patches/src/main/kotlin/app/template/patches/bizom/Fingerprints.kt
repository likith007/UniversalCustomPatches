package app.template.patches.bizom

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Bizom Next obfuscated checks (R8/proguard). Match by stable Android strings/APIs,
 * not obfuscated class/method names, so patches survive updates when possible.
 */
object DeveloperSettingsFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        string("development_settings_enabled"),
        methodCall(
            definingClass = "Landroid/provider/Settings\$Global;",
            name = "getInt",
            returnType = "I"
        )
    )
)

object AutoTimeZoneFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        string("auto_time_zone"),
        methodCall(
            definingClass = "Landroid/provider/Settings\$Global;",
            name = "getInt",
            returnType = "I"
        )
    )
)

object MockLocationJ0dFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Landroid/location/Location;"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/location/Location;",
            name = "isFromMockProvider",
            returnType = "Z"
        )
    )
)

object MockLocationMbrFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/location/Location;",
            name = "isFromMockProvider",
            returnType = "Z"
        )
    )
)
