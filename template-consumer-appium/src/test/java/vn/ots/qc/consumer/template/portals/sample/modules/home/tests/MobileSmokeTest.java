package vn.ots.qc.consumer.template.portals.sample.modules.home.tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import vn.ots.qc.mobile.testng.BaseMobileTest;

/** Khởi tạo phiên chạy thử nghiệm cho app đã cấu hình; yêu cầu Appium Server và thiết bị/máy ảo sẵn sàng. */
public final class MobileSmokeTest extends BaseMobileTest {
    @Test(groups = "smoke")
    public void startsAnApplicationSession() {
        Assert.assertNotNull(driver().getSessionId(), "Appium should create a session for the configured app");
    }
}
