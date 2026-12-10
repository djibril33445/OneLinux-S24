package com.onelinux.s24.model

/**
 * Maps the Android model (`ro.product.model`) to a `devices/<id>` profile of OneLinux S24.
 * Keep in sync with linux/common/device-detect.sh.
 */
object DeviceProfile {
    /** Primary target of this fork: Galaxy S24, European Exynos 2400 model. */
    const val S24 = "s24"
    const val S24_MODEL = "SM-S921B"

    fun fromModel(model: String): String {
        val m = model.trim().uppercase()
        return when {
            m == S24_MODEL || m.startsWith("$S24_MODEL/") -> S24
            m.startsWith("SM-S931B") -> "s25"
            m.startsWith("SM-X400") -> "x400"
            else -> ""
        }
    }

    fun isS24(model: String): Boolean = fromModel(model) == S24

    /** Profile to use: the one declared by the deployed device.env, else the one detected from the model. */
    fun resolve(deployedDeviceId: String, model: String): String =
        deployedDeviceId.ifBlank { fromModel(model) }

    /** Release assets named oneos-<id>-stage-* / oneos-<id>-plasma-mobile-* are kept; blank deviceId = generic asset. */
    fun matches(entryDeviceId: String, profile: String): Boolean =
        profile.isBlank() || entryDeviceId.isBlank() || entryDeviceId == profile
}
