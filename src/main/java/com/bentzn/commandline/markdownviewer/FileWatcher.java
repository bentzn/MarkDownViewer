package com.bentzn.commandline.markdownviewer;

import java.io.File;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.nio.file.StandardWatchEventKinds;
import java.nio.file.WatchEvent;
import java.nio.file.WatchKey;
import java.nio.file.WatchService;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Watches one file at a time and reports that it changed. Events are
 * coalesced over a short window, because an editor that saves a file
 * typically produces several of them, and a file that is replaced rather
 * than written in place arrives as a create.
 * <p>
 * The watcher follows symbolic links: the directory of the file the link
 * points at is the one that is watched, so a change to the target is seen.
 *
 * @author Claude/bentzn
 *         Generated 2026-11-12 09:00:00Z
 */
final class FileWatcher {

    /** How long events are collected before the change is reported. */
    private static final long MILLIS_QUIET = 250;

    private final Runnable runChanged;

    private WatchService service;
    private WatchKey key;
    private Thread thread;

    private volatile Path pathDir;
    private volatile String nameFile;


    /**
     * @param runChanged what to run when the watched file changes; it is run
     *                   on the watcher's own thread, so it must hand the
     *                   work to the event dispatch thread itself
     */
    FileWatcher(Runnable runChanged) {
        this.runChanged = runChanged;
    }


    /**
     * Watches the given file instead of whatever was watched before. A file
     * system that cannot be watched is logged and left alone; the viewer
     * then simply does not update by itself.
     *
     * @param file the file to watch
     */
    synchronized void watch(File file) {
        Path path;
        try {
            path = file.getAbsoluteFile().toPath().toRealPath();
        }
        catch (IOException | RuntimeException ex) {
            path = file.getAbsoluteFile().toPath();
        }

        Path dir = path.getParent();
        if (dir == null)
            return;

        nameFile = path.getFileName().toString();
        if (dir.equals(pathDir) && key != null && key.isValid())
            return;

        pathDir = dir;
        if (key != null)
            key.cancel();

        try {
            if (service == null)
                service = FileSystems.getDefault().newWatchService();

            key = dir.register(service, StandardWatchEventKinds.ENTRY_MODIFY,
                    StandardWatchEventKinds.ENTRY_CREATE);
        }
        catch (IOException | RuntimeException ex) {
            System.out.println("Failed to watch " + dir + ": " + ex.getMessage());
            return;
        }

        if (thread == null) {
            thread = new Thread(this::loop, "file-watcher");
            thread.setDaemon(true);
            thread.start();
        }
    }


    private void loop() {
        while (true) {
            try {
                WatchKey keyTaken = service.take();
                boolean hit = matches(keyTaken.pollEvents());
                keyTaken.reset();

                long until = System.currentTimeMillis() + MILLIS_QUIET;
                while (true) {
                    long millisWait = until - System.currentTimeMillis();
                    if (millisWait <= 0)
                        break;

                    WatchKey keyMore = service.poll(millisWait, TimeUnit.MILLISECONDS);
                    if (keyMore == null)
                        break;

                    hit = matches(keyMore.pollEvents()) || hit;
                    keyMore.reset();
                }

                if (hit)
                    runChanged.run();
            }
            catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return;
            }
            catch (RuntimeException ex) {
                System.out.println("Watcher gave up: " + ex.getMessage());
                return;
            }
        }
    }


    /**
     * @param lstEvent the events of one key
     * @return true when one of them concerns the watched file; an overflow
     *         counts, because it stands for events that were dropped
     */
    private boolean matches(List<WatchEvent<?>> lstEvent) {
        String name = nameFile;
        for (WatchEvent<?> event : lstEvent) {
            if (event.kind() == StandardWatchEventKinds.OVERFLOW)
                return true;

            Object ctx = event.context();
            if (ctx instanceof Path && ((Path) ctx).getFileName().toString().equals(name))
                return true;
        }

        return false;
    }
}
