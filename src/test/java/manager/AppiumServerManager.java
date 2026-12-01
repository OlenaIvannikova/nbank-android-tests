package manager;


import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.TimeUnit;

import config.Config;

public class AppiumServerManager {

    private static final String APPIUM_HOST = Config.getProperty("appium.host");
    private static final int APPIUM_PORT = Integer.parseInt(Config.getProperty("appium.port"));
    private static final String APPIUM_URL =
            "http://" + APPIUM_HOST + ":" + APPIUM_PORT;

    private static final int START_TIMEOUT_SECONDS = 30;

    private static Process appiumProcess;

    public static void start() throws Exception {
        if (appiumProcess != null && appiumProcess.isAlive()) {
            return;
        }

        ProcessBuilder processBuilder = new ProcessBuilder(
                "cmd.exe", "/c",
                "appium",
                "--address", APPIUM_HOST,
                "--port", String.valueOf(APPIUM_PORT)
        );

        processBuilder.redirectErrorStream(true);
        processBuilder.inheritIO();

        appiumProcess = processBuilder.start();

        waitUntilReady();
    }

    private static void waitUntilReady() throws Exception {
        HttpClient client = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(APPIUM_URL + "/status"))
                .GET()
                .build();

        long deadline = System.currentTimeMillis()
                + START_TIMEOUT_SECONDS * 1000L;

        while (System.currentTimeMillis() < deadline) {

            if (!appiumProcess.isAlive()) {
                throw new IllegalStateException(
                        "Appium Server process terminated unexpectedly"
                );
            }

            try {
                HttpResponse<String> response = client.send(
                        request,
                        HttpResponse.BodyHandlers.ofString()
                );

                if (response.statusCode() == 200) {
                    return;
                }
            } catch (Exception ignored) {
                // Appium ещё запускается
            }

            Thread.sleep(500);
        }

        stop();

        throw new IllegalStateException(
                "Appium Server did not start within "
                        + START_TIMEOUT_SECONDS + " seconds"
        );
    }

    public static void stop() throws Exception {
        if (appiumProcess == null || !appiumProcess.isAlive()) {
            return;
        }

        appiumProcess.destroy();

        if (!appiumProcess.waitFor(10, TimeUnit.SECONDS)) {
            appiumProcess.destroyForcibly();
        }

        appiumProcess = null;
    }
}
