package io.github.rxtcp.healthchecker.common.net;

import java.io.IOException;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.http.HttpTimeoutException;
import java.util.Locale;

/**
 * Utility class that detects whether a {@link Throwable} represents a network timeout condition.
 *
 * <p>The following are considered timeout-related:</p>
 * <ul>
 *   <li>{@link SocketTimeoutException}</li>
 *   <li>{@link HttpTimeoutException}</li>
 *   <li>{@link ConnectException} and other {@link IOException} instances whose message contains
 *       the phrase {@code "timed out"} (case-insensitive)</li>
 * </ul>
 *
 * <p>The class is stateless and thread-safe.</p>
 *
 * <p>Useful for unifying retry logic, metrics and logging.</p>
 */
public final class TimeoutDetector {

    /**
     * Phrase used to detect a timeout in exception messages (lower-cased).
     */
    private static final String TIMEOUT_PHRASE = "timed out";

    /**
     * Prevents instantiation of this utility class.
     */
    private TimeoutDetector() {
    }

    /**
     * Determines whether the given {@link Throwable} indicates that a timeout has occurred.
     * <p>Returns {@code false} if the argument is {@code null}.</p>
     *
     * @param throwable the throwable to inspect; may be {@code null}
     * @return {@code true} if the throwable is considered timeout-related; {@code false} otherwise
     */
    public static boolean isTimeout(Throwable throwable) {
        return switch (throwable) {
            case SocketTimeoutException ignored -> true;
            case HttpTimeoutException ignored -> true;
            case ConnectException ignored when containsTimeoutPhrase(throwable.getMessage()) -> true;
            case IOException ignored when containsTimeoutPhrase(throwable.getMessage()) -> true;
            case null, default -> false;
        };
    }

    /**
     * Checks whether the given message contains the timeout-indicator phrase.
     * <p>The check is case-insensitive and uses {@link Locale#ROOT}.</p>
     *
     * @param message the exception message to inspect; may be {@code null}
     * @return {@code true} if the timeout phrase is present; {@code false} otherwise
     */
    private static boolean containsTimeoutPhrase(String message) {
        if (message == null) {
            return false;
        }
        final String m = message.toLowerCase(Locale.ROOT);
        return m.contains(TIMEOUT_PHRASE);
    }
}
