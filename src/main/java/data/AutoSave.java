package data;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public final class AutoSave {
    private final PlayerData playerData;
    private final int intervalSeconds;
    private ScheduledExecutorService scheduler;

    public AutoSave(PlayerData playerData, int intervalSeconds) {
        this.playerData = playerData;
        this.intervalSeconds = Math.max(1, intervalSeconds);   // 0 or negative would throw
    }

    public synchronized void start() {
        if (scheduler != null) return;   // already running
        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "nekoMMO-autosave");
            t.setDaemon(true);           // won't keep the JVM alive on shutdown
            return t;
        });
        scheduler.scheduleWithFixedDelay(this::saveNow, intervalSeconds, intervalSeconds, TimeUnit.SECONDS);
    }

    /** Stops the timer, then does one last save. Call this on server shutdown. */
    public synchronized void stop() {
        if (scheduler == null) return;
        scheduler.shutdown();
        try {
            scheduler.awaitTermination(10, TimeUnit.SECONDS);   // let a save in progress finish
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        scheduler = null;
        saveNow();
    }

    private void saveNow() {
        try {
            playerData.saveAll();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}