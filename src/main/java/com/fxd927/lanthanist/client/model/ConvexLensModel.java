package com.fxd927.lanthanist.client.model;

import com.fxd927.lanthanist.block.ConvexLensBlock;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.pipeline.QuadBakingVertexConsumer;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ConvexLensModel extends BakedModelWrapper<BakedModel> {
    private static final int RIM_WIDTH = 2;
    private static final int RIM_HALF_HEIGHT = 2;
    private static final float BRIGHT = 0.5F;
    private static final float SHADED = 1.5F;
    private static final float TRANSLUCENT_SHADED = 2.5F;
    private static final float[] SURFACES = {3.5F, 4.5F, 5.5F};
    private static final float[] DISC_SIZES = {1.0F, 0.86F, 0.52F, 0.0F};

    private final Map<BlockState, List<BakedQuad>> pieces = new ConcurrentHashMap<>();

    public ConvexLensModel(BakedModel single) {
        super(single);
    }

    public static void register(Map<ModelResourceLocation, BakedModel> models, Block lens) {
        for (BlockState state : lens.getStateDefinition().getPossibleStates()) {
            if (ConvexLensBlock.isInArray(state)) models.computeIfPresent(BlockModelShaper.stateToModelLocation(state), (location, model) -> new ConvexLensModel(model));
        }
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random, ModelData data, @Nullable RenderType renderType) {
        if (state == null) return super.getQuads(null, side, random, data, renderType);
        return side == null ? pieces.computeIfAbsent(state, this::createPiece) : List.of();
    }

    private List<BakedQuad> createPiece(BlockState state) {
        int radius = state.getValue(ConvexLensBlock.RADIUS);
        Painter painter = new Painter(getParticleIcon(ModelData.EMPTY), ConvexLensBlock.getOffsetX(state) * 16 - 8, ConvexLensBlock.getOffsetZ(state) * 16 - 8);
        paintRim(painter, radius);
        paintGlass(painter, radius);
        return List.copyOf(painter.quads);
    }

    private static void paintRim(Painter painter, int radius) {
        float outer = 16 * radius + 8;
        float inner = outer - RIM_WIDTH;
        painter.box(-outer, -RIM_HALF_HEIGHT, -outer, outer, RIM_HALF_HEIGHT, -inner);
        painter.box(-outer, -RIM_HALF_HEIGHT, inner, outer, RIM_HALF_HEIGHT, outer);
        painter.box(-outer, -RIM_HALF_HEIGHT, -inner, -inner, RIM_HALF_HEIGHT, inner);
        painter.box(inner, -RIM_HALF_HEIGHT, -inner, outer, RIM_HALF_HEIGHT, inner);
    }

    private static void paintGlass(Painter painter, int radius) {
        LensShape shape = LensShape.of(radius);
        for (int layer = 0; layer < SURFACES.length; layer++) {
            for (int row = -shape.rows(); row < shape.rows(); row++) paintRow(painter, shape, layer, row);
        }
        paintGlint(painter, shape);
    }

    private static void paintRow(Painter painter, LensShape shape, int layer, int row) {
        int width = shape.halfWidth(layer, row);
        if (width == 0) return;
        float north = Math.max(row * shape.step(), -shape.edge());
        float south = Math.min(row * shape.step() + shape.step(), shape.edge());
        for (int half = -1; half <= 1; half += 2) {
            float base = half * shape.height(layer - 1);
            float surface = half * shape.height(layer);
            float bottom = Math.min(base, surface);
            float top = Math.max(base, surface);
            paintStrip(painter, half < 0 ? Direction.DOWN : Direction.UP, width, shape.halfWidth(layer + 1, row), bottom, top, north, south, SURFACES[layer]);
            if (layer == 0) continue;
            painter.face(Direction.WEST, -width, bottom, north, width, top, south, TRANSLUCENT_SHADED);
            painter.face(Direction.EAST, -width, bottom, north, width, top, south, TRANSLUCENT_SHADED);
            paintStrip(painter, Direction.NORTH, width, shape.halfWidth(layer, row - 1), bottom, top, north, south, TRANSLUCENT_SHADED);
            paintStrip(painter, Direction.SOUTH, width, shape.halfWidth(layer, row + 1), bottom, top, north, south, TRANSLUCENT_SHADED);
        }
    }

    private static void paintStrip(Painter painter, Direction side, float width, float covered, float bottom, float top, float north, float south, float color) {
        if (covered >= width) return;
        if (covered == 0) {
            painter.face(side, -width, bottom, north, width, top, south, color);
            return;
        }
        painter.face(side, -width, bottom, north, -covered, top, south, color);
        painter.face(side, covered, bottom, north, width, top, south, color);
    }

    private static void paintGlint(Painter painter, LensShape shape) {
        int step = shape.step();
        int length = Math.round(shape.edge() * 0.32F / step);
        float height = shape.height(SURFACES.length - 1) + 0.05F;
        for (int i = 0; i < length; i++) {
            float x = (i - length) * step;
            float z = -(i + 1) * step;
            painter.face(Direction.UP, x, 0, z, x + step, height, z + step, BRIGHT);
            if (i * 2 < length) painter.face(Direction.UP, -z, 0, -x - step, -z + step, height, -x, BRIGHT);
        }
    }

    private record LensShape(int edge, int step, int bulge) {
        private static LensShape of(int radius) {
            return new LensShape(16 * radius + 8 - RIM_WIDTH, radius <= 2 ? 2 : 4, 2 + radius / 2);
        }

        private int rows() {
            return Mth.positiveCeilDiv(edge, step);
        }

        private int height(int layer) {
            return 1 + layer * bulge;
        }

        private int halfWidth(int layer, int row) {
            if (layer == 0) return edge;
            float disc = edge * DISC_SIZES[layer];
            float z = (row + 0.5F) * step;
            return Math.abs(z) >= disc ? 0 : Math.round((float) Math.sqrt(disc * disc - z * z) / step) * step;
        }
    }

    private static final class Painter {
        private final List<BakedQuad> quads = new ArrayList<>();
        private final TextureAtlasSprite sprite;
        private final float west;
        private final float north;

        private Painter(TextureAtlasSprite sprite, float west, float north) {
            this.sprite = sprite;
            this.west = west;
            this.north = north;
        }

        private void box(float x0, float y0, float z0, float x1, float y1, float z1) {
            for (Direction side : Direction.values()) face(side, x0, y0, z0, x1, y1, z1, side == Direction.UP ? BRIGHT : SHADED);
        }

        private void face(Direction side, float x0, float y0, float z0, float x1, float y1, float z1, float color) {
            float minX = Mth.clamp(x0 - west, 0, 16);
            float minZ = Mth.clamp(z0 - north, 0, 16);
            float maxX = Mth.clamp(x1 - west, 0, 16);
            float maxZ = Mth.clamp(z1 - north, 0, 16);
            if (minX >= maxX || minZ >= maxZ) return;
            float minY = y0 + 8;
            float maxY = y1 + 8;
            switch (side) {
                case UP -> quad(side, color, minX, maxY, minZ, minX, maxY, maxZ, maxX, maxY, maxZ, maxX, maxY, minZ);
                case DOWN -> quad(side, color, minX, minY, maxZ, minX, minY, minZ, maxX, minY, minZ, maxX, minY, maxZ);
                case NORTH -> {
                    if (minZ == z0 - north) quad(side, color, maxX, maxY, minZ, maxX, minY, minZ, minX, minY, minZ, minX, maxY, minZ);
                }
                case SOUTH -> {
                    if (maxZ == z1 - north) quad(side, color, minX, maxY, maxZ, minX, minY, maxZ, maxX, minY, maxZ, maxX, maxY, maxZ);
                }
                case WEST -> {
                    if (minX == x0 - west) quad(side, color, minX, maxY, minZ, minX, minY, minZ, minX, minY, maxZ, minX, maxY, maxZ);
                }
                case EAST -> {
                    if (maxX == x1 - west) quad(side, color, maxX, maxY, maxZ, maxX, minY, maxZ, maxX, minY, minZ, maxX, maxY, minZ);
                }
            }
        }

        private void quad(Direction side, float color, float... corners) {
            QuadBakingVertexConsumer consumer = new QuadBakingVertexConsumer();
            consumer.setSprite(sprite);
            consumer.setDirection(side);
            consumer.setShade(true);
            for (int i = 0; i < corners.length; i += 3) {
                consumer.addVertex(corners[i] / 16.0F, corners[i + 1] / 16.0F, corners[i + 2] / 16.0F)
                        .setColor(255, 255, 255, 255)
                        .setUv(sprite.getU(color / 16.0F), sprite.getV(BRIGHT / 16.0F))
                        .setNormal(side.getStepX(), side.getStepY(), side.getStepZ());
            }
            quads.add(consumer.bakeQuad());
        }
    }
}
