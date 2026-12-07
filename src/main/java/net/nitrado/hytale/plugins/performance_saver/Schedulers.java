package net.nitrado.hytale.plugins.performance_saver;

import com.hypixel.hytale.server.core.HytaleServer;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.ScheduledExecutorService;

/**
 * Resolves the scheduled executor across Hytale versions.
 * Releases pre-Update 8 expose the static field {@code HytaleServer.SCHEDULED_EXECUTOR},
 * while Update 8 replaced it with {@code HytaleServer#getTaskScheduler()}.
 * Reflection avoids linking against a member that does not exist on the running server.
 */
final class Schedulers {

    private Schedulers() {
    }

    static ScheduledExecutorService get() {
        try {
            Method method = HytaleServer.class.getMethod("getTaskScheduler");
            return (ScheduledExecutorService) method.invoke(HytaleServer.get());
        } catch (NoSuchMethodException e) {
            return legacy();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to access the server task scheduler", e);
        }
    }

    private static ScheduledExecutorService legacy() {
        try {
            Field field = HytaleServer.class.getField("SCHEDULED_EXECUTOR");
            return (ScheduledExecutorService) field.get(null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("No supported server task scheduler found", e);
        }
    }
}
