# ADR-0001: Flutter–Kotlin boundary and native state ownership

**Date:** 15 December 2026  
**Status:** Proposed for M1 architecture; Product Owner review required

## Context

Quran Wall uses Flutter UI and Kotlin Android capabilities. The blocker and reward timer must remain correct when the Flutter UI, Dart isolate, or Flutter engine is not running. Untyped method-name calls also make the contract difficult to evolve safely.

## Decision

- Use Pigeon over standard Flutter platform channels for the typed Flutter–Kotlin API.
- Kotlin owns Android service lifecycle, blocker status, target package event handling, reward timer, local reward journal, and boot recovery.
- Flutter owns presentation and sends explicit user commands; it does not own the native timer or authoritative blocker state.
- Expose a small versioned API such as getCapabilities, getStatus, setBlockerEnabled, disableForEmergency, and getSupportedTargets.
- Persist state transitions before emitting UI notifications.
- Select one writable local database for the native blocker/reward domain. Kotlin is its sole writer for blocker status, foreground sessions/timer, offline lease, provisional reward state, pending reward journal, and reward outbox. Evaluate Room 3.0 and its Kotlin/KSP/coroutine/minSdk requirements before pinning dependencies.
- A separate Flutter/Dart-owned store may be used for reader-only cache, bookmarks, reading position, progress, and UI preferences. It must not contain a second writable copy of wallet, blocker, timer, lease, or reward outbox data.
- Use WorkManager only for persistent deferred sync/retry, not second-level blocker timing.
- Pigeon FFI/JNI preview is out of scope for this baseline.

## Options considered

1. Flutter UI plus broad MethodChannel string calls and UI-owned state.
2. Flutter UI plus typed Pigeon contract and Kotlin-owned native state.
3. Move the whole application to native Android.

Option 2 gives a small typed boundary while keeping reader and product UI cross-platform.

## Consequences

- The native service remains independent from Flutter engine availability.
- Kotlin modules require local JVM/instrumentation tests and explicit lifecycle testing.
- Flutter and Kotlin APIs must be versioned together.
- There must be no duplicate writable reward wallet across native and Flutter stores.
- Reader-store synchronization remains separate from native reward/blocker journal and follows reader-domain conflict rules.

## Validation / acceptance criteria

- Service can report status when Flutter engine is detached.
- Native state survives process recreation as designed.
- Pigeon generated code is deterministic in CI.
- Unit tests cover state transitions and permission states.
- WorkManager retry does not alter real-time blocker timing.

## References

- [Flutter Pigeon](https://docs.flutter.dev/interop/pigeon)
- [Flutter platform channels](https://docs.flutter.dev/platform-integration/platform-channels)
- [Room 3.0 migration](https://developer.android.com/training/data-storage/room/migration-2-to-3)
- [WorkManager](https://developer.android.com/topic/libraries/architecture/workmanager)
