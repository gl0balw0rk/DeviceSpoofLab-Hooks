# Android 15 device profiles

The built-in catalog contains exactly 35 production Android 15 profiles.
Every profile has `release: "15"`, `sdk: 35`, an explicit canonical
fingerprint and a documented build. The machine-readable values used by the
app live in `app/src/main/assets/device_presets.json`; this document records
their provenance and limitations.

The initial build list came from HideMyDevice's `docs/device-builds.md`.
The values were expanded using exact build dumps, runtime `getprop` captures,
kernel banners and manufacturer specifications, as linked under each profile.
Values that could not be supported adequately are marked unresolved rather
than inferred from a commercial RAM/storage SKU or another device's build.

## Conventions and limitations

- Every profile-owned value has an explicit runtime state: `exact`, `derived`,
  `passthrough` or `absent`. Exact empty strings remain values when the real build
  exports an empty property; missing properties and missing evidence are not
  represented as exact-empty.
- Zero `memoryKb` and unresolved memory, battery and storage counters are
  `passthrough`. The runtime hooks preserve the host result instead of applying
  historical constants such as 12 GiB, 5000000 µAh or a storage capacity. Blank
  `vulkan` uses the documented derivation from `egl`.
- Missing `kernel.version` or `kernel.osrelease` is `passthrough`. A verified
  `kernel.osrelease` does not imply that the full `/proc/version` line is known.
- A partition is `derived` only when its presence is supported; verified-missing
  partitions are `absent`, while insufficient evidence is `passthrough`. Exact
  props and targeted state overrides preserve fields that have stronger evidence.
- Samsung profiles do not assert a single- or dual-SIM `gsm.version.baseband`
  format without a direct same-model/build capture; those values are `absent`.
  Direct captures on non-Samsung profiles remain exact.
- Vendor/ODM/bootimage/DLKM fingerprints and release fields can intentionally
  report an older Android version because of Generic Requirements Framework
  (GRF) partitions. The main runtime identity remains Android 15 / SDK 35.
- Display dimensions represent the documented runtime mode. For the Galaxy S23
  Ultra, 1440x3088 is WQHD+; One UI may instead default to 1080x2316 FHD+.
- Some runtime graphics values come from the same retail model on another build
  when the exact build does not expose GL strings. Such qualifications remain in
  the evidence and notes; no source claim should be read as stronger than it is.

## Catalog

| # | Market name | Model | Device | Build ID | Incremental | Security patch |
|---:|---|---|---|---|---|---|
| 1 | Galaxy S23 Ultra | SM-S918B | `dm3q` | `AP3A.240905.015.A2` | `S918BXXU8DYD9` | 2025-04-01 |
| 2 | Galaxy S24 | SM-S921B | `e1s` | `AP3A.240905.015.A2` | `S921BXXU5BYD9` | 2025-04-01 |
| 3 | Galaxy A15 | SM-A155F | `a15` | `AP3A.240905.015.A2` | `A155FXXS7CYG4` | 2025-08-01 |
| 4 | Galaxy A26 5G | SM-A266B | `a26x` | `AP3A.240905.015.A2` | `A266BXXU1AYB5` | 2025-02-01 |
| 5 | Galaxy A34 5G | SM-A346E | `a34x` | `AP3A.240905.015.A2` | `A346EXXU9DYF4` | 2025-05-01 |
| 6 | Xiaomi 15 Ultra | 25010PN30G | `xuanyuan` | `AQ3A.240912.001` | `OS2.0.202.0.VOAMIXM` | 2025-06-01 |
| 7 | Redmi Note 13 Pro 5G | 2312DRA50G | `garnet` | `AQ3A.240912.001` | `OS2.0.10.0.VNRMIXM` | 2025-05-01 |
| 8 | Redmi 13C | 23106RN0DA | `gale` | `AP3A.240905.015.A2` | `OS2.0.4.0.VGPMIXM` | 2025-02-01 |
| 9 | POCO X6 Pro 5G | 2311DRK48G | `duchamp` | `AP3A.240905.015.A2` | `OS2.0.100.0.VNLMIXM` | 2025-01-01 |
| 10 | POCO F5 | 23049PCD8G | `marble` | `AQ3A.241006.001` | `OS2.0.216.0.VMRMIXM` | 2025-11-01 |
| 11 | POCO F6 Pro | 23113RKC6G | `vermeer` | `AQ3A.240912.001` | `OS2.0.100.0.VNKMIXM` | 2025-02-01 |
| 12 | 一加 Ace 3 Pro | PJX110 | `OP5D06L1` | `UKQ1.231108.001` | `U.1a7fda6_4b980d_49ccaa` | 2025-08-01 |
| 13 | OPPO Find X8 Pro | PKC110 | `OP5A41L1` | `AP3A.240617.008` | `V.3a5dbca-1b64234-1b64236` | 2025-08-01 |
| 14 | OPPO Reno9 5G | PHM110 | `OP5627` | `AP3A.240617.008` | `T.1f9ebb0_18000_18001` | 2025-09-01 |
| 15 | moto g35 5G | moto g35 5G | `manila` | `VUOAS35.116-151-3` | `07db47` | 2026-10-05 |
| 16 | moto g54 5G | moto g54 5G | `cancunf` | `V1TD35H.83-20-5` | `c7172e-ba49e` | 2025-01-01 |
| 17 | motorola edge 60 fusion | motorola edge 60 fusion | `scout` | `V2VC35.33-55-5` | `ba384-f96685` | 2025-03-01 |
| 18 | Nothing Phone (1) | A063 | `Spacewar` | `AQ3A.240929.001` | `2512191652` | 2025-12-01 |
| 19 | Xperia 1 VII | XQ-FS54 | `XQ-FS` | `71.0.A.2.22` | `071000A002002201750861542` | 2025-04-01 |
| 20 | Natural AI Phone | BGX5 | `NaturalAIPhone` | `AQ3A.250728.001` | `202603010850` | 2026-01-05 |
| 21 | AQUOS wish3 | SH-53D | `SH-53D` | `AP3A.240905.015.A2` | `38JP_3_320` | 2026-01-05 |
| 22 | DIGNO BX3 | A401KC | `KY24L-ST100` | `AP3A.240905.015.A2` | `3.110BX.0226.a` | 2026-04-01 |
| 23 | motorola razr 50 | motorola razr 50 | `aito` | `V2UCS35.55-108-9-11` | `c90c7-99ce84` | 2026-04-01 |
| 24 | realme GT5 | RMX3820 | `RE5C33` | `AP3A.240617.008` | `T.1fc6783-2-f6d31` | 2025-09-01 |
| 25 | Xperia 1 V | XQ-DQ72 | `XQ-DQ72` | `67.2.A.3.163` | `067002A003016300521143226` | 2026-03-01 |
| 26 | AQUOS R9 | A401SH | `Orga` | `SB65C` | `02.00.15` | 2025-08-01 |
| 27 | Xiaomi 12S Ultra | 2203121C | `thor` | `AQ3A.250226.002` | `OS3.0.6.0.VLACNXM` | 2026-05-01 |
| 28 | Pixel 8 | Pixel 8 | `shiba` | `BP1A.250505.005.B1` | `13277630` | 2025-05-05 |
| 29 | Pixel 8 Pro | Pixel 8 Pro | `husky` | `BP1A.250505.005.B1` | `13277630` | 2025-05-05 |
| 30 | Pixel 8a | Pixel 8a | `akita` | `BP1A.250505.005.B1` | `13277630` | 2025-05-05 |
| 31 | Pixel 9 | Pixel 9 | `tokay` | `BP1A.250505.005` | `13277524` | 2025-05-05 |
| 32 | Pixel 9 Pro | Pixel 9 Pro | `caiman` | `BP1A.250505.005` | `13277524` | 2025-05-05 |
| 33 | Pixel 9 Pro XL | Pixel 9 Pro XL | `komodo` | `BP1A.250505.005` | `13277524` | 2025-05-05 |
| 34 | Pixel 9 Pro Fold | Pixel 9 Pro Fold | `comet` | `BP1A.250505.005` | `13277524` | 2025-05-05 |
| 35 | Pixel 9a | Pixel 9a | `tegu` | `BD4A.250505.003` | `13285625` | 2025-05-05 |

## Default and upgrades

New installations and resets use the Samsung Galaxy S23 Ultra (SM-S918B) with
build `AP3A.240905.015.A2` / `S918BXXU8DYD9`. The reference
`device_profile.conf` is generated from the canonical S23 snapshot plus module
defaults, exactly matching an empty installation after normalization. Existing
saved configurations are not replaced. Migration code retains a frozen Pixel 7
Pro value table for older installations so changing the built-in default cannot
mix Samsung values into a legacy Pixel profile. The reference file is written
from `ConfigManager.getDefaultConfigText()` through the JVM generation mode and
is checked byte for byte, including exactly one final newline.

The persisted `_profile.state.*` and `_profile.partition.*` entries are part of
the current configuration schema. Forward migration is supported; downgrading
to an app version that does not understand these entries is not guaranteed.

## Profile evidence

### 1. Galaxy S23 Ultra (SM-S918B)

**Identity:** `samsung/dm3qxxx/dm3q`<br>
**Build:** `AP3A.240905.015.A2` / `S918BXXU8DYD9`<br>
**Security patch:** `2025-04-01`<br>
**Fingerprint:** `samsung/dm3qxxx/dm3q:15/AP3A.240905.015.A2/S918BXXU8DYD9:user/release-keys`

| Runtime/hardware field | Value |
|---|---|
| SoC | QTI / SM8550 |
| GPU | Qualcomm / Adreno (TM) 740 |
| EGL / Vulkan | adreno / adreno |
| Display | 1440 x 3088 @ 450 dpi |
| CPU cores | 8 |
| Memory (KiB) | unresolved |
`props` entries: 77.

**Direct CPU evidence:**

