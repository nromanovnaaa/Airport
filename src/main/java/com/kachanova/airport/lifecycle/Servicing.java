package com.kachanova.airport.lifecycle;

import com.kachanova.airport.coordination.Airport;
import com.kachanova.airport.entity.Aircraft;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.concurrent.TimeUnit;

public final class Servicing implements AircraftPhase {

    private static final Logger log = LogManager.getLogger(Servicing.class);
    private static final Servicing INSTANCE = new Servicing();

    private Servicing() { }
    public static Servicing instance() { return INSTANCE; }

    @Override
    public String name() { return "SERVICING"; }

    @Override
    public AircraftPhase proceed(Aircraft aircraft, Airport airport) {
        log.info("Aircraft {} starts servicing", aircraft.id());

        try {
            TimeUnit.MILLISECONDS.sleep(300);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        airport.releaseGate(aircraft.currentGateId());

        return Departed.instance();
    }
}