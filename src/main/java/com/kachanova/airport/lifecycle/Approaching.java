package com.kachanova.airport.lifecycle;

import com.kachanova.airport.coordination.Airport;
import com.kachanova.airport.entity.Aircraft;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.concurrent.TimeUnit;

public final class Approaching implements AircraftPhase {

    private static final Logger log = LogManager.getLogger(Approaching.class);
    private static final Approaching INSTANCE = new Approaching();

    private Approaching() { }
    public static Approaching instance() { return INSTANCE; }

    @Override
    public String name() { return "APPROACHING"; }

    @Override
    public AircraftPhase proceed(Aircraft aircraft, Airport airport) {
        log.info("Aircraft {} is approaching", aircraft.id());

        try {
            TimeUnit.MILLISECONDS.sleep(200);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return Departed.instance();
        }

        String gateId = airport.acquireGate(aircraft);
        if (gateId == null) return Departed.instance();

        aircraft.setCurrentGateId(gateId);
        log.info("Aircraft {} docked at gate {}", aircraft.id(), gateId);

        try {
            TimeUnit.MILLISECONDS.sleep(200);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        return Servicing.instance();
    }
}