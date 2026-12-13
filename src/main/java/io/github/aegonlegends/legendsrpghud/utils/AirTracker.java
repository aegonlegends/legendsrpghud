package io.github.aegonlegends.legendsrpghud.utils;

import net.minecraft.Util;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

public class AirTracker {
    private int lastTickAir;
    private int lastDisplayedAir;
    private long lastChangeMillis;
    private long popEndTick;
    private boolean initialized = false;

    private int currentAir;
    private int tick;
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
        tick = entity.tickCount;
        long now = Util.getMillis();

        if (initialized) {
            if(currentAir < lastTickAir) {
                lastChangeMillis = now;
                popEndTick = tick + 3L;
            }
        }
        else {
            lastDisplayedAir = currentAir;
            lastTickAir = currentAir;
            initialized = true;
        }

        if (now - lastChangeMillis > 300L) {
            lastDisplayedAir = currentAir;
            lastChangeMillis = now;
        }
        lastTickAir = currentAir;
    }

    public void reset() {
        initialized = false;
        lastTickAir = 0;
        lastDisplayedAir = 0;
        lastChangeMillis = 0;
        popEndTick = 0;
        currentAir = 0;
        tick = 0;
    }

    public boolean isPopping() {
        return popEndTick > tick;
    }

    public int air() { return currentAir; }
    public int previousAir() { return lastDisplayedAir; }
}
