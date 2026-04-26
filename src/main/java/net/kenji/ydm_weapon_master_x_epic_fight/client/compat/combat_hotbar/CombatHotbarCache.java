package net.kenji.ydm_weapon_master_x_epic_fight.client.compat.combat_hotbar;

import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CombatHotbarCache {
    // UUID -> array of 4 ItemStacks
    public static final Map<UUID, ItemStack[]> otherPlayerSlots = new HashMap<>();
}