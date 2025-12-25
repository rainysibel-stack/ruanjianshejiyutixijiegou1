package com.energy.pattern.strategy;

import java.util.Random;

// Pattern: Strategy Pattern (Concrete Strategy)
// Intent: Implement power calculation for Day Time (Active Mode).
public class DayTimeStrategy implements PowerSimulationStrategy {
    private final Random random = new Random();

    @Override
    public double calculatePower(double ratedPower) {
        // Day mode: 0.2 to 0.9 of rated power
        double min = ratedPower * 0.2;
        double max = ratedPower * 0.9;
        return min + (max - min) * random.nextDouble();
    }
}
