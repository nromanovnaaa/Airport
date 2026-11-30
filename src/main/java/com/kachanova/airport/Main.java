package com.kachanova.airport;

import com.kachanova.airport.config.AirportConfig;
import com.kachanova.airport.coordination.Airport;
import com.kachanova.airport.entity.Aircraft;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        AirportConfig config = AirportConfig.load();
        Airport airport = Airport.getInstance(config);

        List<Aircraft> aircrafts = List.of(
                new Aircraft("SU-100", 150, airport),
                new Aircraft("S7-200", 180, airport),
                new Aircraft("AFL-300", 120, airport),
                new Aircraft("U6-400", 160, airport)
        );

        ExecutorService executor = Executors.newFixedThreadPool(aircrafts.size());

        for (Aircraft aircraft : aircrafts) {
            executor.execute(aircraft);
        }

        executor.shutdown();
        if (executor.awaitTermination(1, TimeUnit.MINUTES)) {
            System.out.println("All aircraft serviced successfully.");
        }
    }
}