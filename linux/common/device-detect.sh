#!/bin/sh
# SPDX-License-Identifier: Apache-2.0
# OneLinux S24: maps an Android model (ro.product.model) to a devices/<id> profile.
# Sourced by deploy.sh / pack-stage.sh / build-all.sh; also usable standalone:
#   sh linux/common/device-detect.sh SM-S921B     -> s24
#   sh linux/common/device-detect.sh              -> asks adb for ro.product.model
# Keep this table in sync with app-linux DeviceProfile.kt.
oneos_device_from_model() {
    case "$1" in
        SM-S921B|SM-S921B/DS) echo s24 ;;   # Galaxy S24 (Exynos 2400, European model) — the primary target of this fork
        SM-S931B|SM-S931B/DS) echo s25 ;;   # Galaxy S25 (Snapdragon 8 Elite)
        SM-X400*)             echo x400 ;;  # Galaxy Tab S10 Lite
        *)                    echo "" ;;
    esac
}

oneos_detect_device_adb() {
    _m=$(adb ${ANDROID_SERIAL:+-s "$ANDROID_SERIAL"} shell getprop ro.product.model 2>/dev/null | tr -d '\r\n')
    oneos_device_from_model "$_m"
}

case "${0##*/}" in
    device-detect.sh)
        if [ $# -ge 1 ]; then oneos_device_from_model "$1"; else oneos_detect_device_adb; fi ;;
esac
