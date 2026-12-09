package com.socialrating.block;

import com.mojang.serialization.MapCodec;
import com.socialrating.SocialRatingMod;
import com.socialrating.event.BlockHooks;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.state.StateManager;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

import java.util.LinkedHashMap;
import java.util.Map;

/** Interactive city blocks. All behaviour lives in {@link BlockHooks}. */
public final class ModBlocks {
    private ModBlocks() {}

    public static final Map<String, Block> ALL = new LinkedHashMap<>();

    /** A horizontally-facing block that forwards right clicks to {@link BlockHooks}. */
    public static class CityBlock extends HorizontalFacingBlock {
        private final String kind;
        private final VoxelShape shape;
        public static final MapCodec<CityBlock> CODEC = createCodec(s -> new CityBlock("generic", s, null));

        public CityBlock(String kind, AbstractBlock.Settings settings, VoxelShape shape) {
            super(settings);
            this.kind = kind;
            this.shape = shape;
            setDefaultState(getStateManager().getDefaultState().with(FACING, net.minecraft.util.math.Direction.SOUTH));
        }

        @Override
        protected MapCodec<? extends HorizontalFacingBlock> getCodec() {
            return CODEC;
        }

        @Override
        protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(FACING);
        }

        @Override
        public BlockState getPlacementState(ItemPlacementContext ctx) {
            return getDefaultState().with(FACING, ctx.getHorizontalPlayerFacing().getOpposite());
        }

        @Override
        protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return shape != null ? shape : super.getOutlineShape(state, world, pos, context);
        }

        @Override
        protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
            if (world.isClient) return ActionResult.SUCCESS;
            if (player instanceof ServerPlayerEntity sp) BlockHooks.onUse(kind, sp, pos, state);
            return ActionResult.CONSUME;
        }

        public String kind() { return kind; }
    }

    private static AbstractBlock.Settings machine() {
        return AbstractBlock.Settings.create().strength(3.0f, 1200f).sounds(BlockSoundGroup.METAL).nonOpaque().requiresTool();
    }

    public static final Block SLOT_MACHINE = reg("slot_machine", new CityBlock("slot_machine", machine().luminance(s -> 9), Block.createCuboidShape(1, 0, 2, 15, 16, 14)));
    public static final Block METRO_TURNSTILE = reg("metro_turnstile", new CityBlock("turnstile", machine(), Block.createCuboidShape(0, 0, 4, 16, 14, 12)));
    public static final Block AIR_DEFENSE = reg("air_defense", new CityBlock("air_defense", machine(), null));
    public static final Block ATM = reg("atm", new CityBlock("atm", machine().luminance(s -> 6), Block.createCuboidShape(2, 0, 3, 14, 16, 13)));
    public static final Block GENERATOR = reg("generator", new CityBlock("generator", machine(), Block.createCuboidShape(1, 0, 3, 15, 12, 13)));
    public static final Block VAULT_DOOR = reg("vault_door", new CityBlock("vault", machine(), null));
    public static final Block BOSS_GATE = reg("boss_gate", new CityBlock("boss_gate", machine().luminance(s -> 12), null));
    public static final Block MAILBOX = reg("mailbox", new CityBlock("mailbox", machine(), Block.createCuboidShape(4, 0, 4, 12, 14, 12)));

    private static Block reg(String name, Block block) {
        Identifier id = Identifier.of(SocialRatingMod.MOD_ID, name);
        Registry.register(Registries.BLOCK, id, block);
        Registry.register(Registries.ITEM, id, new BlockItem(block, new Item.Settings()));
        ALL.put(name, block);
        return block;
    }

    public static void init() {
        // class load registers everything
    }
}
