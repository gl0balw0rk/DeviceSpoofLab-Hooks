# Android 15 profile lifecycle design

Date: 2026-12-19
Status: Approved section by section; pending written-spec review
Scope: internal profile model, persistence, migration, runtime application and verification

## 1. Background

The catalog now contains 19 Android 15 / SDK 35 production profiles and the
Galaxy S23 Ultra (SM-S918B) is the approved default for new installations. The
catalog work exposed existing lifecycle problems that cannot be fixed safely by
editing JSON alone:

- `fillFromDefaults()` fills missing keys from the current default before legacy
  migration. A v1.1 Pixel can therefore inherit S23 SoC/GPU/CPU values.
- Preset selection merges maps, so model-specific keys from the previous preset
  survive. Examples include `ro.boot.ddr_size`, `ro.zygote` and `odm_dlkm` keys.
- Empty strings have different implicit meanings on different paths. Missing
  memory currently resolves to 12 GiB, while battery and storage counters resolve
  to historical numeric constants that hooks actively apply.
- Unconditional partition fan-out cannot distinguish a present partition, an
  absent partition and insufficient evidence.
- Input-only validation does not inspect the effective values after `props` is
  applied.

The current working tree is not considered production-ready until these issues
are resolved and verified.

## 2. Goals

1. Keep all 19 built-in profiles on main Android 15 / SDK 35 with explicit,
   source-backed canonical fingerprints.
2. Use SM-S918B only for a new installation or after app data is cleared. No new
   reset UI is introduced.
3. Preserve existing user configurations and historical migration behavior
   without mixing Pixel, Samsung or arbitrary custom profile values.
4. Replace the complete profile namespace when changing presets while retaining
   module settings and identifiers.
5. Represent exact, derived, passthrough and absent values explicitly from
   expansion through persistence to Java and native hooks.
6. Preserve real GRF and partition differences and never synthesize a partition
   known to be absent.
7. Validate effective expanded values and test real parser, migration, transition
   and runtime behavior.
8. Document evidence and unresolved values without presenting runtime fallbacks
   as verified device data.

## 3. Non-goals

- No preset manager, import/export, per-application profiles or new UI flow.
- No Android version lock. The existing manual version selector remains.
- No change to the Android 8.0 / SDK 26 host requirement.
- No new persistence framework or production JSON document format.
- No unrelated fixes for the two pre-existing lint `NewApi` errors in
  `WebViewHooks.java` and `themes.xml`.
- No claim of on-device correctness without an actual runtime test.

## 4. Alternatives considered

### A. Profile snapshot plus per-key state metadata — selected

Keep the flat string map and add internal `_profile.state.<key>` entries. This is
compatible with text files, `SharedPreferences` and `RemotePreferences`, gives
explicit ownership and supports gradual legacy normalization.

### B. Separate serialized profile document

A `_profile_json` value would provide a clean document boundary, but would require
a second parser/writer, escaping and a larger persistence migration. There is no
import/export requirement to justify that cost.

### C. Sentinels and implicit conventions

Special strings such as `@absent` would initially produce a smaller diff, but
would require escaping, make exact-empty ambiguous and leave legacy ownership
fragile. This approach is rejected as a durable format.

## 5. Core model

A `DeviceProfile` produces a canonical `ProfileSnapshot`, not just a value map.
The snapshot contains:

- `values`: exact strings indexed by their original property key;
- `states`: the state of every profile-owned key;
- partition presence/policy metadata needed during expansion.

`PropertyState` is an internal enum with four values:

| State | Persisted representation | Runtime behavior |
|---|---|---|
| `EXACT` | `_profile.state.<key>=exact` plus the original value | Return the exact string, including an exact empty string |
| `DERIVED` | `_profile.state.<key>=derived:<algorithm>` | Run only the named derivation with current inputs |
| `PASSTHROUGH` | `_profile.state.<key>=passthrough` | Do not modify the original host result |
| `ABSENT` | `_profile.state.<key>=absent` | Expose the property as unset/nonexistent |

