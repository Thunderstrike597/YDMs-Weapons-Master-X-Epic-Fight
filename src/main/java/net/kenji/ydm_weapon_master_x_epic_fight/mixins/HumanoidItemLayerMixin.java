package net.kenji.ydm_weapon_master_x_epic_fight.mixins;

import com.minecraftserverzone.weaponmaster.itemlayers.HumanoidItemLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yesman.epicfight.client.gui.screen.config.EpicFightControlOptionScreen;
import yesman.epicfight.main.EpicFightMod;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;

@Mixin(value = HumanoidItemLayer.class, remap = false)
public class HumanoidItemLayerMixin<T extends LivingEntity, M extends HumanoidModel<T> & ArmedModel> {

    /**
     * Cancels the original render method and replaces it with Epic Fight compatible rendering
     */
    @Inject(
        method = "render",
        at = @At("HEAD"),
        cancellable = true,
        remap = false
    )
    public void onRender(
        PoseStack poseStack,
        MultiBufferSource buffer,
        int packedLight,
        T entity,
        float limbSwing,
        float limbSwingAmount,
        float partialTicks,
        float ageInTicks,
        float netHeadYaw,
        float headPitch,
        CallbackInfo ci
    ) {
        // Only handle players with Epic Fight capability
        if (!(entity instanceof Player player)) {
            return;
        }

        // Check if the player has Epic Fight capability
        player.getCapability(EpicFightCapabilities.CAPABILITY_ENTITY).ifPresent(cap -> {
            if (cap instanceof PlayerPatch<?> patch) {
                if(patch.isBattleMode() && EpicFightMod.CLIENT_CONFIGS.filterAnimation.getValue())
                    ci.cancel();
                if(!EpicFightMod.CLIENT_CONFIGS.filterAnimation.getValue())
                    ci.cancel();
            }
        });
    }
}