# Android 15 Profile Lifecycle Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Make every Android 15 preset migrate, replace, persist and resolve as one coherent device profile without cross-device residue or fabricated runtime values.

**Architecture:** Use a canonical `ProfileSnapshot` with exact values and per-key `PropertyState` metadata. Persist the snapshot in the existing flat string map using `_profile.state.<key>` entries; normalize legacy maps before defaults, replace the whole profile namespace on preset changes and make Java/native consumers honor exact, derived, passthrough and absent states.

**Tech Stack:** Java 8 source, Android/Xposed, JNI/C++17, Python 3 standard library, custom JVM regression runner, `org.json:json:20250517` only for real-parser JVM tests, Gradle/AGP 8.7.3, JDK 21 for Android builds.

**Spec:** `docs/specs/2026-12-19-android-15-profile-lifecycle-design.md` (commit `b085142`). Read it before every task.

## Global Constraints

- All 19 built-in profiles have main `release: "15"`, `sdk: 35` and explicit canonical fingerprints.
- SM-S918B is used only for a new installation or cleared app data; no reset UI is added.
- Existing configurations and user-modified values are preserved according to the historical migration rules.
- No UI, preset manager, import/export, per-app profiles, Android version lock or host minSdk change.
- Missing evidence resolves as `PASSTHROUGH` or `ABSENT` according to the approved field contract, never through a historical value from another device.
- `exact` supports empty strings; native `absent` and `passthrough` are distinct from exact-empty.
- Known-absent partitions are not synthesized; exact GRF differences are preserved.
- Invalid new presets are rejected atomically. Unknown persisted states/algorithms fall back defensively to passthrough without a crash.
- `org.json:json:20250517` is the only new library needed for parser tests; it is test-only and is not packaged in the APK. No JUnit dependency is added.
- Every production behavior change has a failing real-code test first. No test may be written only after the behavior it proves.
- Use JDK 21 for Gradle because `app/libs/libxposed-api-stub.jar` contains class file version 65.
- The pre-existing lint errors at `WebViewHooks.java:746` and `themes.xml:15` remain out of scope and must be reported separately.
- The current uncommitted working tree contains the partial catalog/default implementation. Preserve it during execution; do not reset or discard it. If an isolated worktree is used, create it with the `using-git-worktrees` skill and transfer both the tracked diff and the listed untracked tools/docs without losing them.

## File Structure

New focused model files in `app/src/main/java/com/devicespooflab/hooks/profile/`:

- `PropertyState.java`: immutable state value, serialization and parsing.
- `ProfileSnapshot.java`: immutable values/states, ownership, persistence and recursive resolution.
- `ProfileDerivations.java`: named pure derivation algorithms.
- `ProfileSnapshotValidator.java`: effective post-`props` semantic checks.

Other responsibilities:

- `DeviceProfile.java`: user-facing device fields, partition policies and snapshot expansion.
- `DevicePresets.java`: real JSON parsing into `DeviceProfile`, including `states` and `partitions`.
- `LegacyProfileSupport.java`: pure historical normalization and legacy ownership.
- `LegacyPixelBaseline.java`: frozen complete v1.3 Pixel map generated from the real v1.3 config.
- `ConfigManager.java`: raw loading, normalization orchestration, replacement, runtime resolution and publication.
- `MainActivity.java`: invokes normalization/replacement; no layout changes.
- `HardwareHooks.java`, `BatteryHooks.java`, `StorageHooks.java`, `WebViewHooks.java`: respect optional runtime values.
- `NativeHooks.java`, `MainHook.java`, `native_hooks.cpp`, `property_state.cpp`, `property_hooks.cpp`, `ds_state.h`, `CMakeLists.txt`: transport and apply native value/absent/passthrough decisions.
- `tools/tests/`: real fixtures and JVM/host-native regression tests.
- `docs/device-profiles.md`: final source/limitations documentation.

---

### Task 1: Property states and snapshot persistence

**Files:**
- Create: `app/src/main/java/com/devicespooflab/hooks/profile/PropertyState.java`
- Create: `app/src/main/java/com/devicespooflab/hooks/profile/ProfileSnapshot.java`
- Create: `tools/tests/ProfileSnapshotJvmTest.java`
- Modify: `tools/run_config_manager_tests.py`

**Interfaces:**
- Produces: `PropertyState.exact()`, `derived(String)`, `passthrough()`, `absent()`, `parse(String)`, `serialize()`, `kind()`, `algorithm()`.
- Produces: `new ProfileSnapshot(Map<String,String>, Map<String,PropertyState>)`, `values()`, `states()`, `profileKeys()`, `toPersistedMap()`, `fromPersistedMap(Map<String,String>)`.
- Persisted schema: `_profile.schema=1`; state prefix: `_profile.state.`.
- `toPersistedMap()` stores original values only for `EXACT`; derived results and passthrough/absent values are not stored under the original key.

- [ ] **Step 1: Preserve the existing working tree in the execution workspace**

If using a worktree, create it at the current HEAD and transfer the working diff without committing the known-incomplete behavior as a finished feature:

```bash
git diff --binary > /tmp/opencode/android-15-partial.patch
git worktree add /tmp/opencode/DeviceSpoofLab-Hooks-profile-lifecycle HEAD
git -C /tmp/opencode/DeviceSpoofLab-Hooks-profile-lifecycle apply /tmp/opencode/android-15-partial.patch
```

Copy the untracked inputs with explicit paths:

```bash
cp -a tools /tmp/opencode/DeviceSpoofLab-Hooks-profile-lifecycle/
mkdir -p /tmp/opencode/DeviceSpoofLab-Hooks-profile-lifecycle/docs/superpowers/plans
cp -a docs/device-profiles.md /tmp/opencode/DeviceSpoofLab-Hooks-profile-lifecycle/docs/
cp -a docs/superpowers/plans/2026-12-19-android-15-profile-lifecycle.md /tmp/opencode/DeviceSpoofLab-Hooks-profile-lifecycle/docs/superpowers/plans/
```

Verify the source working tree still has its original changes. If execution stays inline, do not run the worktree commands.

- [ ] **Step 2: Write failing persistence and state tests**

Create `ProfileSnapshotJvmTest.java` with a `main()` runner consistent with the existing JVM tests:

```java
package com.devicespooflab.hooks;

import com.devicespooflab.hooks.profile.ProfileSnapshot;
import com.devicespooflab.hooks.profile.PropertyState;
import java.util.HashMap;
import java.util.Map;

public final class ProfileSnapshotJvmTest {
    public static void main(String[] args) {
        Map<String, String> values = new HashMap<>();
        values.put("ro.test.exact_empty", "");
        values.put("ro.build.version.release", "15");
        Map<String, PropertyState> states = new HashMap<>();
        states.put("ro.test.exact_empty", PropertyState.exact());
        states.put("ro.build.version.release", PropertyState.exact());
        states.put("memory.total_kb", PropertyState.passthrough());
        states.put("ro.vendor_dlkm.build.fingerprint", PropertyState.absent());
        states.put("ro.build.fingerprint", PropertyState.derived("main_fingerprint"));

        ProfileSnapshot snapshot = new ProfileSnapshot(values, states);
        Map<String, String> persisted = snapshot.toPersistedMap();
        require("1".equals(persisted.get("_profile.schema")), "schema");
        require("".equals(persisted.get("ro.test.exact_empty")), "exact empty");
        require("exact".equals(persisted.get("_profile.state.ro.test.exact_empty")), "exact state");
        require(!persisted.containsKey("memory.total_kb"), "passthrough value omitted");
        require("passthrough".equals(persisted.get("_profile.state.memory.total_kb")), "passthrough state");
        require("derived:main_fingerprint".equals(persisted.get("_profile.state.ro.build.fingerprint")), "derived state");

        ProfileSnapshot restored = ProfileSnapshot.fromPersistedMap(persisted);
        require(restored.states().equals(states), "state round trip");
        require(restored.values().equals(values), "value round trip");
        require(restored.profileKeys().equals(states.keySet()), "ownership round trip");

        boolean rejected = false;
        try {
            PropertyState.parse("derived:");
        } catch (IllegalArgumentException expected) {
            rejected = true;
        }
        require(rejected, "derived algorithm required");
        System.out.println("PASS: profile snapshot state and persistence matrix");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
```

Add the new production sources and test process to `tools/run_config_manager_tests.py`. Reuse its temporary compilation approach; do not add JUnit.

- [ ] **Step 3: Run the new test and verify RED**

Run:

```bash
python3 tools/run_config_manager_tests.py
```

Expected: compilation fails because `PropertyState` and `ProfileSnapshot` do not exist. Existing six JVM checks and the S23 expansion check must remain otherwise unchanged.

