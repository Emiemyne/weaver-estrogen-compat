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
        original.call(model, poseStack, skinConsumer, light, overlay, player, size, yOffset);
        EstrogenBoobClothing.render(model, poseStack, bufferSource, player, light, overlay);
    }
}
