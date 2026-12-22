package com.greatorator.tolkienmobs.block.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;

/**
 * A Dwarven ceiling lamp: a cluster of crystals hanging below a carved stone boss fixed to the ceiling.
 * A lit cluster glows (light 15); a right click turns the glow off and on. It holds water like a lantern.
 * It hangs from a solid ceiling and breaks off when that ceiling block is removed.
 * The crystals come in blue, orange and purple; orange, purple and blue dye change the colour of a placed cluster
 * in creative mode, the same as the crystal brazier.
 */
public class HangingCrystalClusterBlock extends Block implements SimpleWaterloggedBlock {
    public static final MapCodec<HangingCrystalClusterBlock> CODEC = simpleCodec(HangingCrystalClusterBlock::new);
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final EnumProperty<CrystalBrazierBlock.CrystalColor> COLOR = EnumProperty.create("color", CrystalBrazierBlock.CrystalColor.class);
    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(1.5, 13, 1.5, 14.5, 16, 14.5),
            Block.box(3.5, 11.5, 3.5, 12.5, 13, 12.5),
            Block.box(5, 1, 5, 11, 11.5, 11)
    );

    public HangingCrystalClusterBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(LIT, Boolean.valueOf(true)).setValue(WATERLOGGED, Boolean.valueOf(false)).setValue(COLOR, CrystalBrazierBlock.CrystalColor.BLUE));
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide()) {
            level.setBlockAndUpdate(pos, state.setValue(LIT, Boolean.valueOf(!state.getValue(LIT))));
        }
        return InteractionResult.SUCCESS;
    }

    /**
     * A right click with orange, purple or blue dye recolours the crystals. This works only for a
     * player in creative mode, and the dye is not used up. Any other item, or any other game mode,
     * falls through to the ordinary use.
     */
    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hitResult) {
        DyeColor dye = DyeColor.getColor(stack);
        if (dye != null && player.isCreative()) {
            CrystalBrazierBlock.CrystalColor color = CrystalBrazierBlock.CrystalColor.of(dye);
            if (color != null) {
                if (!level.isClientSide()) {
                    level.setBlockAndUpdate(pos, state.setValue(COLOR, color));
                }
                return InteractionResult.SUCCESS;
            }
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        FluidState fluidstate = context.getLevel().getFluidState(context.getClickedPos());
        BlockState blockstate = this.defaultBlockState().setValue(WATERLOGGED, Boolean.valueOf(fluidstate.getType() == Fluids.WATER));
        return blockstate.canSurvive(context.getLevel(), context.getClickedPos()) ? blockstate : null;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT, WATERLOGGED, COLOR);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return Block.canSupportCenter(level, pos.above(), Direction.DOWN);
    }

    @Override
    protected BlockState updateShape(
            BlockState state, LevelReader reader, ScheduledTickAccess ticks, BlockPos pos,
            Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        if (state.getValue(WATERLOGGED)) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(reader));
        }

        return direction == Direction.UP && !state.canSurvive(reader, pos)
                ? Blocks.AIR.defaultBlockState()
                : super.updateShape(state, reader, ticks, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
        return false;
    }
}