- [ ] **Step 4: Implement immutable state parsing**

Create `PropertyState` with this complete behavior:

```java
package com.devicespooflab.hooks.profile;

import java.util.Locale;

public final class PropertyState {
    public enum Kind { EXACT, DERIVED, PASSTHROUGH, ABSENT }
    private static final PropertyState EXACT = new PropertyState(Kind.EXACT, "");
    private static final PropertyState PASSTHROUGH = new PropertyState(Kind.PASSTHROUGH, "");
    private static final PropertyState ABSENT = new PropertyState(Kind.ABSENT, "");

    private final Kind kind;
    private final String algorithm;

    private PropertyState(Kind kind, String algorithm) {
        this.kind = kind;
        this.algorithm = algorithm;
    }

    public static PropertyState exact() { return EXACT; }
    public static PropertyState passthrough() { return PASSTHROUGH; }
    public static PropertyState absent() { return ABSENT; }

    public static PropertyState derived(String algorithm) {
        if (algorithm == null || algorithm.trim().isEmpty()) {
            throw new IllegalArgumentException("derived algorithm required");
        }
        return new PropertyState(Kind.DERIVED, algorithm.trim());
    }

    public Kind kind() { return kind; }
    public String algorithm() { return algorithm; }

    public String serialize() {
        if (kind == Kind.DERIVED) return "derived:" + algorithm;
        return kind.name().toLowerCase(Locale.ROOT);
    }

    public static PropertyState parse(String value) {
        if (value == null) throw new IllegalArgumentException("state is null");
        if (value.equals("exact")) return exact();
        if (value.equals("passthrough")) return passthrough();
        if (value.equals("absent")) return absent();
        if (value.startsWith("derived:")) return derived(value.substring(8));
        throw new IllegalArgumentException("unknown property state: " + value);
    }

    @Override public boolean equals(Object other) {
        if (!(other instanceof PropertyState)) return false;
        PropertyState that = (PropertyState) other;
        return kind == that.kind && algorithm.equals(that.algorithm);
    }

    @Override public int hashCode() { return 31 * kind.hashCode() + algorithm.hashCode(); }
}
```

- [ ] **Step 5: Implement snapshot ownership and flat persistence**

Implement `ProfileSnapshot` so its constructor rejects null keys/states, a state map entry with no key, or an original value whose state is not `EXACT`. Copy both maps into unmodifiable maps. `profileKeys()` returns `states.keySet()`. `toPersistedMap()` writes schema, all states and exact values. `fromPersistedMap()` reads only `_profile.state.*`, parses states and attaches original values only for exact entries; module keys are ignored.

Use these exact persistence signatures:

```java
public Map<String, String> toPersistedMap() {
    Map<String, String> out = new LinkedHashMap<>();
    out.put("_profile.schema", "1");
    for (Map.Entry<String, PropertyState> entry : states.entrySet()) {
        out.put("_profile.state." + entry.getKey(), entry.getValue().serialize());
        if (entry.getValue().kind() == PropertyState.Kind.EXACT) {
            String key = entry.getKey();
            if (!values.containsKey(key)) {
                throw new IllegalStateException("exact value missing for " + key);
            }
            out.put(key, values.get(key));
        }
    }
    return out;
}

public static ProfileSnapshot fromPersistedMap(Map<String, String> raw) {
    Map<String, String> values = new LinkedHashMap<>();
    Map<String, PropertyState> states = new LinkedHashMap<>();
    for (Map.Entry<String, String> entry : raw.entrySet()) {
        String marker = entry.getKey();
        if (!marker.startsWith("_profile.state.")) continue;
        String key = marker.substring("_profile.state.".length());
        if (key.isEmpty()) throw new IllegalArgumentException("empty profile key");
        PropertyState state = PropertyState.parse(entry.getValue());
        states.put(key, state);
        if (state.kind() == PropertyState.Kind.EXACT) {
            if (!raw.containsKey(key)) {
                throw new IllegalArgumentException("exact value missing for " + key);
            }
            values.put(key, raw.get(key));
        }
    }
    return new ProfileSnapshot(values, states);
}
```

- [ ] **Step 6: Run persistence tests GREEN**

Run:

```bash
python3 tools/run_config_manager_tests.py
```

Expected: the new snapshot matrix and all existing JVM checks pass.

- [ ] **Step 7: Commit the isolated state model**

```bash
git add app/src/main/java/com/devicespooflab/hooks/profile/PropertyState.java app/src/main/java/com/devicespooflab/hooks/profile/ProfileSnapshot.java tools/tests/ProfileSnapshotJvmTest.java tools/run_config_manager_tests.py
git commit -m "test: add profile state snapshot model"
```

---

### Task 2: Derivations, expansion and semantic validation

**Files:**
- Create: `app/src/main/java/com/devicespooflab/hooks/profile/ProfileDerivations.java`
- Create: `app/src/main/java/com/devicespooflab/hooks/profile/ProfileSnapshotValidator.java`
- Modify: `app/src/main/java/com/devicespooflab/hooks/profile/ProfileSnapshot.java`
- Modify: `app/src/main/java/com/devicespooflab/hooks/ui/DeviceProfile.java`
- Modify: `app/src/main/java/com/devicespooflab/hooks/ui/AndroidVersionTable.java` (add `odm_dlkm` to shared fingerprint/version expansion)
- Test: `tools/tests/ProfileSnapshotJvmTest.java`

**Interfaces:**
- Adds: `snapshot.resolve(String key)`, `resolvedValues()`, `toLegacyPropertyMap()`, `isMainFingerprintCanonical()`.
- Internal derivation entry point: `ProfileDerivations.evaluate(String algorithm, String key, ProfileSnapshot snapshot, Set<String> visiting)`; the same `visiting` set is shared through nested resolution.
- Adds: `DeviceProfile.toSnapshot()`, `stateOverrides`, `partitionPolicies`.
- `partitionPolicies` maps partition name to `PropertyState.Kind.DERIVED`, `PASSTHROUGH` or `ABSENT`; `EXACT` is invalid as a partition policy.
- Persist policies as `_profile.partition.<name>=derived|passthrough|absent`; they are internal metadata, not profile ownership keys.
- Adds: `ProfileSnapshotValidator.validate(ProfileSnapshot)` for built-in presets and `validate(ProfileSnapshot, ValidationMode)` for explicit validation context.
- `ValidationMode` is `BUILT_IN_PRESET` or `USER_PROFILE`. Only `BUILT_IN_PRESET` requires main Android 15/SDK 35; user profiles still require internally consistent values but may use another selector version.
- `resolvedValues()` includes exact and successfully derived values only. `toLegacyPropertyMap()` is only for manual-edit diffs and emits an empty string for passthrough/absent; it is never used by runtime hooks. It is total for incomplete edits: a failed derivation produces an empty legacy value while semantic validation reports the offending key instead of throwing from the dialog.

- [ ] **Step 1: Add failing derivation and effective-validation tests**

Append tests that build a complete profile with `brand=samsung`, `name=dm3qxxx`, `device=dm3q`, `release=15`, `buildId=AP3A.240905.015.A2` and `incremental=S918BXXU8DYD9`. Assert:

```java
DeviceProfile profile = new DeviceProfile();
profile.brand = "samsung";
profile.manufacturer = "samsung";
profile.model = "SM-S918B";
profile.name = "dm3qxxx";
profile.device = "dm3q";
profile.board = "kalama";
profile.hardware = "qcom";
profile.platform = "kalama";
profile.buildId = "AP3A.240905.015.A2";
profile.incremental = "S918BXXU8DYD9";
profile.securityPatch = "2025-04-01";
profile.release = "15";
profile.sdk = 35;
profile.fingerprint = "samsung/dm3qxxx/dm3q:15/AP3A.240905.015.A2/S918BXXU8DYD9:user/release-keys";
profile.characteristics = "phone";
profile.memoryKb = 0;
profile.egl = "adreno";

ProfileSnapshot snapshot = profile.toSnapshot();
String expected = "samsung/dm3qxxx/dm3q:15/AP3A.240905.015.A2/S918BXXU8DYD9:user/release-keys";
require(expected.equals(snapshot.resolve("ro.build.fingerprint")), "derived fingerprint");
require(snapshot.isMainFingerprintCanonical(), "canonical fingerprint");
require(snapshot.states().get("memory.total_kb").kind() == PropertyState.Kind.PASSTHROUGH, "unknown memory is passthrough");
require(!snapshot.resolvedValues().containsKey("memory.total_kb"), "no fabricated memory");
require(snapshot.resolvedValues().get("ro.hardware.vulkan").equals("adreno"), "vulkan derives from egl");
require(ProfileSnapshotValidator.validate(snapshot).isEmpty(), "valid effective snapshot");

profile.props.put("ro.build.version.sdk", "34");
ProfileSnapshot invalid = profile.toSnapshot();
List<String> errors = ProfileSnapshotValidator.validate(invalid);
require(errors.stream().anyMatch(error -> error.contains("ro.build.version.sdk")),
        "effective SDK override is rejected");
```

