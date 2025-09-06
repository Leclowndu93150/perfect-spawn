package com.leclowndu93150.perfectspawn.config;

import com.leclowndu93150.perfectspawn.config.internal.Bool;
import com.leclowndu93150.perfectspawn.config.internal.Rule;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;

import static com.leclowndu93150.perfectspawn.config.internal.Bool.*;

public class PSConfig {
    private Rule[] rules = new Rule[0];
    private int initialSpawnDimension = 0;

    public void setRules(Rule[] rules) {
        this.rules = rules;
    }

    public void setInitialSpawnDimension(int initialSpawnDimension) {
        this.initialSpawnDimension = initialSpawnDimension;
    }

    public Bool canRespawnHere(Level level) {
        Bool result = NOTSET;
        for (Rule r : rules) {
            if (r.appliesTo(level)) {
                Bool ruleValue = r.getCanRespawnHere();
                if (ruleValue != NOTSET) {
                    result = ruleValue;
                }
            }
        }
        return result;
    }

    public Bool canSleepHere(Level level) {
        Bool result = NOTSET;
        for (Rule r : rules) {
            if (r.appliesTo(level)) {
                Bool ruleValue = r.getCanSleepHere();
                if (ruleValue != NOTSET) {
                    result = ruleValue;
                }
            }
        }
        return result;
    }

    public Integer getRespawnDimension(Level level) {
        Integer result = null;
        for (Rule r : rules) {
            if (r.appliesTo(level)) {
                Integer ruleValue = r.getRespawnDimension();
                if (ruleValue != null) {
                    result = ruleValue;
                }
            }
        }
        return result;
    }

    public BlockPos getSpawnPoint(Level level) {
        BlockPos result = null;
        for (Rule r : rules) {
            if (r.appliesTo(level)) {
                BlockPos ruleValue = r.getSpawnPoint();
                if (ruleValue != null) {
                    result = ruleValue;
                }
            }
        }
        return result;
    }

    public int getInitialSpawnDimension() {
        return initialSpawnDimension;
    }

    public boolean canUnload(int dimension) {
        if (dimension == initialSpawnDimension) {
            return false;
        }

        for (Rule r : rules) {
            Integer respawn = r.getRespawnDimension();
            if (respawn != null && respawn == dimension) {
                return false;
            }
        }

        return true;
    }
}