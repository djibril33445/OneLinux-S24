# RADV Xclipse (glibc build) — vendored binary

- Upstream: `JimVulkan/radv-xclipse`, package `radv-xclipse-glibc-27.0.0-devel-1fb017b.zip`
- Driver: Mesa 27.0.0-devel (RADV + Xclipse changes by JimVulkan), `libvulkan_radeon.so`, Vulkan 1.4.368, aarch64, needs glibc >= 2.29
- Target GPU here: Samsung **Xclipse 940** (AMD RDNA 3) of the Exynos 2400 (Galaxy S24, SM-S921B)
- License: MIT (Mesa) — see `NOTICE.txt` for every bundled component (libdrm, LLVM-free ACO, etc.)
- Integrity: `sha256sum -c SHA256SUMS` (also verified by `linux/radv-xclipse/stage-radv.sh`)
- `install.sh` / `README.txt` are the upstream Termux/PRoot instructions, kept for reference only. OneLinux S24 stages the
  driver with `linux/radv-xclipse/stage-radv.sh` into `/opt/radv-xclipse` (not `/usr/lib/xclipse`).

To update the driver: drop a newer upstream zip contents here (or pass `--zip` to `stage-radv.sh`), then regenerate
`SHA256SUMS` with `sha256sum libvulkan_radeon.so meta.json radeon_xclipse_icd.aarch64.json > SHA256SUMS`.