The [AIDA64 SM-S918B runtime capture](https://forums.aida64.com/topic/11099-samsung-s23-series-support)
contains all eight `/proc/cpuinfo` processor blocks and supplies these exact
values, now stored in the preset and the embedded default:

- `cpuinfo.bogomips=38.40`
- `cpuinfo.features=fp asimd evtstrm aes pmull sha1 sha2 crc32 atomics fphp asimdhp cpuid asimdrdm jscvt fcma lrcpc dcpop sha3 sm3 sm4 asimddp sha512 asimdfhm dit uscat ilrcpc flagm ssbs sb paca pacg dcpodp flagm2 frint i8mm bf16 bti`
- `cpuinfo.implementer=0x41` and `cpuinfo.architecture=8`
- `cpuinfo.variants=0x1,0x1,0x1,0x1,0x1,0x2,0x2,0x1`
- `cpuinfo.parts=0xd46,0xd46,0xd46,0xd4d,0xd4d,0xd47,0xd47,0xd4e`
- `cpuinfo.revisions=1,1,1,0,0,0,0,0`

This is an SM-S918B Android 13 capture running build `S918BXXU1AWBD`, not the
selected Android 15 build. Only its hardware-execution values are used; no build
identity, kernel or timestamp is copied. Its `/proc/cpuinfo` ends after processor
7 without board-level `Hardware` or `Revision` lines. Consequently those lines
are not assigned Pixel values such as `Cheetah` or `0001`.

**Unresolved / verification limits:**

- memoryKb: set to 0. No Android/getprop /proc/meminfo MemTotal was found for exact build S918BXXU8DYD9, and SM-S918B ships in 8GB and 12GB RAM SKUs. Reference only (not applied): a 12GB SM-S918B on Android 13 reported MemTotal: 11329020 kB in the AIDA64 forum dump; nominal 12*1048576=12582912 would violate the no-commercial-RAM-calculation rule.
- props.gsm.version.baseband: omitted from props and marked `absent`. No direct runtime capture of gsm.version.baseband on SM-S918B / S918BXXU8DYD9 confirms whether this variant reports a single value or a dual-SIM comma-separated value; no format is asserted and no dual-SIM string was inferred.
- props.kernel.version (#1 SMP PREEMPT ...): not found verbatim for S918BXXU8DYD9; left unset rather than copied from a different build.

**Notes:**

- All 13 base fields from HideMyDevice/docs/device-builds.md match the exact tadiphone dumps and Samfrew verbatim; none were altered.
- Top-level 'fingerprint' is set explicitly to the canonical documented value samsung/dm3qxxx/dm3q:15/AP3A.240905.015.A2/S918BXXU8DYD9:user/release-keys (identical to DeviceProfile.derivedFingerprint()) as required by the approved design and validator.
- Baseband evidence note (not applied to props): Samfrew lists Modem package version S918BXXU8DYD9 (https://samfrew.com/download/Galaxy__S23__Ultra__/r7s5/SIN/S918BXXU8DYD9/S918BOXM8DYD9), while a getprop capture from a different kalama variant (SM-S911B, https://raw.githubusercontent.com/Kampfdackel5/attestationchecker/5af76bd2f13e377def4aa3e4f369c36ccc0e3306/data_and_scripts/getprop_data/SM-S911B_1746616182_props.txt) shows dual-SIM gsm.version.baseband=[S911BXXU2AWF1,S911BXXU2AWF1]. Without a direct SM-S918B / S918BXXU8DYD9 capture, gsm.version.baseband is marked `absent`.
- GRF partition split verified in exact dumps: system/product/system_ext use qssi on Android 15 (AP3A.240905.015.A2), whereas vendor/odm/bootimage/vendor_dlkm/system_dlkm stay on Android 13 (TP1A.220624.014); all use incremental S918BXXU8DYD9 and release-keys. props sets ro.build.product=qssi and all GRF release keys to 13.
- Runtime CSC nuance: carrier/regional CSCs (e.g. EUX/ZTO) can override ro.product.name and ro.build.fingerprint to dm3qxeea; dm3qxxx is the canonical unbranded XXX product from ro.product.odm.name.
- Screen mode note: screenW=1440 / screenH=3088 represents WQHD+ mode, backed by a real SM-S918B runtime GLES capture in WQHD+ (https://opengles.gpuinfo.org/displayreport.php?id=8359: Screen width=1440, Screen height=3088) and official panel specs, NOT necessarily One UI's default FHD+ mode (1080x2316, observed in deviceinfohw item 115427). Density 450 is ro.sf.lcd_density verbatim from exact vendor/build.prop (which also carries ro.sf.init.lcd_density=600). The removed SM-S938B profile is only a historical FHD+ comparison; this preset retains its documented WQHD+ mode.

**Sources by field group:**

- **base fields and partitions**
  - [https://dumps.tadiphone.dev/dumps/samsung/dm3q/plain/odm/etc/build.prop?h=dm3qxxx-user-15-AP3A.240905.015.A2-S918BXXU8DYD9-release-keys](https://dumps.tadiphone.dev/dumps/samsung/dm3q/plain/odm/etc/build.prop?h=dm3qxxx-user-15-AP3A.240905.015.A2-S918BXXU8DYD9-release-keys) — Exact dump: ro.product.odm.brand=samsung, device=dm3q, manufacturer=samsung, model=SM-S918B, name=dm3qxxx; ABIs arm64-v8a,armeabi-v7a,armeabi / 64=arm64-v8a / 32=armeabi-v7a,armeabi; GRF ro.odm.build.fingerprint=samsung/dm3qxxx/dm3q:13/TP1A.220624.014/S918BXXU8DYD9:user/release-keys (release 13, sdk 33).
  - [https://dumps.tadiphone.dev/dumps/samsung/dm3q/plain/vendor/build.prop?h=dm3qxxx-user-15-AP3A.240905.015.A2-S918BXXU8DYD9-release-keys](https://dumps.tadiphone.dev/dumps/samsung/dm3q/plain/vendor/build.prop?h=dm3qxxx-user-15-AP3A.240905.015.A2-S918BXXU8DYD9-release-keys) — Exact dump: ro.product.board=kalama, ro.board.platform=kalama, ro.vendor.build.fingerprint=samsung/dm3qxxx/dm3q:13/TP1A.220624.014/S918BXXU8DYD9:user/release-keys (release 13), ro.vendor.build.date.utc=1744683815, ro.vendor.build.security_patch=2025-04-01, ro.product.first_api_level=33, ro.soc.manufacturer=QTI, ro.hardware.egl=adreno, ro.hardware.vulkan=adreno, ro.sf.lcd_density=450 (also ro.sf.init.lcd_density=600).
  - [https://dumps.tadiphone.dev/dumps/samsung/dm3q/plain/system/system/build.prop?h=dm3qxxx-user-15-AP3A.240905.015.A2-S918BXXU8DYD9-release-keys](https://dumps.tadiphone.dev/dumps/samsung/dm3q/plain/system/system/build.prop?h=dm3qxxx-user-15-AP3A.240905.015.A2-S918BXXU8DYD9-release-keys) — Exact dump: ro.build.id=AP3A.240905.015.A2, ro.build.PDA=S918BXXU8DYD9, ro.build.display.id=AP3A.240905.015.A2.S918BXXU8DYD9, release 15 / sdk 35, patch 2025-04-01, ro.build.product=qssi, ro.product.system.device=qssi, ro.build.characteristics=phone, ro.build.date='Tue Apr 15 11:19:29 KST 2025', ro.build.date.utc=1744683569, ro.build.host=21DJFC15, ro.build.user=dpi, ro.build.changelist=30959686, ro.build.version.base_os empty.
  - [https://dumps.tadiphone.dev/dumps/samsung/dm3q/plain/product/etc/build.prop?h=dm3qxxx-user-15-AP3A.240905.015.A2-S918BXXU8DYD9-release-keys](https://dumps.tadiphone.dev/dumps/samsung/dm3q/plain/product/etc/build.prop?h=dm3qxxx-user-15-AP3A.240905.015.A2-S918BXXU8DYD9-release-keys) — Exact dump: ro.product.build.fingerprint=samsung/dm3qxxx/qssi:15/AP3A.240905.015.A2/S918BXXU8DYD9:user/release-keys and ro.product.product.device=qssi.
  - [https://dumps.tadiphone.dev/dumps/samsung/dm3q/plain/system_ext/etc/build.prop?h=dm3qxxx-user-15-AP3A.240905.015.A2-S918BXXU8DYD9-release-keys](https://dumps.tadiphone.dev/dumps/samsung/dm3q/plain/system_ext/etc/build.prop?h=dm3qxxx-user-15-AP3A.240905.015.A2-S918BXXU8DYD9-release-keys) — Exact dump: ro.system_ext.build.fingerprint=samsung/dm3qxxx/qssi:15/AP3A.240905.015.A2/S918BXXU8DYD9:user/release-keys and ro.product.system_ext.device=qssi.
  - [https://dumps.tadiphone.dev/dumps/samsung/dm3q/plain/init_boot/ramdisk/system/etc/ramdisk/build.prop?h=dm3qxxx-user-15-AP3A.240905.015.A2-S918BXXU8DYD9-release-keys](https://dumps.tadiphone.dev/dumps/samsung/dm3q/plain/init_boot/ramdisk/system/etc/ramdisk/build.prop?h=dm3qxxx-user-15-AP3A.240905.015.A2-S918BXXU8DYD9-release-keys) — Exact dump: ro.bootimage.build.fingerprint=samsung/dm3qxxx/dm3q:13/TP1A.220624.014/S918BXXU8DYD9:user/release-keys (release 13, sdk 33).
  - [https://dumps.tadiphone.dev/dumps/samsung/dm3q/plain/vendor_dlkm/etc/build.prop?h=dm3qxxx-user-15-AP3A.240905.015.A2-S918BXXU8DYD9-release-keys](https://dumps.tadiphone.dev/dumps/samsung/dm3q/plain/vendor_dlkm/etc/build.prop?h=dm3qxxx-user-15-AP3A.240905.015.A2-S918BXXU8DYD9-release-keys) — Exact dump: ro.vendor_dlkm.build.fingerprint=samsung/dm3qxxx/dm3q:13/TP1A.220624.014/S918BXXU8DYD9:user/release-keys (release 13).
  - [https://dumps.tadiphone.dev/dumps/samsung/dm3q/plain/system_dlkm/etc/build.prop?h=dm3qxxx-user-15-AP3A.240905.015.A2-S918BXXU8DYD9-release-keys](https://dumps.tadiphone.dev/dumps/samsung/dm3q/plain/system_dlkm/etc/build.prop?h=dm3qxxx-user-15-AP3A.240905.015.A2-S918BXXU8DYD9-release-keys) — Exact dump: ro.system_dlkm.build.fingerprint=samsung/dm3qxxx/dm3q:13/TP1A.220624.014/S918BXXU8DYD9:user/release-keys (release 13).
- **bootloader baseband kernel**
  - [https://samfrew.com/download/Galaxy__S23__Ultra__/r7s5/SIN/S918BXXU8DYD9/S918BOXM8DYD9](https://samfrew.com/download/Galaxy__S23__Ultra__/r7s5/SIN/S918BXXU8DYD9/S918BOXM8DYD9) — Firmware S918BXXU8DYD9 (PDA/BL and Modem S918BXXU8DYD9, CSC S918BOXM8DYD9), One UI 7.0 / Android 15 (API 35), patch Apr 1 2025, built Apr 15 2025, changelist 30959686, bootloader level 8, launched with Android 13, 64-bit and 32-bit apps, vendor base Android 13, kernel 5.15.153-android13-8-30958972-abS918BXXU8DYD9.
  - [https://raw.githubusercontent.com/Kampfdackel5/attestationchecker/5af76bd2f13e377def4aa3e4f369c36ccc0e3306/data_and_scripts/getprop_data/SM-S911B_1746616182_props.txt](https://raw.githubusercontent.com/Kampfdackel5/attestationchecker/5af76bd2f13e377def4aa3e4f369c36ccc0e3306/data_and_scripts/getprop_data/SM-S911B_1746616182_props.txt) — Same kalama platform reference only (SM-S911B, not SM-S918B): ro.bootloader=PDA, ro.soc.manufacturer=QTI, ro.soc.model=SM8550, ro.hardware=qcom, ro.hardware.egl=adreno, ro.hardware.vulkan=adreno, ABIs arm64-v8a,armeabi-v7a,armeabi. Its dual-SIM gsm.version.baseband=<PDA>,<PDA> is NOT used to assert SM-S918B's baseband format.
- **soc gpu display cpu**
  - [https://forums.aida64.com/topic/11099-samsung-s23-series-support](https://forums.aida64.com/topic/11099-samsung-s23-series-support) — AIDA64 runtime dump on SM-S918B (dm3q): 'RO SoC Model: SM8550', 'CPU Cores: 8' (1x Cortex-X3 + 2x A715 + 2x A710 + 3x A510).
  - [https://deviceinfohw.ru/devices/item.php?item=113264](https://deviceinfohw.ru/devices/item.php?item=113264) — SM-S918B (dm3qxxx) on Android 15 (API 35), same kernel build 5.15.153-android13-8-30958972 (abS918BXXS8DYG2): GPU_VENDOR=Qualcomm, GPU_MODEL=Adreno (TM) 740, CORES=8, RESOLUTION=3088x1440.
  - [https://opengles.gpuinfo.org/displayreport.php?id=8359](https://opengles.gpuinfo.org/displayreport.php?id=8359) — Real GLES runtime capture on SM-S918B in WQHD+ mode: GL_VENDOR=Qualcomm, GL_RENDERER=Adreno (TM) 740, Screen width=1440, Screen height=3088, CPU cores=8.
  - [https://www.samsung.com/in/smartphones/galaxy-s/galaxy-s23-ultra-cream-512gb-sm-s918bzeqins](https://www.samsung.com/in/smartphones/galaxy-s/galaxy-s23-ultra-cream-512gb-sm-s918bzeqins) — Official Samsung SM-S918B specifications: CPU Type Octa-Core, Resolution (Main Display) 3088 x 1440 (Quad HD+) -> portrait screenW=1440, screenH=3088.
  - [https://mcdonalds.ro/sites/default/files/2025-11/GMAL%20Android%20supported%20devices.pdf](https://mcdonalds.ro/sites/default/files/2025-11/GMAL%20Android%20supported%20devices.pdf) — Enterprise Android device telemetry for samsung dm3q: RAM (TotalMem) range 7399-11602MB across 8GB/12GB SKUs; density 450 and ABI arm64-v8a also listed in InnoHikes device table.

### 2. Galaxy S24 (SM-S921B)

**Identity:** `samsung/e1sxxx/e1s`<br>
**Build:** `AP3A.240905.015.A2` / `S921BXXU5BYD9`<br>
**Security patch:** `2025-04-01`<br>
**Fingerprint:** `samsung/e1sxxx/e1s:15/AP3A.240905.015.A2/S921BXXU5BYD9:user/release-keys`

| Runtime/hardware field | Value |
|---|---|
| SoC | Samsung / s5e9945 |
| GPU | Samsung Electronics Co., Ltd. / ANGLE (Samsung Xclipse 940) on Vulkan 1.3.279 |
| EGL / Vulkan | samsung / samsung |
| Display | 1080 x 2340 @ 480 dpi |
| CPU cores | 10 |
| Memory (KiB) | unresolved |
`props` entries: 31.

**Unresolved / verification limits:**

- memoryKb: set to 0. No /proc/meminfo MemTotal or Android/getprop totalMem capture was found for SM-S921B. The existing device_presets.json value 8388608 (8*1048576) is a nominal calculation from commercial 8GB RAM and was not retained under the no-calculation rule.
- props.gsm.version.baseband: marked `absent`. The Samfrew modem package and same-platform SM-S721B capture do not establish the runtime value or single/dual-SIM format for SM-S921B / S921BXXU5BYD9.
- props.kernel.version (#1 SMP PREEMPT ...): not found verbatim for S921BXXU5BYD9; left unset.

**Notes:**

- All 13 base fields from HideMyDevice/docs/device-builds.md match the exact tadiphone dumps and Samfrew verbatim; none were altered.
- Top-level 'fingerprint' is set explicitly to the canonical documented value samsung/e1sxxx/e1s:15/AP3A.240905.015.A2/S921BXXU5BYD9:user/release-keys (identical to DeviceProfile.derivedFingerprint()) as required by the approved design and validator. (Regional CSCs such as INS may report e1sxins in ro.build.fingerprint, as seen in NewPipe#13807.)
- Discrepancy vs existing device_presets.json (SM-S921B): added verified GRF overrides for ro.vendor_dlkm.build.fingerprint (release-keys) and ro.system_dlkm.build.fingerprint (test-keys in the exact dump, also seen on SM-S721B) plus their release=14 keys; added explicit ro.product.cpu.abilist64=arm64-v8a and empty ro.product.cpu.abilist32; set memoryKb from 8388608 to 0.
- GPU renderer retained from the existing preset because it is verified on SM-S921B Android 15 (deviceinfohw 104634) and same-platform Android 15 GLES (gpuinfo 8413). Newer WebView/ANGLE on SM-S921B uses the longer 'ANGLE (Samsung Electronics Co. Ltd., Vulkan 1.3.279 (Samsung Xclipse 940 (0x02600200)), Samsung Proprietary driver-24.3.9)' string (gpuinfo 8020).
- socModel is 's5e9945' verbatim from exact vendor/build.prop (ro.soc.model=s5e9945), not the commercial name 'Exynos 2400'. vulkan is left blank because ro.hardware.vulkan equals egl ('samsung').

**Sources by field group:**

- **base fields and partitions**
  - [https://dumps.tadiphone.dev/dumps/samsung/e1s/plain/odm/etc/build.prop?h=e1sxxx-user-15-AP3A.240905.015.A2-S921BXXU5BYD9-release-keys](https://dumps.tadiphone.dev/dumps/samsung/e1s/plain/odm/etc/build.prop?h=e1sxxx-user-15-AP3A.240905.015.A2-S921BXXU5BYD9-release-keys) — Exact dump: ro.product.odm.brand=samsung, device=e1s, manufacturer=samsung, model=SM-S921B, name=e1sxxx; 64-bit-only ABIs (abilist=arm64-v8a, abilist32 empty, abilist64=arm64-v8a); GRF ro.odm.build.fingerprint=samsung/e1sxxx/e1s:14/UP1A.231005.007/S921BXXU5BYD9:user/release-keys (release 14, sdk 34).
  - [https://dumps.tadiphone.dev/dumps/samsung/e1s/plain/vendor/build.prop?h=e1sxxx-user-15-AP3A.240905.015.A2-S921BXXU5BYD9-release-keys](https://dumps.tadiphone.dev/dumps/samsung/e1s/plain/vendor/build.prop?h=e1sxxx-user-15-AP3A.240905.015.A2-S921BXXU5BYD9-release-keys) — Exact dump: ro.product.board=s5e9945, ro.board.platform=erd9945 (distinct), ro.vendor.build.fingerprint=samsung/e1sxxx/e1s:14/UP1A.231005.007/S921BXXU5BYD9:user/release-keys (release 14), ro.vendor.build.date.utc=1744641390, patch 2025-04-01, ro.product.first_api_level=34, ro.soc.manufacturer=Samsung, ro.soc.model=s5e9945, ro.hardware.egl=samsung, ro.hardware.vulkan=samsung, ro.sf.lcd_density=480, ro.zygote=zygote64.
  - [https://dumps.tadiphone.dev/dumps/samsung/e1s/plain/system/system/build.prop?h=e1sxxx-user-15-AP3A.240905.015.A2-S921BXXU5BYD9-release-keys](https://dumps.tadiphone.dev/dumps/samsung/e1s/plain/system/system/build.prop?h=e1sxxx-user-15-AP3A.240905.015.A2-S921BXXU5BYD9-release-keys) — Exact dump: ro.build.id=AP3A.240905.015.A2, ro.build.PDA=S921BXXU5BYD9, ro.build.display.id=AP3A.240905.015.A2.S921BXXU5BYD9, release 15 / sdk 35, patch 2025-04-01, ro.build.product=essi, ro.product.system.device=essi, ro.build.characteristics=phone, ro.build.date='Tue Apr 15 10:30:45 KST 2025', ro.build.date.utc=1744680645, ro.build.host=21DK7B19, ro.build.user=dpi, ro.build.changelist=30959686.
  - [https://dumps.tadiphone.dev/dumps/samsung/e1s/plain/product/etc/build.prop?h=e1sxxx-user-15-AP3A.240905.015.A2-S921BXXU5BYD9-release-keys](https://dumps.tadiphone.dev/dumps/samsung/e1s/plain/product/etc/build.prop?h=e1sxxx-user-15-AP3A.240905.015.A2-S921BXXU5BYD9-release-keys) — Exact dump: ro.product.build.fingerprint=samsung/e1sxxx/essi:15/AP3A.240905.015.A2/S921BXXU5BYD9:user/release-keys and ro.product.product.device=essi.
  - [https://dumps.tadiphone.dev/dumps/samsung/e1s/plain/system/system/system_ext/etc/build.prop?h=e1sxxx-user-15-AP3A.240905.015.A2-S921BXXU5BYD9-release-keys](https://dumps.tadiphone.dev/dumps/samsung/e1s/plain/system/system/system_ext/etc/build.prop?h=e1sxxx-user-15-AP3A.240905.015.A2-S921BXXU5BYD9-release-keys) — Exact dump (system_ext folded under system): ro.system_ext.build.fingerprint=samsung/e1sxxx/essi:15/AP3A.240905.015.A2/S921BXXU5BYD9:user/release-keys and ro.product.system_ext.device=essi.
  - [https://dumps.tadiphone.dev/dumps/samsung/e1s/plain/init_boot/ramdisk/system/etc/ramdisk/build.prop?h=e1sxxx-user-15-AP3A.240905.015.A2-S921BXXU5BYD9-release-keys](https://dumps.tadiphone.dev/dumps/samsung/e1s/plain/init_boot/ramdisk/system/etc/ramdisk/build.prop?h=e1sxxx-user-15-AP3A.240905.015.A2-S921BXXU5BYD9-release-keys) — Exact dump: ro.bootimage.build.fingerprint=samsung/e1sxxx/e1s:14/UP1A.231005.007/S921BXXU5BYD9:user/release-keys (release 14).
  - [https://dumps.tadiphone.dev/dumps/samsung/e1s/plain/vendor_dlkm/etc/build.prop?h=e1sxxx-user-15-AP3A.240905.015.A2-S921BXXU5BYD9-release-keys](https://dumps.tadiphone.dev/dumps/samsung/e1s/plain/vendor_dlkm/etc/build.prop?h=e1sxxx-user-15-AP3A.240905.015.A2-S921BXXU5BYD9-release-keys) — Exact dump: ro.vendor_dlkm.build.fingerprint=samsung/e1sxxx/e1s:14/UP1A.231005.007/S921BXXU5BYD9:user/release-keys (release 14).
  - [https://dumps.tadiphone.dev/dumps/samsung/e1s/plain/system_dlkm/etc/build.prop?h=e1sxxx-user-15-AP3A.240905.015.A2-S921BXXU5BYD9-release-keys](https://dumps.tadiphone.dev/dumps/samsung/e1s/plain/system_dlkm/etc/build.prop?h=e1sxxx-user-15-AP3A.240905.015.A2-S921BXXU5BYD9-release-keys) — Exact dump: ro.system_dlkm.build.fingerprint=samsung/e1sxxx/e1s:14/UP1A.231005.007/S921BXXU5BYD9:user/test-keys (release 14, signed test-keys unlike the other partitions).
- **bootloader baseband kernel**
  - [https://samfrew.com/download/Galaxy__S24__/404a/PRT/S921BXXU5BYD9/S921BOXM5BYD9](https://samfrew.com/download/Galaxy__S24__/404a/PRT/S921BXXU5BYD9/S921BOXM5BYD9) — Firmware S921BXXU5BYD9 (PDA/BL and Modem S921BXXU5BYD9, CSC S921BOXM5BYD9), One UI 7.0 / Android 15 (API 35), patch Apr 1 2025, built Apr 15 2025, changelist 30959686, bootloader level 5, launched with Android 14, 64-bit only apps, vendor base Android 14, kernel 6.1.93-android14-11.
  - [https://doc.samsungmobile.com/SM-S921B/029190240224/eng.html](https://doc.samsungmobile.com/SM-S921B/029190240224/eng.html) — Official Samsung update notice: Build Number S921BXXU5BYD9, Android 15, release 2025-04-23, security patch 2025-04-01.
  - [https://raw.githubusercontent.com/ain0203root/root/main/root/RMG_S24FE_RUNTIME/getprop.txt](https://raw.githubusercontent.com/ain0203root/root/main/root/RMG_S24FE_RUNTIME/getprop.txt) — Same erd9945/s5e9945 platform (SM-S721B): ro.bootloader=PDA, gsm.version.baseband=<PDA>,<PDA>, ro.soc.model=s5e9945, ro.hardware=s5e9945, ro.hardware.egl=samsung, ro.hardware.vulkan=samsung, 64-bit-only abilist, ro.system_dlkm.build.fingerprint ends in :user/test-keys.
- **soc gpu display cpu**
  - [https://deviceinfohw.ru/devices/item.php?item=104634](https://deviceinfohw.ru/devices/item.php?item=104634) — SM-S921B (e1sxxx) on Android 15 (API 35), kernel 6.1.93-android14-11: CPU=s5e9945, CORES=10 (1x X4 + 2x A720 + 3x A720 + 4x A520), RESOLUTION=2340x1080, GPU_VENDOR=Samsung Electronics Co., Ltd., GPU_MODEL=ANGLE (Samsung Xclipse 940) on Vulkan 1.3.279.
  - [https://opengles.gpuinfo.org/displayreport.php?id=8413](https://opengles.gpuinfo.org/displayreport.php?id=8413) — Real Android 15 GLES capture on same-platform SM-S721B: GL_VENDOR=Samsung Electronics Co., Ltd., GL_RENDERER=ANGLE (Samsung Xclipse 940) on Vulkan 1.3.279, CPU cores=10.
  - [https://opengles.gpuinfo.org/displayreport.php?id=8020](https://opengles.gpuinfo.org/displayreport.php?id=8020) — Real SM-S921B Android 15 report (Feb 2026, WebView ANGLE): GL_VENDOR=Google Inc. (Samsung Electronics Co., Ltd.), GL_RENDERER=ANGLE (Samsung Electronics Co. Ltd., Vulkan 1.3.279 (Samsung Xclipse 940 (0x02600200)), Samsung Proprietary driver-24.3.9), CPU cores=10.
  - [https://www.samsung.com/de/smartphones/galaxy-s24/specs](https://www.samsung.com/de/smartphones/galaxy-s24/specs) — Official Samsung Galaxy S24 (SM-S921BZYGEUB) specifications: CPU Type Deca-Core (10 cores), Display resolution 2.340 x 1.080 (FHD+) -> portrait screenW=1080, screenH=2340.

### 3. Galaxy A15 (SM-A155F)

**Identity:** `samsung/a15nsxx/a15`<br>
**Build:** `AP3A.240905.015.A2` / `A155FXXS7CYG4`<br>
**Security patch:** `2025-08-01`<br>
**Fingerprint:** `samsung/a15nsxx/a15:15/AP3A.240905.015.A2/A155FXXS7CYG4:user/release-keys`

| Runtime/hardware field | Value |
|---|---|
| SoC | Mediatek / MT6789V/CD |
| GPU | ARM / Mali-G57 MC2 |
| EGL / Vulkan | meow / mali |
| Display | 1080 x 2340 @ 450 dpi |
| CPU cores | 8 |
| Memory (KiB) | unresolved |
`props` entries: 26.

**Unresolved / verification limits:**

- memoryKb: set to 0. No /proc/meminfo MemTotal or getprop totalMem was found for SM-A155F on A155FXXS7CYG4, and the model ships in 4GB/6GB/8GB SKUs. The existing device_presets.json value 4194304 (4*1048576) is a nominal calculation from commercial 4GB RAM and was not retained under the no-calculation rule.
- props.gsm.version.baseband: marked `absent`; no direct SM-A155F / A155FXXS7CYG4 runtime capture supports a value or format.
- props.kernel.version (#1 SMP PREEMPT ...): not found verbatim for A155FXXS7CYG4; left unset. (The existing preset has '#1 SMP PREEMPT Thu Jul 31 08:40:06 UTC 2025'; a different A15 variant with the same KMI kernel reports '#1 SMP PREEMPT Thu Jul 31 00:05:14 UTC 2025'.)
- ro.system_dlkm.build.fingerprint: the a15 firmware has no system_dlkm partition and SM-A155F getprop exposes no ro.system_dlkm.* keys. The complete system_dlkm policy is `absent`; no identity, release or fingerprint is synthesized.

**Notes:**

- All 13 base fields from HideMyDevice/docs/device-builds.md match the exact tadiphone dumps and Samfrew verbatim; none were altered.
- Top-level 'fingerprint' is set explicitly to the canonical documented value samsung/a15nsxx/a15:15/AP3A.240905.015.A2/A155FXXS7CYG4:user/release-keys (identical to DeviceProfile.derivedFingerprint()) as required by the approved design and validator.
- Discrepancy vs existing device_presets.json (SM-A155F): socModel changed from 'MT6789' (platform name, ro.board.platform / ro.vendor.mediatek.platform) to 'MT6789V/CD', which is the actual ro.soc.model in a real SM-A155F getprop (real-device-props.js) and the CPU hardware ID on Android 15 with the exact kernel (deviceinfohw 116307/114022).
- Discrepancy vs existing device_presets.json (SM-A155F): memoryKb changed from 4194304 to 0; added verified ro.vendor_dlkm.build.fingerprint (12/SP1A.210812.016) and release=12 keys, plus explicit abilist64/abilist32. All other existing props (display.id, bootloader, gralloc=common, vendor/odm/bootimage GRF 12, dates, host SWDM8403, user dpi, base_os, first_api_level=34) match the exact dumps.
- ro.build.date preserves the exact double space in 'Fri Aug  1 11:00:23 KST 2025' from system/system/build.prop. ro.product.first_api_level is 34 (Android 14 launch) while vendor GRF release is 12.

**Sources by field group:**

- **base fields and partitions**
  - [https://dumps.tadiphone.dev/dumps/samsung/a15/plain/odm/etc/build.prop?h=a15nsxx-user-15-AP3A.240905.015.A2-A155FXXS7CYG4-release-keys](https://dumps.tadiphone.dev/dumps/samsung/a15/plain/odm/etc/build.prop?h=a15nsxx-user-15-AP3A.240905.015.A2-A155FXXS7CYG4-release-keys) — Exact dump: ro.product.odm.brand=samsung, device=a15, manufacturer=samsung, model=SM-A155F, name=a15nsxx; ABIs arm64-v8a,armeabi-v7a,armeabi; GRF ro.odm.build.fingerprint=samsung/a15nsxx/a15:12/SP1A.210812.016/A155FXXS7CYG4:user/release-keys (release 12, sdk 31), ro.odm.build.date.utc=1753952027.
  - [https://dumps.tadiphone.dev/dumps/samsung/a15/plain/vendor/build.prop?h=a15nsxx-user-15-AP3A.240905.015.A2-A155FXXS7CYG4-release-keys](https://dumps.tadiphone.dev/dumps/samsung/a15/plain/vendor/build.prop?h=a15nsxx-user-15-AP3A.240905.015.A2-A155FXXS7CYG4-release-keys) — Exact dump: ro.product.board=a15, ro.board.platform=mt6789, ro.vendor.build.fingerprint=samsung/a15nsxx/a15:12/SP1A.210812.016/A155FXXS7CYG4:user/release-keys (release 12), ro.vendor.build.date.utc=1753952027, patch 2025-08-01, ro.product.first_api_level=34 (ro.board.first_api_level=31), ro.hardware.egl=meow, ro.hardware.vulkan=mali, ro.hardware.gralloc=common, ro.sf.lcd_density=450.
  - [https://dumps.tadiphone.dev/dumps/samsung/a15/plain/system/system/build.prop?h=a15nsxx-user-15-AP3A.240905.015.A2-A155FXXS7CYG4-release-keys](https://dumps.tadiphone.dev/dumps/samsung/a15/plain/system/system/build.prop?h=a15nsxx-user-15-AP3A.240905.015.A2-A155FXXS7CYG4-release-keys) — Exact dump: ro.build.id=AP3A.240905.015.A2, ro.build.PDA=A155FXXS7CYG4, ro.build.display.id=AP3A.240905.015.A2.A155FXXS7CYG4, release 15 / sdk 35, patch 2025-08-01, ro.build.version.base_os=samsung/a15nsxx/a15:15/AP3A.240905.015.A2/A155FXXU6CYE8:user/release-keys, ro.build.product=a15, ro.product.system.device=a15, ro.build.characteristics=phone, ro.build.date='Fri Aug  1 11:00:23 KST 2025', ro.build.date.utc=1754013623, ro.build.host=SWDM8403, ro.build.user=dpi, ro.build.changelist=31154426.
  - [https://raw.githubusercontent.com/ryccoatika/frida-playground/main/scripts/real-device-props.js](https://raw.githubusercontent.com/ryccoatika/frida-playground/main/scripts/real-device-props.js) — Real SM-A155F getprop (XID, Android 14 A155FXXS1AXA4): ro.bootloader=PDA, ro.product.first_api_level=34, ro.product.cpu.abilist=arm64-v8a,armeabi-v7a,armeabi, ro.hardware=mt6789, ro.hardware.egl=meow, ro.hardware.vulkan=mali, ro.hardware.gralloc=common, ro.sf.lcd_density=450, ro.soc.manufacturer=Mediatek, ro.soc.model=MT6789V/CD; vendor/odm/bootimage/vendor_dlkm fingerprints all use 12/SP1A.210812.016/<PDA>; no ro.system_dlkm.* properties exist.
- **bootloader baseband kernel**
  - [https://samfrew.com/download/Galaxy__A15__/Ob1i/XSG/A155FXXS7CYG4/A155FOJM7CYG4](https://samfrew.com/download/Galaxy__A15__/Ob1i/XSG/A155FXXS7CYG4/A155FOJM7CYG4) — Firmware A155FXXS7CYG4 (PDA/BL and Modem A155FXXS7CYG4, CSC A155FOJM7CYG4), One UI 7.0 / Android 15 (API 35), patch Aug 1 2025, built Aug 1 2025, changelist 31154426, bootloader level 7, launched with Android 14, 64-bit and 32-bit apps, vendor base Android 12, kernel 5.10.226-android12-9-31117096.
  - [https://doc.samsungmobile.com/SM-A155F/029122240223/ind.html](https://doc.samsungmobile.com/SM-A155F/029122240223/ind.html) — Official Samsung update notice: Build A155FXXS7CYG4, Android 15, release 2025-08-19, security patch 2025-08-01.
  - [https://deviceinfohw.ru/devices/item.php?item=116307](https://deviceinfohw.ru/devices/item.php?item=116307) — SM-A155F (a15nsxx) on Android 15 (API 35) with exact kernel 5.10.226-android12-9-31117096: RESOLUTION=2340x1080, CPU=MT6789V/CD, CORES=8, GPU_VENDOR=ARM, GPU_MODEL=Mali-G57 MC2, GPU_VERSION=3.2 v1.r32p1-01eac0.3d0f892e790e4319a235910ce1559a8a.
- **soc gpu display cpu memory**
  - [https://opengles.gpuinfo.org/displayreport.php?id=7930](https://opengles.gpuinfo.org/displayreport.php?id=7930) — Real SM-A155F Android 15 GLES capture: GL_VENDOR=ARM, GL_RENDERER=Mali-G57 MC2, GL_VERSION=OpenGL ES 3.2 v1.r32p1-01eac0.3d0f892e790e4319a235910ce1559a8a (identical driver hash to deviceinfohw Android 15 item), CPU cores=8.
  - [https://www.samsung.com/ae/smartphones/galaxy-a/galaxy-a15-blue-black-128gb-sm-a155fzkgmea](https://www.samsung.com/ae/smartphones/galaxy-a/galaxy-a15-blue-black-128gb-sm-a155fzkgmea) — Official Samsung SM-A155F specifications: CPU Type Octa-Core (2.2GHz, 2GHz), Resolution (Main Display) 1080 x 2340 (FHD+).
  - [https://mcdonalds.ro/sites/default/files/2025-11/GMAL%20Android%20supported%20devices.pdf](https://mcdonalds.ro/sites/default/files/2025-11/GMAL%20Android%20supported%20devices.pdf) — Android telemetry for samsung a15: RAM (TotalMem) range 3815-8028MB across 4GB/6GB/8GB SKUs (confirms MemTotal is SKU-dependent and lower than nominal RAM).
  - [https://github.com/BuSung-dev/Root-My-Galaxy-Payloads/blob/main/docs/SM-A155N-A155NKSS6BYH1.md](https://github.com/BuSung-dev/Root-My-Galaxy-Payloads/blob/main/docs/SM-A155N-A155NKSS6BYH1.md) — Reference only (same kernel build 5.10.226-android12-9-31117096 on SM-A155N): embedded banner 'Linux version 5.10.226-android12-9-31117096 (build-user@build-host) ... #1 SMP PREEMPT Thu Jul 31 00:05:14 UTC 2025'.

### 4. Galaxy A26 5G (SM-A266B)

**Identity:** `samsung/a26xxx/a26x`<br>
**Build:** `AP3A.240905.015.A2` / `A266BXXU1AYB5`<br>
**Security patch:** `2025-02-01`<br>
**Fingerprint:** `samsung/a26xxx/a26x:15/AP3A.240905.015.A2/A266BXXU1AYB5:user/release-keys`

| Runtime/hardware field | Value |
|---|---|
| SoC | Samsung / s5e8835 |
| GPU | ARM / Mali-G68 |
| EGL / Vulkan | mali / mali |
| Display | 1080 x 2340 @ 450 dpi |
| CPU cores | 8 |
| Memory (KiB) | unresolved |
`props` entries: 31.

**Unresolved / verification limits:**

- memoryKb: set to 0. No /proc/meminfo MemTotal kB value was found for exact build A266BXXU1AYB5, and SM-A266B ships in 6GB and 8GB RAM SKUs (TotalMem ranges 5690-7798MB across SKUs; Geekbench reports 5.17 GB on the 6GB SKU, but no exact kB figure was verified).
- props.gsm.version.baseband: marked `absent`; the modem package name is not a direct SM-A266B / A266BXXU1AYB5 runtime capture.
- props.kernel.version (#1 SMP PREEMPT ...): not found verbatim for A266BXXU1AYB5; left unset. (A later SM-A266B Android 15 build A266BXXS4AYGA uses '#1 SMP PREEMPT Fri Aug 1 16:21:12 KST 2025', which is not this build.)

**Notes:**

- All 13 base fields from HideMyDevice/docs/device-builds.md match the exact tadiphone dumps and Samfrew verbatim; none were altered.
- Top-level 'fingerprint' is set explicitly to the canonical documented value samsung/a26xxx/a26x:15/AP3A.240905.015.A2/A266BXXU1AYB5:user/release-keys (identical to DeviceProfile.derivedFingerprint()) as required by the approved design and validator.
- Important first_api_level detail: exact vendor/build.prop sets ro.product.first_api_level=35 even though ro.board.first_api_level=33 and vendor/odm/bootimage/vendor_dlkm/system_dlkm carry the Android 13 GRF fingerprint (TP1A.220624.014). Value 35 is kept verbatim from the exact dump, not inferred from the SoC or vendor base.
- gpuRenderer is 'Mali-G68' verbatim from real SM-A266B GLES GL_RENDERER (opengles.gpuinfo.org id=8167), matching the exact Android 15 driver build hash in deviceinfohw item 116410; Device Info HW labels the hardware 'Mali-G68 MP5' from kernel sysfs, but Android GLES reports 'Mali-G68'.
- system_ext on a26x is not a separate top-level partition in the dump; its build.prop lives at system/system/system_ext/etc/build.prop and uses device 'essi'. props sets ro.build.product=essi, all GRF release keys to 13, and explicit 64+32 ABIs.

**Sources by field group:**

- **base fields and partitions**
  - [https://dumps.tadiphone.dev/dumps/samsung/a26x/plain/odm/etc/build.prop?h=a26xxx-user-15-AP3A.240905.015.A2-A266BXXU1AYB5-release-keys](https://dumps.tadiphone.dev/dumps/samsung/a26x/plain/odm/etc/build.prop?h=a26xxx-user-15-AP3A.240905.015.A2-A266BXXU1AYB5-release-keys) — Exact dump: ro.product.odm.brand=samsung, device=a26x, manufacturer=samsung, model=SM-A266B, name=a26xxx; ABIs arm64-v8a,armeabi-v7a,armeabi; GRF ro.odm.build.fingerprint=samsung/a26xxx/a26x:13/TP1A.220624.014/A266BXXU1AYB5:user/release-keys (release 13, sdk 33).
  - [https://dumps.tadiphone.dev/dumps/samsung/a26x/plain/vendor/build.prop?h=a26xxx-user-15-AP3A.240905.015.A2-A266BXXU1AYB5-release-keys](https://dumps.tadiphone.dev/dumps/samsung/a26x/plain/vendor/build.prop?h=a26xxx-user-15-AP3A.240905.015.A2-A266BXXU1AYB5-release-keys) — Exact dump: ro.product.board=s5e8835, ro.board.platform=erd8835 (distinct), ro.vendor.build.fingerprint=samsung/a26xxx/a26x:13/TP1A.220624.014/A266BXXU1AYB5:user/release-keys (release 13), ro.vendor.build.date.utc=1739449136, patch 2025-02-01, ro.product.first_api_level=35 (ro.board.first_api_level=33), ro.soc.manufacturer=Samsung, ro.soc.model=s5e8835, ro.hardware.egl=mali, ro.hardware.vulkan=mali, ro.sf.lcd_density=450.
  - [https://dumps.tadiphone.dev/dumps/samsung/a26x/plain/system/system/build.prop?h=a26xxx-user-15-AP3A.240905.015.A2-A266BXXU1AYB5-release-keys](https://dumps.tadiphone.dev/dumps/samsung/a26x/plain/system/system/build.prop?h=a26xxx-user-15-AP3A.240905.015.A2-A266BXXU1AYB5-release-keys) — Exact dump: ro.build.id=AP3A.240905.015.A2, ro.build.PDA=A266BXXU1AYB5, ro.build.display.id=AP3A.240905.015.A2.A266BXXU1AYB5, release 15 / sdk 35, patch 2025-02-01, ro.build.product=essi, ro.product.system.device=essi, ro.build.characteristics=phone, ro.build.date='Thu Feb 13 21:19:55 KST 2025', ro.build.date.utc=1739449195, ro.build.host=21DK7A12, ro.build.user=dpi, ro.build.changelist=30526524.
  - [https://dumps.tadiphone.dev/dumps/samsung/a26x/plain/product/etc/build.prop?h=a26xxx-user-15-AP3A.240905.015.A2-A266BXXU1AYB5-release-keys](https://dumps.tadiphone.dev/dumps/samsung/a26x/plain/product/etc/build.prop?h=a26xxx-user-15-AP3A.240905.015.A2-A266BXXU1AYB5-release-keys) — Exact dump: ro.product.build.fingerprint=samsung/a26xxx/essi:15/AP3A.240905.015.A2/A266BXXU1AYB5:user/release-keys and ro.product.product.device=essi.
  - [https://dumps.tadiphone.dev/dumps/samsung/a26x/plain/system/system/system_ext/etc/build.prop?h=a26xxx-user-15-AP3A.240905.015.A2-A266BXXU1AYB5-release-keys](https://dumps.tadiphone.dev/dumps/samsung/a26x/plain/system/system/system_ext/etc/build.prop?h=a26xxx-user-15-AP3A.240905.015.A2-A266BXXU1AYB5-release-keys) — Exact dump (system_ext folded under system): ro.system_ext.build.fingerprint=samsung/a26xxx/essi:15/AP3A.240905.015.A2/A266BXXU1AYB5:user/release-keys and ro.product.system_ext.device=essi.
  - [https://dumps.tadiphone.dev/dumps/samsung/a26x/plain/init_boot/ramdisk/system/etc/ramdisk/build.prop?h=a26xxx-user-15-AP3A.240905.015.A2-A266BXXU1AYB5-release-keys](https://dumps.tadiphone.dev/dumps/samsung/a26x/plain/init_boot/ramdisk/system/etc/ramdisk/build.prop?h=a26xxx-user-15-AP3A.240905.015.A2-A266BXXU1AYB5-release-keys) — Exact dump: ro.bootimage.build.fingerprint=samsung/a26xxx/a26x:13/TP1A.220624.014/A266BXXU1AYB5:user/release-keys (release 13).
  - [https://dumps.tadiphone.dev/dumps/samsung/a26x/plain/vendor_dlkm/etc/build.prop?h=a26xxx-user-15-AP3A.240905.015.A2-A266BXXU1AYB5-release-keys](https://dumps.tadiphone.dev/dumps/samsung/a26x/plain/vendor_dlkm/etc/build.prop?h=a26xxx-user-15-AP3A.240905.015.A2-A266BXXU1AYB5-release-keys) — Exact dump: ro.vendor_dlkm.build.fingerprint=samsung/a26xxx/a26x:13/TP1A.220624.014/A266BXXU1AYB5:user/release-keys (release 13).
  - [https://dumps.tadiphone.dev/dumps/samsung/a26x/plain/system_dlkm/etc/build.prop?h=a26xxx-user-15-AP3A.240905.015.A2-A266BXXU1AYB5-release-keys](https://dumps.tadiphone.dev/dumps/samsung/a26x/plain/system_dlkm/etc/build.prop?h=a26xxx-user-15-AP3A.240905.015.A2-A266BXXU1AYB5-release-keys) — Exact dump: ro.system_dlkm.build.fingerprint=samsung/a26xxx/a26x:13/TP1A.220624.014/A266BXXU1AYB5:user/release-keys (release 13).
- **bootloader baseband kernel**
  - [https://samfrew.com/download/Galaxy__A26__5G__/w4q4/EUX/A266BXXU1AYB5/A266BOXM1AYB5](https://samfrew.com/download/Galaxy__A26__5G__/w4q4/EUX/A266BXXU1AYB5/A266BOXM1AYB5) — Firmware A266BXXU1AYB5 (PDA/BL and Modem A266BXXU1AYB5, CSC A266BOXM1AYB5), One UI 7.0 / Android 15 (API 35), patch Feb 1 2025, built Feb 13 2025, changelist 30526524, bootloader level 1, launched with Android 15, 64-bit and 32-bit apps, vendor base Android 13, kernel 5.15.153-android13-3-30582756.
  - [https://deviceinfohw.ru/devices/item.php?item=116410](https://deviceinfohw.ru/devices/item.php?item=116410) — SM-A266B (a26xxx) on Android 15 (API 35) with exact kernel 5.15.153-android13-3-30582756: RESOLUTION=2340x1080, CPU=s5e8835 (4x Cortex-A78 + 4x Cortex-A55), CORES=8, GPU_VENDOR=ARM, GPU driver 3.2 v1.r38p1-01eac0-mbs2v41_0.0b37450fbb12e582df79a7906d0ad856.
  - [https://raw.githubusercontent.com/Architit/RADRILONIUMA/6bb20caf0804d32acad6719e7470d535de1993cb/data/sync/mobile_cloud_backup/DEV_02_ATESIRT_20261018_013059/build_props.txt](https://raw.githubusercontent.com/Architit/RADRILONIUMA/6bb20caf0804d32acad6719e7470d535de1993cb/data/sync/mobile_cloud_backup/DEV_02_ATESIRT_20261018_013059/build_props.txt) — Real SM-A266B getprop (EUX, later Android 16 build): ro.bootloader=PDA, ro.hardware=s5e8835, ro.board.platform=erd8835, ro.soc.manufacturer=Samsung, ro.soc.model=s5e8835, ro.product.first_api_level=35, ro.sf.lcd_density=450, ABIs arm64-v8a,armeabi-v7a,armeabi, vendor/odm/bootimage/vendor_dlkm/system_dlkm fingerprints stay on 13/TP1A.220624.014.
- **soc gpu display cpu memory**
  - [https://opengles.gpuinfo.org/displayreport.php?id=8167](https://opengles.gpuinfo.org/displayreport.php?id=8167) — Real SM-A266B GLES capture with identical Mali driver hash v1.r38p1-01eac0-mbs2v41_0.0b37450fbb12e582df79a7906d0ad856: GL_VENDOR=ARM, GL_RENDERER=Mali-G68 (no MC/MP suffix in GLES GL_RENDERER), Screen width=1080, Screen height=2340, CPU cores=8.
  - [https://www.samsung.com/in/smartphones/galaxy-a/galaxy-a26-5g-black-128gb-sm-a266bzkmins](https://www.samsung.com/in/smartphones/galaxy-a/galaxy-a26-5g-black-128gb-sm-a266bzkmins) — Official Samsung Galaxy A26 5G (SM-A266B) specifications: CPU Type Octa-Core (2.4GHz, 2GHz), Resolution (Main Display) 1080 x 2340 (FHD+).
  - [https://techisor.com/CallZap-supported-device-list.pdf](https://techisor.com/CallZap-supported-device-list.pdf) — Android telemetry for samsung a26x: RAM (TotalMem) range 5690-7798MB across 6GB/8GB SKUs (also Geekbench 6 CPU #8342648 reports 5.17 GB usable memory on a 6GB SM-A266B).

### 5. Galaxy A34 5G (SM-A346E)

**Identity:** `samsung/a34xdxx/a34x`<br>
**Build:** `AP3A.240905.015.A2` / `A346EXXU9DYF4`<br>
**Security patch:** `2025-05-01`<br>
**Fingerprint:** `samsung/a34xdxx/a34x:15/AP3A.240905.015.A2/A346EXXU9DYF4:user/release-keys`

| Runtime/hardware field | Value |
|---|---|
| SoC | Mediatek / MT6877V/TTZA |
| GPU | ARM / Mali-G68 MC4 |
| EGL / Vulkan | meow / mali |
| Display | 1080 x 2340 @ 450 dpi |
| CPU cores | 8 |
| Memory (KiB) | unresolved |
`props` entries: 12.

**Unresolved / verification limits:**

- memoryKb: set to 0. No /proc/meminfo MemTotal kB value was found for exact build A346EXXU9DYF4, and SM-A346E ships in 6GB and 8GB RAM SKUs (Android TotalMem ranges 5720-7854MB across SKUs).
- props.gsm.version.baseband: marked `absent`; neither the modem package nor another A34 variant proves the runtime value for SM-A346E / A346EXXU9DYF4.
- props.kernel.version (#1 SMP PREEMPT ...): not found verbatim for A346EXXU9DYF4; left unset.
- ro.soc.model on exact SM-A346E Android 15 getprop: corroborated via same-hardware SM-A346B getprop (MT6877V/TTZA) and SM-A346E Android 15 deviceinfohw CPU field (MT6877V/TTZA); exact vendor/build.prop itself does not list ro.soc.model (only ro.vendor.mediatek.platform=MT6877).

**Notes:**

- All 13 base fields from HideMyDevice/docs/device-builds.md match the exact tadiphone dumps and Samsung/Samfrew verbatim; none were altered.
- Top-level 'fingerprint' is set explicitly to the canonical documented value samsung/a34xdxx/a34x:15/AP3A.240905.015.A2/A346EXXU9DYF4:user/release-keys (identical to DeviceProfile.derivedFingerprint()) as required by the approved design and validator.
- Unlike dm3q/e1s/a15/a26x, the One UI 7.0 (Android 15) build of a34x rebuilt the cited partitions (system, system_ext, product, vendor, odm, bootimage, vendor_dlkm) onto 15/AP3A.240905.015.A2 with release-keys. Their defaults need no exact overrides. The cited evidence does not cover system_dlkm, so that partition is `passthrough`, not `absent`.
- kernel.osrelease '6.6.50-android15-8-maybe-dirty-4k' is verbatim from Samfrew's kernel reader and confirmed on-device by SM-A346E Android 15 (deviceinfohw 122130); 'maybe-dirty' is Samsung/MediaTek's actual shipping kernel string, not a placeholder.
- gpuVendor/gpuRenderer use the native GLES strings ('ARM' / 'Mali-G68 MC4') verified on SM-A346E (gpuinfo 7160, deviceinfohw 122130); Android 15 WebView may report ANGLE-on-Vulkan strings (gpuinfo 7888). egl='meow' and vulkan='mali' are verbatim from exact vendor/build.prop.

**Sources by field group:**

- **base fields and partitions**
  - [https://dumps.tadiphone.dev/dumps/samsung/a34x/plain/odm/etc/build.prop?h=a34xdxx-user-15-AP3A.240905.015.A2-A346EXXU9DYF4-release-keys](https://dumps.tadiphone.dev/dumps/samsung/a34x/plain/odm/etc/build.prop?h=a34xdxx-user-15-AP3A.240905.015.A2-A346EXXU9DYF4-release-keys) — Exact dump: ro.product.odm.brand=samsung, device=a34x, manufacturer=samsung, model=SM-A346E, name=a34xdxx; ABIs arm64-v8a,armeabi-v7a,armeabi; ro.odm.build.fingerprint=samsung/a34xdxx/a34x:15/AP3A.240905.015.A2/A346EXXU9DYF4:user/release-keys (release 15, sdk 35 — all partitions updated to Android 15).
  - [https://dumps.tadiphone.dev/dumps/samsung/a34x/plain/vendor/build.prop?h=a34xdxx-user-15-AP3A.240905.015.A2-A346EXXU9DYF4-release-keys](https://dumps.tadiphone.dev/dumps/samsung/a34x/plain/vendor/build.prop?h=a34xdxx-user-15-AP3A.240905.015.A2-A346EXXU9DYF4-release-keys) — Exact dump: ro.product.board=a34x, ro.board.platform=mt6877, ro.vendor.build.fingerprint=samsung/a34xdxx/a34x:15/AP3A.240905.015.A2/A346EXXU9DYF4:user/release-keys (release 15), ro.vendor.build.date.utc=1750247100, patch 2025-05-01, ro.product.first_api_level=33 (ro.board.first_api_level=30), ro.hardware.egl=meow, ro.hardware.vulkan=mali, ro.sf.lcd_density=450.
  - [https://dumps.tadiphone.dev/dumps/samsung/a34x/plain/system/system/build.prop?h=a34xdxx-user-15-AP3A.240905.015.A2-A346EXXU9DYF4-release-keys](https://dumps.tadiphone.dev/dumps/samsung/a34x/plain/system/system/build.prop?h=a34xdxx-user-15-AP3A.240905.015.A2-A346EXXU9DYF4-release-keys) — Exact dump: ro.build.id=AP3A.240905.015.A2, ro.build.PDA=A346EXXU9DYF4, ro.build.display.id=AP3A.240905.015.A2.A346EXXU9DYF4, release 15 / sdk 35, patch 2025-05-01, ro.build.product=a34x, ro.product.system.device=a34x, ro.build.characteristics=phone, ro.build.date='Wed Jun 18 20:33:48 KST 2025', ro.build.date.utc=1750246428, ro.build.host=SWDK6504, ro.build.user=dpi, ro.build.changelist=31154426.
  - [https://dumps.tadiphone.dev/dumps/samsung/a34x/plain/product/etc/build.prop?h=a34xdxx-user-15-AP3A.240905.015.A2-A346EXXU9DYF4-release-keys](https://dumps.tadiphone.dev/dumps/samsung/a34x/plain/product/etc/build.prop?h=a34xdxx-user-15-AP3A.240905.015.A2-A346EXXU9DYF4-release-keys) — Exact dump: ro.product.build.fingerprint=samsung/a34xdxx/a34x:15/AP3A.240905.015.A2/A346EXXU9DYF4:user/release-keys and ro.product.product.device=a34x.
  - [https://dumps.tadiphone.dev/dumps/samsung/a34x/plain/system_ext/etc/build.prop?h=a34xdxx-user-15-AP3A.240905.015.A2-A346EXXU9DYF4-release-keys](https://dumps.tadiphone.dev/dumps/samsung/a34x/plain/system_ext/etc/build.prop?h=a34xdxx-user-15-AP3A.240905.015.A2-A346EXXU9DYF4-release-keys) — Exact dump: ro.system_ext.build.fingerprint=samsung/a34xdxx/a34x:15/AP3A.240905.015.A2/A346EXXU9DYF4:user/release-keys and ro.product.system_ext.device=a34x.
  - [https://dumps.tadiphone.dev/dumps/samsung/a34x/plain/init_boot/ramdisk/system/etc/ramdisk/build.prop?h=a34xdxx-user-15-AP3A.240905.015.A2-A346EXXU9DYF4-release-keys](https://dumps.tadiphone.dev/dumps/samsung/a34x/plain/init_boot/ramdisk/system/etc/ramdisk/build.prop?h=a34xdxx-user-15-AP3A.240905.015.A2-A346EXXU9DYF4-release-keys) — Exact dump: ro.bootimage.build.fingerprint=samsung/a34xdxx/a34x:15/AP3A.240905.015.A2/A346EXXU9DYF4:user/release-keys (release 15).
  - [https://dumps.tadiphone.dev/dumps/samsung/a34x/plain/vendor_dlkm/etc/build.prop?h=a34xdxx-user-15-AP3A.240905.015.A2-A346EXXU9DYF4-release-keys](https://dumps.tadiphone.dev/dumps/samsung/a34x/plain/vendor_dlkm/etc/build.prop?h=a34xdxx-user-15-AP3A.240905.015.A2-A346EXXU9DYF4-release-keys) — Exact dump: ro.vendor_dlkm.build.fingerprint=samsung/a34xdxx/a34x:15/AP3A.240905.015.A2/A346EXXU9DYF4:user/release-keys (release 15).
- **bootloader baseband kernel**
  - [https://samfrew.com/download/Galaxy__A34__5G__/mach/INS/A346EXXU9DYF4/A346EODM9DYF4](https://samfrew.com/download/Galaxy__A34__5G__/mach/INS/A346EXXU9DYF4/A346EODM9DYF4) — Firmware A346EXXU9DYF4 (PDA/BL and Modem A346EXXU9DYF4, CSC A346EODM9DYF4), One UI 7.0 / Android 15 (API 35), patch May 1 2025, built Jun 18 2025, changelist 31154426, bootloader level 9, launched with Android 13, 64-bit and 32-bit apps, kernel 6.6.50-android15-8-maybe-dirty-4k.
  - [https://doc.samsungmobile.com/SM-A346E/026668230410/eng.html](https://doc.samsungmobile.com/SM-A346E/026668230410/eng.html) — Official Samsung update notice for SM-A346E: Build Number A346EXXU9DYF4, Android version V (Android 15), release date 2025-06-30, security patch level 2025-05-01.
  - [https://deviceinfohw.ru/devices/item.php?item=122130](https://deviceinfohw.ru/devices/item.php?item=122130) — SM-A346E (a34xdxx) on Android 15 (API 35) with exact kernel 6.6.50-android15-8-maybe-dirty-4k: RESOLUTION=2340x1080, CPU=MT6877V/TTZA (2x Cortex-A78 + 6x Cortex-A55), CORES=8, GPU_VENDOR=ARM, GPU_MODEL=Mali-G68 MC4, GPU_VERSION=3.2 v1.r49p1-03bet0.5f9a92adb22346da069f00be2943f72a.Ifb7278e11167f1889ef1a03a0ad9437d3.
  - [https://raw.githubusercontent.com/Kampfdackel5/attestationchecker/5af76bd2f13e377def4aa3e4f369c36ccc0e3306/data_and_scripts/getprop_data/SM-A346B_1746617497_props.txt](https://raw.githubusercontent.com/Kampfdackel5/attestationchecker/5af76bd2f13e377def4aa3e4f369c36ccc0e3306/data_and_scripts/getprop_data/SM-A346B_1746617497_props.txt) — Same a34x hardware (SM-A346B): ro.bootloader=PDA, ro.hardware=mt6877, ro.board.platform=mt6877, ro.soc.manufacturer=Mediatek, ro.soc.model=MT6877V/TTZA, ro.product.first_api_level=33, ro.sf.lcd_density=450, ro.hardware.egl=meow, ro.hardware.vulkan=mali, ABIs arm64-v8a,armeabi-v7a,armeabi.
- **soc gpu display cpu memory**
  - [https://opengles.gpuinfo.org/displayreport.php?id=7160](https://opengles.gpuinfo.org/displayreport.php?id=7160) — Real SM-A346E native GLES capture: GL_VENDOR=ARM, GL_RENDERER=Mali-G68 MC4, CPU cores=8.
  - [https://opengles.gpuinfo.org/displayreport.php?id=7888](https://opengles.gpuinfo.org/displayreport.php?id=7888) — Real SM-A346E Android 15 report (Aug 2025, WebView ANGLE): GL_VENDOR=Google Inc. (ARM), GL_RENDERER=ANGLE (ARM, Vulkan 1.3.278 (Mali-G68 MC4 (0x92041010)), Mali-G68 MC4-49.1.0), CPU cores=8.
  - [https://www.samsung.com/africa_en/smartphones/galaxy-a/galaxy-a34-5g-graphite-128gb-sm-a346ezkaafa](https://www.samsung.com/africa_en/smartphones/galaxy-a/galaxy-a34-5g-graphite-128gb-sm-a346ezkaafa) — Official Samsung SM-A346E specifications: CPU Type Octa-Core (2.6GHz, 2GHz), Resolution (Main Display) 1080 x 2340 (FHD+).
  - [https://techisor.com/CallZap-supported-device-list.pdf](https://techisor.com/CallZap-supported-device-list.pdf) — Android telemetry for samsung a34x: RAM (TotalMem) range 5720-7854MB across 6GB/8GB SKUs (also listed in McDonald's GMAL supported devices PDF as 5744-7854MB).

### 6. Xiaomi 15 Ultra (25010PN30G)

**Identity:** `Xiaomi/xuanyuan_global/xuanyuan`<br>
**Build:** `AQ3A.240912.001` / `OS2.0.202.0.VOAMIXM`<br>
**Security patch:** `2025-06-01`<br>
**Fingerprint:** `Xiaomi/xuanyuan_global/xuanyuan:15/AQ3A.240912.001/OS2.0.202.0.VOAMIXM:user/release-keys`

| Runtime/hardware field | Value |
|---|---|
| SoC | QTI / SM8750 |
| GPU | Qualcomm / Adreno (TM) 830 |
| EGL / Vulkan | adreno / adreno |
| Display | 1440 x 3200 @ 600 dpi |
| CPU cores | 8 |
| Memory (KiB) | unresolved |
`props` entries: 49.

**Unresolved / verification limits:**

- memoryKb: set to 0. No Android/getprop /proc/meminfo MemTotal was found for exact build OS2.0.202.0.VOAMIXM, and 25010PN30G ships in 12GB/16GB RAM SKUs whose Android-visible MemTotal differs from nominal RAM (e.g. a 16GB unit reports ~14.8 GB to Android). Nominal 12*1048576 or 16*1048576 would violate the no-commercial-RAM-calculation rule.
- props.gsm.version.baseband: marked `absent`. On Qualcomm HyperOS, gsm.version.baseband is populated from the modem (MPSS) at runtime and is absent from all build.prop files; no getprop capture of gsm.version.baseband for 25010PN30G / OS2.0.202.0.VOAMIXM was found.

**Notes:**

- All 13 base fields from HideMyDevice/docs/device-builds.md match the exact tadiphone OS2.0.202.0.VOAMIXM dumps verbatim; none were altered.
- Top-level 'fingerprint' is set explicitly to the canonical documented value (identical to DeviceProfile.derivedFingerprint()). AOSP init derives ro.build.fingerprint from ro.product.* (odm) + system release/buildId/incremental because ro.build.fingerprint is not stored literally in system/build.prop.
- No GRF downgrade on xuanyuan: vendor and odm fingerprints already report Android 15 / AQ3A.240912.001. However, system/system_ext use qti/missi/missi, product uses Xiaomi/xuanyuan/miproduct, and odm_dlkm uses Xiaomi/mivendor/mivendor; these partition exceptions are pinned in props instead of unifying every partition.
- HyperOS build metadata: ro.build.description and ro.build.flavor use 'missi-user' (not 'xuanyuan_global-user'), and ro.build.product=missi; DeviceProfile.toProperties() would otherwise synthesize xuanyuan_global-user and ro.build.product=xuanyuan.
- Bootloader: real Xiaomi/HyperOS devices export ro.bootloader=unknown. It is pinned in props because leaving ro.bootloader blank makes ConfigManager.getBuildBootloader() generate a synthetic '<device>-x.y-...' string from bootloader.prefix. The historical houji/emerald profiles omitted it.
- ro.build.version.sdk_full is absent on Android 15 (introduced with Android 16) and ro.build.version.base_os is empty on a clean full build, so neither is fabricated.
- Per-partition ro.product.<partition>.{brand,manufacturer,model,name,device} identities verified from literal generate-common-build-props and retail SKU import lines (AOSP load order). Pinned 19 differing keys in props so DeviceProfile's fan-out does not overwrite them with the main retail identity. Partitions whose 5 identity fields already match main retail (no override needed): odm, vendor_dlkm, system_dlkm, bootimage.
- odm_dlkm completeness: The odm_dlkm policy is `passthrough`; all 5 literal ro.product.odm_dlkm.{brand,manufacturer,model,name,device} keys and ro.odm_dlkm.build.version.release{,_or_codename} from the exact dump are pinned in props (preventing host-partition leakage on odm_dlkm).

**Sources by field group:**

- **base fields and partitions**
  - [https://dumps.tadiphone.dev/dumps/xiaomi/xuanyuan/plain/system/system/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.202.0.VOAMIXM-release-keys](https://dumps.tadiphone.dev/dumps/xiaomi/xuanyuan/plain/system/system/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.202.0.VOAMIXM-release-keys) — Exact dump: ro.build.id=AQ3A.240912.001, release=15, sdk=35, security_patch=2025-06-01, incremental=OS2.0.202.0.VOAMIXM, ro.build.flavor=missi-user, ro.build.description='missi-user 15 AQ3A.240912.001 OS2.0.202.0.VOAMIXM release-keys', ro.build.product=missi, ro.build.date='Tue Jul  1 11:30:40 CST 2025', ro.build.date.utc=1751340640, ro.build.host=pangu-build-component-system-152022-mx36c-68h75-0br7n, ro.build.user=builder, ro.system.build.fingerprint=qti/missi/missi:15/AQ3A.240912.001/OS2.0.202.0.VOAMIXM:user/release-keys, ro.product.property_source_order=odm,vendor,product,system_ext,system; no ro.build.version.sdk_full (Android 15).
  - [https://dumps.tadiphone.dev/dumps/xiaomi/xuanyuan/plain/odm/etc/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.202.0.VOAMIXM-release-keys](https://dumps.tadiphone.dev/dumps/xiaomi/xuanyuan/plain/odm/etc/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.202.0.VOAMIXM-release-keys) — Exact dump (highest-priority ro.product source): ro.product.odm.brand=Xiaomi, manufacturer=Xiaomi, model=25010PN30G, name=xuanyuan_global, device=xuanyuan, ro.product.odm.marketname=Xiaomi 15 Ultra; ro.odm.build.fingerprint and ro.vendor.build.fingerprint=Xiaomi/xuanyuan_global/xuanyuan:15/AQ3A.240912.001/OS2.0.202.0.VOAMIXM:user/release-keys (no GRF downgrade); ro.odm.build.date.utc=1751341562; ro.odm.product.cpu.abilist=arm64-v8a (abilist32 empty, abilist64=arm64-v8a).
  - [https://dumps.tadiphone.dev/dumps/xiaomi/xuanyuan/plain/product/etc/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.202.0.VOAMIXM-release-keys](https://dumps.tadiphone.dev/dumps/xiaomi/xuanyuan/plain/product/etc/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.202.0.VOAMIXM-release-keys) — Exact dump: ro.build.characteristics=nosdcard, ro.sf.lcd_density=600 (and persist.miui.density_v2=600), ro.product.build.fingerprint=Xiaomi/xuanyuan/miproduct:15/AQ3A.240912.001/OS2.0.202.0.VOAMIXM:user/release-keys, ro.product.build.16k_page.enabled=false.
  - [https://dumps.tadiphone.dev/dumps/xiaomi/xuanyuan/plain/vendor_dlkm/etc/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.202.0.VOAMIXM-release-keys](https://dumps.tadiphone.dev/dumps/xiaomi/xuanyuan/plain/vendor_dlkm/etc/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.202.0.VOAMIXM-release-keys) — Exact dump: ro.vendor_dlkm.build.fingerprint=Xiaomi/xuanyuan_global/xuanyuan:15/AQ3A.240912.001/OS2.0.202.0.VOAMIXM:user/release-keys.
  - [https://dumps.tadiphone.dev/dumps/xiaomi/xuanyuan/plain/system_dlkm/etc/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.202.0.VOAMIXM-release-keys](https://dumps.tadiphone.dev/dumps/xiaomi/xuanyuan/plain/system_dlkm/etc/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.202.0.VOAMIXM-release-keys) — Exact dump: ro.system_dlkm.build.fingerprint=Xiaomi/xuanyuan_global/xuanyuan:15/AQ3A.240912.001/OS2.0.202.0.VOAMIXM:user/release-keys.
  - [https://dumps.tadiphone.dev/dumps/xiaomi/xuanyuan/plain/init_boot/ramdisk/system/etc/ramdisk/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.202.0.VOAMIXM-release-keys](https://dumps.tadiphone.dev/dumps/xiaomi/xuanyuan/plain/init_boot/ramdisk/system/etc/ramdisk/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.202.0.VOAMIXM-release-keys) — Exact dump: ro.bootimage.build.fingerprint=Xiaomi/xuanyuan_global/xuanyuan:15/AQ3A.240912.001/OS2.0.202.0.VOAMIXM:user/release-keys.
  - [https://dumps.tadiphone.dev/dumps/xiaomi/xuanyuan/plain/vendor/odm_dlkm/etc/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.202.0.VOAMIXM-release-keys](https://dumps.tadiphone.dev/dumps/xiaomi/xuanyuan/plain/vendor/odm_dlkm/etc/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.202.0.VOAMIXM-release-keys) — Exact dump: ro.odm_dlkm.build.fingerprint=Xiaomi/mivendor/mivendor:15/AQ3A.240912.001/OS2.0.202.0.VOAMIXM:user/release-keys (still Android 15, generic mivendor name).
- **bootloader abi kernel buildmeta**
  - [https://github.com/bggRGjQaUbCoE/PiliPlus/issues/2826](https://github.com/bggRGjQaUbCoE/PiliPlus/issues/2826) — On-device runtime capture on xuanyuan (25019PNF3C, HyperOS 4): board=sun, bootloader=unknown, brand=Xiaomi, device=xuanyuan, hardware=qcom, manufacturer=Xiaomi, supportedAbis=arm64-v8a.
  - [https://dumps.tadiphone.dev/dumps/xiaomi/xuanyuan/plain/boot/kernel?h=missi-user-15-AQ3A.240912.001-OS2.0.202.0.VOAMIXM-release-keys](https://dumps.tadiphone.dev/dumps/xiaomi/xuanyuan/plain/boot/kernel?h=missi-user-15-AQ3A.240912.001-OS2.0.202.0.VOAMIXM-release-keys) — Extracted verbatim from the exact build's boot/kernel linux_banner: 'Linux version 6.6.30-android15-8-g67ad22696506-ab12828284-4k (kleaf@build-host) ... #1 SMP PREEMPT Thu Dec 19 17:27:18 UTC 2024'.
  - [https://raw.githubusercontent.com/XiaomiFirmwareUpdater/xmfirmwareupdater.github.io/master/pages/hyperos/updates/xuanyuan/OS2.0.202.0.VOAMIXM.md](https://raw.githubusercontent.com/XiaomiFirmwareUpdater/xmfirmwareupdater.github.io/master/pages/hyperos/updates/xuanyuan/OS2.0.202.0.VOAMIXM.md) — XiaomiFirmwareUpdater entry for xuanyuan_global OS2.0.202.0.VOAMIXM (Android 15.0, Global Stable) matching the OTA package xuanyuan_global-ota_full-OS2.0.202.0.VOAMIXM-user-15.0-14eae08173.zip.
- **soc gpu graphics**
  - [https://dumps.tadiphone.dev/dumps/xiaomi/xuanyuan/plain/vendor/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.202.0.VOAMIXM-release-keys](https://dumps.tadiphone.dev/dumps/xiaomi/xuanyuan/plain/vendor/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.202.0.VOAMIXM-release-keys) — Exact dump: ro.product.board=sun, ro.board.platform=sun, ro.soc.manufacturer=QTI, ro.hardware.egl=adreno, ro.hardware.vulkan=adreno, ro.hwui.use_vulkan=true, ro.opengles.version=196610 (OpenGL ES 3.2), ro.product.first_api_level=35, ro.vendor.build.date.utc=1751340580.
  - [https://dumps.tadiphone.dev/dumps/xiaomi/xuanyuan/plain/vendor/bin/init.qti.qcv.sh?h=missi-user-15-AQ3A.240912.001-OS2.0.202.0.VOAMIXM-release-keys](https://dumps.tadiphone.dev/dumps/xiaomi/xuanyuan/plain/vendor/bin/init.qti.qcv.sh?h=missi-user-15-AQ3A.240912.001-OS2.0.202.0.VOAMIXM-release-keys) — Exact build QCV script: soc_id 618/639 sets ro.vendor.qti.soc_name=sun and ro.vendor.qti.soc_model=$chip_id; vendor/etc/init/init.qti.qcv.rc exports 'setprop ro.soc.model ${ro.vendor.qti.soc_model}'.
  - [https://github.com/qualcomm/GenieX/blob/main/docs/en/get-started/platforms.mdx](https://github.com/qualcomm/GenieX/blob/main/docs/en/get-started/platforms.mdx) — Qualcomm GenieX documentation confirms Android ro.soc.model reports the base chipset ID without variant suffixes: a Snapdragon 8 Elite device reports 'SM8750' (not 'SM8750-AC').
  - [https://deviceinfohw.ru/devices/item.php?item=108113](https://deviceinfohw.ru/devices/item.php?item=108113) — Real 25010PN30G (xuanyuan_global) capture on Android 15 (API 35) with the EXACT same kernel 6.6.30-android15-8-g67ad22696506-ab12828284-4k: GPU_VENDOR=Qualcomm, GPU_MODEL=Adreno (TM) 830, CPU=sm8750, CORES=8 (2x 4.32 GHz + 6x 3.53 GHz), RESOLUTION=3200x1440.
  - [https://github.com/andrlshk/nfshpr_nx2android/issues/144](https://github.com/andrlshk/nfshpr_nx2android/issues/144) — Runtime report from 25010PN30G: SoC=SM8750, GPU=Adreno (TM) 830.
- **display density cpu**
  - [https://www.mi.com/global/product/xiaomi-15-ultra/specs/](https://www.mi.com/global/product/xiaomi-15-ultra/specs/) — Official Xiaomi 15 Ultra specifications: Snapdragon 8 Elite (2 Prime cores up to 4.32GHz + 6 Performance cores up to 3.53GHz = 8 CPU cores), Display Resolution 3200 x 1440.
  - [https://www.deviceinfo.app/devices/xiaomi/15-ultra/](https://www.deviceinfo.app/devices/xiaomi/15-ultra/) — Real-device telemetry for xuanyuan / 25010PN30G: Resolution 1440 x 3200, Screen density 600 dpi (matches ro.sf.lcd_density=600 in exact product/etc/build.prop).
- **partition identity**
  - [https://dumps.tadiphone.dev/dumps/xiaomi/xuanyuan/plain/product/etc/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.202.0.VOAMIXM-release-keys](https://dumps.tadiphone.dev/dumps/xiaomi/xuanyuan/plain/product/etc/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.202.0.VOAMIXM-release-keys) — Exact dump generate-common-build-props + retail SKU imports (AOSP load order): product/etc/build.prop sets ro.product.product.manufacturer=QUALCOMM, ro.product.product.model=miproduct, ro.product.product.name=xuanyuan, ro.product.product.device=miproduct.
  - [https://dumps.tadiphone.dev/dumps/xiaomi/xuanyuan/plain/system/system/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.202.0.VOAMIXM-release-keys](https://dumps.tadiphone.dev/dumps/xiaomi/xuanyuan/plain/system/system/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.202.0.VOAMIXM-release-keys) — Exact dump generate-common-build-props + retail SKU imports (AOSP load order): system/system/build.prop sets ro.product.system.brand=Android, ro.product.system.model=mainline, ro.product.system.name=mainline, ro.product.system.device=generic.
  - [https://dumps.tadiphone.dev/dumps/xiaomi/xuanyuan/plain/system_ext/etc/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.202.0.VOAMIXM-release-keys](https://dumps.tadiphone.dev/dumps/xiaomi/xuanyuan/plain/system_ext/etc/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.202.0.VOAMIXM-release-keys) — Exact dump generate-common-build-props + retail SKU imports (AOSP load order): system_ext/etc/build.prop sets ro.product.system_ext.brand=qti, ro.product.system_ext.manufacturer=QUALCOMM, ro.product.system_ext.model=qssi system image for arm64, ro.product.system_ext.name=missi, ro.product.system_ext.device=missi.
  - [https://dumps.tadiphone.dev/dumps/xiaomi/xuanyuan/plain/vendor/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.202.0.VOAMIXM-release-keys](https://dumps.tadiphone.dev/dumps/xiaomi/xuanyuan/plain/vendor/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.202.0.VOAMIXM-release-keys) — Exact dump generate-common-build-props + retail SKU imports (AOSP load order): vendor/build.prop sets ro.product.vendor.model=Xiaomi for arm64, ro.product.vendor.name=mivendor, ro.product.vendor.device=mivendor.
  - [https://dumps.tadiphone.dev/dumps/xiaomi/xuanyuan/plain/vendor/odm_dlkm/etc/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.202.0.VOAMIXM-release-keys](https://dumps.tadiphone.dev/dumps/xiaomi/xuanyuan/plain/vendor/odm_dlkm/etc/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.202.0.VOAMIXM-release-keys) — Exact dump generate-common-build-props + retail SKU imports (AOSP load order): vendor/odm_dlkm/etc/build.prop sets ro.product.odm_dlkm.model=Xiaomi for arm64, ro.product.odm_dlkm.name=mivendor, ro.product.odm_dlkm.device=mivendor.

### 7. Redmi Note 13 Pro 5G (2312DRA50G)

**Identity:** `Redmi/garnet_global/garnet`<br>
**Build:** `AQ3A.240912.001` / `OS2.0.10.0.VNRMIXM`<br>
**Security patch:** `2025-05-01`<br>
**Fingerprint:** `Redmi/garnet_global/garnet:15/AQ3A.240912.001/OS2.0.10.0.VNRMIXM:user/release-keys`

| Runtime/hardware field | Value |
|---|---|
| SoC | QTI / SM7435 |
| GPU | Qualcomm / Adreno (TM) 710 |
| EGL / Vulkan | adreno / adreno |
| Display | 1220 x 2712 @ 480 dpi |
| CPU cores | 8 |
| Memory (KiB) | unresolved |
`props` entries: 64.

**Unresolved / verification limits:**

- memoryKb: set to 0. No Android/getprop /proc/meminfo MemTotal was found for exact build OS2.0.10.0.VNRMIXM; 2312DRA50G ships in 8GB and 12GB RAM SKUs (real Android-visible memory is ~7.1 GB and ~11.0 GB respectively, not nominal 8388608/12582912 kB).
- props.gsm.version.baseband: marked `absent`. gsm.version.baseband is not stored in build.prop (provided by the modem at runtime) and no exact-build capture was found.
- density (ro.sf.lcd_density): set to 480 from the exact build's init.qcom.early_boot.sh + init.qcom.rc logic and corroborated by Device Info app telemetry (480 dpi); ro.sf.lcd_density is not a static line in garnet's build.prop and no literal 'getprop ro.sf.lcd_density' capture on OS2.0.10.0.VNRMIXM was found.
- ro.product.system_dlkm.* identity: the system_dlkm partition does not exist in the exact OS2.0.10.0.VNRMIXM dump (no build.prop or literal ro.product.system_dlkm.* lines; only vendor_dlkm and odm_dlkm exist). The complete system_dlkm policy is `absent`, so no values are synthesized.

**Notes:**

- All 13 base fields from HideMyDevice/docs/device-builds.md match the exact tadiphone OS2.0.10.0.VNRMIXM dumps and PipePipe#1280 verbatim; none were altered.
- Top-level 'fingerprint' is set explicitly to the canonical documented value (identical to DeviceProfile.derivedFingerprint()).
- GRF partition split verified in exact dumps: ro.build.fingerprint, system, system_ext and product are Android 15 / AQ3A.240912.001 (missi / miproduct), whereas vendor, odm and vendor_dlkm keep Redmi/garnet_global/garnet:12/SKQ1.230401.001, odm_dlkm keeps Xiaomi/garnet/garnet:12/SKQ1.230401.001, and bootimage keeps the GSI Android/gsi_arm64/generic_arm64:12/SGR1.240502.001.B6/12299972. Their build.id and release props are pinned in props (not artificially unified to 15).
- Base vendor/odm props carry generic 'xiaomi for arm64' and board=parrot; the retail Global SKU files imported via ro.boot.product.hardware.sku=garnet set brand=Redmi, model=2312DRA50G, name=garnet_global and ro.product.board=garnet, while ro.board.platform stays parrot.
- HyperOS build metadata: ro.build.description/ro.build.flavor are 'missi-user' and ro.build.product=missi; ro.bootloader=unknown is pinned in props to prevent ConfigManager from generating a synthetic bootloader.
- Per-partition ro.product.<partition>.{brand,manufacturer,model,name,device} identities verified from literal generate-common-build-props and retail SKU import lines (AOSP load order). Pinned 22 differing keys in props so DeviceProfile's fan-out does not overwrite them with the main retail identity. Partitions whose 5 identity fields already match main retail (no override needed): vendor, odm, vendor_dlkm. Partition(s) absent in this build: system_dlkm (see unresolved).
- odm_dlkm completeness: The odm_dlkm policy is `passthrough`; all 5 literal ro.product.odm_dlkm.{brand,manufacturer,model,name,device} keys and ro.odm_dlkm.build.version.release{,_or_codename} from the exact dump are pinned in props (preventing host-partition leakage on odm_dlkm).

**Sources by field group:**

- **base fields and partitions**
  - [https://dumps.tadiphone.dev/dumps/redmi/garnet/plain/system/system/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.10.0.VNRMIXM-release-keys](https://dumps.tadiphone.dev/dumps/redmi/garnet/plain/system/system/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.10.0.VNRMIXM-release-keys) — Exact dump: ro.build.id=AQ3A.240912.001, release=15, sdk=35, patch=2025-05-01, incremental=OS2.0.10.0.VNRMIXM, ro.build.flavor=missi-user, ro.build.description='missi-user 15 AQ3A.240912.001 OS2.0.10.0.VNRMIXM release-keys', ro.build.product=missi, ro.build.date='Wed May  7 11:07:05 CST 2025', ro.build.date.utc=1746587225, ro.build.host=pangu-build-component-system-79042-n72c1-mhzqv-dp5bv, ro.build.user=builder, ro.system.build.fingerprint=qti/missi/missi:15/AQ3A.240912.001/OS2.0.10.0.VNRMIXM:user/release-keys, ro.product.property_source_order=odm,vendor,product,system_ext,system.
  - [https://dumps.tadiphone.dev/dumps/redmi/garnet/plain/odm/etc/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.10.0.VNRMIXM-release-keys](https://dumps.tadiphone.dev/dumps/redmi/garnet/plain/odm/etc/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.10.0.VNRMIXM-release-keys) — Exact dump: base ro.product.odm.* is generic Xiaomi/garnet ('xiaomi for arm64'), ends with 'import /odm/etc/${ro.boot.product.hardware.sku}_build.prop'; ro.odm.build.fingerprint=Xiaomi/garnet/garnet:12/SKQ1.230401.001/OS2.0.10.0.VNRMIXM:user/release-keys, ro.odm.build.id=SKQ1.230401.001, release=12, sdk=32.
  - [https://dumps.tadiphone.dev/dumps/redmi/garnet/plain/odm/etc/garnet_build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.10.0.VNRMIXM-release-keys](https://dumps.tadiphone.dev/dumps/redmi/garnet/plain/odm/etc/garnet_build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.10.0.VNRMIXM-release-keys) — Exact Global SKU odm import: ro.odm.build.fingerprint=Redmi/garnet_global/garnet:12/SKQ1.230401.001/OS2.0.10.0.VNRMIXM:user/release-keys (GRF keeps Android 12!), ro.product.odm.brand=Redmi, device=garnet, manufacturer=Xiaomi, model=2312DRA50G, name=garnet_global, ro.product.odm.marketname=Redmi Note 13 Pro 5G.
  - [https://dumps.tadiphone.dev/dumps/redmi/garnet/plain/vendor/garnet_build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.10.0.VNRMIXM-release-keys](https://dumps.tadiphone.dev/dumps/redmi/garnet/plain/vendor/garnet_build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.10.0.VNRMIXM-release-keys) — Exact Global SKU vendor import: ro.vendor.build.fingerprint=Redmi/garnet_global/garnet:12/SKQ1.230401.001/OS2.0.10.0.VNRMIXM:user/release-keys (GRF keeps Android 12), ro.product.vendor.brand=Redmi, model=2312DRA50G, name=garnet_global, marketname=Redmi Note 13 Pro 5G, and ro.product.board=garnet (overrides base parrot).
  - [https://dumps.tadiphone.dev/dumps/redmi/garnet/plain/vendor_dlkm/etc/garnet_build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.10.0.VNRMIXM-release-keys](https://dumps.tadiphone.dev/dumps/redmi/garnet/plain/vendor_dlkm/etc/garnet_build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.10.0.VNRMIXM-release-keys) — Exact Global SKU vendor_dlkm import: ro.vendor_dlkm.build.fingerprint=Redmi/garnet_global/garnet:12/SKQ1.230401.001/OS2.0.10.0.VNRMIXM:user/release-keys (GRF keeps Android 12).
  - [https://dumps.tadiphone.dev/dumps/redmi/garnet/plain/vendor/odm_dlkm/etc/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.10.0.VNRMIXM-release-keys](https://dumps.tadiphone.dev/dumps/redmi/garnet/plain/vendor/odm_dlkm/etc/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.10.0.VNRMIXM-release-keys) — Exact dump: ro.odm_dlkm.build.fingerprint=Xiaomi/garnet/garnet:12/SKQ1.230401.001/OS2.0.10.0.VNRMIXM:user/release-keys (release 12, id SKQ1.230401.001).
  - [https://dumps.tadiphone.dev/dumps/redmi/garnet/plain/boot/ramdisk/system/etc/ramdisk/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.10.0.VNRMIXM-release-keys](https://dumps.tadiphone.dev/dumps/redmi/garnet/plain/boot/ramdisk/system/etc/ramdisk/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.10.0.VNRMIXM-release-keys) — Exact dump: ro.bootimage.build.fingerprint=Android/gsi_arm64/generic_arm64:12/SGR1.240502.001.B6/12299972:user/release-keys (ro.bootimage.build.id=SGR1.240502.001.B6, release=12, sdk=31).
  - [https://dumps.tadiphone.dev/dumps/redmi/garnet/plain/product/etc/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.10.0.VNRMIXM-release-keys](https://dumps.tadiphone.dev/dumps/redmi/garnet/plain/product/etc/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.10.0.VNRMIXM-release-keys) — Exact dump: ro.build.characteristics=nosdcard, ro.product.build.fingerprint=Xiaomi/garnet/miproduct:15/AQ3A.240912.001/OS2.0.10.0.VNRMIXM:user/release-keys, ro.product.cpu.pagesize.max=4096, persist.sys.dexpreload.cpu_cores=0-7.
  - [https://github.com/InfinityLoop1308/PipePipe/issues/1280](https://github.com/InfinityLoop1308/PipePipe/issues/1280) — On-device crash report on Redmi Note 13 Pro 5G Global confirms runtime OS fingerprint 'Redmi/garnet_global/garnet:15/AQ3A.240912.001/OS2.0.10.0.VNRMIXM:user/release-keys 15 - 35'.
- **bootloader abi kernel buildmeta**
  - [https://github.com/termux/termux-packages/issues/25994](https://github.com/termux/termux-packages/issues/25994) — Termux device info on garnet (2312DRA50I, garnet_in, Android 15 / SDK 35, OS2.0.202.0.VNRINXM): HARDWARE=qcom, BOARD=garnet, SUPPORTED_ABIS='arm64-v8a, armeabi-v7a, armeabi', SUPPORTED_32_BIT_ABIS='armeabi-v7a, armeabi', SUPPORTED_64_BIT_ABIS='arm64-v8a', PAGE_SIZE=4096.
  - [https://github.com/vova7878-modules/PMPatch/issues/10](https://github.com/vova7878-modules/PMPatch/issues/10) — Runtime Build fields on sibling garnet platform SKU (garnetp / POCO X6 5G): BOOTLOADER=unknown, HARDWARE=qcom, SOC_MANUFACTURER=QTI, SOC_MODEL=SM7435, SUPPORTED_ABIS=arm64-v8a, armeabi-v7a, armeabi.
  - [https://dumps.tadiphone.dev/dumps/redmi/garnet/plain/boot/kernel?h=missi-user-15-AQ3A.240912.001-OS2.0.10.0.VNRMIXM-release-keys](https://dumps.tadiphone.dev/dumps/redmi/garnet/plain/boot/kernel?h=missi-user-15-AQ3A.240912.001-OS2.0.10.0.VNRMIXM-release-keys) — Extracted verbatim from the exact build's boot/kernel linux_banner: 'Linux version 5.10.209-android12-9-00019-g4ea09a298bb4-ab12292661 (build-user@build-host) ... #1 SMP PREEMPT Wed Aug 28 22:16:09 UTC 2024'.
- **soc gpu graphics**
  - [https://dumps.tadiphone.dev/dumps/redmi/garnet/plain/vendor/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.10.0.VNRMIXM-release-keys](https://dumps.tadiphone.dev/dumps/redmi/garnet/plain/vendor/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.10.0.VNRMIXM-release-keys) — Exact dump: ro.board.platform=parrot, ro.soc.manufacturer=QTI, ro.hardware.egl=adreno, ro.hardware.vulkan=adreno, ro.opengles.version=196610, ro.product.first_api_level=33, ro.vendor.build.date.utc=1746587261, ro.vendor.build.id=SKQ1.230401.001, ro.vendor.build.version.release=12, ro.vendor.build.version.sdk=32.
  - [https://dumps.tadiphone.dev/dumps/xiaomi/xuanyuan/plain/vendor/bin/init.qti.qcv.sh?h=missi-user-15-AQ3A.240912.001-OS2.0.202.0.VOAMIXM-release-keys](https://dumps.tadiphone.dev/dumps/xiaomi/xuanyuan/plain/vendor/bin/init.qti.qcv.sh?h=missi-user-15-AQ3A.240912.001-OS2.0.202.0.VOAMIXM-release-keys) — Shared Qualcomm QCV init script in HyperOS 2 maps parrot soc_id 613/638 -> 'setprop ro.vendor.qti.soc_model SM7435' (and init.qti.qcv.rc exports ro.soc.model); matches runtime SOC_MODEL=SM7435.
  - [https://www.deviceinfohw.ru/devices/item.php?item=107355](https://www.deviceinfohw.ru/devices/item.php?item=107355) — Real 2312DRA50G (garnet_global) capture on Android 15 (API 35) with the EXACT same kernel 5.10.209-android12-9-00019-g4ea09a298bb4-ab12292661: GPU_VENDOR=Qualcomm, GPU_MODEL=Adreno (TM) 710, CPU=sm7435, CORES=8 (4x 2.40 GHz + 4x 1.96 GHz), RESOLUTION=2712x1220.
  - [https://github.com/andrlshk/bpr_nx2android/issues/435](https://github.com/andrlshk/bpr_nx2android/issues/435) — Runtime report from 2312DRA50G: SoC=SM7435, GPU=Adreno (TM) 710.
- **display density cpu**
  - [https://www.mi.com/global/product/redmi-note-13-pro-5g/specs/](https://www.mi.com/global/product/redmi-note-13-pro-5g/specs/) — Official Redmi Note 13 Pro 5G specifications: Snapdragon 7s Gen 2 Mobile Platform, Octa-core CPU up to 2.4GHz, Resolution 2712x1220 (446 PPI).
  - [https://dumps.tadiphone.dev/dumps/redmi/garnet/plain/vendor/bin/init.qcom.early_boot.sh?h=missi-user-15-AQ3A.240912.001-OS2.0.10.0.VNRMIXM-release-keys](https://dumps.tadiphone.dev/dumps/redmi/garnet/plain/vendor/bin/init.qcom.early_boot.sh?h=missi-user-15-AQ3A.240912.001-OS2.0.10.0.VNRMIXM-release-keys) — Exact build init script set_density_by_fb(): with no garnet override, fb_width>=1080 (and <1440) sets 'vendor.display.lcd_density 480' (the empty-fb_width default is also 480). vendor/etc/init/hw/init.qcom.rc then runs 'setprop ro.sf.lcd_density ${vendor.display.lcd_density}' on early-boot.
  - [https://www.deviceinfo.app/devices/redmi/note-13-pro-5g/](https://www.deviceinfo.app/devices/redmi/note-13-pro-5g/) — Real-device telemetry for garnet / 2312DRA50G: Resolution 1220 x 2712, Screen density 480 dpi (matches the exact build's init-script density).
- **partition identity**
  - [https://dumps.tadiphone.dev/dumps/redmi/garnet/plain/product/etc/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.10.0.VNRMIXM-release-keys](https://dumps.tadiphone.dev/dumps/redmi/garnet/plain/product/etc/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.10.0.VNRMIXM-release-keys) — Exact dump generate-common-build-props + retail SKU imports (AOSP load order): product/etc/build.prop sets ro.product.product.brand=Xiaomi, ro.product.product.manufacturer=QUALCOMM, ro.product.product.model=miproduct, ro.product.product.name=garnet, ro.product.product.device=miproduct.
  - [https://dumps.tadiphone.dev/dumps/redmi/garnet/plain/system/system/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.10.0.VNRMIXM-release-keys](https://dumps.tadiphone.dev/dumps/redmi/garnet/plain/system/system/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.10.0.VNRMIXM-release-keys) — Exact dump generate-common-build-props + retail SKU imports (AOSP load order): system/system/build.prop sets ro.product.system.brand=Android, ro.product.system.model=mainline, ro.product.system.name=mainline, ro.product.system.device=generic.
  - [https://dumps.tadiphone.dev/dumps/redmi/garnet/plain/system_ext/etc/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.10.0.VNRMIXM-release-keys](https://dumps.tadiphone.dev/dumps/redmi/garnet/plain/system_ext/etc/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.10.0.VNRMIXM-release-keys) — Exact dump generate-common-build-props + retail SKU imports (AOSP load order): system_ext/etc/build.prop sets ro.product.system_ext.brand=qti, ro.product.system_ext.manufacturer=QUALCOMM, ro.product.system_ext.model=qssi system image for arm64, ro.product.system_ext.name=missi, ro.product.system_ext.device=missi.
  - [https://dumps.tadiphone.dev/dumps/redmi/garnet/plain/all_files.txt?h=missi-user-15-AQ3A.240912.001-OS2.0.10.0.VNRMIXM-release-keys](https://dumps.tadiphone.dev/dumps/redmi/garnet/plain/all_files.txt?h=missi-user-15-AQ3A.240912.001-OS2.0.10.0.VNRMIXM-release-keys) — Exact build has no system_dlkm partition (no system_dlkm/etc/build.prop or ro.product.system_dlkm.* lines in dump; device uses vendor_dlkm + odm_dlkm instead).
  - [https://dumps.tadiphone.dev/dumps/redmi/garnet/plain/vendor/odm_dlkm/etc/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.10.0.VNRMIXM-release-keys](https://dumps.tadiphone.dev/dumps/redmi/garnet/plain/vendor/odm_dlkm/etc/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.10.0.VNRMIXM-release-keys) — Exact dump generate-common-build-props + retail SKU imports (AOSP load order): vendor/odm_dlkm/etc/build.prop sets ro.product.odm_dlkm.brand=Xiaomi, ro.product.odm_dlkm.model=xiaomi for arm64, ro.product.odm_dlkm.name=garnet.
  - [https://dumps.tadiphone.dev/dumps/redmi/garnet/plain/boot/ramdisk/system/etc/ramdisk/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.10.0.VNRMIXM-release-keys](https://dumps.tadiphone.dev/dumps/redmi/garnet/plain/boot/ramdisk/system/etc/ramdisk/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.10.0.VNRMIXM-release-keys) — Exact dump generate-common-build-props + retail SKU imports (AOSP load order): boot/ramdisk/system/etc/ramdisk/build.prop sets ro.product.bootimage.brand=Android, ro.product.bootimage.manufacturer=unknown, ro.product.bootimage.model=GSI on ARM64, ro.product.bootimage.name=gsi_arm64, ro.product.bootimage.device=generic_arm64.

### 8. Redmi 13C (23106RN0DA)

**Identity:** `Redmi/gale_global/gale`<br>
**Build:** `AP3A.240905.015.A2` / `OS2.0.4.0.VGPMIXM`<br>
**Security patch:** `2025-02-01`<br>
**Fingerprint:** `Redmi/gale_global/gale:15/AP3A.240905.015.A2/OS2.0.4.0.VGPMIXM:user/release-keys`

| Runtime/hardware field | Value |
|---|---|
| SoC | Mediatek / MT6769V/CZ |
| GPU | ARM / Mali-G52 MC2 |
| EGL / Vulkan | meow / mali |
| Display | 720 x 1600 @ 320 dpi |
| CPU cores | 8 |
| Memory (KiB) | unresolved |
`props` entries: 48.

**Unresolved / verification limits:**

- memoryKb: set to 0. No Android/getprop /proc/meminfo MemTotal was found for exact build OS2.0.4.0.VGPMIXM; 23106RN0DA ships in 4GB/6GB/8GB RAM SKUs (e.g. an 8GB unit reports 7.49 GB to Geekbench) and nominal RAM-to-KiB conversion is disallowed.
- props.gsm.version.baseband: marked `absent`. On gale_global, Build.RADIO is 'unknown' at runtime (Visual-Code-Space#242), which AOSP Build.java returns when gsm.version.baseband is empty/unset; leaving it blank reproduces stock behavior.

**Notes:**

- All 13 base fields from HideMyDevice/docs/device-builds.md match the exact tadiphone OS2.0.4.0.VGPMIXM dumps verbatim; none were altered.
- Top-level 'fingerprint' is set explicitly to the canonical documented value (identical to DeviceProfile.derivedFingerprint()).
- No GRF downgrade on gale: system/product use Xiaomi/missi and Xiaomi/gale/missi on Android 15, vendor/odm/bootimage/vendor_dlkm use Redmi/gale_global/gale on Android 15 (via c3ua SKU imports), and system_dlkm/odm_dlkm keep alps/vnd_gale/gale on Android 15. All remain release 15 / AP3A.240905.015.A2.
- Important SoC distinction: ro.board.platform / ro.hardware is mt6768 (from exact vendor/build.prop), while runtime Build.SOC_MODEL is 'MT6769V/CZ' (Helio G85) and Build.SOC_MANUFACTURER is 'Mediatek', verified on-device in Visual-Code-Space#242.
- Graphics HAL follows MediaTek HyperOS convention: ro.hardware.egl=meow and ro.hardware.vulkan=mali (the historical emerald profile used the same convention).
- HyperOS build metadata: ro.build.description/ro.build.flavor are 'missi-user', ro.build.product=missi, ro.bootloader=unknown is pinned in props.
- Per-partition ro.product.<partition>.{brand,manufacturer,model,name,device} identities verified from literal generate-common-build-props and retail SKU import lines (AOSP load order). Pinned 18 differing keys in props so DeviceProfile's fan-out does not overwrite them with the main retail identity. Partitions whose 5 identity fields already match main retail (no override needed): vendor, odm, vendor_dlkm, bootimage.
- odm_dlkm completeness: The odm_dlkm policy is `passthrough`; all 5 literal ro.product.odm_dlkm.{brand,manufacturer,model,name,device} keys and ro.odm_dlkm.build.version.release{,_or_codename} from the exact dump are pinned in props (preventing host-partition leakage on odm_dlkm).

**Sources by field group:**

- **base fields and partitions**
  - [https://dumps.tadiphone.dev/dumps/redmi/gale/plain/system/system/build.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.4.0.VGPMIXM-release-keys](https://dumps.tadiphone.dev/dumps/redmi/gale/plain/system/system/build.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.4.0.VGPMIXM-release-keys) — Exact dump: ro.build.id=AP3A.240905.015.A2, release=15, sdk=35, patch=2025-02-01, incremental=OS2.0.4.0.VGPMIXM, ro.build.flavor=missi-user, ro.build.description='missi-user 15 AP3A.240905.015.A2 OS2.0.4.0.VGPMIXM release-keys', ro.build.product=missi, ro.build.date='Wed Mar  5 16:39:14 CST 2025', ro.build.date.utc=1741163954, ro.build.host=pangu-build-component-system-521728-p4nnr-0w7mx-gft30, ro.build.user=builder, ro.system.build.fingerprint=Xiaomi/missi/missi:15/AP3A.240905.015.A2/OS2.0.4.0.VGPMIXM:user/release-keys, ro.product.property_source_order=odm,vendor,product,system.
  - [https://dumps.tadiphone.dev/dumps/redmi/gale/plain/vendor/odm/etc/build_c3ua.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.4.0.VGPMIXM-release-keys](https://dumps.tadiphone.dev/dumps/redmi/gale/plain/vendor/odm/etc/build_c3ua.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.4.0.VGPMIXM-release-keys) — Exact Global SKU (c3ua) odm import: ro.odm.build.fingerprint=Redmi/gale_global/gale:15/AP3A.240905.015.A2/OS2.0.4.0.VGPMIXM:user/release-keys, ro.bootimage.build.fingerprint and ro.vendor_dlkm.build.fingerprint=Redmi/gale_global/gale:15/AP3A.240905.015.A2/OS2.0.4.0.VGPMIXM:user/release-keys, ro.product.odm.brand=Redmi, device=gale, model=23106RN0DA, name=gale_global, ro.product.odm.marketname=Redmi 13C.
  - [https://dumps.tadiphone.dev/dumps/redmi/gale/plain/vendor/build_c3ua.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.4.0.VGPMIXM-release-keys](https://dumps.tadiphone.dev/dumps/redmi/gale/plain/vendor/build_c3ua.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.4.0.VGPMIXM-release-keys) — Exact Global SKU (c3ua) vendor import: ro.vendor.build.fingerprint=Redmi/gale_global/gale:15/AP3A.240905.015.A2/OS2.0.4.0.VGPMIXM:user/release-keys, ro.product.vendor.brand=Redmi, model=23106RN0DA, name=gale_global, marketname=Redmi 13C, ro.product.board=gale.
  - [https://dumps.tadiphone.dev/dumps/redmi/gale/plain/vendor/odm/etc/build.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.4.0.VGPMIXM-release-keys](https://dumps.tadiphone.dev/dumps/redmi/gale/plain/vendor/odm/etc/build.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.4.0.VGPMIXM-release-keys) — Exact base odm dump (MediaTek 'alps/vnd_gale'): ro.odm.build.id=AP3A.240905.015.A2, release=15, sdk=35, ro.odm.build.date.utc=1741164566, ro.odm.product.cpu.abilist=arm64-v8a,armeabi-v7a,armeabi (32=armeabi-v7a,armeabi, 64=arm64-v8a).
  - [https://dumps.tadiphone.dev/dumps/redmi/gale/plain/product/etc/build.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.4.0.VGPMIXM-release-keys](https://dumps.tadiphone.dev/dumps/redmi/gale/plain/product/etc/build.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.4.0.VGPMIXM-release-keys) — Exact dump: ro.build.characteristics=nosdcard, ro.product.build.fingerprint=Xiaomi/gale/missi:15/AP3A.240905.015.A2/OS2.0.4.0.VGPMIXM:user/release-keys.
  - [https://dumps.tadiphone.dev/dumps/redmi/gale/plain/system_dlkm/etc/build.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.4.0.VGPMIXM-release-keys](https://dumps.tadiphone.dev/dumps/redmi/gale/plain/system_dlkm/etc/build.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.4.0.VGPMIXM-release-keys) — Exact dump: ro.system_dlkm.build.fingerprint=alps/vnd_gale/gale:15/AP3A.240905.015.A2/OS2.0.4.0.VGPMIXM:user/release-keys (not overridden by the c3ua SKU file).
  - [https://dumps.tadiphone.dev/dumps/redmi/gale/plain/odm_dlkm/etc/build.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.4.0.VGPMIXM-release-keys](https://dumps.tadiphone.dev/dumps/redmi/gale/plain/odm_dlkm/etc/build.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.4.0.VGPMIXM-release-keys) — Exact dump: ro.odm_dlkm.build.fingerprint=alps/vnd_gale/gale:15/AP3A.240905.015.A2/OS2.0.4.0.VGPMIXM:user/release-keys.
- **bootloader abi kernel buildmeta**
  - [https://github.com/Visual-Code-Space/Visual-Code-Space/issues/242](https://github.com/Visual-Code-Space/Visual-Code-Space/issues/242) — Runtime Build dump on gale_global 23106RN0DA (HyperOS 2 OS2.0.205.0.VGPMIXM, Android 15 / SDK 35): BOARD=gale, BOOTLOADER=unknown, BRAND=Redmi, DEVICE=gale, HARDWARE=mt6768, MANUFACTURER=Xiaomi, PRODUCT=gale_global, RADIO=unknown, SOC_MANUFACTURER=Mediatek, SOC_MODEL=MT6769V/CZ, SUPPORTED_ABIS=[arm64-v8a, armeabi-v7a, armeabi], SUPPORTED_64_BIT_ABIS=[arm64-v8a], SUPPORTED_32_BIT_ABIS=[armeabi-v7a, armeabi], USER=builder.
  - [https://dumps.tadiphone.dev/dumps/redmi/gale/plain/boot/kernel?h=missi-user-15-AP3A.240905.015.A2-OS2.0.4.0.VGPMIXM-release-keys](https://dumps.tadiphone.dev/dumps/redmi/gale/plain/boot/kernel?h=missi-user-15-AP3A.240905.015.A2-OS2.0.4.0.VGPMIXM-release-keys) — Extracted verbatim (gzip-compressed arm64 Image) from the exact build's boot/kernel linux_banner: 'Linux version 6.6.30-android15-8-g6b55ce738535-4k (kleaf@build-host) ... #1 SMP PREEMPT Thu Jan  1 00:00:00 UTC 1970' (reproducible-build epoch timestamp).
  - [https://raw.githubusercontent.com/XiaomiFirmwareUpdater/xmfirmwareupdater.github.io/master/pages/hyperos/updates/gale/OS2.0.4.0.VGPMIXM.md](https://raw.githubusercontent.com/XiaomiFirmwareUpdater/xmfirmwareupdater.github.io/master/pages/hyperos/updates/gale/OS2.0.4.0.VGPMIXM.md) — XiaomiFirmwareUpdater entry for gale_global OS2.0.4.0.VGPMIXM (Android 15.0, Global Stable) matching gale_global-ota_full-OS2.0.4.0.VGPMIXM-user-15.0-13a2452806.zip.
- **soc gpu graphics**
  - [https://dumps.tadiphone.dev/dumps/redmi/gale/plain/vendor/build.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.4.0.VGPMIXM-release-keys](https://dumps.tadiphone.dev/dumps/redmi/gale/plain/vendor/build.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.4.0.VGPMIXM-release-keys) — Exact dump: ro.product.board=gale, ro.board.platform=mt6768, ro.vendor.mediatek.platform=MT6768, ro.sf.lcd_density=320, ro.hardware.egl=meow (post_process_props overrode mali with meow), ro.hardware.vulkan=mali, ro.hwui.use_vulkan=true, ro.opengles.version=196610, ro.product.first_api_level=33, ro.vendor.build.date.utc=1741164566.
  - [https://dumps.tadiphone.dev/dumps/redmi/gale/plain/vendor/lib64/egl/libGLES_mali.so?h=missi-user-15-AP3A.240905.015.A2-OS2.0.4.0.VGPMIXM-release-keys](https://dumps.tadiphone.dev/dumps/redmi/gale/plain/vendor/lib64/egl/libGLES_mali.so?h=missi-user-15-AP3A.240905.015.A2-OS2.0.4.0.VGPMIXM-release-keys) — Exact build's ARM Mali GLES driver contains 'Mali-G52 MC2' among its supported renderer strings; runtime GPU_MODEL on 23106RN0DA is Mali-G52 MC2 (GPU_VENDOR=ARM).
  - [https://deviceinfohw.ru/devices/item.php?item=123976](https://deviceinfohw.ru/devices/item.php?item=123976) — Real 23106RN0DA (gale_global) capture on Android 15 (API 35) with the EXACT same kernel 6.6.30-android15-8-g6b55ce738535-4k: CPU=MT6769V/CZ, GPU_VENDOR=ARM, GPU_MODEL=Mali-G52 MC2, CORES=8 (2x 2.00 GHz + 6x 1.80 GHz), RESOLUTION=1600x720.
  - [https://github.com/andrlshk/bpr_nx2android/issues/398](https://github.com/andrlshk/bpr_nx2android/issues/398) — Runtime report from 23106RN0DA: SoC=MT6769V/CZ, GPU=Mali-G52 MC2.
- **display density cpu**
  - [https://www.mi.com/global/product/redmi-13c/specs/](https://www.mi.com/global/product/redmi-13c/specs/) — Official Redmi 13C specifications: MediaTek Helio G85 (octa-core, 2x Cortex-A75 @ 2.0GHz + 6x Cortex-A55 @ 1.8GHz), GPU Arm Mali-G52 MC2, Display 1600x720.
  - [https://www.deviceinfohw.ru/devices/item.php?item=111401](https://www.deviceinfohw.ru/devices/item.php?item=111401) — Second real 23106RN0DA (gale_global) capture on Android 15 (API 35) with exact kernel 6.6.30-android15-8-g6b55ce738535-4k: RESOLUTION=1600x720, CORES=8, GPU_MODEL=Mali-G52 MC2.
- **partition identity**
  - [https://dumps.tadiphone.dev/dumps/redmi/gale/plain/product/etc/build.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.4.0.VGPMIXM-release-keys](https://dumps.tadiphone.dev/dumps/redmi/gale/plain/product/etc/build.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.4.0.VGPMIXM-release-keys) — Exact dump generate-common-build-props + retail SKU imports (AOSP load order): product/etc/build.prop sets ro.product.product.brand=Xiaomi, ro.product.product.model=miproduct, ro.product.product.name=gale, ro.product.product.device=missi.
  - [https://dumps.tadiphone.dev/dumps/redmi/gale/plain/system/system/build.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.4.0.VGPMIXM-release-keys](https://dumps.tadiphone.dev/dumps/redmi/gale/plain/system/system/build.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.4.0.VGPMIXM-release-keys) — Exact dump generate-common-build-props + retail SKU imports (AOSP load order): system/system/build.prop sets ro.product.system.brand=Android, ro.product.system.model=mainline, ro.product.system.name=mainline, ro.product.system.device=generic.
  - [https://dumps.tadiphone.dev/dumps/redmi/gale/plain/system_ext/etc/build.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.4.0.VGPMIXM-release-keys](https://dumps.tadiphone.dev/dumps/redmi/gale/plain/system_ext/etc/build.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.4.0.VGPMIXM-release-keys) — Exact dump generate-common-build-props + retail SKU imports (AOSP load order): system_ext/etc/build.prop sets ro.product.system_ext.brand=Xiaomi, ro.product.system_ext.model=missi, ro.product.system_ext.name=missi, ro.product.system_ext.device=missi.
  - [https://dumps.tadiphone.dev/dumps/redmi/gale/plain/system_dlkm/etc/build.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.4.0.VGPMIXM-release-keys](https://dumps.tadiphone.dev/dumps/redmi/gale/plain/system_dlkm/etc/build.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.4.0.VGPMIXM-release-keys) — Exact dump generate-common-build-props + retail SKU imports (AOSP load order): system_dlkm/etc/build.prop sets ro.product.system_dlkm.brand=alps, ro.product.system_dlkm.model=gale, ro.product.system_dlkm.name=vnd_gale.
  - [https://dumps.tadiphone.dev/dumps/redmi/gale/plain/odm_dlkm/etc/build.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.4.0.VGPMIXM-release-keys](https://dumps.tadiphone.dev/dumps/redmi/gale/plain/odm_dlkm/etc/build.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.4.0.VGPMIXM-release-keys) — Exact dump generate-common-build-props + retail SKU imports (AOSP load order): odm_dlkm/etc/build.prop sets ro.product.odm_dlkm.brand=alps, ro.product.odm_dlkm.model=gale, ro.product.odm_dlkm.name=vnd_gale.

### 9. POCO X6 Pro 5G (2311DRK48G)

**Identity:** `POCO/duchamp_global/duchamp`<br>
**Build:** `AP3A.240905.015.A2` / `OS2.0.100.0.VNLMIXM`<br>
**Security patch:** `2025-01-01`<br>
**Fingerprint:** `POCO/duchamp_global/duchamp:15/AP3A.240905.015.A2/OS2.0.100.0.VNLMIXM:user/release-keys`

| Runtime/hardware field | Value |
|---|---|
| SoC | Mediatek / MT6897 |
| GPU | ARM / Mali-G615 MC6 |
| EGL / Vulkan | meow / mali |
| Display | 1220 x 2712 @ 480 dpi |
| CPU cores | 8 |
| Memory (KiB) | unresolved |
`props` entries: 62.

**Unresolved / verification limits:**

- memoryKb: set to 0. No Android/getprop /proc/meminfo MemTotal was found for exact build OS2.0.100.0.VNLMIXM; 2311DRK48G ships in 8GB and 12GB LPDDR5X SKUs and nominal RAM-to-KiB conversion is disallowed.
- props.gsm.version.baseband: marked `absent`. On duchamp_global, Build.RADIO is 'unknown' at runtime (Visual-Code-Space#212), meaning gsm.version.baseband is empty/unset to apps.

**Notes:**

- All 13 base fields from HideMyDevice/docs/device-builds.md match the exact tadiphone OS2.0.100.0.VNLMIXM dumps and NewPipe#12273 verbatim; none were altered.
- Top-level 'fingerprint' is set explicitly to the canonical documented value (identical to DeviceProfile.derivedFingerprint()).
- GRF partition split verified in exact dumps: ro.build.fingerprint, system, system_ext and product are Android 15 / AP3A.240905.015.A2, whereas vendor, odm, vendor_dlkm, odm_dlkm, system_dlkm and bootimage keep POCO/duchamp_global/duchamp:14/UP1A.230905.011 (release 14, sdk 34). All GRF release and build.id keys are pinned in props.
- Note that Visual-Code-Space#212 ran OS2.0.101.0.VNLMIXM (an OTA whose ro.build.version.base_os pointed to OS2.0.100.0.VNLMIXM); our profile targets OS2.0.100.0.VNLMIXM directly from its exact dump, where base_os is empty and kernel/build timestamps come from the OS2.0.100.0.VNLMIXM image.
- ro.hardware=mt6897 (NOT qcom) and ro.bootloader=unknown are confirmed both by the exact vendor/build.prop and by on-device reports (Visual-Code-Space#212, PiliPlus#1983). ro.hardware.gralloc=common is also set in the exact vendor/build.prop.
- HyperOS build metadata: ro.build.description/ro.build.flavor are 'missi-user', ro.build.product=missi, ro.bootloader=unknown is pinned in props.
- Per-partition ro.product.<partition>.{brand,manufacturer,model,name,device} identities verified from literal generate-common-build-props and retail SKU import lines (AOSP load order). Pinned 12 differing keys in props so DeviceProfile's fan-out does not overwrite them with the main retail identity. Partitions whose 5 identity fields already match main retail (no override needed): vendor, odm, vendor_dlkm, system_dlkm, odm_dlkm, bootimage.
- odm_dlkm completeness: The odm_dlkm policy is `passthrough`; all 5 literal ro.product.odm_dlkm.{brand,manufacturer,model,name,device} keys and ro.odm_dlkm.build.version.release{,_or_codename} from the exact dump are pinned in props (preventing host-partition leakage on odm_dlkm).

**Sources by field group:**

- **base fields and partitions**
  - [https://dumps.tadiphone.dev/dumps/poco/duchamp/plain/system/system/build.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.100.0.VNLMIXM-release-keys](https://dumps.tadiphone.dev/dumps/poco/duchamp/plain/system/system/build.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.100.0.VNLMIXM-release-keys) — Exact dump: ro.build.id=AP3A.240905.015.A2, release=15, sdk=35, patch=2025-01-01, incremental=OS2.0.100.0.VNLMIXM, ro.build.flavor=missi-user, ro.build.description='missi-user 15 AP3A.240905.015.A2 OS2.0.100.0.VNLMIXM release-keys', ro.build.product=missi, ro.build.date='Thu Feb 13 21:46:40 CST 2025', ro.build.date.utc=1739454400, ro.build.host=pangu-build-component-system-484729-dg565-q396l-b1jc6, ro.build.user=builder, ro.system.build.fingerprint=Xiaomi/missi/missi:15/AP3A.240905.015.A2/OS2.0.100.0.VNLMIXM:user/release-keys, ro.product.property_source_order=odm,vendor,product,system.
  - [https://dumps.tadiphone.dev/dumps/poco/duchamp/plain/odm/etc/build.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.100.0.VNLMIXM-release-keys](https://dumps.tadiphone.dev/dumps/poco/duchamp/plain/odm/etc/build.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.100.0.VNLMIXM-release-keys) — Exact dump: ro.product.odm.brand=POCO, device=duchamp, manufacturer=Xiaomi, model=2311DRK48G, name=duchamp_global, ro.product.odm.marketname=POCO X6 Pro 5G; GRF ro.odm.build.fingerprint=POCO/duchamp_global/duchamp:14/UP1A.230905.011/OS2.0.100.0.VNLMIXM:user/release-keys (release 14, sdk 34); ro.odm.build.date.utc=1739454289; 64-bit-only ABIs (arm64-v8a, abilist32 empty).
  - [https://dumps.tadiphone.dev/dumps/poco/duchamp/plain/vendor_dlkm/etc/build.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.100.0.VNLMIXM-release-keys](https://dumps.tadiphone.dev/dumps/poco/duchamp/plain/vendor_dlkm/etc/build.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.100.0.VNLMIXM-release-keys) — Exact dump: ro.vendor_dlkm.build.fingerprint=POCO/duchamp_global/duchamp:14/UP1A.230905.011/OS2.0.100.0.VNLMIXM:user/release-keys (release 14).
  - [https://dumps.tadiphone.dev/dumps/poco/duchamp/plain/odm_dlkm/etc/build.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.100.0.VNLMIXM-release-keys](https://dumps.tadiphone.dev/dumps/poco/duchamp/plain/odm_dlkm/etc/build.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.100.0.VNLMIXM-release-keys) — Exact dump: ro.odm_dlkm.build.fingerprint=POCO/duchamp_global/duchamp:14/UP1A.230905.011/OS2.0.100.0.VNLMIXM:user/release-keys (release 14).
  - [https://dumps.tadiphone.dev/dumps/poco/duchamp/plain/system_dlkm/etc/build.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.100.0.VNLMIXM-release-keys](https://dumps.tadiphone.dev/dumps/poco/duchamp/plain/system_dlkm/etc/build.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.100.0.VNLMIXM-release-keys) — Exact dump: ro.system_dlkm.build.fingerprint=POCO/duchamp_global/duchamp:14/UP1A.230905.011/OS2.0.100.0.VNLMIXM:user/release-keys (release 14).
  - [https://dumps.tadiphone.dev/dumps/poco/duchamp/plain/init_boot/ramdisk/system/etc/ramdisk/build.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.100.0.VNLMIXM-release-keys](https://dumps.tadiphone.dev/dumps/poco/duchamp/plain/init_boot/ramdisk/system/etc/ramdisk/build.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.100.0.VNLMIXM-release-keys) — Exact dump: ro.bootimage.build.fingerprint=POCO/duchamp_global/duchamp:14/UP1A.230905.011/OS2.0.100.0.VNLMIXM:user/release-keys (release 14).
  - [https://dumps.tadiphone.dev/dumps/poco/duchamp/plain/product/etc/build.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.100.0.VNLMIXM-release-keys](https://dumps.tadiphone.dev/dumps/poco/duchamp/plain/product/etc/build.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.100.0.VNLMIXM-release-keys) — Exact dump: ro.build.characteristics=nosdcard, ro.product.build.fingerprint=Xiaomi/duchamp/missi:15/AP3A.240905.015.A2/OS2.0.100.0.VNLMIXM:user/release-keys, persist.sys.dexpreload.cpu_cores=0-7.
  - [https://github.com/TeamNewPipe/NewPipe/issues/12273](https://github.com/TeamNewPipe/NewPipe/issues/12273) — On-device crash report on POCO X6 Pro 5G Global confirms exact runtime fingerprint 'POCO/duchamp_global/duchamp:15/AP3A.240905.015.A2/OS2.0.100.0.VNLMIXM:user/release-keys 15 - 35'.
- **bootloader abi kernel buildmeta**
  - [https://github.com/Visual-Code-Space/Visual-Code-Space/issues/212](https://github.com/Visual-Code-Space/Visual-Code-Space/issues/212) — Runtime Build dump on duchamp_global 2311DRK48G (OS2.0.101.0.VNLMIXM, incremental OTA from OS2.0.100.0.VNLMIXM): BOARD=duchamp, BOOTLOADER=unknown, BRAND=POCO, DEVICE=duchamp, HARDWARE=mt6897, MANUFACTURER=Xiaomi, MODEL=2311DRK48G, PRODUCT=duchamp_global, RADIO=unknown, SOC_MANUFACTURER=Mediatek, SOC_MODEL=MT6897, SUPPORTED_ABIS=[arm64-v8a], DEVICE_INITIAL_SDK_INT=34, USER=builder.
  - [https://github.com/bggRGjQaUbCoE/PiliPlus/issues/1983](https://github.com/bggRGjQaUbCoE/PiliPlus/issues/1983) — On-device capture on duchamp (2311DRK48C, HyperOS 3) confirms board=duchamp, bootloader=unknown, hardware=mt6897.
  - [https://dumps.tadiphone.dev/dumps/poco/duchamp/plain/boot/kernel?h=missi-user-15-AP3A.240905.015.A2-OS2.0.100.0.VNLMIXM-release-keys](https://dumps.tadiphone.dev/dumps/poco/duchamp/plain/boot/kernel?h=missi-user-15-AP3A.240905.015.A2-OS2.0.100.0.VNLMIXM-release-keys) — Extracted verbatim (LZ4-compressed arm64 Image) from the exact build's boot/kernel linux_banner: 'Linux version 6.1.78-android14-11-gb6577b760481-ab12075023 (build-user@build-host) ... #1 SMP PREEMPT Thu Jul 11 07:05:47 UTC 2024'.
- **soc gpu graphics**
  - [https://dumps.tadiphone.dev/dumps/poco/duchamp/plain/vendor/build.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.100.0.VNLMIXM-release-keys](https://dumps.tadiphone.dev/dumps/poco/duchamp/plain/vendor/build.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.100.0.VNLMIXM-release-keys) — Exact dump (Global SKU section): ro.product.board=duchamp, ro.board.platform=mt6897, ro.vendor.mediatek.platform=MT6897, ro.sf.lcd_density=480, ro.hardware.egl=meow, ro.hardware.vulkan=mali, ro.hardware.gralloc=common, ro.product.first_api_level=34, ro.vendor.build.date.utc=1739454289, ro.vendor.build.fingerprint=POCO/duchamp_global/duchamp:14/UP1A.230905.011/OS2.0.100.0.VNLMIXM:user/release-keys.
  - [https://www.deviceinfohw.ru/devices/item.php?item=107634](https://www.deviceinfohw.ru/devices/item.php?item=107634) — Real 2311DRK48G capture on Android 15 (API 35) with the EXACT same kernel 6.1.78-android14-11-gb6577b760481-ab12075023: GPU_VENDOR=ARM, GPU_MODEL=Mali-G615 MC6, CORES=8 (1x 3.35 GHz + 3x 3.20 GHz + 4x 2.20 GHz), RESOLUTION=2712x1220.
  - [https://www.mi.com/global/support/faq/details/KA-90062/](https://www.mi.com/global/support/faq/details/KA-90062/) — Official Xiaomi POCO X6 Pro FAQ: 8-core Dimensity 8300-Ultra and 'Mali-G615 MC6 as GPU', screen 2712*1220.
  - [https://github.com/andrlshk/bpr_nx2android/issues/352](https://github.com/andrlshk/bpr_nx2android/issues/352) — Runtime report from 2311DRK48G: SoC=MT6897, GPU=Mali-G615 MC6.
- **display density cpu**
  - [https://www.mi.com/global/product/poco-x6-pro/specs/](https://www.mi.com/global/product/poco-x6-pro/specs/) — Official POCO X6 Pro specifications: Dimensity 8300-Ultra (octa-core up to 3.35GHz), Display 2712 x 1220 (446 PPI).
  - [https://www.deviceinfo.app/devices/poco/x6-pro-5g/](https://www.deviceinfo.app/devices/poco/x6-pro-5g/) — Real-device telemetry for duchamp / 2311DRK48G: Resolution 1220 x 2712, Screen density 480 dpi (matches ro.sf.lcd_density=480 in exact vendor/build.prop).
- **partition identity**
  - [https://dumps.tadiphone.dev/dumps/poco/duchamp/plain/product/etc/build.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.100.0.VNLMIXM-release-keys](https://dumps.tadiphone.dev/dumps/poco/duchamp/plain/product/etc/build.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.100.0.VNLMIXM-release-keys) — Exact dump generate-common-build-props + retail SKU imports (AOSP load order): product/etc/build.prop sets ro.product.product.brand=Xiaomi, ro.product.product.model=miproduct, ro.product.product.name=duchamp, ro.product.product.device=missi.
  - [https://dumps.tadiphone.dev/dumps/poco/duchamp/plain/system/system/build.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.100.0.VNLMIXM-release-keys](https://dumps.tadiphone.dev/dumps/poco/duchamp/plain/system/system/build.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.100.0.VNLMIXM-release-keys) — Exact dump generate-common-build-props + retail SKU imports (AOSP load order): system/system/build.prop sets ro.product.system.brand=Android, ro.product.system.model=mainline, ro.product.system.name=mainline, ro.product.system.device=generic.
  - [https://dumps.tadiphone.dev/dumps/poco/duchamp/plain/system_ext/etc/build.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.100.0.VNLMIXM-release-keys](https://dumps.tadiphone.dev/dumps/poco/duchamp/plain/system_ext/etc/build.prop?h=missi-user-15-AP3A.240905.015.A2-OS2.0.100.0.VNLMIXM-release-keys) — Exact dump generate-common-build-props + retail SKU imports (AOSP load order): system_ext/etc/build.prop sets ro.product.system_ext.brand=Xiaomi, ro.product.system_ext.model=missi, ro.product.system_ext.name=missi, ro.product.system_ext.device=missi.

### 10. POCO F5 (23049PCD8G)

**Identity:** `POCO/marble_global/marble`<br>
**Build:** `AQ3A.241006.001` / `OS2.0.216.0.VMRMIXM`<br>
**Security patch:** `2025-11-01`<br>
**Fingerprint:** `POCO/marble_global/marble:15/AQ3A.241006.001/OS2.0.216.0.VMRMIXM:user/release-keys`

| Runtime/hardware field | Value |
|---|---|
| SoC | QTI / SM7475 |
| GPU | Qualcomm / Adreno (TM) 725 |
| EGL / Vulkan | adreno / adreno |
| Display | 1080 x 2400 @ 440 dpi |
| CPU cores | 8 |
| Memory (KiB) | unresolved |
`props` entries: 64.

**Unresolved / verification limits:**

- memoryKb: set to 0. No Android/getprop /proc/meminfo MemTotal was found for exact build OS2.0.216.0.VMRMIXM; 23049PCD8G ships in 8GB and 12GB LPDDR5 SKUs and nominal RAM-to-KiB conversion is disallowed.
- props.gsm.version.baseband: marked `absent`. gsm.version.baseband is populated by the modem at runtime, is absent from build.prop, and no exact-build runtime capture was found.
- ro.product.system_dlkm.* identity: the system_dlkm partition does not exist in the exact OS2.0.216.0.VMRMIXM dump (no build.prop or literal ro.product.system_dlkm.* lines; only vendor_dlkm and odm_dlkm exist). The complete system_dlkm policy is `absent`, so no values are synthesized.

**Notes:**

- All 13 base fields from HideMyDevice/docs/device-builds.md match the exact tadiphone OS2.0.216.0.VMRMIXM dumps and PixelMask#35 verbatim; none were altered.
- Top-level 'fingerprint' is set explicitly to the canonical documented value (identical to DeviceProfile.derivedFingerprint()).
- GRF partition split verified in exact dumps: ro.build.fingerprint, system, system_ext and product are Android 15 / AQ3A.241006.001, whereas vendor, odm and vendor_dlkm keep POCO/marble_global/marble:12/SKQ1.230401.001, odm_dlkm keeps Xiaomi/marble/marble:12/SKQ1.230401.001, and bootimage keeps the GSI Android/gsi_arm64/generic_arm64:12/SGR1.241104.001.A9/12970709. All GRF release and build.id keys are pinned in props.
- Base vendor/odm props carry CN 'Xiaomi/marble' with board=taro; Global SKU marble_build.prop files (imported via ro.boot.product.hardware.sku=marble) set brand=POCO, model=23049PCD8G, name=marble_global and ro.product.board=marble, while ro.board.platform stays taro.
- HyperOS build metadata: ro.build.description/ro.build.flavor are 'missi-user', ro.build.product=missi, ro.bootloader=unknown is pinned in props.
- Per-partition ro.product.<partition>.{brand,manufacturer,model,name,device} identities verified from literal generate-common-build-props and retail SKU import lines (AOSP load order). Pinned 22 differing keys in props so DeviceProfile's fan-out does not overwrite them with the main retail identity. Partitions whose 5 identity fields already match main retail (no override needed): vendor, odm, vendor_dlkm. Partition(s) absent in this build: system_dlkm (see unresolved).
- odm_dlkm completeness: The odm_dlkm policy is `passthrough`; all 5 literal ro.product.odm_dlkm.{brand,manufacturer,model,name,device} keys and ro.odm_dlkm.build.version.release{,_or_codename} from the exact dump are pinned in props (preventing host-partition leakage on odm_dlkm).

**Sources by field group:**

- **base fields and partitions**
  - [https://dumps.tadiphone.dev/dumps/poco/marble/plain/system/system/build.prop?h=missi-user-15-AQ3A.241006.001-OS2.0.216.0.VMRMIXM-release-keys](https://dumps.tadiphone.dev/dumps/poco/marble/plain/system/system/build.prop?h=missi-user-15-AQ3A.241006.001-OS2.0.216.0.VMRMIXM-release-keys) — Exact dump: ro.build.id=AQ3A.241006.001, release=15, sdk=35, patch=2025-11-01, incremental=OS2.0.216.0.VMRMIXM, ro.build.flavor=missi-user, ro.build.description='missi-user 15 AQ3A.241006.001 OS2.0.216.0.VMRMIXM release-keys', ro.build.product=missi, ro.build.date='Tue Dec 30 11:45:59 CST 2025', ro.build.date.utc=1767066359, ro.build.host=pangu-build-component-system-919718-jd3p6-4rj7b-s8qrv, ro.build.user=builder, ro.system.build.fingerprint=qti/missi/missi:15/AQ3A.241006.001/OS2.0.216.0.VMRMIXM:user/release-keys, ro.product.property_source_order=odm,vendor,product,system_ext,system.
  - [https://dumps.tadiphone.dev/dumps/poco/marble/plain/odm/etc/marble_build.prop?h=missi-user-15-AQ3A.241006.001-OS2.0.216.0.VMRMIXM-release-keys](https://dumps.tadiphone.dev/dumps/poco/marble/plain/odm/etc/marble_build.prop?h=missi-user-15-AQ3A.241006.001-OS2.0.216.0.VMRMIXM-release-keys) — Exact Global SKU odm import: ro.odm.build.fingerprint=POCO/marble_global/marble:12/SKQ1.230401.001/OS2.0.216.0.VMRMIXM:user/release-keys (GRF keeps Android 12!), ro.product.odm.brand=POCO, device=marble, manufacturer=Xiaomi, model=23049PCD8G, name=marble_global, ro.product.odm.marketname=POCO F5.
  - [https://dumps.tadiphone.dev/dumps/poco/marble/plain/odm/etc/build.prop?h=missi-user-15-AQ3A.241006.001-OS2.0.216.0.VMRMIXM-release-keys](https://dumps.tadiphone.dev/dumps/poco/marble/plain/odm/etc/build.prop?h=missi-user-15-AQ3A.241006.001-OS2.0.216.0.VMRMIXM-release-keys) — Exact base odm dump: ro.odm.build.id=SKQ1.230401.001, release=12, sdk=32, ro.odm.build.date.utc=1767069735, ro.odm.product.cpu.abilist=arm64-v8a,armeabi-v7a,armeabi (32=armeabi-v7a,armeabi, 64=arm64-v8a).
  - [https://dumps.tadiphone.dev/dumps/poco/marble/plain/vendor/marble_build.prop?h=missi-user-15-AQ3A.241006.001-OS2.0.216.0.VMRMIXM-release-keys](https://dumps.tadiphone.dev/dumps/poco/marble/plain/vendor/marble_build.prop?h=missi-user-15-AQ3A.241006.001-OS2.0.216.0.VMRMIXM-release-keys) — Exact Global SKU vendor import: ro.vendor.build.fingerprint=POCO/marble_global/marble:12/SKQ1.230401.001/OS2.0.216.0.VMRMIXM:user/release-keys, ro.product.vendor.brand=POCO, model=23049PCD8G, name=marble_global, marketname=POCO F5, ro.product.board=marble (overrides base taro).
  - [https://dumps.tadiphone.dev/dumps/poco/marble/plain/vendor_dlkm/etc/marble_build.prop?h=missi-user-15-AQ3A.241006.001-OS2.0.216.0.VMRMIXM-release-keys](https://dumps.tadiphone.dev/dumps/poco/marble/plain/vendor_dlkm/etc/marble_build.prop?h=missi-user-15-AQ3A.241006.001-OS2.0.216.0.VMRMIXM-release-keys) — Exact Global SKU vendor_dlkm import: ro.vendor_dlkm.build.fingerprint=POCO/marble_global/marble:12/SKQ1.230401.001/OS2.0.216.0.VMRMIXM:user/release-keys.
  - [https://dumps.tadiphone.dev/dumps/poco/marble/plain/vendor/odm_dlkm/etc/build.prop?h=missi-user-15-AQ3A.241006.001-OS2.0.216.0.VMRMIXM-release-keys](https://dumps.tadiphone.dev/dumps/poco/marble/plain/vendor/odm_dlkm/etc/build.prop?h=missi-user-15-AQ3A.241006.001-OS2.0.216.0.VMRMIXM-release-keys) — Exact dump: ro.odm_dlkm.build.fingerprint=Xiaomi/marble/marble:12/SKQ1.230401.001/OS2.0.216.0.VMRMIXM:user/release-keys (release 12, id SKQ1.230401.001).
  - [https://dumps.tadiphone.dev/dumps/poco/marble/plain/boot/ramdisk/system/etc/ramdisk/build.prop?h=missi-user-15-AQ3A.241006.001-OS2.0.216.0.VMRMIXM-release-keys](https://dumps.tadiphone.dev/dumps/poco/marble/plain/boot/ramdisk/system/etc/ramdisk/build.prop?h=missi-user-15-AQ3A.241006.001-OS2.0.216.0.VMRMIXM-release-keys) — Exact dump: ro.bootimage.build.fingerprint=Android/gsi_arm64/generic_arm64:12/SGR1.241104.001.A9/12970709:user/release-keys (ro.bootimage.build.id=SGR1.241104.001.A9, release=12, sdk=31).
  - [https://dumps.tadiphone.dev/dumps/poco/marble/plain/product/etc/build.prop?h=missi-user-15-AQ3A.241006.001-OS2.0.216.0.VMRMIXM-release-keys](https://dumps.tadiphone.dev/dumps/poco/marble/plain/product/etc/build.prop?h=missi-user-15-AQ3A.241006.001-OS2.0.216.0.VMRMIXM-release-keys) — Exact dump: ro.build.characteristics=nosdcard, ro.product.build.fingerprint=Xiaomi/marble/miproduct:15/AQ3A.241006.001/OS2.0.216.0.VMRMIXM:user/release-keys.
  - [https://github.com/kinginu/PixelMask/issues/35](https://github.com/kinginu/PixelMask/issues/35) — On-device report on marble_global (23049PCD8I) confirms exact runtime fingerprint 'POCO/marble_global/marble:15/AQ3A.241006.001/OS2.0.216.0.VMRMIXM:user/release-keys'.
- **bootloader abi kernel buildmeta**
  - [https://github.com/bggRGjQaUbCoE/PiliPlus/issues/2987](https://github.com/bggRGjQaUbCoE/PiliPlus/issues/2987) — On-device capture on marble (23049RAD8C / POCO marble_global fingerprint): board=taro/marble, bootloader=unknown, hardware=qcom, supportedAbis=arm64-v8a,armeabi-v7a,armeabi.
  - [https://github.com/Eikeitsu/QSC-Battery/issues/36](https://github.com/Eikeitsu/QSC-Battery/issues/36) — On-device diagnostic on POCO F5 (marble / 23049PCD8G): platform=taro, SOC=SM7475, brand=POCO/Xiaomi.
  - [https://dumps.tadiphone.dev/dumps/poco/marble/plain/boot/kernel?h=missi-user-15-AQ3A.241006.001-OS2.0.216.0.VMRMIXM-release-keys](https://dumps.tadiphone.dev/dumps/poco/marble/plain/boot/kernel?h=missi-user-15-AQ3A.241006.001-OS2.0.216.0.VMRMIXM-release-keys) — Extracted verbatim from the exact build's boot/kernel linux_banner: 'Linux version 5.10.226-android12-9-00064-gea4a6f067d3f-ab12969919 (build-user@build-host) ... #1 SMP PREEMPT Fri Jan 24 18:48:47 UTC 2025'.
- **soc gpu graphics**
  - [https://dumps.tadiphone.dev/dumps/poco/marble/plain/vendor/build.prop?h=missi-user-15-AQ3A.241006.001-OS2.0.216.0.VMRMIXM-release-keys](https://dumps.tadiphone.dev/dumps/poco/marble/plain/vendor/build.prop?h=missi-user-15-AQ3A.241006.001-OS2.0.216.0.VMRMIXM-release-keys) — Exact dump: ro.board.platform=taro, ro.soc.manufacturer=QTI, ro.hardware.egl=adreno, ro.hardware.vulkan=adreno, ro.sf.lcd_density=440, ro.opengles.version=196610, ro.product.first_api_level=33, ro.vendor.build.date.utc=1767069735, imports /vendor/${ro.boot.product.hardware.sku}_build.prop.
  - [https://dumps.tadiphone.dev/dumps/poco/marble/plain/vendor/bin/init.qti.qcv.sh?h=missi-user-15-AQ3A.241006.001-OS2.0.216.0.VMRMIXM-release-keys](https://dumps.tadiphone.dev/dumps/poco/marble/plain/vendor/bin/init.qti.qcv.sh?h=missi-user-15-AQ3A.241006.001-OS2.0.216.0.VMRMIXM-release-keys) — Exact build QCV script maps the Diwali/taro SM7475 soc_id -> 'setprop ro.vendor.qti.soc_model SM7475' (exported to ro.soc.model by init.qti.qcv.rc).
  - [https://deviceinfohw.ru/devices/item.php?item=106531](https://deviceinfohw.ru/devices/item.php?item=106531) — Real 23049PCD8G (marble_global) capture: GPU_VENDOR=Qualcomm, GPU_MODEL=Adreno (TM) 725, CPU=sm7475, CORES=8 (1x 2.92 GHz + 3x 2.50 GHz + 4x 1.80 GHz), RESOLUTION=2400x1080.
  - [https://github.com/andrlshk/nfshpr_nx2android/issues/664](https://github.com/andrlshk/nfshpr_nx2android/issues/664) — Runtime report from 23049PCD8G: SoC=SM7475, GPU=Adreno (TM) 725.
- **display density cpu**
  - [https://www.mi.com/global/product/poco-f5/specs/](https://www.mi.com/global/product/poco-f5/specs/) — Official POCO F5 specifications: Snapdragon 7+ Gen 2 Mobile Platform (1x Cortex-X2 up to 2.91GHz + 3x A710 up to 2.49GHz + 4x A510 = 8 CPU cores), Resolution: 2400 x 1080.
  - [https://www.deviceinfo.app/devices/poco/f5/](https://www.deviceinfo.app/devices/poco/f5/) — Real-device telemetry for marble / 23049PCD8G: Resolution 1080 x 2400, Screen density 440 dpi (matches ro.sf.lcd_density=440 in exact vendor/build.prop).
- **partition identity**
  - [https://dumps.tadiphone.dev/dumps/poco/marble/plain/product/etc/build.prop?h=missi-user-15-AQ3A.241006.001-OS2.0.216.0.VMRMIXM-release-keys](https://dumps.tadiphone.dev/dumps/poco/marble/plain/product/etc/build.prop?h=missi-user-15-AQ3A.241006.001-OS2.0.216.0.VMRMIXM-release-keys) — Exact dump generate-common-build-props + retail SKU imports (AOSP load order): product/etc/build.prop sets ro.product.product.brand=Xiaomi, ro.product.product.manufacturer=QUALCOMM, ro.product.product.model=miproduct, ro.product.product.name=marble, ro.product.product.device=miproduct.
  - [https://dumps.tadiphone.dev/dumps/poco/marble/plain/system/system/build.prop?h=missi-user-15-AQ3A.241006.001-OS2.0.216.0.VMRMIXM-release-keys](https://dumps.tadiphone.dev/dumps/poco/marble/plain/system/system/build.prop?h=missi-user-15-AQ3A.241006.001-OS2.0.216.0.VMRMIXM-release-keys) — Exact dump generate-common-build-props + retail SKU imports (AOSP load order): system/system/build.prop sets ro.product.system.brand=Android, ro.product.system.model=mainline, ro.product.system.name=mainline, ro.product.system.device=generic.
  - [https://dumps.tadiphone.dev/dumps/poco/marble/plain/system_ext/etc/build.prop?h=missi-user-15-AQ3A.241006.001-OS2.0.216.0.VMRMIXM-release-keys](https://dumps.tadiphone.dev/dumps/poco/marble/plain/system_ext/etc/build.prop?h=missi-user-15-AQ3A.241006.001-OS2.0.216.0.VMRMIXM-release-keys) — Exact dump generate-common-build-props + retail SKU imports (AOSP load order): system_ext/etc/build.prop sets ro.product.system_ext.brand=qti, ro.product.system_ext.manufacturer=QUALCOMM, ro.product.system_ext.model=qssi system image for arm64, ro.product.system_ext.name=missi, ro.product.system_ext.device=missi.
  - [https://dumps.tadiphone.dev/dumps/poco/marble/plain/all_files.txt?h=missi-user-15-AQ3A.241006.001-OS2.0.216.0.VMRMIXM-release-keys](https://dumps.tadiphone.dev/dumps/poco/marble/plain/all_files.txt?h=missi-user-15-AQ3A.241006.001-OS2.0.216.0.VMRMIXM-release-keys) — Exact build has no system_dlkm partition (no system_dlkm/etc/build.prop or ro.product.system_dlkm.* lines in dump; device uses vendor_dlkm + odm_dlkm instead).
  - [https://dumps.tadiphone.dev/dumps/poco/marble/plain/vendor/odm_dlkm/etc/build.prop?h=missi-user-15-AQ3A.241006.001-OS2.0.216.0.VMRMIXM-release-keys](https://dumps.tadiphone.dev/dumps/poco/marble/plain/vendor/odm_dlkm/etc/build.prop?h=missi-user-15-AQ3A.241006.001-OS2.0.216.0.VMRMIXM-release-keys) — Exact dump generate-common-build-props + retail SKU imports (AOSP load order): vendor/odm_dlkm/etc/build.prop sets ro.product.odm_dlkm.brand=Xiaomi, ro.product.odm_dlkm.model=marble, ro.product.odm_dlkm.name=marble.
  - [https://dumps.tadiphone.dev/dumps/poco/marble/plain/boot/ramdisk/system/etc/ramdisk/build.prop?h=missi-user-15-AQ3A.241006.001-OS2.0.216.0.VMRMIXM-release-keys](https://dumps.tadiphone.dev/dumps/poco/marble/plain/boot/ramdisk/system/etc/ramdisk/build.prop?h=missi-user-15-AQ3A.241006.001-OS2.0.216.0.VMRMIXM-release-keys) — Exact dump generate-common-build-props + retail SKU imports (AOSP load order): boot/ramdisk/system/etc/ramdisk/build.prop sets ro.product.bootimage.brand=Android, ro.product.bootimage.manufacturer=unknown, ro.product.bootimage.model=GSI on ARM64, ro.product.bootimage.name=gsi_arm64, ro.product.bootimage.device=generic_arm64.

### 11. POCO F6 Pro (23113RKC6G)

**Identity:** `POCO/vermeer_global/vermeer`<br>
**Build:** `AQ3A.240912.001` / `OS2.0.100.0.VNKMIXM`<br>
**Security patch:** `2025-02-01`<br>
**Fingerprint:** `POCO/vermeer_global/vermeer:15/AQ3A.240912.001/OS2.0.100.0.VNKMIXM:user/release-keys`

| Runtime/hardware field | Value |
|---|---|
| SoC | QTI / SM8550 |
| GPU | Qualcomm / Adreno (TM) 740 |
| EGL / Vulkan | adreno / adreno |
| Display | 1440 x 3200 @ 560 dpi |
| CPU cores | 8 |
| Memory (KiB) | unresolved |
`props` entries: 67.

**Unresolved / verification limits:**

- memoryKb: set to 0. No Android/getprop /proc/meminfo MemTotal was found for exact build OS2.0.100.0.VNKMIXM; 23113RKC6G ships in 12GB and 16GB LPDDR5X SKUs (a 12GB unit reports ~10.9 GiB / 10.93 GB to Android), so nominal RAM-to-KiB conversion is disallowed.
- props.gsm.version.baseband: marked `absent`. gsm.version.baseband is populated from the modem at runtime, is absent from build.prop, and no exact-build capture was found.
- density (ro.sf.lcd_density): set to 560 from exact-build product/etc/build.prop (persist.miui.density_v2=560) and init.qcom.early_boot.sh + init.qcom.rc (fb_width>=1440 -> 560); ro.sf.lcd_density is not a static build.prop line on vermeer and no literal 'getprop ro.sf.lcd_density' capture on OS2.0.100.0.VNKMIXM was found. A newer Android 17/HyperOS 3 sample on deviceinfo.app showed 540 dpi (OS3 densityMapping or user override), not applicable to this Android 15 build.

**Notes:**

- All 13 base fields from HideMyDevice/docs/device-builds.md match the exact tadiphone OS2.0.100.0.VNKMIXM dumps and Anki#19295 verbatim; none were altered.
- Top-level 'fingerprint' is set explicitly to the canonical documented value (identical to DeviceProfile.derivedFingerprint()).
- GRF partition split verified in exact dumps: ro.build.fingerprint, system, system_ext and product are Android 15 / AQ3A.240912.001, whereas vendor, odm, vendor_dlkm, system_dlkm and bootimage keep POCO/vermeer_global/vermeer:13/TKQ1.221114.001 and odm_dlkm keeps Xiaomi/mivendor_sm8550_global/mivendor:13/TKQ1.221114.001 (release 13, sdk 33). All GRF release and build.id keys are pinned in props.
- ro.product.first_api_level=34 comes from exact odm/etc/build.prop (vermeer launched with Android 14 / HyperOS 1), even though the vendor partition's GRF baseline is Android 13 (ro.board.first_api_level=33).
- HyperOS build metadata: ro.build.description/ro.build.flavor are 'missi-user', ro.build.product=missi, ro.bootloader=unknown is pinned in props.
- Per-partition ro.product.<partition>.{brand,manufacturer,model,name,device} identities verified from literal generate-common-build-props and retail SKU import lines (AOSP load order). Pinned 22 differing keys in props so DeviceProfile's fan-out does not overwrite them with the main retail identity. Partitions whose 5 identity fields already match main retail (no override needed): odm, vendor_dlkm, system_dlkm, bootimage.
- odm_dlkm completeness: The odm_dlkm policy is `passthrough`; all 5 literal ro.product.odm_dlkm.{brand,manufacturer,model,name,device} keys and ro.odm_dlkm.build.version.release{,_or_codename} from the exact dump are pinned in props (preventing host-partition leakage on odm_dlkm).

**Sources by field group:**

- **base fields and partitions**
  - [https://dumps.tadiphone.dev/dumps/poco/vermeer/plain/system/system/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.100.0.VNKMIXM-release-keys](https://dumps.tadiphone.dev/dumps/poco/vermeer/plain/system/system/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.100.0.VNKMIXM-release-keys) — Exact dump: ro.build.id=AQ3A.240912.001, release=15, sdk=35, patch=2025-02-01, incremental=OS2.0.100.0.VNKMIXM, ro.build.flavor=missi-user, ro.build.description='missi-user 15 AQ3A.240912.001 OS2.0.100.0.VNKMIXM release-keys', ro.build.product=missi, ro.build.date='Fri Feb 14 09:56:50 CST 2025', ro.build.date.utc=1739498210, ro.build.host=pangu-build-component-system-485250-mbn3z-l6f4p-c4v96, ro.build.user=builder, ro.system.build.fingerprint=qti/missi/missi:15/AQ3A.240912.001/OS2.0.100.0.VNKMIXM:user/release-keys, ro.product.property_source_order=odm,vendor,product,system_ext,system.
  - [https://dumps.tadiphone.dev/dumps/poco/vermeer/plain/odm/etc/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.100.0.VNKMIXM-release-keys](https://dumps.tadiphone.dev/dumps/poco/vermeer/plain/odm/etc/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.100.0.VNKMIXM-release-keys) — Exact dump: ro.product.odm.brand=POCO, device=vermeer, manufacturer=Xiaomi, model=23113RKC6G, name=vermeer_global, ro.product.odm.marketname=POCO F6 Pro; ro.product.first_api_level=34; GRF ro.odm.build.fingerprint AND ro.vendor.build.fingerprint=POCO/vermeer_global/vermeer:13/TKQ1.221114.001/OS2.0.100.0.VNKMIXM:user/release-keys (release 13, sdk 33); ro.odm.build.date.utc=1739501415; ABIs arm64-v8a,armeabi-v7a,armeabi.
  - [https://dumps.tadiphone.dev/dumps/poco/vermeer/plain/vendor_dlkm/etc/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.100.0.VNKMIXM-release-keys](https://dumps.tadiphone.dev/dumps/poco/vermeer/plain/vendor_dlkm/etc/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.100.0.VNKMIXM-release-keys) — Exact dump: ro.vendor_dlkm.build.fingerprint=POCO/vermeer_global/vermeer:13/TKQ1.221114.001/OS2.0.100.0.VNKMIXM:user/release-keys (release 13).
  - [https://dumps.tadiphone.dev/dumps/poco/vermeer/plain/vendor/odm_dlkm/etc/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.100.0.VNKMIXM-release-keys](https://dumps.tadiphone.dev/dumps/poco/vermeer/plain/vendor/odm_dlkm/etc/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.100.0.VNKMIXM-release-keys) — Exact dump: ro.odm_dlkm.build.fingerprint=Xiaomi/mivendor_sm8550_global/mivendor:13/TKQ1.221114.001/OS2.0.100.0.VNKMIXM:user/release-keys (release 13).
  - [https://dumps.tadiphone.dev/dumps/poco/vermeer/plain/system_dlkm/etc/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.100.0.VNKMIXM-release-keys](https://dumps.tadiphone.dev/dumps/poco/vermeer/plain/system_dlkm/etc/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.100.0.VNKMIXM-release-keys) — Exact dump: ro.system_dlkm.build.fingerprint=POCO/vermeer_global/vermeer:13/TKQ1.221114.001/OS2.0.100.0.VNKMIXM:user/release-keys (release 13).
  - [https://dumps.tadiphone.dev/dumps/poco/vermeer/plain/init_boot/ramdisk/system/etc/ramdisk/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.100.0.VNKMIXM-release-keys](https://dumps.tadiphone.dev/dumps/poco/vermeer/plain/init_boot/ramdisk/system/etc/ramdisk/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.100.0.VNKMIXM-release-keys) — Exact dump: ro.bootimage.build.fingerprint=POCO/vermeer_global/vermeer:13/TKQ1.221114.001/OS2.0.100.0.VNKMIXM:user/release-keys (release 13).
  - [https://dumps.tadiphone.dev/dumps/poco/vermeer/plain/product/etc/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.100.0.VNKMIXM-release-keys](https://dumps.tadiphone.dev/dumps/poco/vermeer/plain/product/etc/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.100.0.VNKMIXM-release-keys) — Exact dump: ro.build.characteristics=nosdcard, persist.miui.density_v2=560, ro.product.build.fingerprint=Xiaomi/vermeer/miproduct:15/AQ3A.240912.001/OS2.0.100.0.VNKMIXM:user/release-keys, persist.sys.dexpreload.cpu_cores=0-7.
  - [https://github.com/ankidroid/Anki-Android/issues/19295](https://github.com/ankidroid/Anki-Android/issues/19295) — On-device report on POCO vermeer_global 23113RKC6G: Android 15 (SDK 35), qcom, WebView UA 'Linux; Android 15; 23113RKC6G Build/AQ3A.240912.001'.
- **bootloader abi kernel buildmeta**
  - [https://github.com/UjuiUjuMandan/EhViewer/issues/94](https://github.com/UjuiUjuMandan/EhViewer/issues/94) — On-device Build dump on vermeer (23113RKC6C): BOARD=kalama, BOOTLOADER=unknown, HARDWARE=qcom, SOC_MANUFACTURER=QTI, SOC_MODEL=SM8550, SUPPORTED_ABIS=arm64-v8a, armeabi-v7a, armeabi, USER=builder.
  - [https://github.com/bggRGjQaUbCoE/PiliPlus/issues/3052](https://github.com/bggRGjQaUbCoE/PiliPlus/issues/3052) — On-device capture on vermeer (23113RKC6C, HyperOS 3): board=kalama, bootloader=unknown, hardware=qcom, supportedAbis=arm64-v8a,armeabi-v7a,armeabi.
  - [https://dumps.tadiphone.dev/dumps/poco/vermeer/plain/boot/kernel?h=missi-user-15-AQ3A.240912.001-OS2.0.100.0.VNKMIXM-release-keys](https://dumps.tadiphone.dev/dumps/poco/vermeer/plain/boot/kernel?h=missi-user-15-AQ3A.240912.001-OS2.0.100.0.VNKMIXM-release-keys) — Extracted verbatim from the exact build's boot/kernel linux_banner: 'Linux version 5.15.148-android13-8-00004-ge488687c12ef-ab11838684 (build-user@build-host) ... #1 SMP PREEMPT Tue May 14 09:27:18 UTC 2024'.
- **soc gpu graphics**
  - [https://dumps.tadiphone.dev/dumps/poco/vermeer/plain/vendor/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.100.0.VNKMIXM-release-keys](https://dumps.tadiphone.dev/dumps/poco/vermeer/plain/vendor/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.100.0.VNKMIXM-release-keys) — Exact dump: ro.product.board=kalama, ro.board.platform=kalama, ro.soc.manufacturer=QTI, ro.hardware.egl=adreno, ro.hardware.vulkan=adreno, ro.opengles.version=196610, ro.vendor.build.date.utc=1739501412, ro.vendor.build.id=TKQ1.221114.001, ro.vendor.build.version.release=13.
  - [https://www.deviceinfohw.ru/devices/item.php?item=105569](https://www.deviceinfohw.ru/devices/item.php?item=105569) — Real 23113RKC6G (vermeer_global) capture on Android 15 (API 35) with the EXACT same kernel 5.15.148-android13-8-00004-ge488687c12ef-ab11838684: GPU_VENDOR=Qualcomm, GPU_MODEL=Adreno (TM) 740, CPU=sm8550, CORES=8 (1x 3.19 GHz + 2x 2.80 GHz + 2x 2.80 GHz + 3x 2.02 GHz), RESOLUTION=3200x1440.
  - [https://browser.geekbench.com/v7/gpu/497230](https://browser.geekbench.com/v7/gpu/497230) — Geekbench Vulkan runtime capture on Xiaomi 23113RKC6G: Vulkan Device Name 'Adreno (TM) 740', 8 cores (1x 3.19 GHz + 4x 2.80 GHz + 3x 2.02 GHz).
  - [https://github.com/andrlshk/bpr_nx2android/issues/456](https://github.com/andrlshk/bpr_nx2android/issues/456) — Runtime report from 23113RKC6G: SoC=SM8550, GPU=Adreno (TM) 740.
- **display density cpu**
  - [https://www.mi.com/global/product/poco-f6-pro/specs/](https://www.mi.com/global/product/poco-f6-pro/specs/) — Official POCO F6 Pro specifications: Snapdragon 8 Gen 2 (1x Cortex-X3 + 2x Cortex-A715 + 2x Cortex-A710 + 3x Cortex-A510 = Octa-core), Resolution 3200*1440 (526 ppi).
  - [https://dumps.tadiphone.dev/dumps/poco/vermeer/plain/vendor/bin/init.qcom.early_boot.sh?h=missi-user-15-AQ3A.240912.001-OS2.0.100.0.VNKMIXM-release-keys](https://dumps.tadiphone.dev/dumps/poco/vermeer/plain/vendor/bin/init.qcom.early_boot.sh?h=missi-user-15-AQ3A.240912.001-OS2.0.100.0.VNKMIXM-release-keys) — Exact build init script reads panel width from /sys/class/drm/card0-DSI-1/modes (1440 on vermeer) and set_density_by_fb() sets 'vendor.display.lcd_density 560' for fb_width>=1440; vendor/etc/init/hw/init.qcom.rc then runs 'setprop ro.sf.lcd_density ${vendor.display.lcd_density}', matching persist.miui.density_v2=560 in product/etc/build.prop.
- **partition identity**
  - [https://dumps.tadiphone.dev/dumps/poco/vermeer/plain/product/etc/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.100.0.VNKMIXM-release-keys](https://dumps.tadiphone.dev/dumps/poco/vermeer/plain/product/etc/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.100.0.VNKMIXM-release-keys) — Exact dump generate-common-build-props + retail SKU imports (AOSP load order): product/etc/build.prop sets ro.product.product.brand=Xiaomi, ro.product.product.manufacturer=QUALCOMM, ro.product.product.model=miproduct, ro.product.product.name=vermeer, ro.product.product.device=miproduct.
  - [https://dumps.tadiphone.dev/dumps/poco/vermeer/plain/system/system/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.100.0.VNKMIXM-release-keys](https://dumps.tadiphone.dev/dumps/poco/vermeer/plain/system/system/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.100.0.VNKMIXM-release-keys) — Exact dump generate-common-build-props + retail SKU imports (AOSP load order): system/system/build.prop sets ro.product.system.brand=Android, ro.product.system.model=mainline, ro.product.system.name=mainline, ro.product.system.device=generic.
  - [https://dumps.tadiphone.dev/dumps/poco/vermeer/plain/system_ext/etc/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.100.0.VNKMIXM-release-keys](https://dumps.tadiphone.dev/dumps/poco/vermeer/plain/system_ext/etc/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.100.0.VNKMIXM-release-keys) — Exact dump generate-common-build-props + retail SKU imports (AOSP load order): system_ext/etc/build.prop sets ro.product.system_ext.brand=qti, ro.product.system_ext.manufacturer=QUALCOMM, ro.product.system_ext.model=qssi system image for arm64, ro.product.system_ext.name=missi, ro.product.system_ext.device=missi.
  - [https://dumps.tadiphone.dev/dumps/poco/vermeer/plain/vendor/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.100.0.VNKMIXM-release-keys](https://dumps.tadiphone.dev/dumps/poco/vermeer/plain/vendor/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.100.0.VNKMIXM-release-keys) — Exact dump generate-common-build-props + retail SKU imports (AOSP load order): vendor/build.prop sets ro.product.vendor.brand=Xiaomi, ro.product.vendor.model=xiaomi for arm64, ro.product.vendor.name=mivendor_sm8550_global, ro.product.vendor.device=mivendor.
  - [https://dumps.tadiphone.dev/dumps/poco/vermeer/plain/vendor/odm_dlkm/etc/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.100.0.VNKMIXM-release-keys](https://dumps.tadiphone.dev/dumps/poco/vermeer/plain/vendor/odm_dlkm/etc/build.prop?h=missi-user-15-AQ3A.240912.001-OS2.0.100.0.VNKMIXM-release-keys) — Exact dump generate-common-build-props + retail SKU imports (AOSP load order): vendor/odm_dlkm/etc/build.prop sets ro.product.odm_dlkm.brand=Xiaomi, ro.product.odm_dlkm.model=xiaomi for arm64, ro.product.odm_dlkm.name=mivendor_sm8550_global, ro.product.odm_dlkm.device=mivendor.

### 12. 一加 Ace 3 Pro (PJX110)

**Identity:** `OnePlus/PJX110/OP5D06L1`<br>
**Build:** `UKQ1.231108.001` / `U.1a7fda6_4b980d_49ccaa`<br>
**Security patch:** `2025-08-01`<br>
**Fingerprint:** `OnePlus/PJX110/OP5D06L1:15/UKQ1.231108.001/U.1a7fda6_4b980d_49ccaa:user/release-keys`

| Runtime/hardware field | Value |
|---|---|
| SoC | QTI / SM8650 |
| GPU | Qualcomm / Adreno (TM) 750 |
| EGL / Vulkan | adreno / adreno |
| Display | 1264 x 2780 @ 560 dpi |
| CPU cores | 8 |
| Memory (KiB) | unresolved |
`props` entries: 61.

**Unresolved / verification limits:**

- memoryKb=0: la captura getprop exacta no incluye /proc/meminfo MemTotal ni ro.boot.ddr_size; el paquete OTA CN01 es común a 12/16/24 GB y no se infiere desde RAM comercial. memory.total_kb y memory.available_kb quedan `passthrough`; no se aplica ningún fallback histórico.
- props.kernel.osrelease y props.kernel.version: getprop solo expone ro.build.kernel.id=6.1.118 y ro.kernel.version=6.1; no hay captura uname//proc/version de U.1a7fda6_4b980d_49ccaa y otros reportes PJX110 6.1.118 tienen hashes distintos. Se omiten (passthrough al kernel del host).
- props.ro.system_dlkm.build.fingerprint: no aparece en la captura getprop del build exacto; el campo queda `passthrough`. La identidad ossi y release 14, que sí tienen evidencia, permanecen exactas.
- props.ro.odm.build.version.release / release_or_codename: ausentes en el getprop real de ColorOS; ambos campos quedan `passthrough` sin cambiar el fingerprint odm exacto.

**Notes:**

- Variante retail china (CN) conservada: no se convierte a Global/OxygenOS. marketName usa el nombre comercial CN exacto de ro.vendor.oplus.market.name=[一加 Ace 3 Pro] (ro.vendor.oplus.market.enname=[OnePlus Ace 3 Pro]).
- Todos los campos base de HideMyDevice/docs/device-builds.md (#12) fueron verificados contra la captura getprop exacta y coinciden; no hubo que corregir ninguno.
- ro.build.description, ro.build.flavor y ro.product.build.id/incremental difieren de los campos principales porque ColorOS compila system/product como qssi/ossi (AP3A.240617.008, incremental timestamp 1755070078645) y sobrescribe ro.build.id/incremental desde vendor/odm (UKQ1.231108.001 / U.1a7fda6_4b980d_49ccaa). Se fijan en props para evitar que DeviceProfile genere 'PJX110-user ...' o flavor 'PJX110-user'.
- gpuVendor/gpuRenderer ('Qualcomm' / 'Adreno (TM) 750') coinciden con la especificación oficial de OnePlus y con reportes runtime del propio PJX110 en Device Info HW; egl/vulkan ('adreno') son explícitos en getprop.
- gsm.version.baseband conserva el valor dual-SIM literal 'Q_V1_P14,Q_V1_P14' tal como lo devuelve getprop y Build.getRadioVersion() en el dispositivo real.

**Sources by field group:**

- **identidad y build base**
  - [https://github.com/getActivity/AndroidSystemPropertyCollect/blob/main/ColorOS/ColorOS%2015.0%20Android%2015%20OnePlus%20Ace%203%20Pro.txt](https://github.com/getActivity/AndroidSystemPropertyCollect/blob/main/ColorOS/ColorOS%2015.0%20Android%2015%20OnePlus%20Ace%203%20Pro.txt) — Captura 'adb shell getprop' retail CN ColorOS 15.0.0.850(CN01) (persist.sys.oplus.ota_ver_display=PJX110_15.0.0.850(CN01V80P02), ro.vendor.oplus.regionmark=CN): ro.product.brand=OnePlus, ro.product.manufacturer=OnePlus, ro.product.model=PJX110, ro.product.name=PJX110, ro.product.device=OP5D06L1, ro.product.board=pineapple, ro.board.platform=pineapple, ro.hardware=qcom, ro.build.id=UKQ1.231108.001, ro.build.version.incremental=U.1a7fda6_4b980d_49ccaa, ro.build.version.security_patch=2025-08-01, ro.build.version.release=15, ro.build.version.sdk=35, ro.build.fingerprint=OnePlus/PJX110/OP5D06L1:15/UKQ1.231108.001/U.1a7fda6_4b980d_49ccaa:user/release-keys. Todos los campos base de device-builds.md coinciden sin discrepancias.
  - [https://raw.githubusercontent.com/qimaoww/PJX110-PPS-KSU/main/FIRMWARES.json](https://raw.githubusercontent.com/qimaoww/PJX110-PPS-KSU/main/FIRMWARES.json) — Registra la OTA oficial ColorOS PJX110_15.0.0.850 con el mismo fingerprint exacto OnePlus/PJX110/OP5D06L1:15/UKQ1.231108.001/U.1a7fda6_4b980d_49ccaa:user/release-keys.
  - [https://raw.githubusercontent.com/wuxianlin/get_android_data/master/data/oplus_gms_devices.csv](https://raw.githubusercontent.com/wuxianlin/get_android_data/master/data/oplus_gms_devices.csv) — Fila 'OnePlus,Oneplus Ace 3 Pro,OP5D06L1,PJX110' confirma la correspondencia modelo comercial / device OP5D06L1 / model PJX110.
- **soc gpu y hal**
  - [https://github.com/getActivity/AndroidSystemPropertyCollect/blob/main/ColorOS/ColorOS%2015.0%20Android%2015%20OnePlus%20Ace%203%20Pro.txt](https://github.com/getActivity/AndroidSystemPropertyCollect/blob/main/ColorOS/ColorOS%2015.0%20Android%2015%20OnePlus%20Ace%203%20Pro.txt) — ro.soc.manufacturer=[QTI], ro.soc.model=[SM8650], ro.product.oplus.cpuinfo=[SM8650], ro.hardware.egl=[adreno], ro.hardware.vulkan=[adreno], ro.gfx.driver.1=[com.qualcomm.qti.gpudrivers.pineapple.api34].
  - [https://www.oneplus.com/cn/ace-3-pro/specs](https://www.oneplus.com/cn/ace-3-pro/specs) — Especificación oficial OnePlus CN para 一加 Ace 3 Pro: '平台：第三代骁龙 8 移动平台', 'CPU 主频：八核处理器，最高主频 3.3GHz', 'GPU ：Adreno™ 750 GPU 图形处理器'.
  - [https://www.deviceinfohw.ru/devices/item.php?item=115878](https://www.deviceinfohw.ru/devices/item.php?item=115878) — Reporte Device Info HW del propio PJX110 (API 15 / Android 15): GPU_VENDOR=Qualcomm, GPU_MODEL=Adreno (TM) 750, RESOLUTION=2780x1264, CORES=8 (también item=117592 con GPU_VERSION V@0762.40 fechada 07/16/25).
- **pantalla densidad memoria cpu**
  - [https://github.com/getActivity/AndroidSystemPropertyCollect/blob/main/ColorOS/ColorOS%2015.0%20Android%2015%20OnePlus%20Ace%203%20Pro.txt](https://github.com/getActivity/AndroidSystemPropertyCollect/blob/main/ColorOS/ColorOS%2015.0%20Android%2015%20OnePlus%20Ace%203%20Pro.txt) — ro.sf.lcd_density=[560], persist.sys.display.density=[560], persist.sys.display.user_density=[560], ro.oplus.density.qhd_default=[560]; ro.oplus.resolution.high=[1264,2780] y ro.oplus.lcd.display.screen.underlightsensor.screensize=[1264,2780]; ro.build.characteristics=[nosdcard]. No contiene /proc/meminfo MemTotal ni ro.boot.ddr_size (solo wmark/lmkd genéricos para 8g/12g/16g), por lo que memoryKb queda en 0.
  - [https://www.oneplus.com/cn/ace-3-pro/specs](https://www.oneplus.com/cn/ace-3-pro/specs) — Especificación oficial: resolución 2780x1264 (6.78 pulgadas, 450 PPI) y CPU de ocho núcleos (cpuCores=8). Las variantes comerciales de RAM son 12GB/16GB/24GB LPDDR5X; no se usan para calcular memoryKb.
- **props build fecha host abi baseband**
  - [https://github.com/getActivity/AndroidSystemPropertyCollect/blob/main/ColorOS/ColorOS%2015.0%20Android%2015%20OnePlus%20Ace%203%20Pro.txt](https://github.com/getActivity/AndroidSystemPropertyCollect/blob/main/ColorOS/ColorOS%2015.0%20Android%2015%20OnePlus%20Ace%203%20Pro.txt) — ro.bootloader=[unknown]; ro.product.cpu.abilist=[arm64-v8a], ro.product.cpu.abilist64=[arm64-v8a], ro.product.cpu.abilist32=[], ro.zygote=[zygote64]; ro.product.first_api_level=[34], ro.board.first_api_level=[34]; gsm.version.baseband=[Q_V1_P14,Q_V1_P14]; ro.build.date=[Wed Aug 13 15:27:58 CST 2025], ro.build.date.utc=[1755070078], ro.vendor.build.date.utc=[1755167545] (ro.vendor.build.date=Thu Aug 14 18:32:25 CST 2025); ro.build.host=[kvm-slave-build-s-system-06038463], ro.build.user=[root]; ro.build.display.id=[PJX110_15.0.0.850(CN01)], ro.build.description=[qssi-user 15 AP3A.240617.008 1755070078645 release-keys], ro.build.flavor=[qssi-user], ro.build.version.base_os=[].
  - [https://github.com/getActivity/AndroidSystemPropertyCollect/blob/main/ColorOS/ColorOS%2015.0%20Android%2015%20OnePlus%20Ace%203%20Pro.txt](https://github.com/getActivity/AndroidSystemPropertyCollect/blob/main/ColorOS/ColorOS%2015.0%20Android%2015%20OnePlus%20Ace%203%20Pro.txt) — Base de kernel declarada por el build: ro.build.kernel.id=[6.1.118], ro.kernel.version=[6.1]. La captura getprop no incluye uname -r ni /proc/version, por lo que kernel.osrelease y kernel.version quedan sin fijar (passthrough).
- **excepciones particion**
  - [https://github.com/getActivity/AndroidSystemPropertyCollect/blob/main/ColorOS/ColorOS%2015.0%20Android%2015%20OnePlus%20Ace%203%20Pro.txt](https://github.com/getActivity/AndroidSystemPropertyCollect/blob/main/ColorOS/ColorOS%2015.0%20Android%2015%20OnePlus%20Ace%203%20Pro.txt) — ro.product.build.fingerprint=ro.system.build.fingerprint=ro.system_ext.build.fingerprint=oplus/ossi/ossi:15/AP3A.240617.008/1755070078645:user/release-keys; ro.vendor_dlkm.build.fingerprint=oplus/ossi/ossi:14/UKQ1.231108.001/1755164555907:user/release-keys; ro.vendor/ro.odm/ro.bootimage.build.fingerprint=OnePlus/PJX110/OP5D06L1:15/UKQ1.231108.001/U.1a7fda6_4b980d_49ccaa:user/release-keys; ro.vendor.build.version.release=14 (sdk 34), ro.vendor_dlkm.build.version.release=14, ro.bootimage.build.version.release=14; ro.product.build.id=AP3A.240617.008, ro.product.build.version.incremental=1755070078645.
  - [https://github.com/getActivity/AndroidSystemPropertyCollect/blob/main/ColorOS/ColorOS%2015.0%20Android%2015%20OnePlus%20Ace%203%20Pro.txt](https://github.com/getActivity/AndroidSystemPropertyCollect/blob/main/ColorOS/ColorOS%2015.0%20Android%2015%20OnePlus%20Ace%203%20Pro.txt) — Identidad de partición ossi: ro.product.{system,system_ext,product,vendor_dlkm}.{brand,manufacturer}=oplus y {model,name,device}=ossi (mientras vendor/odm/bootimage usan OnePlus/PJX110/OP5D06L1). Además ro.product.product.cpu.abilist=ro.system.product.cpu.abilist=arm64-v8a,armeabi-v7a,armeabi (abilist32=armeabi-v7a,armeabi), distintos del abilist efectivo arm64-v8a heredado de vendor.
  - [https://dumps.tadiphone.dev/dumps/oneplus/op5d06l1/plain/system_dlkm/etc/build.prop?h=qssi-user-14-UKQ1.231108.001-1720532526553-release-keys--ALLNET](https://dumps.tadiphone.dev/dumps/oneplus/op5d06l1/plain/system_dlkm/etc/build.prop?h=qssi-user-14-UKQ1.231108.001-1720532526553-release-keys--ALLNET) — build.prop de system_dlkm del mismo dispositivo OP5D06L1: ro.product.system_dlkm.{brand,manufacturer}=oplus, {device,model,name}=ossi y ro.system_dlkm.build.version.release=14.

### 13. OPPO Find X8 Pro (PKC110)

**Identity:** `OPPO/PKC110/OP5A41L1`<br>
**Build:** `AP3A.240617.008` / `V.3a5dbca-1b64234-1b64236`<br>
**Security patch:** `2025-08-01`<br>
**Fingerprint:** `OPPO/PKC110/OP5A41L1:15/AP3A.240617.008/V.3a5dbca-1b64234-1b64236:user/release-keys`

| Runtime/hardware field | Value |
|---|---|
| SoC | Mediatek / MT6991 |
| GPU | ARM / Mali-G925-Immortalis MC12 |
| EGL / Vulkan | meow / mali |
| Display | 1264 x 2780 @ 560 dpi |
| CPU cores | 8 |
| Memory (KiB) | unresolved |
`props` entries: 58.

**Unresolved / verification limits:**

- props.kernel.osrelease y props.kernel.version: getprop solo expone ro.build.kernel.id=6.6.30 y ro.kernel.version=6.6; no hay uname//proc/version del build V.3a5dbca-1b64234-1b64236. Se omiten (passthrough al kernel del host).
- props.ro.system_dlkm.build.fingerprint y release: la partición existe (partition.system_dlkm.verified=2) pero sus propiedades ro.system_dlkm.build.* no aparecen en la captura getprop. Fingerprint, release y release_or_codename quedan `passthrough`; las identidades ossi exactas se conservan.
- memoryKb=0: la captura getprop exacta no incluye /proc/meminfo MemTotal; ro.boot.ddr_size=[17179869184] mide DDR física exportada por el bootloader y no es equivalente a /proc/meminfo MemTotal ni a memory.total_kb, por lo que no se usa para memoryKb. memory.total_kb y memory.available_kb quedan `passthrough`; no se aplica ningún fallback histórico.

**Notes:**

- Variante retail china (CN) conservada: no se convierte a Global (CPH2659). marketName='OPPO Find X8 Pro' coincide con ro.vendor.oplus.market.name y con la página oficial OPPO CN.
- Todos los campos base de HideMyDevice/docs/device-builds.md (#13) fueron verificados contra la captura getprop exacta y coinciden; no hubo que corregir ninguno.
- characteristics es 'default' (valor literal de ro.build.characteristics en ColorOS 15 para PKC110), no 'nosdcard' ni 'phone'.
- ro.build.flavor y ro.build.description usan 'sys_mssi_64_cn_armv82-user' (flavor MSSI de MediaTek), y ro.hardware.egl='meow' / ro.hardware.vulkan='mali' / ro.hardware.gralloc='common' son valores explícitos de getprop, no inferidos.
- gpuVendor/gpuRenderer ('ARM' / 'Mali-G925-Immortalis MC12') corresponden al renderer OpenGL ES/Vulkan real reportado en dispositivos OPlus con el mismo MT6991Z/CZB (Find X8 Pro CPH2659 y Find X8 PKB110) y a la GPU Immortalis-G925 MC12 de la especificación oficial MediaTek; el getprop de PKC110 no incluye cadenas GL.
- memoryKb=0: no se dispone de /proc/meminfo MemTotal para PKC110. props['ro.boot.ddr_size']='17179869184' se conserva únicamente como propiedad literal verificada de getprop (DDR física), sin derivar memoryKb desde ella ni desde la RAM comercial (12/16 GB).
- El dispositivo soporta páginas de 16K (ro.product.cpu.pagesize.max=16384), dato informativo no gestionado por DeviceProfile.

**Sources by field group:**

- **identidad y build base**
  - [https://github.com/getActivity/AndroidSystemPropertyCollect/blob/main/ColorOS/ColorOS%2015.0%20Android%2015%20OPPO%20Find%20X8%20Pro.txt](https://github.com/getActivity/AndroidSystemPropertyCollect/blob/main/ColorOS/ColorOS%2015.0%20Android%2015%20OPPO%20Find%20X8%20Pro.txt) — Captura 'adb shell getprop' retail CN ColorOS 15.0.0.850(CN01) (persist.sys.oplus.ota_ver_display=PKC110_15.0.0.850(CN01), ro.vendor.oplus.regionmark=CN): ro.product.brand=OPPO, ro.product.manufacturer=OPPO, ro.product.model=PKC110, ro.product.name=PKC110, ro.product.device=OP5A41L1, ro.product.board=k6991v1_64, ro.board.platform=mt6991, ro.hardware=mt6991, ro.build.id=AP3A.240617.008, ro.build.version.incremental=V.3a5dbca-1b64234-1b64236, ro.build.version.security_patch=2025-08-01, ro.build.version.release=15, ro.build.version.sdk=35, ro.build.fingerprint=OPPO/PKC110/OP5A41L1:15/AP3A.240617.008/V.3a5dbca-1b64234-1b64236:user/release-keys. Todos los campos base de device-builds.md coinciden sin discrepancias.
  - [https://www.oppo.com/cn/smartphones/series-find-x/find-x8-pro/specs/](https://www.oppo.com/cn/smartphones/series-find-x/find-x8-pro/specs/) — Página oficial OPPO CN: '进网设备型号：PKC110', nombre comercial OPPO Find X8 Pro, ColorOS 15.0.
  - [https://raw.githubusercontent.com/wuxianlin/get_android_data/master/data/oplus_gms_devices.csv](https://raw.githubusercontent.com/wuxianlin/get_android_data/master/data/oplus_gms_devices.csv) — Fila 'Oppo,Find X8 Pro,OP5A41L1,PKC110' confirma la correspondencia Find X8 Pro / device OP5A41L1 / model PKC110.
- **soc gpu y hal**
  - [https://github.com/getActivity/AndroidSystemPropertyCollect/blob/main/ColorOS/ColorOS%2015.0%20Android%2015%20OPPO%20Find%20X8%20Pro.txt](https://github.com/getActivity/AndroidSystemPropertyCollect/blob/main/ColorOS/ColorOS%2015.0%20Android%2015%20OPPO%20Find%20X8%20Pro.txt) — ro.soc.manufacturer=[Mediatek], ro.soc.model=[MT6991], ro.vendor.soc.model.part_name=[MT6991Z/CZB], ro.hardware.egl=[meow], ro.hardware.vulkan=[mali], ro.hwui.use_vulkan=[true], ro.hardware.gralloc=[common], ro.gfx.driver.0=[com.mediatek.mt6991.gamedriver].
  - [https://www.mediatek.com/products/smartphones/mediatek-dimensity-9400](https://www.mediatek.com/products/smartphones/mediatek-dimensity-9400) — Especificación oficial MediaTek Dimensity 9400 (MT6991): GPU 'Arm Immortalis-G925 MC12', CPU Octa (8) = 1x Cortex-X925 hasta 3.62 GHz + 3x Cortex-X4 + 4x Cortex-A720.
  - [https://www.deviceinfohw.ru/devices/item.php?item=126078](https://www.deviceinfohw.ru/devices/item.php?item=126078) — Reporte runtime Device Info HW en OPPO Find X8 Pro (CPH2659, mismo SoC MT6991Z/CZB y plataforma OPlus mt6991): GPU_VENDOR=ARM, GPU_MODEL=Mali-G925-Immortalis MC12, RESOLUTION=2780x1264, CORES=8. Corroborado también en Find X8 CN PKB110 (item=124521).
- **pantalla densidad memoria cpu**
  - [https://github.com/getActivity/AndroidSystemPropertyCollect/blob/main/ColorOS/ColorOS%2015.0%20Android%2015%20OPPO%20Find%20X8%20Pro.txt](https://github.com/getActivity/AndroidSystemPropertyCollect/blob/main/ColorOS/ColorOS%2015.0%20Android%2015%20OPPO%20Find%20X8%20Pro.txt) — ro.sf.lcd_density=[560], persist.sys.display.density=[560]; ro.build.characteristics=[default]. No contiene /proc/meminfo MemTotal, por lo que memoryKb queda en 0. ro.boot.ddr_size=[17179869184] mide DDR física exportada por el bootloader y no es equivalente a /proc/meminfo MemTotal ni a memory.total_kb.
  - [https://www.oppo.com/cn/smartphones/series-find-x/find-x8-pro/specs/](https://www.oppo.com/cn/smartphones/series-find-x/find-x8-pro/specs/) — Especificación oficial OPPO Find X8 Pro (PKC110): resolución 2780×1264 píxeles (6.78 pulgadas, 450 PPI) y '天玑9400，8 核心，最高主频 3.626GHz' (cpuCores=8).
- **props build fecha host abi baseband**
  - [https://github.com/getActivity/AndroidSystemPropertyCollect/blob/main/ColorOS/ColorOS%2015.0%20Android%2015%20OPPO%20Find%20X8%20Pro.txt](https://github.com/getActivity/AndroidSystemPropertyCollect/blob/main/ColorOS/ColorOS%2015.0%20Android%2015%20OPPO%20Find%20X8%20Pro.txt) — ro.bootloader=[unknown]; ro.product.cpu.abilist=[arm64-v8a], ro.product.cpu.abilist64=[arm64-v8a], ro.product.cpu.abilist32=[], ro.zygote=[zygote64] (64-bit only pese a ro.product.product.cpu.abilist=arm64-v8a,armeabi-v7a,armeabi en ossi); ro.product.first_api_level=[35] (ro.board.first_api_level=[202404]); gsm.version.baseband=[M_V3_P10,M_V3_P10]; ro.build.date=[Thu Jul 31 21:07:12 CST 2025], ro.build.date.utc=[1753967232], ro.vendor.build.date.utc=[1753971176] (ro.vendor.build.date=Thu Jul 31 22:12:56 CST 2025); ro.build.host=[kvm-slave-build-s-system-05848708], ro.build.user=[root]; ro.build.display.id=[PKC110_15.0.0.850(CN01)], ro.build.description=[sys_mssi_64_cn_armv82-user 15 AP3A.240617.008 1753967232498 release-keys], ro.build.flavor=[sys_mssi_64_cn_armv82-user], ro.build.version.base_os=[].
  - [https://github.com/getActivity/AndroidSystemPropertyCollect/blob/main/ColorOS/ColorOS%2015.0%20Android%2015%20OPPO%20Find%20X8%20Pro.txt](https://github.com/getActivity/AndroidSystemPropertyCollect/blob/main/ColorOS/ColorOS%2015.0%20Android%2015%20OPPO%20Find%20X8%20Pro.txt) — Base de kernel declarada por el build: ro.build.kernel.id=[6.6.30], ro.kernel.version=[6.6]. La captura getprop no incluye uname -r ni /proc/version, por lo que kernel.osrelease y kernel.version quedan sin fijar (passthrough).
  - [https://dumps.tadiphone.dev/dumps/oppo/op5a41l1/plain/odm/build.prop?h=sys_mssi_64_cn_armv82-user-15-AP3A.240617.008-1735035555324-release-keys--ALLNET](https://dumps.tadiphone.dev/dumps/oppo/op5a41l1/plain/odm/build.prop?h=sys_mssi_64_cn_armv82-user-15-AP3A.240617.008-1735035555324-release-keys--ALLNET) — Dump OP5A41L1 (flavor sys_mssi_64_cn_armv82-user 15 AP3A.240617.008) confirma ro.soc.manufacturer=Mediatek, ro.build.kernel.id=6.6.30, ro.build.device_family=OPMT6991 y estructura /odm/build.prop sin generate-common-build-props.
- **excepciones particion**
  - [https://github.com/getActivity/AndroidSystemPropertyCollect/blob/main/ColorOS/ColorOS%2015.0%20Android%2015%20OPPO%20Find%20X8%20Pro.txt](https://github.com/getActivity/AndroidSystemPropertyCollect/blob/main/ColorOS/ColorOS%2015.0%20Android%2015%20OPPO%20Find%20X8%20Pro.txt) — ro.product.build.fingerprint=ro.system.build.fingerprint=ro.system_ext.build.fingerprint=oplus/ossi/ossi:15/AP3A.240617.008/1753967232498:user/release-keys; ro.vendor_dlkm.build.fingerprint=ro.odm_dlkm.build.fingerprint=oplus/ossi/ossi:15/AP3A.240617.008/1753967481891:user/release-keys; ro.vendor/ro.odm/ro.bootimage.build.fingerprint=OPPO/PKC110/OP5A41L1:15/AP3A.240617.008/V.3a5dbca-1b64234-1b64236:user/release-keys; vendor/vendor_dlkm/odm_dlkm/bootimage release=15 (sdk 35), igual que el valor por defecto de DeviceProfile.
  - [https://github.com/getActivity/AndroidSystemPropertyCollect/blob/main/ColorOS/ColorOS%2015.0%20Android%2015%20OPPO%20Find%20X8%20Pro.txt](https://github.com/getActivity/AndroidSystemPropertyCollect/blob/main/ColorOS/ColorOS%2015.0%20Android%2015%20OPPO%20Find%20X8%20Pro.txt) — Identidad de partición ossi: ro.product.{system,system_ext,product,vendor_dlkm,odm_dlkm}.{brand,manufacturer}=oplus y {model,name,device}=ossi (vendor/odm/bootimage usan OPPO/PKC110/OP5A41L1). ro.product.product.cpu.abilist=ro.system.product.cpu.abilist=arm64-v8a,armeabi-v7a,armeabi (abilist32=armeabi-v7a,armeabi), distintos del abilist efectivo arm64-v8a.

### 14. OPPO Reno9 5G (PHM110)

**Identity:** `OPPO/PHM110/OP5627`<br>
**Build:** `AP3A.240617.008` / `T.1f9ebb0_18000_18001`<br>
**Security patch:** `2025-09-01`<br>
**Fingerprint:** `OPPO/PHM110/OP5627:15/AP3A.240617.008/T.1f9ebb0_18000_18001:user/release-keys`

| Runtime/hardware field | Value |
|---|---|
| SoC | Qualcomm / SM7325 |
| GPU | Qualcomm / Adreno (TM) 642L |
| EGL / Vulkan | adreno / adreno |
| Display | 1080 x 2412 @ 480 dpi |
| CPU cores | 8 |
| Memory (KiB) | unresolved |
`props` entries: 39.

**Unresolved / verification limits:**

- memoryKb=0: la captura getprop exacta no incluye /proc/meminfo MemTotal ni ro.boot.ddr_size; el build CN01 es común a 8GB/12GB y no se infiere desde RAM comercial. memory.total_kb y memory.available_kb quedan `passthrough`; no se aplica ningún fallback histórico.
- props.kernel.osrelease y props.kernel.version: getprop solo expone ro.build.kernel.id=5.4.254 y ro.kernel.version=5.4; no hay uname//proc/version del build T.1f9ebb0_18000_18001. Se omiten (passthrough al kernel del host).
- props.ro.bootimage.build.version.release / release_or_codename: ausentes en el getprop real; ambos quedan `passthrough`. El fingerprint bootimage principal sí verificado se conserva.
- vendor_dlkm y system_dlkm: la captura no aporta identidades ni propiedades de build verificadas. Ambas políticas quedan `passthrough`, no `absent`; no se sintetiza el fingerprint principal.
- gpuVendor/gpuRenderer ('Qualcomm' / 'Adreno (TM) 642L') no están en getprop; se sustentan en la especificación oficial Qualcomm SM7325 y en reportes runtime de la misma plataforma GPU OPlus, no en una captura GL del propio PHM110.

**Notes:**

- Variante retail china (CN) conservada: no se convierte a Global ni a la ROM falsa 'CPH2515' documentada en foros. marketName='OPPO Reno9 5G' coincide con ro.vendor.oplus.market.name=[OPPO Reno9 5G].
- Todos los campos base de HideMyDevice/docs/device-builds.md (#14) fueron verificados contra la captura getprop exacta y coinciden; no hubo que corregir ninguno.
- Caso GRF destacado: el vendor es Android 12 (ro.vendor.build.version.release=12, sdk=30, ro.vendor.build.id=UKQ1.230924.001, kernel 5.4.254), pero ColorOS unifica ro.vendor/ro.odm/ro.bootimage.build.fingerprint al fingerprint principal 15/AP3A.240617.008/T.1f9ebb0_18000_18001. Se preservan ambas excepciones en props.
- Soporta ABI de 32 y 64 bits (ro.product.cpu.abilist=arm64-v8a,armeabi-v7a,armeabi, ro.zygote=zygote64_32), a diferencia de PJX110 y PKC110 que son 64-bit only.
- ro.build.date conserva el formato exacto de 'date' con dos espacios antes del día 4 ('Thu Sep  4 11:49:32 CST 2025').

**Sources by field group:**

- **identidad y build base**
  - [https://github.com/getActivity/AndroidSystemPropertyCollect/blob/main/ColorOS/ColorOS%2015.0%20Android%2015%20OPPO%20Reno9%205G.txt](https://github.com/getActivity/AndroidSystemPropertyCollect/blob/main/ColorOS/ColorOS%2015.0%20Android%2015%20OPPO%20Reno9%205G.txt) — Captura 'adb shell getprop' retail CN ColorOS 15.0.0.1301(CN01) (persist.sys.oplus.ota_ver_display=PHM110_15.0.0.1301(CN01B20P02), ro.vendor.oplus.regionmark=CN): ro.product.brand=OPPO, ro.product.manufacturer=OPPO, ro.product.model=PHM110, ro.product.name=PHM110, ro.product.device=OP5627, ro.product.board=lahaina, ro.board.platform=lahaina, ro.hardware=qcom, ro.build.id=AP3A.240617.008, ro.build.version.incremental=T.1f9ebb0_18000_18001, ro.build.version.security_patch=2025-09-01, ro.build.version.release=15, ro.build.version.sdk=35, ro.build.fingerprint=OPPO/PHM110/OP5627:15/AP3A.240617.008/T.1f9ebb0_18000_18001:user/release-keys. Todos los campos base de device-builds.md coinciden sin discrepancias.
  - [https://www.oppo.com/cn/smartphones/series-reno/reno9-pro/specs/](https://www.oppo.com/cn/smartphones/series-reno/reno9-pro/specs/) — Página oficial OPPO CN Reno9 Pro & Reno9: columna OPPO Reno9 '入网型号：PHM110', '高通骁龙™778G，8 核心，最高主频 2.4GHz'.
  - [https://raw.githubusercontent.com/wuxianlin/get_android_data/master/data/oplus_gms_devices.csv](https://raw.githubusercontent.com/wuxianlin/get_android_data/master/data/oplus_gms_devices.csv) — Fila 'Oppo,PHM110,OP5627,PHM110' confirma la correspondencia PHM110 / device OP5627.
- **soc gpu y hal**
  - [https://github.com/getActivity/AndroidSystemPropertyCollect/blob/main/ColorOS/ColorOS%2015.0%20Android%2015%20OPPO%20Reno9%205G.txt](https://github.com/getActivity/AndroidSystemPropertyCollect/blob/main/ColorOS/ColorOS%2015.0%20Android%2015%20OPPO%20Reno9%205G.txt) — ro.soc.manufacturer=[Qualcomm], ro.soc.model=[SM7325], ro.product.oplus.cpuinfo=[SDM778G], ro.hardware.egl=[adreno], ro.hardware.vulkan=[adreno], ro.gfx.driver.1=[com.qualcomm.qti.gpudrivers.lahaina.api30]. Nota: a diferencia de SM8650 (QTI), aquí ro.soc.manufacturer es literalmente 'Qualcomm'.
  - [https://www.qualcomm.com/smartphones/products/7-series/snapdragon-778g-5g-mobile-platform](https://www.qualcomm.com/smartphones/products/7-series/snapdragon-778g-5g-mobile-platform) — Especificación oficial Qualcomm Snapdragon 778G 5G (SM7325): GPU 'Qualcomm Adreno 642L', Kryo 670 de 8 núcleos hasta 2.4 GHz, OpenGL ES 3.2 y Vulkan 1.1.
  - [https://www.deviceinfohw.ru/devices/item.php?item=123876](https://www.deviceinfohw.ru/devices/item.php?item=123876) — Reporte runtime Device Info HW en OPlus Snapdragon 778G / lahainayupikidp (CPH2395/PERM10): GPU_VENDOR=Qualcomm, GPU_MODEL=Adreno (TM) 642L, CORES=8.
- **pantalla densidad memoria cpu**
  - [https://github.com/getActivity/AndroidSystemPropertyCollect/blob/main/ColorOS/ColorOS%2015.0%20Android%2015%20OPPO%20Reno9%205G.txt](https://github.com/getActivity/AndroidSystemPropertyCollect/blob/main/ColorOS/ColorOS%2015.0%20Android%2015%20OPPO%20Reno9%205G.txt) — ro.sf.lcd_density=[480], ro.oplus.display.screenSizeInches.primary=[6.7]; ro.build.characteristics=[nosdcard]. No contiene /proc/meminfo MemTotal ni ro.boot.ddr_size (solo wmark/lmkd para 8g/12g), por lo que memoryKb queda en 0.
  - [https://www.oppo.com/cn/smartphones/series-reno/reno9-pro/specs/](https://www.oppo.com/cn/smartphones/series-reno/reno9-pro/specs/) — Especificación oficial OPPO Reno9 (PHM110): resolución 2412×1080 píxeles (6.70 pulgadas, 394 PPI) y Snapdragon 778G de 8 núcleos (cpuCores=8). Variantes comerciales 8GB/12GB no usadas para memoryKb.
- **props build fecha host abi baseband**
  - [https://github.com/getActivity/AndroidSystemPropertyCollect/blob/main/ColorOS/ColorOS%2015.0%20Android%2015%20OPPO%20Reno9%205G.txt](https://github.com/getActivity/AndroidSystemPropertyCollect/blob/main/ColorOS/ColorOS%2015.0%20Android%2015%20OPPO%20Reno9%205G.txt) — ro.bootloader=[unknown]; ro.product.cpu.abilist=[arm64-v8a,armeabi-v7a,armeabi], ro.product.cpu.abilist64=[arm64-v8a], ro.product.cpu.abilist32=[armeabi-v7a,armeabi], ro.zygote=[zygote64_32]; ro.product.first_api_level=[33] (ro.board.first_api_level=[30], ro.vendor.api_level=[30]); gsm.version.baseband=[Q_V1_P14,Q_V1_P14]; ro.build.date=[Thu Sep  4 11:49:32 CST 2025] (con doble espacio antes de 4), ro.build.date.utc=[1756957772], ro.vendor.build.date.utc=[1757394642] (ro.vendor.build.date=Tue Sep  9 13:10:42 CST 2025); ro.build.host=[kvm-slave-build-s-system-06416128], ro.build.user=[root]; ro.build.display.id=[PHM110_15.0.0.1301(CN01)], ro.build.description=[qssi-user 15 AP3A.240617.008 1756957772944 release-keys], ro.build.flavor=[qssi-user], ro.build.version.base_os=[].
  - [https://github.com/getActivity/AndroidSystemPropertyCollect/blob/main/ColorOS/ColorOS%2015.0%20Android%2015%20OPPO%20Reno9%205G.txt](https://github.com/getActivity/AndroidSystemPropertyCollect/blob/main/ColorOS/ColorOS%2015.0%20Android%2015%20OPPO%20Reno9%205G.txt) — Base de kernel declarada por el build: ro.build.kernel.id=[5.4.254], ro.kernel.version=[5.4]. La captura getprop no incluye uname -r ni /proc/version, por lo que kernel.osrelease y kernel.version quedan sin fijar (passthrough).
- **excepciones particion**
  - [https://github.com/getActivity/AndroidSystemPropertyCollect/blob/main/ColorOS/ColorOS%2015.0%20Android%2015%20OPPO%20Reno9%205G.txt](https://github.com/getActivity/AndroidSystemPropertyCollect/blob/main/ColorOS/ColorOS%2015.0%20Android%2015%20OPPO%20Reno9%205G.txt) — ro.product.build.fingerprint=ro.system.build.fingerprint=ro.system_ext.build.fingerprint=oplus/ossi/ossi:15/AP3A.240617.008/1756957772944:user/release-keys; ro.vendor/ro.odm/ro.bootimage.build.fingerprint=OPPO/PHM110/OP5627:15/AP3A.240617.008/T.1f9ebb0_18000_18001:user/release-keys (unificado por ColorOS pese a GRF antiguo). ro.vendor.build.version.release=[12], ro.vendor.build.version.release_or_codename=[12], ro.vendor.build.version.sdk=[30], ro.vendor.build.id=[UKQ1.230924.001]; ro.product.build.id=AP3A.240617.008, ro.product.build.version.incremental=1756957772944.
  - [https://github.com/getActivity/AndroidSystemPropertyCollect/blob/main/ColorOS/ColorOS%2015.0%20Android%2015%20OPPO%20Reno9%205G.txt](https://github.com/getActivity/AndroidSystemPropertyCollect/blob/main/ColorOS/ColorOS%2015.0%20Android%2015%20OPPO%20Reno9%205G.txt) — Identidad de partición ossi: ro.product.{system,system_ext,product}.{brand,manufacturer}=oplus y {model,name,device}=ossi; ro.product.vendor_dlkm.* y ro.product.odm_dlkm.* NO aparecen (el hardware Android 12 no tiene particiones vendor_dlkm/odm_dlkm/system_dlkm en ro.product.ab_ota_partitions).

### 15. moto g35 5G (moto g35 5G)

**Identity:** `motorola/manila_gn/manila`<br>
**Build:** `VUOAS35.116-151-3` / `07db47`<br>
**Security patch:** `2026-10-05`<br>
**Fingerprint:** `motorola/manila_gn/manila:15/VUOAS35.116-151-3/07db47:user/release-keys`

| Runtime/hardware field | Value |
|---|---|
| SoC | Spreadtrum / UMS9620 |
| GPU | ARM / Mali-G57 |
| EGL / Vulkan | mali / mali |
| Display | 1080 x 2400 @ 400 dpi |
| CPU cores | 8 |
| Memory (KiB) | unresolved |
`props` entries: 21.

**Unresolved / verification limits:**

- memoryKb: set to 0. The exact getprop capture has no /proc/meminfo MemTotal or Android totalMem value; physical RAM (ro.boot.ddr_size=4096M / 4GB on this XT2433-2 unit; 4GB/8GB SKUs exist commercially) was not converted into a fabricated MemTotal.
- props.kernel.osrelease and props.kernel.version: getprop only exposes ro.kernel.version=5.15. Reference only (not applied): Device Info HW Android 15 manila reports show 5.15.178-android13-8-00023-ge7bdf6235b13-ab14024720 (item 121212) and 5.15.197-android13-8-00005-g2d8ad9139b89-ab15063902 (item 127690), neither verified as build VUOAS35.116-151-3.
- props.ro.odm.build.version.release / release_or_codename: absent from the getprop capture even though ro.odm.build.fingerprint reports Android 13. Both release fields are `passthrough`; the exact Android 13 fingerprint is preserved.
- props.ro.bootimage.build.fingerprint: absent from the getprop capture (generic GKI boot image), so that field is `passthrough` rather than a synthesized retail fingerprint.

**Notes:**

- All 12 base fields from HideMyDevice/docs/device-builds.md (#15) match the exact stock getprop capture verbatim; none were altered. Top-level 'fingerprint' is set explicitly to the canonical documented value (identical to DeviceProfile.derivedFingerprint()).
- ro.build.description and ro.build.flavor are pinned in props because the runtime flavor is 'manila_g-user' (from manila_g), whereas DeviceProfile would otherwise derive 'manila_gn-user ...' from ro.product.name=manila_gn.
- ro.build.version.base_os keeps the exact documented 'VUOA35.116-151' (without the S) from the stock getprop capture.
- Variant nuance (not a base-field error): the capture has ro.boot.carrier=retbr and ro.boot.hardware.sku=XT2433-2, while ro.build.version.full reads 'manila_gn.retail.US'. Global retail XT2433-x shares manila_gn.

**Sources by field group:**

- **base fields and partitions**
  - [https://raw.githubusercontent.com/mouseos/ota-archive/main/OTA/Google/motorola/moto_g35_5g/getprop/940c95661d21e5de.json](https://raw.githubusercontent.com/mouseos/ota-archive/main/OTA/Google/motorola/moto_g35_5g/getprop/940c95661d21e5de.json) — Exact stock getprop capture (XT2433-2, ro.boot.carrier=retbr, Android 15): ro.product.brand=motorola, manufacturer=motorola, model='moto g35 5G', name=manila_gn, device=manila, ro.product.board=manila, ro.board.platform=ums9620 (distinct from ro.hardware=ums9620_2h10), ro.build.id=VUOAS35.116-151-3, ro.build.version.incremental=07db47, ro.build.version.security_patch=2026-10-05, release=15, sdk=35, ro.build.fingerprint=motorola/manila_gn/manila:15/VUOAS35.116-151-3/07db47:user/release-keys, ro.bootloader=manila_g-151-3_2026_202609230831_user. All 12 base fields from device-builds.md match verbatim.
  - [https://raw.githubusercontent.com/mouseos/ota-archive/main/OTA/Google/motorola/moto_g35_5g/getprop/940c95661d21e5de.json](https://raw.githubusercontent.com/mouseos/ota-archive/main/OTA/Google/motorola/moto_g35_5g/getprop/940c95661d21e5de.json) — GRF / partition split in the same getprop: ro.vendor.build.fingerprint=ro.odm.build.fingerprint=motorola/manila_g/manila:13/VUOAS35.116-151-3/07db47:user/release-keys; ro.vendor.build.version.release=13 (sdk 33), ro.vendor_dlkm.build.version.release=13 (sdk 33) even though ro.vendor_dlkm.build.fingerprint is the 15 manila_gn fingerprint; system/product/system_ext/system_dlkm/vendor_dlkm fingerprints all use 15/VUOAS35.116-151-3/07db47. ro.build.display.id=VUOAS35.116-151-3, ro.build.description='manila_g-user 15 VUOAS35.116-151-3 07db47 release-keys', ro.build.flavor=manila_g-user, ro.build.version.base_os=motorola/manila_gn/manila:15/VUOA35.116-151/a43dc2:user/release-keys (note VUOA35, not VUOAS35).
  - [https://www.phonecopy.com/en/phones/view/motorola_moto_g35_5g](https://www.phonecopy.com/en/phones/view/motorola_moto_g35_5g) — Corroborates retail model 'moto g35 5g' with manila_gn/manila (ums9620_2h10/manila).
- **soc gpu hal**
  - [https://raw.githubusercontent.com/mouseos/ota-archive/main/OTA/Google/motorola/moto_g35_5g/getprop/940c95661d21e5de.json](https://raw.githubusercontent.com/mouseos/ota-archive/main/OTA/Google/motorola/moto_g35_5g/getprop/940c95661d21e5de.json) — ro.soc.manufacturer=Spreadtrum (verbatim, not 'Unisoc'), ro.soc.model=UMS9620 (also ro.unicpu.model=T760, ro.boot.hwinfo.chip=T760-AB, ro.boot.auto.chipid=UMS9620-AB), ro.hardware.egl=mali, ro.hwui.use_vulkan=true, ro.opengles.version=196610. ro.hardware.vulkan is absent from the capture, so vulkan is left blank (= egl 'mali').
  - [https://deviceinfohw.ru/devices/item.php?item=121212](https://deviceinfohw.ru/devices/item.php?item=121212) — Real moto g35 5G (manila_gn) Android 15 (API 35) hardware/GLES report: GPU_VENDOR=ARM, GPU_MODEL=Mali-G57 (GLES GL_RENDERER), GPU_VERSION='3.2 v1.r49p1-04eac0.1a8f966a209e5d83e4361469c96196b3', CORES=8 (4x Cortex-A76 + 4x Cortex-A55), RESOLUTION=2400x1080. Corroborated by item 127690 (manila_g, API 35) and Geekbench 6 Vulkan Android 15 report 6161006 (Device Name=Mali-G57).
  - [https://en-emea.support.motorola.com/app/answers/detail/a_id/184470/p/11070](https://en-emea.support.motorola.com/app/answers/detail/a_id/184470/p/11070) — Official Motorola moto g35 5G specifications: UNISOC T760 processor, FHD+ (2400 x 1080) 6.72-inch 20:9 display (391 ppi) -> portrait screenW=1080, screenH=2400 (also confirmed in getprop ro.lcd_width=1080, ro.lcd_height=2400).
- **display memory cpu**
  - [https://raw.githubusercontent.com/mouseos/ota-archive/main/OTA/Google/motorola/moto_g35_5g/getprop/940c95661d21e5de.json](https://raw.githubusercontent.com/mouseos/ota-archive/main/OTA/Google/motorola/moto_g35_5g/getprop/940c95661d21e5de.json) — ro.sf.lcd_density=400 (exact Android property, not calculated from 391 ppi), ro.build.characteristics=default, ro.lcd_width=1080, ro.lcd_height=2400, dalvik.vm.isa.arm64.variant=cortex-a76 / arm.variant=cortex-a55. No /proc/meminfo MemTotal or ActivityManager totalMem is present (only physical DDR boot props ro.boot.ddr_size=4096M / ro.boot.hwinfo.ddr_size=4GB), so memoryKb is left 0.
- **build props abi baseband**
  - [https://raw.githubusercontent.com/mouseos/ota-archive/main/OTA/Google/motorola/moto_g35_5g/getprop/940c95661d21e5de.json](https://raw.githubusercontent.com/mouseos/ota-archive/main/OTA/Google/motorola/moto_g35_5g/getprop/940c95661d21e5de.json) — ro.build.date='Wed Sep 23 08:03:02 EDT 2026', ro.build.date.utc=1790164982, ro.vendor.build.date.utc=1790167372, ro.build.host=va32lbld29, ro.build.user=hudsnodm, ro.product.first_api_level=34 (while ro.board.first_api_level=33 and ro.vendor.api_level=33), gsm.version.baseband='5G_MODEM_V2_23B_W24.33.5_P18.15|ums9620,5G_MODEM_V2_23B_W24.33.5_P18.15|ums9620', ro.product.cpu.abilist=arm64-v8a,armeabi-v7a,armeabi, abilist64=arm64-v8a, abilist32=armeabi-v7a,armeabi, ro.zygote=zygote64_32.

### 16. moto g54 5G (moto g54 5G)

**Identity:** `motorola/cancunf_g_sys/cancunf`<br>
**Build:** `V1TD35H.83-20-5` / `c7172e-ba49e`<br>
**Security patch:** `2025-01-01`<br>
**Fingerprint:** `motorola/cancunf_g_sys/cancunf:15/V1TD35H.83-20-5/c7172e-ba49e:user/release-keys`

| Runtime/hardware field | Value |
|---|---|
| SoC | Mediatek / MT6855V/AZA |
| GPU | Imagination Technologies / PowerVR B-Series BXM-8-256 |
| EGL / Vulkan | meow / mtk |
| Display | 1080 x 2400 @ 400 dpi |
| CPU cores | 8 |
| Memory (KiB) | unresolved |
`props` entries: 34.

**Unresolved / verification limits:**

- memoryKb: set to 0. No /proc/meminfo MemTotal or Android totalMem capture was found for cancunf V1TD35H.83-20-5 (8GB and 12GB SKUs exist; nominal 8*1048576 was not calculated).
- props.gsm.version.baseband: marked `absent` (same direct-evidence rule as the Samsung profiles). StockRom lists firmware Modem Version 'MT6855D_TC2.PR7.SP.V72.2.P22.06.146R' for XT2343-1 V1TD35H.83-20-5, and deviceinfohw shows 'MT6855D_TC2.PR7.SP.V72.2.1.P1.06.158.01R,MT6855D_TC2.PR7.SP.V72.2.1.P1.06.158.01R' on a newer API 35 build, but no runtime gsm.version.baseband capture for V1TD35H.83-20-5 was found.
- props.ro.bootimage.build.fingerprint: the exact dump's boot/ramdisk build.prop is the generic GSI ramdisk 'Android/gsi_arm64/generic_arm64:12/SGR1.240805.002.A5/12455839:user/release-keys', not a Motorola device fingerprint. That fingerprint, build ID SGR1.240805.002.A5 and release/release_or_codename 12 are pinned as exact props.
- ro.system_dlkm.*: no system_dlkm/etc/build.prop exists in the cancunf dump. This is insufficient evidence, not proof of a missing partition, so system_dlkm is `passthrough` and no main-build values are synthesized.

**Notes:**

- All 12 base fields from HideMyDevice/docs/device-builds.md (#16) match the exact dump and RETBR XT2343-1 firmware metadata verbatim; none were altered. Top-level 'fingerprint' is set explicitly to the canonical documented value.
- Compound Motorola IDs/incrementals preserved: runtime ro.build.id=V1TD35H.83-20-5 and ro.build.version.incremental=c7172e-ba49e (odm+product), while system/system_ext/product partition fingerprints and ro.product.build.id/incremental use V1TD35M.83-20-5 / ba49e, and vendor/odm/vendor_dlkm keep the Android 12 GRF fingerprint V1TD35H.83-20-5 / c7172e.
- ro.build.description includes the ' MV-165' suffix from the official SW Version string (also observed in runtime getprop on sibling MT6855 cancunn).
- socModel is 'MT6855V/AZA' (the runtime ro.soc.model set by init.cancunf.sku.rc + chipinfo), not the marketing name 'Dimensity 7020' or the external part name 'MT6855G'.

**Sources by field group:**

- **base fields and partitions**
  - [https://dumps.tadiphone.dev/dumps/motorola/cancunf/plain/system/system/build.prop?h=user-15-V1TD35H.83-20-5-c7172e-release-keys](https://dumps.tadiphone.dev/dumps/motorola/cancunf/plain/system/system/build.prop?h=user-15-V1TD35H.83-20-5-c7172e-release-keys) — Exact dump: ro.product.system.brand=motorola, model='moto g54 5G', name=cancunf_g_sys, device=cancunf; release 15 / sdk 35, patch 2025-01-01; ro.build.date='Thu Jan 30 12:26:57 CST 2025', ro.build.date.utc=1738261617, ro.build.host=ilclbld170, ro.build.user=hudsoncm; ro.system.build.fingerprint=motorola/cancunf_g_sys/cancunf:15/V1TD35M.83-20-5/ba49e:user/release-keys (M suffix + ba49e incremental).
  - [https://dumps.tadiphone.dev/dumps/motorola/cancunf/plain/vendor/build.prop?h=user-15-V1TD35H.83-20-5-c7172e-release-keys](https://dumps.tadiphone.dev/dumps/motorola/cancunf/plain/vendor/build.prop?h=user-15-V1TD35H.83-20-5-c7172e-release-keys) — Exact dump (later cancunf_g_vext block overrides earlier _hal 'common' block): ro.product.board=cancunf, ro.board.platform=mt6855, ro.vendor.build.fingerprint=motorola/cancunf_g_vext/cancunf:12/V1TD35H.83-20-5/c7172e:user/release-keys (release 12, sdk 31), ro.vendor.build.date.utc=1738266954, ro.product.first_api_level=33 (final '# sysprop.txt start' block overrides earlier 31), ro.sf.lcd_density=400, ro.hardware.egl=meow, ro.hardware.vulkan=mtk, ro.hardware.gralloc=common, ro.zygote=zygote64_32, 64+32 ABIs.
  - [https://dumps.tadiphone.dev/dumps/motorola/cancunf/plain/product/etc/build.prop?h=user-15-V1TD35H.83-20-5-c7172e-release-keys](https://dumps.tadiphone.dev/dumps/motorola/cancunf/plain/product/etc/build.prop?h=user-15-V1TD35H.83-20-5-c7172e-release-keys) — Exact dump: ro.product.product.model='moto g54 5G', name=cancunf_g_sys; ro.product.build.fingerprint=motorola/cancunf_g_sys/cancunf:15/V1TD35M.83-20-5/ba49e:user/release-keys, ro.product.build.id=V1TD35M.83-20-5, ro.product.build.version.incremental=ba49e; ro.build.characteristics=default. system_ext/etc/build.prop carries the same 15/V1TD35M.83-20-5/ba49e fingerprint.
  - [https://dumps.tadiphone.dev/dumps/motorola/cancunf/plain/vendor/odm/etc/build.prop?h=user-15-V1TD35H.83-20-5-c7172e-release-keys](https://dumps.tadiphone.dev/dumps/motorola/cancunf/plain/vendor/odm/etc/build.prop?h=user-15-V1TD35H.83-20-5-c7172e-release-keys) — Exact dump: ro.odm.build.fingerprint=motorola/cancunf_g_vext/cancunf:12/V1TD35H.83-20-5/c7172e:user/release-keys, ro.odm.build.version.release=12, ro.odm.build.date.utc=1738266954. (vendor_dlkm/etc/build.prop has the same 12/V1TD35H.83-20-5/c7172e fingerprint and release=12.)
  - [https://www.stockrom.net/2025/02/xt2343-1-retbr-os15-v1td35h-83-20-5.html](https://www.stockrom.net/2025/02/xt2343-1-retbr-os15-v1td35h-83-20-5.html) — Official RETBR XT2343-1 firmware metadata for V1TD35H.83-20-5: SW Version 'cancunf_g_sys-user 15 V1TD35H.83-20-5 c7172e-ba49e release-keys MV-165', MBM Version 'MBM-3.1-cancunf_g_vext-5cbf37-V1TD35H.83-20-5-c7172e', SW Display Build ID 'V1TD35H.83-20-5', Build Fingerprint 'motorola/cancunf_g_sys/cancunf:15/V1TD35H.83-20-5/c7172e-ba49e:user/release-keys'. All base fields from device-builds.md match verbatim.
  - [https://www.phonecopy.com/en/phones/view/motorola_moto_g54_5g](https://www.phonecopy.com/en/phones/view/motorola_moto_g54_5g) — Independently confirms retail XT2343 Android 15 V1TD35H.83-20-5 bootloader 'mbm-3.1-cancunf_g_vext-5cbf37-v1td35h.83-20-5-c7172e' and cancunf_g_sys/cancunf (mt6855/cancunf).
- **soc gpu hal**
  - [https://raw.githubusercontent.com/Perspective2077/device_motorola_cancunf/sixteen-qpr2/init/init.cancunf.sku.rc](https://raw.githubusercontent.com/Perspective2077/device_motorola_cancunf/sixteen-qpr2/init/init.cancunf.sku.rc) — Stock cancunf init script: for all XT2343-1..5 SKUs sets ro.vendor.soc.manufacturer='Mediatek', ro.vendor.soc.model='MT6855V/AZA', ro.vendor.soc.model.external_name='MT6855G', ro.vendor.soc.model.part_name='MT6855G'.
  - [https://dumps.tadiphone.dev/dumps/motorola/cancunf/plain/vendor/etc/init/chipinfo_init.rc?h=user-15-V1TD35H.83-20-5-c7172e-release-keys](https://dumps.tadiphone.dev/dumps/motorola/cancunf/plain/vendor/etc/init/chipinfo_init.rc?h=user-15-V1TD35H.83-20-5-c7172e-release-keys) — Exact dump init script propagates MediaTek SoC props at post-fs-data: 'setprop ro.soc.model ${ro.vendor.soc.model}' and 'setprop ro.soc.manufacturer ${ro.vendor.soc.manufacturer}' once ro.vendor.soc.model_ready=1.
  - [https://raw.githubusercontent.com/hanthor/cancunn-device-port/main/logs/cancunn_props.txt](https://raw.githubusercontent.com/hanthor/cancunn-device-port/main/logs/cancunn_props.txt) — Same MT6855 Motorola Android 15 GRF runtime (sibling cancunn, XT2415-1) confirms the effective runtime values produced by chipinfo: ro.soc.manufacturer=[Mediatek], ro.soc.model=[MT6855V/AZA], ro.hardware.egl=[meow], ro.hardware.vulkan=[mtk], ro.hardware.gralloc=[common], ro.sf.lcd_density=[400].
  - [https://deviceinfohw.ru/devices/item.php?item=112184](https://deviceinfohw.ru/devices/item.php?item=112184) — Real moto g54 5G (cancunf_g_sysen) Android 15 (API 35) report: GPU_VENDOR=Imagination Technologies, GPU_MODEL='PowerVR B-Series BXM-8-256' (GLES GL_RENDERER), GPU_VERSION='3.2 build 1.15@6133110', CORES=8 (2x Cortex-A78 + 6x Cortex-A55), RESOLUTION=2400x1080.
  - [https://vulkan.gpuinfo.org/displayreport.php?id=42175](https://vulkan.gpuinfo.org/displayreport.php?id=42175) — Real Android 15 Motorola cancunf-family Vulkan capture (moto g64 5G, same V1TD35H.83-20-5 branch incremental a8c92-2b8bb0): deviceName='PowerVR BXM-8-256', driverName='PowerVR B-Series Vulkan Driver', driverInfo='1.15@6133110' (identical driver build 6133110 to the GLES capture).
  - [https://en-us.support.motorola.com/app/answers/detail/a_id/175766/~/moto-g54-5g---specyfikacje](https://en-us.support.motorola.com/app/answers/detail/a_id/175766/~/moto-g54-5g---specyfikacje) — Official Motorola moto g54 5G specifications: MediaTek Dimensity 7020 octa-core 2.2 GHz with IMG BXM-8-256 GPU, Full HD+ (2400 x 1080) 120 Hz 6.5-inch display -> portrait screenW=1080, screenH=2400, cpuCores=8.
- **bootloader baseband kernel**
  - [https://github.com/MotorolaMobilityLLC/kernel-mtk/releases/tag/MMI-V1TD35H.83-20-5](https://github.com/MotorolaMobilityLLC/kernel-mtk/releases/tag/MMI-V1TD35H.83-20-5) — Official Motorola GPL kernel tag MMI-V1TD35H.83-20-5 (commit b56f3176ccbaa693fb9b5d3db0a7e61954392770) Makefile sets VERSION=5, PATCHLEVEL=10, SUBLEVEL=218.
  - [https://dumps.tadiphone.dev/dumps/motorola/cancunf/plain/boot/kernel?h=user-15-V1TD35H.83-20-5-c7172e-release-keys](https://dumps.tadiphone.dev/dumps/motorola/cancunf/plain/boot/kernel?h=user-15-V1TD35H.83-20-5-c7172e-release-keys) — Embedded linux_banner in the exact dump's boot/kernel: 'Linux version 5.10.218-android12-9-00041-g124993efd06e-ab12385094 (build-user@build-host) (Android (7284624, based on r416183b) clang version 12.0.5 ...) #1 SMP PREEMPT Mon Sep 16 20:00:18 UTC 2024'. Gives verbatim kernel.osrelease and kernel.version for this exact build.

### 17. motorola edge 60 fusion (motorola edge 60 fusion)

**Identity:** `motorola/scout_g_sys/scout`<br>
**Build:** `V2VC35.33-55-5` / `ba384-f96685`<br>
**Security patch:** `2025-03-01`<br>
**Fingerprint:** `motorola/scout_g_sys/scout:15/V2VC35.33-55-5/ba384-f96685:user/release-keys`

| Runtime/hardware field | Value |
|---|---|
| SoC | Mediatek / MT6878 |
| GPU | ARM / Mali-G615 MC2 |
| EGL / Vulkan | meow / mali |
| Display | 1220 x 2712 @ 450 dpi |
| CPU cores | 8 |
| Memory (KiB) | unresolved |
`props` entries: 36.

**Unresolved / verification limits:**

- memoryKb: set to 0. No /proc/meminfo MemTotal or Android totalMem capture was found for scout V2VC35.33-55-5 (8GB/12GB SKUs exist; no nominal RAM calculation was made).
- props.gsm.version.baseband: marked `absent` (direct-evidence rule). The exact XT2503-1 RETBR V2VC35.33-55-5 firmware page (StockRom) lists Modem Version 'MT6878M_NR17.RC.MP.V18.6.P61.02.126R' (also shared with XT2505-3), but no runtime gsm.version.baseband capture on XT2503-x was found to confirm single vs dual-SIM comma formatting.

**Notes:**

- All 12 base fields from HideMyDevice/docs/device-builds.md (#17) match the exact dump and the XT2503-1 RETBR firmware page verbatim; none were altered. Top-level 'fingerprint' is set explicitly to the canonical documented value.
- Variant discipline: device-builds.md cited StockRom/Lolinet XT2505-3 (Edge 60) alongside the dump. We verified the exact XT2503-1 RETBR V2VC35.33-55-5 package page and the dump's SKU props (XT2505-x rewrites model to 'motorola edge 60'; base dump stays 'motorola edge 60 fusion'), so no XT2505-only model properties were mixed in.
- Compound Motorola IDs preserved: runtime V2VC35.33-55-5 / ba384-f96685; system/system_ext/product fingerprints use V2VC35M.33-55-5 / f96685; vendor/odm/bootimage/vendor_dlkm/system_dlkm keep Android 14 GRF V2VC35.33-55-5 / ba384.
- 64-bit-only userspace verified in the Android 15 dump (ro.zygote=zygote64, abilist=arm64-v8a, abilist32 empty), matching later scout releases.
- ro.build.description includes ' MV-227' from the official XT2503-1 SW Version string.

**Sources by field group:**

- **base fields and partitions**
  - [https://dumps.tadiphone.dev/dumps/motorola/scout/plain/system/system/build.prop?h=user-15-V2VC35.33-55-5-ba384-release-keys](https://dumps.tadiphone.dev/dumps/motorola/scout/plain/system/system/build.prop?h=user-15-V2VC35.33-55-5-ba384-release-keys) — Exact dump: ro.product.system.brand=motorola, model='motorola edge 60 fusion', name=scout_g_sys, device=scout; release 15 / sdk 35, patch 2025-03-01; ro.build.date='Mon Mar 17 09:20:57 CDT 2025', ro.build.date.utc=1742221257, ro.build.host=ilclbld214, ro.build.user=hudsoncm; ro.system.build.fingerprint=motorola/scout_g_sys/scout:15/V2VC35M.33-55-5/f96685:user/release-keys (M suffix + f96685).
  - [https://dumps.tadiphone.dev/dumps/motorola/scout/plain/vendor/build.prop?h=user-15-V2VC35.33-55-5-ba384-release-keys](https://dumps.tadiphone.dev/dumps/motorola/scout/plain/vendor/build.prop?h=user-15-V2VC35.33-55-5-ba384-release-keys) — Exact dump (later scout_g_vext block overrides earlier mgvi_64_ww_armv82/common block): ro.product.board=scout, ro.board.platform=mt6878, ro.vendor.build.fingerprint=motorola/scout_g_vext/scout:14/V2VC35.33-55-5/ba384:user/release-keys (release 14, sdk 34), ro.vendor.build.date.utc=1742225589, ro.product.first_api_level=35 (ro.board.first_api_level=34), ro.sf.lcd_density=450 (overrides 480 in the generic mgvi block), ro.hardware.egl=meow, ro.hardware.vulkan=mali, ro.hardware.gralloc=common, ro.zygote=zygote64, 64-bit-only ABIs (abilist=arm64-v8a, abilist32 empty).
  - [https://dumps.tadiphone.dev/dumps/motorola/scout/plain/product/etc/build.prop?h=user-15-V2VC35.33-55-5-ba384-release-keys](https://dumps.tadiphone.dev/dumps/motorola/scout/plain/product/etc/build.prop?h=user-15-V2VC35.33-55-5-ba384-release-keys) — Exact dump: ro.product.product.model='motorola edge 60 fusion', name=scout_g_sys; ro.product.build.fingerprint=motorola/scout_g_sys/scout:15/V2VC35M.33-55-5/f96685:user/release-keys; ro.build.characteristics=default; ro.product.soc.mkt_name='MediaTek Dimensity 7300'. system_ext/etc/build.prop carries the same 15/V2VC35M.33-55-5/f96685 fingerprint.
  - [https://dumps.tadiphone.dev/dumps/motorola/scout/plain/init_boot/ramdisk/system/etc/ramdisk/build.prop?h=user-15-V2VC35.33-55-5-ba384-release-keys](https://dumps.tadiphone.dev/dumps/motorola/scout/plain/init_boot/ramdisk/system/etc/ramdisk/build.prop?h=user-15-V2VC35.33-55-5-ba384-release-keys) — Exact dump: ro.bootimage.build.fingerprint=motorola/scout_g_vext/scout:14/V2VC35.33-55-5/ba384:user/release-keys (release 14, sdk 34). odm/etc/build.prop, vendor_dlkm/etc/build.prop and system_dlkm/etc/build.prop carry the same 14/V2VC35.33-55-5/ba384 fingerprint and release=14.
  - [https://www.stockrom.net/2025/05/xt2503-1-retbr-os15-v2vc35-33-55-5.html](https://www.stockrom.net/2025/05/xt2503-1-retbr-os15-v2vc35-33-55-5.html) — Direct Edge 60 Fusion (XT2503-1, NOT Edge 60 XT2505) RETBR firmware page for V2VC35.33-55-5: SW Version 'scout_g_sys-user 15 V2VC35.33-55-5 ba384-f96685 release-keys MV-227', MBM Version 'MBM-3.1-scout-9c1ed7-V2VC35.33-55-5-ba384', SW Display Build ID 'V2VC35.33-55-5', Build Fingerprint 'motorola/scout_g_sys/scout:15/V2VC35.33-55-5/ba384-f96685:user/release-keys'. Confirms all base fields on the exact XT2503-1 variant.
  - [https://dumps.tadiphone.dev/dumps/motorola/scout/plain/product/etc/motorola/props/hardware.sku.XT2505-3.prop?h=user-15-V2VC35.33-55-5-ba384-release-keys](https://dumps.tadiphone.dev/dumps/motorola/scout/plain/product/etc/motorola/props/hardware.sku.XT2505-3.prop?h=user-15-V2VC35.33-55-5-ba384-release-keys) — Variant separation proof: XT2505-x SKU props override ro.product.model to 'motorola edge 60', whereas the base product/build.prop model is 'motorola edge 60 fusion' (XT2503-x, e.g. hardware.sku.XT2503-2.prop only sets Dimensity 7400 marketing name). PhoneCopy also confirms 'motorola edge 60 fusion: scout_g_sys/scout' on V2VC35.33-55-5.
- **soc gpu hal**
  - [https://dumps.tadiphone.dev/dumps/motorola/scout/plain/vendor/etc/init/chipinfo_init.rc?h=user-15-V2VC35.33-55-5-ba384-release-keys](https://dumps.tadiphone.dev/dumps/motorola/scout/plain/vendor/etc/init/chipinfo_init.rc?h=user-15-V2VC35.33-55-5-ba384-release-keys) — Exact dump init script runs /vendor/bin/chipinfo and then sets 'ro.soc.model=${ro.vendor.soc.model}' and 'ro.soc.manufacturer=${ro.vendor.soc.manufacturer}'.
  - [https://dumps.tadiphone.dev/dumps/motorola/scout/plain/vendor/bin/chipinfo?h=user-15-V2VC35.33-55-5-ba384-release-keys](https://dumps.tadiphone.dev/dumps/motorola/scout/plain/vendor/bin/chipinfo?h=user-15-V2VC35.33-55-5-ba384-release-keys) — Exact dump script reads /sys/devices/soc0/family and /sys/devices/soc0/soc_id (exported by vendor_boot mtk-socinfo.ko with family 'Mediatek' from the DTS model). The exact dump's vendor_boot/dts/01_dtbdump_MT6878.dts has model = "MT6878" and compatible = "mediatek,MT6878".
  - [https://raw.githubusercontent.com/motorola-scout/android_device_motorola_scout/lineage-24.0/vendor.prop](https://raw.githubusercontent.com/motorola-scout/android_device_motorola_scout/lineage-24.0/vendor.prop) — Scout (XT2503) device tree corroborates ro.soc.manufacturer=Mediatek, ro.soc.model=MT6878, ro.sf.lcd_density=450, ro.hardware.vulkan=mali, ro.hardware.gralloc=common (note: LineageOS overrides stock ro.hardware.egl=meow to mali; this preset keeps the stock dump's 'meow').
  - [https://deviceinfohw.ru/devices/item.php?item=118838](https://deviceinfohw.ru/devices/item.php?item=118838) — Real motorola edge 60 fusion (scout_g_sysn) Android 15 (API 35) report: GPU_VENDOR=ARM, GPU_MODEL=Mali-G615 MC2 (GLES GL_RENDERER), GPU_VERSION='3.2 v1.r44p1-01eac0.148b774f93332d7e562320793fb6c4c9', CORES=8 (4x Cortex-A78 @2.50GHz + 4x Cortex-A55 @2.00GHz), RESOLUTION=2712x1220. Corroborated by Geekbench Vulkan 'Mali-G615 MC2'.
  - [https://en-emea.support.motorola.com/app/answers/detail/a_id/184937/~/specifications---motorola-edge-60-fusion](https://en-emea.support.motorola.com/app/answers/detail/a_id/184937/~/specifications---motorola-edge-60-fusion) — Official Motorola Edge 60 Fusion specifications: 6.67-inch 1.5K pOLED quad-curved display, Super HD+ (2712 x 1220) 446 ppi, 120 Hz -> portrait screenW=1220, screenH=2712 (446 ppi physical panel pairs with 450 dpi Android density from the exact vendor/build.prop).
- **bootloader baseband kernel**
  - [https://dumps.tadiphone.dev/dumps/motorola/scout/plain/boot/kernel?h=user-15-V2VC35.33-55-5-ba384-release-keys](https://dumps.tadiphone.dev/dumps/motorola/scout/plain/boot/kernel?h=user-15-V2VC35.33-55-5-ba384-release-keys) — Decompressed GKI kernel image from the exact V2VC35.33-55-5 dump contains '6.1.115-android14-11-g6b18f0b574ab-ab12901745' and linux_banner tail ') #1 SMP PREEMPT Fri Jan 10 22:12:05 UTC 2025' (vendor_boot modules also carry 6.1.115-android14-11 vermagic). This avoids mixing newer 6.1.124/6.1.128 kernels reported on later scout builds.

### 18. Nothing Phone (1) (A063)

**Identity:** `Nothing/Spacewar/Spacewar`<br>
**Build:** `AQ3A.240929.001` / `2512191652`<br>
**Security patch:** `2025-12-01`<br>
**Fingerprint:** `Nothing/Spacewar/Spacewar:15/AQ3A.240929.001/2512191652:user/release-keys`

| Runtime/hardware field | Value |
|---|---|
| SoC | QTI / SM7325 |
| GPU | Qualcomm / Adreno (TM) 642L |
| EGL / Vulkan | adreno / adreno |
| Display | 1080 x 2400 @ 420 dpi |
| CPU cores | 8 |
| Memory (KiB) | unresolved |
`props` entries: 40.

**Unresolved / verification limits:**

- memoryKb: set to 0. The exact Global Spacewar 2512191652 getprop capture has no /proc/meminfo MemTotal or Android totalMem. Signal #14590 reports 'totalMem: 7258.08 MiB', but that reading is rounded to 2-decimal MiB and comes from a different regional variant ('Product : SpacewarEEA', not Global 'Spacewar'), so it is kept only as unapplied reference evidence and not used.
- props.kernel.osrelease and props.kernel.version: left unset for build 2512191652. The kernel changed across Nothing OS 3.2: the exact tadiphone boot/kernel for 2509261631 (Sep 2025) is '5.4.274-qgki-g4670d6bdb795 #1 SMP PREEMPT Fri Sep 26 17:09:45 CST 2025', whereas 2602061016 (Feb 2026, nextcloud/notes-android#3104) and 2606181045 (Jun 2026) report '5.4.289-qgki-g49c0dcb3dc63'. getprop only reports ro.kernel.version=5.4, so neither neighboring build's kernel was copied onto 2512191652.
- vendor_dlkm and system_dlkm: their build properties are not present in the getprop capture or tadiphone spacewar dump. Both partitions are `passthrough`, not `absent`; no identities, releases or fingerprints are synthesized.

**Notes:**

- All 12 base fields from HideMyDevice/docs/device-builds.md (#18) match the exact Global getprop capture verbatim; none were altered. Top-level 'fingerprint' is set explicitly to the canonical documented value.
- Exact variant preserved: Global 'Spacewar' (name=Spacewar, no EEA suffix) from the base getprop. Some 2512191652 units in the wild run the European 'SpacewarEEA' product (e.g. Signal #14590); we do not mix that variant in.
- memoryKb is 0: Signal #14590 explicitly reports 'Product : SpacewarEEA' (a different regional variant from the Global 'Spacewar' preset) and its 'totalMem: 7258.08 MiB' is rounded to 2-decimal MiB. The Signal report is retained in evidence strictly as an unapplied reference cross-check for SoC/screen/ABIs, and its memory reading is not applied to this Global variant.
- GRF split pinned in props: qssi Android 15 (AQ3A.240929.001) for system/system_ext/product with NSSI/qssi partition identity, and launch-era Android 11 (RKQ1.230824.001, vendor security patch 2025-05-05) for vendor/odm/bootimage.

**Sources by field group:**

- **base fields and partitions**
  - [https://raw.githubusercontent.com/mouseos/ota-archive/main/OTA/Google/nothing/a063/getprop/4d45ed46af06a328.json](https://raw.githubusercontent.com/mouseos/ota-archive/main/OTA/Google/nothing/a063/getprop/4d45ed46af06a328.json) — Exact stock Global getprop capture of build 2512191652 (Nothing OS 3.2 V3.2-251219-1652): brand=Nothing, manufacturer=Nothing, model=A063, name=Spacewar, device=Spacewar, board=Spacewar, platform=lahaina, hardware=qcom, buildId=AQ3A.240929.001, incremental=2512191652, patch=2025-12-01, release=15, sdk=35, fingerprint=Nothing/Spacewar/Spacewar:15/AQ3A.240929.001/2512191652:user/release-keys, bootloader=00872-LAHAINA-2.487493.1. All base fields from device-builds.md match verbatim.
  - [https://raw.githubusercontent.com/mouseos/ota-archive/main/OTA/Google/nothing/a063/getprop/4d45ed46af06a328.json](https://raw.githubusercontent.com/mouseos/ota-archive/main/OTA/Google/nothing/a063/getprop/4d45ed46af06a328.json) — Partition split in the exact getprop: system/system_ext/product fingerprints = Nothing/qssi/qssi:15/AQ3A.240929.001/2512191652:user/release-keys; vendor/odm/bootimage fingerprints = Nothing/Spacewar/Spacewar:11/RKQ1.230824.001/2512191652:user/release-keys with ro.vendor.build.id=RKQ1.230824.001, ro.vendor.build.version.release=11, ro.vendor.build.security_patch=2025-05-05, ro.vendor.boot_security_patch=2025-05-05. Also ro.build.display.id=V3.2-251219-1652, ro.build.flavor=qssi-user, ro.build.product=qssi, ro.build.description='qssi-user 15 AQ3A.240929.001 2512191652 release-keys', ro.build.version.base_os empty.
  - [https://raw.githubusercontent.com/mouseos/ota-archive/main/OTA/Google/nothing/a063/getprop/4d45ed46af06a328.json](https://raw.githubusercontent.com/mouseos/ota-archive/main/OTA/Google/nothing/a063/getprop/4d45ed46af06a328.json) — QSSI partition identity in getprop: ro.product.{system,system_ext,product}.device=qssi, model=NSSI, name=qssi (while vendor/odm use Spacewar/A063/Spacewar); ro.product.brand_device_name='Nothing Phone (1)'.
  - [https://dumps.tadiphone.dev/dumps/nothing/spacewar/plain/vendor/build.prop?h=qssi-user-15-AQ3A.240929.001-2509261631-release-keys](https://dumps.tadiphone.dev/dumps/nothing/spacewar/plain/vendor/build.prop?h=qssi-user-15-AQ3A.240929.001-2509261631-release-keys) — Same Nothing OS 3.2 vendor/build.prop confirms ro.product.board=Spacewar, ro.board.platform=lahaina (distinct), ro.product.first_api_level=31 (ro.board.first_api_level=30), ro.vendor.build.version.release=11, ro.vendor.build.security_patch=2025-05-05, ro.hardware.egl=adreno, ro.hardware.vulkan=adreno, and bootimage fingerprint on 11/RKQ1.230824.001.
  - [https://github.com/spike0en/nothing_archive/releases/tag/Spacewar_V3.2-251219-1652](https://github.com/spike0en/nothing_archive/releases/tag/Spacewar_V3.2-251219-1652) — Official Nothing OS 3.2 Hotfix 4 release Spacewar_V3.2-251219-1652 (AQ3A.240929.001 / 2512191652) archived by spike0en/nothing_archive; matches Global build in getprop.
- **soc gpu hal**
  - [https://raw.githubusercontent.com/mouseos/ota-archive/main/OTA/Google/nothing/a063/getprop/4d45ed46af06a328.json](https://raw.githubusercontent.com/mouseos/ota-archive/main/OTA/Google/nothing/a063/getprop/4d45ed46af06a328.json) — ro.soc.manufacturer=QTI, ro.soc.model=SM7325 (also ro.product.cpu_info='778G+'), ro.hardware.egl=adreno, ro.hardware.vulkan=adreno (vulkan left blank = same as egl), ro.opengles.version=196610.
  - [https://deviceinfohw.ru/devices/item.php?item=126425](https://deviceinfohw.ru/devices/item.php?item=126425) — Real Nothing A063 (Spacewar) Android 15 (API 35) report: MODEL_NAME='Phone (1)', GPU_VENDOR=Qualcomm, GPU_MODEL='Adreno (TM) 642L', GPU_VERSION='3.2 V@0530.55 (GIT@923a446bf8, I23d7d7df15, 1725536844) (Date:09/05/24)', CORES=8 (1x 2.52GHz + 3x 2.40GHz Cortex-A78 + 4x 1.80GHz Cortex-A55), RESOLUTION=2400x1080.
  - [https://browser.geekbench.com/v6/compute/6086016](https://browser.geekbench.com/v6/compute/6086016) — Geekbench 6 Vulkan capture on Nothing Phone (1) (A063, Spacewar, Android 15): Vulkan Device Name='Adreno (TM) 642L', 8 CPU cores.
- **display memory cpu**
  - [https://github.com/signalapp/Signal-Android/issues/14590](https://github.com/signalapp/Signal-Android/issues/14590) — REFERENCE ONLY (NOT APPLIED to memoryKb): Signal Android sysinfo from a Nothing Phone (1) on build 2512191652, but explicitly from the European regional variant 'Product : SpacewarEEA' (not the Global 'Spacewar' variant of this preset). Reports SoC Manufacturer=QTI, SoC Model=SM7325, 'Screen : 1080x2400, xxhdpi (420), 120.00 hz', ABIs=arm64-v8a, armeabi-v7a, armeabi, and 'MemInfo : availMem: 1738.79 MiB, totalMem: 7258.08 MiB, threshold: 216.00 MiB, lowMemory: false'. That totalMem figure is rounded to 2-decimal MiB and belongs to a different regional variant, so it is not converted or used for memoryKb (kept 0).
  - [https://raw.githubusercontent.com/mouseos/ota-archive/main/OTA/Google/nothing/a063/getprop/4d45ed46af06a328.json](https://raw.githubusercontent.com/mouseos/ota-archive/main/OTA/Google/nothing/a063/getprop/4d45ed46af06a328.json) — ro.sf.lcd_density=420 and vendor.display.lcd_density=420 (exact Android properties), ro.build.characteristics=nosdcard, ro.zygote=zygote64_32. The capture contains no /proc/meminfo MemTotal or ActivityManager totalMem value (only physical boot DDR size ro.boot.ddr_size=8192), so memoryKb is left 0.
  - [https://raw.githubusercontent.com/LineageOS/android_device_nothing_Spacewar/lineage-22.2/BoardConfig.mk](https://raw.githubusercontent.com/LineageOS/android_device_nothing_Spacewar/lineage-22.2/BoardConfig.mk) — Official LineageOS Spacewar BoardConfig.mk sets TARGET_SCREEN_DENSITY := 420, corroborating 420 dpi.
- **build props abi baseband**
  - [https://raw.githubusercontent.com/mouseos/ota-archive/main/OTA/Google/nothing/a063/getprop/4d45ed46af06a328.json](https://raw.githubusercontent.com/mouseos/ota-archive/main/OTA/Google/nothing/a063/getprop/4d45ed46af06a328.json) — ro.build.date='Fri Dec 19 16:52:41 CST 2025', ro.build.date.utc=1766134361, ro.vendor.build.date.utc=1766135414, ro.build.host=NTSV-D7MTNT3, ro.build.user=nothing, ro.product.first_api_level=31, gsm.version.baseband='MPSS.HI.4.3.3-00781-LC_ALL_PACK-1.128750.5.137944.3', ro.product.cpu.abilist=arm64-v8a,armeabi-v7a,armeabi, abilist64=arm64-v8a, abilist32=armeabi-v7a,armeabi.
  - [https://raw.githubusercontent.com/derekross/omamobile/main/device/spacewar/NOTES.md](https://raw.githubusercontent.com/derekross/omamobile/main/device/spacewar/NOTES.md) — Independent stock Android 15 Spacewar adb capture (locked retail): ro.soc.model=SM7325, 8 CPU cores (4x A55 + 4x A78), 8GB RAM (ro.boot.ddr_size 8192), bootloader 00872-LAHAINA-2.487493.1, vendor/boot fingerprints still on Android 11 RKQ1.230824.001.

### 19. Xperia 1 VII (XQ-FS54)

**Identity:** `Sony/XQ-FS54_EEA/XQ-FS`<br>
**Build:** `71.0.A.2.22` / `071000A002002201750861542`<br>
**Security patch:** `2025-04-01`<br>
**Fingerprint:** `Sony/XQ-FS54_EEA/XQ-FS:15/71.0.A.2.22/071000A002002201750861542:user/release-keys`

| Runtime/hardware field | Value |
|---|---|
| SoC | QTI / unresolved |
| GPU | Qualcomm / Adreno (TM) 830 |
| EGL / Vulkan | adreno / adreno |
| Display | 1080 x 2340 @ 400 dpi |
| CPU cores | 8 |
| Memory (KiB) | unresolved |
`props` entries: 34.

**Unresolved / verification limits:**

- memoryKb: set to 0. No /proc/meminfo MemTotal or Android totalMem capture was found for XQ-FS54 71.0.A.2.22 (12GB LPDDR5X hardware; Geekbench AI 489436 on a later Android 16 build reports 10.90 GB usable, but no exact kB MemTotal for 71.0.A.2.22 was verified).
- socModel: `ro.soc.model` is `passthrough`, not exact-empty. vendor/build.prop sets ro.soc.manufacturer=QTI, but ro.soc.model does not appear in any pdx256 partition build.prop, customization config.prop or init .rc in the dump, and no pdx256 getprop capture was found. Qualcomm's part number for platform 'sun' is SM8750 (as reported on same-platform SM-S938B, and Sony's prior XQ-DQ54 reports SM8550), but it was not inferred from the SoC.
- props.kernel.version (#1 SMP PREEMPT ...): left unset; 6.6.56 is confirmed for 71.0.A.2.22 (XDA) and the full GKI string comes from the Android 15 XQ-FS54 deviceinfohw report, but the exact build timestamp string was not found.
- bootimage: not present in the pdx256 dump (no unpacked boot/init_boot ramdisk build.prop). The whole partition is `passthrough`, not `absent`, and no EEA bootimage identity or fingerprint is synthesized.

**Notes:**

- All 12 base fields from HideMyDevice/docs/device-builds.md (#19) match the exact EEA dump verbatim; none were altered. Top-level 'fingerprint' is set explicitly to the canonical documented value.
- Exact EEA variant preserved (XQ-FS54 / XQ-FS54_EEA / GLOBALEEA-A4); XQ-FS72 (Global), XQ-FS44, SO-51F and SOG15 customizations were not mixed in.
- Sony SSSI partition split pinned in props: ro.build.fingerprint/display.id/description/host/user come from the final oem/etc/customization/config.prop overlay (host=BuildHost, user=BuildUser), while partition build fingerprints retain their SSSI/QSSI/SHIMANTO build IDs (AQ3A.241126.002, QSSI-15.2.0-REL-250405-1707 / SHIMANTO-1.0.0-REL-250402-1707).
- Runtime-effective partition identities: AOSP loads product last and applies its 'import /oem/etc/customization/config.prop *', so system, system_ext, product, vendor and odm are rewritten at runtime to the EEA top-level identity Sony / XQ-FS54 / XQ-FS54_EEA / XQ-FS. Their base build.prop values (qssi_64/Sssi_64/sssi_64, Product_pdx256_generic, Systemext_pdx256_generic, pdx256/Pdx256) are therefore NOT pinned in props (kept in partition_identities evidence marked NOT APPLIED TO RUNTIME PROFILE), letting DeviceProfile emit the effective EEA identity directly. Only vendor_dlkm and system_dlkm survive the OEM overlay as Sony / pdx256 / Pdx256 / pdx256 at runtime, so just those two partitions' identity overrides remain in props.
- ro.build.date preserves the exact double space in 'Sun Apr  6 03:50:14 JST 2025'. 64-bit-only userspace verified (ro.zygote=zygote64, abilist=arm64-v8a, abilist32 empty).

**Sources by field group:**

- **base fields and partitions**
  - [https://dumps.tadiphone.dev/dumps/sony/pdx256/plain/oem/etc/customization/config.prop?h=sssi_64-user-15-AQ3A.241126.002-QSSI-15.2.0-REL-250405-1707-release-keys](https://dumps.tadiphone.dev/dumps/sony/pdx256/plain/oem/etc/customization/config.prop?h=sssi_64-user-15-AQ3A.241126.002-QSSI-15.2.0-REL-250405-1707-release-keys) — Exact EEA customization overlay imported last by product/etc/build.prop: ro.semc.product.model=XQ-FS54, ro.product.model=XQ-FS54, ro.product.name=XQ-FS54_EEA across partitions, ro.build.product=XQ-FS, ro.product.device=XQ-FS, ro.build.version.incremental=071000A002002201750861542 (and all partition incrementals), ro.build.fingerprint=Sony/XQ-FS54_EEA/XQ-FS:15/71.0.A.2.22/071000A002002201750861542:user/release-keys, ro.build.display.id='71.0.A.2.22 release-keys', ro.build.description='XQ-FS54_EEA-user 15 71.0.A.2.22 071000A002002201750861542 release-keys', ro.build.host=BuildHost, ro.build.user=BuildUser, ro.oem.build.date='Sun Apr  6 03:50:14 JST 2025' (utc 1743879014), ro.semc.version.sw_variant=GLOBALEEA-A4. All base fields from device-builds.md match verbatim.
  - [https://dumps.tadiphone.dev/dumps/sony/pdx256/plain/system/system/build.prop?h=sssi_64-user-15-AQ3A.241126.002-QSSI-15.2.0-REL-250405-1707-release-keys](https://dumps.tadiphone.dev/dumps/sony/pdx256/plain/system/system/build.prop?h=sssi_64-user-15-AQ3A.241126.002-QSSI-15.2.0-REL-250405-1707-release-keys) — Exact dump: ro.build.id=71.0.A.2.22, ro.build.date='Sun Apr  6 03:50:14 JST 2025' (double space after Apr), ro.build.date.utc=1743879014, patch 2025-04-01, release 15 / sdk 35, ro.build.version.base_os empty, ro.build.flavor=sssi_64-user; QSSI system fingerprint Sony/sssi_64/qssi_64:15/AQ3A.241126.002/QSSI-15.2.0-REL-250405-1707:user/release-keys; 64-bit-only ABIs (arm64-v8a, abilist32 empty).
  - [https://dumps.tadiphone.dev/dumps/sony/pdx256/plain/vendor/build.prop?h=sssi_64-user-15-AQ3A.241126.002-QSSI-15.2.0-REL-250405-1707-release-keys](https://dumps.tadiphone.dev/dumps/sony/pdx256/plain/vendor/build.prop?h=sssi_64-user-15-AQ3A.241126.002-QSSI-15.2.0-REL-250405-1707-release-keys) — Exact dump: ro.product.board=sun, ro.board.platform=sun, ro.soc.manufacturer=QTI, ro.vendor.build.id=71.0.A.2.22, ro.vendor.build.fingerprint=Sony/pdx256/pdx256:15/AQ3A.241126.002/SHIMANTO-1.0.0-REL-250402-1707:user/release-keys (release 15, sdk 35), ro.vendor.build.date.utc=1743617274, ro.product.first_api_level=35, ro.sf.lcd_density=400, ro.hardware.egl=adreno, ro.hardware.vulkan=adreno, ro.hwui.use_vulkan=true, ro.zygote=zygote64, ro.bionic.2nd_arch empty.
  - [https://dumps.tadiphone.dev/dumps/sony/pdx256/plain/product/etc/build.prop?h=sssi_64-user-15-AQ3A.241126.002-QSSI-15.2.0-REL-250405-1707-release-keys](https://dumps.tadiphone.dev/dumps/sony/pdx256/plain/product/etc/build.prop?h=sssi_64-user-15-AQ3A.241126.002-QSSI-15.2.0-REL-250405-1707-release-keys) — Exact dump: imports /oem/etc/customization/config.prop last; ro.product.build.fingerprint=Sony/product_pdx256_generic/qssi_64:15/AQ3A.241126.002/QSSI-15.2.0-REL-250405-1707:user/release-keys; ro.build.characteristics=default. system_ext/etc/build.prop has Sony/systemext_pdx256_generic/qssi_64:15/AQ3A.241126.002/QSSI-15.2.0-REL-250405-1707:user/release-keys; odm, vendor_dlkm and system_dlkm build.prop all carry Sony/pdx256/pdx256:15/AQ3A.241126.002/SHIMANTO-1.0.0-REL-250402-1707:user/release-keys.
  - [https://dumps.tadiphone.dev/dumps/sony/pdx256/plain/odm/etc/build.prop?h=sssi_64-user-15-AQ3A.241126.002-QSSI-15.2.0-REL-250405-1707-release-keys](https://dumps.tadiphone.dev/dumps/sony/pdx256/plain/odm/etc/build.prop?h=sssi_64-user-15-AQ3A.241126.002-QSSI-15.2.0-REL-250405-1707-release-keys) — Exact dump: ro.vendor.display.panel_resolution=1080,2340 (exact panel resolution in portrait orientation) and ro.odm.build.fingerprint=Sony/pdx256/pdx256:15/AQ3A.241126.002/SHIMANTO-1.0.0-REL-250402-1707:user/release-keys.
- **partition identities**
  - [https://dumps.tadiphone.dev/dumps/sony/pdx256/plain/system/system/build.prop?h=sssi_64-user-15-AQ3A.241126.002-QSSI-15.2.0-REL-250405-1707-release-keys](https://dumps.tadiphone.dev/dumps/sony/pdx256/plain/system/system/build.prop?h=sssi_64-user-15-AQ3A.241126.002-QSSI-15.2.0-REL-250405-1707-release-keys) — BASE BUILD.PROP ONLY — NOT APPLIED TO RUNTIME PROFILE: system/system/build.prop declares ro.product.system.brand=Sony, ro.product.system.manufacturer=Sony, ro.product.system.device=qssi_64, ro.product.system.model=Sssi_64, ro.product.system.name=sssi_64, but the later product/etc/build.prop import of /oem/etc/customization/config.prop overwrites them at runtime to Sony / XQ-FS54 / XQ-FS54_EEA / XQ-FS (matching DeviceProfile's top-level fan-out), so no system identity overrides are set in props.
  - [https://dumps.tadiphone.dev/dumps/sony/pdx256/plain/system_ext/etc/build.prop?h=sssi_64-user-15-AQ3A.241126.002-QSSI-15.2.0-REL-250405-1707-release-keys](https://dumps.tadiphone.dev/dumps/sony/pdx256/plain/system_ext/etc/build.prop?h=sssi_64-user-15-AQ3A.241126.002-QSSI-15.2.0-REL-250405-1707-release-keys) — BASE BUILD.PROP ONLY — NOT APPLIED TO RUNTIME PROFILE: system_ext/etc/build.prop declares ro.product.system_ext.brand=Sony, ro.product.system_ext.manufacturer=Sony, ro.product.system_ext.device=qssi_64, ro.product.system_ext.model=Systemext_pdx256_generic, ro.product.system_ext.name=systemext_pdx256_generic; overwritten at runtime by the oem/etc/customization/config.prop import to Sony / XQ-FS54 / XQ-FS54_EEA / XQ-FS, so not pinned in props.
  - [https://dumps.tadiphone.dev/dumps/sony/pdx256/plain/product/etc/build.prop?h=sssi_64-user-15-AQ3A.241126.002-QSSI-15.2.0-REL-250405-1707-release-keys](https://dumps.tadiphone.dev/dumps/sony/pdx256/plain/product/etc/build.prop?h=sssi_64-user-15-AQ3A.241126.002-QSSI-15.2.0-REL-250405-1707-release-keys) — BASE BUILD.PROP ONLY — NOT APPLIED TO RUNTIME PROFILE: product/etc/build.prop declares ro.product.product.brand=Sony, ro.product.product.manufacturer=Sony, ro.product.product.device=qssi_64, ro.product.product.model=Product_pdx256_generic, ro.product.product.name=product_pdx256_generic before its trailing 'import /oem/etc/customization/config.prop *', which overwrites them at runtime to Sony / XQ-FS54 / XQ-FS54_EEA / XQ-FS, so not pinned in props.
  - [https://dumps.tadiphone.dev/dumps/sony/pdx256/plain/vendor/build.prop?h=sssi_64-user-15-AQ3A.241126.002-QSSI-15.2.0-REL-250405-1707-release-keys](https://dumps.tadiphone.dev/dumps/sony/pdx256/plain/vendor/build.prop?h=sssi_64-user-15-AQ3A.241126.002-QSSI-15.2.0-REL-250405-1707-release-keys) — BASE BUILD.PROP ONLY — NOT APPLIED TO RUNTIME PROFILE: vendor/build.prop declares ro.product.vendor.brand=Sony, ro.product.vendor.manufacturer=Sony, ro.product.vendor.device=pdx256, ro.product.vendor.model=Pdx256, ro.product.vendor.name=pdx256; overwritten at runtime by the oem/etc/customization/config.prop and odm customization imports to Sony / XQ-FS54 / XQ-FS54_EEA / XQ-FS, so not pinned in props.
  - [https://dumps.tadiphone.dev/dumps/sony/pdx256/plain/odm/etc/build.prop?h=sssi_64-user-15-AQ3A.241126.002-QSSI-15.2.0-REL-250405-1707-release-keys](https://dumps.tadiphone.dev/dumps/sony/pdx256/plain/odm/etc/build.prop?h=sssi_64-user-15-AQ3A.241126.002-QSSI-15.2.0-REL-250405-1707-release-keys) — BASE BUILD.PROP ONLY — NOT APPLIED TO RUNTIME PROFILE: odm/etc/build.prop declares ro.product.odm.brand=Sony, ro.product.odm.manufacturer=Sony, ro.product.odm.device=pdx256, ro.product.odm.model=Pdx256, ro.product.odm.name=pdx256; overwritten at runtime by the oem/etc/customization/config.prop import to Sony / XQ-FS54 / XQ-FS54_EEA / XQ-FS, so not pinned in props.
  - [https://dumps.tadiphone.dev/dumps/sony/pdx256/plain/vendor_dlkm/etc/build.prop?h=sssi_64-user-15-AQ3A.241126.002-QSSI-15.2.0-REL-250405-1707-release-keys](https://dumps.tadiphone.dev/dumps/sony/pdx256/plain/vendor_dlkm/etc/build.prop?h=sssi_64-user-15-AQ3A.241126.002-QSSI-15.2.0-REL-250405-1707-release-keys) — APPLIED TO RUNTIME PROFILE: vendor_dlkm/etc/build.prop declares ro.product.vendor_dlkm.brand=Sony, ro.product.vendor_dlkm.manufacturer=Sony, ro.product.vendor_dlkm.device=pdx256, ro.product.vendor_dlkm.model=Pdx256, ro.product.vendor_dlkm.name=pdx256. Neither oem/etc/customization/config.prop nor odm customization rewrites vendor_dlkm, so these values survive at runtime and are pinned in props.
  - [https://dumps.tadiphone.dev/dumps/sony/pdx256/plain/system_dlkm/etc/build.prop?h=sssi_64-user-15-AQ3A.241126.002-QSSI-15.2.0-REL-250405-1707-release-keys](https://dumps.tadiphone.dev/dumps/sony/pdx256/plain/system_dlkm/etc/build.prop?h=sssi_64-user-15-AQ3A.241126.002-QSSI-15.2.0-REL-250405-1707-release-keys) — APPLIED TO RUNTIME PROFILE: system_dlkm/etc/build.prop declares ro.product.system_dlkm.brand=Sony, ro.product.system_dlkm.manufacturer=Sony, ro.product.system_dlkm.device=pdx256, ro.product.system_dlkm.model=Pdx256, ro.product.system_dlkm.name=pdx256. Neither oem/etc/customization/config.prop nor odm customization rewrites system_dlkm, so these values survive at runtime and are pinned in props.
  - [https://android.googlesource.com/platform/system/core/+/refs/heads/main/init/property_service.cpp](https://android.googlesource.com/platform/system/core/+/refs/heads/main/init/property_service.cpp) — Runtime precedence basis: AOSP LoadSystemProps loads system -> system_ext -> system_dlkm -> vendor -> vendor_dlkm -> odm -> product LAST, and LoadProperties overwrites earlier values with later ones ('Overriding previous property'). Because product/etc/build.prop ends with 'import /oem/etc/customization/config.prop *' (which sets ro.product.{system,vendor,odm,product,system_ext}.{model,name,device}=XQ-FS54/XQ-FS54_EEA/XQ-FS) and odm/etc/build.prop imports /odm/etc/customization/${ro.boot.hardware.sku}/config.prop (rewriting ro.product.vendor.*), the effective runtime identity for those five partitions is the EEA top-level identity (already emitted by DeviceProfile without overrides), while vendor_dlkm and system_dlkm keep pdx256/Pdx256/pdx256 at runtime.
- **soc gpu hal**
  - [https://deviceinfohw.ru/devices/item.php?item=127143](https://deviceinfohw.ru/devices/item.php?item=127143) — Real Sony XQ-FS54 (XQ-FS54_EEA) Android 15 (API 35) report: KERNEL=6.6.56-android15-8-g88c87bc8134f-ab13037546-4k, CPU=sm8750 (Snapdragon 8 Elite, 2x Oryon-V2 @4.32GHz + 6x @3.53GHz), CORES=8, RESOLUTION=2340x1080, GPU_VENDOR=Qualcomm, GPU_MODEL='Adreno (TM) 830' (GLES GL_RENDERER), GPU_VERSION='3.2 V@0800.39 (GIT@4316f069ec, I2417731fa9, 1745604389) (Date:04/25/25)', RAM=12 GB LPDDR5X.
  - [https://www.sony.com/permalink/product/Xperia-1-VII?locale=vi_VN](https://www.sony.com/permalink/product/Xperia-1-VII?locale=vi_VN) — Official Sony Xperia 1 VII product page confirms commercial name 'Xperia 1 VII' and Snapdragon 8 Elite chipset; Sony Help Guide (https://helpguide.sony.net/mobile/xperia-1m7/v1/en/) lists 'Model name: Xperia 1 VII, Software version: Android 15' for XQ-FS54/XQ-FS72.
  - [https://en.droidchart.com/sony/xperia-1-vii-9508](https://en.droidchart.com/sony/xperia-1-vii-9508) — XQ-FS54 (Xperia 1 VII) specifications corroborate 6.5-inch 1080 x 2340 display and octa-core Snapdragon 8 Elite CPU (screenW=1080, screenH=2340, cpuCores=8).
- **bootloader baseband kernel**
  - [https://xdaforums.com/t/lineageos-build-development-discussion.4747426](https://xdaforums.com/t/lineageos-build-development-discussion.4747426) — Xperia 1 VII (Shimanto, XQ-FS54) bring-up thread explicitly pairs '71.0.A.2.22 (Open Devices Archive posted June 13, 2025)' with 'Current Kernel Version: 6.6.56-aarch64' and Snapdragon 8 Elite.
  - [https://www.reddit.com/r/SonyXperia/comments/1ni9sqk/1_vii_android_16_is_here](https://www.reddit.com/r/SonyXperia/comments/1ni9sqk/1_vii_android_16_is_here) — Real XQ-FS54 user telemetry on 71.0.A.2.76 -> 71.1.A.2.68: 'Baseband still PAKALA_GEN_PACK-1.94596.32. Kernel still 6.6.56 (build date May).' Corroborates deviceinfohw item 127143's modem 'SS.DE.7.0.c3-00012-PAKALA_GEN_PACK-1.94596.32,SS.DE.7.0.c3-00012-PAKALA_GEN_PACK-1.94596.32' and kernel 6.6.56 on Android 15 XQ-FS54.

## Additional source-validated profiles

Profiles 20–27 come from fixed-commit `mouseos/ota-archive` runtime captures.
Their JSON source files are flat `dict[str, str]` getprop maps. The raw files,
SHA-256 hashes, key counts and core identity fields were checked independently.
The per-profile source URLs and hashes below make that evidence reproducible
without depending on temporary audit files.

Common rules for these eight profiles:

- Every partition uses a `passthrough` policy and only raw-supported identity or
  build properties become exact `props`. This deliberately prevents any
  unsupported partition fan-out. Missing evidence never becomes an absence claim.
- Memory, battery, storage and unresolved `gpu.*` fields are explicit
  `passthrough`. GPU names are not inferred from commercial SoC specifications or
  a different build. WebView leaves its GPU patch disabled for those profiles.
- Screen modes and CPU counts use the exact runtime property when available or
  the documented model-specific hardware source recorded in the audit.
- No unit identifiers, SIM/locale customizations, user-selected density,
  launcher, forced-software-GLES flag or unlocked/AVB state is imported as a
  device preset value.
- `ro.build.version.sdk_full` remains absent on Android 15. Kernel banner,
  bootimage and unobserved DLKM properties remain passthrough unless the exact
  evidence listed below exists.

### 20. Natural AI Phone (BGX5)

**Build:** `AQ3A.250728.001` / `202603010850`<br>
**Fingerprint:** `Brain/NaturalAIPhone/NaturalAIPhone:15/AQ3A.250728.001/202603010850:user/release-keys`

- SoftBank Japan retail identity is corroborated by the official Natural AI Phone
  announcement and update notice. Do not confuse the captured unit's unlocked
  state or `persist.sys.force_sw_gles=1` with build identity.
- Product/system/system_ext use the exact `qssi_64` identity. Vendor, ODM and
  vendor_dlkm retain GRF 14
  `Brain/NaturalAIPhone/NaturalAIPhone:14/UKQ1.250811.001/ubuntu03010806:user/release-keys`
  and their own dates/metadata. Bootimage, system_dlkm without an exported
  fingerprint and odm_dlkm remain passthrough.
- Source: [fixed-commit BGX5 getprop](https://raw.githubusercontent.com/mouseos/ota-archive/b740ea41912737b3c53dc3aa3b2d1225ceaeb7dd/OTA/Google/brain/bgx5/getprop/d32e25bc4e1fb7e4.json),
  834 keys, SHA-256 `d2be26032184ed0c9460137519b48ae86e98a0bbd75813ac57a24472d34aa1f3`.

### 21. AQUOS wish3 (SH-53D)

**Build:** `AP3A.240905.015.A2` / `38JP_3_320`<br>
**Fingerprint:** `DOCOMO/SH-53D/SH-53D:15/AP3A.240905.015.A2/38JP_3_320:user/release-keys`

- Docomo JP variant. System/vendor/vendor_dlkm/system_dlkm/odm_dlkm use
  `SHARP/SX3_00WW/SX3` and incremental `00WW_3_320`, unlike the DOCOMO main
  identity. Display ID `38JP_3_320`, flavor `SX3_00WW_FIH-user`, build product
  `SX3` and the distinct partition dates are exact overrides.
- The Docomo alias is only a four-key stub and supplies no runtime evidence.
  Bootimage remains passthrough; no RAM value is derived from MTK maximum DRAM.
- Source: [fixed-commit SH-53D getprop](https://raw.githubusercontent.com/mouseos/ota-archive/b740ea41912737b3c53dc3aa3b2d1225ceaeb7dd/OTA/Google/sharp/sh-53d/getprop/1dd916201ba5becb.json),
  1,551 keys, SHA-256 `9a417dfa46c5e1cb398658ce489c3468d18fff2bc7e74e4e227cb87168f0b2e8`.

### 22. DIGNO BX3 (A401KC)

**Build:** `AP3A.240905.015.A2` / `3.110BX.0226.a`<br>
**Fingerprint:** `KYOCERA/A401KC/KY24L-ST100:15/AP3A.240905.015.A2/3.110BX.0226.a:user/release-keys`

- SoftBank JP DIGNO BX3. Vendor/ODM and all present DLKM partitions use GRF 13
  `TP1A.220624.014` / SDK 33, while system/product/system_ext use Android 15.
  Partition fingerprints use `KY24L-ST100` as their product component.
- `egl=meow` and `vulkan=mali` are intentionally different. Display ID is
  `3.110BX`; dates, AVB values and partition incrementals belong only to this
  build, never to `3.090BX.0204.a`. Bootimage remains passthrough.
- Source: [fixed-commit A401KC getprop](https://raw.githubusercontent.com/mouseos/ota-archive/b740ea41912737b3c53dc3aa3b2d1225ceaeb7dd/OTA/Google/kyocera/a401kc/getprop/013b1933852dd276.json),
  1,436 keys, SHA-256 `a2d40d3099a6365f513f8ef6f9ceba4ce42905a45a5629f93bed38e0a12f0d57`.

### 23. motorola razr 50

**Build:** `V2UCS35.55-108-9-11` / `c90c7-99ce84`<br>
**Fingerprint:** `motorola/aito_g_sysjp/aito:15/V2UCS35.55-108-9-11/c90c7-99ce84:user/release-keys`

- Exact SIM-free Japan variant `XT2453-9` / `retjp`, not razr 50s (`XT2453-7`) or
  Docomo razr 50d. The screen dimensions describe the open main display, not the
  cover display. DDR capacity is not converted to MemTotal.
- Product/system/system_ext use `aito_g_sys` with `V2UCS35M...` and incremental
  `99ce84`. Vendor/ODM/vendor_dlkm/system_dlkm use GRF 14 `aito_g_vext` and
  incremental `c90c7`. The device is 64-bit only; an empty `abilist32` is exact.
- `egl=meow` and `vulkan=mali`; bootimage and odm_dlkm remain passthrough.
- Source: [fixed-commit razr 50 getprop](https://raw.githubusercontent.com/mouseos/ota-archive/b740ea41912737b3c53dc3aa3b2d1225ceaeb7dd/OTA/Google/motorola/motorola_razr_50/getprop/aac6e171081d1c21.json),
  1,738 keys, SHA-256 `0ceadcd8c78efdff6dd3d9478a897c9ed2d6d9fa61fccd5db2d75b1be6e94e0a`.

### 24. realme GT5 (RMX3820)

**Build:** `AP3A.240617.008` / `T.1fc6783-2-f6d31`<br>
**Fingerprint:** `realme/RMX3820/RE5C33:15/AP3A.240617.008/T.1fc6783-2-f6d31:user/release-keys`

- Realme GT5 150W China (`RE5C33`, project `22635`). The exact high-resolution
  mode is 1240x2772 at 560 dpi; user-selected density 476 is excluded.
- Vendor keeps the main-looking Android 15 fingerprint but has exact build ID
  `TP1A.220905.001`, release/SDK 13/33 and a distinct date. ODM exports its
  fingerprint, incremental and dates, but not build ID, release or SDK; those
  unobserved ODM fields remain passthrough. Vendor_dlkm uses
  `oplus/ossi/ossi:13/TP1A.220905.001/1757666287837:user/release-keys`.
  System_dlkm is present but has no exported fingerprint and is passthrough.
- `Q_V1_P14,Q_V1_P14` is retained only as the literal baseband value in this
  capture, not presented as a real MPSS version. Bootimage/odm_dlkm pass through.
- Source: [fixed-commit RMX3820 getprop](https://raw.githubusercontent.com/mouseos/ota-archive/b740ea41912737b3c53dc3aa3b2d1225ceaeb7dd/OTA/Google/realme/rmx3820/getprop/7e7c2e18e7ac488a.json),
  1,835 keys, SHA-256 `89c9c211c148c7ce1964c93312df396138dcb3b60c99f94a100e989b903988d3`.

### 25. Xperia 1 V (XQ-DQ72)

**Build:** `67.2.A.3.163` / `067002A003016300521143226`<br>
**Fingerprint:** `Sony/XQ-DQ72/XQ-DQ72:15/67.2.A.3.163/067002A003016300521143226:user/release-keys`

- Global/Asia dual-SIM variant (`GLOBAL-C2`, `c001526`), not XQ-DQ54/62/44 or the
  Japanese carrier models. Exact display mode is 1644x3840 at 420 dpi.
- Post-overlay identities remain XQ-DQ72 except system_ext name
  `systemext_pdx234_generic` and vendor_dlkm/system_dlkm identity
  `pdx234/Pdx234`. Product/system_ext fingerprints include YODO while system does
  not. Vendor/ODM/DLKM retain Android 13 `TKQ1.221114.001` metadata.
- Bootimage and odm_dlkm remain passthrough. No overlay is canonicalized away.
- Source: [fixed-commit XQ-DQ72 getprop](https://raw.githubusercontent.com/mouseos/ota-archive/b740ea41912737b3c53dc3aa3b2d1225ceaeb7dd/OTA/Google/sony/xq-dq72/getprop/d618dda5d71631c6.json),
  953 keys, SHA-256 `e5e2aa8c895b4abe41915a59376f3cf4f4e16f13aba9b473c2fc1b71cffc633f`.

### 26. AQUOS R9 (A401SH)

**Build:** `SB65C` / `02.00.15`<br>
**Fingerprint:** `SG/SGA401SH/Orga:15/SB65C/02.00.15:user/release-keys`

- SoftBank JP AQUOS R9. Product uses `SHARP/Aquos_PEN2/Aquos`, system uses
  `Android/Aquos/Aquos`, system_ext uses `SHARP/Aquos_Orga/Aquos`, and
  vendor/ODM/DLKM use `SHARP/Orga/Orga:14/...` with SDK 34 and their own dates.
- The profile is 64-bit only with exact-empty `abilist32` and baseband
  `02.00.15,02.00.15`. Build host, baseband, veritymode, AVB and extension values
  are not copied from the older `02.00.07` capture. User SIM/locale/launcher and
  USB state are excluded. Bootimage remains passthrough.
- Source: [fixed-commit A401SH getprop](https://raw.githubusercontent.com/mouseos/ota-archive/b740ea41912737b3c53dc3aa3b2d1225ceaeb7dd/OTA/Google/sharp/a401sh/getprop/0c5364108bf9808c.json),
  981 keys, SHA-256 `973dc339fd1bcfaa881831db5f5652a5825efbae3d06c7ef562d2e934485cc6d`.

### 27. Xiaomi 12S Ultra (2203121C)

**Build:** `AQ3A.250226.002` / `OS3.0.6.0.VLACNXM`<br>
**Fingerprint:** `Xiaomi/thor/thor:15/AQ3A.250226.002/OS3.0.6.0.VLACNXM:user/release-keys`

- China-only Xiaomi 12S Ultra. `board=thor` and `platform=taro` are preserved;
  the board is not copied from mondrian. Main metadata uses the exact `missi`
  build product/flavor/description and CST build date.
- Product/system/system_ext use their exact miproduct/missi identities. Vendor,
  ODM and vendor_dlkm retain GRF 12 `SKQ1.230401.001` / SDK 31; vendor security
  patch is `2026-02-01`, not the main `2026-05-01`.
- Kernel osrelease `5.10.236-android12-9-00003-gfb24cf99ad97-ab14313284` is named
  by DirtyFrag#270 for this exact build and corroborated by Device Info HW
  `item=125216` plus the matching modem row. GPU remains passthrough because the
  GPU source does not print the incremental. Kernel version, memory,
  bootimage/system_dlkm/odm_dlkm remain passthrough.
- Source: [fixed-commit thor getprop](https://raw.githubusercontent.com/mouseos/ota-archive/b740ea41912737b3c53dc3aa3b2d1225ceaeb7dd/OTA/Google/xiaomi/2203121c/getprop/d429d48b388218e7.json),
  1,675 keys, SHA-256 `11554681f7f0da6267776d38d8d5c787b0b339a21f9f530d59e554b52c1f1c38`.

### 28–35. Google Pixel 8 and Pixel 9 families

**Common source date:** 2026-12-21. The selected builds are the final monthly Android 15 packages published in May 2025, not Android 16/17 packages currently shown by the download pages. [AOSP build numbers](https://source.android.com/docs/setup/reference/build-numbers), the [May 2025 Pixel update announcement](https://support.google.com/pixelphone/thread/342521516/google-pixel-update-may-2025?hl=en), official factory images and full OTA packages identify the builds.

- `brand=google`, `manufacturer=Google`, `name=device=board=hardware=<codename>`; `platform=zuma` with `Tensor G3` for the Pixel 8 family and `platform=zumapro` with `Tensor G4` for Pixel 9. `characteristics=nosdcard`, EGL/Vulkan=`mali`, OpenGL ES version=`196610`.
- All eight present partitions (`system`, `product`, `system_ext`, `vendor`, `odm`, `bootimage`, `vendor_dlkm`, `system_dlkm`) have the canonical Android 15 fingerprint and no GRF downgrade. `odm` is exposed from `/vendor/odm`; verified-missing `odm_dlkm` is `absent`. System identity is `generic` / `mainline` / `mainline`, not the retail model.
- All eight are 64-bit-only: `ro.product.cpu.abilist=arm64-v8a`, `abilist64=arm64-v8a`, exact-empty `abilist32`, and `zygote64`. `ro.product.first_api_level` is 34 except Pixel 9a, which shipped with Android 15 and has 35.
- Exact stock kernel for all eight packages: `6.1.99-android14-11-gd7dac4b14270-ab12946699`. The preserved full banner is `Linux version 6.1.99-android14-11-gd7dac4b14270-ab12946699 (build-user@build-host) (Android (10087095, +pgo, +bolt, +lto, -mlgo, based on r487747c) clang version 17.0.2 (https://android.googlesource.com/toolchain/llvm-project d9f89f4d16663d5012e5c09495f3b30ece3d2362), LLD 17.0.2) #1 SMP PREEMPT Tue Jan 21 13:39:43 UTC 2025`. GrapheneOS kernels were not used. The runtime `kernel.version` value is only `#1 SMP PREEMPT Tue Jan 21 13:39:43 UTC 2025`, matching `uname -v`; the longer banner above is retained solely as `/proc/version` provenance and is not copied into `StructUtsname.version`.
- Commercial RAM and panel dimensions are not runtime evidence. GPU renderer/vendor strings, `screen.width`, `screen.height`, memory, battery, storage and cpuinfo remain unresolved. `ro.build.version.base_os` and `ro.hardware.power` are passthrough because the recovered exact-build evidence does not assert them. Pixel 9 Pro Fold does not choose between its cover and interior runtime dimensions.

| # | Model | Device | Build / incremental | Density | Cores | First API |
|---:|---|---|---|---:|---:|---:|
| 28 | Pixel 8 | `shiba` | `BP1A.250505.005.B1` / `13277630` | 420 | 9 | 34 |
| 29 | Pixel 8 Pro | `husky` | `BP1A.250505.005.B1` / `13277630` | 480 | 9 | 34 |
| 30 | Pixel 8a | `akita` | `BP1A.250505.005.B1` / `13277630` | 420 | 9 | 34 |
| 31 | Pixel 9 | `tokay` | `BP1A.250505.005` / `13277524` | 420 | 8 | 34 |
| 32 | Pixel 9 Pro | `caiman` | `BP1A.250505.005` / `13277524` | 480 | 8 | 34 |
| 33 | Pixel 9 Pro XL | `komodo` | `BP1A.250505.005` / `13277524` | 480 | 8 | 34 |
| 34 | Pixel 9 Pro Fold | `comet` | `BP1A.250505.005` / `13277524` | 390 | 8 | 34 |
| 35 | Pixel 9a | `tegu` | `BD4A.250505.003` / `13285625` | 420 | 8 | 35 |

| Model | Build date (UTC) | Build host | Bootloader | Baseband |
|---|---|---|---|---|
| Pixel 8 | Wed Mar 26 23:12:07 UTC 2025 / `1743030727` | `r-b420135cd668c625-qjhs` | `ripcurrent-15.3-13272266` | `g5300i-241205-250127-B-12973597` |
| Pixel 8 Pro | Wed Mar 26 23:13:22 UTC 2025 / `1743030802` | `r-b420135cd668c625-g4cc` | `ripcurrent-15.3-13272266` | `g5300i-241205-250127-B-12973597` |
| Pixel 8a | Wed Mar 26 23:13:55 UTC 2025 / `1743030835` | `r-b420135cd668c625-jfgh` | `akita-15.3-13266201` | `g5300o-241205-250127-B-12973597` |
| Pixel 9 | Thu Mar 27 00:13:50 UTC 2025 / `1743034430` | `r-12fa058809ba38af-bfhg` | `ripcurrentpro-15.2-13237002` | `g5400c-241205-250127-B-12971716` |
| Pixel 9 Pro | Thu Mar 27 00:15:06 UTC 2025 / `1743034506` | `r-12fa058809ba38af-130p` | `ripcurrentpro-15.2-13237002` | `g5400c-241205-250127-B-12971716` |
| Pixel 9 Pro XL | Thu Mar 27 00:16:28 UTC 2025 / `1743034588` | `r-12fa058809ba38af-pmq4` | `ripcurrentpro-15.2-13237002` | `g5400c-241205-250127-B-12971716` |
| Pixel 9 Pro Fold | Wed Mar 26 23:56:43 UTC 2025 / `1743033403` | `r-12fa058809ba38af-zkc0` | `ripcurrentpro-15.2-13237002` | `g5400c-241205-250127-B-12971716` |
| Pixel 9a | Fri Mar 28 09:11:15 UTC 2025 / `1743153075` | `r-12fa058809ba38af-40h0` | `tegu-16.0-13238471` | `g5300t-241101-241226-B-12850354` |

**Official packages and SHA-256:**

- **Pixel 8 (`shiba`):** [factory image](https://dl.google.com/dl/android/aosp/shiba-bp1a.250505.005.b1-factory-afdf8d90.zip), SHA-256 `afdf8d90c7011d3834537868a69f4e34f4e5fa4b94572b71598b23caf3d7f320`; [full OTA](https://dl.google.com/dl/android/aosp/shiba-ota-bp1a.250505.005.b1-6214dfec.zip), SHA-256 `6214dfec838ae04545749778c194bc16420c313e854392d1e6ae17a06d2f9e26`.
- **Pixel 8 Pro (`husky`):** [factory image](https://dl.google.com/dl/android/aosp/husky-bp1a.250505.005.b1-factory-29f5f55f.zip), SHA-256 `29f5f55fb3e85e751c7122d3b2e507772510e5fa7c98da7ec26721e735bc90a4`; [full OTA](https://dl.google.com/dl/android/aosp/husky-ota-bp1a.250505.005.b1-5f2620d8.zip), SHA-256 `5f2620d8b704c6ebd5bcc4077fdc7faa412552c6e2b9a56f8c3304ce4d4b8177`.
- **Pixel 8a (`akita`):** [factory image](https://dl.google.com/dl/android/aosp/akita-bp1a.250505.005.b1-factory-26869594.zip), SHA-256 `26869594099ad5c1bd70d2303dbe768d4b93bb50d312251d45640ccdc45aae11`; [full OTA](https://dl.google.com/dl/android/aosp/akita-ota-bp1a.250505.005.b1-405428be.zip), SHA-256 `405428be3836aba30e4ba6a001c790c9ff15154beafaa5d03e8c4abff5f663f1`.
- **Pixel 9 (`tokay`):** [factory image](https://dl.google.com/dl/android/aosp/tokay-bp1a.250505.005-factory-5e869188.zip), SHA-256 `5e8691883c5004c15b72ab941533a44f164b2b6bdbf8393c8987da42ec31bbd8`; [full OTA](https://dl.google.com/dl/android/aosp/tokay-ota-bp1a.250505.005-6c165ea5.zip), SHA-256 `6c165ea5f9a99e1effffb31924ad65067b99ac74c9741720546633eeff607148`.
- **Pixel 9 Pro (`caiman`):** [factory image](https://dl.google.com/dl/android/aosp/caiman-bp1a.250505.005-factory-f158d94e.zip), SHA-256 `f158d94e5e9209ed9b22a4a4d81b1ae70a1631410adf75d2a2a8297d02d7363a`; [full OTA](https://dl.google.com/dl/android/aosp/caiman-ota-bp1a.250505.005-fa38a01c.zip), SHA-256 `fa38a01c7f3eb8a96b6f9891a5db2b5b7d0492b10087981c0dae4ab3e313b7cd`.
- **Pixel 9 Pro XL (`komodo`):** [factory image](https://dl.google.com/dl/android/aosp/komodo-bp1a.250505.005-factory-3945a024.zip), SHA-256 `3945a02463894927d1272e46a28a2cf999dc9d5a9db046a9b215157a8404228b`; [full OTA](https://dl.google.com/dl/android/aosp/komodo-ota-bp1a.250505.005-8997fae7.zip), SHA-256 `8997fae7ef176ff6cd7ee35bf1c6435fb3ec30ce2b69b28e572f283e7443e266`.
- **Pixel 9 Pro Fold (`comet`):** [factory image](https://dl.google.com/dl/android/aosp/comet-bp1a.250505.005-factory-7bab37e3.zip), SHA-256 `7bab37e32a1ef699ec0bb01c6356e1565d8722459ccb975bdf837d03dea9c142`; [full OTA](https://dl.google.com/dl/android/aosp/comet-ota-bp1a.250505.005-d344e885.zip), SHA-256 `d344e8857143f34c9d16429f9de945a3db91ce01b2534654ad4c220fe4ed2630`.
- **Pixel 9a (`tegu`):** [factory image](https://dl.google.com/dl/android/aosp/tegu-bd4a.250505.003-factory-c76c3c0d.zip), SHA-256 `c76c3c0dda300a58625e7b3694946e2757e7e629e3ee5b3e00aded7c7b56bad4`; [full OTA](https://dl.google.com/dl/android/aosp/tegu-ota-bd4a.250505.003-06eb56e8.zip), SHA-256 `06eb56e8bbaf4c593e730b74285519a82bcc5727ea309d1815c944e5f259d18d`.

- Pixel 8, 8 Pro and 8a use the unified global `.B1` build. Pixel 9, 9 Pro, 9 Pro XL and 9 Pro Fold use global incremental `13277524`; regional `.A1`, `.C1` and `.D1` builds with other incrementals are not mixed. Pixel 9a uses its distinct `BD4A.250505.003` build and bootloader `tegu-16.0-13238471` (the `16.0` bootloader string is intentional).
- Pixel 9a is absent from the historical Android 15 upgrade list because it launched with Android 15 in 2025. Its build is additionally corroborated by the [official Pixel 9a announcement](https://blog.google/products-and-platforms/devices/pixel/google-pixel-9a/), [AOSP `device-tegu.mk`](https://android.googlesource.com/device/google/tegu/+/refs/tags/android-15.0.0_r31/device-tegu.mk) and [official Android 15 driver binaries](https://developers.google.com/android/drivers#pixel_9a_tegu).
- The May 2025 Pixel 8 family packages include Google's documented bootloader anti-rollback change. This is relevant to flashing a physical device, but the module does not flash firmware. See the [factory-image warning](https://developers.google.com/android/images#special_instructions_for_updating_pixel_devices_to_the_may_2025_monthly_release).

The audit's `candidate compatible` label does not claim an on-device Xposed or
Vector test. Those runtime checks remain a separate requirement.
