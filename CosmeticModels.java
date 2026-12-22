package com.nezevisual;

import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;

/** Model builders. Shoes, cap, glasses and balaclava are built in 3x units (scaled by 1/3 when rendered). */
public final class CosmeticModels {
    private CosmeticModels() {}

    public static ModelPart shoe(boolean chunky) {
        int solH = chunky ? 6 : 3;
        float solTop = 36 - solH;
        ModelData md = new ModelData();
        ModelPartData root = md.getRoot();
        root.addChild("sole", ModelPartBuilder.create().uv(0, 0).cuboid(-9f, solTop, -15f, 18f, solH, 24f), ModelTransform.NONE);
        root.addChild("upper", ModelPartBuilder.create().uv(0, 32).cuboid(-7.5f, solTop - 9f, -13.5f, 15f, 9f, 21f), ModelTransform.NONE);
        root.addChild("collar", ModelPartBuilder.create().uv(90, 0).cuboid(-7.5f, solTop - 14f, -7.5f, 15f, 6f, 15f), ModelTransform.NONE);
        return TexturedModelData.of(md, 160, 64).createModel();
    }

    public static ModelPart cap() {
        ModelData md = new ModelData();
        ModelPartData root = md.getRoot();
        root.addChild("crown", ModelPartBuilder.create().uv(0, 0).cuboid(-12f, -24f, -12f, 24f, 9f, 24f, new Dilation(3.0f)), ModelTransform.NONE);
        root.addChild("brim", ModelPartBuilder.create().uv(0, 34).cuboid(-12f, 0f, -12f, 24f, 3f, 12f),
                ModelTransform.of(0f, -14.5f, -15f, 0.12f, 0f, 0f));
        return TexturedModelData.of(md, 128, 64).createModel();
    }

    public static ModelPart glasses() {
        ModelData md = new ModelData();
        ModelPartData root = md.getRoot();
        root.addChild("lens", ModelPartBuilder.create().uv(0, 0).cuboid(-13.5f, -14.5f, -15.5f, 27f, 6f, 2f), ModelTransform.NONE);
        root.addChild("temple_l", ModelPartBuilder.create().uv(0, 10).cuboid(13.0f, -13f, -14f, 2f, 2f, 26f), ModelTransform.NONE);
        root.addChild("temple_r", ModelPartBuilder.create().uv(0, 10).cuboid(-15.0f, -13f, -14f, 2f, 2f, 26f), ModelTransform.NONE);
        return TexturedModelData.of(md, 64, 64).createModel();
    }

    public static ModelPart balaclava() {
        ModelData md = new ModelData();
        ModelPartData root = md.getRoot();
        root.addChild("mask", ModelPartBuilder.create().uv(0, 0).cuboid(-12f, -24f, -12f, 24f, 24f, 24f, new Dilation(1.8f)), ModelTransform.NONE);
        return TexturedModelData.of(md, 128, 64).createModel();
    }

    /** Two wings (wing_l / wing_r), each with 6 feathers fanned out. Units: 1/16 block. */
    public static ModelPart wings() {
        ModelData md = new ModelData();
        ModelPartData root = md.getRoot();
        float[] len = {22f, 20f, 18f, 16f, 14f, 12f};
        for (int s = -1; s <= 1; s += 2) {
            ModelPartData wing = root.addChild(s > 0 ? "wing_l" : "wing_r", ModelPartBuilder.create(),
                    ModelTransform.pivot(s * 2.5f, 3.0f, 2.6f));
            for (int i = 0; i < len.length; i++) {
                float roll = s * (0.25f + i * 0.28f);
                wing.addChild("f" + i, ModelPartBuilder.create().uv(0, 0).cuboid(-1.5f, -len[i], 0f, 3f, len[i], 1f),
                        ModelTransform.of(0f, 0f, 0.02f * i, 0f, 0f, roll));
            }
        }
        return TexturedModelData.of(md, 32, 32).createModel();
    }

    public static ModelPart cape() {
        ModelData md = new ModelData();
        ModelPartData root = md.getRoot();
        root.addChild("cape", ModelPartBuilder.create().uv(0, 0).cuboid(-5f, 0f, -1f, 10f, 16f, 1f), ModelTransform.NONE);
        return TexturedModelData.of(md, 64, 32).createModel();
    }
}
