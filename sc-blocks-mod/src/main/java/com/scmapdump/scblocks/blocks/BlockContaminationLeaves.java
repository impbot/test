package com.scmapdump.scblocks.blocks;

import com.scmapdump.scblocks.data.BlockDefinition;

import net.minecraft.block.material.Material;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

/**
 * Radioactive leaves: a solid, non-opaque (cutout) foliage block that is
 * flammable and contaminates entities moving through it. Unlike the open
 * contamination field it keeps a normal collision box, so it behaves like
 * leaves you can stand on.
 */
public class BlockContaminationLeaves extends BlockContamination {

    public BlockContaminationLeaves(BlockDefinition definition) {
        super(definition, Material.leaves);
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        return defaultCollisionBox(world, x, y, z); // leaves are solid
    }

    @Override
    public int getRenderBlockPass() {
        return 0; // cutout, like vanilla fast leaves
    }
}
