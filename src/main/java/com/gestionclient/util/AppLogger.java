package com.gestionclient.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.ConsoleHandler;
import java.util.logging.Formatter;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

/**
 * Thin logging facade built on {@link java.util.logging}.
 *
 * <p>Provides a simple API ({@code info}, {@code warning}, {@code error})
 * with a clean, timestamped format. All application classes should use this
 * class instead of {@code System.out} or directly instantiating {@code Logger}.</p>
 *
 * <p>Output format: {@code [HH:mm:ss] [LEVEL] message}</p>
 */
public final class AppLogger {

    private static final Logger LOGGER;
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    static {
        LOGGER = Logger.getLogger("GestionClient");
        LOGGER.setUseParentHandlers(false); // suppress default console handler

        final ConsoleHandler handler = new ConsoleHandler();
        handler.setLevel(Level.ALL);
        handler.setFormatter(new Formatter() {
            @Override
            public String format(final LogRecord record) {
                final String time  = LocalDateTime.now().format(TIME_FMT);
                final String level = record.getLevel().getName();
                return String.format("[%s] [%-7s] %s%n", time, level, record.getMessage());
            }
        });

        LOGGER.addHandler(handler);
        LOGGER.setLevel(Level.ALL);
    }

    /** Utility class — not instantiable. */
    private AppLogger() {
        throw new UnsupportedOperationException("Utility class");
    }

    /** Logs an informational message. */
    public static void info(final String message) {
        LOGGER.info(message);
    }

    /** Logs a warning message. */
    public static void warning(final String message) {
        LOGGER.warning(message);
    }

    /**
     * Logs an error with an associated exception.
     *
     * @param message context description
     * @param ex      the exception that occurred
     */
    public static void error(final String message, final Throwable ex) {
        LOGGER.log(Level.SEVERE, message + " — " + ex.getMessage(), ex);
    }

    /** Logs a severe error message without an exception. */
    public static void error(final String message) {
        LOGGER.severe(message);
    }
}
