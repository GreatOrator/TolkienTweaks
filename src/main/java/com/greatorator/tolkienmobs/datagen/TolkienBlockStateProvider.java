package com.greatorator.tolkienmobs.datagen;

import com.google.gson.JsonObject;
import com.greatorator.tolkienmobs.block.custom.*;
import com.greatorator.tolkienmobs.datagen.helpers.BlockModelBuilders;
import com.greatorator.tolkienmobs.init.TolkienBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.PipeBlock;
import com.greatorator.tolkienmobs.datagen.modelgen.MultiPartBlockStateBuilder;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.properties.AttachFace;
import com.greatorator.tolkienmobs.datagen.modelgen.ConfiguredModel;
import com.greatorator.tolkienmobs.datagen.modelgen.ModelFile;
import com.greatorator.tolkienmobs.datagen.modelgen.VariantBlockStateBuilder;
import com.greatorator.tolkienmobs.datagen.modelgen.ExistingFileHelper;

import javax.annotation.Nonnull;

public class TolkienBlockStateProvider extends BlockModelBuilders {
    public TolkienBlockStateProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, exFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        /* Metals & Gems */
            // Mithril
        blockWithItem(TolkienBlocks.ORE_MITHRIL);
        blockWithItem(TolkienBlocks.ORE_END_MITHRIL);
        blockWithItem(TolkienBlocks.ORE_NETHER_MITHRIL);
        blockWithItem(TolkienBlocks.ORE_DEEPSLATE_MITHRIL);
        blockWithItem(TolkienBlocks.RAW_MITHRIL_BLOCK);
        blockWithItem(TolkienBlocks.BLOCK_MITHRIL);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_MITHRIL.get()), blockTexture(TolkienBlocks.BLOCK_MITHRIL.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_MITHRIL.get()), blockTexture(TolkienBlocks.BLOCK_MITHRIL.get()), blockTexture(TolkienBlocks.BLOCK_MITHRIL.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_MITHRIL.get()), blockTexture(TolkienBlocks.BLOCK_MITHRIL.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.MITHRIL_BUTTON.get()), blockTexture(TolkienBlocks.BLOCK_MITHRIL.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_MITHRIL.get()), blockTexture(TolkienBlocks.BLOCK_MITHRIL.get()));
        doorBlockWithRenderType(((DoorBlock) TolkienBlocks.DOOR_MITHRIL.get()), modLoc("block/door_mithril_bottom"), modLoc("block/door_mithril_top"), "cutout");
        trapdoorBlockWithRenderType(((TrapDoorBlock) TolkienBlocks.TRAPDOOR_MITHRIL.get()), modLoc("block/trapdoor_mithril"), true, "cutout");
        ModelFile barrelMithril = models().cubeBottomTop("barrel_mithril", modLoc("block/barrel/barrel_mithril_side"), modLoc("block/barrel/barrel_mithril_bottom"), modLoc("block/barrel/barrel_mithril_top"));
        ModelFile barrelMithrilOpen = models().cubeBottomTop("barrel_mithril_open", modLoc("block/barrel/barrel_mithril_side"), modLoc("block/barrel/barrel_mithril_bottom"), modLoc("block/barrel/barrel_mithril_top_open"));
        directionalBlock(TolkienBlocks.BARREL_MITHRIL.get(), state -> state.getValue(BarrelBlock.OPEN) ? barrelMithrilOpen : barrelMithril, 180);
        paneBlockWithRenderType(TolkienBlocks.MITHRIL_BARS.get(), modLoc("block/mithril_bars"), modLoc("block/mithril_bars"), "cutout");

        blockItem(TolkienBlocks.STAIRS_MITHRIL);
        blockItem(TolkienBlocks.SLAB_MITHRIL);
        blockItem(TolkienBlocks.PRESSURE_PLATE_MITHRIL);
        blockItem(TolkienBlocks.TRAPDOOR_MITHRIL, "_bottom");
        blockItem(TolkienBlocks.BARREL_MITHRIL);
        // Morguliron
        blockWithItem(TolkienBlocks.ORE_MORGULIRON);
        blockWithItem(TolkienBlocks.ORE_END_MORGULIRON);
        blockWithItem(TolkienBlocks.ORE_NETHER_MORGULIRON);
        blockWithItem(TolkienBlocks.ORE_DEEPSLATE_MORGULIRON);
        blockWithItem(TolkienBlocks.RAW_MORGULIRON_BLOCK);
        blockWithItem(TolkienBlocks.BLOCK_MORGULIRON);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_MORGULIRON.get()), blockTexture(TolkienBlocks.BLOCK_MORGULIRON.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_MORGULIRON.get()), blockTexture(TolkienBlocks.BLOCK_MORGULIRON.get()), blockTexture(TolkienBlocks.BLOCK_MORGULIRON.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_MORGULIRON.get()), blockTexture(TolkienBlocks.BLOCK_MORGULIRON.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.MORGULIRON_BUTTON.get()), blockTexture(TolkienBlocks.BLOCK_MORGULIRON.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_MORGULIRON.get()), blockTexture(TolkienBlocks.BLOCK_MORGULIRON.get()));
        doorBlockWithRenderType(((DoorBlock) TolkienBlocks.DOOR_MORGULIRON.get()), modLoc("block/door_morguliron_bottom"), modLoc("block/door_morguliron_top"), "cutout");
        trapdoorBlockWithRenderType(((TrapDoorBlock) TolkienBlocks.TRAPDOOR_MORGULIRON.get()), modLoc("block/trapdoor_morguliron"), true, "cutout");
        ModelFile barrelMorguliron = models().cubeBottomTop("barrel_morguliron", modLoc("block/barrel/barrel_morguliron_side"), modLoc("block/barrel/barrel_morguliron_bottom"), modLoc("block/barrel/barrel_morguliron_top"));
        ModelFile barrelMorgulironOpen = models().cubeBottomTop("barrel_morguliron_open", modLoc("block/barrel/barrel_morguliron_side"), modLoc("block/barrel/barrel_morguliron_bottom"), modLoc("block/barrel/barrel_morguliron_top_open"));
        directionalBlock(TolkienBlocks.BARREL_MORGULIRON.get(), state -> state.getValue(BarrelBlock.OPEN) ? barrelMorgulironOpen : barrelMorguliron, 180);
        paneBlockWithRenderType(TolkienBlocks.MORGULIRON_BARS.get(), modLoc("block/morguliron_bars"), modLoc("block/morguliron_bars"), "cutout");
        // The chain fence keeps a fence's post and drops the two wooden rails for the game's chain. Each connection draws
        // one link of the game's chain from the middle of the post to the block's edge, the same reach as a wooden fence's
        // bar, so two neighbours meet in the middle of the gap and no chain shows behind a post. The link is a small box
        // rather than a flat strip, so it draws from every side, and the game's chain texture wraps it.
        ModelFile chainFencePost = models().withExistingParent("chain_fence_post", "block/fence_post")
                .texture("texture", modLoc("block/block_morguliron"));
        ModelFile chainFenceSide = models().withExistingParent("chain_fence_side", "block/block")
                .renderType(CUTOUT)
                .texture("particle", mcLoc("block/iron_chain"))
                .texture("chain", mcLoc("block/iron_chain"))
                .element().from(6.5F, 12.0F, 0.0F).to(9.5F, 15.0F, 8.0F)
                .face(Direction.WEST).uvs(0.0F, 1.0F, 6.0F, 4.0F).texture("#chain").end()
                .face(Direction.EAST).uvs(6.0F, 1.0F, 0.0F, 4.0F).texture("#chain").end()
                .face(Direction.UP).uvs(0.0F, 1.0F, 6.0F, 4.0F).texture("#chain").end()
                .face(Direction.DOWN).uvs(6.0F, 1.0F, 0.0F, 4.0F).texture("#chain").end()
                .face(Direction.NORTH).uvs(0.0F, 1.0F, 3.0F, 4.0F).texture("#chain").end()
                .face(Direction.SOUTH).uvs(0.0F, 1.0F, 3.0F, 4.0F).texture("#chain").end().end();
        // The fence's states are written here and not with fourWayBlock, because fourWayBlock locks a part's texture
        // coordinates to the world. A part turned 180 degrees then reads another corner of the chain texture, so half
        // the chain lost its top and bottom faces. Without the lock every part reads the same part of the tile.
        MultiPartBlockStateBuilder chainFenceStates = getMultipartBuilder(TolkienBlocks.CHAIN_FENCE.get());
        chainFenceStates.part().modelFile(chainFencePost).addModel().end();
        PipeBlock.PROPERTY_BY_DIRECTION.forEach((direction, property) -> {
            if (direction.getAxis().isHorizontal()) {
                chainFenceStates.part()
                        .modelFile(chainFenceSide)
                        .rotationY((((int) direction.toYRot()) + 180) % 360)
                        .addModel()
                        .condition(property, true);
            }
        });
        // The item icon is a small fence: two posts like the game's fence icon, joined by one link of the same chain
        // between them, so it reads as a fence in the hot bar and not as a lone post.
        simpleBlockItem(TolkienBlocks.CHAIN_FENCE.get(), models().withExistingParent("chain_fence_inventory", "block/block")
                .renderType(CUTOUT)
                .texture("particle", modLoc("block/block_morguliron"))
                .texture("post", modLoc("block/block_morguliron"))
                .texture("chain", mcLoc("block/iron_chain"))
                .element().from(6.0F, 0.0F, 0.0F).to(10.0F, 16.0F, 4.0F)
                .face(Direction.DOWN).uvs(6.0F, 0.0F, 10.0F, 4.0F).texture("#post").end()
                .face(Direction.UP).uvs(6.0F, 0.0F, 10.0F, 4.0F).texture("#post").end()
                .face(Direction.NORTH).uvs(6.0F, 0.0F, 10.0F, 16.0F).texture("#post").end()
                .face(Direction.SOUTH).uvs(6.0F, 0.0F, 10.0F, 16.0F).texture("#post").end()
                .face(Direction.WEST).uvs(0.0F, 0.0F, 4.0F, 16.0F).texture("#post").end()
                .face(Direction.EAST).uvs(0.0F, 0.0F, 4.0F, 16.0F).texture("#post").end().end()
                .element().from(6.0F, 0.0F, 12.0F).to(10.0F, 16.0F, 16.0F)
                .face(Direction.DOWN).uvs(6.0F, 12.0F, 10.0F, 16.0F).texture("#post").end()
                .face(Direction.UP).uvs(6.0F, 12.0F, 10.0F, 16.0F).texture("#post").end()
                .face(Direction.NORTH).uvs(6.0F, 0.0F, 10.0F, 16.0F).texture("#post").end()
                .face(Direction.SOUTH).uvs(6.0F, 0.0F, 10.0F, 16.0F).texture("#post").end()
                .face(Direction.WEST).uvs(12.0F, 0.0F, 16.0F, 16.0F).texture("#post").end()
                .face(Direction.EAST).uvs(12.0F, 0.0F, 16.0F, 16.0F).texture("#post").end().end()
                .element().from(6.5F, 12.0F, 4.0F).to(9.5F, 15.0F, 12.0F)
                .face(Direction.WEST).uvs(0.0F, 1.0F, 6.0F, 4.0F).texture("#chain").end()
                .face(Direction.EAST).uvs(6.0F, 1.0F, 0.0F, 4.0F).texture("#chain").end()
                .face(Direction.UP).uvs(0.0F, 1.0F, 6.0F, 4.0F).texture("#chain").end()
                .face(Direction.DOWN).uvs(6.0F, 1.0F, 0.0F, 4.0F).texture("#chain").end()
                .face(Direction.NORTH).uvs(0.0F, 1.0F, 3.0F, 4.0F).texture("#chain").end()
                .face(Direction.SOUTH).uvs(0.0F, 1.0F, 3.0F, 4.0F).texture("#chain").end().end());
        blockItem(TolkienBlocks.STAIRS_MORGULIRON);
        blockItem(TolkienBlocks.SLAB_MORGULIRON);
        blockItem(TolkienBlocks.PRESSURE_PLATE_MORGULIRON);
        blockItem(TolkienBlocks.TRAPDOOR_MORGULIRON, "_bottom");
        blockItem(TolkienBlocks.BARREL_MORGULIRON);

        //Ammolite
        blockWithItem(TolkienBlocks.ORE_AMMOLITE);
        blockWithItem(TolkienBlocks.ORE_END_AMMOLITE);
        blockWithItem(TolkienBlocks.ORE_NETHER_AMMOLITE);
        blockWithItem(TolkienBlocks.ORE_DEEPSLATE_AMMOLITE);
        simpleBlock(TolkienBlocks.BLOCK_AMMOLITE.value(), this.models().cubeAll("block_ammolite", modLoc("block/block_ammolite")).renderType("translucent"));
        doorBlockWithRenderType(((DoorBlock) TolkienBlocks.DOOR_DURIN.get()), modLoc("block/door_durin_bottom"), modLoc("block/door_durin_top"), "cutout");
        paneBlockWithRenderType(TolkienBlocks.PANE_AMMOLITE.get(), modLoc("block/block_ammolite"), modLoc("block/ammolite_pane_top"), "translucent");

        blockItem(TolkienBlocks.BLOCK_AMMOLITE);

        /* Wood & Foliage */
            // Mallorn
        logBlock((RotatedPillarBlock)TolkienBlocks.LOG_MALLORN.get());
        logBlock((RotatedPillarBlock)TolkienBlocks.WOOD_MALLORN.get());
        logBlock((RotatedPillarBlock)TolkienBlocks.STRIPPED_MALLORN_LOG.get());
        logBlock((RotatedPillarBlock)TolkienBlocks.STRIPPED_MALLORN_WOOD.get());
        blockWithItem(TolkienBlocks.PLANKS_MALLORN);
        leavesBlock(TolkienBlocks.LEAVES_MALLORN);
        singleBlockBoilerPlate(TolkienBlocks.HARDENED_LEAVES_MALLORN.get(), "block/leaves", m -> m.texture("all", "block/leaves_mallorn"));
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_MALLORN.get()), blockTexture(TolkienBlocks.PLANKS_MALLORN.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_MALLORN.get()), blockTexture(TolkienBlocks.PLANKS_MALLORN.get()), blockTexture(TolkienBlocks.PLANKS_MALLORN.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_MALLORN.get()), blockTexture(TolkienBlocks.PLANKS_MALLORN.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.MALLORN_BUTTON.get()), blockTexture(TolkienBlocks.PLANKS_MALLORN.get()));
        fenceBlock(((FenceBlock) TolkienBlocks.FENCE_MALLORN.get()), blockTexture(TolkienBlocks.PLANKS_MALLORN.get()));
        fenceGateBlock(((FenceGateBlock) TolkienBlocks.FENCE_GATE_MALLORN.get()), blockTexture(TolkienBlocks.PLANKS_MALLORN.get()));
        doorBlockWithRenderType(((DoorBlock) TolkienBlocks.DOOR_MALLORN.get()), modLoc("block/door_mallorn_bottom"), modLoc("block/door_mallorn_top"), "cutout");
        trapdoorBlockWithRenderType(((TrapDoorBlock) TolkienBlocks.TRAPDOOR_MALLORN.get()), modLoc("block/trapdoor_mallorn"), true, "cutout");
        torchBlock(TolkienBlocks.TORCH_MALLORN, TolkienBlocks.WALL_TORCH_MALLORN);
        ModelFile barrelMallorn = models().cubeBottomTop("barrel_mallorn", modLoc("block/barrel/barrel_mallorn_side"), modLoc("block/barrel/barrel_mallorn_bottom"), modLoc("block/barrel/barrel_mallorn_top"));
        ModelFile barrelMallornOpen = models().cubeBottomTop("barrel_mallorn_open", modLoc("block/barrel/barrel_mallorn_side"), modLoc("block/barrel/barrel_mallorn_bottom"), modLoc("block/barrel/barrel_mallorn_top_open"));
        directionalBlock(TolkienBlocks.BARREL_MALLORN.get(), state -> state.getValue(BarrelBlock.OPEN) ? barrelMallornOpen : barrelMallorn, 180);
        sign(TolkienBlocks.MALLORN_SIGN, TolkienBlocks.MALLORN_WALL_SIGN, "planks_mallorn");
        hangingSign(TolkienBlocks.MALLORN_HANGING_SIGN, TolkienBlocks.MALLORN_HANGING_WALL_SIGN, "stripped_log_mallorn");
        ladder(TolkienBlocks.LADDER_MALLORN, TolkienBlocks.PLANKS_MALLORN);
        shelfBlock(TolkienBlocks.SHELF_MALLORN, "mallorn");

        blockItem(TolkienBlocks.TORCH_MALLORN);
        hardenedLeavesBlock(TolkienBlocks.HARDENED_LEAVES_MALLORN);
        blockItem(TolkienBlocks.WALL_TORCH_MALLORN);
        blockItem(TolkienBlocks.LOG_MALLORN);
        blockItem(TolkienBlocks.WOOD_MALLORN);
        blockItem(TolkienBlocks.STRIPPED_MALLORN_LOG);
        blockItem(TolkienBlocks.STRIPPED_MALLORN_WOOD);
        blockItem(TolkienBlocks.STAIRS_MALLORN);
        blockItem(TolkienBlocks.SLAB_MALLORN);
        blockItem(TolkienBlocks.PRESSURE_PLATE_MALLORN);
        blockItem(TolkienBlocks.FENCE_GATE_MALLORN);
        blockItem(TolkienBlocks.TRAPDOOR_MALLORN, "_bottom");
        blockItem(TolkienBlocks.BARREL_MALLORN);

            // Mirkwood
        logBlock((RotatedPillarBlock)TolkienBlocks.LOG_MIRKWOOD.get());
        logBlock((RotatedPillarBlock)TolkienBlocks.WOOD_MIRKWOOD.get());
        logBlock((RotatedPillarBlock)TolkienBlocks.STRIPPED_MIRKWOOD_LOG.get());
        logBlock((RotatedPillarBlock)TolkienBlocks.STRIPPED_MIRKWOOD_WOOD.get());
        blockWithItem(TolkienBlocks.PLANKS_MIRKWOOD);
        leavesBlock(TolkienBlocks.LEAVES_PINE);
        singleBlockBoilerPlate(TolkienBlocks.HARDENED_LEAVES_PINE.get(), "block/leaves", m -> m.texture("all", "block/leaves_pine"));
        blockItem(TolkienBlocks.HARDENED_LEAVES_PINE);
        leavesBlock(TolkienBlocks.LEAVES_HOLLY);
        singleBlockBoilerPlate(TolkienBlocks.HARDENED_LEAVES_HOLLY.get(), "block/leaves", m -> m.texture("all", "block/leaves_holly"));
        blockItem(TolkienBlocks.HARDENED_LEAVES_HOLLY);
        leavesBlock(TolkienBlocks.LEAVES_CYPRESS);
        singleBlockBoilerPlate(TolkienBlocks.HARDENED_LEAVES_CYPRESS.get(), "block/leaves", m -> m.texture("all", "block/leaves_cypress"));
        blockItem(TolkienBlocks.HARDENED_LEAVES_CYPRESS);
        leavesBlock(TolkienBlocks.LEAVES_MIRKWOOD);
        singleBlockBoilerPlate(TolkienBlocks.HARDENED_LEAVES_MIRKWOOD.get(), "block/leaves", m -> m.texture("all", "block/leaves_mirkwood"));
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_MIRKWOOD.get()), blockTexture(TolkienBlocks.PLANKS_MIRKWOOD.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_MIRKWOOD.get()), blockTexture(TolkienBlocks.PLANKS_MIRKWOOD.get()), blockTexture(TolkienBlocks.PLANKS_MIRKWOOD.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_MIRKWOOD.get()), blockTexture(TolkienBlocks.PLANKS_MIRKWOOD.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.MIRKWOOD_BUTTON.get()), blockTexture(TolkienBlocks.PLANKS_MIRKWOOD.get()));
        fenceBlock(((FenceBlock) TolkienBlocks.FENCE_MIRKWOOD.get()), blockTexture(TolkienBlocks.PLANKS_MIRKWOOD.get()));
        fenceGateBlock(((FenceGateBlock) TolkienBlocks.FENCE_GATE_MIRKWOOD.get()), blockTexture(TolkienBlocks.PLANKS_MIRKWOOD.get()));
        doorBlockWithRenderType(((DoorBlock) TolkienBlocks.DOOR_MIRKWOOD.get()), modLoc("block/door_mirkwood_bottom"), modLoc("block/door_mirkwood_top"), "cutout");
        trapdoorBlockWithRenderType(((TrapDoorBlock) TolkienBlocks.TRAPDOOR_MIRKWOOD.get()), modLoc("block/trapdoor_mirkwood"), true, "cutout");
        torchBlock(TolkienBlocks.TORCH_MIRKWOOD, TolkienBlocks.WALL_TORCH_MIRKWOOD);
        ModelFile barrelMirkwood = models().cubeBottomTop("barrel_mirkwood", modLoc("block/barrel/barrel_mirkwood_side"), modLoc("block/barrel/barrel_mirkwood_bottom"), modLoc("block/barrel/barrel_mirkwood_top"));
        ModelFile barrelMirkwoodOpen = models().cubeBottomTop("barrel_mirkwood_open", modLoc("block/barrel/barrel_mirkwood_side"), modLoc("block/barrel/barrel_mirkwood_bottom"), modLoc("block/barrel/barrel_mirkwood_top_open"));
        directionalBlock(TolkienBlocks.BARREL_MIRKWOOD.get(), state -> state.getValue(BarrelBlock.OPEN) ? barrelMirkwoodOpen : barrelMirkwood, 180);
        sign(TolkienBlocks.MIRKWOOD_SIGN, TolkienBlocks.MIRKWOOD_WALL_SIGN, "planks_mirkwood");
        hangingSign(TolkienBlocks.MIRKWOOD_HANGING_SIGN, TolkienBlocks.MIRKWOOD_HANGING_WALL_SIGN, "stripped_log_mirkwood");
        ladder(TolkienBlocks.LADDER_MIRKWOOD, TolkienBlocks.PLANKS_MIRKWOOD);
        shelfBlock(TolkienBlocks.SHELF_MIRKWOOD, "mirkwood");

        blockItem(TolkienBlocks.TORCH_MIRKWOOD);
        blockItem(TolkienBlocks.HARDENED_LEAVES_MIRKWOOD);
        blockItem(TolkienBlocks.WALL_TORCH_MIRKWOOD);
        blockItem(TolkienBlocks.LOG_MIRKWOOD);
        blockItem(TolkienBlocks.WOOD_MIRKWOOD);
        blockItem(TolkienBlocks.STRIPPED_MIRKWOOD_LOG);
        blockItem(TolkienBlocks.STRIPPED_MIRKWOOD_WOOD);
        blockItem(TolkienBlocks.STAIRS_MIRKWOOD);
        blockItem(TolkienBlocks.SLAB_MIRKWOOD);
        blockItem(TolkienBlocks.PRESSURE_PLATE_MIRKWOOD);
        blockItem(TolkienBlocks.FENCE_GATE_MIRKWOOD);
        blockItem(TolkienBlocks.TRAPDOOR_MIRKWOOD, "_bottom");
        blockItem(TolkienBlocks.BARREL_MIRKWOOD);

            // Culumalda
        logBlock((RotatedPillarBlock)TolkienBlocks.LOG_CULUMALDA.get());
        logBlock((RotatedPillarBlock)TolkienBlocks.WOOD_CULUMALDA.get());
        logBlock((RotatedPillarBlock)TolkienBlocks.STRIPPED_CULUMALDA_LOG.get());
        logBlock((RotatedPillarBlock)TolkienBlocks.STRIPPED_CULUMALDA_WOOD.get());
        blockWithItem(TolkienBlocks.PLANKS_CULUMALDA);
        leavesBlock(TolkienBlocks.LEAVES_CULUMALDA);
        singleBlockBoilerPlate(TolkienBlocks.HARDENED_LEAVES_CULUMALDA.get(), "block/leaves", m -> m.texture("all", "block/leaves_culumalda"));
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_CULUMALDA.get()), blockTexture(TolkienBlocks.PLANKS_CULUMALDA.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_CULUMALDA.get()), blockTexture(TolkienBlocks.PLANKS_CULUMALDA.get()), blockTexture(TolkienBlocks.PLANKS_CULUMALDA.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_CULUMALDA.get()), blockTexture(TolkienBlocks.PLANKS_CULUMALDA.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.CULUMALDA_BUTTON.get()), blockTexture(TolkienBlocks.PLANKS_CULUMALDA.get()));
        fenceBlock(((FenceBlock) TolkienBlocks.FENCE_CULUMALDA.get()), blockTexture(TolkienBlocks.PLANKS_CULUMALDA.get()));
        fenceGateBlock(((FenceGateBlock) TolkienBlocks.FENCE_GATE_CULUMALDA.get()), blockTexture(TolkienBlocks.PLANKS_CULUMALDA.get()));
        doorBlockWithRenderType(((DoorBlock) TolkienBlocks.DOOR_CULUMALDA.get()), modLoc("block/door_culumalda_bottom"), modLoc("block/door_culumalda_top"), "cutout");
        trapdoorBlockWithRenderType(((TrapDoorBlock) TolkienBlocks.TRAPDOOR_CULUMALDA.get()), modLoc("block/trapdoor_culumalda"), true, "cutout");
        torchBlock(TolkienBlocks.TORCH_CULUMALDA, TolkienBlocks.WALL_TORCH_CULUMALDA);
        ModelFile barrelCulumalda = models().cubeBottomTop("barrel_culumalda", modLoc("block/barrel/barrel_culumalda_side"), modLoc("block/barrel/barrel_culumalda_bottom"), modLoc("block/barrel/barrel_culumalda_top"));
        ModelFile barrelCulumaldaOpen = models().cubeBottomTop("barrel_culumalda_open", modLoc("block/barrel/barrel_culumalda_side"), modLoc("block/barrel/barrel_culumalda_bottom"), modLoc("block/barrel/barrel_culumalda_top_open"));
        directionalBlock(TolkienBlocks.BARREL_CULUMALDA.get(), state -> state.getValue(BarrelBlock.OPEN) ? barrelCulumaldaOpen : barrelCulumalda, 180);
        sign(TolkienBlocks.CULUMALDA_SIGN, TolkienBlocks.CULUMALDA_WALL_SIGN, "planks_culumalda");
        hangingSign(TolkienBlocks.CULUMALDA_HANGING_SIGN, TolkienBlocks.CULUMALDA_HANGING_WALL_SIGN, "stripped_log_culumalda");
        ladder(TolkienBlocks.LADDER_CULUMALDA, TolkienBlocks.PLANKS_CULUMALDA);
        shelfBlock(TolkienBlocks.SHELF_CULUMALDA, "culumalda");

        blockItem(TolkienBlocks.TORCH_CULUMALDA);
        hardenedLeavesBlock(TolkienBlocks.HARDENED_LEAVES_CULUMALDA);
        blockItem(TolkienBlocks.WALL_TORCH_CULUMALDA);
        blockItem(TolkienBlocks.LOG_CULUMALDA);
        blockItem(TolkienBlocks.WOOD_CULUMALDA);
        blockItem(TolkienBlocks.STRIPPED_CULUMALDA_LOG);
        blockItem(TolkienBlocks.STRIPPED_CULUMALDA_WOOD);
        blockItem(TolkienBlocks.STAIRS_CULUMALDA);
        blockItem(TolkienBlocks.SLAB_CULUMALDA);
        blockItem(TolkienBlocks.PRESSURE_PLATE_CULUMALDA);
        blockItem(TolkienBlocks.FENCE_GATE_CULUMALDA);
        blockItem(TolkienBlocks.TRAPDOOR_CULUMALDA, "_bottom");
        blockItem(TolkienBlocks.BARREL_CULUMALDA);

            // Lebethron
        logBlock((RotatedPillarBlock)TolkienBlocks.LOG_LEBETHRON.get());
        logBlock((RotatedPillarBlock)TolkienBlocks.WOOD_LEBETHRON.get());
        logBlock((RotatedPillarBlock)TolkienBlocks.STRIPPED_LEBETHRON_LOG.get());
        logBlock((RotatedPillarBlock)TolkienBlocks.STRIPPED_LEBETHRON_WOOD.get());
        blockWithItem(TolkienBlocks.PLANKS_LEBETHRON);
        leavesBlock(TolkienBlocks.LEAVES_LEBETHRON);
        singleBlockBoilerPlate(TolkienBlocks.HARDENED_LEAVES_LEBETHRON.get(), "block/leaves", m -> m.texture("all", "block/leaves_lebethron"));
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_LEBETHRON.get()), blockTexture(TolkienBlocks.PLANKS_LEBETHRON.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_LEBETHRON.get()), blockTexture(TolkienBlocks.PLANKS_LEBETHRON.get()), blockTexture(TolkienBlocks.PLANKS_LEBETHRON.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_LEBETHRON.get()), blockTexture(TolkienBlocks.PLANKS_LEBETHRON.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.LEBETHRON_BUTTON.get()), blockTexture(TolkienBlocks.PLANKS_LEBETHRON.get()));
        fenceBlock(((FenceBlock) TolkienBlocks.FENCE_LEBETHRON.get()), blockTexture(TolkienBlocks.PLANKS_LEBETHRON.get()));
        fenceGateBlock(((FenceGateBlock) TolkienBlocks.FENCE_GATE_LEBETHRON.get()), blockTexture(TolkienBlocks.PLANKS_LEBETHRON.get()));
        doorBlockWithRenderType(((DoorBlock) TolkienBlocks.DOOR_LEBETHRON.get()), modLoc("block/door_lebethron_bottom"), modLoc("block/door_lebethron_top"), "cutout");
        trapdoorBlockWithRenderType(((TrapDoorBlock) TolkienBlocks.TRAPDOOR_LEBETHRON.get()), modLoc("block/trapdoor_lebethron"), true, "cutout");
        torchBlock(TolkienBlocks.TORCH_LEBETHRON, TolkienBlocks.WALL_TORCH_LEBETHRON);
        ModelFile barrelLebethron = models().cubeBottomTop("barrel_lebethron", modLoc("block/barrel/barrel_lebethron_side"), modLoc("block/barrel/barrel_lebethron_bottom"), modLoc("block/barrel/barrel_lebethron_top"));
        ModelFile barrelLebethronOpen = models().cubeBottomTop("barrel_lebethron_open", modLoc("block/barrel/barrel_lebethron_side"), modLoc("block/barrel/barrel_lebethron_bottom"), modLoc("block/barrel/barrel_lebethron_top_open"));
        directionalBlock(TolkienBlocks.BARREL_LEBETHRON.get(), state -> state.getValue(BarrelBlock.OPEN) ? barrelLebethronOpen : barrelLebethron, 180);
        sign(TolkienBlocks.LEBETHRON_SIGN, TolkienBlocks.LEBETHRON_WALL_SIGN, "planks_lebethron");
        hangingSign(TolkienBlocks.LEBETHRON_HANGING_SIGN, TolkienBlocks.LEBETHRON_HANGING_WALL_SIGN, "stripped_log_lebethron");
        ladder(TolkienBlocks.LADDER_LEBETHRON, TolkienBlocks.PLANKS_LEBETHRON);
        shelfBlock(TolkienBlocks.SHELF_LEBETHRON, "lebethron");

        blockItem(TolkienBlocks.TORCH_LEBETHRON);
        hardenedLeavesBlock(TolkienBlocks.HARDENED_LEAVES_LEBETHRON);
        blockItem(TolkienBlocks.WALL_TORCH_LEBETHRON);
        blockItem(TolkienBlocks.LOG_LEBETHRON);
        blockItem(TolkienBlocks.WOOD_LEBETHRON);
        blockItem(TolkienBlocks.STRIPPED_LEBETHRON_LOG);
        blockItem(TolkienBlocks.STRIPPED_LEBETHRON_WOOD);
        blockItem(TolkienBlocks.STAIRS_LEBETHRON);
        blockItem(TolkienBlocks.SLAB_LEBETHRON);
        blockItem(TolkienBlocks.PRESSURE_PLATE_LEBETHRON);
        blockItem(TolkienBlocks.FENCE_GATE_LEBETHRON);
        blockItem(TolkienBlocks.TRAPDOOR_LEBETHRON, "_bottom");
        blockItem(TolkienBlocks.BARREL_LEBETHRON);

            // Fangorn Oak
        logBlock((RotatedPillarBlock)TolkienBlocks.LOG_FANGORNOAK.get());
        logBlock((RotatedPillarBlock)TolkienBlocks.WOOD_FANGORNOAK.get());
        logBlock((RotatedPillarBlock)TolkienBlocks.STRIPPED_FANGORNOAK_LOG.get());
        logBlock((RotatedPillarBlock)TolkienBlocks.STRIPPED_FANGORNOAK_WOOD.get());
        blockWithItem(TolkienBlocks.PLANKS_FANGORNOAK);
        leavesBlock(TolkienBlocks.LEAVES_FANGORNOAK);
        singleBlockBoilerPlate(TolkienBlocks.HARDENED_LEAVES_FANGORNOAK.get(), "block/leaves", m -> m.texture("all", "block/leaves_fangornoak"));
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_FANGORNOAK.get()), blockTexture(TolkienBlocks.PLANKS_FANGORNOAK.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_FANGORNOAK.get()), blockTexture(TolkienBlocks.PLANKS_FANGORNOAK.get()), blockTexture(TolkienBlocks.PLANKS_FANGORNOAK.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_FANGORNOAK.get()), blockTexture(TolkienBlocks.PLANKS_FANGORNOAK.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.FANGORNOAK_BUTTON.get()), blockTexture(TolkienBlocks.PLANKS_FANGORNOAK.get()));
        fenceBlock(((FenceBlock) TolkienBlocks.FENCE_FANGORNOAK.get()), blockTexture(TolkienBlocks.PLANKS_FANGORNOAK.get()));
        fenceGateBlock(((FenceGateBlock) TolkienBlocks.FENCE_GATE_FANGORNOAK.get()), blockTexture(TolkienBlocks.PLANKS_FANGORNOAK.get()));
        doorBlockWithRenderType(((DoorBlock) TolkienBlocks.DOOR_FANGORNOAK.get()), modLoc("block/door_fangornoak_bottom"), modLoc("block/door_fangornoak_top"), "cutout");
        trapdoorBlockWithRenderType(((TrapDoorBlock) TolkienBlocks.TRAPDOOR_FANGORNOAK.get()), modLoc("block/trapdoor_fangornoak"), true, "cutout");
        torchBlock(TolkienBlocks.TORCH_FANGORNOAK, TolkienBlocks.WALL_TORCH_FANGORNOAK);
        ModelFile barrelFangornOak = models().cubeBottomTop("barrel_fangornoak", modLoc("block/barrel/barrel_fangornoak_side"), modLoc("block/barrel/barrel_fangornoak_bottom"), modLoc("block/barrel/barrel_fangornoak_top"));
        ModelFile barrelFangornOakOpen = models().cubeBottomTop("barrel_fangornoak_open", modLoc("block/barrel/barrel_fangornoak_side"), modLoc("block/barrel/barrel_fangornoak_bottom"), modLoc("block/barrel/barrel_fangornoak_top_open"));
        directionalBlock(TolkienBlocks.BARREL_FANGORNOAK.get(), state -> state.getValue(BarrelBlock.OPEN) ? barrelFangornOakOpen : barrelFangornOak, 180);
        sign(TolkienBlocks.FANGORNOAK_SIGN, TolkienBlocks.FANGORNOAK_WALL_SIGN, "planks_fangornoak");
        hangingSign(TolkienBlocks.FANGORNOAK_HANGING_SIGN, TolkienBlocks.FANGORNOAK_HANGING_WALL_SIGN, "stripped_log_fangornoak");
        ladder(TolkienBlocks.LADDER_FANGORNOAK, TolkienBlocks.PLANKS_FANGORNOAK);
        shelfBlock(TolkienBlocks.SHELF_FANGORNOAK, "fangornoak");

        blockItem(TolkienBlocks.TORCH_FANGORNOAK);
        hardenedLeavesBlock(TolkienBlocks.HARDENED_LEAVES_FANGORNOAK);
        blockItem(TolkienBlocks.WALL_TORCH_FANGORNOAK);
        blockItem(TolkienBlocks.LOG_FANGORNOAK);
        blockItem(TolkienBlocks.WOOD_FANGORNOAK);
        blockItem(TolkienBlocks.STRIPPED_FANGORNOAK_LOG);
        blockItem(TolkienBlocks.STRIPPED_FANGORNOAK_WOOD);
        blockItem(TolkienBlocks.STAIRS_FANGORNOAK);
        blockItem(TolkienBlocks.SLAB_FANGORNOAK);
        blockItem(TolkienBlocks.PRESSURE_PLATE_FANGORNOAK);
        blockItem(TolkienBlocks.FENCE_GATE_FANGORNOAK);
        blockItem(TolkienBlocks.TRAPDOOR_FANGORNOAK, "_bottom");
        blockItem(TolkienBlocks.BARREL_FANGORNOAK);

            // Deadwood
        logBlock((RotatedPillarBlock)TolkienBlocks.LOG_DEADWOOD.get());
        logBlock((RotatedPillarBlock)TolkienBlocks.WOOD_DEADWOOD.get());
        logBlock((RotatedPillarBlock)TolkienBlocks.STRIPPED_DEADWOOD_LOG.get());
        logBlock((RotatedPillarBlock)TolkienBlocks.STRIPPED_DEADWOOD_WOOD.get());
        stairsBlockWithRenderType(((StairBlock) TolkienBlocks.STAIRS_DEADWOOD.get()), blockTexture(TolkienBlocks.PLANKS_DEADWOOD.get()), "cutout");
        fenceBlockWithRenderType(((FenceBlock) TolkienBlocks.FENCE_DEADWOOD.get()), blockTexture(TolkienBlocks.PLANKS_DEADWOOD.get()), "cutout");
        fenceGateBlockWithRenderType(((FenceGateBlock) TolkienBlocks.FENCE_GATE_DEADWOOD.get()), blockTexture(TolkienBlocks.PLANKS_DEADWOOD.get()), "cutout");
        doorBlockWithRenderType(((DoorBlock) TolkienBlocks.DOOR_DEADWOOD.get()), modLoc("block/door_deadwood_bottom"), modLoc("block/door_deadwood_top"), "cutout");
        trapdoorBlockWithRenderType(((TrapDoorBlock) TolkienBlocks.TRAPDOOR_DEADWOOD.get()), modLoc("block/trapdoor_deadwood"), true, "cutout");
        torchBlock(TolkienBlocks.TORCH_DEADWOOD, TolkienBlocks.WALL_TORCH_DEADWOOD);
        ModelFile barrelDeadwood = models().cubeBottomTop("barrel_deadwood", modLoc("block/barrel/barrel_deadwood_side"), modLoc("block/barrel/barrel_deadwood_bottom"), modLoc("block/barrel/barrel_deadwood_top"));
        ModelFile barrelDeadwoodOpen = models().cubeBottomTop("barrel_deadwood_open", modLoc("block/barrel/barrel_deadwood_side"), modLoc("block/barrel/barrel_deadwood_bottom"), modLoc("block/barrel/barrel_deadwood_top_open"));
        directionalBlock(TolkienBlocks.BARREL_DEADWOOD.get(), state -> state.getValue(BarrelBlock.OPEN) ? barrelDeadwoodOpen : barrelDeadwood, 180);
        sign(TolkienBlocks.DEADWOOD_SIGN, TolkienBlocks.DEADWOOD_WALL_SIGN, "planks_deadwood");
        hangingSign(TolkienBlocks.DEADWOOD_HANGING_SIGN, TolkienBlocks.DEADWOOD_HANGING_WALL_SIGN, "stripped_log_deadwood");
        ladder(TolkienBlocks.LADDER_DEADWOOD, TolkienBlocks.PLANKS_DEADWOOD);
        shelfBlock(TolkienBlocks.SHELF_DEADWOOD, "deadwood");

        blockItem(TolkienBlocks.TORCH_DEADWOOD);
        blockItem(TolkienBlocks.WALL_TORCH_DEADWOOD);
        blockItem(TolkienBlocks.LOG_DEADWOOD);
        blockItem(TolkienBlocks.WOOD_DEADWOOD);
        blockItem(TolkienBlocks.STRIPPED_DEADWOOD_LOG);
        blockItem(TolkienBlocks.STRIPPED_DEADWOOD_WOOD);
        blockItem(TolkienBlocks.STAIRS_DEADWOOD);
        blockItem(TolkienBlocks.SLAB_DEADWOOD);
        blockItem(TolkienBlocks.PRESSURE_PLATE_DEADWOOD);
        blockItem(TolkienBlocks.FENCE_GATE_DEADWOOD);
        blockItem(TolkienBlocks.TRAPDOOR_DEADWOOD, "_bottom");
        blockItem(TolkienBlocks.BARREL_DEADWOOD);

            // Dwarven Maple
        logBlock((RotatedPillarBlock)TolkienBlocks.LOG_DWARVEN_MAPLE.get());
        logBlock((RotatedPillarBlock)TolkienBlocks.WOOD_DWARVEN_MAPLE.get());
        logBlock((RotatedPillarBlock)TolkienBlocks.STRIPPED_DWARVEN_MAPLE_LOG.get());
        logBlock((RotatedPillarBlock)TolkienBlocks.STRIPPED_DWARVEN_MAPLE_WOOD.get());
        blockWithItem(TolkienBlocks.PLANKS_DWARVEN_MAPLE);
        leavesBlock(TolkienBlocks.LEAVES_DWARVEN_MAPLE);
        singleBlockBoilerPlate(TolkienBlocks.HARDENED_LEAVES_DWARVEN_MAPLE.get(), "block/leaves", m -> m.texture("all", "block/leaves_dwarven_maple"));
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_DWARVEN_MAPLE.get()), blockTexture(TolkienBlocks.PLANKS_DWARVEN_MAPLE.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_DWARVEN_MAPLE.get()), blockTexture(TolkienBlocks.PLANKS_DWARVEN_MAPLE.get()), blockTexture(TolkienBlocks.PLANKS_DWARVEN_MAPLE.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_DWARVEN_MAPLE.get()), blockTexture(TolkienBlocks.PLANKS_DWARVEN_MAPLE.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.DWARVEN_MAPLE_BUTTON.get()), blockTexture(TolkienBlocks.PLANKS_DWARVEN_MAPLE.get()));
        fenceBlock(((FenceBlock) TolkienBlocks.FENCE_DWARVEN_MAPLE.get()), blockTexture(TolkienBlocks.PLANKS_DWARVEN_MAPLE.get()));
        fenceGateBlock(((FenceGateBlock) TolkienBlocks.FENCE_GATE_DWARVEN_MAPLE.get()), blockTexture(TolkienBlocks.PLANKS_DWARVEN_MAPLE.get()));
        doorBlockWithRenderType(((DoorBlock) TolkienBlocks.DOOR_DWARVEN_MAPLE.get()), modLoc("block/door_dwarven_maple_bottom"), modLoc("block/door_dwarven_maple_top"), "cutout");
        trapdoorBlockWithRenderType(((TrapDoorBlock) TolkienBlocks.TRAPDOOR_DWARVEN_MAPLE.get()), modLoc("block/trapdoor_dwarven_maple"), true, "cutout");
        torchBlock(TolkienBlocks.TORCH_DWARVEN_MAPLE, TolkienBlocks.WALL_TORCH_DWARVEN_MAPLE);
        ModelFile barrelDwarvenMaple = models().cubeBottomTop("barrel_dwarven_maple", modLoc("block/barrel/barrel_dwarven_maple_side"), modLoc("block/barrel/barrel_dwarven_maple_bottom"), modLoc("block/barrel/barrel_dwarven_maple_top"));
        ModelFile barrelDwarvenMapleOpen = models().cubeBottomTop("barrel_dwarven_maple_open", modLoc("block/barrel/barrel_dwarven_maple_side"), modLoc("block/barrel/barrel_dwarven_maple_bottom"), modLoc("block/barrel/barrel_dwarven_maple_top_open"));
        directionalBlock(TolkienBlocks.BARREL_DWARVEN_MAPLE.get(), state -> state.getValue(BarrelBlock.OPEN) ? barrelDwarvenMapleOpen : barrelDwarvenMaple, 180);
        sign(TolkienBlocks.DWARVEN_MAPLE_SIGN, TolkienBlocks.DWARVEN_MAPLE_WALL_SIGN, "planks_dwarven_maple");
        hangingSign(TolkienBlocks.DWARVEN_MAPLE_HANGING_SIGN, TolkienBlocks.DWARVEN_MAPLE_HANGING_WALL_SIGN, "stripped_log_dwarven_maple");
        ladder(TolkienBlocks.LADDER_DWARVEN_MAPLE, TolkienBlocks.PLANKS_DWARVEN_MAPLE);
        shelfBlock(TolkienBlocks.SHELF_DWARVEN_MAPLE, "dwarven_maple");

        blockItem(TolkienBlocks.TORCH_DWARVEN_MAPLE);
        hardenedLeavesBlock(TolkienBlocks.HARDENED_LEAVES_DWARVEN_MAPLE);
        blockItem(TolkienBlocks.WALL_TORCH_DWARVEN_MAPLE);
        blockItem(TolkienBlocks.LOG_DWARVEN_MAPLE);
        blockItem(TolkienBlocks.WOOD_DWARVEN_MAPLE);
        blockItem(TolkienBlocks.STRIPPED_DWARVEN_MAPLE_LOG);
        blockItem(TolkienBlocks.STRIPPED_DWARVEN_MAPLE_WOOD);
        blockItem(TolkienBlocks.STAIRS_DWARVEN_MAPLE);
        blockItem(TolkienBlocks.SLAB_DWARVEN_MAPLE);
        blockItem(TolkienBlocks.PRESSURE_PLATE_DWARVEN_MAPLE);
        blockItem(TolkienBlocks.FENCE_GATE_DWARVEN_MAPLE);
        blockItem(TolkienBlocks.TRAPDOOR_DWARVEN_MAPLE, "_bottom");
        blockItem(TolkienBlocks.BARREL_DWARVEN_MAPLE);

            // Darkstone
        blockWithItem(TolkienBlocks.DARK_STONE);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_DARK_STONE.get()), blockTexture(TolkienBlocks.DARK_STONE.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_DARK_STONE.get()), blockTexture(TolkienBlocks.DARK_STONE.get()), blockTexture(TolkienBlocks.DARK_STONE.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_DARK_STONE.get()), blockTexture(TolkienBlocks.DARK_STONE.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.DARK_STONE_BUTTON.get()), blockTexture(TolkienBlocks.DARK_STONE.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_DARK_STONE.get()), blockTexture(TolkienBlocks.DARK_STONE.get()));
        blockWithItem(TolkienBlocks.MOSSY_COBBLED_DARK_STONE);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_MOSSY_COBBLED_DARK_STONE.get()), blockTexture(TolkienBlocks.MOSSY_COBBLED_DARK_STONE.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_MOSSY_COBBLED_DARK_STONE.get()), blockTexture(TolkienBlocks.MOSSY_COBBLED_DARK_STONE.get()), blockTexture(TolkienBlocks.MOSSY_COBBLED_DARK_STONE.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_MOSSY_COBBLED_DARK_STONE.get()), blockTexture(TolkienBlocks.MOSSY_COBBLED_DARK_STONE.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.MOSSY_COBBLED_DARK_STONE_BUTTON.get()), blockTexture(TolkienBlocks.MOSSY_COBBLED_DARK_STONE.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_MOSSY_COBBLED_DARK_STONE.get()), blockTexture(TolkienBlocks.MOSSY_COBBLED_DARK_STONE.get()));
        blockWithItem(TolkienBlocks.CHISELED_DARK_STONE_BRICKS);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_CHISELED_DARK_STONE_BRICKS.get()), blockTexture(TolkienBlocks.CHISELED_DARK_STONE_BRICKS.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_CHISELED_DARK_STONE_BRICKS.get()), blockTexture(TolkienBlocks.CHISELED_DARK_STONE_BRICKS.get()), blockTexture(TolkienBlocks.CHISELED_DARK_STONE_BRICKS.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_CHISELED_DARK_STONE_BRICKS.get()), blockTexture(TolkienBlocks.CHISELED_DARK_STONE_BRICKS.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.CHISELED_DARK_STONE_BRICKS_BUTTON.get()), blockTexture(TolkienBlocks.CHISELED_DARK_STONE_BRICKS.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_CHISELED_DARK_STONE_BRICKS.get()), blockTexture(TolkienBlocks.CHISELED_DARK_STONE_BRICKS.get()));
        blockWithItem(TolkienBlocks.COBBLED_DARK_STONE);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_COBBLED_DARK_STONE.get()), blockTexture(TolkienBlocks.COBBLED_DARK_STONE.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_COBBLED_DARK_STONE.get()), blockTexture(TolkienBlocks.COBBLED_DARK_STONE.get()), blockTexture(TolkienBlocks.COBBLED_DARK_STONE.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_COBBLED_DARK_STONE.get()), blockTexture(TolkienBlocks.COBBLED_DARK_STONE.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.COBBLED_DARK_STONE_BUTTON.get()), blockTexture(TolkienBlocks.COBBLED_DARK_STONE.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_COBBLED_DARK_STONE.get()), blockTexture(TolkienBlocks.COBBLED_DARK_STONE.get()));
        blockWithItem(TolkienBlocks.CRACKED_DARK_STONE_BRICKS);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_CRACKED_DARK_STONE_BRICKS.get()), blockTexture(TolkienBlocks.CRACKED_DARK_STONE_BRICKS.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_CRACKED_DARK_STONE_BRICKS.get()), blockTexture(TolkienBlocks.CRACKED_DARK_STONE_BRICKS.get()), blockTexture(TolkienBlocks.CRACKED_DARK_STONE_BRICKS.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_CRACKED_DARK_STONE_BRICKS.get()), blockTexture(TolkienBlocks.CRACKED_DARK_STONE_BRICKS.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.CRACKED_DARK_STONE_BRICKS_BUTTON.get()), blockTexture(TolkienBlocks.CRACKED_DARK_STONE_BRICKS.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_CRACKED_DARK_STONE_BRICKS.get()), blockTexture(TolkienBlocks.CRACKED_DARK_STONE_BRICKS.get()));
        blockWithItem(TolkienBlocks.DARK_STONE_BRICKS);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_DARK_STONE_BRICKS.get()), blockTexture(TolkienBlocks.DARK_STONE_BRICKS.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_DARK_STONE_BRICKS.get()), blockTexture(TolkienBlocks.DARK_STONE_BRICKS.get()), blockTexture(TolkienBlocks.DARK_STONE_BRICKS.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_DARK_STONE_BRICKS.get()), blockTexture(TolkienBlocks.DARK_STONE_BRICKS.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.DARK_STONE_BRICKS_BUTTON.get()), blockTexture(TolkienBlocks.DARK_STONE_BRICKS.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_DARK_STONE_BRICKS.get()), blockTexture(TolkienBlocks.DARK_STONE_BRICKS.get()));
        blockWithItem(TolkienBlocks.SMOOTH_DARK_STONE);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_SMOOTH_DARK_STONE.get()), blockTexture(TolkienBlocks.SMOOTH_DARK_STONE.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_SMOOTH_DARK_STONE.get()), blockTexture(TolkienBlocks.SMOOTH_DARK_STONE.get()), blockTexture(TolkienBlocks.SMOOTH_DARK_STONE.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_SMOOTH_DARK_STONE.get()), blockTexture(TolkienBlocks.SMOOTH_DARK_STONE.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.SMOOTH_DARK_STONE_BUTTON.get()), blockTexture(TolkienBlocks.SMOOTH_DARK_STONE.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_SMOOTH_DARK_STONE.get()), blockTexture(TolkienBlocks.SMOOTH_DARK_STONE.get()));
        blockWithItem(TolkienBlocks.MOSSY_DARK_STONE_BRICKS);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_MOSSY_DARK_STONE_BRICKS.get()), blockTexture(TolkienBlocks.MOSSY_DARK_STONE_BRICKS.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_MOSSY_DARK_STONE_BRICKS.get()), blockTexture(TolkienBlocks.MOSSY_DARK_STONE_BRICKS.get()), blockTexture(TolkienBlocks.MOSSY_DARK_STONE_BRICKS.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_MOSSY_DARK_STONE_BRICKS.get()), blockTexture(TolkienBlocks.MOSSY_DARK_STONE_BRICKS.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.MOSSY_DARK_STONE_BRICKS_BUTTON.get()), blockTexture(TolkienBlocks.MOSSY_DARK_STONE_BRICKS.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_MOSSY_DARK_STONE_BRICKS.get()), blockTexture(TolkienBlocks.MOSSY_DARK_STONE_BRICKS.get()));

        blockItem(TolkienBlocks.STAIRS_SMOOTH_DARK_STONE);
        blockItem(TolkienBlocks.SLAB_SMOOTH_DARK_STONE);
        blockItem(TolkienBlocks.PRESSURE_PLATE_SMOOTH_DARK_STONE);
        blockItem(TolkienBlocks.STAIRS_DARK_STONE_BRICKS);
        blockItem(TolkienBlocks.SLAB_DARK_STONE_BRICKS);
        blockItem(TolkienBlocks.PRESSURE_PLATE_DARK_STONE_BRICKS);
        blockItem(TolkienBlocks.STAIRS_CRACKED_DARK_STONE_BRICKS);
        blockItem(TolkienBlocks.SLAB_CRACKED_DARK_STONE_BRICKS);
        blockItem(TolkienBlocks.PRESSURE_PLATE_CRACKED_DARK_STONE_BRICKS);
        blockItem(TolkienBlocks.STAIRS_COBBLED_DARK_STONE);
        blockItem(TolkienBlocks.SLAB_COBBLED_DARK_STONE);
        blockItem(TolkienBlocks.PRESSURE_PLATE_COBBLED_DARK_STONE);
        blockItem(TolkienBlocks.STAIRS_DARK_STONE_BRICKS);
        blockItem(TolkienBlocks.SLAB_DARK_STONE_BRICKS);
        blockItem(TolkienBlocks.PRESSURE_PLATE_DARK_STONE_BRICKS);
        blockItem(TolkienBlocks.STAIRS_CHISELED_DARK_STONE_BRICKS);
        blockItem(TolkienBlocks.SLAB_CHISELED_DARK_STONE_BRICKS);
        blockItem(TolkienBlocks.PRESSURE_PLATE_CHISELED_DARK_STONE_BRICKS);
        blockItem(TolkienBlocks.STAIRS_DARK_STONE);
        blockItem(TolkienBlocks.SLAB_DARK_STONE);
        blockItem(TolkienBlocks.PRESSURE_PLATE_DARK_STONE);
        blockItem(TolkienBlocks.STAIRS_MOSSY_COBBLED_DARK_STONE);
        blockItem(TolkienBlocks.SLAB_MOSSY_COBBLED_DARK_STONE);
        blockItem(TolkienBlocks.PRESSURE_PLATE_MOSSY_COBBLED_DARK_STONE);
        blockItem(TolkienBlocks.STAIRS_MOSSY_DARK_STONE_BRICKS);
        blockItem(TolkienBlocks.SLAB_MOSSY_DARK_STONE_BRICKS);
        blockItem(TolkienBlocks.PRESSURE_PLATE_MOSSY_DARK_STONE_BRICKS);

            // Dwarven Stone
        blockWithItem(TolkienBlocks.DWARVEN_STONE);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_DWARVEN_STONE.get()), blockTexture(TolkienBlocks.DWARVEN_STONE.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_DWARVEN_STONE.get()), blockTexture(TolkienBlocks.DWARVEN_STONE.get()), blockTexture(TolkienBlocks.DWARVEN_STONE.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_DWARVEN_STONE.get()), blockTexture(TolkienBlocks.DWARVEN_STONE.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.DWARVEN_STONE_BUTTON.get()), blockTexture(TolkienBlocks.DWARVEN_STONE.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_DWARVEN_STONE.get()), blockTexture(TolkienBlocks.DWARVEN_STONE.get()));
        blockWithItem(TolkienBlocks.MOSSY_DWARVEN_STONE_BRICKS);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_MOSSY_DWARVEN_STONE_BRICKS.get()), blockTexture(TolkienBlocks.MOSSY_DWARVEN_STONE_BRICKS.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_MOSSY_DWARVEN_STONE_BRICKS.get()), blockTexture(TolkienBlocks.MOSSY_DWARVEN_STONE_BRICKS.get()), blockTexture(TolkienBlocks.MOSSY_DWARVEN_STONE_BRICKS.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_MOSSY_DWARVEN_STONE_BRICKS.get()), blockTexture(TolkienBlocks.MOSSY_DWARVEN_STONE_BRICKS.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.MOSSY_DWARVEN_STONE_BRICKS_BUTTON.get()), blockTexture(TolkienBlocks.MOSSY_DWARVEN_STONE_BRICKS.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_MOSSY_DWARVEN_STONE_BRICKS.get()), blockTexture(TolkienBlocks.MOSSY_DWARVEN_STONE_BRICKS.get()));
        blockWithItem(TolkienBlocks.CHISELED_DWARVEN_STONE_BRICKS);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_CHISELED_DWARVEN_STONE_BRICKS.get()), blockTexture(TolkienBlocks.CHISELED_DWARVEN_STONE_BRICKS.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_CHISELED_DWARVEN_STONE_BRICKS.get()), blockTexture(TolkienBlocks.CHISELED_DWARVEN_STONE_BRICKS.get()), blockTexture(TolkienBlocks.CHISELED_DWARVEN_STONE_BRICKS.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_CHISELED_DWARVEN_STONE_BRICKS.get()), blockTexture(TolkienBlocks.CHISELED_DWARVEN_STONE_BRICKS.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.CHISELED_DWARVEN_STONE_BRICKS_BUTTON.get()), blockTexture(TolkienBlocks.CHISELED_DWARVEN_STONE_BRICKS.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_CHISELED_DWARVEN_STONE_BRICKS.get()), blockTexture(TolkienBlocks.CHISELED_DWARVEN_STONE_BRICKS.get()));
        blockWithItem(TolkienBlocks.COBBLED_DWARVEN_STONE);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_COBBLED_DWARVEN_STONE.get()), blockTexture(TolkienBlocks.COBBLED_DWARVEN_STONE.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_COBBLED_DWARVEN_STONE.get()), blockTexture(TolkienBlocks.COBBLED_DWARVEN_STONE.get()), blockTexture(TolkienBlocks.COBBLED_DWARVEN_STONE.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_COBBLED_DWARVEN_STONE.get()), blockTexture(TolkienBlocks.COBBLED_DWARVEN_STONE.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.COBBLED_DWARVEN_STONE_BUTTON.get()), blockTexture(TolkienBlocks.COBBLED_DWARVEN_STONE.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_COBBLED_DWARVEN_STONE.get()), blockTexture(TolkienBlocks.COBBLED_DWARVEN_STONE.get()));
        blockWithItem(TolkienBlocks.CRACKED_DWARVEN_STONE_BRICKS);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_CRACKED_DWARVEN_STONE_BRICKS.get()), blockTexture(TolkienBlocks.CRACKED_DWARVEN_STONE_BRICKS.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_CRACKED_DWARVEN_STONE_BRICKS.get()), blockTexture(TolkienBlocks.CRACKED_DWARVEN_STONE_BRICKS.get()), blockTexture(TolkienBlocks.CRACKED_DWARVEN_STONE_BRICKS.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_CRACKED_DWARVEN_STONE_BRICKS.get()), blockTexture(TolkienBlocks.CRACKED_DWARVEN_STONE_BRICKS.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.CRACKED_DWARVEN_STONE_BRICKS_BUTTON.get()), blockTexture(TolkienBlocks.CRACKED_DWARVEN_STONE_BRICKS.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_CRACKED_DWARVEN_STONE_BRICKS.get()), blockTexture(TolkienBlocks.CRACKED_DWARVEN_STONE_BRICKS.get()));
        blockWithItem(TolkienBlocks.DWARVEN_STONE_BRICKS);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_DWARVEN_STONE_BRICKS.get()), blockTexture(TolkienBlocks.DWARVEN_STONE_BRICKS.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_DWARVEN_STONE_BRICKS.get()), blockTexture(TolkienBlocks.DWARVEN_STONE_BRICKS.get()), blockTexture(TolkienBlocks.DWARVEN_STONE_BRICKS.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_DWARVEN_STONE_BRICKS.get()), blockTexture(TolkienBlocks.DWARVEN_STONE_BRICKS.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.DWARVEN_STONE_BRICKS_BUTTON.get()), blockTexture(TolkienBlocks.DWARVEN_STONE_BRICKS.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_DWARVEN_STONE_BRICKS.get()), blockTexture(TolkienBlocks.DWARVEN_STONE_BRICKS.get()));
        blockWithItem(TolkienBlocks.SMOOTH_DWARVEN_STONE);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_SMOOTH_DWARVEN_STONE.get()), blockTexture(TolkienBlocks.SMOOTH_DWARVEN_STONE.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_SMOOTH_DWARVEN_STONE.get()), blockTexture(TolkienBlocks.SMOOTH_DWARVEN_STONE.get()), blockTexture(TolkienBlocks.SMOOTH_DWARVEN_STONE.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_SMOOTH_DWARVEN_STONE.get()), blockTexture(TolkienBlocks.SMOOTH_DWARVEN_STONE.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.SMOOTH_DWARVEN_STONE_BUTTON.get()), blockTexture(TolkienBlocks.SMOOTH_DWARVEN_STONE.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_SMOOTH_DWARVEN_STONE.get()), blockTexture(TolkienBlocks.SMOOTH_DWARVEN_STONE.get()));
        blockWithItem(TolkienBlocks.MOSSY_COBBLED_DWARVEN_STONE);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_MOSSY_COBBLED_DWARVEN_STONE.get()), blockTexture(TolkienBlocks.MOSSY_COBBLED_DWARVEN_STONE.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_MOSSY_COBBLED_DWARVEN_STONE.get()), blockTexture(TolkienBlocks.MOSSY_COBBLED_DWARVEN_STONE.get()), blockTexture(TolkienBlocks.MOSSY_COBBLED_DWARVEN_STONE.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_MOSSY_COBBLED_DWARVEN_STONE.get()), blockTexture(TolkienBlocks.MOSSY_COBBLED_DWARVEN_STONE.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.MOSSY_COBBLED_DWARVEN_STONE_BUTTON.get()), blockTexture(TolkienBlocks.MOSSY_COBBLED_DWARVEN_STONE.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_MOSSY_COBBLED_DWARVEN_STONE.get()), blockTexture(TolkienBlocks.MOSSY_COBBLED_DWARVEN_STONE.get()));

        blockItem(TolkienBlocks.STAIRS_SMOOTH_DWARVEN_STONE);
        blockItem(TolkienBlocks.SLAB_SMOOTH_DWARVEN_STONE);
        blockItem(TolkienBlocks.PRESSURE_PLATE_SMOOTH_DWARVEN_STONE);
        blockItem(TolkienBlocks.STAIRS_DWARVEN_STONE_BRICKS);
        blockItem(TolkienBlocks.SLAB_DWARVEN_STONE_BRICKS);
        blockItem(TolkienBlocks.PRESSURE_PLATE_DWARVEN_STONE_BRICKS);
        blockItem(TolkienBlocks.STAIRS_CRACKED_DWARVEN_STONE_BRICKS);
        blockItem(TolkienBlocks.SLAB_CRACKED_DWARVEN_STONE_BRICKS);
        blockItem(TolkienBlocks.PRESSURE_PLATE_CRACKED_DWARVEN_STONE_BRICKS);
        blockItem(TolkienBlocks.STAIRS_COBBLED_DWARVEN_STONE);
        blockItem(TolkienBlocks.SLAB_COBBLED_DWARVEN_STONE);
        blockItem(TolkienBlocks.PRESSURE_PLATE_COBBLED_DWARVEN_STONE);
        blockItem(TolkienBlocks.STAIRS_DWARVEN_STONE_BRICKS);
        blockItem(TolkienBlocks.SLAB_DWARVEN_STONE_BRICKS);
        blockItem(TolkienBlocks.PRESSURE_PLATE_DWARVEN_STONE_BRICKS);
        blockItem(TolkienBlocks.STAIRS_CHISELED_DWARVEN_STONE_BRICKS);
        blockItem(TolkienBlocks.SLAB_CHISELED_DWARVEN_STONE_BRICKS);
        blockItem(TolkienBlocks.PRESSURE_PLATE_CHISELED_DWARVEN_STONE_BRICKS);
        blockItem(TolkienBlocks.STAIRS_DWARVEN_STONE);
        blockItem(TolkienBlocks.SLAB_DWARVEN_STONE);
        blockItem(TolkienBlocks.PRESSURE_PLATE_DWARVEN_STONE);
        blockItem(TolkienBlocks.STAIRS_MOSSY_DWARVEN_STONE_BRICKS);
        blockItem(TolkienBlocks.SLAB_MOSSY_DWARVEN_STONE_BRICKS);
        blockItem(TolkienBlocks.PRESSURE_PLATE_MOSSY_DWARVEN_STONE_BRICKS);
        blockItem(TolkienBlocks.STAIRS_MOSSY_COBBLED_DWARVEN_STONE);
        blockItem(TolkienBlocks.SLAB_MOSSY_COBBLED_DWARVEN_STONE);
        blockItem(TolkienBlocks.PRESSURE_PLATE_MOSSY_COBBLED_DWARVEN_STONE);

            // Elven Marble
        blockWithItem(TolkienBlocks.ELVEN_MARBLE);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_ELVEN_MARBLE.get()), blockTexture(TolkienBlocks.ELVEN_MARBLE.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_ELVEN_MARBLE.get()), blockTexture(TolkienBlocks.ELVEN_MARBLE.get()), blockTexture(TolkienBlocks.ELVEN_MARBLE.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_ELVEN_MARBLE.get()), blockTexture(TolkienBlocks.ELVEN_MARBLE.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.ELVEN_MARBLE_BUTTON.get()), blockTexture(TolkienBlocks.ELVEN_MARBLE.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_ELVEN_MARBLE.get()), blockTexture(TolkienBlocks.ELVEN_MARBLE.get()));
        blockWithItem(TolkienBlocks.CHISELED_ELVEN_MARBLE_BRICKS);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_CHISELED_ELVEN_MARBLE_BRICKS.get()), blockTexture(TolkienBlocks.CHISELED_ELVEN_MARBLE_BRICKS.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_CHISELED_ELVEN_MARBLE_BRICKS.get()), blockTexture(TolkienBlocks.CHISELED_ELVEN_MARBLE_BRICKS.get()), blockTexture(TolkienBlocks.CHISELED_ELVEN_MARBLE_BRICKS.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_CHISELED_ELVEN_MARBLE_BRICKS.get()), blockTexture(TolkienBlocks.CHISELED_ELVEN_MARBLE_BRICKS.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.CHISELED_ELVEN_MARBLE_BRICKS_BUTTON.get()), blockTexture(TolkienBlocks.CHISELED_ELVEN_MARBLE_BRICKS.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_CHISELED_ELVEN_MARBLE_BRICKS.get()), blockTexture(TolkienBlocks.CHISELED_ELVEN_MARBLE_BRICKS.get()));
        blockWithItem(TolkienBlocks.COBBLED_ELVEN_MARBLE);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_COBBLED_ELVEN_MARBLE.get()), blockTexture(TolkienBlocks.COBBLED_ELVEN_MARBLE.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_COBBLED_ELVEN_MARBLE.get()), blockTexture(TolkienBlocks.COBBLED_ELVEN_MARBLE.get()), blockTexture(TolkienBlocks.COBBLED_ELVEN_MARBLE.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_COBBLED_ELVEN_MARBLE.get()), blockTexture(TolkienBlocks.COBBLED_ELVEN_MARBLE.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.COBBLED_ELVEN_MARBLE_BUTTON.get()), blockTexture(TolkienBlocks.COBBLED_ELVEN_MARBLE.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_COBBLED_ELVEN_MARBLE.get()), blockTexture(TolkienBlocks.COBBLED_ELVEN_MARBLE.get()));
        blockWithItem(TolkienBlocks.CRACKED_ELVEN_MARBLE_BRICKS);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_CRACKED_ELVEN_MARBLE_BRICKS.get()), blockTexture(TolkienBlocks.CRACKED_ELVEN_MARBLE_BRICKS.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_CRACKED_ELVEN_MARBLE_BRICKS.get()), blockTexture(TolkienBlocks.CRACKED_ELVEN_MARBLE_BRICKS.get()), blockTexture(TolkienBlocks.CRACKED_ELVEN_MARBLE_BRICKS.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_CRACKED_ELVEN_MARBLE_BRICKS.get()), blockTexture(TolkienBlocks.CRACKED_ELVEN_MARBLE_BRICKS.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.CRACKED_ELVEN_MARBLE_BRICKS_BUTTON.get()), blockTexture(TolkienBlocks.CRACKED_ELVEN_MARBLE_BRICKS.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_CRACKED_ELVEN_MARBLE_BRICKS.get()), blockTexture(TolkienBlocks.CRACKED_ELVEN_MARBLE_BRICKS.get()));
        blockWithItem(TolkienBlocks.ELVEN_MARBLE_BRICKS);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_ELVEN_MARBLE_BRICKS.get()), blockTexture(TolkienBlocks.ELVEN_MARBLE_BRICKS.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_ELVEN_MARBLE_BRICKS.get()), blockTexture(TolkienBlocks.ELVEN_MARBLE_BRICKS.get()), blockTexture(TolkienBlocks.ELVEN_MARBLE_BRICKS.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_ELVEN_MARBLE_BRICKS.get()), blockTexture(TolkienBlocks.ELVEN_MARBLE_BRICKS.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.ELVEN_MARBLE_BRICKS_BUTTON.get()), blockTexture(TolkienBlocks.ELVEN_MARBLE_BRICKS.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_ELVEN_MARBLE_BRICKS.get()), blockTexture(TolkienBlocks.ELVEN_MARBLE_BRICKS.get()));
        blockWithItem(TolkienBlocks.SMOOTH_ELVEN_MARBLE);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_SMOOTH_ELVEN_MARBLE.get()), blockTexture(TolkienBlocks.SMOOTH_ELVEN_MARBLE.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_SMOOTH_ELVEN_MARBLE.get()), blockTexture(TolkienBlocks.SMOOTH_ELVEN_MARBLE.get()), blockTexture(TolkienBlocks.SMOOTH_ELVEN_MARBLE.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_SMOOTH_ELVEN_MARBLE.get()), blockTexture(TolkienBlocks.SMOOTH_ELVEN_MARBLE.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.SMOOTH_ELVEN_MARBLE_BUTTON.get()), blockTexture(TolkienBlocks.SMOOTH_ELVEN_MARBLE.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_SMOOTH_ELVEN_MARBLE.get()), blockTexture(TolkienBlocks.SMOOTH_ELVEN_MARBLE.get()));
        blockWithItem(TolkienBlocks.MOSSY_ELVEN_MARBLE_BRICKS);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_MOSSY_ELVEN_MARBLE_BRICKS.get()), blockTexture(TolkienBlocks.MOSSY_ELVEN_MARBLE_BRICKS.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_MOSSY_ELVEN_MARBLE_BRICKS.get()), blockTexture(TolkienBlocks.MOSSY_ELVEN_MARBLE_BRICKS.get()), blockTexture(TolkienBlocks.MOSSY_ELVEN_MARBLE_BRICKS.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_MOSSY_ELVEN_MARBLE_BRICKS.get()), blockTexture(TolkienBlocks.MOSSY_ELVEN_MARBLE_BRICKS.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.MOSSY_ELVEN_MARBLE_BRICKS_BUTTON.get()), blockTexture(TolkienBlocks.MOSSY_ELVEN_MARBLE_BRICKS.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_MOSSY_ELVEN_MARBLE_BRICKS.get()), blockTexture(TolkienBlocks.MOSSY_ELVEN_MARBLE_BRICKS.get()));
        blockWithItem(TolkienBlocks.MOSSY_COBBLED_ELVEN_MARBLE);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_MOSSY_COBBLED_ELVEN_MARBLE.get()), blockTexture(TolkienBlocks.MOSSY_COBBLED_ELVEN_MARBLE.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_MOSSY_COBBLED_ELVEN_MARBLE.get()), blockTexture(TolkienBlocks.MOSSY_COBBLED_ELVEN_MARBLE.get()), blockTexture(TolkienBlocks.MOSSY_COBBLED_ELVEN_MARBLE.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_MOSSY_COBBLED_ELVEN_MARBLE.get()), blockTexture(TolkienBlocks.MOSSY_COBBLED_ELVEN_MARBLE.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.MOSSY_COBBLED_ELVEN_MARBLE_BUTTON.get()), blockTexture(TolkienBlocks.MOSSY_COBBLED_ELVEN_MARBLE.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_MOSSY_COBBLED_ELVEN_MARBLE.get()), blockTexture(TolkienBlocks.MOSSY_COBBLED_ELVEN_MARBLE.get()));

        blockItem(TolkienBlocks.STAIRS_SMOOTH_ELVEN_MARBLE);
        blockItem(TolkienBlocks.SLAB_SMOOTH_ELVEN_MARBLE);
        blockItem(TolkienBlocks.PRESSURE_PLATE_SMOOTH_ELVEN_MARBLE);
        blockItem(TolkienBlocks.STAIRS_ELVEN_MARBLE_BRICKS);
        blockItem(TolkienBlocks.SLAB_ELVEN_MARBLE_BRICKS);
        blockItem(TolkienBlocks.PRESSURE_PLATE_ELVEN_MARBLE_BRICKS);
        blockItem(TolkienBlocks.STAIRS_CRACKED_ELVEN_MARBLE_BRICKS);
        blockItem(TolkienBlocks.SLAB_CRACKED_ELVEN_MARBLE_BRICKS);
        blockItem(TolkienBlocks.PRESSURE_PLATE_CRACKED_ELVEN_MARBLE_BRICKS);
        blockItem(TolkienBlocks.STAIRS_COBBLED_ELVEN_MARBLE);
        blockItem(TolkienBlocks.SLAB_COBBLED_ELVEN_MARBLE);
        blockItem(TolkienBlocks.PRESSURE_PLATE_COBBLED_ELVEN_MARBLE);
        blockItem(TolkienBlocks.STAIRS_ELVEN_MARBLE_BRICKS);
        blockItem(TolkienBlocks.SLAB_ELVEN_MARBLE_BRICKS);
        blockItem(TolkienBlocks.PRESSURE_PLATE_ELVEN_MARBLE_BRICKS);
        blockItem(TolkienBlocks.STAIRS_CHISELED_ELVEN_MARBLE_BRICKS);
        blockItem(TolkienBlocks.SLAB_CHISELED_ELVEN_MARBLE_BRICKS);
        blockItem(TolkienBlocks.PRESSURE_PLATE_CHISELED_ELVEN_MARBLE_BRICKS);
        blockItem(TolkienBlocks.STAIRS_ELVEN_MARBLE);
        blockItem(TolkienBlocks.SLAB_ELVEN_MARBLE);
        blockItem(TolkienBlocks.PRESSURE_PLATE_ELVEN_MARBLE);
        blockItem(TolkienBlocks.STAIRS_MOSSY_ELVEN_MARBLE_BRICKS);
        blockItem(TolkienBlocks.SLAB_MOSSY_ELVEN_MARBLE_BRICKS);
        blockItem(TolkienBlocks.PRESSURE_PLATE_MOSSY_ELVEN_MARBLE_BRICKS);
        blockItem(TolkienBlocks.STAIRS_MOSSY_COBBLED_ELVEN_MARBLE);
        blockItem(TolkienBlocks.SLAB_MOSSY_COBBLED_ELVEN_MARBLE);
        blockItem(TolkienBlocks.PRESSURE_PLATE_MOSSY_COBBLED_ELVEN_MARBLE);

            // Iron Stone
        blockWithItem(TolkienBlocks.IRON_STONE);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_IRON_STONE.get()), blockTexture(TolkienBlocks.IRON_STONE.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_IRON_STONE.get()), blockTexture(TolkienBlocks.IRON_STONE.get()), blockTexture(TolkienBlocks.IRON_STONE.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_IRON_STONE.get()), blockTexture(TolkienBlocks.IRON_STONE.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.IRON_STONE_BUTTON.get()), blockTexture(TolkienBlocks.IRON_STONE.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_IRON_STONE.get()), blockTexture(TolkienBlocks.IRON_STONE.get()));
        blockWithItem(TolkienBlocks.CHISELED_IRON_STONE_BRICKS);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_CHISELED_IRON_STONE_BRICKS.get()), blockTexture(TolkienBlocks.CHISELED_IRON_STONE_BRICKS.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_CHISELED_IRON_STONE_BRICKS.get()), blockTexture(TolkienBlocks.CHISELED_IRON_STONE_BRICKS.get()), blockTexture(TolkienBlocks.CHISELED_IRON_STONE_BRICKS.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_CHISELED_IRON_STONE_BRICKS.get()), blockTexture(TolkienBlocks.CHISELED_IRON_STONE_BRICKS.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.CHISELED_IRON_STONE_BRICKS_BUTTON.get()), blockTexture(TolkienBlocks.CHISELED_IRON_STONE_BRICKS.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_CHISELED_IRON_STONE_BRICKS.get()), blockTexture(TolkienBlocks.CHISELED_IRON_STONE_BRICKS.get()));
        blockWithItem(TolkienBlocks.COBBLED_IRON_STONE);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_COBBLED_IRON_STONE.get()), blockTexture(TolkienBlocks.COBBLED_IRON_STONE.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_COBBLED_IRON_STONE.get()), blockTexture(TolkienBlocks.COBBLED_IRON_STONE.get()), blockTexture(TolkienBlocks.COBBLED_IRON_STONE.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_COBBLED_IRON_STONE.get()), blockTexture(TolkienBlocks.COBBLED_IRON_STONE.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.COBBLED_IRON_STONE_BUTTON.get()), blockTexture(TolkienBlocks.COBBLED_IRON_STONE.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_COBBLED_IRON_STONE.get()), blockTexture(TolkienBlocks.COBBLED_IRON_STONE.get()));
        blockWithItem(TolkienBlocks.CRACKED_IRON_STONE_BRICKS);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_CRACKED_IRON_STONE_BRICKS.get()), blockTexture(TolkienBlocks.CRACKED_IRON_STONE_BRICKS.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_CRACKED_IRON_STONE_BRICKS.get()), blockTexture(TolkienBlocks.CRACKED_IRON_STONE_BRICKS.get()), blockTexture(TolkienBlocks.CRACKED_IRON_STONE_BRICKS.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_CRACKED_IRON_STONE_BRICKS.get()), blockTexture(TolkienBlocks.CRACKED_IRON_STONE_BRICKS.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.CRACKED_IRON_STONE_BRICKS_BUTTON.get()), blockTexture(TolkienBlocks.CRACKED_IRON_STONE_BRICKS.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_CRACKED_IRON_STONE_BRICKS.get()), blockTexture(TolkienBlocks.CRACKED_IRON_STONE_BRICKS.get()));
        blockWithItem(TolkienBlocks.IRON_STONE_BRICKS);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_IRON_STONE_BRICKS.get()), blockTexture(TolkienBlocks.IRON_STONE_BRICKS.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_IRON_STONE_BRICKS.get()), blockTexture(TolkienBlocks.IRON_STONE_BRICKS.get()), blockTexture(TolkienBlocks.IRON_STONE_BRICKS.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_IRON_STONE_BRICKS.get()), blockTexture(TolkienBlocks.IRON_STONE_BRICKS.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.IRON_STONE_BRICKS_BUTTON.get()), blockTexture(TolkienBlocks.IRON_STONE_BRICKS.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_IRON_STONE_BRICKS.get()), blockTexture(TolkienBlocks.IRON_STONE_BRICKS.get()));
        blockWithItem(TolkienBlocks.SMOOTH_IRON_STONE);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_SMOOTH_IRON_STONE.get()), blockTexture(TolkienBlocks.SMOOTH_IRON_STONE.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_SMOOTH_IRON_STONE.get()), blockTexture(TolkienBlocks.SMOOTH_IRON_STONE.get()), blockTexture(TolkienBlocks.SMOOTH_IRON_STONE.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_SMOOTH_IRON_STONE.get()), blockTexture(TolkienBlocks.SMOOTH_IRON_STONE.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.SMOOTH_IRON_STONE_BUTTON.get()), blockTexture(TolkienBlocks.SMOOTH_IRON_STONE.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_SMOOTH_IRON_STONE.get()), blockTexture(TolkienBlocks.SMOOTH_IRON_STONE.get()));
        blockWithItem(TolkienBlocks.MOSSY_IRON_STONE_BRICKS);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_MOSSY_IRON_STONE_BRICKS.get()), blockTexture(TolkienBlocks.MOSSY_IRON_STONE_BRICKS.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_MOSSY_IRON_STONE_BRICKS.get()), blockTexture(TolkienBlocks.MOSSY_IRON_STONE_BRICKS.get()), blockTexture(TolkienBlocks.MOSSY_IRON_STONE_BRICKS.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_MOSSY_IRON_STONE_BRICKS.get()), blockTexture(TolkienBlocks.MOSSY_IRON_STONE_BRICKS.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.MOSSY_IRON_STONE_BRICKS_BUTTON.get()), blockTexture(TolkienBlocks.MOSSY_IRON_STONE_BRICKS.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_MOSSY_IRON_STONE_BRICKS.get()), blockTexture(TolkienBlocks.MOSSY_IRON_STONE_BRICKS.get()));
        blockWithItem(TolkienBlocks.MOSSY_COBBLED_IRON_STONE);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_MOSSY_COBBLED_IRON_STONE.get()), blockTexture(TolkienBlocks.MOSSY_COBBLED_IRON_STONE.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_MOSSY_COBBLED_IRON_STONE.get()), blockTexture(TolkienBlocks.MOSSY_COBBLED_IRON_STONE.get()), blockTexture(TolkienBlocks.MOSSY_COBBLED_IRON_STONE.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_MOSSY_COBBLED_IRON_STONE.get()), blockTexture(TolkienBlocks.MOSSY_COBBLED_IRON_STONE.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.MOSSY_COBBLED_IRON_STONE_BUTTON.get()), blockTexture(TolkienBlocks.MOSSY_COBBLED_IRON_STONE.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_MOSSY_COBBLED_IRON_STONE.get()), blockTexture(TolkienBlocks.MOSSY_COBBLED_IRON_STONE.get()));

        blockItem(TolkienBlocks.STAIRS_SMOOTH_IRON_STONE);
        blockItem(TolkienBlocks.SLAB_SMOOTH_IRON_STONE);
        blockItem(TolkienBlocks.PRESSURE_PLATE_SMOOTH_IRON_STONE);
        blockItem(TolkienBlocks.STAIRS_IRON_STONE_BRICKS);
        blockItem(TolkienBlocks.SLAB_IRON_STONE_BRICKS);
        blockItem(TolkienBlocks.PRESSURE_PLATE_IRON_STONE_BRICKS);
        blockItem(TolkienBlocks.STAIRS_CRACKED_IRON_STONE_BRICKS);
        blockItem(TolkienBlocks.SLAB_CRACKED_IRON_STONE_BRICKS);
        blockItem(TolkienBlocks.PRESSURE_PLATE_CRACKED_IRON_STONE_BRICKS);
        blockItem(TolkienBlocks.STAIRS_COBBLED_IRON_STONE);
        blockItem(TolkienBlocks.SLAB_COBBLED_IRON_STONE);
        blockItem(TolkienBlocks.PRESSURE_PLATE_COBBLED_IRON_STONE);
        blockItem(TolkienBlocks.STAIRS_IRON_STONE_BRICKS);
        blockItem(TolkienBlocks.SLAB_IRON_STONE_BRICKS);
        blockItem(TolkienBlocks.PRESSURE_PLATE_IRON_STONE_BRICKS);
        blockItem(TolkienBlocks.STAIRS_CHISELED_IRON_STONE_BRICKS);
        blockItem(TolkienBlocks.SLAB_CHISELED_IRON_STONE_BRICKS);
        blockItem(TolkienBlocks.PRESSURE_PLATE_CHISELED_IRON_STONE_BRICKS);
        blockItem(TolkienBlocks.STAIRS_IRON_STONE);
        blockItem(TolkienBlocks.SLAB_IRON_STONE);
        blockItem(TolkienBlocks.PRESSURE_PLATE_IRON_STONE);
        blockItem(TolkienBlocks.STAIRS_MOSSY_IRON_STONE_BRICKS);
        blockItem(TolkienBlocks.SLAB_MOSSY_IRON_STONE_BRICKS);
        blockItem(TolkienBlocks.PRESSURE_PLATE_MOSSY_IRON_STONE_BRICKS);
        blockItem(TolkienBlocks.STAIRS_MOSSY_COBBLED_IRON_STONE);
        blockItem(TolkienBlocks.SLAB_MOSSY_COBBLED_IRON_STONE);
        blockItem(TolkienBlocks.PRESSURE_PLATE_MOSSY_COBBLED_IRON_STONE);

            // Angainor
        blockWithItem(TolkienBlocks.ANGAINOR);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_ANGAINOR.get()), blockTexture(TolkienBlocks.ANGAINOR.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_ANGAINOR.get()), blockTexture(TolkienBlocks.ANGAINOR.get()), blockTexture(TolkienBlocks.ANGAINOR.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_ANGAINOR.get()), blockTexture(TolkienBlocks.ANGAINOR.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.ANGAINOR_BUTTON.get()), blockTexture(TolkienBlocks.ANGAINOR.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_ANGAINOR.get()), blockTexture(TolkienBlocks.ANGAINOR.get()));
        blockWithItem(TolkienBlocks.CHISELED_ANGAINOR_BRICKS);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_CHISELED_ANGAINOR_BRICKS.get()), blockTexture(TolkienBlocks.CHISELED_ANGAINOR_BRICKS.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_CHISELED_ANGAINOR_BRICKS.get()), blockTexture(TolkienBlocks.CHISELED_ANGAINOR_BRICKS.get()), blockTexture(TolkienBlocks.CHISELED_ANGAINOR_BRICKS.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_CHISELED_ANGAINOR_BRICKS.get()), blockTexture(TolkienBlocks.CHISELED_ANGAINOR_BRICKS.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.CHISELED_ANGAINOR_BRICKS_BUTTON.get()), blockTexture(TolkienBlocks.CHISELED_ANGAINOR_BRICKS.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_CHISELED_ANGAINOR_BRICKS.get()), blockTexture(TolkienBlocks.CHISELED_ANGAINOR_BRICKS.get()));
        blockWithItem(TolkienBlocks.COBBLED_ANGAINOR);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_COBBLED_ANGAINOR.get()), blockTexture(TolkienBlocks.COBBLED_ANGAINOR.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_COBBLED_ANGAINOR.get()), blockTexture(TolkienBlocks.COBBLED_ANGAINOR.get()), blockTexture(TolkienBlocks.COBBLED_ANGAINOR.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_COBBLED_ANGAINOR.get()), blockTexture(TolkienBlocks.COBBLED_ANGAINOR.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.COBBLED_ANGAINOR_BUTTON.get()), blockTexture(TolkienBlocks.COBBLED_ANGAINOR.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_COBBLED_ANGAINOR.get()), blockTexture(TolkienBlocks.COBBLED_ANGAINOR.get()));
        blockWithItem(TolkienBlocks.CRACKED_ANGAINOR_BRICKS);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_CRACKED_ANGAINOR_BRICKS.get()), blockTexture(TolkienBlocks.CRACKED_ANGAINOR_BRICKS.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_CRACKED_ANGAINOR_BRICKS.get()), blockTexture(TolkienBlocks.CRACKED_ANGAINOR_BRICKS.get()), blockTexture(TolkienBlocks.CRACKED_ANGAINOR_BRICKS.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_CRACKED_ANGAINOR_BRICKS.get()), blockTexture(TolkienBlocks.CRACKED_ANGAINOR_BRICKS.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.CRACKED_ANGAINOR_BRICKS_BUTTON.get()), blockTexture(TolkienBlocks.CRACKED_ANGAINOR_BRICKS.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_CRACKED_ANGAINOR_BRICKS.get()), blockTexture(TolkienBlocks.CRACKED_ANGAINOR_BRICKS.get()));
        blockWithItem(TolkienBlocks.ANGAINOR_BRICKS);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_ANGAINOR_BRICKS.get()), blockTexture(TolkienBlocks.ANGAINOR_BRICKS.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_ANGAINOR_BRICKS.get()), blockTexture(TolkienBlocks.ANGAINOR_BRICKS.get()), blockTexture(TolkienBlocks.ANGAINOR_BRICKS.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_ANGAINOR_BRICKS.get()), blockTexture(TolkienBlocks.ANGAINOR_BRICKS.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.ANGAINOR_BRICKS_BUTTON.get()), blockTexture(TolkienBlocks.ANGAINOR_BRICKS.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_ANGAINOR_BRICKS.get()), blockTexture(TolkienBlocks.ANGAINOR_BRICKS.get()));
        blockWithItem(TolkienBlocks.SMOOTH_ANGAINOR);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_SMOOTH_ANGAINOR.get()), blockTexture(TolkienBlocks.SMOOTH_ANGAINOR.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_SMOOTH_ANGAINOR.get()), blockTexture(TolkienBlocks.SMOOTH_ANGAINOR.get()), blockTexture(TolkienBlocks.SMOOTH_ANGAINOR.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_SMOOTH_ANGAINOR.get()), blockTexture(TolkienBlocks.SMOOTH_ANGAINOR.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.SMOOTH_ANGAINOR_BUTTON.get()), blockTexture(TolkienBlocks.SMOOTH_ANGAINOR.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_SMOOTH_ANGAINOR.get()), blockTexture(TolkienBlocks.SMOOTH_ANGAINOR.get()));
        blockWithItem(TolkienBlocks.MOSSY_ANGAINOR_BRICKS);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_MOSSY_ANGAINOR_BRICKS.get()), blockTexture(TolkienBlocks.MOSSY_ANGAINOR_BRICKS.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_MOSSY_ANGAINOR_BRICKS.get()), blockTexture(TolkienBlocks.MOSSY_ANGAINOR_BRICKS.get()), blockTexture(TolkienBlocks.MOSSY_ANGAINOR_BRICKS.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_MOSSY_ANGAINOR_BRICKS.get()), blockTexture(TolkienBlocks.MOSSY_ANGAINOR_BRICKS.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.MOSSY_ANGAINOR_BRICKS_BUTTON.get()), blockTexture(TolkienBlocks.MOSSY_ANGAINOR_BRICKS.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_MOSSY_ANGAINOR_BRICKS.get()), blockTexture(TolkienBlocks.MOSSY_ANGAINOR_BRICKS.get()));
        blockWithItem(TolkienBlocks.MOSSY_COBBLED_ANGAINOR);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_MOSSY_COBBLED_ANGAINOR.get()), blockTexture(TolkienBlocks.MOSSY_COBBLED_ANGAINOR.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_MOSSY_COBBLED_ANGAINOR.get()), blockTexture(TolkienBlocks.MOSSY_COBBLED_ANGAINOR.get()), blockTexture(TolkienBlocks.MOSSY_COBBLED_ANGAINOR.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_MOSSY_COBBLED_ANGAINOR.get()), blockTexture(TolkienBlocks.MOSSY_COBBLED_ANGAINOR.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.MOSSY_COBBLED_ANGAINOR_BUTTON.get()), blockTexture(TolkienBlocks.MOSSY_COBBLED_ANGAINOR.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_MOSSY_COBBLED_ANGAINOR.get()), blockTexture(TolkienBlocks.MOSSY_COBBLED_ANGAINOR.get()));

        blockItem(TolkienBlocks.STAIRS_SMOOTH_ANGAINOR);
        blockItem(TolkienBlocks.SLAB_SMOOTH_ANGAINOR);
        blockItem(TolkienBlocks.PRESSURE_PLATE_SMOOTH_ANGAINOR);
        blockItem(TolkienBlocks.STAIRS_ANGAINOR_BRICKS);
        blockItem(TolkienBlocks.SLAB_ANGAINOR_BRICKS);
        blockItem(TolkienBlocks.PRESSURE_PLATE_ANGAINOR_BRICKS);
        blockItem(TolkienBlocks.STAIRS_CRACKED_ANGAINOR_BRICKS);
        blockItem(TolkienBlocks.SLAB_CRACKED_ANGAINOR_BRICKS);
        blockItem(TolkienBlocks.PRESSURE_PLATE_CRACKED_ANGAINOR_BRICKS);
        blockItem(TolkienBlocks.STAIRS_COBBLED_ANGAINOR);
        blockItem(TolkienBlocks.SLAB_COBBLED_ANGAINOR);
        blockItem(TolkienBlocks.PRESSURE_PLATE_COBBLED_ANGAINOR);
        blockItem(TolkienBlocks.STAIRS_ANGAINOR_BRICKS);
        blockItem(TolkienBlocks.SLAB_ANGAINOR_BRICKS);
        blockItem(TolkienBlocks.PRESSURE_PLATE_ANGAINOR_BRICKS);
        blockItem(TolkienBlocks.STAIRS_CHISELED_ANGAINOR_BRICKS);
        blockItem(TolkienBlocks.SLAB_CHISELED_ANGAINOR_BRICKS);
        blockItem(TolkienBlocks.PRESSURE_PLATE_CHISELED_ANGAINOR_BRICKS);
        blockItem(TolkienBlocks.STAIRS_ANGAINOR);
        blockItem(TolkienBlocks.SLAB_ANGAINOR);
        blockItem(TolkienBlocks.PRESSURE_PLATE_ANGAINOR);
        blockItem(TolkienBlocks.STAIRS_MOSSY_ANGAINOR_BRICKS);
        blockItem(TolkienBlocks.SLAB_MOSSY_ANGAINOR_BRICKS);
        blockItem(TolkienBlocks.PRESSURE_PLATE_MOSSY_ANGAINOR_BRICKS);
        blockItem(TolkienBlocks.STAIRS_MOSSY_COBBLED_ANGAINOR);
        blockItem(TolkienBlocks.SLAB_MOSSY_COBBLED_ANGAINOR);
        blockItem(TolkienBlocks.PRESSURE_PLATE_MOSSY_COBBLED_ANGAINOR);

            // Mountain Stone
        blockWithItem(TolkienBlocks.MOUNTAIN_STONE);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_MOUNTAIN_STONE.get()), blockTexture(TolkienBlocks.MOUNTAIN_STONE.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_MOUNTAIN_STONE.get()), blockTexture(TolkienBlocks.MOUNTAIN_STONE.get()), blockTexture(TolkienBlocks.MOUNTAIN_STONE.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_MOUNTAIN_STONE.get()), blockTexture(TolkienBlocks.MOUNTAIN_STONE.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.MOUNTAIN_STONE_BUTTON.get()), blockTexture(TolkienBlocks.MOUNTAIN_STONE.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_MOUNTAIN_STONE.get()), blockTexture(TolkienBlocks.MOUNTAIN_STONE.get()));
        blockWithItem(TolkienBlocks.CHISELED_MOUNTAIN_STONE_BRICKS);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_CHISELED_MOUNTAIN_STONE_BRICKS.get()), blockTexture(TolkienBlocks.CHISELED_MOUNTAIN_STONE_BRICKS.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_CHISELED_MOUNTAIN_STONE_BRICKS.get()), blockTexture(TolkienBlocks.CHISELED_MOUNTAIN_STONE_BRICKS.get()), blockTexture(TolkienBlocks.CHISELED_MOUNTAIN_STONE_BRICKS.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_CHISELED_MOUNTAIN_STONE_BRICKS.get()), blockTexture(TolkienBlocks.CHISELED_MOUNTAIN_STONE_BRICKS.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.CHISELED_MOUNTAIN_STONE_BRICKS_BUTTON.get()), blockTexture(TolkienBlocks.CHISELED_MOUNTAIN_STONE_BRICKS.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_CHISELED_MOUNTAIN_STONE_BRICKS.get()), blockTexture(TolkienBlocks.CHISELED_MOUNTAIN_STONE_BRICKS.get()));
        blockWithItem(TolkienBlocks.COBBLED_MOUNTAIN_STONE);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_COBBLED_MOUNTAIN_STONE.get()), blockTexture(TolkienBlocks.COBBLED_MOUNTAIN_STONE.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_COBBLED_MOUNTAIN_STONE.get()), blockTexture(TolkienBlocks.COBBLED_MOUNTAIN_STONE.get()), blockTexture(TolkienBlocks.COBBLED_MOUNTAIN_STONE.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_COBBLED_MOUNTAIN_STONE.get()), blockTexture(TolkienBlocks.COBBLED_MOUNTAIN_STONE.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.COBBLED_MOUNTAIN_STONE_BUTTON.get()), blockTexture(TolkienBlocks.COBBLED_MOUNTAIN_STONE.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_COBBLED_MOUNTAIN_STONE.get()), blockTexture(TolkienBlocks.COBBLED_MOUNTAIN_STONE.get()));
        blockWithItem(TolkienBlocks.CRACKED_MOUNTAIN_STONE_BRICKS);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_CRACKED_MOUNTAIN_STONE_BRICKS.get()), blockTexture(TolkienBlocks.CRACKED_MOUNTAIN_STONE_BRICKS.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_CRACKED_MOUNTAIN_STONE_BRICKS.get()), blockTexture(TolkienBlocks.CRACKED_MOUNTAIN_STONE_BRICKS.get()), blockTexture(TolkienBlocks.CRACKED_MOUNTAIN_STONE_BRICKS.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_CRACKED_MOUNTAIN_STONE_BRICKS.get()), blockTexture(TolkienBlocks.CRACKED_MOUNTAIN_STONE_BRICKS.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.CRACKED_MOUNTAIN_STONE_BRICKS_BUTTON.get()), blockTexture(TolkienBlocks.CRACKED_MOUNTAIN_STONE_BRICKS.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_CRACKED_MOUNTAIN_STONE_BRICKS.get()), blockTexture(TolkienBlocks.CRACKED_MOUNTAIN_STONE_BRICKS.get()));
        blockWithItem(TolkienBlocks.MOUNTAIN_STONE_BRICKS);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_MOUNTAIN_STONE_BRICKS.get()), blockTexture(TolkienBlocks.MOUNTAIN_STONE_BRICKS.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_MOUNTAIN_STONE_BRICKS.get()), blockTexture(TolkienBlocks.MOUNTAIN_STONE_BRICKS.get()), blockTexture(TolkienBlocks.MOUNTAIN_STONE_BRICKS.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_MOUNTAIN_STONE_BRICKS.get()), blockTexture(TolkienBlocks.MOUNTAIN_STONE_BRICKS.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.MOUNTAIN_STONE_BRICKS_BUTTON.get()), blockTexture(TolkienBlocks.MOUNTAIN_STONE_BRICKS.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_MOUNTAIN_STONE_BRICKS.get()), blockTexture(TolkienBlocks.MOUNTAIN_STONE_BRICKS.get()));
        blockWithItem(TolkienBlocks.SMOOTH_MOUNTAIN_STONE);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_SMOOTH_MOUNTAIN_STONE.get()), blockTexture(TolkienBlocks.SMOOTH_MOUNTAIN_STONE.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_SMOOTH_MOUNTAIN_STONE.get()), blockTexture(TolkienBlocks.SMOOTH_MOUNTAIN_STONE.get()), blockTexture(TolkienBlocks.SMOOTH_MOUNTAIN_STONE.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_SMOOTH_MOUNTAIN_STONE.get()), blockTexture(TolkienBlocks.SMOOTH_MOUNTAIN_STONE.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.SMOOTH_MOUNTAIN_STONE_BUTTON.get()), blockTexture(TolkienBlocks.SMOOTH_MOUNTAIN_STONE.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_SMOOTH_MOUNTAIN_STONE.get()), blockTexture(TolkienBlocks.SMOOTH_MOUNTAIN_STONE.get()));
        blockWithItem(TolkienBlocks.MOSSY_COBBLED_MOUNTAIN_STONE);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_MOSSY_COBBLED_MOUNTAIN_STONE.get()), blockTexture(TolkienBlocks.MOSSY_COBBLED_MOUNTAIN_STONE.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_MOSSY_COBBLED_MOUNTAIN_STONE.get()), blockTexture(TolkienBlocks.MOSSY_COBBLED_MOUNTAIN_STONE.get()), blockTexture(TolkienBlocks.MOSSY_COBBLED_MOUNTAIN_STONE.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_MOSSY_COBBLED_MOUNTAIN_STONE.get()), blockTexture(TolkienBlocks.MOSSY_COBBLED_MOUNTAIN_STONE.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.MOSSY_COBBLED_MOUNTAIN_STONE_BUTTON.get()), blockTexture(TolkienBlocks.MOSSY_COBBLED_MOUNTAIN_STONE.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_MOSSY_COBBLED_MOUNTAIN_STONE.get()), blockTexture(TolkienBlocks.MOSSY_COBBLED_MOUNTAIN_STONE.get()));
        blockWithItem(TolkienBlocks.MOSSY_MOUNTAIN_STONE_BRICKS);
        stairsBlock(((StairBlock) TolkienBlocks.STAIRS_MOSSY_MOUNTAIN_STONE_BRICKS.get()), blockTexture(TolkienBlocks.MOSSY_MOUNTAIN_STONE_BRICKS.get()));
        slabBlock(((SlabBlock) TolkienBlocks.SLAB_MOSSY_MOUNTAIN_STONE_BRICKS.get()), blockTexture(TolkienBlocks.MOSSY_MOUNTAIN_STONE_BRICKS.get()), blockTexture(TolkienBlocks.MOSSY_MOUNTAIN_STONE_BRICKS.get()));
        pressurePlateBlock(((PressurePlateBlock) TolkienBlocks.PRESSURE_PLATE_MOSSY_MOUNTAIN_STONE_BRICKS.get()), blockTexture(TolkienBlocks.MOSSY_MOUNTAIN_STONE_BRICKS.get()));
        buttonBlock(((ButtonBlock) TolkienBlocks.MOSSY_MOUNTAIN_STONE_BRICKS_BUTTON.get()), blockTexture(TolkienBlocks.MOSSY_MOUNTAIN_STONE_BRICKS.get()));
        wallBlock(((WallBlock) TolkienBlocks.WALL_MOSSY_MOUNTAIN_STONE_BRICKS.get()), blockTexture(TolkienBlocks.MOSSY_MOUNTAIN_STONE_BRICKS.get()));

        blockItem(TolkienBlocks.STAIRS_SMOOTH_MOUNTAIN_STONE);
        blockItem(TolkienBlocks.SLAB_SMOOTH_MOUNTAIN_STONE);
        blockItem(TolkienBlocks.PRESSURE_PLATE_SMOOTH_MOUNTAIN_STONE);
        blockItem(TolkienBlocks.STAIRS_MOUNTAIN_STONE_BRICKS);
        blockItem(TolkienBlocks.SLAB_MOUNTAIN_STONE_BRICKS);
        blockItem(TolkienBlocks.PRESSURE_PLATE_MOUNTAIN_STONE_BRICKS);
        blockItem(TolkienBlocks.STAIRS_CRACKED_MOUNTAIN_STONE_BRICKS);
        blockItem(TolkienBlocks.SLAB_CRACKED_MOUNTAIN_STONE_BRICKS);
        blockItem(TolkienBlocks.PRESSURE_PLATE_CRACKED_MOUNTAIN_STONE_BRICKS);
        blockItem(TolkienBlocks.STAIRS_COBBLED_MOUNTAIN_STONE);
        blockItem(TolkienBlocks.SLAB_COBBLED_MOUNTAIN_STONE);
        blockItem(TolkienBlocks.PRESSURE_PLATE_COBBLED_MOUNTAIN_STONE);
        blockItem(TolkienBlocks.STAIRS_MOUNTAIN_STONE_BRICKS);
        blockItem(TolkienBlocks.SLAB_MOUNTAIN_STONE_BRICKS);
        blockItem(TolkienBlocks.PRESSURE_PLATE_MOUNTAIN_STONE_BRICKS);
        blockItem(TolkienBlocks.STAIRS_CHISELED_MOUNTAIN_STONE_BRICKS);
        blockItem(TolkienBlocks.SLAB_CHISELED_MOUNTAIN_STONE_BRICKS);
        blockItem(TolkienBlocks.PRESSURE_PLATE_CHISELED_MOUNTAIN_STONE_BRICKS);
        blockItem(TolkienBlocks.STAIRS_MOUNTAIN_STONE);
        blockItem(TolkienBlocks.SLAB_MOUNTAIN_STONE);
        blockItem(TolkienBlocks.PRESSURE_PLATE_MOUNTAIN_STONE);
        blockItem(TolkienBlocks.STAIRS_MOSSY_COBBLED_MOUNTAIN_STONE);
        blockItem(TolkienBlocks.SLAB_MOSSY_COBBLED_MOUNTAIN_STONE);
        blockItem(TolkienBlocks.PRESSURE_PLATE_MOSSY_COBBLED_MOUNTAIN_STONE);
        blockItem(TolkienBlocks.STAIRS_MOSSY_MOUNTAIN_STONE_BRICKS);
        blockItem(TolkienBlocks.SLAB_MOSSY_MOUNTAIN_STONE_BRICKS);
        blockItem(TolkienBlocks.PRESSURE_PLATE_MOSSY_MOUNTAIN_STONE_BRICKS);

        //Flowers & Plants
        makeFlower(TolkienBlocks.FLOWER_IRIS, TolkienBlocks.POTTED_FLOWER_IRIS);
        makeFlower(TolkienBlocks.FLOWER_SIMBELMYNE, TolkienBlocks.POTTED_FLOWER_SIMBELMYNE);
        makeFlower(TolkienBlocks.FLOWER_MIRKWOOD, TolkienBlocks.POTTED_FLOWER_MIRKWOOD);
        makeFlower(TolkienBlocks.FLOWER_ALFIRIN, TolkienBlocks.POTTED_FLOWER_ALFIRIN);
        makeFlower(TolkienBlocks.FLOWER_ATHELAS, TolkienBlocks.POTTED_FLOWER_ATHELAS);
        makeFlower(TolkienBlocks.FLOWER_NIPHREDIL, TolkienBlocks.POTTED_FLOWER_NIPHREDIL);
        makeFlower(TolkienBlocks.FLOWER_SWAMPMILKWEED, TolkienBlocks.POTTED_FLOWER_SWAMPMILKWEED);
        makeFlower(TolkienBlocks.FLOWER_LILLYOFTHEVALLEY, TolkienBlocks.POTTED_FLOWER_LILLYOFTHEVALLEY);
        makeFlower(TolkienBlocks.FLOWER_ELANOR, TolkienBlocks.POTTED_FLOWER_ELANOR);
        makeFlower(TolkienBlocks.FLOWER_AEGLOS, TolkienBlocks.POTTED_FLOWER_AEGLOS);
        makeFlower(TolkienBlocks.FLOWER_LISSUIN, TolkienBlocks.POTTED_FLOWER_LISSUIN);
        makeFlower(TolkienBlocks.FLOWER_MALLOS, TolkienBlocks.POTTED_FLOWER_MALLOS);
        makeFlower(TolkienBlocks.SAPLING_MALLORN, TolkienBlocks.POTTED_SAPLING_MALLORN);
        makeFlower(TolkienBlocks.SAPLING_MIRKWOOD, TolkienBlocks.POTTED_SAPLING_MIRKWOOD);
        makeFlower(TolkienBlocks.SAPLING_CULUMALDA, TolkienBlocks.POTTED_SAPLING_CULUMALDA);
        makeFlower(TolkienBlocks.SAPLING_LEBETHRON, TolkienBlocks.POTTED_SAPLING_LEBETHRON);
        makeFlower(TolkienBlocks.SAPLING_FANGORNOAK, TolkienBlocks.POTTED_SAPLING_FANGORNOAK);
        makeFlower(TolkienBlocks.SAPLING_DEADWOOD, TolkienBlocks.POTTED_SAPLING_DEADWOOD);
        makeFlower(TolkienBlocks.SAPLING_DWARVEN_MAPLE, TolkienBlocks.POTTED_SAPLING_DWARVEN_MAPLE);
        makeFlower(TolkienBlocks.MUSHROOM_BLOOM_DECAY, TolkienBlocks.POTTED_MUSHROOM_BLOOM_DECAY);
        makeFlower(TolkienBlocks.MUSHROOM_DECAY_BLOOM, TolkienBlocks.POTTED_MUSHROOM_DECAY_BLOOM);
        blockWithItem(TolkienBlocks.BLOCK_DECAY_BLOOM);
        blockWithItem(TolkienBlocks.BLOCK_BLOOM_DECAY);
        blockWithItem(TolkienBlocks.LIVING_ROOTS);
        patch(TolkienBlocks.MOSS_PATCH.get(), modLoc("block/moss_patch"), true);
        patch(TolkienBlocks.CLOVER_PATCH.get(), modLoc("block/cloverpatch"), false);

        makeCrop(((PipeweedCropBlock) TolkienBlocks.PIPEWEED.get()), "pipeweed_crop_stage", "pipeweed_stage");
        makeCrop(((PipeweedCropBlock) TolkienBlocks.PIPEWEED_OLDTOBY.get()), "pipeweed_oldtoby_crop_stage", "pipeweed_oldtoby_stage");
        makeCrop(((PipeweedCropBlock) TolkienBlocks.PIPEWEED_SOUTHLINCH.get()), "pipeweed_southlinch_crop_stage", "pipeweed_southlinch_stage");

        makeBush(((BramblesBushBlock) TolkienBlocks.FLOWER_BRAMBLES.get()), TolkienBlocks.POTTED_FLOWER_BRAMBLES, "flower_brambles", "flower_brambles_stage");

        leafpileBuilder(TolkienBlocks.LEAFPILE_MALLORN.get(), "mallorn");
        leafpileBuilder(TolkienBlocks.LEAFPILE_MIRKWOOD.get(), "mirkwood");
        leafpileBuilder(TolkienBlocks.LEAFPILE_CULUMALDA.get(), "culumalda");
        leafpileBuilder(TolkienBlocks.LEAFPILE_LEBETHRON.get(), "lebethron");
        leafpileBuilder(TolkienBlocks.LEAFPILE_FANGORNOAK.get(), "fangornoak");
        leafpileBuilder(TolkienBlocks.LEAFPILE_DWARVEN_MAPLE.get(), "dwarven_maple");

        blockItem(TolkienBlocks.FLOWER_BRAMBLES, "3");

            // Custom
        builtinEntity(TolkienBlocks.LIGHTNINGBUG_BLOCK.get(), "block/blank");
        builtinEntity(TolkienBlocks.LOCUST_BLOCK.get(), "block/blank");

        simpleBlock(TolkienBlocks.BLOCK_HALLOWED.value(), this.models().cubeBottomTop("block_hallowed", modLoc("block/block_hallowed_side"), modLoc("block/block_hallowed"), modLoc("block/block_hallowed_top")));
        simpleBlock(TolkienBlocks.STONE_PATH.value(), this.models().getExistingFile(modLoc("block/block_stone_path")));

        blockItem(TolkienBlocks.BLOCK_HALLOWED);
        blockItem(TolkienBlocks.STONE_PATH);

            //Placards
        ModelFile placardWallModel = models().getExistingFile(modLoc("block/placard_wall"));
        ModelFile placardStandingModel = models().getExistingFile(modLoc("block/placard_standing"));
        ModelFile placardHangingModel = models().getExistingFile(modLoc("block/placard_hanging"));

        VariantBlockStateBuilder placardBuilder = getVariantBuilder(TolkienBlocks.PLACARD.get());
        for (AttachFace face : PlacardBlock.ATTACH_FACE.getPossibleValues()) {
            for (PlacardBlock.PlacardType type : PlacardBlock.PlacardType.values()) {
                ModelFile baseModel = face == AttachFace.FLOOR ? placardStandingModel : face == AttachFace.CEILING ? placardHangingModel : placardWallModel;
                ModelFile model = models().getBuilder("placard_" + face.getSerializedName() + "_" + type.getName()).parent(baseModel).texture("tex", "tolkienmobs:block/signs/placard_" + type.getName());
                for (Direction dir : PlacardBlock.FACING.getPossibleValues()) {

                    int angle = (int) dir.toYRot();
                    placardBuilder.partialState()
                            .with(PlacardBlock.FACING, dir)
                            .with(PlacardBlock.ATTACH_FACE, face)
                            .with(PlacardBlock.PLACARD_TYPE, type)
                            .modelForState()
                            .modelFile(model)
                            .rotationY(angle)
                            .addModel();
                }
            }
        }
        blockItem(TolkienBlocks.PLACARD, "_wall_empty");

        simpleBlock(TolkienBlocks.CAMO_GLOWSTONE_BLOCK.get(), this.models().cubeAll("block_camo_glowstone", modLoc("block/block_camo_glowstone")).renderType("translucent"));
        simpleBlock(TolkienBlocks.CAMO_SMOKER_BLOCK.get(), this.models().cubeAll("block_camo_smoker", modLoc("block/block_camo_smoker")).renderType("translucent"));
        simpleBlock(TolkienBlocks.CAMO_FLUID_BLOCK.get(), this.models().cubeAll("block_camo_fluid", modLoc("block/block_camo_fluid")).renderType("translucent"));
        simpleBlock(TolkienBlocks.CHAMELEON_BLOCK.get(), this.models().cubeAll("chameleon_block", modLoc("block/chameleon_block")).renderType("translucent"));
        simpleBlock(TolkienBlocks.CAMO_CHEST_BLOCK.get(), models().getExistingFile(modLoc("block/block_camo_chest")));
        simpleBlock(TolkienBlocks.CAMO_SPAWNER_BLOCK.value(), this.models().cubeAll("block_camo_spawner", modLoc("block/block_camo_spawner")).renderType("translucent"));
        horizontalBlock(TolkienBlocks.LOCKABLE_CHEST_BLOCK.get(), models().getExistingFile(modLoc("block/lockable_chest_block")), 180);
        horizontalBlock(TolkienBlocks.LOCKABLE_TREASURE_CHEST_BLOCK.get(), models().getExistingFile(modLoc("block/lockable_treasure_chest_block")), 180);
        horizontalBlock(TolkienBlocks.LOCKABLE_DOUBLE_CHEST_BLOCK.get(), models().getExistingFile(modLoc("block/lockable_double_chest_block")), 180);
        horizontalBlock(TolkienBlocks.LOCKABLE_DOUBLE_TREASURE_CHEST_BLOCK.get(), models().getExistingFile(modLoc("block/lockable_double_treasure_chest_block")), 180);
        horizontalBlock(TolkienBlocks.BACKPACK.get(), models().getExistingFile(modLoc("block/container_backpack")), 0);
        horizontalBlock(TolkienBlocks.WELL.get(), models().getExistingFile(modLoc("block/well_block")), 0);
        horizontalBlock(TolkienBlocks.ANCIENT_WATCHER.get(), models().getExistingFile(modLoc("block/ancient_watcher")), 0);
        horizontalBlock(TolkienBlocks.ANCIENT_DEAD_WATCHER.get(), models().getExistingFile(modLoc("block/ancient_dead_watcher")), 0);

        ModelFile trinketActive = models().getExistingFile(modLoc("block/trinket_table_active"));
        ModelFile trinketInactive = models().getExistingFile(modLoc("block/trinket_table"));
        horizontalBlock(TolkienBlocks.TRINKET_TABLE.get(), state -> state.getValue(TrinketTableBlock.LIT) ? trinketActive : trinketInactive, 0);

        ModelFile bankFull = models().getExistingFile(modLoc("block/block_piggybank_full"));
        ModelFile bankEmpty = models().getExistingFile(modLoc("block/block_piggybank"));
        horizontalBlock(TolkienBlocks.PIGGYBANK.get(), e -> e.getValue(PiggyBankBlock.FULL) ? bankFull : bankEmpty, 180);

        ModelFile fireActive = models().getExistingFile(modLoc("block/fireplace_active"));
        ModelFile fireInactive = models().getExistingFile(modLoc("block/fireplace_inactive"));
        horizontalBlock(TolkienBlocks.FIREPLACE.get(), e -> e.getValue(FireplaceBlock.LIT) ? fireActive : fireInactive, 180);

        ModelFile keyActive = models().getExistingFile(modLoc("block/block_key_stone_active"));
        ModelFile keyInactive = models().getExistingFile(modLoc("block/block_key_stone"));
        horizontalBlock(TolkienBlocks.KEY_STONE_BLOCK.get(), e -> e.getValue(CamoKeyStoneBlock.ACTIVE) ? keyActive : keyInactive, 180);

        ModelFile mileActive = models().getExistingFile(modLoc("block/milestone_block_active"));
        ModelFile mileInactive = models().getExistingFile(modLoc("block/milestone_block"));
        horizontalBlock(TolkienBlocks.MILESTONE_BLOCK.get(), e -> e.getValue(MilestoneBlock.LIT) ? mileActive : mileInactive, 180);

        // The notice board is drawn from its own model, which reaches past its block on every side.
        horizontalBlock(TolkienBlocks.NOTICE_BOARD.get(), models().getExistingFile(modLoc("block/notice_board")), 0);
        blockItem(TolkienBlocks.NOTICE_BOARD);

        // The workbench is drawn from its own model too, two blocks wide with its hutch along the back.
        horizontalBlock(TolkienBlocks.WORKBENCH.get(), models().getExistingFile(modLoc("block/workbench")), 180);
        // The workbench item model is written by hand under /models/item: it draws the two blocks of
        // bench at half the size of a block item, which data generation has no way to say.

        // The log bench is one block and drawn from its own model, its back along the north edge.
        horizontalBlock(TolkienBlocks.LOG_BENCH.get(), models().getExistingFile(modLoc("block/log_bench")), 180);
        blockItem(TolkienBlocks.LOG_BENCH);

        // The cooking rack is drawn from its own model: a tripod standing with its fire beneath it,
        // its poles reaching down into the block below and up past the one above.
        simpleBlock(TolkienBlocks.COOKING_RACK.get(), models().getExistingFile(modLoc("block/cooking_rack")));
        blockItem(TolkienBlocks.COOKING_RACK);

        blockItem(TolkienBlocks.TRINKET_TABLE);
        simpleBlockItem(TolkienBlocks.FIREPLACE.get(), models().getExistingFile(modLoc("block/fireplace_active")));
        blockItem(TolkienBlocks.PIGGYBANK);
        simpleBlockItem(TolkienBlocks.BACKPACK.get(), models().getExistingFile(modLoc("block/container_backpack")));
        blockItem(TolkienBlocks.CAMO_FLUID_BLOCK);
        blockItem(TolkienBlocks.CAMO_CHEST_BLOCK);
        blockItem(TolkienBlocks.CAMO_SPAWNER_BLOCK);
        blockItem(TolkienBlocks.CAMO_GLOWSTONE_BLOCK);
        blockItem(TolkienBlocks.CHAMELEON_BLOCK);
        blockItem(TolkienBlocks.CAMO_SMOKER_BLOCK);
        blockItem(TolkienBlocks.KEY_STONE_BLOCK);
        blockItem(TolkienBlocks.MILESTONE_BLOCK);
        blockItem(TolkienBlocks.WELL);
        // The crystal brazier draws from its own models: three crystal colours, each lit and unlit.
        ModelFile brazierBlueLit = models().getExistingFile(modLoc("block/crystal_brazier_lit"));
        ModelFile brazierBlue = models().getExistingFile(modLoc("block/crystal_brazier"));
        ModelFile brazierOrangeLit = models().getExistingFile(modLoc("block/crystal_brazier_orange_lit"));
        ModelFile brazierOrange = models().getExistingFile(modLoc("block/crystal_brazier_orange"));
        ModelFile brazierPurpleLit = models().getExistingFile(modLoc("block/crystal_brazier_purple_lit"));
        ModelFile brazierPurple = models().getExistingFile(modLoc("block/crystal_brazier_purple"));
        getVariantBuilder(TolkienBlocks.CRYSTAL_BRAZIER.get()).forAllStates(state -> {
            boolean lit = state.getValue(CrystalBrazierBlock.LIT);
            ModelFile model = switch (state.getValue(CrystalBrazierBlock.COLOR)) {
                case ORANGE -> lit ? brazierOrangeLit : brazierOrange;
                case PURPLE -> lit ? brazierPurpleLit : brazierPurple;
                default -> lit ? brazierBlueLit : brazierBlue;
            };
            return ConfiguredModel.builder().modelFile(model).build();
        });
        simpleBlockItem(TolkienBlocks.CRYSTAL_BRAZIER.get(), brazierBlueLit);
        // The hanging crystal cluster draws from its own models too: the same three crystal colours, each lit and unlit.
        ModelFile hangingBlueLit = models().getExistingFile(modLoc("block/hanging_crystal_cluster_lit"));
        ModelFile hangingBlue = models().getExistingFile(modLoc("block/hanging_crystal_cluster"));
        ModelFile hangingOrangeLit = models().getExistingFile(modLoc("block/hanging_crystal_cluster_orange_lit"));
        ModelFile hangingOrange = models().getExistingFile(modLoc("block/hanging_crystal_cluster_orange"));
        ModelFile hangingPurpleLit = models().getExistingFile(modLoc("block/hanging_crystal_cluster_purple_lit"));
        ModelFile hangingPurple = models().getExistingFile(modLoc("block/hanging_crystal_cluster_purple"));
        getVariantBuilder(TolkienBlocks.HANGING_CRYSTAL_CLUSTER.get()).forAllStates(state -> {
            boolean lit = state.getValue(HangingCrystalClusterBlock.LIT);
            ModelFile model = switch (state.getValue(HangingCrystalClusterBlock.COLOR)) {
                case ORANGE -> lit ? hangingOrangeLit : hangingOrange;
                case PURPLE -> lit ? hangingPurpleLit : hangingPurple;
                default -> lit ? hangingBlueLit : hangingBlue;
            };
            return ConfiguredModel.builder().modelFile(model).build();
        });
        simpleBlockItem(TolkienBlocks.HANGING_CRYSTAL_CLUSTER.get(), hangingBlueLit);

        fluid();
    }

    /**
     * Writes a patch blockstate: one variant naming the custom patch model by type, since the
     * patch decides its own shape from the block's state and position and so has no model file.
     */
    private void patch(Block block, Identifier texture, boolean shaggify) {
        JsonObject variant = new JsonObject();
        variant.addProperty("type", "tolkienmobs:patch");
        variant.addProperty("texture", texture.toString());
        if (shaggify) {
            variant.addProperty("shaggify", true);
        }

        JsonObject variants = new JsonObject();
        variants.add("", variant);

        JsonObject json = new JsonObject();
        json.add("variants", variants);
        blockState(block, () -> json);
    }

    @Nonnull
    @Override
    public String getName() {
        return "Tolkienmobs - Blocks";
    }
}