The contradictory exact value enters through the real `props` expansion contract. The resulting effective `ro.build.version.sdk=34` conflicts with the built-in preset requirement even though the top-level `sdk` field is 35.

Also add tests for: effective SDK 36→35 and 35→36 through `props`, exact `36.1`, invalid build epochs/product SDK/API level, exact zero screen dimensions, an incomplete manual edit that returns a legacy map without throwing, and a custom partial `USER_PROFILE` whose missing fields remain passthrough. Present exact-empty main fields are rejected, while absent/passthrough main fields remain valid. The incomplete fingerprint validation error names both `ro.build.fingerprint` and the missing input key.

Also add an absent-partition contradiction test: mark `system_dlkm` absent and place an exact `ro.system_dlkm.build.fingerprint` override in `props`; expect `absent partition` from the validator. Verify `AndroidVersionTable.buildUpdates()` does not add `ro.odm_dlkm.build.version.release*` without evidence; state-aware version handling is completed in Task 5.

- [ ] **Step 2: Run derivation tests RED**

Run:

```bash
python3 tools/run_config_manager_tests.py
```

Expected: failure because `toSnapshot()`, derivations and the validator are not implemented.

- [ ] **Step 3: Implement recursive snapshot resolution**

Add to `ProfileSnapshot`:

```java
public String resolve(String key) {
    return resolve(key, new HashSet<>());
}

String resolve(String key, Set<String> visiting) {
    PropertyState state = states.get(key);
    if (state == null) return null;
    if (state.kind() == PropertyState.Kind.EXACT) return values.get(key);
    if (state.kind() != PropertyState.Kind.DERIVED) return null;
    if (!visiting.add(key)) throw new IllegalStateException("derivation cycle at " + key);
    try {
        return ProfileDerivations.evaluate(state.algorithm(), key, this, visiting);
    } finally {
        visiting.remove(key);
    }
}

public Map<String, String> resolvedValues() {
    Map<String, String> out = new LinkedHashMap<>();
    for (String key : states.keySet()) {
        String value = resolve(key);
        if (value != null) out.put(key, value);
    }
    return out;
}

public Map<String, String> toLegacyPropertyMap() {
    Map<String, String> out = new LinkedHashMap<>();
    for (String key : states.keySet()) {
        String value = resolve(key);
        out.put(key, value == null ? "" : value);
    }
    return out;
}
```

`isMainFingerprintCanonical()` resolves `ro.build.fingerprint` and compares it with a fresh `main_fingerprint` derivation. Catch `IllegalStateException` and return false for an invalid/incomplete profile.

- [ ] **Step 4: Implement named pure derivations**

`ProfileDerivations.evaluate()` supports exactly these names and rejects any other name:

- `main_fingerprint`: `<brand>/<name>/<device>:<release>/<build>/<incremental>:user/release-keys`.
- `partition_fingerprint`: main fingerprint unless the current key has an exact override.
- `partition_release`: main release for a partition not carrying an exact GRF release.
- `build_id_prefix`: first four characters of `ro.build.id`, or the whole shorter ID.
- `sdk_full`: empty for SDK below 36, otherwise `<sdk>.0` unless an exact minor value is supplied.
- `abi32` / `abi64`: filter `ro.product.cpu.abilist` using the existing ABI names.
- `build_date` / `build_date_utc`: use the existing UTC formatting logic; never copy another build's epoch.
- `vulkan_from_egl`: resolve `ro.hardware.egl`.
- `build_description` and `build_flavor`: preserve the existing canonical formats.

For example, the main fingerprint branch is:

```java
case "main_fingerprint": {
    String brand = snapshot.resolve("ro.product.brand", visiting);
    String name = snapshot.resolve("ro.product.name", visiting);
    String device = snapshot.resolve("ro.product.device", visiting);
    String release = snapshot.resolve("ro.build.version.release", visiting);
    String build = snapshot.resolve("ro.build.id", visiting);
    String incremental = snapshot.resolve("ro.build.version.incremental", visiting);
    if (brand == null || name == null || device == null || release == null
            || build == null || incremental == null
            || brand.isEmpty() || name.isEmpty() || device.isEmpty()
            || release.isEmpty() || build.isEmpty() || incremental.isEmpty()) {
        throw new IllegalStateException("main_fingerprint inputs are incomplete");
    }
    return brand + "/" + name + "/" + device + ":" + release + "/" + build
            + "/" + incremental + ":user/release-keys";
}
```

- [ ] **Step 5: Expand `DeviceProfile` into states and values**

Add:

```java
public final Map<String, PropertyState> stateOverrides = new LinkedHashMap<>();
public final Map<String, PropertyState.Kind> partitionPolicies = new LinkedHashMap<>();
```

`toSnapshot()` must:

1. Expand existing fields using current canonical rules.
2. Mark canonical fingerprints/prefixes/ABI lists/dates/Vulkan as named derivations.
3. Mark exact build and hardware fields as exact.
4. Map zero `memoryKb`, screen dimensions, density and CPU cores to passthrough instead of an exact empty value.
5. Map missing baseband to absent and missing kernel version to passthrough. Mark `ro.build.version.sdk_full` absent below SDK 36; use the named SDK derivation only for versions that expose the property.
6. Apply partition policies before exact `props`; absent partitions mark all corresponding properties absent and passthrough partitions mark them passthrough.
7. Apply `props` as exact values.
8. Apply `stateOverrides` last, requiring any exact override to have a string value in the expanded map.
9. Classify `sdk_full` from the effective SDK after `props`, not the mutable top-level field; test SDK 36→35, 35→36 and an exact minor value.

Keep `toProperties()` as `toSnapshot().toLegacyPropertyMap()` solely for manual-edit compatibility. `fromConfig()` delegates to a new pure `fromProperties(Map<String,String>)` so legacy normalization does not depend on mutable global state.

- [ ] **Step 6: Implement effective semantic validation**

`ProfileSnapshotValidator.validate()` calls `resolvedValues()` and returns errors rather than throwing for invalid content. Check:

- in `BUILT_IN_PRESET` mode, effective main release is `15` and effective main SDK parses as `35`; in `USER_PROFILE` mode, release/SDK are valid non-empty values and the remaining invariants still apply;
- canonical main fingerprint matches identity/build; a deliberately noncanonical exact user fingerprint is allowed in `USER_PROFILE` mode;
- required main keys are non-empty;
- numeric values are valid, including build/product SDKs, API levels and every emitted build-date epoch;
- resolution pairs are complete; exact zero screen dimensions are rejected when present, while absent/passthrough dimensions are omitted;
- state names/algorithms are known;
- absent partitions have no exact values;
- every profile key has a valid state and every exact value has a state.

A validator error must include the offending key. Unknown derivation/cycle errors become a validation error naming the key instead of escaping as an exception.

- [ ] **Step 7: Run derivation and validation tests GREEN**

Run:

```bash
python3 tools/run_config_manager_tests.py
```

Expected: all state, derivation, effective-validation and previous regression tests pass.

- [ ] **Step 8: Commit expansion and validation**

```bash
git add app/src/main/java/com/devicespooflab/hooks/profile app/src/main/java/com/devicespooflab/hooks/ui/DeviceProfile.java app/src/main/java/com/devicespooflab/hooks/ui/AndroidVersionTable.java tools/tests/ProfileSnapshotJvmTest.java tools/run_config_manager_tests.py
git commit -m "feat: expand validated profile snapshots"
```

---

### Task 3: Real JSON parser and profile metadata

**Files:**
- Modify: `app/src/main/java/com/devicespooflab/hooks/ui/DevicePresets.java`
- Modify: `tools/run_config_manager_tests.py`
- Create: `tools/tests/DevicePresetsJvmTest.java`

**Interfaces:**
- Adds `DevicePresets.parse(String json)` returning `List<DeviceProfile>` and throwing `JSONException`; `load(Context)` delegates to it after reading the asset.
- JSON `states`: object mapping a property key to `exact`, `derived:<algorithm>`, `passthrough` or `absent`.
- JSON `partitions`: object mapping partition name to `derived`, `passthrough` or `absent`.
- Parser test dependency: `org.json:json:20250517`, used only by the JVM test runner.

