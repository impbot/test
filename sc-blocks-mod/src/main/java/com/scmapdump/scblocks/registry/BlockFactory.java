package com.scmapdump.scblocks.registry;

import java.util.EnumMap;
import java.util.Map;

import com.scmapdump.scblocks.blocks.BlockContamination;
import com.scmapdump.scblocks.blocks.BlockContaminationLeaves;
import com.scmapdump.scblocks.blocks.BlockContaminationWater;
import com.scmapdump.scblocks.blocks.BlockSC;
import com.scmapdump.scblocks.data.BlockDefinition;

import net.minecraft.block.Block;

/**
 * Builds a concrete {@link Block} from a {@link BlockDefinition}.
 *
 * <p>Each block family is created by a {@link BlockProvider} registered against
 * its {@link BlockDefinition.Category}. Adding a new family means registering a
 * provider, not editing a {@code switch} - so the factory is open for extension
 * but closed for modification.</p>
 */
public final class BlockFactory {

    /** Creates a block for a single definition. */
    public interface BlockProvider {
        Block create(BlockDefinition definition);
    }

    private final Map<BlockDefinition.Category, BlockProvider> providers =
            new EnumMap<BlockDefinition.Category, BlockProvider>(BlockDefinition.Category.class);

    public BlockFactory() {
        register(BlockDefinition.Category.BLOCK, new BlockProvider() {
            public Block create(BlockDefinition d) {
                return new BlockSC(d);
            }
        });
        register(BlockDefinition.Category.CONTAMINATION, new BlockProvider() {
            public Block create(BlockDefinition d) {
                return new BlockContamination(d);
            }
        });
        register(BlockDefinition.Category.CONTAMINATION_WATER, new BlockProvider() {
            public Block create(BlockDefinition d) {
                return new BlockContaminationWater(d);
            }
        });
        register(BlockDefinition.Category.CONTAMINATION_LEAVES, new BlockProvider() {
            public Block create(BlockDefinition d) {
                return new BlockContaminationLeaves(d);
            }
        });
    }

    public void register(BlockDefinition.Category category, BlockProvider provider) {
        providers.put(category, provider);
    }

    public Block create(BlockDefinition definition) {
        BlockProvider provider = providers.get(definition.category());
        if (provider == null) {
            provider = providers.get(BlockDefinition.Category.BLOCK);
        }
        return provider.create(definition);
    }
}
