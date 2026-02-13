package utilities;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Log {

    public static void info(String message) throws IOException {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        String logMessage = timestamp + " [INFO] " + message;
        System.out.println(logMessage);
        File file = new File("automation.log");
        FileWriter writer = new FileWriter(file, true);
        writer.write(logMessage + "\n");
        writer.close();
    }
}
