package com.leclowndu93150.perfectspawn.config.internal;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public class Rule {
    private Object[] appliesTo = new Object[0];
    private Bool canRespawnHere = Bool.NOTSET;
    private Bool canSleepHere = Bool.NOTSET;
    private BlockPos spawnPoint = null;
    private Integer respawnDimension = null;

    public void setAppliesTo(Object[] appliesTo) {
        this.appliesTo = appliesTo;
    }

    public void setCanRespawnHere(Bool canRespawnHere) {
        this.canRespawnHere = canRespawnHere;
    }

    public void setCanSleepHere(Bool canSleepHere) {
        this.canSleepHere = canSleepHere;
    }

    public void setSpawnPoint(BlockPos spawnPoint) {
        this.spawnPoint = spawnPoint;
    }

    public void setRespawnDimension(Integer respawnDimension) {
        this.respawnDimension = respawnDimension;
    }

    public boolean appliesTo(Level level) {
        ResourceKey<Level> dimensionKey = level.dimension();
        String dimensionName = dimensionKey.location().toString();
        String dimensionNamespace = dimensionKey.location().getNamespace();
        String dimensionPath = dimensionKey.location().getPath();

        for (Object o : appliesTo) {
            if (o instanceof Integer) {
                // Legacy dimension ID support for overworld (0), nether (-1), end (1)
                int id = (Integer) o;
                if (id == 0 && dimensionKey == Level.OVERWORLD) return true;
                if (id == -1 && dimensionKey == Level.NETHER) return true;
                if (id == 1 && dimensionKey == Level.END) return true;
            } else if (o instanceof String) {
                String s = (String) o;

                if (s.equals("*")) {
                    return true;
                }

                // Check full dimension name
                if (s.equals(dimensionName)) {
                    return true;
                }

                // Check dimension path
                if (s.equals(dimensionPath)) {
                    return true;
                }

                // Check common names
                if (s.equals("overworld") && dimensionKey == Level.OVERWORLD) return true;
                if (s.equals("the_nether") && dimensionKey == Level.NETHER) return true;
                if (s.equals("the_end") && dimensionKey == Level.END) return true;
            }
        }

        return false;
    }

    public Bool getCanRespawnHere() {
        return canRespawnHere;
    }

    public Bool getCanSleepHere() {
        return canSleepHere;
    }

    public BlockPos getSpawnPoint() {
        return spawnPoint;
    }

    public Integer getRespawnDimension() {
        return respawnDimension;
    }
}