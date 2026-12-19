package xox.compat.weaverestrogen;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import oshi.util.tuples.Pair;
import xox.labvorty.vortylib.utilities.VortyLibCurioUtilities;
import xox.labvorty.weaversparadise.configs.ClientConfig;
import xox.labvorty.weaversparadise.items.armor.ModelReplacer;
import xox.labvorty.weaversparadise.items.clothing.defined.Upperwear;
import xox.labvorty.weaversparadise.renderers.helpers.ColorHandlers;
import xox.labvorty.weaversparadise.renderers.helpers.RenderingUtils;

import java.lang.reflect.Field;

/**
 * Draws Weavers Paradise upperwear on top of Estrogen's chest geometry.
 *
 * Estrogen positions / scales / animates its chest ModelPart ("estrogen$boobs", added to PlayerModel by
 * its own mixin) every frame. Instead of duplicating that maths (size attribute, effect amplifier,
 * physics, body rotation...) we let Estrogen render first, then copy the finished transform of that part
 * onto our own slightly larger box that uses the clothing texture.
 */
public final class EstrogenBoobClothing {
    private static final String ESTROGEN_BOOBS_FIELD = "estrogen$boobs";

    private static ModelPart clothingPart;
    private static Field boobsField;
    private static boolean reflectionFailed;

    private EstrogenBoobClothing() {
    }

    public static void render(EntityModel<?> model, PoseStack poseStack, MultiBufferSource buffers,
                              AbstractClientPlayer player, int light, int overlay) {
        ModelPart boobs = getEstrogenBoobs(model);
        if (boobs == null || !boobs.visible) return;

        // chest-slot item wins over the curio, same as in the Wildfire compat
        UpperwearRenderInfo info = null;
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        if (chest.getItem() instanceof Upperwear) info = UpperwearRenderInfo.resolve(chest);
        if (info == null) {
            var match = VortyLibCurioUtilities.findFirstCurioOfType(player, Upperwear.class);
            if (match != null) info = UpperwearRenderInfo.resolve(match.stack());
        }
        if (info == null) return;

        ModelPart part = getClothingPart();
        part.copyFrom(boobs);
        part.visible = true;

        RenderingUtils utils = new RenderingUtils();
        String typeName = info.type().getSerializedName();
        int ticks = player.level() != null ? (int) player.level().getGameTime() : 0;

        Pair<Integer, Integer> one = ColorHandlers.handle(info.dyeOne(), info.colorOne(), info.secondaryOne(), info.lightOne(), player, light, ticks);
        VertexConsumer vcOne = utils.parseVC(buffers, info.dyeOne(), info.texture().getTextureOne(), typeName);
        part.render(poseStack, vcOne, one.getB(), overlay, opaque(one.getA()));

        if (info.texture().getRenderType()) {
            Pair<Integer, Integer> two = ColorHandlers.handle(info.dyeTwo(), info.colorTwo(), info.secondaryTwo(), info.lightTwo(), player, light, ticks);
            VertexConsumer vcTwo = utils.parseVC(buffers, info.dyeTwo(), info.texture().getTextureTwo(), typeName);
            part.render(poseStack, vcTwo, two.getB(), overlay, opaque(two.getA()));
        }
    }

    /**
     * True when a Weavers Paradise cosplay (ModelReplacer curio) is worn and replaces the chest piece.
     * Same condition HumanoidArmorLayerMixin of Weavers Paradise uses to draw the cosplay chest.
     */
    public static boolean cosplayReplacesChest(AbstractClientPlayer player) {
        if (VortyLibCurioUtilities.findFirstCurioOfType(player, ModelReplacer.class) == null) return false;
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        boolean chestArmorWorn = chest.getItem() instanceof ArmorItem armor && armor.getEquipmentSlot() == EquipmentSlot.CHEST;
        return chestArmorWorn || ClientConfig.FULL_ARMOR.get();
    }

    private static int opaque(int argb) {
        return (argb >>> 24) == 0 ? (argb | 0xFF000000) : argb;
    }

    private static ModelPart getClothingPart() {
        if (clothingPart == null) {
            MeshDefinition mesh = new MeshDefinition();
            // Estrogen's box is 8x2x2. On WP's 32x32 body texture the front face starts at (4,4); Estrogen samples
            // body rows 4..6, so the front face of this box must start at (4,8) -> texOffs(2,6).
            mesh.getRoot().addOrReplaceChild("boobs",
                    CubeListBuilder.create().texOffs(2, 6).addBox(-4.0F, 0.0F, 0.0F, 8.0F, 2.0F, 2.0F, new CubeDeformation(0.27F)),
                    PartPose.ZERO);
            clothingPart = LayerDefinition.create(mesh, 32, 32).bakeRoot().getChild("boobs");
        }
        return clothingPart;
    }

    private static ModelPart getEstrogenBoobs(EntityModel<?> model) {
        if (reflectionFailed || !(model instanceof PlayerModel<?>)) return null;
        try {
            if (boobsField == null) {
                boobsField = PlayerModel.class.getDeclaredField(ESTROGEN_BOOBS_FIELD);
                boobsField.setAccessible(true);
            }
            return (ModelPart) boobsField.get(model);
        } catch (ReflectiveOperationException | RuntimeException e) {
            reflectionFailed = true;
            return null;
        }
    }
}
