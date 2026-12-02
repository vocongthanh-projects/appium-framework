package vn.ots.qc.consumer.template.portals.sample.modules.home.tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import vn.ots.qc.mobile.testng.BaseMobileTest;

/**
 * Kiểm thử khói (Smoke Test) khởi tạo phiên chạy cho ứng dụng Mobile đã cấu hình theo chuẩn FLI.
 *
 * <p>DỮ LIỆU — Yêu cầu Appium Server và thiết bị/máy ảo sẵn sàng theo biến môi trường cấu hình.
 */
public final class MobileSmokeTest extends BaseMobileTest {
    @Test(groups = "smoke", description = "MOB0.1 Khởi tạo phiên Appium thành công cho ứng dụng được cấu hình")
    public void startsAnApplicationSession() {
        // step 1 — "Xác nhận Appium Driver đã cấp phát sessionId hợp lệ cho ứng dụng đích."
        Assert.assertNotNull(driver().getSessionId(), "Appium should create a session for the configured app");
    }
}
