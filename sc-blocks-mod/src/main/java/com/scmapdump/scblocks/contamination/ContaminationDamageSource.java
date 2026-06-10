package com.scmapdump.scblocks.contamination;

import net.minecraft.util.DamageSource;

/**
 * Public-constructor {@link DamageSource} for the anomaly contamination fields.
 * Vanilla's {@code DamageSource(String)} constructor is protected, so a thin
 * subclass is the standard way for a mod to declare its own damage types.
 */
public class ContaminationDamageSource extends DamageSource {

    public ContaminationDamageSource(String name) {
        super(name);
        setDamageBypassesArmor();
    }
}
