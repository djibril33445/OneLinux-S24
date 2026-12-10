#!/bin/sh
# SPDX-License-Identifier: Apache-2.0
# OneLinux S24: stages the RADV Xclipse (glibc) Vulkan driver for the Samsung Exynos 2400 / Xclipse 940 GPU into
#   out/radv-xclipse/install/opt/radv-xclipse/{lib,share/vulkan/icd.d,share/doc/radv-xclipse}
# so deploy.sh / pack-stage.sh can ship it to $LSTAGE/radv-xclipse (bind-mounted at /opt/radv-xclipse in the guest).
# Replaces linux/turnip/build-turnip.sh for GPU_BACKEND=radv-xclipse devices.
#
# Usage:
#   sh linux/radv-xclipse/stage-radv.sh                      # uses third_party/radv-xclipse (vendored, SHA-256 verified)
#   sh linux/radv-xclipse/stage-radv.sh --zip <radv-xclipse-glibc-*.zip>   # use a newer upstream package
#   sh linux/radv-xclipse/stage-radv.sh --out <dir>          # alternative install prefix root (default out/radv-xclipse/install)
set -eu

ROOT=$(cd "$(dirname "$0")/../.." && pwd)
SRC="$ROOT/third_party/radv-xclipse"
OUTROOT="$ROOT/out/radv-xclipse/install"
ZIP=""
while [ $# -gt 0 ]; do
    case "$1" in
        --zip) ZIP=${2:-}; shift 2 ;;
        --out) OUTROOT=${2:-}; shift 2 ;;
        -h|--help) sed -n '2,12p' "$0" | sed 's/^# \{0,1\}//'; exit 0 ;;
        *) echo "unknown option: $1" >&2; exit 2 ;;
    esac
done

TMPD=""
cleanup() { [ -n "$TMPD" ] && rm -rf "$TMPD"; return 0; }
trap cleanup EXIT

if [ -n "$ZIP" ]; then
    [ -f "$ZIP" ] || { echo "ERROR: zip not found: $ZIP" >&2; exit 1; }
    command -v unzip >/dev/null || { echo "ERROR: unzip is required for --zip" >&2; exit 1; }
    TMPD=$(mktemp -d)
    unzip -q -o "$ZIP" -d "$TMPD"
    SO=$(find "$TMPD" -name libvulkan_radeon.so -type f | head -n 1)
    [ -n "$SO" ] || { echo "ERROR: libvulkan_radeon.so not found in $ZIP" >&2; exit 1; }
    SRC=$(dirname "$SO")
    echo "== RADV Xclipse: using upstream package $ZIP"
else
    [ -f "$SRC/libvulkan_radeon.so" ] || { echo "ERROR: missing $SRC/libvulkan_radeon.so (vendored driver)" >&2; exit 1; }
    echo "== RADV Xclipse: verifying vendored driver (SHA256SUMS)"
    (cd "$SRC" && sha256sum -c --quiet SHA256SUMS) || { echo "ERROR: third_party/radv-xclipse checksum mismatch" >&2; exit 1; }
fi

SO="$SRC/libvulkan_radeon.so"
# Sanity: ELF64 little-endian AArch64 (e_machine 0xB7) shared object, glibc build.
hdr=$(od -An -tx1 -N20 "$SO" | tr -d ' \n')
case "$hdr" in
    7f454c46020101*) ;;
    *) echo "ERROR: $SO is not an ELF64 little-endian binary" >&2; exit 1 ;;
esac
case "$hdr" in
    *b700) ;;
    *) echo "ERROR: $SO is not an AArch64 binary (e_machine != 0xB7)" >&2; exit 1 ;;
esac
if [ -f "$SRC/meta.json" ] && ! grep -q '"kind": *"linux-vulkan-icd"' "$SRC/meta.json"; then
    echo "ERROR: $SRC/meta.json is not a linux-vulkan-icd package" >&2; exit 1
fi

PFX="$OUTROOT/opt/radv-xclipse"
rm -rf "$PFX"
mkdir -p "$PFX/lib" "$PFX/share/vulkan/icd.d" "$PFX/share/doc/radv-xclipse"
cp -f "$SO" "$PFX/lib/libvulkan_radeon.so"
chmod 755 "$PFX/lib/libvulkan_radeon.so"
# Own ICD file (upstream one points to /usr/lib/xclipse/): the loader resolves the absolute path inside the guest.
API_VER=$(sed -n 's/.*"api_version": *"\([^"]*\)".*/\1/p' "$SRC/radeon_xclipse_icd.aarch64.json" 2>/dev/null | head -n 1)
[ -n "$API_VER" ] || API_VER=1.4.368
cat > "$PFX/share/vulkan/icd.d/radeon_xclipse_icd.aarch64.json" <<JSON
{
    "ICD": {
        "api_version": "$API_VER",
        "library_arch": "64",
        "library_path": "/opt/radv-xclipse/lib/libvulkan_radeon.so"
    },
    "file_format_version": "1.0.1"
}
JSON
for f in NOTICE.txt meta.json README.txt; do
    [ -f "$SRC/$f" ] && cp -f "$SRC/$f" "$PFX/share/doc/radv-xclipse/$f"
done
chmod -R a+rX "$PFX"
{
    echo "driver=radv-xclipse-glibc"
    echo "api_version=$API_VER"
    echo "sha256=$(sha256sum "$SO" | cut -d' ' -f1)"
} > "$PFX/VERSION"

echo "== RADV Xclipse staged: $PFX ($(du -h "$SO" | cut -f1), Vulkan $API_VER)"
cat "$PFX/VERSION"
