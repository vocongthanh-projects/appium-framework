package vn.ots.qc.consumer.template.portals.sample.modules.home.screens;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import vn.ots.qc.mobile.config.FrameworkConfig;
import vn.ots.qc.mobile.locator.LocatorSet;
import vn.ots.qc.mobile.screen.BaseScreen;

/** Screen Object mẫu theo chuẩn FLI; bọc mọi thao tác public trong {@code step(...)} tiếng Việt. */
public final class SampleScreen extends BaseScreen {
    private static final LocatorSet TITLE = LocatorSet.same(AppiumBy.accessibilityId("sample.screen.title"));

    public SampleScreen(AppiumDriver driver, FrameworkConfig config) {
        super(driver, config);
    }

    public boolean isTitleVisible() {
        return step("kiểm tra tiêu đề màn hình ứng dụng mẫu hiển thị", () -> actions.isVisible(TITLE, config.explicitWait()));
    }
}
