package com.greatorator.tolkienmobs.block.custom;

import com.greatorator.tolkienmobs.block.custom.entity.SignPostArmBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Two boards on one post in the one direction, for a place that sends a traveller to two destinations down the
 * same road. They are drawn as one board above another, each with its own arrow and its own lettering, and each
 * with a destination of its own in the block entity.
 * <p>
 * A cell holds one block, so a post that needs two boards in the same direction needs one block that draws both:
 * this is that block. Together they are eight pixels, which leaves two places they can sit in a cell, the lower
 * half or the upper, so this block says which with an {@code upper} of its own rather than with the single board's
 * four step {@code level}. That step cannot be inherited here: its steps are four pixels apart and this block is
 * eight pixels high, so step 1 would hang the pair from four pixels to twelve - up into the middle of the cell -
 * and step 3 from twelve to twenty, out through the cell's ceiling altogether. Neither is a height a pair can be
 * in, which is why no model was drawn for either, and a height an arm cannot be placed in is a height its state
 * should not offer.
 */
public class SignPostDoubleArmBlock extends SignPostArmBlock {
    /** Whether the pair hangs in the top half of the cell, boards at 8-12 and 12-16, flush under a cap. */
    public static final BooleanProperty UPPER = BooleanProperty.create("upper");
    /** The lower half of the cell, in the single board's four pixel steps: the pair's underside on the floor. */
    public static final int LOWER_STEP = 0;
    /** The upper half in the same steps: the pair's underside at eight pixels, where the single board's step 2 is. */
    public static final int UPPER_STEP = 2;

    public SignPostDoubleArmBlock(Properties properties) {
        super(properties);
    }

    /** A facing and which half of the cell the pair takes, and nothing else: it has two heights, not four. */
    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING).add(UPPER);
    }

    @Override
    protected BlockState initialState() {
        return this.stateDefinition.any().setValue(FACING, Direction.SOUTH).setValue(UPPER, false);
    }

    @Override
    public int step(BlockState state) {
        return state.getValue(UPPER) ? UPPER_STEP : LOWER_STEP;
    }

    /** Both boards as the models draw them: two four pixel arms, one above the other, sharing the same reach. */
    public static VoxelShape shape(Direction facing, boolean upper) {
        double low = upper ? 8.0D : 0.0D;
        double high = low + 8.0D;
        return switch (facing) {
            case NORTH -> Block.box(7.0D, low, 3.5D, 8.0D, high, 24.0D);
            case EAST -> Block.box(-8.0D, low, 7.0D, 12.5D, high, 8.0D);
            case WEST -> Block.box(3.5D, low, 7.0D, 24.0D, high, 8.0D);
            default -> Block.box(7.0D, low, -8.0D, 8.0D, high, 12.5D);
        };
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shape(state.getValue(FACING), state.getValue(UPPER));
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = facingFromPost(context.getLevel(), context.getClickedPos());
        if (facing == null) return null;

        // Eight pixels of board fit the cell twice over, so the height clicked only decides which half it takes.
        double height = context.getClickLocation().y - context.getClickedPos().getY();
        return this.defaultBlockState()
                .setValue(FACING, facing)
                .setValue(UPPER, height >= 0.5D);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (!(level.getBlockEntity(pos) instanceof SignPostArmBlockEntity arm)) return InteractionResult.PASS;

        // A plain click steps the lower board on, a crouching one the upper, so the two can be set one at a time.
        arm.stepDestination(player.isShiftKeyDown() ? 1 : 0, 1);
        return InteractionResult.SUCCESS;
    }
}
