# Hướng Dẫn Vận Hành, Cơ Chế Hoạt Động & Kỹ Thuật Debug Mobile Automation

Tài liệu này tổng hợp cơ chế hoạt động cốt lõi của **framework-appium** và các kỹ thuật debug thực chiến (Tips & Tricks) để soi element, quản lý session, chạy đa nền tảng (Android & iOS) mà không cần hỏi lại.

---

## 1. Cơ Chế Hoạt Động Cốt Lõi Của Framework

```text
[Configuration Layer]
  (System Property -D > Env Var > config.file > application.properties > framework.properties)
           │
           ▼
[DriverFactory & Session]
  ├── ANDROID  ──> AndroidUiautomator2Driver (UiAutomator2Options)
  └── IOS      ──> IOSDriver (XCUITestOptions)
           │
           ▼
[Locator & Interaction Engine]
  ├── MobileLocator (Logical Name)
  │     └── LocatorSet: List<By> android  vs  List<By> ios
  │           └── Tự động chọn candidate theo Platform đang chạy
  ├── ElementActions (FluentWait 300ms polling, zero implicit wait)
  ├── Gestures (Chuẩn W3C PointerInput dựa theo tỉ lệ màn hình ratio)
  └── MobileApplication (activate, terminate, restart, background)
           │
           ▼
[Evidence Collector (Khi Test Fail)]
  └── Lưu Screenshot (.png) + Redacted Page Source XML (.xml) vào target/evidence/
```

### 1.1. Thứ tự nạp cấu hình (Configuration Precedence)
Cấu hình được nạp phân tầng theo mức độ ưu tiên từ cao xuống thấp:
1. **System Property**: Truyền qua CLI khi chạy lệnh Maven (VD: `-Dplatform=android -Ddevice.udid=...`).
2. **Environment Variable**: Biến môi trường hệ thống (VD: `PLATFORM=ios`).
3. **External Config File**: File ngoài chỉ định qua `-Dconfig.file=config-local.properties`.
4. **Consumer `application.properties`**: Cấu hình mặc định trong source code consumer (`src/test/resources/config/application.properties`).
5. **Framework Defaults**: Cấu hình mặc định của framework (`framework.properties`).

### 1.2. Cơ chế Locator xuyên nền tảng (Cross-Platform Dynamic Locators)
- Không tách riêng code Screen của Android và iOS nếu cùng flow nghiệp vụ.
- Sử dụng `MobileLocator` kết hợp `LocatorSet`:
  ```java
  private static final MobileLocator LOGIN_BTN = MobileLocator.of(
      "auth.login.submit",
      new LocatorSet(
          List.of(AppiumBy.id("com.yourcompany.app:id/btnLogin")), // Android candidate
          List.of(AppiumBy.accessibilityId("btnLogin"), AppiumBy.iOSNsPredicateString("label == 'Đăng nhập'")) // iOS candidate
      )
  );
  ```
- Khi chạy test, `ElementActions` tự động lấy candidate theo OS (`locators.forPlatform(config.platform())`). Nếu dev đặt chung `accessibilityId` trên cả 2 app thì chỉ cần: `LocatorSet.same(AppiumBy.accessibilityId("btnLogin"))`.

### 1.3. Gestures theo chuẩn W3C Actions
- Appium 2.x/3.x đã khai tử hoàn toàn `TouchAction`.
- Framework sử dụng W3C `PointerInput` kết hợp toạ độ tỉ lệ (`ratio` từ 0.0 đến 1.0) thay vì toạ độ pixel cứng:
  - `gestures.swipeUp()`: Vuốt từ 75% màn hình lên 30%.
  - `gestures.swipeDown()`: Vuốt từ 30% màn hình xuống 75%.
  - `gestures.swipeLeft()`, `gestures.swipeRight()`: Vuốt ngang theo chiều rộng màn hình.
  - Chạy mượt mà trên mọi thiết bị có kích thước màn hình và độ phân giải khác nhau.

---

## 2. Kỹ Thuật Debug & Soi Element Nhanh (Không Cần Bật Appium Inspector)

### 2.1. Đối với ANDROID (Dùng ADB — Mất 1 giây)

#### Trick 1: Chụp và đọc cây XML UI tức thì
Khi điện thoại đang mở màn hình bất kỳ, chạy lệnh:
```bash
adb shell uiautomator dump /sdcard/ui.xml && adb shell cat /sdcard/ui.xml
```
Lệnh này trả về toàn bộ cây XML chứa:
- `resource-id` (VD: `com.yourcompany.app:id/edtUserName`)
- `text` (VD: `Nhập tài khoản`)
- `class` (VD: `android.widget.EditText`)
- `bounds` (tọa độ hiển thị `[102,603][674,703]`)
- `content-desc`, `clickable`, `enabled`, `password`...

#### Trick 2: Xem Activity và Package màn hình hiện tại đang mở
```bash
adb shell dumpsys window | grep -E "mCurrentFocus|mFocusedApp"
```

#### Trick 3: Mở nhanh một Activity cụ thể
```bash
adb shell am start -n <package_name>/<activity_full_name>
# Ví dụ:
adb shell am start -n com.yourcompany.app/com.yourcompany.app.feature.splash.SplashActivity
```

