package net.kenji.ydm_weapon_master_x_epic_fight.client.compat.woh_combat_hotbar.layers;

import com.minecraftserverzone.weaponmaster.itemlayers.HumanoidItemLayer;
import com.minecraftserverzone.weaponmaster.setup.configs.ConfigHolder;
import com.minecraftserverzone.weaponmaster.setup.events_on_client.ClientOnlyForgeSetup;
import com.minecraftserverzone.weaponmaster.setup.playerdata.IPlayerData;
import com.minecraftserverzone.weaponmaster.setup.playerdata.PlayerData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.kenji.epic_fight_combat_hotbar.capability.ModCapabilities;
import net.kenji.woh.item.custom.base.HolsterShieldBase;
import net.kenji.woh.item.custom.base.HolsterWeaponBase;
import net.kenji.ydm_weapon_master_x_epic_fight.ConfigClient;
import net.kenji.ydm_weapon_master_x_epic_fight.client.api.ShieldRenderManager;
import net.kenji.ydm_weapon_master_x_epic_fight.client.compat.combat_hotbar.CombatHotbarCache;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.Nullable;
import org.jline.utils.Log;
import org.joml.Matrix4f;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.client.mesh.HumanoidMesh;
import yesman.epicfight.client.renderer.patched.item.RenderShield;
import yesman.epicfight.client.renderer.patched.layer.ModelRenderLayer;
import yesman.epicfight.client.world.capabilites.entitypatch.player.AbstractClientPlayerPatch;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;
import yesman.epicfight.world.capabilities.item.CapabilityItem;
import yesman.epicfight.world.capabilities.item.WeaponCapability;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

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
            // Guard for other players — bail out if PlayerData hasn't fully synced yet
            if (!(player instanceof LocalPlayer)) {
                PlayerData data = ((IPlayerData) player).getPlayerData();
                if (data == null
                        || data.inventory == null || data.inventory.length < 9
                        || data.toggleSlots == null || data.toggleSlots.length < 10
                        || data.mover == null || data.positions == null
                        || data.rotations == null || data.scale == null) return;
            }

            int currentLightLevel = LevelRenderer.getLightColor(
                    player.level(), player.blockPosition());

            boolean isLocalPlayer = player instanceof LocalPlayer;

            // --- Resolve config data ---
            String[] moveSlots;
            int[] slotPositions, slotRotations, scale, toggleSlots;
            String slotAttachmentRaw;
            int selectedSlot;

            if (isLocalPlayer) {
                moveSlots         = ClientOnlyForgeSetup.slotMover.split("_");
                slotPositions     = ClientOnlyForgeSetup.slotPositions;
                slotRotations     = ClientOnlyForgeSetup.slotRotations;
                scale             = ClientOnlyForgeSetup.scale;
                slotAttachmentRaw = ClientOnlyForgeSetup.slotAttachment;
                selectedSlot      = player.getInventory().selected;
                toggleSlots       = new int[]{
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
            } else {
                // Safe to read — guard above already verified all fields
                PlayerData data = ((IPlayerData) player).getPlayerData();
                moveSlots         = data.mover.split("_");
                slotPositions     = data.positions;
                slotRotations     = data.rotations;
                scale             = data.scale;
                slotAttachmentRaw = data.slotAttachments;
                selectedSlot      = data.selectedSlot;
                toggleSlots       = data.toggleSlots;
            }

            // --- Parse shared config ---
            String[][] moveTypes = new String[13][];
            for (int i = 0; i < 13; i++) moveTypes[i] = moveSlots[i].split(";");

            String[][] bodyattachment = new String[14][2];
            String[] bodyattachments = slotAttachmentRaw.split(",");
            for (int i = 0; i < 14 && i < bodyattachments.length; i++) {
                String[] parts = bodyattachments[i].split("-");
                bodyattachment[i][0] = parts.length > 0 ? parts[0] : "body";
                bodyattachment[i][1] = parts.length > 1 ? parts[1] : "body";
            }

            // --- Resolve items ---
            List<ItemStack> hotbarItems = new ArrayList<>();
            if (isLocalPlayer) {
                for (int i = 0; i < 9; i++)
                    hotbarItems.add(player.getInventory().getItem(i));
                for (int i = 0; i < handler.getSlots(); i++)
                    hotbarItems.add(handler.getStackInSlot(i));

            }  else {
                PlayerData data = ((IPlayerData) player).getPlayerData();
                for (int i = 0; i < 9; i++)
                    hotbarItems.add(data.inventory[i] != null ? data.inventory[i] : ItemStack.EMPTY);

                // Try reading the capability directly — only works if your cap syncs to clients
                player.getCapability(ModCapabilities.COMBAT_HOTBAR).ifPresent(otherHandler -> {
                    for (int i = 0; i < otherHandler.getSlots(); i++)
                        hotbarItems.add(otherHandler.getStackInSlot(i));
                });
                // Pad to 4 slots if cap wasn't present
                while (hotbarItems.size() < 13)
                    hotbarItems.add(ItemStack.EMPTY);
            }

            // Find shield and banner slots - CHECK BOTH HOTBAR AND COMBATHOTBAR
            int shieldAt = -1;
            int bannerAt = -1;

            // Check regular hotbar (slots 0-4)
            for (int i = 0; i < 5; ++i) {
                ItemStack stack = hotbarItems.get(i);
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
                ItemStack bannerStack = hotbarItems.get(bannerAt);
                renderBanner(patch, player, bannerStack, poseStack, buffer, currentLightLevel, poses,
                        bodyattachment, slotPositions, slotRotations, scale, moveTypes,
                        selectedSlot, shieldAt, bannerAt, toggleSlots);
            }

            if(ConfigClient.ALT_SHIELD_HOLSTER.get())
                shieldAt = 45;
            // Render shield
            if ((shieldAt != -1 && selectedSlot != shieldAt && toggleSlots[9] == 1) || shieldAt == 45) {

                if(!ConfigClient.ALT_SHIELD_HOLSTER.get()) {
                    ItemStack shieldStack = hotbarItems.get(shieldAt);
                    renderShieldItem(patch, player, shieldStack, poseStack, buffer, currentLightLevel, poses,
                            bodyattachment, slotPositions, slotRotations, scale, moveTypes,
                            selectedSlot, shieldAt, bannerAt, toggleSlots);
                }
                else if(player.getOffhandItem().getItem() instanceof ShieldItem){
                    ItemStack shieldStack = player.getOffhandItem();
                    renderShieldItem(patch, player, shieldStack, poseStack, buffer, currentLightLevel, poses,
                            bodyattachment, slotPositions, slotRotations, scale, moveTypes,
                            selectedSlot, shieldAt, bannerAt, toggleSlots);
                }
            }

            for (int slot = 0; slot < 5; slot++) {
                if (slot == selectedSlot || slot == shieldAt || slot == bannerAt) continue;
                if (toggleSlots[slot] == 0) continue;

                ItemStack stack = hotbarItems.get(slot);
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
                // Use YDM slots 5-8 only if they're actually configured/enabled
                int ydmSlot = combatSlot + 5;

                // Bounds check before touching any arrays
                if (ydmSlot >= toggleSlots.length || ydmSlot >= slotPositions.length / 3) continue;
                if (toggleSlots[ydmSlot] == 0) continue;
                if (ydmSlot == shieldAt || ydmSlot == bannerAt) continue;

                ItemStack stack = hotbarItems.get(combatSlot + 9);
                if (stack.isEmpty()) continue;
                if (stack.getItem() instanceof HolsterWeaponBase) continue;
                if (stack.getItem() == player.getMainHandItem().getItem()) continue;

                if (stack.getItem() instanceof TieredItem && !(stack.getItem() instanceof Equipable)) {
                    renderHotbarItem(
                            patch, player, stack, ydmSlot, poseStack, buffer, currentLightLevel,
                            poses, bodyattachment, slotPositions, slotRotations, scale,
                            moveTypes, selectedSlot, shieldAt, bannerAt, toggleSlots
                    );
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
        if(shieldStack.getItem() instanceof HolsterShieldBase)
            return;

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
                    (float) (slotPositions[27] + add[0]) / 100.0F,
                    (float) (slotPositions[28] + add[1]) / 100.0F,
                    (float) (slotPositions[29] + add[2]) / 100.0F
            );

            // Apply movement based on other items
            float moveBy2 = (float) hasItems(player, moveTypes, slot, selectedSlot, shieldAt, bannerAt, toggleSlots) * 0.042F;
            move(poseStack, moveTypes, slot, moveBy2);
            float moveBy = hasEquipments(player, moveTypes, slot) ? 0.038F : 0.0F;
            move(poseStack, moveTypes, slot, moveBy);

            poseStack.translate(0.0F, 0.0F, 0.015);

            // Apply config rotations
            poseStack.mulPose(Axis.XP.rotationDegrees((float) (slotRotations[27] + add[3])));
            poseStack.mulPose(Axis.YP.rotationDegrees((float) (slotRotations[28] + add[4])));
            poseStack.mulPose(Axis.ZP.rotationDegrees((float) (slotRotations[29] + add[5])));

            // Apply shield-specific transform
            poseStack.translate(0.3F, 0.7, 0.5F);
            float scalePlus = ((float) scale[9] + 0.001F + (float) add[6]) / 100.0F;
            float f = 0.6F;
            poseStack.scale(f + scalePlus, f + scalePlus, f + scalePlus);
            poseStack.translate(-0.25F, -0.375F, -0.625F);
            poseStack.mulPose(Axis.YP.rotationDegrees(-90.0F));

            boolean shouldRenderShield = ShieldRenderManager.shouldRenderShieldMap.getOrDefault(player.getUUID(), true);

                if (!ConfigClient.ALT_SHIELD_HOLSTER.get() || !shouldRenderShield) {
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
                }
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

