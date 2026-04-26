package net.kenji.ydm_weapon_master_x_epic_fight.mixins;

import com.mojang.blaze3d.vertex.PoseStack;
import net.kenji.ydm_weapon_master_x_epic_fight.client.api.ShieldRenderManager;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.client.renderer.patched.item.RenderShield;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;

@Mixin(value = RenderShield.class, remap = false)
public class RenderShieldMixin {

    @Inject(method = "renderItemInHand", at = @At("HEAD"), cancellable = true, remap = false)
    public void onShieldRender(ItemStack itemstack, LivingEntityPatch<?> entitypatch, InteractionHand hand, OpenMatrix4f[] poses, MultiBufferSource buffer, PoseStack poseStack, int packedLight, float partialTicks, CallbackInfo ci){
        if(!(entitypatch instanceof PlayerPatch)) return;

        boolean shouldRender = ShieldRenderManager.shouldRenderShieldMap.getOrDefault(entitypatch.getOriginal().getUUID(), true);
        if(!shouldRender){
            ci.cancel();
        }
    }
}