The original key may be omitted for `PASSTHROUGH` and `ABSENT`. A derived result
need not be persisted. An exact value is stored under the original key even when
it is empty.

The reserved `_profile.` prefix is internal and is never exposed as a spoofed
system property. `_profile.schema=1` identifies the first snapshot schema.
Existing `_defaults_v13` and other historical markers remain migration inputs,
not replacements for this schema.

### Derivation rules

Derivation is never activated merely because a value is blank. Named algorithms
include:

- canonical main fingerprint from identity and build fields;
- present-partition fingerprint from the main fingerprint;
- `build.id.prefix` from the main build ID;
- `sdk_full` from the configured major/minor SDK rules;
- ABI 32/64 lists from the complete ABI list;
- build dates from the exact epoch value;
- Vulkan HAL name from EGL when the profile defines that relationship.

Every algorithm defines its missing-input result explicitly as `PASSTHROUGH` or
`ABSENT`, according to the property. It never falls back to a constant from an
unrelated device. Unknown algorithms are invalid.

## 6. Ownership

A new-format key is profile-owned when `_profile.state.<key>` exists. The state
metadata therefore identifies every arbitrary `props` key without maintaining a
union of all catalog properties.

`isModuleSettingKey` and `isInternalKey` are separate predicates:

- `isModuleSettingKey` controls ownership during replacement and migration;
- `isInternalKey` controls whether a key may be exposed as a system property.

For legacy normalization, module-owned keys are a stable whitelist of settings,
not a changing list of device properties:

- keys registered by `IdentifierRegistry` and their persisted identifier values;
- `enabled.*`, `identifier.*`, `hooks.*`, `debug.*` and internal `_...` markers;
- `SERIAL_NUMBER`, `ANDROID_ID` and `fingerprint.seed`;
- locale and timezone settings;
- installer settings;
- user-controlled `webview.user_agent`, Wi-Fi and Bluetooth settings that preset
  selection currently does not change;
- carrier presentation settings under `gsm.operator.*` and `gsm.sim.*`.
  `gsm.version.baseband` remains profile-owned.

All other legacy device/build keys are profile-owned by default, including custom
`ro.*` keys and profile data under `screen.*`, `memory.*`, `cpuinfo.*`, `gpu.*`,
`battery.*`, `storage.*`, `kernel.*`, `hardware.cpu.cores`, `native_heap.scale` and
profile-specific Dalvik settings. This deliberately prioritizes removal of stale
profile data. After normalization, ownership travels with the configuration.

## 7. Loading, defaults and migration

### 7.1 Separate defaults

The current embedded defaults are separated conceptually into:

- module defaults: identifiers, toggles and general settings;
- default profile: the S23 snapshot.

Only a new installation or cleared app data receives the default profile.

### 7.2 Normalization order

All consumers use the same normalization path:

1. Read the raw map from file, XSharedPreferences or RemotePreferences.
2. Detect schema and historical origin without filling S23 values.
3. Apply historical migration rules to the raw map.
4. Select the baseline:
   - no existing configuration: S23 snapshot;
   - legacy default Pixel: frozen complete Pixel v1.3 baseline;
   - any other existing profile: no device-profile baseline;
   - every configuration: module defaults.
5. Classify legacy ownership and materialize states.
6. Validate the normalized snapshot.
7. Publish an immutable map and reset dependent caches.

Target processes normalize in memory before hooks consume values. `MainActivity`
may persist the same normalized result, but is not the only correction path.
`ensureConfigFile()` must not create an S23 file before an existing legacy
configuration has been classified.

### 7.3 Historical rules

- v1.1/v1.2 rules run against raw values, before missing fields are rehydrated.
- Existing historical corrections remain, including the Pixel build fixes and
  generic-system migration when its SDK and identity preconditions match.
