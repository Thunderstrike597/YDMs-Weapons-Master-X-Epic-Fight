package net.kenji.ydm_weapon_master_x_epic_fight.client.compat;

import net.kenji.ydm_weapon_master_x_epic_fight.client.compat.combat_hotbar.layers.WeaponMasterEpicFightCompatLayer;
import net.kenji.ydm_weapon_master_x_epic_fight.client.compat.weapons_of_harmony.layers.WeaponMasterWohHolsterLayer;
import net.kenji.ydm_weapon_master_x_epic_fight.client.compat.woh_combat_hotbar.layers.WohHotbarCompatLayer;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import yesman.epicfight.api.client.forgeevent.PatchedRenderersEvent;
import yesman.epicfight.client.renderer.patched.entity.PPlayerRenderer;
import yesman.epicfight.client.renderer.patched.entity.PatchedEntityRenderer;

public class ModCompat {

    public static void Init(){
        if(ModList.get().isLoaded("epic_fight_combat_hotbar") && !ModList.get().isLoaded("woh")) {

            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
                IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
                modBus.addListener(CombaHotbarClientEvents::onModifyPatchedRenderers);
            });
        }
        if(ModList.get().isLoaded("woh") && !ModList.get().isLoaded("epic_fight_combat_hotbar")) {

            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
                IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
                modBus.addListener(WohClientEvents::onModifyPatchedRenderers);
            });
        }
        if(ModList.get().isLoaded("woh") && ModList.get().isLoaded("epic_fight_combat_hotbar")) {

            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
                IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
                modBus.addListener(WohXCombatHotbarClientEvents::onModifyPatchedRenderers);
            });
        }
    }

    public static class CombaHotbarClientEvents {
        @OnlyIn(Dist.CLIENT)
        @SubscribeEvent
        public static void onModifyPatchedRenderers(PatchedRenderersEvent.Modify event) {
            // Register the Epic Fight compatible layer for YDM's Weapon Master
            PatchedEntityRenderer renderer = event.get(EntityType.PLAYER);
            if (renderer instanceof PPlayerRenderer playerRenderer) {
                playerRenderer.addCustomLayer(new WeaponMasterEpicFightCompatLayer(playerRenderer.getDefaultMesh()));
            }
        }
    }
    public static class WohClientEvents {
        @OnlyIn(Dist.CLIENT)
        @SubscribeEvent
        public static void onModifyPatchedRenderers(PatchedRenderersEvent.Modify event) {
            // Register the Epic Fight compatible layer for YDM's Weapon Master
            PatchedEntityRenderer renderer = event.get(EntityType.PLAYER);
            if (renderer instanceof PPlayerRenderer playerRenderer) {
                playerRenderer.addCustomLayer(new WeaponMasterWohHolsterLayer(playerRenderer.getDefaultMesh()));
            }
        }
    }
    public static class WohXCombatHotbarClientEvents {
        @OnlyIn(Dist.CLIENT)
        @SubscribeEvent
        public static void onModifyPatchedRenderers(PatchedRenderersEvent.Modify event) {
            // Register the Epic Fight compatible layer for YDM's Weapon Master
            PatchedEntityRenderer renderer = event.get(EntityType.PLAYER);
            if (renderer instanceof PPlayerRenderer playerRenderer) {
                playerRenderer.addCustomLayer(new WohHotbarCompatLayer(playerRenderer.getDefaultMesh()));
                playerRenderer.addCustomLayer(new WeaponMasterWohHolsterLayer(playerRenderer.getDefaultMesh()));

            }
        }
    }
}