#### Trick 4: Dùng UI Automator Viewer có sẵn của Android SDK (GUI)
Nếu muốn click chuột vào nút trên ảnh để xem ID:
```bash
$HOME/Library/Android/sdk/tools/bin/uiautomatorviewer
```

---

### 2.2. Đối với iOS (Apple / XCUITest)

#### Trick 1: Dùng lệnh `curl` gọi thẳng vào WebDriverAgent (WDA)
Khi WDA hoặc Appium đang chạy (port `8100`):
```bash
curl -s http://localhost:8100/source?format=xml
# hoặc xuất dạng JSON:
curl -s http://localhost:8100/source?format=json
```
Trả về toàn bộ cây `XCUIElementType...`, `name`, `label`, `value`, `accessibilityIdentifier` trong vòng 200ms.

#### Trick 2: Dùng Accessibility Inspector của Xcode (Nhẹ nhất, không cần bật Appium)
1. Mở **Xcode** -> Menu **Xcode** > **Open Developer Tool** > **Accessibility Inspector**.
2. Chọn target là Simulator hoặc iPhone thật đang cắm.
3. Bấm icon **Kính lúp**, rê chuột vào nút bấm bất kỳ trên màn hình:
   - Tool sẽ hiển thị ngay: `Identifier` (dùng cho `accessibilityId`), `Label`, `Type`.

#### Trick 3: Dùng công cụ `idb` của Meta/Facebook
```bash
# Cài đặt:
brew tap facebook/fb && brew install idb-companion
# Dump toàn bộ cây UI của iOS:
idb ui describe-all
```

#### Trick 4: Liệt kê thiết bị iOS đang cắm vào máy
```bash
xcrun xctrace list devices
# Hoặc với thiết bị thật:
idevice_id -l
```

---

### 2.3. Cho cả 2 Nền Tảng (Ngay trong Code & Evidence)

1. **In cây UI ra console lúc chạy test**:
   ```java
   System.out.println(driver().getPageSource());
   ```
2. **Xem Evidence tự động khi Test Fail**:
   Mở thư mục `target/evidence/` trong project test:
   - File `.png`: Ảnh chụp màn hình ngay thời điểm fail.
   - File `.xml`: Toàn bộ cây UI page source đã được redact dữ liệu nhạy cảm.

---

## 3. Kiến Trúc Tối Ưu: Thuần TestNG vs Generic-Step Cucumber

### 3.1. Thuần TestNG (Code-First)
- **Cấu trúc**: Mỗi màn hình có 1 `Screen.java`, mỗi tính năng có 1 `Test.java`.
- **Ưu điểm**: Compile-time check, gõ code có gợi ý autocomplete, debug stack trace nhảy thẳng vào dòng lỗi, refactor bằng phím tắt an toàn tuyệt đối.
- **Phù hợp nhất**: Khi team automation tự viết kịch bản và muốn tốc độ chạy + debug tối đa.

### 3.2. Generic-Step Cucumber (Keyword-Driven BDD)
- **Cấu trúc**:
  - 1 kho Element Registry (`AppElements.java`): mapping `"Tên logic"` -> `MobileLocator`.
  - 1 bộ Generic Step Definitions duy nhất:
    - `Khi Tôi nhập {string} vào {string}`
    - `Và Tôi click vào {string}`
    - `Thì Phần tử {string} phải hiển thị`
  - Các file kịch bản `.feature` viết thuần text tự nhiên.
- **Ưu điểm**: 
  - Sau khi dựng xong bộ từ khóa khung, viết kịch bản mới cực kỳ nhanh (chỉ gõ text `.feature`).
  - Khi clone sang iOS: **Giữ nguyên 100% file `.feature` và code Java Step**, chỉ đổi locator trong Element Registry.
  - Manual tester có thể tham gia viết kịch bản mà không cần biết code Java.
- **Tài nguyên**: Cucumber chỉ tốn thêm ~30-50MB RAM và vài mili-giây xử lý Regex; sự chênh lệch tài nguyên so với Appium/Device là hoàn toàn không đáng kể.

---

## 4. Các Lỗi Phổ Biến & Cách Xử Lý (Troubleshooting Gotchas)

| Lỗi | Nguyên nhân | Cách khắc phục |
|---|---|---|
| `Could not find 'adb' in [...]` | Biến `ANDROID_HOME` trỏ vào đường dẫn commandline-tools thiếu adb | Export đúng: `export ANDROID_HOME=$HOME/Library/Android/sdk` |
| `Appium port already in use (4723)` | Process Appium cũ vẫn đang chạy ngầm | Chạy `lsof -i :4723` rồi `kill -9 <PID>` |
| `WDA port conflict (8100)` | Đụng port WDA khi chạy song song iOS | Cấu hình `ios.wdaLocalPort=8101` riêng cho từng thiết bị |
| `Bàn phím che mất nút bấm (iOS)` | iOS không có phím Back cứng để ẩn phím | Thêm thao tác click ra khoảng trống ngoài màn hình hoặc bấm nút Done |
| `Popup xin quyền che màn hình (iOS)` | Hệ điều hành SpringBoard hiện native alert | Thêm capability `appium:autoAcceptAlerts=true` trong config |
