package com.energy.pattern.observer;

import java.util.ArrayList;
import java.util.List;
import com.energy.entity.EnergyData;

// Pattern: Observer Pattern (Subject)
// Intent: Provides an interface to attach and detach observers.
public class EnergyDataSubject {
    private final List<EnergyDataObserver> observers = new ArrayList<>();

    public void attach(EnergyDataObserver observer) {
        observers.add(observer);
    }

    public void detach(EnergyDataObserver observer) {
        observers.remove(observer);
    }

    public void notifyObservers(EnergyData energyData) {
        for (EnergyDataObserver observer : observers) {
            observer.update(energyData);
        }
    }
}
