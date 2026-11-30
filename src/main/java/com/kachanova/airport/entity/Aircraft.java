package com.kachanova.airport.entity;

import com.kachanova.airport.coordination.Airport;
import com.kachanova.airport.lifecycle.AircraftPhase;
import com.kachanova.airport.lifecycle.Approaching;
import com.kachanova.airport.lifecycle.Departed;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

// Aircraft is an entity and a worker thread.
// It implements Runnable and drives itself through the lifecycle phases.
public class Aircraft implements Runnable {

    private static final Logger log = LogManager.getLogger(Aircraft.class);

    private final String id;
    private final int capacity;
    private final Airport airport;

    // Field to store the ID of the occupied gate
    private String currentGateId;

    public Aircraft(String id, int capacity, Airport airport) {
        this.id = id;
        this.capacity = capacity;
        this.airport = airport;
    }

    public String id() {
        return id;
    }

    public int capacity() {
        return capacity;
    }

    public String currentGateId() {
        return currentGateId;
    }

    public void setCurrentGateId(String gateId) {
        this.currentGateId = gateId;
    }

    @Override
    public void run() {
        log.info("Aircraft {} entered the airspace", id);

        AircraftPhase currentPhase = Approaching.instance();

        // Run the state machine until the aircraft departs
        while (!(currentPhase instanceof Departed)) {
            currentPhase = currentPhase.proceed(this, airport);
        }

        log.info("Aircraft {} successfully completed its flight cycle", id);
    }
}