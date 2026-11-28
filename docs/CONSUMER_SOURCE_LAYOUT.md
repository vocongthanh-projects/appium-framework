# Consumer Source Layout Standard

This shared convention describes product test code. It does not prescribe the internal package layout of the reusable framework libraries, which remain grouped by reusable capability.

## Shared terms

- **Portal**: an independently addressed product domain or application. A project that covers one application still uses one portal root so later growth has a clear place.
- **Module**: a feature area or tab inside a portal.
- **Service**: an API contract boundary inside a module. HTTP verbs are operations of a service client, not package names. UI automation does not invent service packages when it has no API clients.
- **Workflow**: a scenario that intentionally crosses modules or portals; place its tests under `workflows/`.
- **Ownership**: request/response models, pages/screens, and feature tests live with the portal/module that owns their behavior. Shared code is promoted only when ownership and semantics are truly shared.

## Stack-specific layout

Use the same portal/module ownership, with the names natural to each test stack:

```text
API consumer (Java/Maven)
src/test/java/<package_root>/
├── auth/ base/ config/ data/ runtime/           # consumer infrastructure
├── portals/<portal>/
│   ├── contracts/<domain>/model/                # portal contracts without a service owner
│   └── modules/<module>/
│       ├── client/<service>/                    # API clients by service boundary
│       ├── model/<service>/                     # request/response contracts owned by service
│       └── tests/                               # feature suites
├── services/<service>/{client,model}/            # service owner used across portals
├── contracts/<domain>/model/                    # neutral contract without a service owner
└── workflows/<workflow>/tests/                  # cross-module/portal scenarios

Appium consumer (Java/Maven)
src/test/java/<package_root>/
├── base/ config/ data/                           # consumer infrastructure
├── portals/<app>/modules/<module>/
│   ├── screens/                                 # screen objects and logical locators
│   ├── components/                              # reusable screen regions, when needed
│   └── tests/                                   # feature scenarios
└── workflows/<workflow>/tests/                  # journeys across modules

Playwright consumer (Java/Maven)
src/test/java/<package_root>/
├── base/ config/ fixtures/                       # consumer infrastructure
├── portals/<portal>/modules/<module>/
│   ├── pages/                                   # page objects
│   ├── components/                              # reusable UI components, when needed
│   └── tests/                                   # feature scenarios
└── workflows/<workflow>/tests/                  # journeys across modules

Playwright consumer (TypeScript)
fixtures.ts / playwright.config.ts                # native runner setup stays at project root
pages/<portal>/<module>/                          # page objects
components/<portal>/<module>/                    # reusable components, when needed
tests/<portal>/<module>/*.spec.ts                # feature specs
workflows/<workflow>/*.spec.ts                   # cross-module journeys
```

`src/test/java` and `src/test/resources` are Maven's standard source/resource roots. The product-oriented subdirectories above are this organization's convention; Maven, Appium, and Playwright do not mandate this product taxonomy. Keep Cucumber feature files under `src/test/resources/features/<portal>/<module>/` and glue under the matching Java package when using Cucumber.

## Why the trees differ

The ownership model is shared; the implementation vocabulary is not. API clients own endpoint contracts, Appium screens own native UI interactions, and Playwright pages own web UI interactions. Playwright TypeScript keeps its root fixtures and test discovery idiomatic to Playwright Test; it does not add Java-style base classes or Maven packages.

## Reference basis

- Maven Standard Directory Layout defines the standard roots such as `src/test/java` and `src/test/resources`; it does not define product package taxonomies.
- Playwright documents fixtures and Page Object Model as native test organization mechanisms.
- Appium's Java quickstart shows how to connect its client to a test framework but does not mandate a consumer folder hierarchy. The Appium consumer tree here is the local convention.

