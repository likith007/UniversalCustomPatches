package app.likith007.patches.bizom

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

private const val SETTINGS_GLOBAL = "Landroid/provider/Settings\$Global;"
private const val LOCATION = "Landroid/location/Location;"

/**
 * Bizom Next is obfuscated, so its checks are matched by the stable Android APIs and
 * setting names they use instead of by class or method names.
 */
internal object DeveloperSettingsFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        string("development_settings_enabled"),
        methodCall(
            definingClass = SETTINGS_GLOBAL,
            name = "getInt",
            returnType = "I",
        ),
    ),
)

internal object MockLocationJ0dFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf(LOCATION),
    filters = listOf(
        methodCall(
            definingClass = LOCATION,
            name = "isFromMockProvider",
            returnType = "Z",
        ),
    ),
)

internal object MockLocationMbrFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        methodCall(
            definingClass = LOCATION,
            name = "isFromMockProvider",
            returnType = "Z",
        ),
    ),
)
