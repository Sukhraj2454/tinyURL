package org.example.encoding;

import java.time.Clock;
import java.util.Objects;

public final class SourceIdGenerator {
    private final Clock clock;
    private final long customEpochMillis;
    private final int workerId;
    private final int workerIdBits;
    private final int sequenceBits;
    private final long maxWorkerId;
    private final long maxSequence;
    private final long timestampShift;
    private final long workerShift;

    private long lastTimestamp = -1L;
    private long sequence = 0L;

    public SourceIdGenerator(
            Clock clock,
            long customEpochMillis,
            int workerId,
            int workerIdBits,
            int sequenceBits
    ) {
        this.clock = Objects.requireNonNull(clock, "clock cannot be null");
        this.customEpochMillis = customEpochMillis;
        this.workerId = workerId;
        this.workerIdBits = workerIdBits;
        this.sequenceBits = sequenceBits;
        this.maxWorkerId = (1L << workerIdBits) - 1L;
        this.maxSequence = (1L << sequenceBits) - 1L;
        this.workerShift = sequenceBits;
        this.timestampShift = workerIdBits + sequenceBits;

        if (workerIdBits <= 0 || sequenceBits <= 0 || workerIdBits + sequenceBits >= 63) {
            throw new IllegalArgumentException("Invalid bit configuration for source ID generation.");
        }
        if (workerId < 0 || workerId > maxWorkerId) {
            throw new IllegalArgumentException("workerId must be between 0 and " + maxWorkerId);
        }
    }

    public static SourceIdGenerator withDefaults(int workerId) {
        long defaultEpoch = 1_704_067_200_000L; // 2024-01-01 UTC
        return new SourceIdGenerator(Clock.systemUTC(), defaultEpoch, workerId, 10, 12);
    }

    public synchronized long nextId() {
        long timestamp = currentTimestamp();
        if (timestamp < lastTimestamp) {
            timestamp = waitUntil(lastTimestamp);
        }

        if (timestamp == lastTimestamp) {
            sequence = (sequence + 1) & maxSequence;
            if (sequence == 0) {
                timestamp = waitUntil(lastTimestamp + 1);
            }
        } else {
            sequence = 0;
        }

        lastTimestamp = timestamp;
        long timestampPart = (timestamp - customEpochMillis) << timestampShift;
        long workerPart = ((long) workerId) << workerShift;
        return timestampPart | workerPart | sequence;
    }

    private long waitUntil(long targetTimestamp) {
        long now = currentTimestamp();
        while (now < targetTimestamp) {
            Thread.onSpinWait();
            now = currentTimestamp();
        }
        return now;
    }

    private long currentTimestamp() {
        return clock.millis();
    }
}
