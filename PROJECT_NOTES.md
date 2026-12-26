# Hybrid Local LLM --- Project Notes

**Status:** Initial project record. Source audit and implementation are
not complete.\
**Repository:** `DroidCoder/LLM-Better-Interface`\
**Base:** Fork of `Leo00703/Local-LLM`\
**Working name:** Hybrid Local LLM

Read this file together with `AGENTS.md` before proposing or making code
changes. Update it when verified facts, decisions, implementation
status, or test results change.

## 1. Agreed project requirements

1.  **Preserve Leo's performance foundation.** Keep its optimized
    llama.cpp implementation unless controlled benchmarks justify
    replacing a component.
2.  **Expose real runtime controls.** Add settings supported by the
    pinned engine. A Kotlin/C++ field alone does not mean a setting is
    available in the app.
3.  **Protect performance.** Preserve ARM optimizations, GPU
    acceleration, memory handling, threading, and token-generation
    speed.
4.  **Connect UI to native inference.** Every visible setting must
    travel through the actual request path and be applied by native
    inference. No fake or decorative controls.
5.  **Use GitHub Actions for APK builds.** Keep cloud compilation as the
    normal build path.

## 2. Existing functionality to preserve

Keep the current web search, webpage fetching, tool-calling, memory,
JavaScript, calculator, model management, downloads, image input, and
remote-server functionality unless a separate evidence-based decision
justifies a change.

Do not introduce a Brave Search API requirement. The app's built-in web
tools are separate from llama.cpp's optional server-side integrations.
Inspect the existing provider and fetch implementation before changing
either.

## 3. Repository facts recorded in `AGENTS.md` and `README.md`

-   Android app written in Kotlin and Jetpack Compose.
-   Bundled llama.cpp runs in a separate Android `:llama` process.
-   Kotlin/native communication uses AIDL.
-   Main app wiring includes `ConversationViewModel`; local engine glue
    includes `GenerationModel.kt` and `GenerationBackend.kt`.
-   `LlamaService.kt` owns the separate native process.
-   Built-in tools are under
    `app/src/main/java/com/druk/lmplayground/tools/`.
-   llama.cpp is a pinned Git submodule. Android-specific patches live
    under `app/src/main/cpp/patches/llama.cpp/` and are applied
    during CI. Do not edit the checked-out submodule directly.
-   The documented arm64 GPU backend is OpenCL. The device supplies its
    own vendor driver.
-   ARM CPU variants, KleidiAI, and OpenMP are part of the performance
    setup.
-   GitHub Actions builds arm64 APKs. Debug APK is the main compile
    check; sideload APK is also produced.
-   The documented tool set includes web search, webpage fetching,
    Wikipedia, JavaScript, calculator, date/time, hardware information,
    location, and memory.

### Performance-sensitive details in `AGENTS.md`

-   Native generation uses persistent ggml thread pools for decode and
    prefill.
-   The documented decode pool is four threads because decode is
    memory-bandwidth-bound; prefill can use more fast cores.
-   Thread pools must match configured thread counts and be freed after
    the llama context.
-   KV allocation makes context size a real RAM cost.
-   CPU backend variants are selected at runtime.
-   OpenCL build setup and CI toolchain must remain consistent.
-   MTP speculative decoding is experimental; do not assume it improves
    every model/device.

These are reasons to measure before changing performance code, not proof
that current settings are optimal for every phone.

## 4. Critical distinction: engine support vs visible UI

The user tested the debug APK and reports that the expected generation
controls are not exposed in the actual interface.

A previous discussion incorrectly treated internal parameter support as
proof that controls were visible. Do not repeat that.

For every parameter, verify separately:

1.  Is it supported by the **pinned** llama.cpp revision?
2.  Does native C++ configure it?
3.  Does AIDL/request data carry it?
4.  Does Kotlin represent and persist it?
5.  Does the actual Compose UI expose it?
6.  Is it visible in the relevant local-model screen in the built APK?
7.  Has changing it been verified to alter generation?

Only call a setting **implemented** after the complete path is verified.
Use these statuses: - `missing` - `engine/internal only` -
`UI-only / incomplete` - `end-to-end` - `tested`

Do not infer UI availability from a data class, native struct, README,
or guessed file path.

## 5. Candidate settings to audit

These are candidates, not a promise that every setting exists in the
pinned llama.cpp revision or works with every model.

**Sampling:** temperature, top-k, top-p, min-p, typical-p, repetition
penalty/window, frequency penalty, presence penalty, DRY, XTC, Mirostat,
seed.

**Runtime/memory:** context length, batch/micro-batch settings, CPU
thread settings, GPU offload settings supported by this Android backend,
KV-cache types, speculative decoding options.

Keep sampler controls separate from runtime/memory controls. Check the
exact pinned llama.cpp API and model/template compatibility before
adding a control. Never copy a setting name from a newer llama.cpp
version and assume the pinned revision supports it.

## 6. Architecture to trace before editing

Expected high-level path, based on the repository architecture:

`Compose UI 鈫� Kotlin settings/model 鈫� conversation generation request 鈫� AIDL 鈫� :llama process 鈫� native C++ session 鈫� pinned llama.cpp`

Verify exact classes, interfaces, field names, defaults, and call sites
before editing. Check whether local and remote generation use different
parameter paths; do not accidentally apply local llama.cpp settings to
remote servers.

For each setting, record:

  Field           Required evidence
  --------------- ------------------------------------------------------
  Parameter       Exact llama.cpp/API name
  UI              Screen, control, visibility
  Kotlin          Property/model and persistence
  Request         Request object / AIDL field
  Native          C++ mapping and sampler/runtime call
  Compatibility   Pinned revision and model/template constraints
  Default         Existing default; preserve unless explicitly decided
  Test            How its effect is verified
  Status          One of the statuses above

