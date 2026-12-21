package com.greatorator.tolkienmobs.block.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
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
import java.util.Locale;

/**
 * A Dwarven lamp: a cluster of crystals in a wide dark bowl on a carved stone pedestal.
 * A lit brazier glows; a right click turns the glow off and on. It holds water like a lantern.
 * It stands on a solid floor and breaks off when that floor is removed.
 * The crystals come in blue, orange and purple; orange, purple and blue dye change the colour of a placed brazier.
 */
public class CrystalBrazierBlock extends Block implements SimpleWaterloggedBlock {
    public static final MapCodec<CrystalBrazierBlock> CODEC = simpleCodec(CrystalBrazierBlock::new);
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final EnumProperty<CrystalColor> COLOR = EnumProperty.create("color", CrystalColor.class);
    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(4.5, 0, 4.5, 11.5, 1.5, 11.5),
            Block.box(5.5, 1.5, 5.5, 10.5, 3.5, 10.5),
            Block.box(6.5, 3.5, 6.5, 9.5, 6.5, 9.5),
            Block.box(3.5, 6.5, 3.5, 12.5, 7.5, 12.5),
            Block.box(1.5, 7.5, 1.5, 14.5, 9, 14.5),
            Block.box(5, 9, 5, 11, 15, 11)
    );

    public CrystalBrazierBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(LIT, Boolean.valueOf(true)).setValue(WATERLOGGED, Boolean.valueOf(false)).setValue(COLOR, CrystalColor.BLUE));
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide()) {
            level.setBlockAndUpdate(pos, state.setValue(LIT, Boolean.valueOf(!state.getValue(LIT))));
        }
        return InteractionResult.SUCCESS;
    }

    /**
     * A right click with orange, purple or blue dye recolours the crystals. The dye is used up
     * unless the player is in creative mode. Any other item falls through to the ordinary use.
     */
    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hitResult) {
        DyeColor dye = DyeColor.getColor(stack);
        if (dye != null) {
            CrystalColor color = CrystalColor.of(dye);
            if (color != null) {
                if (!level.isClientSide()) {
                    level.setBlockAndUpdate(pos, state.setValue(COLOR, color));
                    if (!player.isCreative()) {
                        stack.shrink(1);
                    }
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
        return Block.canSupportCenter(level, pos.below(), Direction.UP);
    }

    @Override
    protected BlockState updateShape(
            BlockState state, LevelReader reader, ScheduledTickAccess ticks, BlockPos pos,
            Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        if (state.getValue(WATERLOGGED)) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(reader));
        }

        return direction == Direction.DOWN && !state.canSurvive(reader, pos)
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

    /** The crystal colours a brazier can take. Blue is the crafted one. */
    public enum CrystalColor implements StringRepresentable {
        BLUE,
        ORANGE,
        PURPLE;

        @Override
        public String getSerializedName() {
            return this.name().toLowerCase(Locale.ROOT);
        }

        /** The colour a dye gives the crystals, or null for a dye they do not take. */
        @Nullable
        public static CrystalColor of(DyeColor dye) {
            return switch (dye) {
                case BLUE -> BLUE;
                case ORANGE -> ORANGE;
                case PURPLE -> PURPLE;
                default -> null;
            };
        }
    }
}
