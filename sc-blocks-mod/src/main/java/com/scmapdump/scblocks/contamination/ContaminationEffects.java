package com.scmapdump.scblocks.contamination;

import java.util.HashMap;
import java.util.Map;

import com.scmapdump.scblocks.contamination.effects.BiologicalEffect;
import com.scmapdump.scblocks.contamination.effects.PsychoEffect;
import com.scmapdump.scblocks.contamination.effects.RadiationEffect;
import com.scmapdump.scblocks.contamination.effects.ThermalEffect;

/**
 * Registry of available {@link ContaminationEffect} strategies, keyed by their
 * data id. Built-in anomaly families are registered up front; third parties (or
 * future block families) can {@link #register(ContaminationEffect)} more without
 * editing this class.
 */
public final class ContaminationEffects {

    private static final Map<String, ContaminationEffect> EFFECTS =
            new HashMap<String, ContaminationEffect>();
    private static final ContaminationEffect DEFAULT = new RadiationEffect();

    static {
        register(DEFAULT);
        register(new ThermalEffect());
        register(new BiologicalEffect());
        register(new PsychoEffect());
    }

    private ContaminationEffects() {
    }

    public static void register(ContaminationEffect effect) {
        EFFECTS.put(effect.id(), effect);
    }

    /** Returns the effect for {@code kind}, falling back to radiation if unknown. */
    public static ContaminationEffect get(String kind) {
        ContaminationEffect effect = EFFECTS.get(kind);
        return effect != null ? effect : DEFAULT;
    }
}