- [ ] **Step 1: Write a failing real-parser test**

The test invokes the production parser directly, not a hand-built `DeviceProfile`:

```java
List<DeviceProfile> profiles = DevicePresets.parse(
    "[{\"brand\":\"samsung\",\"manufacturer\":\"samsung\",\"model\":\"SM-S918B\","
    + "\"name\":\"dm3qxxx\",\"device\":\"dm3q\",\"board\":\"kalama\","
    + "\"hardware\":\"qcom\",\"platform\":\"kalama\",\"buildId\":\"AP3A.240905.015.A2\","
    + "\"incremental\":\"S918BXXU8DYD9\",\"securityPatch\":\"2025-04-01\","
    + "\"release\":\"15\",\"sdk\":35,\"fingerprint\":\"samsung/dm3qxxx/dm3q:15/AP3A.240905.015.A2/S918BXXU8DYD9:user/release-keys\","
    + "\"memoryKb\":0,\"states\":{\"memory.total_kb\":\"passthrough\"},"
    + "\"partitions\":{\"system_dlkm\":\"absent\"}}]"
);
require(profiles.size() == 1, "one profile");
require(profiles.get(0).stateOverrides.get("memory.total_kb").kind()
        == PropertyState.Kind.PASSTHROUGH, "real state parser");
require(profiles.get(0).partitionPolicies.get("system_dlkm")
        == PropertyState.Kind.ABSENT, "real partition parser");
```

Also test malformed JSON and an invalid state; both must throw `JSONException` with the property/state context.

- [ ] **Step 2: Run parser test RED**

Run the custom JVM runner. Expected: `DevicePresets.parse(String)` is missing and parser test compilation fails.

- [ ] **Step 3: Add the test-only org.json artifact to the runner**

Declare the exact dependency in `tools/run_config_manager_tests.py`:

```python
ORG_JSON_VERSION = "20250517"
ORG_JSON_URL = (
    "https://repo1.maven.org/maven2/org/json/json/"
    + ORG_JSON_VERSION + "/json-" + ORG_JSON_VERSION + ".jar"
)
```

Download it into the runner's temporary directory and validate the artifact before use:

```python
request = urllib.request.Request(
    ORG_JSON_URL, headers={"User-Agent": "DeviceSpoofLab-JVM-Tests"}
)
with urllib.request.urlopen(request, timeout=30) as response:
    payload = response.read()
if not payload.startswith(b"PK\x03\x04"):
    raise ValueError("org.json artifact is not a jar")
jar_path = temporary / "json-20250517.jar"
jar_path.write_bytes(payload)
with zipfile.ZipFile(jar_path) as jar:
    if "org/json/JSONObject.class" not in jar.namelist():
        raise ValueError("org.json JSONObject is missing")
```

Add that jar to `javac` and runtime classpaths. Do not add it to the Android app's production dependencies.

Add small compile-only stubs for `android.content.Context` and `android.content.res.AssetManager` so `DevicePresets.java` compiles; the test calls `parse(String)` and does not execute Android `Context` methods.

- [ ] **Step 4: Implement parsing through one production path**

Refactor `load(Context)` so asset I/O remains there and all JSON behavior goes through:

```java
public static List<DeviceProfile> parse(String json) throws JSONException {
    JSONArray array = new JSONArray(json);
    List<DeviceProfile> presets = new ArrayList<>();
    for (int i = 0; i < array.length(); i++) {
        DeviceProfile profile = parse(array.getJSONObject(i));
        List<String> errors = ProfileSnapshotValidator.validate(
                profile.toSnapshot(), ProfileSnapshotValidator.ValidationMode.BUILT_IN_PRESET);
        if (!errors.isEmpty()) {
            throw new JSONException("Preset " + i + ": " + String.join("; ", errors));
        }
        presets.add(profile);
    }
    return presets;
}
```

Extend `parse(JSONObject)` to read `states` and `partitions`, converting each value with `PropertyState.parse()` / partition policy parsing and wrapping invalid metadata in `JSONException` with the profile index and key. Existing fields and `props` keep their current behavior.

- [ ] **Step 5: Run real parser tests GREEN**

Run:

```bash
python3 tools/run_config_manager_tests.py
```

Expected: the real org.json parser tests and all previous tests pass. The Android APK dependency list remains unchanged.

- [ ] **Step 6: Commit parser coverage**

```bash
git add app/src/main/java/com/devicespooflab/hooks/ui/DevicePresets.java tools/run_config_manager_tests.py tools/tests/DevicePresetsJvmTest.java
git commit -m "test: exercise real device preset parser"
```

---

### Task 4: Raw-first legacy migration and baselines

**Files:**
- Create: `app/src/main/java/com/devicespooflab/hooks/utils/LegacyProfileSupport.java`
- Create: `app/src/main/java/com/devicespooflab/hooks/utils/LegacyPixelBaseline.java`
- Create: `app/src/main/java/com/devicespooflab/hooks/utils/DefaultS23Profile.java` (canonical S23 preset constructor used by the real empty-load path)
- Modify: `app/src/main/java/com/devicespooflab/hooks/utils/ConfigManager.java`
- Modify: `app/src/main/java/com/devicespooflab/hooks/MainActivity.java:114-123,775-808`
- Create: `tools/tests/fixtures/pixel-v1.1.conf`
- Create: `tools/tests/fixtures/pixel-v1.2.conf`
- Create: `tools/tests/fixtures/pixel-v1.3.conf`
- Create: `tools/tests/fixtures/custom-partial.conf`
- Test: `tools/tests/ConfigManagerJvmTest.java`

**Interfaces:**
- Adds `LegacyProfileSupport.normalizeLegacy(Map<String,String> raw, ProfileSnapshot s23Default, Map<String,String> moduleDefaults)` returning a complete persisted map with state markers and module defaults supplied by `ConfigManager`.
- Adds `LegacyProfileSupport.isModuleSettingKey(String key)`.
- `LegacyPixelBaseline.create()` returns a mutable complete map frozen from v1.3.
- Adds `ConfigManager.currentProfile()`, `getProfileState(String)`, `getProfileValue(String)` and `getProfileLong(String)`.
- Unknown keys after normalization resolve as passthrough.

- [ ] **Step 1: Import real historical fixtures**

Use the actual commits, not reconstructed examples:

```bash
git show 410eb85:device_profile.conf > tools/tests/fixtures/pixel-v1.1.conf
git show 9f185a5:device_profile.conf > tools/tests/fixtures/pixel-v1.2.conf
git show 3d02bef:device_profile.conf > tools/tests/fixtures/pixel-v1.3.conf
```

Create `custom-partial.conf` with only:

```properties
ro.product.brand=custom
ro.product.manufacturer=Custom
ro.product.model=Custom Phone
ro.product.name=custom_product
ro.product.device=custom_device
ro.build.version.release=14
ro.build.version.sdk=34
locale.language=es
locale.country=ES
```

- [ ] **Step 2: Add failing full-load migration tests**

For each Pixel fixture, call `LegacyProfileSupport.normalizeLegacy()` and then `ConfigManager` normalization through the raw-load entry point. Assert that the resulting map has no `SM8550`, `Adreno (TM) 740`, S23 CPU parts or `dm3q` values and that its original Android release is preserved. Assert the v1.1 missing fields are filled only from the frozen Pixel baseline.

For the custom fixture assert:

```java
require(!result.containsKey("ro.soc.model"), "custom SoC remains unknown");
require(!result.containsKey("gpu.vendor"), "custom GPU remains unknown");
require("14".equals(result.get("ro.build.version.release")), "custom release preserved");
require("es".equals(result.get("locale.language")), "module setting preserved");
require(!ProfileSnapshot.fromPersistedMap(result).states().containsKey("ro.soc.model"),
        "unknown custom field needs no synthetic ownership marker");
require(ConfigManager.getProfileState("ro.soc.model").kind()
        == PropertyState.Kind.PASSTHROUGH, "unknown profile field is passthrough");
```

For an empty raw map, assert exact equality with the S23 default snapshot's persisted map. For an existing unreadable path, assert that no write occurs.

Add a stateful in-memory `SharedPreferences` implementation to the test stub. Publish a normalized snapshot with `publishToRemotePreferences()`, reload it with `loadFromRemotePreferences()` and assert exact-empty, derived, passthrough and absent markers survive. The XposedServiceBridge test stub returns that in-memory instance instead of null for this test; all other tests keep the no-binder behavior.

- [ ] **Step 3: Run migration tests RED**

Run the custom runner. Expected: v1.1 fails on S23 SoC/GPU/CPU residue and custom fields are incorrectly populated before normalization.

