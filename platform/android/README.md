# Android platform

This is the Android-specific host integration for DragonLR.

- Initial ABI: `arm64-v8a`
- Initial minimum API: 29 (Android 10)
- Graphics: ReXGlue Xenos Vulkan backend
- Window/activity/input/audio: SDL3 Android backend
- Native presentation surface: `ANativeWindow` exposed by SDL3

The ReXGlue v0.10 source is checked out by CI and patched at build time by
`tools/patch_rexglue_android.py`. The SDK itself is not vendored in this
repository.

The Gradle project lives in `android/`. It expects the Android SDK package
to have been installed into `rexglue-android/` and the SDL3 Android Java
sources to be present under the checked-out SDK.

This is an in-progress port. A successful SDK build is not yet proof that the
game library or APK builds or starts. Storage Access Framework integration,
touch controls, Android lifecycle validation, and device Vulkan capability
testing remain separate tasks.

## Building

| Where | Workflow | Builds |
|---|---|---|
| This public repository, branch `android-build` | `.github/workflows/android-sdk.yml` | ReXGlue SDK only |
| A private repository of your own | copy of `platform/android/private-build.yml` | SDK and debug APK |

Private repository layout:

```
dbz3-generated-us.zip               generated/ (USA) + src/escenarios_sel_gen.inc
.github/workflows/android-apk.yml   copy of private-build.yml
```

The zip comes from running ReXGlue codegen on your own `yae3_xenon.xex`, then
`python3 tools/gen_escenarios_sel.py`. It and the APK contain code derived from
the game: do not commit or publish them here.

