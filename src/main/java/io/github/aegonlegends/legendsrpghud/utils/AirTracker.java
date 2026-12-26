package io.github.aegonlegends.legendsrpghud.utils;

import net.minecraft.Util;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

public class AirTracker {
    private int airAtLastTick;
    private int lastDisplayedAir;
    private long lastUpdate;
    private long popAnimationEndTick;
    private boolean initialized = false;

    private int currentAir;
    private int currentTick;
    private final LivingEntity entity;

    public AirTracker(LivingEntity entity) {
        this.entity = entity;
    }

    public void update() {
        if(this.entity == null){
            return;
        }
        int air = this.entity.getAirSupply();

        currentAir = Mth.ceil(air / 30f);
        currentTick = entity.tickCount;
        long now = Util.getMillis();

        if (initialized) {
            if(currentAir < airAtLastTick) {
                lastUpdate = now;
                popAnimationEndTick = currentTick + 3L;
            }
        }
        else {
            lastDisplayedAir = currentAir;
            airAtLastTick = currentAir;
            initialized = true;
        }

        if (now - lastUpdate > 300L) {
            lastDisplayedAir = currentAir;
            lastUpdate = now;
        }
        airAtLastTick = currentAir;
    }

    public void reset() {
        initialized = false;
        airAtLastTick = 0;
        lastDisplayedAir = 0;
        lastUpdate = 0;
        popAnimationEndTick = 0;
        currentAir = 0;
        currentTick = 0;
    }

    public boolean isPopping() {
        return popAnimationEndTick > currentTick;
    }

    public int air() { return currentAir; }
    public int previousAir() { return lastDisplayedAir; }
}