- [ ] **Step 4: Generate the frozen complete Pixel baseline**

Generate `LegacyPixelBaseline.java` from the real v1.3 `device_profile.conf`; do not copy the current S23 defaults. Use this deterministic generator and inspect the resulting Java file:

```python
import json
import subprocess
from pathlib import Path

raw = subprocess.check_output(
    ["git", "show", "3d02bef:device_profile.conf"], text=True
)
values = {}
for line in raw.splitlines():
    line = line.strip()
    if line and not line.startswith("#") and "=" in line:
        key, value = line.split("=", 1)
        values[key.strip()] = value.strip()

lines = [
    "package com.devicespooflab.hooks.utils;",
    "",
    "import java.util.LinkedHashMap;",
    "import java.util.Map;",
    "",
    "// Frozen from commit 3d02bef's Pixel 7 Pro v1.3 reference config.",
    "final class LegacyPixelBaseline {",
    "    static Map<String, String> create() {",
    "        Map<String, String> values = new LinkedHashMap<>();",
]
for key, value in values.items():
    lines.append(f"        values.put({json.dumps(key)}, {json.dumps(value)});")
lines.extend([
    "        return values;",
    "    }",
    "",
    "    private LegacyPixelBaseline() {}",
    "}",
    "",
])
Path("app/src/main/java/com/devicespooflab/hooks/utils/LegacyPixelBaseline.java").write_text(
    "\n".join(lines), encoding="utf-8"
)
```

- [ ] **Step 5: Make historical migration pure and normalize before defaults**

Move the existing `getLegacyDefaultUpdates()` rules into `LegacyProfileSupport` as a pure operation over a supplied raw map and `LegacyPixelBaseline.create()`. Preserve every existing condition and replacement. Replace calls to `getRawProperty(key)` with `raw.getOrDefault(key, "")`; do not call `ConfigManager.init()` from this historical operation.

`normalizeLegacy()` must:

1. Copy raw and run historical rules before rehydration.
2. Return S23 only when raw is empty.
3. For the historical Pixel, apply the migrated values over the frozen baseline and convert canonical fields to their named states.
4. For a custom profile, mark present values exact and missing profile fields passthrough; do not add S23/Pixel values.
5. Apply module defaults only when missing.
6. Preserve `_defaults_v13=1` after migration so old migrations are not repeated.

Legacy blank strings use the old property's documented semantics: known canonical values become named derivations, masked/unset properties become absent and runtime metrics without evidence become passthrough. No new S23 baseline is consulted for an existing profile.

- [ ] **Step 6: Route all ConfigManager loading through raw-first normalization**

Change file loading so no-file returns an empty raw map rather than the S23 map. `reload()`, initial `init()` and remote loading all call the same normalization function before assigning `allProperties`. Remove the old S23-based `fillFromDefaults()` path.

Implement:

```java
public static PropertyState getProfileState(String key) {
    ProfileSnapshot snapshot = currentProfile();
    PropertyState state = snapshot.states().get(key);
    return state == null ? PropertyState.passthrough() : state;
}

public static String getProfileValue(String key) {
    try {
        return currentProfile().resolve(key);
    } catch (IllegalStateException error) {
        android.util.Log.w("DeviceSpoofLab", "Profile resolution failed for " + key);
        return null;
    }
}

public static Long getProfileLong(String key) {
    PropertyState state = getProfileState(key);
    if (state.kind() != PropertyState.Kind.EXACT
            && state.kind() != PropertyState.Kind.DERIVED) {
        return null;
    }
    String value = getProfileValue(key);
    if (value == null || value.isEmpty()) return null;
    try {
        return Long.valueOf(value);
    } catch (NumberFormatException error) {
        return null;
    }
}
```

`currentProfile()` is synchronized with reload/setters, reads the normalized snapshot and sanitizes invalid derivations to passthrough per key. `getDefaultProfileSnapshot()` returns `DefaultS23Profile.create().toSnapshot()` so the real empty-load path equals the parsed S23 asset without heuristic props copying. Central `saveConfig()` and `publishToRemotePreferences()` guards refuse writes after a file read failure; a later valid remote/XSharedPreferences load clears that failure and normalizes normally.

- [ ] **Step 7: Persist normalization once in MainActivity**

Remove both `ensureConfigFile()` before reload and the separate `migrateLegacyDefaults()` call. `ConfigManager.reload()` reads/normalizes raw state first; `MainActivity` then persists the resulting map through `saveConfig()`, which already creates the parent and file. This avoids writing S23 before classifying an existing configuration. No existing unreadable file is replaced.

- [ ] **Step 8: Run migration fixtures GREEN**

Run:

```bash
python3 tools/run_config_manager_tests.py
```

Expected: v1.1/v1.2/v1.3/custom/new-install tests and all previous checks pass.

- [ ] **Step 9: Commit raw-first migration**

```bash
git add app/src/main/java/com/devicespooflab/hooks/utils app/src/main/java/com/devicespooflab/hooks/MainActivity.java tools/tests
git commit -m "fix: normalize legacy profiles before defaults"
```

---

### Task 5: Atomic profile replacement and state-aware version changes

**Files:**
- Modify: `app/src/main/java/com/devicespooflab/hooks/utils/ConfigManager.java`
- Modify: `app/src/main/java/com/devicespooflab/hooks/ui/AndroidVersionTable.java`
- Modify: `app/src/main/java/com/devicespooflab/hooks/MainActivity.java:219-329`
- Test: `tools/tests/ProfileTransitionJvmTest.java`

**Interfaces:**
- Adds `ConfigManager.replaceProfile(ProfileSnapshot)` returning `void` and throwing `IllegalArgumentException` before mutation on invalid input.
- Adds `ConfigManager.applyProfileChanges(Map<String,String>)`; every manual diff value is stored with an explicit `exact` marker so a previously unknown key cannot remain passthrough.
- Adds `AndroidVersionTable.withAndroidVersion(ProfileSnapshot current, Entry entry)` returning a new complete snapshot.
- MainActivity preset selection calls `replaceProfile(preset.toSnapshot())`.
- Manual editing keeps `changedProperties()` partial-diff behavior.
- Version stepper calls `replaceProfile(AndroidVersionTable.withAndroidVersion(currentProfile(), entry))`.

- [ ] **Step 1: Write failing transition tests**

Parse all 19 real presets. For every ordered A/B pair:

1. Start from A plus `identifier.gaid=keep-me`, `locale.language=es` and an A-specific arbitrary `props` key.
2. Call `replaceProfile(B.toSnapshot())`.
3. Compare the resulting profile snapshot with B, including states.
4. Assert module values are unchanged and no A-only key survives.
5. Assert repeated B is identical and A→B→C equals A→C.

The test prints the ordered pair count and must assert `361`. Include PKC110→S23 to prove `ro.boot.ddr_size`, `odm_dlkm` and `ro.zygote` do not survive, and S23→PKC110 to prove S23-only `cpuinfo.*` values do not survive.

Add tests for recovery from a malformed previous marker/value, invalid replacement without mutation, `_generation` preservation, null manual keys, exact same-major `sdk_full=36.1` and exact build dates on every supported partition.

Add a manual-edit test: start with no `ro.soc.model` marker, call `applyProfileChanges()` with `ro.soc.model=custom-soc`, then assert the stored value and `_profile.state.ro.soc.model=exact`.

For version tests, use an S23 profile and `AndroidVersionTable.get(9)`. Change to another entry and assert exact GRF vendor fingerprints are unchanged, a canonical main fingerprint is re-derived and a deliberately noncanonical exact main fingerprint is preserved. Assert previous build dates/host/user are not copied to the new build.

- [ ] **Step 2: Run transition tests RED**

Run the custom runner. Expected: PKC110/S23 transitions retain cross-profile keys and the current version table rewrites exact GRF fingerprints.

- [ ] **Step 3: Implement atomic replacement**

Use this mutation rule in `replaceProfile()`:

```java
public static synchronized void replaceProfile(ProfileSnapshot replacement) {
    List<String> errors = ProfileSnapshotValidator.validate(
            replacement, ProfileSnapshotValidator.ValidationMode.USER_PROFILE);
    if (!errors.isEmpty()) {
        throw new IllegalArgumentException(String.join("; ", errors));
    }
    ProfileSnapshot current = currentProfile();
    Map<String, String> updated = new HashMap<>(allProperties == null
            ? Collections.emptyMap() : allProperties);
    for (String key : current.profileKeys()) {
        updated.remove(key);
        updated.remove("_profile.state." + key);
    }
    updated.putAll(replacement.toPersistedMap());
    allProperties = Collections.unmodifiableMap(updated);
    resetCaches();
}
```

