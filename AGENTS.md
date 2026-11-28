# Repository AI Instructions

This repository contains reusable Appium infrastructure for Android and iOS. The framework owns shared driver lifecycle and automation primitives; consumer repositories own app identifiers, screens, selectors, credentials, test data, and business scenarios.

## Before changing files

- Read this file, `README.md`, [framework source layout](docs/FRAMEWORK_SOURCE_LAYOUT.md), [consumer source layout](docs/CONSUMER_SOURCE_LAYOUT.md), the relevant module documentation, and [real device setup guide](docs/REAL_DEVICE_SETUP_GUIDE.md).
- Follow the Real Device Screen Power Management Rule: Automatically wake and unlock the device before testing, and always lock/turn off the screen upon test completion to prevent battery swelling and overheating on connected physical test devices.
- Keep Android- and iOS-specific capabilities explicit in configuration and platform-specific code. Do not infer that a shared framework must be split into separate artifacts by operating system; follow the existing module and Maven coordinates.
- Treat the existing framework and consumer boundary as authoritative. Add a capability to the framework only when it is reusable across products.
- Group framework source by reusable mobile capability inside the existing Maven modules and mirror production packages in contract tests. Keep consumer screens, app models, app identifiers, and workflows in consumer repositories. Group them by `portal/application → module`; use `screens/components/tests` vocabulary and do not invent API service packages for UI code.
- For mobile UI workflows that need mutable data created by another domain, follow the API-assisted test data setup, ownership, and cleanup guidance in [Consumer Source Layout](docs/CONSUMER_SOURCE_LAYOUT.md). Keep product API clients and seeders in the consumer; do not move them into the shared framework.
- Preserve existing package and artifact coordinates unless the task explicitly asks to change them.

## OTS/FLI CI boundary

- A source push pipeline on GitLab 10 must stay lightweight: validate configuration and dependency metadata, then compile/package as configured. Do not add or trigger device, emulator, simulator, or application test suites on that runner.
- Mobile suites run through separately configured test infrastructure, such as an explicit manual or scheduled trigger. Do not assume the GitLab source runner has Appium, a device, a simulator, signing configuration, application binaries, or suitable network access.
- Do not publish, deploy, push, or trigger remote pipelines unless the user explicitly asks for that action.

<!-- workspace-ai-standard -->
## Shared coding standard

Follow `.agents/rules/ai-coding-standard.md`, `.agents/rules/no-hardcode-config.md`, and `.agents/rules/ui-mobile-testing-standards.md` as the common baseline for Claude Code, Codex, and Antigravity. Also follow applicable project rules in `.agents/AGENTS.md`, `.agents/rules/`, and deeper `AGENTS.md` files.
<!-- workspace-ai-standard -->
