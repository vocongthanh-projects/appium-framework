# Consumer Repository AI Instructions

This is an Appium consumer starter, not the shared framework source. The consumer owns app identifiers, screens, selectors, scenarios, credentials, and test data; the framework owns reusable driver and automation infrastructure. Group UI code by portal/application and module, using screens/components/tests.

- Read this file, `README.md`, [consumer source layout](../docs/CONSUMER_SOURCE_LAYOUT.md), and the framework APIs used by the change before editing.
- Keep Android/iOS device, simulator, application, signing, and credential settings in local or CI secret configuration; never commit secrets or private app binaries.
- For mobile UI workflows that need mutable data created by another domain, use consumer-owned API seeding when a supported API can create the state deterministically. Keep the client and seeder in the consumer, test the user-facing behavior through Appium, and clean up only test-owned data. Follow [Consumer Source Layout](../docs/CONSUMER_SOURCE_LAYOUT.md) for data ownership and cross-domain coverage guidance.
- Do not add product-specific behavior to the shared framework or invent APIs absent from its published/source version.
- On GitLab 10, source push pipelines are limited to configuration/dependency checks and compile/package. Run device suites only through separately configured test infrastructure with an explicitly configured Appium server and device/simulator.
- Do not publish, deploy, push, or trigger a remote pipeline unless explicitly requested.

<!-- workspace-ai-standard -->
## Shared coding standard

Follow `.agents/rules/ai-coding-standard.md`, `.agents/rules/no-hardcode-config.md`, and `.agents/rules/ui-mobile-testing-standards.md` as the common baseline for Claude Code, Codex, and Antigravity. Also follow applicable project rules in `.agents/AGENTS.md`, `.agents/rules/`, and deeper `AGENTS.md` files.
<!-- workspace-ai-standard -->
