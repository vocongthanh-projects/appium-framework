# Hướng Dẫn Setup & Vận Hành Real Device Automation (Android & iOS)

Tài liệu chuẩn hóa quy trình thiết lập, ký số (Signing), kích hoạt và vận hành kiểm thử tự động hóa trên **thiết bị thật (Real Devices)** cho cả **Android** và **iOS** kết nối từ xa (Remote Execution) qua Mac Mini trong hệ thống `framework-appium`.

---

## 1. Kiến Trúc Vận Hành Remote Execution

```text
[Máy Tester / CI Runner]
      │  (Lệnh Maven test: -Dconfig.file=config-local.properties)
      ▼
[Remote Appium Server trên Mac Mini (<LAB_HOST_IP>:4723)]
      ├── USB Bus 1 ──> Thiết bị thật Android (Oppo / Samsung / Xiaomi)
      └── USB Bus 2 ──> Thiết bị thật iOS (iPhone / iPad)
```

- **Máy trạm Mac Mini**: Chạy Appium Server v2.x (`--address 0.0.0.0 --port 4723 --relaxed-security`) kết nối cố định với các thiết bị thật qua cổng USB.
- **Máy trạm kiểm thử (Client)**: Chỉ cần cấu hình URL trỏ về Mac Mini `appium.server.url=http://<LAB_HOST_IP>:4723` kèm UDID thiết bị tương ứng.

---

## 2. Quy Trình Setup Thiết Bị Thật ANDROID (Từ A đến Z)

### Bước 1: Kích hoạt Developer Options & USB Debugging
1. Mở **Cài đặt** ➔ **Giới thiệu về điện thoại** ➔ Nhấn 7 lần vào **Số phiên bản (Build Number)** đến khi máy báo: *"Bạn đã là nhà phát triển"*.
2. Quay lại menu **Cài đặt bổ sung / Hệ thống** ➔ **Tùy chọn nhà phát triển** (Developer Options):
   - Bật **Gỡ lỗi USB** (USB Debugging).
   - Với Xiaomi/Oppo: Bật thêm **Cài đặt qua USB** (Install via USB) và **Gỡ lỗi USB (Cài đặt bảo mật)** nếu có.

### Bước 2: Thiết lập chế độ kết nối USB (Rất quan trọng)
- Khi cắm cáp USB vào Mac Mini, máy sẽ hiện thông báo dạng kết nối.
- **BẮT BUỘC CHỌN**: **Truyền tệp (MTP / File Transfer)**.
- *Lưu ý*: Tuyệt đối không để chế độ "Chỉ sạc" hoặc "MIDI" vì cổng ADB sẽ bị tắt khiến máy tính không nhận diện được thiết bị (`device not found`).

### Bước 3: Xác minh kết nối trên Mac Mini
Mở Terminal trên Mac Mini (hoặc SSH vào):
```bash
adb devices -l
# Kết quả hợp lệ:
# <ANDROID_DEVICE_SERIAL>    device usb:0-1 product:<MODEL> model:<MODEL> device:<MODEL>
```
Nếu hiện `unauthorized`: Mở sáng màn hình điện thoại và bấm **Luôn cho phép máy tính này gỡ lỗi**.

### Bước 4: Lưu ý đặc thù với ColorOS (Oppo) / MIUI (Xiaomi)
- Hệ điều hành ColorOS mặc định chặn lệnh xoá dữ liệu hệ thống `pm clear`. Do đó trong cấu hình test BẮT BUỘC đặt:
  ```properties
  session.noReset=true
  session.fullReset=false
  ```
- Cung cấp rõ Activity khởi chạy chính để Appium không cần đoán:
  ```properties
  capability.appActivity=com.yourcompany.app.feature.splash.SplashActivity
  capability.appWaitActivity=com.yourcompany.app.*,*.GrantPermissionsActivity,com.android.packageinstaller.*
  ```

---

