package com.fxd927.lanthanist.client.renderer;

import com.fxd927.lanthanist.block.blockentity.BasicMachineCasingBlockEntity;
import com.fxd927.lanthanist.panel.PanelType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.Level;

public class BasicMachineCasingRenderer implements BlockEntityRenderer<BasicMachineCasingBlockEntity> {
    private static final float MIN = 2.0F / 16.0F;
    private static final float MAX = 14.0F / 16.0F;
    private static final float HALF_SIZE = 6.0F / 16.0F;
    private static final int VIEW_DISTANCE = 128;

    public BasicMachineCasingRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(BasicMachineCasingBlockEntity casing, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        Level level = casing.getLevel();
        if (level == null) return;

        VertexConsumer consumer = bufferSource.getBuffer(RenderType.cutout());
        for (Direction direction : Direction.values()) {
            PanelType type = casing.getPanelType(direction);
            if (type == null) continue;
            TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(type.getTexture(casing.isActive()));
            boolean glowing = casing.isActive() && type.isProperty();
            int light = glowing ? LightTexture.FULL_BRIGHT : LevelRenderer.getLightColor(level, casing.getBlockPos().relative(direction));
            float shade = glowing ? 1.0F : level.getShade(direction, true);
            renderPanel(consumer, poseStack.last(), sprite, shade, direction, light, packedOverlay);
        }
    }

    private static void renderPanel(VertexConsumer consumer, PoseStack.Pose pose, TextureAtlasSprite sprite, float shade, Direction side, int light, int overlay) {
        Direction up = side.getAxis() == Direction.Axis.Y ? Direction.NORTH : Direction.UP;
        float rightX = up.getStepY() * side.getStepZ() - up.getStepZ() * side.getStepY();
        float rightY = up.getStepZ() * side.getStepX() - up.getStepX() * side.getStepZ();
        float rightZ = up.getStepX() * side.getStepY() - up.getStepY() * side.getStepX();

        for (int corner = 0; corner < 4; corner++) {
            boolean isRight = corner >= 2;
            boolean isTop = corner == 0 || corner == 3;
            float r = isRight ? HALF_SIZE : -HALF_SIZE;
            float u = isTop ? HALF_SIZE : -HALF_SIZE;
            consumer.addVertex(pose,
                            0.5F + side.getStepX() * 0.5F + rightX * r + up.getStepX() * u,
                            0.5F + side.getStepY() * 0.5F + rightY * r + up.getStepY() * u,
                            0.5F + side.getStepZ() * 0.5F + rightZ * r + up.getStepZ() * u)
                    .setColor(shade, shade, shade, 1.0F)
                    .setUv(sprite.getU(isRight ? MAX : MIN), sprite.getV(isTop ? MIN : MAX))
                    .setOverlay(overlay)
                    .setLight(light)
                    .setNormal(pose, side.getStepX(), side.getStepY(), side.getStepZ());
        }
    }

    @Override
    public int getViewDistance() {
        return VIEW_DISTANCE;
    }
}
