<div align="center">

# Lamsa · لمسة

**An independent Android AI agent workspace with 10 built-in native Kotlin tools, Direct-First execution, and zero external app dependencies.**

[![Download APK](https://img.shields.io/badge/Download-APK-2ea44f?style=for-the-badge&logo=android&logoColor=white)](https://github.com/atro779/Lamsa/actions/workflows/ci.yml)
[![CI](https://img.shields.io/badge/CI-GitHub_Actions-blue)](https://github.com/atro779/Lamsa/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

[العربية](README.md) · [English](README.en.md) · [Security model](docs/SECURITY_MODEL_AR.md) · [Roadmap](docs/ROADMAP_AR.md)

</div>

---

## What Lamsa does today

Lamsa (`com.lamsa.mobile`) combines multi-provider AI chat, a Direct-First Android agent (`ExecutionDecisionRouter`), 10 built-in native Kotlin tools (`LanHttpTool`, `WifiScannerTool`, `FileWorkbenchExtensions`, `NotificationBrainTool`, `ClipboardMemoryTool`, `DirectIntentTool`, `RoutineEngineTool`, `DeviceAndContextTool`, `FloatingVisionTool`, `ShizukuPowerTool`), a multi-agent cognitive core (`TaskLedger`, `PlannerAgent`, `VerifierCritic`), ModelHub (`ProviderCatalog`, `RoleBasedModelRouter` with auto-failover), cross-chat episodic memory, and a transparent `FloatingAgentHud` + `TrajectoryViewerScreen`.

- **Localization:** English is the primary default; Arabic is an optional RTL locale.
- **Autonomy & Safety:** 3 autonomy levels (`Guided`, `Autonomous`, `Full Power-User`) + 10 per-tool capability switches + `HumanTakeoverController`.

## Build

Requirements: JDK 17 and Android SDK components required by compileSdk 37.

    ./gradlew testDebugUnitTest lintDebug assembleDebug --console=plain

The debug APK is produced at `app/build/outputs/apk/debug/app-debug.apk`.

## License

MIT. Legal notices for incorporated upstream components are recorded in `NOTICE.md`.