Do not clear module keys or the remote generation marker. In addition to the parsed current snapshot, remove every raw `_profile.state.*` and `_profile.partition.*` marker and the original value associated with each state marker. This recovers replacement even when the previous snapshot was malformed. `schedulePersist()` and the existing publication path remain responsible for disk/remote output.

- [ ] **Step 4: Implement state-aware version transformation**

`withAndroidVersion()` copies the complete current snapshot, updates main release/SDK/build fields and invalidates previous build-only metadata according to its state. Re-derive a canonical main fingerprint; preserve a noncanonical exact fingerprint. Never alter exact vendor/ODM/bootimage/DLKM GRF fingerprints. Previous main/vendor/ODM and every supported system/product/system_ext/bootimage/vendor_dlkm/odm_dlkm/system_dlkm build date, host and user become passthrough unless an exact rule for the new build exists. Same-major exact sdk_full minors survive; downgrades below 36 mark sdk_full absent.

Return a new snapshot and let the validator reject any inconsistent result before `replaceProfile()` mutates state.

- [ ] **Step 5: Update MainActivity without UI changes**

In `showPresetPicker()` use:

```java
index -> {
    ConfigManager.replaceProfile(presets.get(index).toSnapshot());
    schedulePersist();
    renderDeviceValue();
    androidVersionIdx = AndroidVersionTable.currentIndex();
    renderAndroidVersion();
}
```

In the version stepper, create the transformed snapshot and call `replaceProfile()` rather than `setProperties(buildUpdates(entry))`. Manual device editing continues through `changedProperties()`, but `applyDeviceProperties()` delegates to `applyProfileChanges()`:

```java
public static synchronized void applyProfileChanges(Map<String, String> changes) {
    Map<String, String> updates = new HashMap<>(changes);
    for (String key : changes.keySet()) {
        if (key == null) continue;
        updates.put("_profile.state." + key, "exact");
    }
    setProperties(updates);
}
```

This changes only the internal persistence of edited values; no dialog or layout changes.

- [ ] **Step 6: Run all 361 transitions GREEN**

Run:

```bash
python3 tools/run_config_manager_tests.py
```

Expected: `361` ordered transitions pass, version/GRF tests pass and all previous tests remain green.

- [ ] **Step 7: Commit replacement semantics**

```bash
git add app/src/main/java/com/devicespooflab/hooks/utils/ConfigManager.java app/src/main/java/com/devicespooflab/hooks/ui/AndroidVersionTable.java app/src/main/java/com/devicespooflab/hooks/MainActivity.java tools/tests/ProfileTransitionJvmTest.java
git commit -m "fix: replace complete profile on preset changes"
```

---

### Task 6: Runtime hooks respect missing numeric evidence

**Files:**
- Modify: `app/src/main/java/com/devicespooflab/hooks/utils/ConfigManager.java`
- Modify: `app/src/main/java/com/devicespooflab/hooks/hooks/HardwareHooks.java`
- Modify: `app/src/main/java/com/devicespooflab/hooks/hooks/DisplayHooks.java`
- Modify: `app/src/main/java/com/devicespooflab/hooks/hooks/BatteryHooks.java`
- Modify: `app/src/main/java/com/devicespooflab/hooks/hooks/StorageHooks.java`
- Modify: `app/src/main/java/com/devicespooflab/hooks/hooks/WebViewHooks.java`
- Test: `tools/tests/RuntimeHooksJvmTest.java`

**Interfaces:**
- `ConfigManager` numeric profile accessors return boxed nullable values for absent/passthrough: `Long getProfileLong(String)` and `Integer getProfileInt(String)` are the common entry points.
- Existing numeric convenience getters either return boxed values or delegate to an explicit non-profile default only for genuine module settings, never for profile evidence.
- `BatteryHooks.overrideFor(int id)` returns `Long` or `null` and is called by both int/long hook paths.
- `StorageHooks.value(int what)` returns `Long` or `null`; `BLOCK_SIZE` remains a real constant.
- `HardwareHooks.applyMemoryInfo(ActivityManager.MemoryInfo memInfo, Long configuredTotalBytes, Long configuredAvailableBytes)` is the production logic called by the real hook and accepts boxed configured totals/available values.
- WebView uses JavaScript `null` for missing memory, not `0`.

- [ ] **Step 1: Write failing runtime tests**

Cover these exact cases with controlled original values:

```java
require(BatteryHooks.overrideFor(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER) == null,
        "passthrough charge counter leaves original");
require(StorageHooks.value(1) == null, "passthrough storage total leaves original");
```

For memory, use an original `totalMem=8 GiB`, `availMem=3 GiB`, a passthrough profile and assert both remain exactly unchanged. Then use exact total/available values and assert they are applied. Add an exact-total/passthrough-available case to prove that only `totalMem` changes and the original `availMem` remains unchanged; no fixed 2 GiB subtraction or implicit ratio is invented.

For WebView, generate the script with passthrough memory and assert it contains `var MEMORY = null;` and a guard `MEMORY !== null`. With an exact 8 GiB measurement, assert `var MEMORY = 8;`.

Add passthrough CPU/display cases: `HardwareHooks` leaves the original core-count result untouched when `getProfileInt("hardware.cpu.cores")` is null, and `DisplayHooks` leaves original `Point`, `DisplayMetrics` and `Rect` results untouched when width, height or density is missing, even if `hooks.spoof_display=1`. Exact positive values still apply.

- [ ] **Step 2: Run runtime tests RED**

Run the custom runner. Runtime hook tests use the installed `android.jar` as compile classpath plus small Xposed/object stubs; no Android API or library is added to the APK. Expected: passthrough currently produces 12 GiB memory, historical battery counters and fixed storage values.

- [ ] **Step 3: Remove profile numeric constants**

Route memory, battery and storage accessors through `getProfileLong()`. Route core count, screen width/height and density through the equivalent `getProfileInt()`. Return `null` for passthrough, absent, missing or malformed values. Exact zero remains zero. Do not use `-1` as a sentinel. Remove the old 12 GiB, 8-core and Pixel display fallbacks from profile reads. `getCpuCoreCount()` returns only `hardware.cpu.cores`; legacy `cpuinfo.cores` is copied to that key during normalization only when no hardware value or explicit passthrough decision exists.

- [ ] **Step 4: Make hooks conditional on actual values**

For battery, centralize the decision:

```java
static Long overrideFor(int id) {
    if (id == BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER) {
        return ConfigManager.getProfileLong("battery.charge_counter_uah");
    }
    if (id == BatteryManager.BATTERY_PROPERTY_ENERGY_COUNTER) {
        return ConfigManager.getProfileLong("battery.energy_counter_nwh");
    }
    return null;
}
```

Both real hook callbacks return without `setResult()` when this value is null; the int path clamps only a non-null value.

For storage, `value()` returns boxed values and both StatFs/File callbacks return before conversions or `setResult()` when null.

For memory, mutate only fields with configured/derived values. Do not assign `totalMem` or `availMem` when both are passthrough. Apply the core-count result only when `getProfileInt()` is non-null and positive.

For `DisplayHooks`, read boxed width/height/density before mutation. Leave each original `Point`, `DisplayMetrics` or `WindowMetrics` result unchanged when a required value is null or non-positive. `applySpoofedMetrics()` returns without mutation unless all three values are present. The WebView `SPOOF_SCREEN` flag is true only when the user switch is on and width, height and density are all positive; its numeric placeholders are never consumed when that guard is false.

For WebView:

```java
private static String deviceMemoryGb(Long totalBytes) {
    if (totalBytes == null) return "null";
    long mb = totalBytes / (1024L * 1024L);
    if (mb <= 0) return "0";
    long lower = Long.highestOneBit(mb);
    long upper = lower << 1;
    double gb = (mb - lower <= upper - mb ? lower : upper) / 1024.0;
    gb = Math.max(0.25, Math.min(8.0, gb));
    return gb == Math.rint(gb) ? Long.toString((long) gb)
            : String.format(Locale.US, "%s", gb);
}
```

Change the JavaScript condition to:

```java
"      if (MEMORY !== null && nav.deviceMemory !== undefined && nav.deviceMemory !== MEMORY) patchGetter(navProto, 'deviceMemory', constant(MEMORY));\n" +
```

- [ ] **Step 5: Run runtime tests GREEN**

Run:

```bash
python3 tools/run_config_manager_tests.py
```

Expected: original values survive passthrough, exact values still apply and all previous tests pass.

- [ ] **Step 6: Commit runtime evidence handling**

