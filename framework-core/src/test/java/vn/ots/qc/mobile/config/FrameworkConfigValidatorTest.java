package vn.ots.qc.mobile.config;

import org.testng.annotations.Test;

import java.util.Map;

import static org.testng.Assert.expectThrows;

public final class FrameworkConfigValidatorTest {
    @Test public void rejectsMissingApplicationId() {
        expectThrows(ConfigurationException.class, () -> FrameworkConfigValidator.validate(FrameworkConfig.load()));
    }

    @Test public void acceptsACompleteAndroidProfile() {
        FrameworkConfigValidator.validate(FrameworkConfig.load().withOverrides(Map.of(
                "android.app.package", "com.example.application")));
    }

    @Test public void rejectsConflictingResetPolicy() {
        FrameworkConfig config = FrameworkConfig.load().withOverrides(Map.of(
                "android.app.package", "com.example.application",
                "session.noReset", "true", "session.fullReset", "true"));
        expectThrows(ConfigurationException.class, () -> FrameworkConfigValidator.validate(config));
    }

    @Test public void rejectsCredentialBearingServerUriOrPlaceholderAppId() {
        FrameworkConfig withCredentials = FrameworkConfig.load().withOverrides(Map.of(
                "appium.server.url", "http://admin:secret@127.0.0.1:4723",
                "android.app.package", "com.example.application"));
        expectThrows(ConfigurationException.class, () -> FrameworkConfigValidator.validate(withCredentials));

        FrameworkConfig withPlaceholderApp = FrameworkConfig.load().withOverrides(Map.of(
                "android.app.package", "REPLACE_ME_WITH_ANDROID_APP_PACKAGE"));
        expectThrows(ConfigurationException.class, () -> FrameworkConfigValidator.validate(withPlaceholderApp));
    }
}
