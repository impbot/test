package com.scmapdump.scblocks.contamination.effects;

import com.scmapdump.scblocks.contamination.ContaminationDamageSource;
import com.scmapdump.scblocks.contamination.ContaminationEffect;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

/** Biological: light direct damage with stacking poison and weakness. */
public class BiologicalEffect implements ContaminationEffect {

    private static final DamageSource DAMAGE = new ContaminationDamageSource("sc_biological");

    @Override
    public String id() {
        return "biological";
    }

    @Override
    public void apply(World world, EntityLivingBase entity, int level) {
        entity.attackEntityFrom(DAMAGE, 0.5F * level);
        entity.addPotionEffect(new PotionEffect(Potion.poison.id, 80 + level * 20, Math.min(level - 1, 2)));
        entity.addPotionEffect(new PotionEffect(Potion.weakness.id, 100, 0));
    }
}
