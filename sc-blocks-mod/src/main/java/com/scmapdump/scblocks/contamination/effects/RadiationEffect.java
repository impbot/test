package com.scmapdump.scblocks.contamination.effects;

import com.scmapdump.scblocks.contamination.ContaminationDamageSource;
import com.scmapdump.scblocks.contamination.ContaminationEffect;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

/** Radiation: armor-piercing damage plus lingering hunger/nausea. */
public class RadiationEffect implements ContaminationEffect {

    private static final DamageSource DAMAGE = new ContaminationDamageSource("sc_radiation");

    @Override
    public String id() {
        return "radiation";
    }

    @Override
    public void apply(World world, EntityLivingBase entity, int level) {
        entity.attackEntityFrom(DAMAGE, 1.0F + level);
        entity.addPotionEffect(new PotionEffect(Potion.hunger.id, 100, Math.min(level - 1, 2)));
        if (level >= 3) {
            entity.addPotionEffect(new PotionEffect(Potion.confusion.id, 120, 0));
        }
    }
}
