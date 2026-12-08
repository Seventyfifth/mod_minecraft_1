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
    // Interactive 3D Meme Machines & Infrastructure (.nonOpaque() so custom 3D models render cleanly!)
    public static final Block PRIVAT_ATM = registerBlock("privat_atm",
            new PrivatAtmBlock(AbstractBlock.Settings.create().strength(3.0f, 6.0f).sounds(BlockSoundGroup.METAL).nonOpaque().luminance(state -> 7)));

    public static final Block SLOT_MACHINE = registerBlock("slot_machine",
            new SlotMachineBlock(AbstractBlock.Settings.create().strength(3.0f, 6.0f).sounds(BlockSoundGroup.METAL).nonOpaque().luminance(state -> 11)));

    public static final Block RADAR_CAMERA = registerBlock("radar_camera",
            new RadarCameraBlock(AbstractBlock.Settings.create().strength(2.5f, 5.0f).sounds(BlockSoundGroup.METAL).nonOpaque().luminance(state -> 5)));

    public static final Block METRO_TURNSTILE = registerBlock("metro_turnstile",
            new MetroTurnstileBlock(AbstractBlock.Settings.create().strength(4.0f, 10.0f).sounds(BlockSoundGroup.METAL).nonOpaque().luminance(state -> 6)));

    public static final Block METRO_TELEPORTER = registerBlock("metro_teleporter",
            new MetroTeleporterBlock(AbstractBlock.Settings.create().strength(4.0f, 10.0f).sounds(BlockSoundGroup.METAL).luminance(state -> 12)));

    public static final Block GENERATOR_BLOCK = registerBlock("generator_block",
            new GeneratorBlock(AbstractBlock.Settings.create().strength(3.5f, 8.0f).sounds(BlockSoundGroup.METAL).nonOpaque().luminance(state -> 14)));

    // v6.0.0 New Interactive RP Blocks: Heistable Bank Vault & Multi-Phase Boss Arena Terminal!
    public static final Block BANK_VAULT = registerBlock("bank_vault",
            new BankVaultBlock(AbstractBlock.Settings.create().strength(8.0f, 20.0f).sounds(BlockSoundGroup.METAL).luminance(state -> 8)));

    public static final Block BOSS_TERMINAL = registerBlock("boss_terminal",
            new BossTerminalBlock(AbstractBlock.Settings.create().strength(6.0f, 20.0f).sounds(BlockSoundGroup.METAL).nonOpaque().luminance(state -> 13)));

    // v6.5.0/v7.0.0 6 Secret Interactive 3D Mystery City Blocks!
    public static final Block COFFEE_MACHINE = registerBlock("coffee_machine",
            new MysteryCityBlock(MysteryCityBlock.TYPE_COFFEE_MACHINE, AbstractBlock.Settings.create().strength(3.0f, 6.0f).sounds(BlockSoundGroup.METAL).nonOpaque().luminance(state -> 7)));
    public static final Block MYSTERY_VENDING = registerBlock("mystery_vending",
            new MysteryCityBlock(MysteryCityBlock.TYPE_MYSTERY_VENDING, AbstractBlock.Settings.create().strength(3.5f, 8.0f).sounds(BlockSoundGroup.METAL).nonOpaque().luminance(state -> 12)));
    public static final Block CURSED_BENCH = registerBlock("cursed_bench",
            new MysteryCityBlock(MysteryCityBlock.TYPE_CURSED_BENCH, AbstractBlock.Settings.create().strength(2.0f, 5.0f).sounds(BlockSoundGroup.WOOD).nonOpaque().luminance(state -> 4)));
    public static final Block DISCO_FLOOR = registerBlock("disco_floor",
            new MysteryCityBlock(MysteryCityBlock.TYPE_DISCO_FLOOR, AbstractBlock.Settings.create().strength(2.0f, 5.0f).sounds(BlockSoundGroup.GLASS).luminance(state -> 15)));
    public static final Block WISH_BOX = registerBlock("wish_box",
            new MysteryCityBlock(MysteryCityBlock.TYPE_WISH_BOX, AbstractBlock.Settings.create().strength(3.0f, 8.0f).sounds(BlockSoundGroup.METAL).nonOpaque().luminance(state -> 10)));
    public static final Block TRAP_MANHOLE = registerBlock("trap_manhole",
            new MysteryCityBlock(MysteryCityBlock.TYPE_TRAP_MANHOLE, AbstractBlock.Settings.create().strength(4.0f, 10.0f).sounds(BlockSoundGroup.METAL).luminance(state -> 3)));

    // Glowing Modern Ukrainian Brand Sign & Flag Blocks (64x64 HD!)
    public static final Block SIGN_PRIVAT = registerLogoBlock("sign_privat");
    public static final Block SIGN_ATB = registerLogoBlock("sign_atb");
    public static final Block SIGN_NOVA_POSHTA = registerLogoBlock("sign_nova_poshta");
    public static final Block SIGN_COURT = registerLogoBlock("sign_court");
    public static final Block SIGN_VLK = registerLogoBlock("sign_vlk");
    public static final Block SIGN_CASINO = registerLogoBlock("sign_casino");
    public static final Block SIGN_SHAURMA = registerLogoBlock("sign_shaurma");
    public static final Block SIGN_METRO = registerLogoBlock("sign_metro");
    public static final Block SIGN_DIIA = registerLogoBlock("sign_diia");
    public static final Block SIGN_UZ = registerLogoBlock("sign_uz");
    public static final Block SIGN_TEC5 = registerLogoBlock("sign_tec5");
    public static final Block SIGN_BLACKMARKET = registerLogoBlock("sign_blackmarket");
    public static final Block SIGN_HOME = registerLogoBlock("sign_home");
    public static final Block SIGN_SHELTER = registerLogoBlock("sign_shelter");
    public static final Block AIR_DEFENSE_TURRET = registerBlock("air_defense_turret",
            new Block(AbstractBlock.Settings.create().strength(4.5f, 12.0f).sounds(BlockSoundGroup.METAL).nonOpaque().luminance(state -> 10)));
    public static final Block UKRAINE_FLAG_BLOCK = registerLogoBlock("ukraine_flag_block");

    private MemeBlocks() {}

    private static Block registerLogoBlock(String name) {
        return registerBlock(name, new Block(AbstractBlock.Settings.create()
                .strength(1.8f, 4.0f)
                .sounds(BlockSoundGroup.GLASS)
                .luminance(state -> 12)));
    }

    private static Block registerBlock(String name, Block block) {
        Identifier id = Identifier.of(SocialRatingMod.MOD_ID, name);
        Registry.register(Registries.ITEM, id, new BlockItem(block, new Item.Settings()));
        return Registry.register(Registries.BLOCK, id, block);
    }

    public static void init() {
        // Static fields perform registration when loaded
    }
}