- The Android version and user-modified fields are preserved.
- v1.3 does not repeat older migrations.
- Build dates, host and user are not copied from a different build.
- A custom existing profile receives no values from either S23 or Pixel defaults.
- A readable but unknown future schema is preserved defensively; unclassified
  values resolve as passthrough and are not overwritten automatically.
- An existing unreadable file is not treated as a new installation and is not
  overwritten automatically.

A small `LegacyProfileSupport` unit owns the frozen historical baselines and
migration policy so `ConfigManager` does not accumulate more device-specific
history. This is an internal separation, not a second persistence system.

## 8. Preset replacement

`ConfigManager.replaceProfile(snapshotB)` implements selection atomically:

1. Expand and validate B before mutating current state.
2. Read the current state markers and identify profile-owned A keys.
3. Remove A values and state metadata.
4. Preserve module-owned values, including identifiers and settings.
5. Insert B values, states and current schema.
6. Reset caches.
7. Persist and publish the same normalized map. The remote generation marker is
   refreshed by the existing publication path.

If expansion or validation fails, A remains unchanged.

Manual device editing remains a partial diff through `changedProperties()` so
unrelated preset extras survive. Only preset selection replaces the full profile
namespace.

For every ordered pair among the 19 profiles, including A=B:

- the resulting profile view equals B exactly;
- no A-only key survives;
- module-owned values remain unchanged;
- A→B is idempotent;
- A→B→C equals A→C;
- an arbitrary profile-owned custom key on A is removed when B is selected.

A new S23 installation and explicit selection of the S23 preset produce the same
snapshot, including states.

## 9. Partitions and GRF

Partition presence is profile data. A recognized partition name alone does not
grant permission to generate properties.

Each partition has one policy:

- `derived`: present; receive derived identity/fingerprint unless an exact
  override is supplied;
- `absent`: verified absent; no fan-out and corresponding properties are marked
  `ABSENT`;
- `passthrough`: insufficient evidence; no fan-out and corresponding properties
  are marked `PASSTHROUGH`.

`props` applies exact values last and preserves verified GRF differences.
`odm_dlkm` is represented by the same metadata mechanism as every other
partition; it is not dependent on an incomplete static list.

Validation rejects:

- an absent partition with an exact override;
- an unknown partition policy;
- an identity/fingerprint contradiction that is not an explicitly documented
  partition or GRF exception;
- a known-absent property regenerated by expansion.

The catalog correction includes, among others:

- S23 `product`, `system` and `system_ext` device identity remains `qssi`;
- A15 and the verified Garnet/Marble images do not synthesize `system_dlkm`;
- the documented moto g54 GSI bootimage fingerprint is preserved rather than
  replaced by the retail main fingerprint;
- Sony uses effective post-overlay runtime identities and retains only the DLKM
  identity overrides that survive the OEM import.

## 10. Manual Android version changes

The existing selector remains available. Changing the main Android version:

- updates only main version-dependent fields;
- re-derives the main fingerprint only when it was canonical before the change;
- preserves an explicitly customized noncanonical fingerprint;
- never rewrites exact GRF partition fingerprints as a side effect;
- moves previous exact build metadata that cannot be derived for the new build to
  `PASSTHROUGH` or `ABSENT`, according to the property contract.

No historical value from Pixel, S23 or another preset is used as generic build
metadata for the new selection.

## 11. Runtime resolution and hooks

Resolution occurs after existing internal-key checks, identifier toggles and
suppression rules:

1. `EXACT`: return the stored string.
2. `DERIVED`: execute the named algorithm.
3. `PASSTHROUGH`: return no opinion and preserve the original result.
4. `ABSENT`: apply the real unset contract for the consumer.

A missing or invalid state after normalization is defensive passthrough and is
logged where logging is available. Invalid new profile input is rejected instead.

Numeric accessors use nullable/optional or a small typed result; they do not use
`-1` or zero as a hidden sentinel because zero may be valid.

### Hardware and WebView

