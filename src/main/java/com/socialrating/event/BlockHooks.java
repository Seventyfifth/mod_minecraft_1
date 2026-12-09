package com.socialrating.event;

import net.minecraft.block.BlockState;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;

/** Server-side behaviour of the interactive city blocks. */
public final class BlockHooks {
    private BlockHooks() {}

    public static void onUse(String kind, ServerPlayerEntity player, BlockPos pos, BlockState state) {
    }
}