## 7. Performance baseline and benchmark rules

The user reports roughly **10 tokens/second** from Leo's app. Treat this
as a reported reference, not a controlled benchmark until conditions are
recorded.

On the Redmi Note 14 Pro Plus, compare the original Leo build and
modified build using: - Exact model file and quantization - Same prompt
and conversation length - Same context and sampling settings - Same
output-token count - Same build type/backend and phone performance
mode - Similar thermal state - At least three runs; report the median

Record separately: - Time to first token - Prompt-processing speed,
where available - Generation tokens/second - Peak memory / allocation
failures - Thermal behavior and throttling - Backend and CPU/GPU
configuration

Never claim an optimization is faster from code inspection alone. Adding
a setting must not change the engine's default behavior when left at its
existing default.

## 8. Change-control rules

1.  Inspect the complete relevant call path before editing.
2.  State the reason, exact files, expected observable result, risks,
    and verification plan for every code change.
3.  Make one logical change at a time; avoid unrelated refactors.
4.  Preserve current defaults unless a measured, documented decision
    changes them.
5.  Do not modify llama.cpp submodule contents directly; use the
    repository patch mechanism and verify patches still apply.
6.  Do not change thread planning, CPU variants, OpenCL setup, context
    allocation, KV-cache behavior, model templates, tool grammar, or
    speculative decoding as collateral work.
7.  Do not remove or replace web tools or other working features during
    sampler work.
8.  Do not add controls the pinned engine cannot apply.
9.  Review the full diff before committing.
10. Record build/test results. A successful compile does not prove
    runtime behavior.
11. For user-visible app changes, follow `AGENTS.md`: update the in-app
    changelog/version as required and regenerate the root changelog
    using the documented script.
12. If an assumption is disproved, correct this file and the decision
    log before continuing.

## 9. Implementation sequence

### Phase 0 --- Audit

-   Verify the controls actually visible in the debug APK.
-   Trace the local generation request from Compose through Kotlin/AIDL
    into C++.
-   Inventory settings using the table above.
-   Inspect web search/fetch implementation and record its
    provider/behavior without changing it.

### Phase 1 --- Baseline

-   Build the untouched fork with GitHub Actions.
-   Install the artifact and record benchmark conditions/results.
-   Keep the original Leo build as comparison baseline.

### Phase 2 --- First end-to-end setting

-   Choose one genuinely missing UI setting supported by the pinned
    llama.cpp revision.
-   Add it through UI 鈫� Kotlin 鈫� AIDL 鈫� C++ 鈫� sampler.
-   Preserve current defaults.
-   Build, install, verify the effect, and compare performance.

### Phase 3 --- Expand

-   Add other verified settings in small groups.
-   Separate simple and advanced controls without hiding or mislabeling
    features.
-   Persist settings consistently and handle model/runtime
    incompatibilities.
-   Re-run performance tests after native changes.

### Phase 4 --- Final validation

-   Build debug and sideload APKs with GitHub Actions.
-   Test local inference, tools, web search/fetch, memory, model
    loading, and remote servers.
-   Compare throughput, first-token latency, memory, and thermal
    behavior with baseline.

## 10. Decision log

**D-001 --- Use Leo's repository as the foundation**\
Decision: Extend this fork; do not merge APKs or start a new Android
app.\
Reason: It already contains the native runtime, Android integration,
tool system, and cloud build workflow.

**D-002 --- Keep existing web tools**\
Decision: Preserve built-in search and webpage fetching.\
Reason: They are already integrated into the app's tool-calling flow; do
not make Brave API keys mandatory.

**D-003 --- Separate internal support from visible controls**\
Decision: Verify each setting in the actual UI and through the complete
runtime path.\
Reason: User tested the debug APK and reports the expected controls are
absent.

**D-004 --- No engine replacement without benchmarks**\
Decision: Keep the pinned llama.cpp implementation initially.\
Reason: Performance is a core requirement; replacement needs measured
improvement.

**D-005 --- GitHub Actions is the build environment**\
Decision: Use existing cloud workflows for APK compilation.\
Reason: The documented build needs Android SDK/NDK/CMake versions not
available in the original development environment.

## 11. Current audit status

  -----------------------------------------------------------------------
  Area                                Status
  ----------------------------------- -----------------------------------
  Project goals and constraints       Documented

  Repository architecture from        Documented
  `AGENTS.md`                         

  CI build requirements               Documented

  Existing tools to preserve          Identified from README /
                                      architecture notes

  Actual visible generation controls  **Needs source + APK verification**

  Exact Kotlin 鈫� AIDL 鈫� C++ mapping   **Not yet audited**

  Pinned llama.cpp support per        **Not yet audited**
  candidate                           

  Web search provider and fetch       **Needs source verification**
  behavior                            

  Controlled device benchmark         **Not yet recorded**

  Functional source changes           **None yet**
  -----------------------------------------------------------------------

## 12. Work log

-   **2026-12-26:** Created initial project record. No application
    source, engine defaults, native build flags, model behavior, or web
    tools were changed.
-   **Next task:** Audit the actual settings screen and complete local
    generation parameter path. Do not add sampler controls before that
    audit.

## 13. Required format for future change entries

Append one entry for every functional change:

``` text
Date:
Commit:
Goal:
Reason:
Files changed:
Before:
After:
Expected observable result:
Risks / compatibility:
Build result:
Device test:
Performance comparison:
Known limitations:
Follow-up:
```