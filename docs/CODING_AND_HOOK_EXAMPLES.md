# Sổ Tay Quy Chuẩn & Ràng Buộc (Kèm Ví Dụ Đúng / Sai)

Tài liệu này giải thích **tất cả các ràng buộc tự động** (Git Hooks, `check_hygiene.py`, `FrameworkConfigValidator`) đang bảo vệ `framework-appium` và `template-consumer-appium`, kèm ví dụ **❌ SAI** và **✅ ĐÚNG** để thành viên mới và AI áp dụng đúng ngay từ đầu.

---

## 1. Kích hoạt Git Hook sau khi clone repo (1 lệnh duy nhất)

```bash
git config core.hooksPath .githooks
```

---

## 2. Chuẩn Commit Message (`.githooks/commit-msg`)

Mọi commit bắt buộc viết bằng **Tiếng Anh** theo chuẩn Conventional Commits:
`<type>(<scope tuỳ chọn>): <mô tả <= 72 ký tự, không dấu chấm cuối câu>`

```text
❌ SAI:
  "them rule mobile"
  "fix(config): sửa lỗi đọc tiếng Việt"

✅ ĐÚNG:
  "fix(config): read properties files using UTF-8 encoding"
  "feat(evidence): transliterate Vietnamese artifact file names"
```

---

## 3. Ngôn ngữ Code vs Comment ("Why, not What")

```java
// ❌ SAI: tiếng Việt lọt vào log hoặc exception (bị check_hygiene.py chặn [vietnamese-in-code])
throw new ConfigurationException("Thiếu cấu hình URL Appium");

// ✅ ĐÚNG: code/log/exception bằng tiếng Anh; Javadoc/comment giải thích cơ chế bằng tiếng Việt
/** Nạp cấu hình theo thứ tự ưu tiên CLI > biến môi trường > file ngoài > application.properties. */
public static FrameworkConfig load() { ... }
```

---

## 4. Không Hardcode & Validate Fail-Fast (`FrameworkConfig`)

```java
// ❌ SAI: fallback ngầm sang IP lab thật hoặc URL chứa credential
String url = config.get("appium.server.url", "http://<LAB_HOST_IP>:4723");

// ✅ ĐÚNG: bắt buộc cấu hình từ config-local.properties / biến môi trường và validate fail-fast
URI serverUri = config.serverUri(); // tự động chặn URI thiếu host, chứa user:pass@ hoặc còn PLACEHOLDER
String appId = config.appId();      // tự động chặn giá trị mẫu REPLACE_ME_...
```

---

## 5. Bảo vệ Pin & Màn hình Thiết bị thật + Chống Xanh Giả

- **Thiết bị thật cắm lab 24/7:** Bắt buộc bật `device.screen.lockOnFinish=true` để tự động đánh thức trước khi chạy và khoá/tắt màn hình sau khi hoàn tất suite.
- **Không tự hạ assertion để ép pass:** Nếu dữ liệu hoặc trạng thái List ↔ Detail sai lệch, giữ nguyên failure và báo rõ `Expected` vs `Actual`.
- **Đồng bộ Rule & Kiểm tra Hygiene:**
  ```bash
  python3 scripts/check_hygiene.py --sync-rules
  python3 scripts/check_hygiene.py
  ```
