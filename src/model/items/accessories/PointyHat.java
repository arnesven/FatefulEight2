package model.items.accessories;

import model.items.Prevalence;

public abstract class PointyHat extends HeadGearItem {
    public PointyHat(String name) {
        super(name, 14);
    }

    @Override
    public int getAP() {
        return 0;
    }

    @Override
    public int getMP() {
        return 1;
    }

    @Override
    public Prevalence getPrevalence() {
        return Prevalence.common;
    }
}
