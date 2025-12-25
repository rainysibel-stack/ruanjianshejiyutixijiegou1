package com.energy.pattern.strategy;

// Pattern: Strategy Pattern (Interface)
// Intent: Define a family of algorithms (power calculation strategies), encapsulate each one, and make them interchangeable.
public interface PowerSimulationStrategy {
    /**
     * Calculate simulated power based on rated power.
     * @param ratedPower The rated power of the device.
     * @return Simulated power value in Watts.
     */
    double calculatePower(double ratedPower);
}