- `HardwareHooks` modifies `totalMem` only when an exact/derived total exists.
- Available memory is modified only when it has its own value or an explicit
  derivation from a configured total.
- If total is passthrough, both the original total and its original ratio remain
  untouched unless available memory independently has an exact value.
- `WebViewHooks` does not patch `navigator.deviceMemory` when memory is
  passthrough; it does not convert missing memory into zero or a 12 GiB bucket.

### Battery

`BatteryHooks` does not call `setResult()` for passthrough charge or energy
counters. Exact and explicitly derived values continue to work.

### Storage

`StorageHooks` returns before changing block counts or calling `setResult()` when
the requested value is passthrough. The existing total/available conversions are
used only with an actual configured or derived value.

### Native

The native contract transports two separate sets:

- exact/derived values, including exact empty strings;
- explicitly absent keys.

Passthrough keys occur in neither set. `__system_property_find` returns `nullptr`
for an absent key, but returns the synthetic property for an exact empty value.
The value/read hooks then return that empty value. This removes the current
ambiguity where every empty native value is treated as absent.

## 12. Persistence and serialization

The text writer and preferences publisher preserve state entries alongside exact
values. Round trips preserve all four states and arbitrary key names.

`getDefaultConfigText()` describes the S23 default. Saving a selected or custom
profile uses a neutral `DeviceSpoofLab-Hooks Config` heading rather than claiming
that every saved configuration is the S23 default.

The reference `device_profile.conf` is generated from the new-installation
snapshot. A test compares it byte for byte with `getDefaultConfigText()` and also
checks both directions for missing and extra keys.

Forward migration is supported. Downgrading to an app version that does not
understand `_profile.state.*` is not guaranteed and will be documented rather
than presented as compatible.

## 13. Validation

Responsibilities are split by capability:

### Python structural validator

- JSON syntax and top-level schema;
- exactly the approved 19 unique models;
- required fields and types;
- release 15 / SDK 35 at the input level;
- canonical input fingerprint consistency;
- real ISO dates;
- numeric ranges and complete resolution pairs;
- string-to-string `props` and unknown top-level fields.

### Java semantic validator

Run against the effective snapshot after expansion and `props`:

- main release/SDK cannot be contradicted by overrides;
- main identity and canonical fingerprint remain consistent;
- required properties cannot disappear accidentally;
- numeric effective values have valid types/ranges;
- state names and derivation algorithms are known;
- absent partitions cannot carry exact overrides;
- partition and GRF differences are accepted only through explicit profile data;
- all expected and actual key sets match in both directions.

A test-only `org.json` dependency, approved with this design, allows the real
`DevicePresets` parser to run in JVM tests. It is test-only and is not included in
the APK.

## 14. Catalog evidence corrections

Before final acceptance:

- Add the direct SM-S918B `/proc/cpuinfo` evidence for features, variants, parts
  and revisions, including the different Android build of that capture.
- Apply one baseband evidence policy to all Samsung profiles. S24/A15/A26/A34 do
  not pin a single/dual-SIM runtime format without direct model/build evidence;
  unsupported values become unresolved with the appropriate runtime state.
- Remove editorial text such as “coordinator may switch”, “flagged for
  coordinator review” and references to removed presets as if they still existed.
- Keep unresolved memory, storage, kernel and other fields tied to their explicit
  runtime state, not to historical numeric constants.
- Keep variant distinctions, including Global Spacewar versus SpacewarEEA and the
  exact Motorola/Sony regional builds.

## 15. Error handling

- Invalid preset input: reject before mutation and leave the current profile
  intact.
- Unknown persisted state or algorithm: preserve the original result through
  passthrough, log the issue and avoid a crash.
- Missing derivation inputs: use that algorithm's declared passthrough/absent
  result.
- Existing unreadable configuration: do not overwrite it or silently turn it into
  a new S23 installation.
- Native state mismatch: fail closed for absent properties, omit passthrough
  properties and preserve exact-empty separately.

