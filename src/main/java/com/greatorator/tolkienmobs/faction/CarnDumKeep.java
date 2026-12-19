package com.greatorator.tolkienmobs.faction;

import com.greatorator.tolkienmobs.block.custom.CamoKeyStoneBlock;
import com.greatorator.tolkienmobs.block.custom.FancyLanternBlock;
import com.greatorator.tolkienmobs.block.custom.LockableDoubleTreasureChestBlock;
import com.greatorator.tolkienmobs.block.custom.entity.CamoKeyStoneBlockEntity;
import com.greatorator.tolkienmobs.block.custom.entity.LockableDoubleTreasureChestBlockEntity;
import com.greatorator.tolkienmobs.containers.KeyItemContainer;
import com.greatorator.tolkienmobs.init.TolkienBlocks;
import com.greatorator.tolkienmobs.init.TolkienDataComponents;
import com.greatorator.tolkienmobs.init.TolkienItems;
import com.greatorator.tolkienmobs.init.TolkienPotions;
import com.greatorator.tolkienmobs.item.custom.KeyItem;
import com.greatorator.tolkienmobs.util.GeneralUtility;
import com.greatorator.tolkienmobs.world.registration.TolkienDimensions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The treasure vault cut into Carn Dum's castle for the Warden of Carn Dum's fall.
 * <p>
 * The castle already stands in the split mountain, so the room is built into the open hall at
 * {@code 4303, 175, -8007} rather than added to the template: an old save and a new world both get the room the
 * first time a player comes near enough for the hall's chunks to be loaded. The hall's own morguliron door keeps
 * its lock; a camo keystone beside it is set to the code the Warden's key carries. That key is stocked with the
 * vault's potions, food, equipment and coins, and also opens the lockable double treasure chest inside the room.
 * <p>
 * The build is skipped when the castle's door is not standing, so the room never appears in raw ground before the
 * castle has been laid. Once the chest exists the walls are left alone, and only the lock codes are checked again.
 * Three layers of stone still stand between the room's east entry and the hall; they are cleared when the Warden
 * falls, and an old save whose player already carries his fall catches up on the next approach.
 */
public final class CarnDumKeep {
    /** The code shared by the Warden's key, the keystone beside the castle door and the vault chest. */
    public static final String KEY_CODE = "CarnDumKeep";
    /** Uses given to the key: one for the keystone and one for the chest, with spare uses left over. */
    private static final int KEY_USES = 5;

    private static final int MIN_X = 4299;
    private static final int MAX_X = 4307;
    private static final int MIN_Z = -8011;
    private static final int MAX_Z = -8003;
    private static final int FLOOR_Y = 170;
    private static final int WALL_BOTTOM_Y = 171;
    private static final int WALL_TOP_Y = 176;
    private static final int CEILING_Y = 177;
    private static final int DOORWAY_LOW_Z = -8008;
    private static final int DOORWAY_HIGH_Z = -8006;
    private static final int DOORWAY_TOP_Y = 173;
    /** The three stone layers between the room's east entry and the open hall. */
    private static final int DOORWAY_START_X = 4308;
    private static final int DOORWAY_END_X = 4310;

    private static final int CENTER_X = 4303;
    private static final int CENTER_Z = -8007;
    private static final BlockPos CHEST_POS = new BlockPos(4301, WALL_BOTTOM_Y, CENTER_Z);
    /** The castle's morguliron door in the hall's north side, at template x 54, y 19, z 54. */
    private static final BlockPos DOOR_POS = new BlockPos(4318, WALL_BOTTOM_Y, -7978);
    /** The hall block west of that door, at template x 53, y 19, z 54: the keystone replaces it. */
    private static final BlockPos KEYSTONE_POS = new BlockPos(4317, WALL_BOTTOM_Y, -7978);
    private static final BlockPos[] LANTERNS = {
            new BlockPos(4300, WALL_BOTTOM_Y, -8010),
            new BlockPos(4306, WALL_BOTTOM_Y, -8010),
            new BlockPos(4300, WALL_BOTTOM_Y, -8004),
            new BlockPos(4306, WALL_BOTTOM_Y, -8004)
    };
    /** How near the chamber a player must be for the vault to be built or checked. */
    private static final double REACH = 224.0D;

    private CarnDumKeep() {
    }

