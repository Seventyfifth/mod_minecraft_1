package com.socialrating.block;

import com.socialrating.SocialRatingMod;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;

public final class MemeBlocks {
    public static final Block PRIVAT_ATM = registerBlock("privat_atm",
            new PrivatAtmBlock(AbstractBlock.Settings.create().strength(3.0f, 6.0f).sounds(BlockSoundGroup.METAL).luminance(state -> 7)));

    public static final Block SLOT_MACHINE = registerBlock("slot_machine",
            new SlotMachineBlock(AbstractBlock.Settings.create().strength(3.0f, 6.0f).sounds(BlockSoundGroup.METAL).luminance(state -> 11)));

    public static final Block RADAR_CAMERA = registerBlock("radar_camera",
            new RadarCameraBlock(AbstractBlock.Settings.create().strength(2.5f, 5.0f).sounds(BlockSoundGroup.METAL).luminance(state -> 5)));

    private MemeBlocks() {}

    private static Block registerBlock(String name, Block block) {
        Identifier id = Identifier.of(SocialRatingMod.MOD_ID, name);
        Registry.register(Registries.ITEM, id, new BlockItem(block, new Item.Settings()));
        return Registry.register(Registries.BLOCK, id, block);
    }

    public static void init() {
        // Static fields perform registration when loaded
    }
}
