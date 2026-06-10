package com.scmapdump.scblocks.registry;

import java.util.ArrayList;
import java.util.List;

import com.scmapdump.scblocks.data.BlockDefinition;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;

/**
 * Turns a list of {@link BlockDefinition}s into registered Forge blocks.
 *
 * <p>This class only orchestrates registration; block construction is delegated
 * to {@link BlockFactory} (passed in, not constructed here) so the registry has
 * a single responsibility and the creation strategy can be swapped in tests.</p>
 */
public final class SCBlockRegistry {

    private final BlockFactory factory;
    private final List<Block> registered = new ArrayList<Block>();

    public SCBlockRegistry(BlockFactory factory) {
        this.factory = factory;
    }

    public void registerAll(List<BlockDefinition> definitions) {
        for (BlockDefinition definition : definitions) {
            Block block = factory.create(definition);
            // Forge auto-creates an ItemBlock and assigns a free block id.
            GameRegistry.registerBlock(block, definition.name());
            registered.add(block);
        }
    }

    public List<Block> registered() {
        return registered;
    }
}
