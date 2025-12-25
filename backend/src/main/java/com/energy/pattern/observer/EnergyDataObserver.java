package com.energy.pattern.observer;

import com.energy.entity.EnergyData;

// Pattern: Observer Pattern (Observer Interface)
// Intent: Define an updating interface for objects that should be notified of changes in a subject.
public interface EnergyDataObserver {
    void update(EnergyData energyData);
}
