package helpers;

import static io.qameta.allure.Allure.step;

import java.io.File;
import java.nio.file.Path;

import config.Config;

public class ScriptHelper {

    private static final Path BASH_PATH = Path.of(
            "C:/Users/ivann/AppData/Local/Programs/Git/bin/bash.exe"
    );
    public static void execute(String scriptName) {
        step("Run script with name: " + scriptName, ()-> {
            ProcessBuilder processBuilder = new ProcessBuilder(
                    BASH_PATH.toString(),
                    "./" + scriptName
            );

            processBuilder.directory(new File(System.getProperty("user.dir")));
            processBuilder.inheritIO();

            Process process = processBuilder.start();
            int exitCode = process.waitFor();

            if (exitCode != 0) {
                throw new RuntimeException("Failed to execute script with name: " + scriptName
                + ", exit code: " + exitCode);
            } else {
                System.out.println("✅ Script with name " + scriptName + " executed successfully!");
            }
        });
    }

    public static void putEnvVariable(String name, String value) {
        step("Set env variable: " + name + "=" + value, () -> {
            ProcessBuilder processBuilder = new ProcessBuilder();
            processBuilder.environment().put(name, value);
        });
    }
}
