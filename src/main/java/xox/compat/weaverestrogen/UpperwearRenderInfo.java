package xox.compat.weaverestrogen;

import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import xox.labvorty.weaversparadise.data.texture.ItemTexture;
import xox.labvorty.weaversparadise.data.texture.TextureRegistry;
import xox.labvorty.weaversparadise.items.clothing.*;
import xox.labvorty.weaversparadise.items.clothing.defined.*;
import xox.labvorty.weaversparadise.renderers.models.UpperwearModelRenderer;

/**
 * Everything needed to draw one upperwear item, resolved from its ItemStack.
 * Same item/material/texture mapping that GenderLayerMixin (Wildfire compat) uses.
 */
public record UpperwearRenderInfo(
        UpperwearModelRenderer.Type type,
        int colorOne, int secondaryOne, int colorTwo, int secondaryTwo,
        String dyeOne, String dyeTwo,
        int lightOne, int lightTwo,
        ItemTexture texture
) {
    @Nullable
    public static UpperwearRenderInfo resolve(ItemStack s) {
        if (!(s.getItem() instanceof Upperwear)) return null;
        var item = s.getItem();
        String material;
        UpperwearModelRenderer.Type type;
        String texKey;

        if (item instanceof ShirtInterface i) {
            if (item instanceof ShirtCottonItem) material = "cotton";
            else if (item instanceof ShirtSilkItem) material = "silk";
            else return null;
            type = UpperwearModelRenderer.Type.SHIRT;
            texKey = i.getFlag(s) ? "shirt_open" : "shirt";
            return build(s, type, texKey, material,
                    i.getItemMainColor(s, 1), i.getItemSecondaryColor(s, 1), i.getItemMainColor(s, 2), i.getItemSecondaryColor(s, 2),
                    i.getItemDyeType(s, 1), i.getItemDyeType(s, 2), i.getItemLightValue(s, 1), i.getItemLightValue(s, 2), i.getStensilType(s));
        } else if (item instanceof PulloverInterface i) {
            if (item instanceof LongSleeveCottonItem) material = "cotton";
            else if (item instanceof SweaterWoolItem) material = "wool";
            else return null;
            type = UpperwearModelRenderer.Type.PULLOVER;
            return build(s, type, type.getSerializedName(), material,
                    i.getItemMainColor(s, 1), i.getItemSecondaryColor(s, 1), i.getItemMainColor(s, 2), i.getItemSecondaryColor(s, 2),
                    i.getItemDyeType(s, 1), i.getItemDyeType(s, 2), i.getItemLightValue(s, 1), i.getItemLightValue(s, 2), i.getStensilType(s));
        } else if (item instanceof TopsInterface i) {
            if (item instanceof TShirtItem) material = "cotton";
            else if (item instanceof TankTopItem) material = "silk";
            else if (item instanceof WoolVestItem) material = "wool";
            else return null;
            type = UpperwearModelRenderer.Type.TOPS;
            return build(s, type, type.getSerializedName(), material,
                    i.getItemMainColor(s, 1), i.getItemSecondaryColor(s, 1), i.getItemMainColor(s, 2), i.getItemSecondaryColor(s, 2),
                    i.getItemDyeType(s, 1), i.getItemDyeType(s, 2), i.getItemLightValue(s, 1), i.getItemLightValue(s, 2), i.getStensilType(s));
        } else if (item instanceof PonchoItem i) {
            type = UpperwearModelRenderer.Type.PONCHO;
            return build(s, type, type.getSerializedName(), "cotton",
                    i.getItemMainColor(s, 1), i.getItemSecondaryColor(s, 1), i.getItemMainColor(s, 2), i.getItemSecondaryColor(s, 2),
                    i.getItemDyeType(s, 1), i.getItemDyeType(s, 2), i.getItemLightValue(s, 1), i.getItemLightValue(s, 2), i.getStensilType(s));
        } else if (item instanceof CottonCropTopLongSleevedItem i) {
            type = UpperwearModelRenderer.Type.CROP_TOP_LONG_SLEEVED;
            texKey = i.getFlag(s) ? "crop_top_long_sleeved_sag" : "crop_top_long_sleeved";
            return build(s, type, texKey, "cotton",
                    i.getItemMainColor(s, 1), i.getItemSecondaryColor(s, 1), i.getItemMainColor(s, 2), i.getItemSecondaryColor(s, 2),
                    i.getItemDyeType(s, 1), i.getItemDyeType(s, 2), i.getItemLightValue(s, 1), i.getItemLightValue(s, 2), i.getStensilType(s));
        } else if (item instanceof HoodieInterface i) {
            if (item instanceof CottonHoodieItem) material = "cotton";
            else if (item instanceof WoolHoodieItem) material = "wool";
            else return null;
            type = UpperwearModelRenderer.Type.HOODIE;
            texKey = i.getFlag(s) ? "hoodie_sag" : "hoodie";
            return build(s, type, texKey, material,
                    i.getItemMainColor(s, 1), i.getItemSecondaryColor(s, 1), i.getItemMainColor(s, 2), i.getItemSecondaryColor(s, 2),
                    i.getItemDyeType(s, 1), i.getItemDyeType(s, 2), i.getItemLightValue(s, 1), i.getItemLightValue(s, 2), i.getStensilType(s));
        }
        return null;
    }

    private static UpperwearRenderInfo build(ItemStack s, UpperwearModelRenderer.Type type, String texKey, String material,
                                             int c1, int s1, int c2, int s2, String d1, String d2, int l1, int l2, String stencil) {
        ItemTexture tex = TextureRegistry.find(texKey, stencil, material);
        if (tex == null) return null;
        return new UpperwearRenderInfo(type, c1, s1, c2, s2, d1, d2, l1, l2, tex);
    }
}
