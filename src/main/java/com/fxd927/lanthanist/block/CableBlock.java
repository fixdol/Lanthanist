package com.fxd927.lanthanist.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

public abstract class CableBlock extends Block implements EntityBlock {
    private static final BooleanProperty[] CONNECTIONS = {
            BlockStateProperties.DOWN, BlockStateProperties.UP, BlockStateProperties.NORTH,
            BlockStateProperties.SOUTH, BlockStateProperties.WEST, BlockStateProperties.EAST
    };
    private static final VoxelShape[] SHAPES = makeShapes();

    public CableBlock(Properties properties) {
        super(properties);
        BlockState state = this.stateDefinition.any();
        for (BooleanProperty property : CONNECTIONS) {
            state = state.setValue(property, false);
        }
        this.registerDefaultState(state);
    }

    public static BooleanProperty getProperty(Direction direction) {
        return CONNECTIONS[direction.get3DDataValue()];
    }

    public abstract boolean canConnectTo(LevelAccessor level, BlockPos pos, Direction direction);

    @Override
    protected abstract @NotNull MapCodec<? extends CableBlock> codec();

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CONNECTIONS);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = this.defaultBlockState();
        for (Direction direction : Direction.values()) {
            state = state.setValue(getProperty(direction),
                    canConnectTo(context.getLevel(), context.getClickedPos().relative(direction), direction));
        }
        return state;
    }

    @Override
    protected @NotNull BlockState updateShape(@NotNull BlockState state, @NotNull Direction direction, @NotNull BlockState neighborState, @NotNull LevelAccessor level, @NotNull BlockPos pos, @NotNull BlockPos neighborPos) {
        return state.setValue(getProperty(direction), canConnectTo(level, neighborPos, direction));
    }

    @Override
    protected void neighborChanged(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull Block neighborBlock, @NotNull BlockPos neighborPos, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston);
        if (level.isClientSide) return;
        for (Direction direction : Direction.values()) {
            if (!pos.relative(direction).equals(neighborPos)) continue;
            BlockState updated = state.setValue(getProperty(direction), canConnectTo(level, neighborPos, direction));
            if (updated != state) level.setBlock(pos, updated, Block.UPDATE_CLIENTS);
            return;
        }
    }

    @Override
    protected @NotNull VoxelShape getShape(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull CollisionContext context) {
        int index = 0;
        for (int i = 0; i < CONNECTIONS.length; i++) {
            if (state.getValue(CONNECTIONS[i])) index |= 1 << i;
        }
        return SHAPES[index];
    }

    private static VoxelShape[] makeShapes() {
        VoxelShape core = Block.box(5, 5, 5, 11, 11, 11);
        VoxelShape[] arms = {
                Block.box(5, 0, 5, 11, 5, 11),
                Block.box(5, 11, 5, 11, 16, 11),
                Block.box(5, 5, 0, 11, 11, 5),
                Block.box(5, 5, 11, 11, 11, 16),
                Block.box(0, 5, 5, 5, 11, 11),
                Block.box(11, 5, 5, 16, 11, 11)
        };
        VoxelShape[] shapes = new VoxelShape[1 << arms.length];
        for (int index = 0; index < shapes.length; index++) {
            VoxelShape shape = core;
            for (int i = 0; i < arms.length; i++) {
                if ((index & 1 << i) != 0) shape = Shapes.or(shape, arms[i]);
            }
            shapes[index] = shape;
        }
        return shapes;
    }
}
