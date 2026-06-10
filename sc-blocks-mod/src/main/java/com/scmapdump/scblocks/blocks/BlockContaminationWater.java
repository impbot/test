package com.scmapdump.scblocks.blocks;

import com.scmapdump.scblocks.data.BlockDefinition;

import net.minecraft.block.material.Material;

/**
 * Radioactive water: a passable, translucent liquid-material block that applies
 * its contamination effect to entities swimming through it. Liquid flow is not
 * simulated - only the contact mechanic is modelled.
 */
public class BlockContaminationWater extends BlockContamination {

    public BlockContaminationWater(BlockDefinition definition) {
        super(definition, Material.water);
    }
}