    /**
     * Builds the vault into the castle hall the first time a player comes near, and keeps its codes in step
     * afterwards. Safe to call every tick: a built vault costs one block-entity check.
     */
    public static void ensure(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel level)) return;
        if (!TolkienDimensions.ARDA.equals(level.dimension())) return;
        double dx = player.getX() - CENTER_X;
        double dz = player.getZ() - CENTER_Z;
        if (dx * dx + dz * dz > REACH * REACH) return;
        if (!level.hasChunkAt(new BlockPos(MIN_X, FLOOR_Y, MIN_Z))
                || !level.hasChunkAt(new BlockPos(MAX_X, FLOOR_Y, MAX_Z))
                || !level.hasChunkAt(KEYSTONE_POS)) return;
        if (!(level.getBlockEntity(CHEST_POS) instanceof LockableDoubleTreasureChestBlockEntity)) {
            // The castle is laid before its vault: wait for the wall the keystone stands in and the door it opens.
            if (!level.getBlockState(DOOR_POS).is(TolkienBlocks.DOOR_MORGULIRON.get())) return;
            buildRoom(level);
        }
        codeChest(level);
        codeKeystone(level);
        if (player.entityTags().contains(Campaign.CARNDUM_VAULT_OPEN_TAG)
                || player.entityTags().contains(Campaign.CARNDUM_KEEPER_DOWN_TAG)) openDoorway(level);
    }

    /** Clears the stone layers between the vault's east entry and the hall, once the Warden has fallen. */
    public static void openDoorway(ServerLevel level) {
        BlockPos entry = new BlockPos(DOORWAY_START_X, WALL_BOTTOM_Y, CENTER_Z);
        if (!level.hasChunkAt(entry)) return;
        BlockState air = Blocks.AIR.defaultBlockState();
        boolean changed = false;
        for (int x = DOORWAY_START_X; x <= DOORWAY_END_X; x++) {
            for (int y = WALL_BOTTOM_Y; y <= DOORWAY_TOP_Y; y++) {
                for (int z = DOORWAY_LOW_Z; z <= DOORWAY_HIGH_Z; z++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    if (level.getBlockState(pos).isAir()) continue;
                    level.setBlock(pos, air, 3);
                    changed = true;
                }
            }
        }
        if (changed) level.getChunkAt(entry).markUnsaved();
    }

    /** Cuts the chamber into the hall, keeping the castle's floor course as the chamber's floor. */
    private static void buildRoom(ServerLevel level) {
        BlockState base = TolkienBlocks.COBBLED_IRON_STONE.get().defaultBlockState();
        BlockState brick = TolkienBlocks.IRON_STONE_BRICKS.get().defaultBlockState();
        BlockState mossy = TolkienBlocks.MOSSY_IRON_STONE_BRICKS.get().defaultBlockState();
        BlockState chiseled = TolkienBlocks.CHISELED_IRON_STONE_BRICKS.get().defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();
        for (int y = FLOOR_Y; y <= CEILING_Y; y++) {
            for (int x = MIN_X; x <= MAX_X; x++) {
                for (int z = MIN_Z; z <= MAX_Z; z++) {
                    boolean edge = x == MIN_X || x == MAX_X || z == MIN_Z || z == MAX_Z;
                    BlockState state;
                    if (y == FLOOR_Y) {
                        if (edge) {
                            state = base;
                        } else if (x == CENTER_X || z == CENTER_Z) {
                            state = chiseled;
                        } else {
                            state = brick;
                        }
                    } else if (y == CEILING_Y) {
                        if (edge) {
                            state = base;
                        } else if (Math.abs(x - CENTER_X) <= 1 && Math.abs(z - CENTER_Z) <= 1) {
                            state = chiseled;
                        } else {
                            state = brick;
                        }
                    } else if (!edge) {
                        state = air;
                    } else if (x == MAX_X && z >= DOORWAY_LOW_Z && z <= DOORWAY_HIGH_Z && y <= DOORWAY_TOP_Y) {
                        state = air;
                    } else if (y == WALL_BOTTOM_Y) {
                        state = base;
                    } else if (y == WALL_TOP_Y) {
                        state = mossy;
                    } else if ((x == MIN_X || x == MAX_X) && (z == MIN_Z || z == MAX_Z)) {
                        state = chiseled;
                    } else {
                        state = brick;
                    }
                    level.setBlock(new BlockPos(x, y, z), state, 2);
                }
            }
        }
        BlockState lantern = TolkienBlocks.MORGUL_LANTERN.get().defaultBlockState()
                .setValue(FancyLanternBlock.LIT, true);
        for (BlockPos pos : LANTERNS) level.setBlock(pos, lantern, 3);
        BlockState chest = TolkienBlocks.LOCKABLE_DOUBLE_TREASURE_CHEST_BLOCK.get().defaultBlockState()
                .setValue(LockableDoubleTreasureChestBlock.FACING, Direction.EAST);
        level.setBlock(CHEST_POS, chest, 3);
    }

    /** Sets the vault chest's lock code when it differs. */
    private static void codeChest(ServerLevel level) {
        if (!(level.getBlockEntity(CHEST_POS) instanceof LockableDoubleTreasureChestBlockEntity chest)) return;
        if (KEY_CODE.equals(chest.getKeyCode())) return;
        LockableDoubleTreasureChestBlockEntity.setKeyCode(chest, KEY_CODE);
        chest.setChanged();
    }

    /** Places the keystone beside the castle door and sets its code and toggle mode. */
    private static void codeKeystone(ServerLevel level) {
        if (!(level.getBlockEntity(KEYSTONE_POS) instanceof CamoKeyStoneBlockEntity)) {
            BlockState state = TolkienBlocks.KEY_STONE_BLOCK.get().defaultBlockState()
                    .setValue(CamoKeyStoneBlock.FACING, Direction.NORTH);
            level.setBlock(KEYSTONE_POS, state, 3);
        }
        if (!(level.getBlockEntity(KEYSTONE_POS) instanceof CamoKeyStoneBlockEntity stone)) return;
        boolean changed = !KEY_CODE.equals(stone.keyStoneCode.keyCode)
                || stone.redstoneControlData.redstoneMode != GeneralUtility.RedstoneMode.TOGGLE
                || !stone.keyStoneSettings.keepKey;
        if (!changed) return;
        stone.keyStoneCode.keyCode = KEY_CODE;
        stone.redstoneControlData.redstoneMode = GeneralUtility.RedstoneMode.TOGGLE;
        stone.keyStoneSettings.keepKey = true;
        stone.markDirtyClient();
    }

    /** Drops the Warden's key beside his body. It carries the vault's potions, food, equipment and coins. */
    public static void dropKey(ServerLevel level, Entity victim) {
        ItemStack key = new ItemStack(TolkienItems.MASTER_KEY.get());
        KeyItem.setKeyData(key, KEY_CODE, KEY_USES, true);
        NonNullList<ItemStack> slots = NonNullList.withSize(KeyItemContainer.SLOTS, ItemStack.EMPTY);
        ItemStack[] loot = {
                PotionContents.createItemStack(Items.POTION, TolkienPotions.ELF_VITALITY),
                PotionContents.createItemStack(Items.POTION, TolkienPotions.ENT_DRAUGHT),
                PotionContents.createItemStack(Items.POTION, TolkienPotions.ERU_BLESSING),
                new ItemStack(TolkienItems.LEMBAS.get(), 4),
                new ItemStack(TolkienItems.HONEY_CAKE.get(), 4),
                new ItemStack(TolkienItems.CRAM.get(), 6),
                new ItemStack(Items.GOLDEN_APPLE, 2),
                new ItemStack(TolkienItems.SWORD_AMMOLITE.get()),
                new ItemStack(TolkienItems.CHESTPLATE_MORGULIRON.get()),
                new ItemStack(TolkienItems.PICKAXE_MORGULIRON.get()),
                new ItemStack(TolkienItems.ITEM_COIN_GOLD.get(), 12),
                new ItemStack(TolkienItems.ITEM_COIN_SILVER.get(), 18),
                new ItemStack(TolkienItems.ITEM_COIN_MITHRIL.get(), 2),
                new ItemStack(TolkienItems.GEM_AMMOLITE.get(), 2)
        };
        for (int slot = 0; slot < Math.min(slots.size(), loot.length); slot++) slots.set(slot, loot[slot]);
        key.set(TolkienDataComponents.ITEMSTACK_HANDLER.get(), ItemContainerContents.fromItems(slots));
        ItemEntity drop = new ItemEntity(level, victim.getX(), victim.getY() + 0.5D, victim.getZ(), key);
        drop.setDefaultPickUpDelay();
        level.addFreshEntity(drop);
    }
}
