package driver;

import com.codeborne.selenide.WebDriverProvider;

import org.openqa.selenium.Capabilities;
import org.openqa.selenium.WebDriver;

import java.net.MalformedURLException;
import java.net.URL;

import config.Config;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;

// Для управления эмулятором и отправки команд используется драйвер,
// реализующий интерфейс WebDriverProvider из библиотеки Selenide
public class EmulatorDriver implements WebDriverProvider {
    private static final String APPIUM_URL =
            "http://" + Config.getProperty("appium.host") + ":" + Config.getProperty("appium.port");

    @Override
    public WebDriver createDriver(Capabilities capabilities) {

        // UiAutomator2Options — специальный класс Appium Java Client для настройки Android-сессии
        UiAutomator2Options options = new UiAutomator2Options();

        // 1. General capabilities (Android + UiAutomator2 + Pixel_5)
        // - определяет платформу, для которой создаётся сессия (операционную систему устройства)
        options.setPlatformName(Config.getProperty("platform.name"));
        // - определяет технологию автоматизации (UiAutomator2 для Android)
        options.setAutomationName("UiAutomator2");
        // - указывает имя устройства (имя Android Emulator (AVD))
        options.setDeviceName(Config.getProperty("device.name"));

        // 2. Application capabilities (APK + Package + Activity)
        // - определяет уникальный идентификатор Android-приложения
        options.setAppPackage(Config.getProperty("app.package"));
        // - определяет Activity (отдельный экран), которую Android должен открыть при запуске приложения
        options.setAppActivity(Config.getProperty("app.activity"));
        // - указывает путь к APK-файлу, который Appium должен использовать для установки приложения
        options.setApp(Config.getProperty("app.path"));

        // 3. Permission capabilities
        // выдаёт приложению запрашиваемые разрешения, поддерживаемые Android, при установке/подготовке приложения
        options.setAutoGrantPermissions(true);

        // 4. Reset capabilities (управление состоянием приложения):
        // что Appium должен делать с приложением и его данными при создании новой сессии
        options.setNoReset(false); // не сохранять состояние приложения между сессиями в режиме no-reset
        options.setFullReset(false); // не выполнять полное удаление приложения перед сессией

        // 5. Initialization capabilities (инициализация Android):
        // подготовке Android-устройства драйвером UiAutomator2
        options.setSkipDeviceInitialization(false); // Driver выполняет необходимые проверки и подготовительные операции
        options.setSkipServerInstallation(false); // разрешает драйверу проверять и при необходимости устанавливать свой UiAutomator2 Server на эмулятор


        try {
            // Создание AndroidDriver
            return new AndroidDriver(
                    new URL(APPIUM_URL),
                    options
            );
        } catch (MalformedURLException e) {
            throw new RuntimeException(
                    "Invalid Appium URL: " + APPIUM_URL,
                    e
            );
        }
    }
}
