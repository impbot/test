package com.scmapdump.scblocks.contamination.effects;

import com.scmapdump.scblocks.contamination.ContaminationDamageSource;
import com.scmapdump.scblocks.contamination.ContaminationEffect;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

/** Psycho: mostly disorienting (nausea/blindness) with minor armor-piercing damage. */
public class PsychoEffect implements ContaminationEffect {

    private static final DamageSource DAMAGE = new ContaminationDamageSource("sc_psycho");

    @Override
    public String id() {
        return "psycho";
    }

    @Override
    public void apply(World world, EntityLivingBase entity, int level) {
        entity.addPotionEffect(new PotionEffect(Potion.confusion.id, 140, 0));
        entity.addPotionEffect(new PotionEffect(Potion.blindness.id, 60 + level * 20, 0));
        if (level >= 2) {
            entity.attackEntityFrom(DAMAGE, 0.5F * (level - 1));
        }
    }
}
