package vn.ots.qc.mobile.screen;

import io.appium.java_client.AppiumDriver;
import java.util.Objects;
import java.util.function.Supplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import vn.ots.qc.mobile.config.FrameworkConfig;
import vn.ots.qc.mobile.interaction.ElementActions;
import vn.ots.qc.mobile.interaction.Gestures;

public abstract class BaseScreen {
    private final Logger logger = LoggerFactory.getLogger(getClass());
    protected final AppiumDriver driver;
    protected final FrameworkConfig config;
    protected final ElementActions actions;
    protected final Gestures gestures;

    protected BaseScreen(AppiumDriver driver, FrameworkConfig config) {
        this.driver = driver;
        this.config = config;
        this.actions = new ElementActions(driver, config);
        this.gestures = new Gestures(driver);
    }

    protected void step(String description, Runnable body) {
        Objects.requireNonNull(description, "description must not be null");
        Objects.requireNonNull(body, "body must not be null");
        logger.info("{}: {}", getClass().getSimpleName(), description);
        body.run();
    }

    protected <T> T step(String description, Supplier<T> body) {
        Objects.requireNonNull(description, "description must not be null");
        Objects.requireNonNull(body, "body must not be null");
        logger.info("{}: {}", getClass().getSimpleName(), description);
        return body.get();
    }
}
