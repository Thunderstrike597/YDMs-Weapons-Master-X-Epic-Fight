package net.kenji.ydm_weapon_master_x_epic_fight.client.compat.woh_combat_hotbar.layers;

import com.minecraftserverzone.weaponmaster.itemlayers.HumanoidItemLayer;
import com.minecraftserverzone.weaponmaster.setup.configs.ConfigHolder;
import com.minecraftserverzone.weaponmaster.setup.events_on_client.ClientOnlyForgeSetup;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.kenji.epic_fight_combat_hotbar.capability.ModCapabilities;
import net.kenji.woh.item.custom.base.HolsterWeaponBase;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.client.mesh.HumanoidMesh;
import yesman.epicfight.client.renderer.patched.layer.ModelRenderLayer;
import yesman.epicfight.client.world.capabilites.entitypatch.player.AbstractClientPlayerPatch;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;

@OnlyIn(Dist.CLIENT)
public class WohHotbarCompatLayer extends ModelRenderLayer<
        AbstractClientPlayer,
        AbstractClientPlayerPatch<AbstractClientPlayer>,
        PlayerModel<AbstractClientPlayer>,
        RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>>,
        HumanoidMesh
        > {

    public WohHotbarCompatLayer(AssetAccessor<HumanoidMesh> mesh) {
        super(mesh);
    }

    @Override
    protected void renderLayer(
            AbstractClientPlayerPatch<AbstractClientPlayer> patch,
            AbstractClientPlayer player,
            @Nullable RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parentLayer,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int light,
            OpenMatrix4f[] poses,
            float limbSwing,
            float limbSwingAmount,
            float partialTicks,
            float ageInTicks
    ) {
        player.getCapability(ModCapabilities.COMBAT_HOTBAR).ifPresent((handler) -> {
            int currentLightLevel = LevelRenderer.getLightColor(
                    player.level(),
                    player.blockPosition()
            );

            // Get YDM config data
            String[] moveSlots = ClientOnlyForgeSetup.slotMover.split("_");
            String[][] moveTypes = new String[][]{
                    moveSlots[0].split(";"), moveSlots[1].split(";"), moveSlots[2].split(";"),
                    moveSlots[3].split(";"), moveSlots[4].split(";"), moveSlots[5].split(";"),
                    moveSlots[6].split(";"), moveSlots[7].split(";"), moveSlots[8].split(";"),
                    moveSlots[9].split(";"), moveSlots[10].split(";"), moveSlots[11].split(";"),
                    moveSlots[12].split(";")
            };

            int[] slotPositions = ClientOnlyForgeSetup.slotPositions;
            int[] slotRotations = ClientOnlyForgeSetup.slotRotations;
            int[] scale = ClientOnlyForgeSetup.scale;

            String[] bodyattachments = ClientOnlyForgeSetup.slotAttachment.split(",");
            String[][] bodyattachment = new String[14][2];
            for (int i = 0; i < 14 && i < bodyattachments.length; ++i) {
                String[] parts = bodyattachments[i].split("-");
                bodyattachment[i][0] = parts.length > 0 ? parts[0] : "body";
                bodyattachment[i][1] = parts.length > 1 ? parts[1] : "body";
            }

            int[] toggleSlots = new int[]{
                    (Boolean) ConfigHolder.COMMON.TOGGLE_SLOT_MODEL[0].get() ? 1 : 0,
                    (Boolean) ConfigHolder.COMMON.TOGGLE_SLOT_MODEL[1].get() ? 1 : 0,
                    (Boolean) ConfigHolder.COMMON.TOGGLE_SLOT_MODEL[2].get() ? 1 : 0,
                    (Boolean) ConfigHolder.COMMON.TOGGLE_SLOT_MODEL[3].get() ? 1 : 0,
                    (Boolean) ConfigHolder.COMMON.TOGGLE_SLOT_MODEL[4].get() ? 1 : 0,
                    (Boolean) ConfigHolder.COMMON.TOGGLE_SLOT_MODEL[5].get() ? 1 : 0,
                    (Boolean) ConfigHolder.COMMON.TOGGLE_SLOT_MODEL[6].get() ? 1 : 0,
                    (Boolean) ConfigHolder.COMMON.TOGGLE_SLOT_MODEL[7].get() ? 1 : 0,
                    (Boolean) ConfigHolder.COMMON.TOGGLE_SLOT_MODEL[8].get() ? 1 : 0,
                    (Boolean) ConfigHolder.COMMON.TOGGLE_SLOT_MODEL[9].get() ? 1 : 0,
                    (Boolean) ConfigHolder.COMMON.TOGGLE_SLOT_MODEL[10].get() ? 1 : 0,
                    (Boolean) ConfigHolder.COMMON.TOGGLE_SLOT_MODEL[11].get() ? 1 : 0,
                    (Boolean) ConfigHolder.COMMON.TOGGLE_SLOT_MODEL[12].get() ? 1 : 0,
                    (Boolean) ConfigHolder.COMMON.TOGGLE_SLOT_MODEL[13].get() ? 1 : 0
            };


            int selectedSlot = player.getInventory().selected;

            // Find shield and banner slots - CHECK BOTH HOTBAR AND COMBATHOTBAR
            int shieldAt = -1;
            int bannerAt = -1;

            // Check regular hotbar (slots 0-4)
            for (int i = 0; i < 5; ++i) {
                ItemStack stack = player.getInventory().getItem(i);
                if (stack.getItem() instanceof ShieldItem && shieldAt == -1) {
                    shieldAt = i;
                }
                if (stack.getItem() instanceof BannerItem && bannerAt == -1) {
                    bannerAt = i;
                }
            }

            // Check CombatHotbar (for slots 5-8)
            for (int i = 0; i < 4; ++i) {
                ItemStack stack = handler.getStackInSlot(i); // Your custom method
                if (stack.getItem() instanceof ShieldItem && shieldAt == -1) {
                    shieldAt = i + 5; // Map to slot 5-8
                }
                if (stack.getItem() instanceof BannerItem && bannerAt == -1) {
                    bannerAt = i + 5; // Map to slot 5-8
                }
            }
            // Render banner
            if (bannerAt != -1 && selectedSlot != bannerAt && toggleSlots[10] == 1) {
                ItemStack bannerStack = player.getInventory().getItem(bannerAt);
                renderBanner(patch, player, bannerStack, poseStack, buffer, currentLightLevel, poses,
                        bodyattachment, slotPositions, slotRotations, scale, moveTypes,
                        selectedSlot, shieldAt, bannerAt, toggleSlots);
            }

            // Render shield
            if (shieldAt != -1 && selectedSlot != shieldAt && toggleSlots[9] == 1) {
                ItemStack shieldStack = player.getInventory().getItem(shieldAt);
                renderShieldItem(patch, player, shieldStack, poseStack, buffer, currentLightLevel, poses,
                        bodyattachment, slotPositions, slotRotations, scale, moveTypes,
                        selectedSlot, shieldAt, bannerAt, toggleSlots);
            }

            for (int slot = 0; slot < 5; slot++) {
                if (slot == selectedSlot || slot == shieldAt || slot == bannerAt) continue;
                if (toggleSlots[slot] == 0) continue;

                ItemStack stack = player.getInventory().getItem(slot);
                if (stack.isEmpty()) continue;
                if(stack.getItem() instanceof HolsterWeaponBase) continue;
                if (stack.getItem() instanceof TieredItem && !(stack.getItem() instanceof Equipable)) {
                    renderHotbarItem(
                            patch, player, stack, slot, poseStack, buffer, currentLightLevel,
                            poses, bodyattachment, slotPositions, slotRotations, scale,
                            moveTypes, selectedSlot, shieldAt, bannerAt, toggleSlots
                    );
                }
            }

            // CombatHotbar (slots 5-8)
            for (int combatSlot = 0; combatSlot < 4; combatSlot++) {
                int slot = combatSlot + 5; // Map to YDM slots 5-8
                if (slot == selectedSlot || slot == shieldAt || slot == bannerAt) continue;
                if (toggleSlots[slot] == 0) continue;

                ItemStack stack = handler.getStackInSlot(combatSlot); // GET FROM COMBATHOTBAR
                if (stack.isEmpty()) continue;
                if(stack.getItem() instanceof HolsterWeaponBase) continue;

                if (stack.getItem() != player.getMainHandItem().getItem()) {
                    if (stack.getItem() instanceof TieredItem && !(stack.getItem() instanceof Equipable)) {
                        renderHotbarItem(
                                patch, player, stack, slot, poseStack, buffer, currentLightLevel,
                                poses, bodyattachment, slotPositions, slotRotations, scale,
                                moveTypes, selectedSlot, shieldAt, bannerAt, toggleSlots
                        );
                    }
                }
            }
        });
    }

    private void renderBanner(
            PlayerPatch<AbstractClientPlayer> patch,
            Player player,
            ItemStack bannerStack,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int light,
            OpenMatrix4f[] poses,
            String[][] bodyattachment,
            int[] slotPositions,
            int[] slotRotations,
            int[] scale,
            String[][] moveTypes,
            int selectedSlot,
            int shieldAt,
            int bannerAt,
            int[] toggleSlots
    ){
            int slot = 10;
            poseStack.pushPose();
            try {
                // Get the appropriate joint based on config
                OpenMatrix4f jointMatrix = getJointMatrix(poses, bodyattachment[slot][1], patch);
                poseStack.mulPoseMatrix(convertToJomlMatrix(jointMatrix));

                // Apply unique item settings
                int[] add = HumanoidItemLayer.uniqueSettings(bannerStack, slot);

                // Apply config position
                poseStack.translate(
                        (float) (slotPositions[30] + add[0]) / 100.0F,
                        (float) (slotPositions[31] + add[1]) / 100.0F,
                        (float) (slotPositions[32] + add[2]) / 100.0F
                );

                // Apply movement based on other items
                float moveBy2 = (float) hasItems(player, moveTypes, slot, selectedSlot, shieldAt, bannerAt, toggleSlots) * 0.042F;
                move(poseStack, moveTypes, slot, moveBy2);
                float moveBy = hasEquipments(player, moveTypes, slot) ? 0.038F : 0.0F;
                move(poseStack, moveTypes, slot, moveBy);

                // Apply config rotations
                poseStack.mulPose(Axis.XP.rotationDegrees((float) (slotRotations[30] + add[3])));
                poseStack.mulPose(Axis.YP.rotationDegrees((float) (slotRotations[31] + add[4])));
                poseStack.mulPose(Axis.ZP.rotationDegrees((float) (slotRotations[32] + add[5])));

                // Apply banner-specific transform
                poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
                poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
                poseStack.translate(0.0F, 0.6, -0.3);

                // Apply config scale
                float scalePlus = ((float) scale[10] + 0.001F + (float) add[6]) / 100.0F;
                float f = 0.75F;
                poseStack.scale(f + scalePlus, f + scalePlus, f + scalePlus);

                Minecraft.getInstance().getItemRenderer().renderStatic(
                        bannerStack,
                        ItemDisplayContext.NONE,
                        light,
                        OverlayTexture.NO_OVERLAY,
                        poseStack,
                        buffer,
                        player.level(),
                        0
                );
            } finally {
                poseStack.popPose();
            }

    }

    private void renderShieldItem(
            PlayerPatch<AbstractClientPlayer> patch,
            Player player,
            ItemStack shieldStack,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int light,
            OpenMatrix4f[] poses,
            String[][] bodyattachment,
            int[] slotPositions,
            int[] slotRotations,
            int[] scale,
            String[][] moveTypes,
            int selectedSlot,
            int shieldAt,
            int bannerAt,
            int[] toggleSlots
    ) {
        int slot = 9;
        poseStack.pushPose();
        try {
            // Get the appropriate joint based on config
            OpenMatrix4f jointMatrix = getJointMatrix(poses, bodyattachment[slot][1], patch);
            poseStack.mulPoseMatrix(convertToJomlMatrix(jointMatrix));

            // Apply unique item settings
            int[] add = HumanoidItemLayer.uniqueSettings(shieldStack, slot);

            // Apply config position
            poseStack.translate(
                    (float)(slotPositions[27] + add[0]) / 100.0F,
                    (float)(slotPositions[28] + add[1]) / 100.0F,
                    (float)(slotPositions[29] + add[2]) / 100.0F
            );

            // Apply movement based on other items
            float moveBy2 = (float)hasItems(player, moveTypes, slot, selectedSlot, shieldAt, bannerAt, toggleSlots) * 0.042F;
            move(poseStack, moveTypes, slot, moveBy2);
            float moveBy = hasEquipments(player, moveTypes, slot) ? 0.038F : 0.0F;
            move(poseStack, moveTypes, slot, moveBy);

            poseStack.translate(0.0F, 0.0F, 0.015);

            // Apply config rotations
            poseStack.mulPose(Axis.XP.rotationDegrees((float)(slotRotations[27] + add[3])));
            poseStack.mulPose(Axis.YP.rotationDegrees((float)(slotRotations[28] + add[4])));
            poseStack.mulPose(Axis.ZP.rotationDegrees((float)(slotRotations[29] + add[5])));

            // Apply shield-specific transform
            poseStack.translate(0.3F, 0.7, 0.5F);
            float scalePlus = ((float)scale[9] + 0.001F + (float)add[6]) / 100.0F;
            float f = 0.6F;
            poseStack.scale(f + scalePlus, f + scalePlus, f + scalePlus);
            poseStack.translate(-0.25F, -0.375F, -0.625F);
            poseStack.mulPose(Axis.YP.rotationDegrees(-90.0F));

            Minecraft.getInstance().getItemRenderer().renderStatic(
                    shieldStack,
                    ItemDisplayContext.THIRD_PERSON_RIGHT_HAND,
                    light,
                    OverlayTexture.NO_OVERLAY,
                    poseStack,
                    buffer,
                    player.level(),
                    0
            );
        } finally {
            poseStack.popPose();
        }
    }

    private void renderHotbarItem(
            PlayerPatch<AbstractClientPlayer> patch,
            Player player,
            ItemStack stack,
            int slot,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int light,
            OpenMatrix4f[] poses,
            String[][] bodyattachment,
            int[] slotPositions,
            int[] slotRotations,
            int[] scale,
            String[][] moveTypes,
            int selectedSlot,
            int shieldAt,
            int bannerAt,
            int[] toggleSlots
    ) {
        Item item = stack.getItem();

        poseStack.pushPose();
        try {
            // Get the appropriate joint based on config
            OpenMatrix4f jointMatrix = getJointMatrix(poses, bodyattachment[slot][1], patch);
            poseStack.mulPoseMatrix(convertToJomlMatrix(jointMatrix));

            // Apply unique item settings
            int[] add = HumanoidItemLayer.uniqueSettings(stack, slot);

            // Apply config position
            poseStack.translate(
                    (float)(slotPositions[slot * 3] + add[0]) / 100.0F,
                    (float)(slotPositions[slot * 3 + 1] + add[1]) / 100.0F,
                    (float)(slotPositions[slot * 3 + 2] + add[2]) / 100.0F
            );

            // Apply movement based on other items and armor
            float moveBy = (float)hasItems(player, moveTypes, slot, selectedSlot, shieldAt, bannerAt, toggleSlots) * 0.042F;
            move(poseStack, moveTypes, slot, moveBy);
            float moveByArmor = hasEquipments(player, moveTypes, slot) ? 0.038F : 0.0F;
            move(poseStack, moveTypes, slot, moveByArmor);

            // Apply config rotations
            poseStack.mulPose(Axis.XP.rotationDegrees((float)(slotRotations[slot * 3] + add[3])));
            poseStack.mulPose(Axis.YP.rotationDegrees((float)(slotRotations[slot * 3 + 1] + add[4])));
            poseStack.mulPose(Axis.ZP.rotationDegrees((float)(slotRotations[slot * 3 + 2] + add[5])));

            // Apply config scale
            float scalePlus = ((float)scale[slot] + 0.001F + (float)add[6]) / 100.0F;
            float f = 1.0F;
            poseStack.scale(f + scalePlus, f + scalePlus, f + scalePlus);

            // Apply item-specific transforms and render
            ItemDisplayContext ctx = ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;

            if (item instanceof BowItem) {
                applyBowTransform(poseStack);
            } else if (item instanceof CrossbowItem) {
                applyCrossbowTransform(poseStack);
            } else if (item instanceof TridentItem) {
                applyTridentTransform(poseStack);
            } else if (item instanceof TieredItem && !(item instanceof Equipable)) {
                applyTieredItemTransform(poseStack);
            } else {
                applyDefaultTransform(poseStack);
            }

            Minecraft.getInstance().getItemRenderer().renderStatic(
                    stack,
                    ctx,
                    light,
                    OverlayTexture.NO_OVERLAY,
                    poseStack,
                    buffer,
                    player.level(),
                    0
            );
        } finally {
            poseStack.popPose();
        }
    }

    // Helper methods from YDM
    private int hasItems(Player player, String[][] moveTypes, int slot, int selected, int shieldSlot, int bannerSlot, int[] toggleSlots) {
        int i = 0;

        for(int j = 0; j < 9; ++j) {
            if (moveTypes[slot][0].contains(String.valueOf(j + 1)) &&
                    !player.getInventory().getItem(j).isEmpty() &&
                    player.getInventory().selected != j &&
                    toggleSlots[j] == 1) {
                ++i;
            }
        }

        if (moveTypes[slot][0].contains("shield") && shieldSlot > -1 &&
                player.getInventory().selected != shieldSlot && toggleSlots[9] == 1) {
            ++i;
        }

        if (moveTypes[slot][0].contains("banner") && bannerSlot > -1 &&
                player.getInventory().selected != bannerSlot && toggleSlots[10] == 1) {
            ++i;
        }

        return i;
    }

    private void move(PoseStack matrixStack, String[][] moveTypes, int slot, float translation) {
        if (moveTypes[slot][2].equals("-")) {
            translation = -translation;
        }

        if (moveTypes[slot][1].equals("x")) {
            matrixStack.translate(translation, 0.0F, 0.0F);
        } else if (moveTypes[slot][1].equals("y")) {
            matrixStack.translate(0.0F, translation, 0.0F);
        } else if (moveTypes[slot][1].equals("z")) {
            matrixStack.translate(0.0F, 0.0F, translation);
        }
    }

    private boolean hasEquipments(Player player, String[][] moveTypes, int slot) {
        boolean move = false;

        if (moveTypes[slot][0].contains("helm") && !player.getInventory().getArmor(3).isEmpty()) {
            move = true;
        }
        if (moveTypes[slot][0].contains("chest") && !player.getInventory().getArmor(2).isEmpty()) {
            move = true;
        }
        if (moveTypes[slot][0].contains("legs") && !player.getInventory().getArmor(1).isEmpty()) {
            move = true;
        }
        if (moveTypes[slot][0].contains("boots") && !player.getInventory().getArmor(0).isEmpty()) {
            move = true;
        }

        return move;
    }

    // Get Epic Fight joint based on YDM config attachment
    private OpenMatrix4f getJointMatrix(OpenMatrix4f[] poses, String attachmentPoint, PlayerPatch<AbstractClientPlayer> patch) {
        // Get the joint from the player's armature, not the mesh
        // The armature contains the Joint objects with getId() method

        try {
            // Map YDM attachment names to Epic Fight joint names
            String jointName = switch (attachmentPoint.toLowerCase()) {
                case "head" -> "Head";
                case "chest" -> "Chest";
                case "body" -> "Torso";
                case "rarm", "rightarm" -> "Arm_R";
                case "larm", "leftarm" -> "Arm_L";
                case "rleg", "rightleg" -> "Thigh_R";
                case "lleg", "leftleg" -> "Thigh_L";
                default -> "Chest";
            };

            // Get joint from the player's armature
            var armature = patch.getArmature();
            if (armature != null) {
                var joint = armature.searchJointByName(jointName);
                if (joint != null) {
                    int jointId = joint.getId();
                    if (jointId >= 0 && jointId < poses.length) {
                        return poses[jointId];
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error getting joint for attachment: " + attachmentPoint + " - " + e.getMessage());
        }

        // Fallback to Chest
        try {
            var armature = patch.getArmature();
            if (armature != null) {
                var fallbackJoint = armature.searchJointByName("Chest");
                if (fallbackJoint != null && fallbackJoint.getId() < poses.length) {
                    return poses[fallbackJoint.getId()];
                }
            }
        } catch (Exception e) {
            // Silent fallback
        }

        // Last resort
        return poses.length > 0 ? poses[0] : OpenMatrix4f.createScale(1.0F, 1.0F, 1.0F);
    }

    // Transform methods based on YDM's original code
    private void applyBowTransform(PoseStack poseStack) {
        poseStack.translate(0.0F, 0.35, 0.16);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
        poseStack.scale(0.8F, -0.8F, -0.8F);
        poseStack.translate(-0.05, 0.2, -0.07);
        poseStack.mulPose(Axis.YP.rotationDegrees(97.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(-6.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(40.0F));
    }

    private void applyCrossbowTransform(PoseStack poseStack) {
        poseStack.translate(-0.05, 0.35, 0.16);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(270.0F));
        poseStack.scale(0.8F, -0.8F, -0.8F);
        poseStack.translate(0.1F, -0.2F, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(0.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(60.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
    }

    private void applyTridentTransform(PoseStack poseStack) {
        poseStack.mulPose(Axis.ZP.rotationDegrees(140.0F));
        poseStack.translate(0.7F, 0.9, 0.61);
        poseStack.scale(0.9F, 0.9F, 0.9F);
        poseStack.translate(-0.45F, -1.07F, -0.535F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-60.0F));
    }

    private void applyTieredItemTransform(PoseStack poseStack) {
        poseStack.translate(0.0, 0, 0.16);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        poseStack.scale(0.8F, -0.8F, -0.8F);
        poseStack.translate(0.0, -0.18, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(55.0F));
    }

    private void applyDefaultTransform(PoseStack poseStack) {
        poseStack.translate(0.0F, 0.35, 0.16);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
        poseStack.scale(0.8F, -0.8F, -0.8F);
        poseStack.translate(0.1F, -0.1F, -0.08F);
    }

    private Matrix4f convertToJomlMatrix(OpenMatrix4f openMatrix) {
        return new Matrix4f(
                openMatrix.m00, openMatrix.m01, openMatrix.m02, openMatrix.m03,
                openMatrix.m10, openMatrix.m11, openMatrix.m12, openMatrix.m13,
                openMatrix.m20, openMatrix.m21, openMatrix.m22, openMatrix.m23,
                openMatrix.m30, openMatrix.m31, openMatrix.m32, openMatrix.m33
        );
    }
}

