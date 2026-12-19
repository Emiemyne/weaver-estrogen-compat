package xox.compat.weaverestrogen.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.armortrim.ArmorTrim;
import xox.compat.weaverestrogen.CompatConfig;
import xox.compat.weaverestrogen.EstrogenBoobClothing;

/**
 * Estrogen's BoobFeatureLayer draws the chest through the Kotlin extension function
 * IPlayerModelKt.renderBoobs(...). We wrap that single call: let Estrogen draw the bare chest first,
 * then draw Weavers Paradise upperwear over it using the same size/physics transform.
 *
 * Target is given by name, so Estrogen is not needed on the compile classpath.
 * This mod hard-depends on Estrogen and Weavers Paradise, so no mixin plugin is needed.
 */
@Mixin(targets = "dev.mayaqq.estrogen.client.content.entityRenderers.boobs.BoobFeatureLayer", remap = false)
public abstract class EstrogenBoobFeatureLayerMixin {

    @WrapOperation(
            method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/player/Player;FFFFFF)V",
            at = @At(
                    value = "INVOKE",
                    target = "Ldev/mayaqq/estrogen/injection/IPlayerModelKt;renderBoobs(Lnet/minecraft/client/model/EntityModel;Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;IILnet/minecraft/client/player/AbstractClientPlayer;FF)V"
            ),
            remap = false
    )
    private void weaversparadise$renderClothingOnBoobs(
            EntityModel<?> model,
            PoseStack poseStack,
            VertexConsumer skinConsumer,
            int light,
            int overlay,
            AbstractClientPlayer player,
            float size,
            float yOffset,
            Operation<Void> original,
            @Local(argsOnly = true) MultiBufferSource bufferSource
    ) {
        if (CompatConfig.COSPLAY_CHEST_MODE.get() == CompatConfig.CosplayChestMode.ALL_HIDDEN
                && EstrogenBoobClothing.cosplayReplacesChest(player)) {
            return;
        }
        original.call(model, poseStack, skinConsumer, light, overlay, player, size, yOffset);
        EstrogenBoobClothing.render(model, poseStack, bufferSource, player, light, overlay);
    }

    /**
     * Estrogen draws the real chestplate's "armor chest" here. While a cosplay replaces the chest piece the real
     * chestplate is not visible, so its armor chest must not be drawn either.
     */
    @WrapOperation(
            method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/player/Player;FFFFFF)V",
            at = @At(
                    value = "INVOKE",
                    target = "Ldev/mayaqq/estrogen/injection/IPlayerModelKt;renderBoobArmor(Lnet/minecraft/client/model/EntityModel;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IZFFFZLnet/minecraft/client/player/AbstractClientPlayer;FF)V"
            ),
            remap = false
    )
    private void weaversparadise$skipArmorBoobsUnderCosplay(
            EntityModel<?> model, PoseStack poseStack, MultiBufferSource bufferSource, int light, boolean glint,
            float red, float green, float blue, boolean overlay, AbstractClientPlayer player, float size, float yOffset,
            Operation<Void> original
    ) {
        if (EstrogenBoobClothing.cosplayReplacesChest(player)) return;
        original.call(model, poseStack, bufferSource, light, glint, red, green, blue, overlay, player, size, yOffset);
    }

    @WrapOperation(
            method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/player/Player;FFFFFF)V",
            at = @At(
                    value = "INVOKE",
                    target = "Ldev/mayaqq/estrogen/injection/IPlayerModelKt;renderBoobArmorTrim(Lnet/minecraft/client/model/EntityModel;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IZLnet/minecraft/world/item/armortrim/ArmorTrim;Lnet/minecraft/core/Holder;Lnet/minecraft/client/renderer/texture/TextureAtlas;Lnet/minecraft/client/player/AbstractClientPlayer;)V"
            ),
            remap = false
    )
    private void weaversparadise$skipArmorTrimUnderCosplay(
            EntityModel<?> model, PoseStack poseStack, MultiBufferSource bufferSource, int light, boolean glint,
            ArmorTrim trim, Holder<ArmorMaterial> material, TextureAtlas trimAtlas, AbstractClientPlayer player,
            Operation<Void> original
    ) {
        if (EstrogenBoobClothing.cosplayReplacesChest(player)) return;
        original.call(model, poseStack, bufferSource, light, glint, trim, material, trimAtlas, player);
    }
}
