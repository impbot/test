package com.scmapdump.scblocks.blocks;

import com.scmapdump.scblocks.SCBlocks;
import com.scmapdump.scblocks.data.BlockDefinition;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * Plain STALCRAFT cube block. Its mechanics are entirely data-driven by a
 * {@link BlockDefinition}: opacity, collision, rotation-on-placement and custom
 * AABB bounds all come straight from the game config.
 */
public class BlockSC extends Block {

    private final BlockDefinition definition;
    @SideOnly(Side.CLIENT)
    private IIcon icon;

    public BlockSC(BlockDefinition definition) {
        super(definition.transparent() ? Material.glass : Material.rock);
        this.definition = definition;
        setBlockName(SCBlocks.MODID + "." + definition.name());
        setHardness(1.5F);
        setResistance(6.0F);
        setCreativeTab(SCBlocks.CREATIVE_TAB);
        if (definition.hasCustomBounds()) {
            float[] b = definition.bounds();
            setBlockBounds(b[0], b[1], b[2], b[3], b[4], b[5]);
        }
        if (!definition.opaque()) {
            setLightOpacity(0);
        }
    }

    @Override
    public boolean isOpaqueCube() {
        return definition.opaque();
    }

    @Override
    public boolean renderAsNormalBlock() {
        return definition.opaque() && !definition.hasCustomBounds();
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        if (!definition.collide()) {
            return null;
        }
        return super.getCollisionBoundingBoxFromPool(world, x, y, z);
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        if (definition.rotatable()) {
            int facing = MathHelper.floor_double((placer.rotationYaw * 4.0F / 360.0F) + 0.5D) & 3;
            world.setBlockMetadataWithNotify(x, y, z, facing, 2);
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        icon = register.registerIcon(SCBlocks.MODID + ":" + definition.name());
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return icon;
    }
}
