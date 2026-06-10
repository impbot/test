package com.scmapdump.scblocks.blocks;

import com.scmapdump.scblocks.SCBlocks;
import com.scmapdump.scblocks.contamination.ContaminationEffect;
import com.scmapdump.scblocks.contamination.ContaminationEffects;
import com.scmapdump.scblocks.data.BlockDefinition;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

/**
 * A STALCRAFT anomaly contamination field (radiation / thermal / biological /
 * psycho). It has no collision so entities walk into it, and it damages any
 * living entity inside via a {@link ContaminationEffect} strategy chosen from
 * the block data.
 */
public class BlockContamination extends Block {

    /** Apply the effect this often (in ticks) instead of every render tick. */
    private static final int DAMAGE_INTERVAL = 10;

    private final ContaminationEffect effect;
    private final int level;
    private final String resourceName;
    @SideOnly(Side.CLIENT)
    private IIcon icon;

    public BlockContamination(BlockDefinition definition) {
        this(definition, Material.glass);
    }

    protected BlockContamination(BlockDefinition definition, Material material) {
        super(material);
        this.effect = ContaminationEffects.get(definition.contaminationKind());
        this.level = Math.max(definition.contaminationLevel(), 1);
        this.resourceName = definition.name();
        setBlockName(SCBlocks.MODID + "." + definition.name());
        setHardness(0.3F);
        setLightOpacity(0);
        setCreativeTab(SCBlocks.CREATIVE_TAB);
    }

    protected int level() {
        return level;
    }

    protected void contaminate(World world, EntityLivingBase entity) {
        effect.apply(world, entity, level);
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        return null; // passable field
    }

    /** The standard full-cube collision box, for subclasses that are solid. */
    protected AxisAlignedBB defaultCollisionBox(World world, int x, int y, int z) {
        return super.getCollisionBoundingBoxFromPool(world, x, y, z);
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return true;
    }

    @Override
    public int getRenderBlockPass() {
        return 1; // translucent pass for the tinted field
    }

    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        if (world.isRemote || !(entity instanceof EntityLivingBase)) {
            return;
        }
        if (world.getTotalWorldTime() % DAMAGE_INTERVAL == 0) {
            contaminate(world, (EntityLivingBase) entity);
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        icon = register.registerIcon(SCBlocks.MODID + ":" + resourceName);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return icon;
    }
}