## 16. Verification plan

All production behavior changes follow RED -> GREEN -> REFACTOR. Each fix first
gets a failing test against real production code.

### Stage 0: characterization fixtures

Use real v1.1, v1.2 and v1.3 configuration fixtures through the complete load,
normalization, migration and persistence path:

- no S23 values enter a legacy Pixel;
- historical Android versions and customizations survive;
- v1.3 remains equivalent;
- a partial custom profile inherits no default device values;
- an empty installation produces exactly S23.

### Stage 1: state persistence and resolution

Test exact non-empty, exact empty, every derivation, missing inputs, passthrough,
absent and unknown keys. Round-trip through text and a stateful
`SharedPreferences` test implementation of the contract used by `ConfigManager`,
including remote publication. Test the native map
contract for absent versus exact-empty.

### Stage 2: runtime surfaces

With controlled original results, prove that:

- passthrough memory/battery/storage/WebView values remain original;
- exact and derived values modify the expected result;
- absent values apply unset semantics;
- native find distinguishes absent from exact-empty.

### Stage 3: replacement and partitions

Parse and expand all 19 real assets, execute all 361 ordered transitions and test
idempotence and history independence. Include custom `odm_dlkm`, `ro.zygote` and an
arbitrary profile-owned key. Cover present, absent and unknown partitions and GRF
survival through both transitions and version changes.

### Stage 4: parser, validation and artifacts

Exercise the real `DevicePresets` parser with the test-only JSON implementation.
Add negative cases for effective SDK/release overrides, identity contradictions,
missing required properties, absent-partition overrides and unknown algorithms.
Compare the generated default and reference config byte for byte.

### Final checks

Run:

```sh
python3 tools/validate_device_presets.py
python3 -m unittest discover -s tools/tests -v
python3 tools/run_config_manager_tests.py
./gradlew assembleDebug test
```

Use JDK 21 because the bundled Xposed stub contains Java 21 class files. Confirm
that the APK contains the expected preset asset and that its source and packaged
bytes match. Run lint and separately report the two pre-existing `NewApi` errors;
do not hide them with a baseline as part of this work.

An on-device test remains a separate requirement for proving Xposed/Vector runtime
behavior. Build and JVM/host-native tests are not represented as a substitute.

## 17. Expected file scope

Core model and migration:

- `DeviceProfile.java`, `DevicePresets.java`, `AndroidVersionTable.java`;
- `ConfigManager.java` and a focused `LegacyProfileSupport.java`;
- small `ProfileSnapshot` / `PropertyState` types;
- `MainActivity.java` only to invoke normalization/replacement and persistence.

Runtime consumers:

- `HardwareHooks.java`, `BatteryHooks.java`, `StorageHooks.java`, `WebViewHooks.java`;
- `NativeHooks.java`, `MainHook.java` and only the native state/property files needed
  to transport and apply absent versus exact-empty values.

Data, documentation and verification:

- `device_presets.json`, `device_profile.conf`, `README.md`;
- `docs/device-profiles.md` and this spec;
- existing tools/tests plus focused parser and runtime fixtures;
- test-only parser dependency declaration.

No layout, drawable, menu or other UI resource changes are planned.

## 18. Acceptance criteria

The work is acceptable only when:

1. Every built-in preset has main Android 15 / SDK 35 and a valid canonical
   fingerprint.
2. No legacy migration or preset transition produces cross-device residue.
3. Missing evidence never resolves through a historical numeric constant from
   another profile.
4. Exact, derived, passthrough and absent survive persistence and reach Java and
   native consumers with the specified semantics.
5. Known-absent partitions are not synthesized and verified GRF differences are
   preserved.
6. Effective post-`props` snapshots and the real parser are tested.
7. All new tests pass, the APK builds with JDK 21 and the packaged asset matches
   the source.
8. Documentation records sources, unresolved values, downgrade limits and the
   remaining need for on-device verification.
