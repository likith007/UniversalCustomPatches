# Universal Custom Patches

Morphe-compatible patch bundle for custom app patches. This repo is based on the Morphe patches template and publishes `.mpp` patch bundles.

## Included patches

### Bizom Next (`co.bizom.apps`)
- **Bypass developer, auto-time and mock location checks**
  - Matches stable Android strings/APIs: `development_settings_enabled`, `auto_time_zone`, `Settings$Global.getInt`, `Location.isFromMockProvider`.
  - Avoids hardcoding obfuscated class/register names where possible.
  - Targets verified in Bizom Next 3.0.47.010:
    - `er9.invokeSuspend` dev settings + auto time/zone logic
    - `j0d.c(Location)` mock location
    - `mbr.d(Object)` mock location (extra app-owned check found)

## Build

Requires JDK 21 and Gradle access to Morphe plugin dependencies (GitHub Packages credentials may be needed for `app.morphe.patches` plugin).

```bash
./gradlew :patches:buildAndroid
```

Output: `patches/build/libs/patches-*.mpp`

## Notes

R8/ProGuard renames classes and registers between updates. Patches use Android framework strings/methods as anchors. If Bizom changes logic, inspect new smali around those anchors and update fingerprints/patch logic.
