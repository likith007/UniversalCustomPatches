package app.template.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_BIZOM_NEXT = Compatibility(
        name = "Bizom Next",
        packageName = "co.bizom.apps",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFF1E88E5.toInt(),
        targets = listOf(
            AppTarget(version = "3.0.47.010")
        )
    )
}
