package net.kenji.ydm_weapon_master_x_epic_fight.client;

import net.kenji.ydm_weapon_master_x_epic_fight.YdmXEpicFight;
import net.kenji.ydm_weapon_master_x_epic_fight.client.layers.WeaponMasterEpicFightLayer;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import yesman.epicfight.api.client.forgeevent.PatchedRenderersEvent;
import yesman.epicfight.client.renderer.patched.entity.PPlayerRenderer;
import yesman.epicfight.client.renderer.patched.entity.PatchedEntityRenderer;

@Mod.EventBusSubscriber(modid = YdmXEpicFight.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ClientSetup {

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        // Client setup code
    }

    @SubscribeEvent
    public static void onPatchedRenderers(PatchedRenderersEvent.Modify event) {
        // Register the Epic Fight compatible layer for YDM's Weapon Master
        PatchedEntityRenderer renderer = event.get(EntityType.PLAYER);
        if (renderer instanceof PPlayerRenderer playerRenderer) {
            playerRenderer.addCustomLayer(new WeaponMasterEpicFightLayer(playerRenderer.getDefaultMesh()));
        }
    }

}