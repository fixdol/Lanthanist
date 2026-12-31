package com.fxd927.lanthanist.block;

import com.fxd927.lanthanist.light.LensArray;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.HashMap;
import java.util.Map;

public class ConvexLensBlock extends Block {
    public static final IntegerProperty RADIUS = IntegerProperty.create("radius", 0, LensArray.MAX_RADIUS);
    public static final IntegerProperty X = IntegerProperty.create("x", 0, LensArray.MAX_RADIUS * 2);
    public static final IntegerProperty Z = IntegerProperty.create("z", 0, LensArray.MAX_RADIUS * 2);

    private static final int UPDATE_RANGE = LensArray.MAX_RADIUS * 2 + 1;
    private static final VoxelShape ARRAY_SHAPE = Block.box(0, 4, 0, 16, 12, 16);
    private static final VoxelShape SHAPE = Shapes.or(Block.box(0, 6, 0, 16, 10, 16), Block.box(4, 4, 4, 12, 12, 12));

    public ConvexLensBlock(Properties properties) {
        super(properties);
        registerDefaultState(withPosition(stateDefinition.any(), 0, 0, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(RADIUS, X, Z);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (!oldState.is(this)) level.scheduleTick(pos, this, 1);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        updateArrays(level, pos);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!newState.is(this)) updateArrays(level, pos);
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        LensArray array = stack.is(asItem()) ? LensArray.find(level, pos) : null;
        if (array == null) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!array.canGrow(level)) {
            String message = array.isLargest() ? "message.lanthanist.lens.largest" : "message.lanthanist.lens.no_space";
            if (!level.isClientSide) player.displayClientMessage(Component.translatable(message), true);
            return ItemInteractionResult.CONSUME;
        }
        BlockPos next = array.getMissing().findFirst().orElseThrow();
        InteractionResult result = stack.useOn(new UseOnContext(player, hand, new BlockHitResult(Vec3.atCenterOf(next), Direction.UP, next, false)));
        return result.consumesAction() ? ItemInteractionResult.sidedSuccess(level.isClientSide) : ItemInteractionResult.CONSUME;
    }

    private static void updateArrays(Level level, BlockPos changed) {
        Map<BlockPos, LensArray> arrays = new HashMap<>();
        for (BlockPos center : square(changed, UPDATE_RANGE + LensArray.MAX_RADIUS)) {
            LensArray array = LensArray.centeredAt(level, center.immutable());
            if (array == null || array.radius() == 0) continue;
            for (BlockPos lens : square(array.center(), array.radius())) arrays.put(lens.immutable(), array);
        }
        for (BlockPos lens : square(changed, UPDATE_RANGE)) {
            if (!LensArray.isLens(level, lens)) continue;
            LensArray array = arrays.get(lens);
            BlockState state = level.getBlockState(lens);
            BlockState updated = array == null ? withPosition(state, 0, 0, 0)
                    : withPosition(state, array.radius(), lens.getX() - array.center().getX(), lens.getZ() - array.center().getZ());
            if (updated != state) level.setBlock(lens.immutable(), updated, Block.UPDATE_CLIENTS);
        }
    }

    private static Iterable<BlockPos> square(BlockPos center, int radius) {
        return BlockPos.betweenClosed(center.offset(-radius, 0, -radius), center.offset(radius, 0, radius));
    }

    private static BlockState withPosition(BlockState state, int radius, int offsetX, int offsetZ) {
        return state.setValue(RADIUS, radius).setValue(X, offsetX + LensArray.MAX_RADIUS).setValue(Z, offsetZ + LensArray.MAX_RADIUS);
    }

    public static boolean isInArray(BlockState state) {
        return state.getValue(RADIUS) > 0;
    }

    public static int getOffsetX(BlockState state) {
        return state.getValue(X) - LensArray.MAX_RADIUS;
    }

    public static int getOffsetZ(BlockState state) {
        return state.getValue(Z) - LensArray.MAX_RADIUS;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return isInArray(state) ? ARRAY_SHAPE : SHAPE;
    }

    @Override
    protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return 1.0F;
    }
}