See [Maven Standard Directory Layout](https://maven.apache.org/guides/introduction/introduction-to-the-standard-directory-layout.html), [Playwright fixtures](https://playwright.dev/docs/test-fixtures), [Playwright Page Object Models](https://playwright.dev/docs/pom), and [Appium Write a Test (Java)](https://appium.io/docs/en/latest/quickstart/test-java/).

---

## Unified Cross-Platform Appium Consumer Architecture (Android & iOS)

When automating a mobile application that runs on both Android and iOS, **NEVER create duplicate consumer suites** (`android/<app>` and `ios/<app>`). A single mobile app represents one unified business product; its BDD feature files and user stories are identical regardless of the underlying operating system.

### 1. Unified Directory Layout

```text
modules/mobile/<app-consumer>/
├── pom.xml                                   # Single Maven POM managing all dependencies
├── config-android.properties                 # Android device capabilities & app settings
├── config-ios.properties                     # iOS device capabilities (WDA, UDID, bundleId)
├── config-local.properties                   # Local override file (gitignored, points to active device)
├── config-local.properties.example           # Template for new team members
│
├── src/test/resources/
│   ├── config/application.properties         # Shared defaults (timeouts, framework settings)
│   └── features/                             # 🌟 100% SHARED BDD Feature Files (.feature)
│       ├── auth/
│       │   ├── login.feature
│       │   └── change_password.feature
│       └── <module>/
│           └── <feature>.feature
│
└── src/test/java/<package_root>/
    ├── base/
    │   ├── locator/
    │   │   └── ElementRegistry.java          # Dynamic locator lookup by natural language alias
    │   ├── steps/
    │   │   ├── DeviceScreenHook.java         # Screen wake/unlock & finish lock (Android & iOS)
    │   │   ├── PermissionAutoResolver.java   # Auto-dismiss system dialogs (Android & iOS)
    │   │   └── GenericMobileSteps.java       # 🌟 100% SHARED Step definitions
    │   └── utils/
    │       └── DynamicPasswordManager.java   # Credential rotation & config persistence
    │
    ├── features/                             # Feature-based locator definitions
    │   ├── auth/
    │   │   └── AuthLocators.java             # Dual-platform LocatorSet (Android & iOS)
    │   └── <module>/
    │       └── <Feature>Locators.java
    │
    └── runners/                              # Test Runners (CLI & IDE UI)
        ├── CucumberTest.java                 # Default runner for CI/CD (-Dconfig.file)
        ├── AndroidCucumberTest.java          # Android runner (direct Play button in IDE)
        └── IosCucumberTest.java              # iOS runner (direct Play button in IDE)
```

### 2. Core Architectural Principles

1. **Zero Hardcoding**:
   - **Never hardcode element locators, By selectors, or XPaths in step definitions or hooks.** All locators live exclusively in `features/<feature>/<Feature>Locators.java` and register into `ElementRegistry`.
   - **Never hardcode credentials or environment data in `.feature` files.** Use `config:<key>` placeholders resolved at runtime from configuration files.

2. **Dual-Platform LocatorSet Abstraction**:
   - Every UI element is registered using `LocatorSet` containing both Android and iOS strategies:
     ```java
     registry.register(MobileLocator.of(
         "auth.login.username",
         new LocatorSet(
             List.of(AppiumBy.id("edtUserName")),                        // Android
             List.of(AppiumBy.className("XCUIElementTypeTextField"))     // iOS
         )
     ), "Tài khoản", "Ô tài khoản");
     ```
   - Appium automatically selects the correct platform candidate at runtime. Step definitions remain 100% platform-agnostic.

3. **Session & State Management on Real Devices (Zero Hardcoding Architecture)**:
   - **Hardware Constraints on Real Devices**:
     - *Android (ColorOS / MIUI / Knox)*: Calling `adb shell pm clear` (or `session.noReset=false`) triggers OS security prompts requiring device unlock passwords.
     - *iOS (Physical iPhones)*: Apple Sandbox strictly isolates Keychain and application storage. Appium XCUITest cannot wipe app data from outside without a full uninstall (`session.fullReset=true`), which costs 30-60s per scenario and breaks developer trust profiles.
     - Therefore, **`session.noReset=true` is the mandatory industry standard for real mobile devices**.
   - **Anti-Pattern ("Củ chuối" & Hardcoding Navigation Flows)**:
     - Embedding procedural UI click sequences (e.g., tap "Tab Tài khoản" -> tap "Đăng xuất" -> tap "Xác nhận") inside a `@Before` hook or inside a generic step definition (`if (screen == "Đăng nhập") ...`) is a critical architectural flaw.
     - *Why this is hardcoding*: If the application UI changes (e.g. tab order changes, confirmation modal is removed), tester must modify Java code in generic step classes across multiple files.
   - **Industry Standard BDD Solution**:
     1. **Self-Contained Auth Feature**: In Gherkin BDD, all user actions must be explicit and declarative. The Authentication feature (`login.feature`) must include an explicit Logout scenario:
        ```gherkin
        Scenario: Đăng xuất khỏi hệ thống
          When Tôi click vào "Tab Tài khoản"
          And Tôi vuốt lên
          And Tôi click vào "Nút Đăng xuất"
          And Tôi click vào "Xác nhận Đăng xuất"
          Then Màn hình "Đăng nhập" phải hiển thị
        ```
        Executing this scenario cleanly resets the app state back to the Login screen for subsequent runs. If the UI changes, only the `.feature` file or the locator definition changes—**zero Java code is touched**.
     2. **Separation of Auth vs Business Features**:
        - Business suites (Patrol, Profile, Search) should **never** re-type credentials through the UI on every test. They leverage `session.noReset=true` to start immediately from the authenticated dashboard, eliminating 15-20s of UI overhead and login flakiness.
     3. **Pure Keyword-Driven Generic Steps**:
        - Generic steps (`GenericMobileSteps.java`) must remain pure keyword dispatchers (click, type, assert visibility). They must **never** contain business logic, screen-specific click chains, or branching `if/else` on screen names.

4. **Dynamic Credential Mutation & Cross-Process Locking (Zero Stale Password Failures)**:
   - Tests that modify credentials (e.g. Change Password) must never hardcode static passwords that cause subsequent runs to fail.
   - Use `DynamicPasswordManager` to alternate between valid complexity-compliant passwords and automatically persist the updated password back into `config-local.properties`.
   - **Two-Tier Concurrency Architecture (Key Isolation + File Read-Modify-Write Lock)**:
     - **Key-level Transaction Lock**: Each credential key maintains a fair JVM `ReentrantLock` and an OS-level `FileLock` (`.<file>.<key>.lock`) from preparation through UI steps to persistence, strictly owned per-thread via `ThreadLocal<RotationTransaction>`.
     - **File-level Read-Modify-Write Lock**: Whenever `config-local.properties` is read or updated, a dedicated file-level lock (`FILE_MUTATION_JVM_LOCK` + `.<file>.file.lock`) serializes the atomic move, guaranteeing that concurrent scenarios updating different keys never overwrite or clobber each other.
     - **Fail-Fast Disk Synchronization**: Fresh passwords are reloaded directly from disk under file lock upon transaction start; missing keys or I/O errors fail fast without stale fallbacks.

5. **API-Assisted Test Data Setup for Mobile UI Workflows**:
   - When a mobile UI scenario depends on mutable business data created in another product or domain, prefer a consumer-owned API seeder when a supported API can create the required state deterministically. Use this to prepare data, then perform the behavior under test and its user-visible assertions through the mobile UI.
   - Keep the API client, request/response models, and seeding workflow in the consumer repository and under the ownership of the API/service contract they use. Do not add product endpoints, credentials, or product-specific seeders to the shared Appium framework. Avoid depending on another repository's test-source classes; reuse a stable published client only when it is an intentional supported dependency.
   - Create data owned by the current test run. Use unique identifiers or correlation data, assign it to the configured test account, and verify the expected initial state before starting UI actions. Do not borrow arbitrary mutable records whose owner or lifecycle is unknown.
   - Clean up only records created by that test, through a supported API operation, and make cleanup safe to retry. Run cleanup from teardown/finally paths, including when UI assertions fail. If the product has no safe cleanup operation, document the resulting data-retention policy and use isolated test data; do not silently delete records the test does not own.
   - If data becomes visible to the app asynchronously, wait for the expected UI state with a bounded condition instead of relying on a fixed sleep. Keep API setup and the mobile app pointed at the same test environment, and keep credentials in local or CI secret configuration with sensitive values excluded from logs.
   - API seeding bypasses the UI used to create the data. Keep separate coverage for dispatcher/web UI behavior and a small number of end-to-end scenarios when those cross-domain interactions are themselves under test. Use mocks for isolated UI behavior when a real backend is intentionally outside the test scope.

6. **Cross-Platform UI Text Comparison & Normalization (Android vs iOS)**:
   - Android and iOS often render Vietnamese characters using different Unicode normalization forms:
     - Android typically uses NFC (canonical composition, e.g. single precomposed codepoints like `ế`).
     - iOS frequently uses NFD (canonical decomposition, e.g. base `e` followed by combining diacritics).
   - In addition, whitespace rendering (soft spaces, newlines, multiple spaces) often differs between mobile platforms.
   - Generic step `Văn bản của "..." phải tương đương "..."` normalizes all strings into standard Unicode NFC and collapses consecutive whitespace before comparing, guaranteeing rock-solid assertion without false positive failures across platforms.
