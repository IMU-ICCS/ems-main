/*
 * Copyright (C) 2017-2026 Institute of Communication and Computer Systems (imu.iccs.gr)
 *
 * This Source Code Form is subject to the terms of the Mozilla Public License, v2.0, unless
 * Esper library is used, in which case it is subject to the terms of General Public License v2.0.
 * If a copy of the MPL was not distributed with this file, you can obtain one at
 * https://www.mozilla.org/en-US/MPL/2.0/
 */

package gr.iccs.imu.ems.util;

import lombok.extern.slf4j.Slf4j;

import java.time.Duration;

@Slf4j
public class OOMRestartHandler implements Thread.UncaughtExceptionHandler {

    private final int threshold;
    private final long windowNanos;
    private final long[] timestamps;
    private final int exitCode;

    private int next;
    private int size;

    public static void registerOomRestartHandler() {
        int threshold = getenvOr("EMS_OOM_THRESHOLD", 3);
        int window = getenvOr("EMS_OOM_WINDOW_IN_MINUTES", 1);
        int code = getenvOr("EMS_OOM_EXIT_CODE", 1);
        Thread.setDefaultUncaughtExceptionHandler(
                new OOMRestartHandler(threshold, Duration.ofMinutes(window), code));

        // Setup OOM simulation
        int simDelay = getenvOr("SIMULATE_OOM_IN_SEC", -1);
        if (simDelay>0) {
            Thread t = new Thread(() -> {
                try {
                    Thread.sleep(simDelay * 1000L);
                    log.warn("!!! Throwing simulated OOM error !!!");
                    System.err.println("!!! Throwing simulated OOM error !!!");
                    throw new OutOfMemoryError("Simulated OOM");
                } catch (InterruptedException e) {
                    log.warn("OOM simulation canceled");
                }
            });
            t.setDaemon(true);
            t.start();
            log.warn("Will simulate OOM in {} seconds", simDelay);
        }
    }

    private static int getenvOr(String varname, int defaultValue) {
        String value = System.getenv(varname);
        if  (value == null || value.isBlank())
            return defaultValue;
        return Integer.parseInt(value.trim());
    }

    public OOMRestartHandler(int threshold, Duration window, int exitCode) {
        this.threshold = threshold;
        this.windowNanos = window.toNanos();
        this.timestamps = new long[threshold];
        this.exitCode = exitCode;
    }

    @Override
    public void uncaughtException(Thread thread, Throwable error) {

        if (error instanceof OutOfMemoryError) {

            if (recordOccurrence()) {
                //Runtime.getRuntime().halt(exitCode);
                System.exit(exitCode);
            }

            return;
        }

        // Delegate other uncaught exceptions.
        Thread.UncaughtExceptionHandler previous =
                Thread.getDefaultUncaughtExceptionHandler();

        if (previous != null && previous != this) {
            previous.uncaughtException(thread, error);
        }
    }

    private synchronized boolean recordOccurrence() {

        long now = System.nanoTime();
        int recent = 0;

        for (int i = 0; i < size; i++) {
            if (now - timestamps[i] <= windowNanos) {
                recent++;
            }
        }

        if (recent >= threshold - 1) {
            return true;
        }

        timestamps[next] = now;
        next = (next + 1) % threshold;

        if (size < threshold) {
            size++;
        }

        return false;
    }
}