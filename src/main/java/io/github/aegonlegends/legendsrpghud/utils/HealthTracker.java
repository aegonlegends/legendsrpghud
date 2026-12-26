package io.github.aegonlegends.legendsrpghud.utils;

import net.minecraft.Util;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

public class HealthTracker {
    private int healthAtLastTick;
    private int lastDisplayedHealth;
    private long lastUpdate;
    private long stopBlinkingAtTick;
    private boolean initialized = false;

    private int currentHealth;
    private int currentTick;

    public void update() {
        Float hp = PlayerHandler.getPlayerHP();
        LivingEntity entity = PlayerHandler.getPlayerEntity();
        if(hp == null || entity == null){
            return;
        }
        currentHealth = Mth.ceil(hp);
        currentTick = entity.tickCount;
        long now = Util.getMillis();

        if(initialized){
            if (currentHealth < healthAtLastTick) {
                lastUpdate = now;
                stopBlinkingAtTick = currentTick + 20L;
            } else if (currentHealth > healthAtLastTick) {
                lastUpdate = now;
                stopBlinkingAtTick = currentTick + 10L;
            }
        }
        else {
            lastDisplayedHealth = currentHealth;
            healthAtLastTick = currentHealth;
            initialized = true;
        }

        if (now - lastUpdate > 1000L) {
            lastDisplayedHealth = currentHealth;
            lastUpdate = now;
        }
        healthAtLastTick = currentHealth;
    }

    public void reset() {
        initialized = false;
        healthAtLastTick = 0;
        lastDisplayedHealth = 0;
        lastUpdate = 0;
        stopBlinkingAtTick = 0;
        currentHealth = 0;
        currentTick = 0;
    }

    public boolean isBlinking() {
        return stopBlinkingAtTick > currentTick && (stopBlinkingAtTick - currentTick) / 3 % 2 == 1;
    }

    public int health() { return currentHealth; }
    public int previousHealth() { return lastDisplayedHealth; }

    public record HealthData(
            int health,
            int previousHealth,
            int absorption) {
    }
}
