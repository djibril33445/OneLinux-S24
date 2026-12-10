# Samsung Galaxy S24 (SM-S921B, Exynos 2400) — OneLinux S24 bring-up notes

Port of `devices/s25` (Qualcomm SM8750) to the **European Galaxy S24** (`SM-S921B`, codename `e1s`, Exynos 2400,
kernel android14-6.1). Items marked **verify** are expected values that must be confirmed once on a rooted phone
(`adb shell su -c ...`); the runtime logs the real values to `/tmp/gpu-choice.txt` inside the guest.

## SoC / GPU / display

| Item | S25 (Qualcomm) | S24 (this profile) |
| --- | --- | --- |
| GPU | Adreno 830, `/dev/kgsl-3d0`, Mesa Turnip | **Xclipse 940** (AMD RDNA 3), DRM render node `/dev/dri/renderD128`, **RADV Xclipse** |
| OpenGL | Zink over Turnip | Zink over RADV Xclipse |
| Display | `msm_drm` / SDE, `DSI-1`, `DP-1`, `Virtual-1/2` | Samsung **exynos DRM** (DPU), `DSI-1`, `DP-1` (**verify** with `ls /sys/class/drm`) |
| Panel | 1080x2340, LTPO 10..120 Hz | 1080x2340, LTPO 1..120 Hz |
| Video codec | Qualcomm `msm_vidc` shim (`/dev/video32/33`) | none (software decode) |
| Modem | Qualcomm RIL bridge (`oneos_ril`) | **not supported** (Samsung Shannon); Wi-Fi + Bluetooth only |
| Torch | PM8550 `led:torch_0/switch_0` | Samsung `/sys/class/camera/flash/rear_flash` (fallback in `oneos_hw`) |
| Backlight | `panel0-backlight` | probed: `panel0-backlight`, `panel`, `panel0` |

## GPU stack (RADV Xclipse + Zink)

- Driver: `third_party/radv-xclipse/libvulkan_radeon.so` (JimVulkan/radv-xclipse, Mesa 27.0.0-devel-1fb017b, glibc >= 2.29,
  Vulkan 1.4.368), staged into the guest at `/opt/radv-xclipse/lib/libvulkan_radeon.so` with the ICD
  `/opt/radv-xclipse/share/vulkan/icd.d/radeon_xclipse_icd.aarch64.json`.
- The driver opens `/dev/dri/renderD128` directly; the session grants `GPU_GRANT_DEV` nodes to the desktop user.
- KWin runs `KWIN_DRM_DEVICES=/dev/dri/card0` (scanout) and renders through RADV Xclipse; Zink exposes OpenGL
  (`MESA_LOADER_DRIVER_OVERRIDE=zink`). If the compositor cannot import dma-bufs, set `ONEOS_RADV_WSI=sw`
  (`MESA_VK_WSI_DEBUG=sw`, CPU copy) or `ONEOS_GPU=zink` (Venus/Zink via the host Android Vulkan driver).
- Diagnostics: `ONEOS_RADV_LOG=1|2` (`RADV_XCLIPSE_LOG`), `vulkaninfo --summary` -> `AMD Radeon Graphics (RADV ...)`.

## Verification checklist (first boot)

1. `ls -l /dev/dri/ /dev/dma_heap/` — `card0` (scanout) and `renderD128` (Xclipse) present. If the render node has another
   number the RADV build will not find it: report `ls /sys/class/drm` and `cat /sys/class/drm/renderD*/device/uevent`.
2. `ls /sys/class/drm/` — expect `card0-DSI-1` (`connected`), `card0-DP-1` (USB-C DP Alt Mode).
3. `cat /sys/class/input/event*/device/name` — expect `sec_touchscreen`; adjust `INPUT_KEY_*_NAME` if you want key grabbing.
4. `ls /sys/devices/system/cpu/cpufreq/` — adjust `CPU_BIG_POLICY` if `policy9` is not the prime core.
5. In the guest: `cat /tmp/gpu-choice.txt` must say `desktop GPU = radv-xclipse`.
