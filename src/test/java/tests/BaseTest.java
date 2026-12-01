package tests;

import static io.qameta.allure.Allure.step;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.logevents.SelenideLogger;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

import config.Config;
import driver.EmulatorDriver;
import helpers.ApiHelper;
import helpers.ScriptHelper;
import io.qameta.allure.selenide.AllureSelenide;
import manager.AppiumServerManager;
import models.User;

public class BaseTest {
    private static final String START_EMULATOR_SCRIPT_NAME = "start-emulator.sh";
    private static final String STOP_EMULATOR_SCRIPT_NAME = "stop-emulator.sh";
    private static final String ANDROID_HOME = "ANDROID_HOME";

    protected User ADMIN = User.builder().username("admin").password("admin").build();

    @BeforeAll
    public static void setup() {
        ApiHelper.healthCheck();

        ScriptHelper.putEnvVariable(ANDROID_HOME, Config.getProperty("android.home"));
        ScriptHelper.execute(START_EMULATOR_SCRIPT_NAME);

        // запуск Appium Server
        try {
            AppiumServerManager.start();
        } catch (Exception e) {
            ScriptHelper.execute(STOP_EMULATOR_SCRIPT_NAME);
            throw new RuntimeException("Failed to start Appium Server", e);
        }

        SelenideLogger.addListener("AllureSelenide", new AllureSelenide());

        Configuration.browser = EmulatorDriver.class.getName();
        Configuration.browserSize = null;
        Configuration.timeout = 6000;
    }

    // Создание Appium-сессии через Selenide
    @BeforeEach
    public void startDriver() {
        //  вызываем Selenide.open() -> Selenide обращается к EmulatorDriver.createDriver() ->
        //  EmulatorDriver пытается создать сессию через Appium по адресу http://127.0.0.1:4723
        step("Open driver", () -> Selenide.open());
    }

    @AfterEach
    public void closeDriver() {
        step("Close driver", Selenide::closeWebDriver);
    }

    @AfterAll
    public static void clean() {
        try {
            AppiumServerManager.stop();
        } catch (Exception e) {
            throw new RuntimeException("Failed to stop Appium Server", e);
        } finally {
            ScriptHelper.execute(STOP_EMULATOR_SCRIPT_NAME);
        }
    }
}