```bash
git add app/src/main/java/com/devicespooflab/hooks/utils/ConfigManager.java app/src/main/java/com/devicespooflab/hooks/hooks/HardwareHooks.java app/src/main/java/com/devicespooflab/hooks/hooks/DisplayHooks.java app/src/main/java/com/devicespooflab/hooks/hooks/BatteryHooks.java app/src/main/java/com/devicespooflab/hooks/hooks/StorageHooks.java app/src/main/java/com/devicespooflab/hooks/hooks/WebViewHooks.java tools/tests/RuntimeHooksJvmTest.java
git commit -m "fix: preserve host metrics for unresolved profile values"
```

---

### Task 7: Native value/absent/passthrough contract

**Files:**
- Create: `app/src/main/cpp/property_state.cpp`
- Modify: `app/src/main/cpp/ds_state.h`
- Modify: `app/src/main/cpp/native_hooks.cpp`
- Modify: `app/src/main/cpp/property_hooks.cpp`
- Modify: `app/src/main/cpp/CMakeLists.txt`
- Modify: `app/src/main/java/com/devicespooflab/hooks/NativeHooks.java`
- Modify: `app/src/main/java/com/devicespooflab/hooks/MainHook.java:383-399`
- Create: `tools/tests/NativePropertyStateTest.cpp`
- Create: `tools/run_native_state_tests.py`

**Interfaces:**
- Adds native `enum class PropertyPresence { PASSTHROUGH, VALUE, ABSENT }`.
- Adds `PropertyPresence ClassifyProperty(const char* name)`.
- `LookupProperty()` continues returning exact/derived values, including empty.
- Java native signature becomes `nativeInstall(HashMap<String,String> props, HashMap<String,String> settings, String[] absent)`.
- `NativeHooks.tryInstall(Map props, Map settings, Set<String> absent)` transports the absent set as a string array.
- `MainHook` passes `ConfigManager.getAbsentProfileKeys()`.

- [ ] **Step 1: Write a failing host-native classification test**

`NativePropertyStateTest.cpp` sets the real native state and checks:

```cpp
#include <cassert>
#include <string>
#include "ds_state.h"

int main() {
    ds::g_props["ro.test.empty"] = "";
    ds::g_props["ro.test.value"] = "15";
    ds::g_absent.insert("ro.test.absent");

    assert(ds::ClassifyProperty("ro.test.empty") == ds::PropertyPresence::VALUE);
    assert(ds::ClassifyProperty("ro.test.value") == ds::PropertyPresence::VALUE);
    assert(ds::ClassifyProperty("ro.test.absent") == ds::PropertyPresence::ABSENT);
    assert(ds::ClassifyProperty("ro.test.host") == ds::PropertyPresence::PASSTHROUGH);

    std::string value;
    assert(ds::LookupProperty("ro.test.empty", value) && value.empty());
    assert(!ds::LookupProperty("ro.test.absent", value));
    assert(!ds::LookupProperty("ro.test.host", value));
    return 0;
}
```

- [ ] **Step 2: Run the host-native test RED**

Run:

```bash
python3 tools/run_native_state_tests.py
```

Expected: compilation fails because `g_absent` and `ClassifyProperty` are missing.

- [ ] **Step 3: Isolate native state from JNI**

Create `property_state.cpp` containing `g_props`, `g_settings`, `g_absent`, `LookupProperty`, `LookupSetting`, `IsVerboseLoggingEnabled` and `ClassifyProperty`. Move those definitions out of `native_hooks.cpp`. Use a small Android log stub only in the host test compile; no LSPLT is loaded by this test.

Classification is:

```cpp
PropertyPresence ClassifyProperty(const char* name) {
    if (name == nullptr) return PropertyPresence::PASSTHROUGH;
    if (g_absent.find(name) != g_absent.end()) return PropertyPresence::ABSENT;
    if (g_props.find(name) != g_props.end()) return PropertyPresence::VALUE;
    return PropertyPresence::PASSTHROUGH;
}
```

Add `property_state.cpp` to the production CMake source list. `LookupProperty()` checks `g_absent` before `g_props` and returns false for an absent key even if malformed input also supplied a value, so absent fails closed.

- [ ] **Step 4: Apply classification in native property find**

In `my_sp_find()` use the real classifier before creating a synthetic property:

```cpp
const char* safeName = name == nullptr ? "" : name;
switch (ds::ClassifyProperty(safeName)) {
    case ds::PropertyPresence::ABSENT:
        return nullptr;
    case ds::PropertyPresence::VALUE: {
        std::string spoofed;
        if (ds::LookupProperty(safeName, spoofed)) return MakeSynthetic(safeName);
        return nullptr;
    }
    case ds::PropertyPresence::PASSTHROUGH:
        break;
}
if (orig_sp_find) return orig_sp_find(name);
return nullptr;
```

Do not treat an empty `g_props` value as absent. `my_sp_get` writes `value[0] = '\0'` for absent when the buffer is non-null and returns zero, preventing stale caller data. Exact-empty returns a synthetic property and also writes the empty value. Any failed JNI conversion clears a pending exception before returning `-1`, preserving the install error contract.

- [ ] **Step 5: Transport the absent set through JNI**

Add the `String[] absent` argument, iterate it with `GetArrayLength`, `GetObjectArrayElement` and `GetStringUTFChars`, populate a temporary `unordered_set`, and assign it atomically with the other native state during install. Any JNI conversion failure clears the temporary install state and returns `-1` as the existing install failure contract requires.

`ConfigManager.getAllSpoofedProperties()` starts from `currentProfile().resolvedValues()` so every exact/derived key is included, including exact-empty and derived values outside `DERIVED_KEYS`. Raw legacy/module values are added only when no explicit profile state exists; serial and build specials use the same profile-aware resolver. A common `isPropertyEnabled()` gate covers IdentifierRegistry plus bootloader/build fingerprint/build ID/display ID/incremental/security patch, and a null special getter is never reinserted through profile resolution. Passthrough and absent profile values are omitted. `getAbsentProfileKeys()` returns profile `ABSENT` keys and legacy masks only when no explicit state exists and the legacy value is empty. Exact, derived and passthrough masked states are never converted to absent. Passthrough appears in neither native collection.

- [ ] **Step 6: Run host-native and JVM tests GREEN**

Run:

```bash
python3 tools/run_native_state_tests.py
python3 tools/run_config_manager_tests.py
```

Expected: exact-empty, exact value, absent and passthrough classifications pass alongside all JVM tests.

- [ ] **Step 7: Commit native state handling**

```bash
git add app/src/main/cpp app/src/main/java/com/devicespooflab/hooks/NativeHooks.java app/src/main/java/com/devicespooflab/hooks/MainHook.java tools/tests/NativePropertyStateTest.cpp tools/run_native_state_tests.py
git commit -m "fix: distinguish native absent and exact empty properties"
```

---

### Task 8: Final catalog states, evidence and release verification

**Files:**
- Modify: `app/src/main/assets/device_presets.json`
- Modify: `app/src/main/java/com/devicespooflab/hooks/utils/ConfigManager.java`
- Modify: `app/src/main/java/com/devicespooflab/hooks/hooks/SystemPropertiesHooks.java` coverage only; `BuildHooks.java` state-aware consumers
- Regenerate: `app/src/main/java/com/devicespooflab/hooks/utils/DefaultS23Profile.java`
- Modify: `device_profile.conf`
- Modify: `docs/device-profiles.md`
- Modify: `README.md`
- Modify: `tools/validate_device_presets.py`
- Modify: `tools/run_config_manager_tests.py`
- Modify: `.gitignore`
- Test: `tools/tests/test_validate_device_presets.py`
- Test: `tools/tests/CatalogMetadataJvmTest.java`
- Test: `tools/tests/StateAwareHooksJvmTest.java`
- Test: `tools/tests/ConfigManagerJvmTest.java`, `DevicePresetsJvmTest.java`, `NativeStateJvmTest.java`

**Interfaces:**
- Every preset includes explicit partition policies and state overrides needed by its evidence.
- The S23 preset includes the verified CPU values currently present in the default, so selecting S23 equals a new S23 installation.
- The effective validator runs on expanded snapshots, not just input JSON.

- [ ] **Step 1: Add failing data and final-artifact tests**

Add tests proving:

- every zero `memoryKb` expands to memory passthrough, never a 12 GiB result;
- S23 contains the verified CPU features/parts/variants/revisions and they are removed after switching to another preset;
- SM-A155F, 2312DRA50G and 23049PCD8G mark `system_dlkm` absent;
- moto g54 keeps `Android/gsi_arm64/generic_arm64:12/SGR1.240805.002.A5/12455839:user/release-keys` as its exact bootimage fingerprint;
- Sony does not pin OEM-overwritten base identities and keeps its DLKM exceptions;
- no Samsung profile asserts an unsupported single/dual baseband format;
- the reference config bytes equal `getDefaultConfigText()` and key sets match in both directions;
- `getDefaultConfigText()` names the S23 default, while saving a selected/custom profile uses the neutral `DeviceSpoofLab-Hooks Config` heading and does not claim it is the S23 default;
- a `props` override that makes effective main SDK/release non-35/non-15 is rejected;
- real `SystemProperties` callbacks preserve exact-empty, resolve derived, ignore passthrough and map absent to the platform empty/default result;
- the real `Build.Partition.getFingerprint()` callback handles absent, passthrough, derived and exact GRF partitions without a main-fingerprint fallback for explicit states;
- real Build static-field logic leaves Sony/unknown SOC and host/user passthrough values untouched, maps absent SOC to `unknown`, and `Build.getLong()` applies the caller default to absent values;
- an actually empty configuration and the generated reference config normalize to the same canonical S23 map in both directions, including static default properties and state markers.

Run the suites and confirm the new checks fail before changing production data.

- [ ] **Step 2: Apply explicit state metadata to all 19 profiles**

For every profile:

- `memoryKb: 0` produces `memory.total_kb=passthrough` and `memory.available_kb=passthrough`.
- Missing `kernel.version` is passthrough; missing baseband follows the property's absent contract.
- Unknown numeric fields use passthrough, not exact empty or historical constants.
- Exact-empty values such as a documented `ro.build.version.base_os` remain exact when that is the real build value.
- Partitions with insufficient evidence are passthrough; only verified nonexistent partitions are absent.

The verified absent set is:

```python
ABSENT_PARTITIONS = {
    "SM-A155F": {"system_dlkm"},
    "2312DRA50G": {"system_dlkm"},
    "23049PCD8G": {"system_dlkm"},
}
```

Do not mark Nothing's undocumented DLKMs absent: insufficient evidence means passthrough. Preserve all exact `odm_dlkm` metadata supplied by Xiaomi/OPlus research.

The evidence review also assigns `system_dlkm=passthrough` to SM-A346E, moto g54 and PHM110, `vendor_dlkm=passthrough` to PHM110 and Nothing, `system_dlkm=passthrough` to Nothing, and `bootimage=passthrough` to Sony. These are not absence claims. Targeted passthrough states cover PJX110 system_dlkm fingerprint and ODM release pair; PKC110 system_dlkm fingerprint/release pair; PHM110 bootimage release pair; moto g35 ODM release pair and bootimage fingerprint. All profiles explicitly set `odm_dlkm=passthrough`, preserving any exact props while preventing unsupported fan-out. Missing kernel strings are passthrough and missing basebands are absent; direct non-Samsung baseband values stay exact.

For S23, add the verified CPU values from `/tmp/opencode/device-profiles-research/samsung-default-cpu.json` as exact preset properties. Set all unverified memory/battery/storage counters to passthrough in both preset and embedded default; do not assert 5000000 µAh or any storage capacity without exact-variant evidence.

- [ ] **Step 3: Apply the remaining source-backed data corrections**

Remove unsupported Samsung `gsm.version.baseband` values unless a direct same-model/build capture is added to the evidence. Preserve direct values on non-Samsung profiles.

Set moto g54 bootimage metadata exactly to:

```json
{
  "ro.bootimage.build.fingerprint": "Android/gsi_arm64/generic_arm64:12/SGR1.240805.002.A5/12455839:user/release-keys",
  "ro.bootimage.build.id": "SGR1.240805.002.A5",
  "ro.bootimage.build.version.release": "12",
  "ro.bootimage.build.version.release_or_codename": "12"
}
```

Keep the S23 `qssi` partition overrides and Sony effective-runtime identity rules already reconciled.

- [ ] **Step 4: Finish evidence documentation**

Add the S23 `/proc/cpuinfo` source and exact values from `samsung-default-cpu.json`, noting that its capture is SM-S918B Android 13 build `S918BXXU1AWBD`, not the selected Android 15 build. State that hardware/revision board lines were absent in that capture and are not assigned Pixel values.

Remove editorial text including `coordinator may switch`, `Flagged for coordinator review` and `per coordinator review`. Convert references to removed presets into historical comparisons. Document that unresolved runtime fields use their assigned state and that downgrade to an app without `_profile.state.*` support is not guaranteed.

Separate default generation from custom-save labeling in `ConfigManager`:

```java
public static String getDefaultConfigText() {
    Map<String, String> defaults = LegacyProfileSupport.normalizeLegacy(
            Collections.emptyMap(), getDefaultProfileSnapshot(), getEmbeddedDefaults());
    return formatConfigText(defaults,
            "Default profile: Samsung Galaxy S23 Ultra (SM-S918B, Android 15)");
}
```

Add a `formatConfigText(Map<String,String>, String description)` overload and replace its two header writes with:

```java
sb.append("# DeviceSpoofLab-Hooks Config\n# ").append(description).append('\n');
```

Keep the existing block emission unchanged after this header. `saveConfig()` calls the overload with `User-selected or custom profile`, so it never emits the S23 default label for arbitrary content. Default generation and an empty load share the normalized S23 snapshot plus module defaults. S23-only static properties are added only to that preset; they do not propagate to other profiles.

`ConfigManager.getSystemProperty()` dispatches explicit profile states after toggles/suppression: exact/derived resolve through the snapshot (including empty), passthrough returns no opinion and absent returns the platform empty value for the consumer. `getExplicitProfileState()` distinguishes missing ownership from explicit passthrough. Build partition/static-field fallbacks are limited to unclassified legacy keys; absent Build string/fingerprint consumers use `unknown`, and absent numeric callbacks use the caller default. A null caused by a disabled toggle or resolution-without-opinion never becomes `unknown`. Native absent entries apply the same `isPropertyEnabled()` and `isSuppressedKey()` gates as native values, leaving disabled/suppressed properties at passthrough.

- [ ] **Step 5: Regenerate and verify the default artifact**

Regenerate `device_profile.conf` from `getDefaultConfigText()` using the JVM generation path, with exactly one final newline:

```bash
python3 tools/run_config_manager_tests.py --write-default-config
```

Then run:

```bash
python3 tools/validate_device_presets.py
python3 -m unittest discover -s tools/tests -v
python3 tools/run_config_manager_tests.py
python3 tools/run_native_state_tests.py
```

Expected: all structural, parser, migration, transition, runtime, native and byte-for-byte default checks pass. `git diff --check` also passes.

- [ ] **Step 6: Build and inspect the APK**

Run:

```bash
ANDROID_HOME=/home/johndoe/Android/Sdk \
ANDROID_SDK_ROOT=/home/johndoe/Android/Sdk \
JAVA_HOME=/home/johndoe/.local/share/mise/installs/java/temurin-21.0.12+8.0.LTS \
./gradlew assembleDebug test
```

Expected: `BUILD SUCCESSFUL`; Gradle test tasks may report `NO-SOURCE` because the real regression tests use the custom runners. Verify with Python `zipfile` that `app/build/outputs/apk/debug/app-debug.apk` contains `assets/device_presets.json` byte-identical to the source asset and that the packaged catalog validates.

Run lint separately and record the same two pre-existing `NewApi` errors if unchanged. Do not suppress them or modify those files in this feature.

- [ ] **Step 7: Request final independent review**

Dispatch a read-only reviewer against the complete final working diff and all new files. Include the spec, this plan and actual command output. Any Critical or Important finding must get a new failing test and a fix before acceptance. Minor editorial findings may be fixed without expanding functionality.

- [ ] **Step 8: Commit the completed catalog and verification**

```bash
git add .gitignore app/src/main/assets/device_presets.json app/src/main/java/com/devicespooflab/hooks/utils/ConfigManager.java app/src/main/java/com/devicespooflab/hooks/utils/DefaultS23Profile.java app/src/main/java/com/devicespooflab/hooks/hooks/BuildHooks.java app/src/main/java/com/devicespooflab/hooks/hooks/SystemPropertiesHooks.java device_profile.conf docs/device-profiles.md README.md tools/validate_device_presets.py tools/run_config_manager_tests.py tools/tests docs/superpowers/plans/2026-12-19-android-15-profile-lifecycle.md
git commit -m "feat: ship coherent Android 15 device profiles"
```

Do not include build outputs, `.gradle`, Android SDK files, downloaded jars, `__pycache__` or temporary research artifacts. Report the final commit, test evidence, APK SHA-256 and the remaining on-device verification limitation.