## 3. Quy Trình Setup Thiết Bị Thật iOS / iPhone (Từ A đến Z)

### Bước 1: Kích hoạt Chế độ nhà phát triển (Developer Mode - iOS 16+)
1. Vào **Cài đặt** (Settings) ➔ **Quyền riêng tư & Bảo mật** (Privacy & Security).
2. Cuộn xuống cuối cùng ➔ Chọn **Chế độ nhà phát triển** (Developer Mode) ➔ Bật.
3. iPhone sẽ yêu cầu khởi động lại máy. Sau khi máy khởi động lên, mở khóa màn hình và bấm **Bật (Turn On)** trên popup xác nhận.

### Bước 2: Ghép đôi & Tin cậy máy tính (Pairing & Trust)
1. Cắm cáp Lightning / Type-C trực tiếp vào thân máy Mac Mini.
2. Mở khóa màn hình iPhone. Khi popup **"Tin cậy máy tính này?" (Trust this computer)** xuất hiện ➔ Bấm **Tin cậy (Trust)** và nhập mật mã iPhone (nếu có).
3. Kiểm tra kết nối từ Mac Mini:
   ```bash
   idevice_id -l
   # Trả về UDID: <IOS_DEVICE_UDID>
   
   idevicepair -u <UDID> validate
   # Kết quả bắt buộc: SUCCESS: Validated pairing with device <UDID>
   ```

### Bước 3: Ký số (Codesign) & Build WebDriverAgent (WDA) trên Xcode
1. Mở project WebDriverAgent trên Mac Mini:
   ```bash
   open ~/.appium/node_modules/appium-xcuitest-driver/node_modules/appium-webdriveragent/WebDriverAgent.xcodeproj
   ```
2. Trong Xcode:
   - Chọn project **WebDriverAgent** ➔ Target **WebDriverAgentRunner**.
   - Vào tab **Signing & Capabilities**:
     - Check vào `Automatically manage signing`.
     - **Team**: Chọn Team doanh nghiệp (`<YOUR_APPLE_ORGANIZATION_NAME>` hoặc Team cá nhân).
     - **Bundle Identifier**: Đặt một Bundle ID duy nhất (VD: `com.yourorg.wda.xctrunner`).
   - Tại thanh công cụ Run Destination ở trên cùng: Chọn đích là **iPhone thật** (VD: `Lab Test iPhone`).
   - Bấm **Build** (`Cmd + B`) hoặc chạy qua lệnh CLI.

### Bước 4: Kích hoạt WDA trên iPhone (Kinh nghiệm thực chiến quý giá)
> [!IMPORTANT]
> **Không cần cài đặt hay bật bất kỳ cấu hình VPN nào!**

1. Sau khi Xcode build xong, app **`WebDriverAgentRunner-Runner`** sẽ được nạp trực tiếp lên màn hình chính của iPhone.
2. **Chạm trực tiếp vào icon app WDA trên màn hình iPhone 1 lần**:
   - Màn hình sẽ chuyển sang thông báo *"Automation Running"* hoặc xuất hiện popup yêu cầu tin cậy nhà phát triển.
3. **Cấp quyền Tin cậy chứng chỉ (Nếu lần đầu cài đặt)**:
   - Vào `Cài đặt` ➔ `Cài đặt chung` ➔ `Quản lý VPN & Thiết bị`.
   - **Lưu ý**: KHÔNG bấm vào mục "VPN", mà nhìn xuống ngay bên dưới sẽ thấy mục:
     `Ứng dụng của nhà phát triển` (hoặc `Ứng dụng doanh nghiệp`): **`<YOUR_APPLE_ORGANIZATION_NAME>`**.
   - Bấm vào tên tổ chức ➔ Chọn **Tin cậy (Trust)**.
4. Mở lại app WDA 1 lần nữa, thiết bị sẽ hiện thông báo ngầm và WDA Server đã sẵn sàng lắng nghe trên cổng `8100` (`http://<DEVICE_IP>:8100/status`).

