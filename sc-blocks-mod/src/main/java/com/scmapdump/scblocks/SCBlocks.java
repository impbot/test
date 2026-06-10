package com.scmapdump.scblocks;

import java.util.List;

import com.scmapdump.scblocks.data.BlockDefinition;
import com.scmapdump.scblocks.data.BlockDefinitionLoader;
import com.scmapdump.scblocks.registry.BlockFactory;
import com.scmapdump.scblocks.registry.SCBlockRegistry;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;

/**
 * Forge 1.7.10 mod that recreates the block mechanics of the STALCRAFT map data
 * (excluding model-blocks). Blocks are described by data and registered through
 * a small factory/registry pipeline.
 */
@Mod(modid = SCBlocks.MODID, name = SCBlocks.NAME, version = SCBlocks.VERSION)
public class SCBlocks {

    public static final String MODID = "scblocks";
    public static final String NAME = "SC Blocks";
    public static final String VERSION = "1.0.0";

    public static final CreativeTabs CREATIVE_TAB = new CreativeTabs(MODID) {
        @Override
        @SideOnly(Side.CLIENT)
        public Item getTabIconItem() {
            return Item.getItemFromBlock(Blocks.stone);
        }
    };

    @Mod.Instance(MODID)
    public static SCBlocks instance;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        List<BlockDefinition> definitions = BlockDefinitionLoader.loadBundled();
        SCBlockRegistry registry = new SCBlockRegistry(new BlockFactory());
        registry.registerAll(definitions);
        event.getModLog().info("Registered " + registry.registered().size()
                + " STALCRAFT blocks (model-blocks excluded).");
    }
}
