package com.nezevisual;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

/** Draws the selected cosmetics on the local player. */
public class CosmeticsRenderer extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
    private static final float S = 1f / 3f;

    private final ModelPart shoeNormal = CosmeticModels.shoe(false);
    private final ModelPart shoeChunky = CosmeticModels.shoe(true);
    private final ModelPart cap = CosmeticModels.cap();
    private final ModelPart glasses = CosmeticModels.glasses();
    private final ModelPart balaclava = CosmeticModels.balaclava();
    private final ModelPart wings = CosmeticModels.wings();
    private final ModelPart cape = CosmeticModels.cape();

    private final FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> ctx;

    public CosmeticsRenderer(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context) {
        super(context);
        this.ctx = context;
    }

    private static Identifier tex(String path) {
        return Identifier.of("nezevisual", "textures/cosmetics/" + path + ".png");
    }

    private static boolean isLocal(PlayerEntityRenderState state) {
        ClientPlayerEntity p = MinecraftClient.getInstance().player;
        return p != null && p.getSkinTextures().equals(state.skinTextures);
    }

    private static void draw(ModelPart part, VertexConsumerProvider vcp, Identifier id, MatrixStack m, int light) {
        VertexConsumer vc = vcp.getBuffer(RenderLayer.getEntityCutoutNoCull(id));
        part.render(m, vc, light, OverlayTexture.DEFAULT_UV);
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider vcp, int light,
                       PlayerEntityRenderState state, float limbAngle, float limbDistance) {
        Config c = NezeVisualClient.CONFIG;
        if (c == null || !isLocal(state)) return;
        PlayerEntityModel model = ctx.getModel();

        // ---- shoes
        if (c.shoes > 0) {
            ModelPart shoe = (c.shoes == 2 || c.shoes == 4) ? shoeChunky : shoeNormal;
            Identifier id = tex("shoe_" + c.shoes);
            for (ModelPart leg : new ModelPart[]{model.leftLeg, model.rightLeg}) {
                matrices.push();
                leg.rotate(matrices);
                matrices.scale(S, S, S);
                draw(shoe, vcp, id, matrices, light);
                matrices.pop();
            }
        }

        // ---- head items
        if (c.balaclava > 0 || c.cap > 0 || c.glasses > 0) {
            matrices.push();
            model.head.rotate(matrices);
            matrices.scale(S, S, S);
            if (c.balaclava > 0) draw(balaclava, vcp, tex("balaclava"), matrices, light);
            if (c.cap > 0) draw(cap, vcp, tex("cap"), matrices, light);
            if (c.glasses > 0) draw(glasses, vcp, tex("glasses"), matrices, light);
            matrices.pop();
        }

        // ---- wings
        if (c.wings > 0) {
            matrices.push();
            model.body.rotate(matrices);
            float t = state.age * 0.12f;
            float flap = (float) Math.sin(t) * 0.18f + limbDistance * 0.2f;
            wings.getChild("wing_l").yaw = -(0.35f + flap);
            wings.getChild("wing_r").yaw = (0.35f + flap);
            draw(wings, vcp, tex("wings_" + c.wings), matrices, light);
            matrices.pop();
        }

        // ---- cape
        if (c.cape > 0) {
            matrices.push();
            model.body.rotate(matrices);
            matrices.translate(0f, 0f, 0.125f);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(6f + limbDistance * 40f));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180f));
            draw(cape, vcp, tex("cape/cape_" + c.cape), matrices, light);
            matrices.pop();
        }
    }
}
