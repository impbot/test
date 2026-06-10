package com.scmapdump.scblocks.contamination.effects;

import com.scmapdump.scblocks.contamination.ContaminationEffect;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

/** Thermal: sets the entity on fire and deals fire damage scaled by level. */
public class ThermalEffect implements ContaminationEffect {

    @Override
    public String id() {
        return "thermal";
    }

    @Override
    public void apply(World world, EntityLivingBase entity, int level) {
        entity.setFire(2 + level * 2);
        entity.attackEntityFrom(DamageSource.onFire, 1.0F + level);
    }
}