---

## 4. QUY TẮC BẮT BUỘC: Quản Lý Nguồn Màn Hình Real Device (Screen Power Management Rule)

### 4.1. Lý do sống còn
- Thiết bị thật cắm liên tục vào máy tính qua cổng USB để test automation luôn ở trạng thái nhận nguồn sạc.
- Nếu màn hình thiết bị bật sáng liên tục 24/7 trong nhiều ngày:
  - Máy bị quá nhiệt (Overheating), CPU bị throttling làm test chậm và timeout bất thường.
  - Pin bị chai phồng nhanh chóng, tiềm ẩn nguy cơ **cháy nổ pin** trong văn phòng/lab.
  - Hiện tượng lưu ảnh màn hình (Screen Burn-in / Ghosting) làm hỏng tấm nền màn hình.

### 4.2. Cơ chế thực hiện chuẩn (Screen Lifecycle Hook)
Mỗi consumer module tự động hóa mobile bắt buộc phải áp dụng quy chuẩn:

1. **Trước khi kịch bản chạy (`@Before(order = 1)`)**:
   - Kiểm tra trạng thái khóa màn hình qua `LocksDevice.isDeviceLocked()`.
   - Nếu màn hình đang khóa/tắt: Tự động đánh thức (`locksDevice.unlockDevice()`).
   - **Xử lý đặc thù iOS**: Nếu iPhone bị kẹt ở màn hình khóa (`SBCoverSheetWindow` với dòng chữ *"Nhấn home để mở"* hoặc *"Vuốt lên để mở"*):
     - Gửi sự kiện nhấn nút Home (`mobile: pressButton` với `name: "home"`).
     - Kích hoạt app mục tiêu ra tiền cảnh (`world.mobile().activate()`) để đảm bảo sẵn sàng tương tác element.

2. **Sau khi toàn bộ kịch bản hoàn thành (`@After(order = 1)`)**:
   - Kiểm tra `LocksDevice.isDeviceLocked()`.
   - Nếu màn hình đang sáng: Gọi ngay `locksDevice.lockDevice()` để tắt và khóa màn hình ngay lập tức.
   - Cơ chế này giúp bảo vệ tối đa tuổi thọ pin và màn hình thiết bị.

---

## 5. File Cấu Hình Mẫu Chuẩn Cho Real Device

### 5.1. File `config-local-android.properties` (Mẫu Android thật)
```properties
platform=android
appium.server.url=http://<LAB_HOST_IP>:4723
device.name=<ANDROID_MODEL>
device.udid=<ANDROID_DEVICE_SERIAL>
device.platformVersion=14.0

android.app.package=com.yourcompany.app
capability.appActivity=com.yourcompany.app.feature.splash.SplashActivity
capability.appWaitActivity=com.yourcompany.app.*,*.GrantPermissionsActivity,com.android.packageinstaller.*

session.noReset=true
session.fullReset=false
android.autoGrantPermissions=true
device.screen.lockOnFinish=true
```

### 5.2. File `config-local-ios.properties` (Mẫu iOS thật)
```properties
platform=ios
appium.server.url=http://<LAB_HOST_IP>:4723
device.name=Lab Test iPhone
device.udid=<IOS_DEVICE_UDID>
device.platformVersion=16.7
ios.app.bundleId=com.yourcompany.app

# WDA Capabilities
ios.wdaLocalPort=8100
ios.wdaConnectionTimeout.seconds=120
ios.xcodeOrgId=<APPLE_TEAM_ID>
ios.xcodeSigningId=iPhone Developer
capability.derivedDataPath=/Users/<LAB_USER>/Library/Developer/Xcode/DerivedData/WebDriverAgent
capability.usePrebuiltWDA=true

session.noReset=true
session.fullReset=false
device.screen.lockOnFinish=true
```
