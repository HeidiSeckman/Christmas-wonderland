package christmaswonderland;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.VillagerEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.util.Identifier;

public class ChristmasWonderlandClient implements ClientModInitializer {
    private static final Identifier MRS_CLAUS_TEX = Identifier.of("christmaswonderland", "textures/entity/mrs_claus.png");

    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(EntityType.VILLAGER, ctx -> {
            VillagerEntityRenderer defaultRenderer = new VillagerEntityRenderer(ctx);
            BipedEntityRenderer<VillagerEntity, PlayerEntityModel<VillagerEntity>> mrsRenderer =
                    new BipedEntityRenderer<>(ctx, new PlayerEntityModel<>(ctx.getPart(EntityModelLayers.PLAYER_SLIM), true), 0.5f) {
                        @Override
                        public Identifier getTexture(VillagerEntity entity) {
                            return MRS_CLAUS_TEX;
                        }
                    };
            return new VillagerEntityRenderer(ctx) {
                @Override
                public void render(VillagerEntity entity, float yaw, float tickDelta, MatrixStack matrices,
                                   VertexConsumerProvider vertexConsumers, int light) {
                    if (entity.hasCustomName() && entity.getCustomName().getString().contains("Mrs. Claus")) {
                        mrsRenderer.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
                    } else {
                        defaultRenderer.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
                    }
                }
            };
        });
    }
}
