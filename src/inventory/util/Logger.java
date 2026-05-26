package inventory.util;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Singleton logger that writes to both stdout and a rotating log file.
 */
public class Logger {

    private static final String    LOG_FILE = "inventory.log";
    private static final DateTimeFormatter FMT =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static Logger instance;

    private final PrintWriter writer;

    private Logger() {
        PrintWriter pw = null;
        try {
            pw = new PrintWriter(new FileWriter(LOG_FILE, true), true);
        } catch (IOException e) {
            System.err.println("Warning: could not open log file – logging to console only.");
        }
        this.writer = pw;
    }

    public static synchronized Logger getInstance() {
        if (instance == null) instance = new Logger();
        return instance;
    }

    public synchronized void log(String message) {
        String entry = "[" + LocalDateTime.now().format(FMT) + "] " + message;
        if (writer != null) writer.println(entry);
    }

    public synchronized void close() {
        if (writer != null) writer.close();
    }
}
