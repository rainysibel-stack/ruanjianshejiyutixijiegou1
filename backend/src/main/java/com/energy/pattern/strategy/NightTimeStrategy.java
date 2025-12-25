package com.energy.pattern.strategy;

import java.util.Random;

// Pattern: Strategy Pattern (Concrete Strategy)
// Intent: Implement power calculation for Night Time (Sleep/Standby Mode).
public class NightTimeStrategy implements PowerSimulationStrategy {
    private final Random random = new Random();

    @Override
    public double calculatePower(double ratedPower) {
        // Night mode: 10W to 100W (Standby)
        double min = 10.0;
        double max = 100.0;
        // If rated power is very small, cap it at rated power
        if (max > ratedPower) {
            max = ratedPower;
        }
        return min + (max - min) * random.nextDouble();
    }
}
