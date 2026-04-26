package net.kenji.ydm_weapon_master_x_epic_fight.client.api;

import net.kenji.ydm_weapon_master_x_epic_fight.ConfigClient;
import net.kenji.ydm_weapon_master_x_epic_fight.YdmXEpicFight;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ShieldItem;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;
import yesman.epicfight.world.capabilities.item.CapabilityItem;
import yesman.epicfight.world.capabilities.item.WeaponCapability;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = YdmXEpicFight.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ShieldRenderManager {
    public static Map<UUID, Boolean> shouldRenderShieldMap = new HashMap<>();

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event){
       Player player = event.player;

       shouldRenderShieldMap.put(player.getUUID(), getShouldRender(player));
    }


    public static boolean getShouldRender(Player player){
        CapabilityItem capItem = EpicFightCapabilities.getItemStackCapability(player.getMainHandItem());
        PlayerPatch<?> playerPatch = EpicFightCapabilities.getEntityPatch(player, PlayerPatch.class);

        // Guard against config not being loaded yet
        boolean altShieldHolster = false;
        try {
            altShieldHolster = ConfigClient.ALT_SHIELD_HOLSTER.get();
        } catch (Exception e) {
            return true; // Default behaviour if config isn't ready
        }

        if(!altShieldHolster){
            return true;
        }

        if(player.isUsingItem() && player.getOffhandItem().getItem() instanceof ShieldItem)
            return true;

        if(capItem.getStyle(playerPatch).canUseOffhand()){
            if(capItem instanceof WeaponCapability weaponCapability){
                if(weaponCapability.getWeaponCategory() != CapabilityItem.WeaponCategories.NOT_WEAPON)
                    if(weaponCapability.getWeaponCategory() != CapabilityItem.WeaponCategories.PICKAXE)
                        if(weaponCapability.getWeaponCategory() != CapabilityItem.WeaponCategories.SHOVEL)
                            if(weaponCapability.getWeaponCategory() != CapabilityItem.WeaponCategories.HOE)
                                return true;
            }
        }
        return false;
    }
}
