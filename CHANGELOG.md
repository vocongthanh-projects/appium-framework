# Changelog

All notable changes to `framework-appium` (`vn.ots.qc.mobile:appium-framework` and modules) are documented in this file.
Adheres to [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [3.1.1] - 2026-12-02

### Added
- **GitLab Maven Package Registry Publishing (`publish` stage on Git tags)**: Pushing an annotated `v*` tag to GitLab automatically deploys all `vn.ots.qc.mobile` Maven modules to the project's GitLab Maven Package Registry via `ci_settings.xml` and `CI_JOB_TOKEN`.
- **`CHANGELOG.md` & SemVer Governance**: Added `CHANGELOG.md` and synchronized the shared `Semantic Versioning, CHANGELOG.md & Release Tag Notes` rule across root and `template-consumer-appium`.

### Consumer Upgrade Notes
- Set `<appium.framework.version>3.1.1</appium.framework.version>` in consumer `pom.xml`.

## [3.1.0] - 2026-12-02

### Added
- **`BaseScreen.step()`**: Structured Vietnamese step execution wrapper (`<ScreenClass>: <hành động tiếng Việt>`) for `Runnable` and `Supplier<T>` mobile screen actions.
- **Unified AI Rules, Skills & 4-Layer Anti-Leak Guard**: Renamed `ui-mobile-testing-standards.md` to `ui-testing-standards.md`, synced English rules and skills (preserving Vietnamese step narratives and 6-dimension Cross-Screen `A <-> B` mapping), and enforced `scripts/check_hygiene.py` + `.githooks` across root and `template-consumer-appium`.

## [3.0.1] - 2026-11-29

### Added
- Appium 3 + Java 17 + TestNG / Cucumber mobile automation framework (`framework-core`, `framework-testng`, `framework-cucumber-testng`) and `template-consumer-appium`.
