package com.socialrating.block;

import com.socialrating.DialogueManager;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Interactive "Табло Станцій Метро" (v7.0.0):
 * Opens the crisp RPG Metro Station Picker to travel smoothly between all 4 underground stations across the Mega-City!
 */
public class MetroTeleporterBlock extends Block {
    public MetroTeleporterBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient && player instanceof ServerPlayerEntity sp) {
            DialogueManager.open(sp, "metro_map", "§2§l🚇 КИЇВСЬКИЙ МЕТРОПОЛІТЕН — ТАБЛО СТАНЦІЙ", 0xFF10B981,
                    "Оберіть станцію призначення! Потяг доставить вас миттєво на підземну платформу з широкими ескалаторами на поверхню.",
                    "Ⓜ Хрещатик (Центр, ПриватБанк, АТБ, Дія)",
                    "Ⓜ Контрактова (Суд, Казино, ВЛК, Чорний Ринок)",
                    "Ⓜ Оболонь (Західний Житловий Район, Квартири)",
                    "Ⓜ Лівобережна (Вокзал УЗ, ТЕЦ-5, Офіс Президента)");
        }
        return ActionResult.SUCCESS;
    }
}
