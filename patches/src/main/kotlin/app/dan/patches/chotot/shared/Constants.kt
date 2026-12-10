package app.dan.patches.chotot.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_CHOTOT = Compatibility(
        name = "Cho Tot", // ASCII: Morphe Desktop uses this for the output folder/file name
        packageName = "com.chotot.vn",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFFBA00,
        targets = listOf(
            // Version these patches were written against.
            AppTarget(version = "5.58.0"),
        )
    )
}
