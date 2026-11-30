package com.kachanova.airport.coordination;

import com.kachanova.airport.config.AirportConfig;
import com.kachanova.airport.entity.Aircraft;
import com.kachanova.airport.entity.Gate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

// Thread-safe Singleton and the single synchronization point of the app.
// Manages gates using two queues: one for free gates, one for busy gates.
public final class Airport {

    private static final Logger log = LogManager.getLogger(Airport.class);

    // Removed 'final' as requested by the teacher
    private static ReentrantLock INIT_LOCK = new ReentrantLock();
    private static Airport instance;

    private final Deque<Gate> freeGates = new ArrayDeque<>();
    private final Deque<Gate> busyGates = new ArrayDeque<>();

    private final ReentrantLock gateLock = new ReentrantLock(true);
    private final Condition gateFreed = gateLock.newCondition();

    private Airport(AirportConfig config) {
        for (String gateId : config.gates()) {
            this.freeGates.add(new Gate(gateId));
        }
        log.info("Airport initialized with {} gates", freeGates.size());
    }

    public static Airport getInstance(AirportConfig config) {
        if (instance == null) {
            INIT_LOCK.lock();
            try {
                if (instance == null) {
                    instance = new Airport(config);
                }
            } finally {
                INIT_LOCK.unlock();
            }
        }
        return instance;
    }

    // Returns a String (gate ID) instead of Gate object
    public String acquireGate(Aircraft aircraft) {
        gateLock.lock();
        try {
            while (freeGates.isEmpty()) {
                log.info("Aircraft {} waits for a free gate", aircraft.id());
                gateFreed.await();
            }
            Gate gate = freeGates.poll();
            busyGates.add(gate);
            log.info("Aircraft {} acquired gate {}", aircraft.id(), gate.id());
            return gate.id();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        } finally {
            gateLock.unlock();
        }
    }

    // Accepts a String (gate ID) to release
    public void releaseGate(String gateId) {
        if (gateId == null) return;

        gateLock.lock();
        try {
            Gate gateToMove = null;
            for (Gate g : busyGates) {
                if (g.id().equals(gateId)) {
                    gateToMove = g;
                    break;
                }
            }
            if (gateToMove != null) {
                busyGates.remove(gateToMove);
                freeGates.add(gateToMove);
                log.info("Gate {} released", gateId);
                gateFreed.signalAll();
            }
        } finally {
            gateLock.unlock();
        }
    }
}