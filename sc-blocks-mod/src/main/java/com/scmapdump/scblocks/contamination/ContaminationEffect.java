package com.scmapdump.scblocks.contamination;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;

/**
 * Strategy describing what one family of STALCRAFT contamination (radiation,
 * thermal, biological, psycho...) does to a living entity standing in it.
 *
 * <p>New anomaly families can be added by implementing this interface and
 * registering them in {@link ContaminationEffects} - no existing block or
 * effect code needs to change (Open/Closed).</p>
 */
public interface ContaminationEffect {

    /** Stable id matching the {@code kind} field in the block data. */
    String id();

    /**
     * Apply this contamination to {@code entity}. Called once per damage tick
     * while the entity overlaps a contamination block.
     *
     * @param level intensity from the game data (1 = weakest).
     */
    void apply(World world, EntityLivingBase entity, int level);
}
