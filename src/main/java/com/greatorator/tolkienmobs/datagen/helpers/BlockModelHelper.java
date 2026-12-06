package com.greatorator.tolkienmobs.datagen.helpers;

import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SideChainPart;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.StairsShape;
import com.greatorator.tolkienmobs.datagen.modelgen.*;
import com.greatorator.tolkienmobs.datagen.modelgen.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.function.Consumer;

import static com.greatorator.tolkienmobs.TolkienMobsMain.MODID;
import static com.greatorator.tolkienmobs.TolkienMobsMain.prefix;

public abstract class BlockModelHelper extends BlockStateProvider {

	protected static final Identifier SOLID = Identifier.withDefaultNamespace("solid");
	protected static final Identifier CUTOUT = Identifier.withDefaultNamespace("cutout");
	protected static final Identifier CUTOUT_MIPPED = Identifier.withDefaultNamespace("cutout_mipped");
	protected static final Identifier TRANSLUCENT = Identifier.withDefaultNamespace("translucent");

	public BlockModelHelper(PackOutput output, ExistingFileHelper exFileHelper) {
		super(output, MODID, exFileHelper);
	}	/**
	 * A block whose block entity draws it. The game dropped {@code builtin/entity}, so the model is
	 * left empty like vanilla's chest model: it draws nothing and only supplies break particles.
	 */
	protected void builtinEntity(Block b, String particle) {
		simpleBlock(b, models().getBuilder(name(b))
				.texture("particle", particle));
	}

	protected void simpleBlockExisting(Block b) {
		simpleBlock(b, new ConfiguredModel(models().getExistingFile(prefix(name(b)))));
	}

	public void simpleBlockWithRenderType(Block block, Identifier type) {
		simpleBlock(block, models().cubeAll(name(block), blockTexture(block)).renderType(type));
	}

	/**
	 * Generates a blockstate json pointing to one single generated model with the same name as the block
	 * The single generated model has the given parent and can be customized.
	 */
	protected void singleBlockBoilerPlate(Block b, String parent, Consumer<BlockModelBuilder> modelCustomizer) {
		BlockModelBuilder bModel = models().withExistingParent(name(b), parent);
		modelCustomizer.accept(bModel);
		simpleBlock(b, bModel);
	}

	protected void logWoodSapling(RotatedPillarBlock log, RotatedPillarBlock slog, RotatedPillarBlock wood, RotatedPillarBlock swood, Block sapling) {
		logBlock(log);
		logBlock(slog);
		Identifier sideTex = blockTexture(log);
		axisBlock(wood, sideTex, sideTex);
		Identifier sSideTex = blockTexture(slog);
		axisBlock(swood, sSideTex, sSideTex);

		Identifier saplingTex = prefix("block/" + name(sapling));
		simpleBlock(sapling, models().cross(name(sapling), saplingTex).renderType(CUTOUT));
	}

	protected void plankBlocks(String variant, Block plank, Block slab, StairBlock stair, Block button, Block fence, Block gate, Block plate, DoorBlock door, TrapDoorBlock trapdoor) {
		this.plankBlocks(variant, plank, slab, stair, button, fence, gate, plate, door, trapdoor, false, false);
	}

	protected void plankBlocks(String variant, Block plank, Block slab, StairBlock stair, Block button, Block fence, Block gate, Block plate, DoorBlock door, TrapDoorBlock trapdoor, boolean cutoutDoors, boolean correctDoors) {
		String plankTexName = "planks_" + variant;
		String plankDir = "block/wood/planks/" + variant + "/";
		Identifier tex0 = prefix("block/wood/" + plankTexName + "_0");
		Identifier tex1 = prefix("block/wood/" + plankTexName + "_1");
		Identifier tex2 = prefix("block/wood/" + plankTexName + "_2");
		Identifier tex3 = prefix("block/wood/" + plankTexName + "_3");
		ConfiguredModel[] plankModels = ConfiguredModel.builder()
			.weight(10).modelFile(models().cubeAll(plankDir + name(plank), tex0)).nextModel()
			.weight(10).modelFile(models().cubeAll(plankDir + name(plank) + "_1", tex1)).nextModel()
			.weight(1).modelFile(models().cubeAll(plankDir + name(plank) + "_2", tex2)).nextModel()
			.weight(1).modelFile(models().cubeAll(plankDir + name(plank) + "_3", tex3)).build();
		simpleBlock(plank, plankModels);

		String slabDir = "block/wood/slab/" + variant + "/";
		ConfiguredModel[] bottomSlabModels = ConfiguredModel.builder()
			.weight(10).modelFile(models().slab(slabDir + name(slab), tex0, tex0, tex0)).nextModel()
			.weight(10).modelFile(models().slab(slabDir + name(slab) + "_1", tex1, tex1, tex1)).nextModel()
			.weight(1).modelFile(models().slab(slabDir + name(slab) + "_2", tex2, tex2, tex2)).nextModel()
			.weight(1).modelFile(models().slab(slabDir + name(slab) + "_3", tex3, tex3, tex3)).build();
		ConfiguredModel[] topSlabModels = ConfiguredModel.builder()
			.weight(10).uvLock(true).rotationX(180).modelFile(bottomSlabModels[0].model).nextModel()
			.weight(10).uvLock(true).rotationX(180).modelFile(bottomSlabModels[1].model).nextModel()
			.weight(1).uvLock(true).rotationX(180).modelFile(bottomSlabModels[2].model).nextModel()
			.weight(1).uvLock(true).rotationX(180).modelFile(bottomSlabModels[3].model).build();
		getVariantBuilder(slab).partialState().with(SlabBlock.TYPE, SlabType.BOTTOM).setModels(bottomSlabModels);
		getVariantBuilder(slab).partialState().with(SlabBlock.TYPE, SlabType.TOP).setModels(topSlabModels);
		getVariantBuilder(slab).partialState().with(SlabBlock.TYPE, SlabType.DOUBLE).setModels(plankModels);

		woodStairs(stair, plankTexName, variant);
		woodButton(button, plankTexName, variant);
		woodFence(fence, plankTexName, variant);
		woodGate(gate, plankTexName, variant);
		woodPlate(plate, plankTexName, variant);
		String doorDir = "block/wood/door/" + variant + "/";
		String trapdoorDir = "block/wood/trapdoor/" + variant + "/";

		if (correctDoors) {
			correctedDoorBlock(door, doorDir + name(door), prefix("block/wood/door/" + variant + "_lower"), prefix("block/wood/door/" + variant + "_upper"), prefix("block/wood/door/" + variant + "_side"), cutoutDoors ? CUTOUT : SOLID);
		} else {
			doorBlockWithRenderType(door, doorDir + variant, prefix("block/wood/door/" + variant + "_lower"), prefix("block/wood/door/" + variant + "_upper"), cutoutDoors ? CUTOUT : SOLID);
		}
		trapdoorBlockWithRenderType(trapdoor, trapdoorDir + variant, prefix("block/wood/trapdoor/" + variant + "_trapdoor"), true, cutoutDoors ? CUTOUT : SOLID);
	}

	private void correctedDoorBlock(DoorBlock block, String baseName, Identifier bottom, Identifier top, Identifier side, Identifier renderType) {
		ModelFile bottomLeft = door(baseName + "_bottom_left", "corrected_door_bottom_left", bottom, top, side).renderType(renderType);
		ModelFile bottomLeftOpen = door(baseName + "_bottom_left_open", "corrected_door_bottom_left_open", bottom, top, side).renderType(renderType);
		ModelFile bottomRight = door(baseName + "_bottom_right", "corrected_door_bottom_right", bottom, top, side).renderType(renderType);
		ModelFile bottomRightOpen = door(baseName + "_bottom_right_open", "corrected_door_bottom_right_open", bottom, top, side).renderType(renderType);
		ModelFile topLeft = door(baseName + "_top_left", "corrected_door_top_left", bottom, top, side).renderType(renderType);
		ModelFile topLeftOpen = door(baseName + "_top_left_open", "corrected_door_top_left_open", bottom, top, side).renderType(renderType);
		ModelFile topRight = door(baseName + "_top_right", "corrected_door_top_right", bottom, top, side).renderType(renderType);
		ModelFile topRightOpen = door(baseName + "_top_right_open", "corrected_door_top_right_open", bottom, top, side).renderType(renderType);
		doorBlock(block, bottomLeft, bottomLeftOpen, bottomRight, bottomRightOpen, topLeft, topLeftOpen, topRight, topRightOpen);
	}

	private BlockModelBuilder door(String name, String model, Identifier bottom, Identifier top, Identifier side) {
		return models().withExistingParent(name, prefix("block/util/" + model))
			.texture("bottom", bottom)
			.texture("top", top)
			.texture("side", side);
	}

	protected void woodGate(Block gate, String texName, String variant) {
		String gateDir = "block/wood/fence_gate/" + variant + "/";

		Identifier tex0 = prefix("block/wood/" + texName + "_0");
		Identifier tex1 = prefix("block/wood/" + texName + "_1");
		Identifier tex2 = prefix("block/wood/" + texName + "_2");
		Identifier tex3 = prefix("block/wood/" + texName + "_3");

		ModelFile gate0 = models().fenceGate(gateDir + name(gate), tex0);
		ModelFile gate1 = models().fenceGate(gateDir + name(gate) + "_1", tex1);
		ModelFile gate2 = models().fenceGate(gateDir + name(gate) + "_2", tex2);
		ModelFile gate3 = models().fenceGate(gateDir + name(gate) + "_3", tex3);
		ModelFile open0 = models().fenceGateOpen(gateDir + name(gate) + "_open", tex0);
		ModelFile open1 = models().fenceGateOpen(gateDir + name(gate) + "_open_1", tex1);
		ModelFile open2 = models().fenceGateOpen(gateDir + name(gate) + "_open_2", tex2);
		ModelFile open3 = models().fenceGateOpen(gateDir + name(gate) + "_open_3", tex3);
		ModelFile wall0 = models().fenceGateWall(gateDir + name(gate) + "_wall", tex0);
		ModelFile wall1 = models().fenceGateWall(gateDir + name(gate) + "_wall_1", tex1);
		ModelFile wall2 = models().fenceGateWall(gateDir + name(gate) + "_wall_2", tex2);
		ModelFile wall3 = models().fenceGateWall(gateDir + name(gate) + "_wall_3", tex3);
		ModelFile wallOpen0 = models().fenceGateWallOpen(gateDir + name(gate) + "_wall_open", tex0);
		ModelFile wallOpen1 = models().fenceGateWallOpen(gateDir + name(gate) + "_wall_open_1", tex1);
		ModelFile wallOpen2 = models().fenceGateWallOpen(gateDir + name(gate) + "_wall_open_2", tex2);
		ModelFile wallOpen3 = models().fenceGateWallOpen(gateDir + name(gate) + "_wall_open_3", tex3);

		// [VanillaCopy] super.fenceGateBlock except with more models
		getVariantBuilder(gate).forAllStatesExcept(state -> {
			ModelFile model0 = gate0;
			ModelFile model1 = gate1;
			ModelFile model2 = gate2;
			ModelFile model3 = gate3;
			if (state.getValue(FenceGateBlock.IN_WALL)) {
				model0 = wall0;
				model1 = wall1;
				model2 = wall2;
				model3 = wall3;
			}
			if (state.getValue(FenceGateBlock.OPEN)) {
				model0 = model0 == wall0 ? wallOpen0 : open0;
				model1 = model1 == wall1 ? wallOpen1 : open1;
				model2 = model2 == wall2 ? wallOpen2 : open2;
				model3 = model3 == wall3 ? wallOpen3 : open3;
			}
			return ConfiguredModel.builder()
				.weight(10).modelFile(model0)
				.rotationY((int) state.getValue(HorizontalDirectionalBlock.FACING).toYRot())
				.uvLock(true).nextModel()

				.weight(10).modelFile(model1)
				.rotationY((int) state.getValue(HorizontalDirectionalBlock.FACING).toYRot())
				.uvLock(true).nextModel()

				.weight(1).modelFile(model2)
				.rotationY((int) state.getValue(HorizontalDirectionalBlock.FACING).toYRot())
				.uvLock(true).nextModel()

				.weight(1).modelFile(model3)
				.rotationY((int) state.getValue(HorizontalDirectionalBlock.FACING).toYRot())
				.uvLock(true)
				.build();
		}, FenceGateBlock.POWERED);
	}

	/**
	 * A shelf in one of the mod's woods. Everything it does - the three item slots, the hotbar swap,
	 * the redstone chain and its comparator output - is vanilla's {@link ShelfBlock}; what a mod shelf
	 * needs of its own is art. The board draws from its own wood, so the wood's planks are the texture
	 * and the stripped log's is the break particle, as vanilla's shelves are.
	 */
	protected void shelfBlock(DeferredBlock<Block> shelf, String wood) {
		Identifier all = prefix("block/planks_" + wood);
		Identifier particle = prefix("block/stripped_log_" + wood);
		ModelFile body = shelfModel(name(shelf.get()), "template_shelf_body", all, particle);
		ModelFile unpowered = shelfModel(name(shelf.get()) + "_unpowered", "template_shelf_unpowered", all, particle);
		ModelFile unconnected = shelfModel(name(shelf.get()) + "_unconnected", "template_shelf_unconnected", all, particle);
		ModelFile left = shelfModel(name(shelf.get()) + "_left", "template_shelf_left", all, particle);
		ModelFile center = shelfModel(name(shelf.get()) + "_center", "template_shelf_center", all, particle);
		ModelFile right = shelfModel(name(shelf.get()) + "_right", "template_shelf_right", all, particle);
		shelfModel(name(shelf.get()) + "_inventory", "template_shelf_inventory", all, particle);

		// Vanilla's own shelf state: the board faces one way, an unpowered shelf shows its plain front,
		// and a powered one picks a presentation from the link it has in its chain.
		MultiPartBlockStateBuilder builder = getMultipartBuilder(shelf.get());
		for (Direction facing : Direction.Plane.HORIZONTAL) {
			int y = (((int) facing.toYRot()) + 180) % 360;
			builder.part().modelFile(body).rotationY(y).uvLock(true).addModel()
					.condition(ShelfBlock.FACING, facing).condition(ShelfBlock.POWERED, true);
			builder.part().modelFile(unpowered).rotationY(y).uvLock(true).addModel()
					.condition(ShelfBlock.FACING, facing).condition(ShelfBlock.POWERED, false);
			builder.part().modelFile(unconnected).rotationY(y).uvLock(true).addModel()
					.condition(ShelfBlock.FACING, facing).condition(ShelfBlock.POWERED, true)
					.condition(ShelfBlock.SIDE_CHAIN_PART, SideChainPart.UNCONNECTED);
			builder.part().modelFile(left).rotationY(y).uvLock(true).addModel()
					.condition(ShelfBlock.FACING, facing).condition(ShelfBlock.POWERED, true)
					.condition(ShelfBlock.SIDE_CHAIN_PART, SideChainPart.LEFT);
			builder.part().modelFile(center).rotationY(y).uvLock(true).addModel()
					.condition(ShelfBlock.FACING, facing).condition(ShelfBlock.POWERED, true)
					.condition(ShelfBlock.SIDE_CHAIN_PART, SideChainPart.CENTER);
			builder.part().modelFile(right).rotationY(y).uvLock(true).addModel()
					.condition(ShelfBlock.FACING, facing).condition(ShelfBlock.POWERED, true)
					.condition(ShelfBlock.SIDE_CHAIN_PART, SideChainPart.RIGHT);
		}
	}

	private ModelFile shelfModel(String name, String template, Identifier all, Identifier particle) {
		return models().withExistingParent(name, "block/" + template)
				.texture("all", all)
				.texture("particle", particle);
	}

	protected void woodFence(Block fence, String texName, String variant) {
		String fenceDir = "block/wood/fence/" + variant + "/";

		Identifier tex0 = prefix("block/wood/" + texName + "_0");
		Identifier tex1 = prefix("block/wood/" + texName + "_1");
		Identifier tex2 = prefix("block/wood/" + texName + "_2");
		Identifier tex3 = prefix("block/wood/" + texName + "_3");

		ModelFile post0 = models().fencePost(fenceDir + name(fence) + "_post", tex0);
		ModelFile post1 = models().fencePost(fenceDir + name(fence) + "_post_1", tex1);
		ModelFile post2 = models().fencePost(fenceDir + name(fence) + "_post_2", tex2);
		ModelFile post3 = models().fencePost(fenceDir + name(fence) + "_post_3", tex3);
		ModelFile side0 = models().fenceSide(fenceDir + name(fence) + "_side", tex0);
		ModelFile side1 = models().fenceSide(fenceDir + name(fence) + "_side_1", tex1);
		ModelFile side2 = models().fenceSide(fenceDir + name(fence) + "_side_2", tex2);
		ModelFile side3 = models().fenceSide(fenceDir + name(fence) + "_side_3", tex3);

		// [VanillaCopy] super.fourWayBlock, but with more models
		MultiPartBlockStateBuilder builder = getMultipartBuilder(fence).part()
			.weight(10).modelFile(post0).nextModel()
			.weight(10).modelFile(post1).nextModel()
			.weight(1).modelFile(post2).nextModel()
			.weight(1).modelFile(post3).addModel().end();
		PipeBlock.PROPERTY_BY_DIRECTION.forEach((dir, value) -> {
			if (dir.getAxis().isHorizontal()) {
				builder.part()
					.weight(10).modelFile(side0).rotationY((((int) dir.toYRot()) + 180) % 360).uvLock(true).nextModel()
					.weight(10).modelFile(side1).rotationY((((int) dir.toYRot()) + 180) % 360).uvLock(true).nextModel()
					.weight(1).modelFile(side2).rotationY((((int) dir.toYRot()) + 180) % 360).uvLock(true).nextModel()
					.weight(1).modelFile(side3).rotationY((((int) dir.toYRot()) + 180) % 360).uvLock(true)
					.addModel()
					.condition(value, true);
			}
		});
	}

	protected void woodPlate(Block plate, String texName, String variant) {
		String plateDir = "block/wood/pressure_plate/" + variant + "/";

		Identifier tex0 = prefix("block/wood/" + texName + "_0");
		Identifier tex1 = prefix("block/wood/" + texName + "_1");
		Identifier tex2 = prefix("block/wood/" + texName + "_2");
		Identifier tex3 = prefix("block/wood/" + texName + "_3");
		ConfiguredModel[] unpressed = ConfiguredModel.builder()
			.weight(10).modelFile(models().withExistingParent(plateDir + name(plate), "pressure_plate_up").texture("texture", tex0)).nextModel()
			.weight(10).modelFile(models().withExistingParent(plateDir + name(plate) + "_1", "pressure_plate_up").texture("texture", tex1)).nextModel()
			.weight(1).modelFile(models().withExistingParent(plateDir + name(plate) + "_2", "pressure_plate_up").texture("texture", tex2)).nextModel()
			.weight(1).modelFile(models().withExistingParent(plateDir + name(plate) + "_3", "pressure_plate_up").texture("texture", tex3)).build();
		ConfiguredModel[] pressed = ConfiguredModel.builder()
			.weight(10).modelFile(models().withExistingParent(plateDir + name(plate) + "_down", "pressure_plate_down").texture("texture", tex0)).nextModel()
			.weight(10).modelFile(models().withExistingParent(plateDir + name(plate) + "_down_1", "pressure_plate_down").texture("texture", tex1)).nextModel()
			.weight(1).modelFile(models().withExistingParent(plateDir + name(plate) + "_down_2", "pressure_plate_down").texture("texture", tex2)).nextModel()
			.weight(1).modelFile(models().withExistingParent(plateDir + name(plate) + "_down_3", "pressure_plate_down").texture("texture", tex3)).build();

		getVariantBuilder(plate).partialState().with(PressurePlateBlock.POWERED, false).setModels(unpressed);
		getVariantBuilder(plate).partialState().with(PressurePlateBlock.POWERED, true).setModels(pressed);
	}

	protected void woodButton(Block button, String texName, String variant) {
		String buttonDir = "block/wood/button/" + variant + "/";

		Identifier tex0 = prefix("block/wood/" + texName + "_0");
		Identifier tex1 = prefix("block/wood/" + texName + "_1");
		Identifier tex2 = prefix("block/wood/" + texName + "_2");
		Identifier tex3 = prefix("block/wood/" + texName + "_3");
		ModelFile unpressed0 = models().withExistingParent(buttonDir + name(button), "button").texture("texture", tex0);
		ModelFile pressed0 = models().withExistingParent(buttonDir + name(button) + "_pressed", "button_pressed").texture("texture", tex0);
		ModelFile unpressed1 = models().withExistingParent(buttonDir + name(button) + "_1", "button").texture("texture", tex1);
		ModelFile pressed1 = models().withExistingParent(buttonDir + name(button) + "_pressed_1", "button_pressed").texture("texture", tex1);
		ModelFile unpressed2 = models().withExistingParent(buttonDir + name(button) + "_2", "button").texture("texture", tex2);
		ModelFile pressed2 = models().withExistingParent(buttonDir + name(button) + "_pressed_2", "button_pressed").texture("texture", tex2);
		ModelFile unpressed3 = models().withExistingParent(buttonDir + name(button) + "_3", "button").texture("texture", tex3);
		ModelFile pressed3 = models().withExistingParent(buttonDir + name(button) + "_pressed_3", "button_pressed").texture("texture", tex3);

		getVariantBuilder(button).forAllStates(state -> {
			ModelFile model0 = state.getValue(ButtonBlock.POWERED) ? pressed0 : unpressed0;
			ModelFile model1 = state.getValue(ButtonBlock.POWERED) ? pressed1 : unpressed1;
			ModelFile model2 = state.getValue(ButtonBlock.POWERED) ? pressed2 : unpressed2;
			ModelFile model3 = state.getValue(ButtonBlock.POWERED) ? pressed3 : unpressed3;
			int rotX = switch (state.getValue(FaceAttachedHorizontalDirectionalBlock.FACE)) {
				case WALL -> 90;
				case FLOOR -> 0;
				case CEILING -> 180;
			};
			int rotY = 0;
			if (state.getValue(FaceAttachedHorizontalDirectionalBlock.FACE) == AttachFace.CEILING) {
				switch (state.getValue(HorizontalDirectionalBlock.FACING)) {
					case NORTH -> rotY = 180;
					case WEST -> rotY = 90;
					case EAST -> rotY = 270;
				}
			} else {
				switch (state.getValue(HorizontalDirectionalBlock.FACING)) {
					case SOUTH -> rotY = 180;
					case WEST -> rotY = 270;
					case EAST -> rotY = 90;
				}
			}
			boolean uvlock = state.getValue(FaceAttachedHorizontalDirectionalBlock.FACE) == AttachFace.WALL;

			return ConfiguredModel.builder()
				.weight(10).uvLock(uvlock).rotationX(rotX).rotationY(rotY).modelFile(model0).nextModel()
				.weight(10).uvLock(uvlock).rotationX(rotX).rotationY(rotY).modelFile(model1).nextModel()
				.weight(1).uvLock(uvlock).rotationX(rotX).rotationY(rotY).modelFile(model2).nextModel()
				.weight(1).uvLock(uvlock).rotationX(rotX).rotationY(rotY).modelFile(model3)
				.build();
		});
	}

	protected void woodStairs(StairBlock block, String texName, String variant) {
		String stairsDir = "block/wood/stairs/" + variant + "/";

		Identifier tex0 = prefix("block/wood/" + texName + "_0");
		Identifier tex1 = prefix("block/wood/" + texName + "_1");
		Identifier tex2 = prefix("block/wood/" + texName + "_2");
		Identifier tex3 = prefix("block/wood/" + texName + "_3");
		ModelFile main0 = models().stairs(stairsDir + name(block), tex0, tex0, tex0);
		ModelFile main1 = models().stairs(stairsDir + name(block) + "_1", tex1, tex1, tex1);
		ModelFile main2 = models().stairs(stairsDir + name(block) + "_2", tex2, tex2, tex2);
		ModelFile main3 = models().stairs(stairsDir + name(block) + "_3", tex3, tex3, tex3);
		ModelFile inner0 = models().stairsInner(stairsDir + name(block) + "_inner", tex0, tex0, tex0);
		ModelFile inner1 = models().stairsInner(stairsDir + name(block) + "_inner_1", tex1, tex1, tex1);
		ModelFile inner2 = models().stairsInner(stairsDir + name(block) + "_inner_2", tex2, tex2, tex2);
		ModelFile inner3 = models().stairsInner(stairsDir + name(block) + "_inner_3", tex3, tex3, tex3);
		ModelFile outer0 = models().stairsOuter(stairsDir + name(block) + "_outer", tex0, tex0, tex0);
		ModelFile outer1 = models().stairsOuter(stairsDir + name(block) + "_outer_1", tex1, tex1, tex1);
		ModelFile outer2 = models().stairsOuter(stairsDir + name(block) + "_outer_2", tex2, tex2, tex2);
		ModelFile outer3 = models().stairsOuter(stairsDir + name(block) + "_outer_3", tex3, tex3, tex3);
		// [VanillaCopy] super.stairsBlock, but multiple files returned each time
		getVariantBuilder(block)
			.forAllStatesExcept(state -> {
				Direction facing = state.getValue(StairBlock.FACING);
				Half half = state.getValue(StairBlock.HALF);
				StairsShape shape = state.getValue(StairBlock.SHAPE);
				int yRot = (int) facing.getClockWise().toYRot(); // Stairs model is rotated 90 degrees clockwise for some reason
				if (shape == StairsShape.INNER_LEFT || shape == StairsShape.OUTER_LEFT) {
					yRot += 270; // Left facing stairs are rotated 90 degrees clockwise
				}
				if (shape != StairsShape.STRAIGHT && half == Half.TOP) {
					yRot += 90; // Top stairs are rotated 90 degrees clockwise
				}
				yRot %= 360;
				boolean uvlock = yRot != 0 || half == Half.TOP; // Don't set uvlock for states that have no rotation
				return ConfiguredModel.builder()
					.weight(10)
					.modelFile(shape == StairsShape.STRAIGHT ? main0 : shape == StairsShape.INNER_LEFT || shape == StairsShape.INNER_RIGHT ? inner0 : outer0)
					.rotationX(half == Half.BOTTOM ? 0 : 180).rotationY(yRot).uvLock(uvlock)
					.nextModel()

					.weight(10)
					.modelFile(shape == StairsShape.STRAIGHT ? main1 : shape == StairsShape.INNER_LEFT || shape == StairsShape.INNER_RIGHT ? inner1 : outer1)
					.rotationX(half == Half.BOTTOM ? 0 : 180).rotationY(yRot).uvLock(uvlock)
					.nextModel()

					.weight(1)
					.modelFile(shape == StairsShape.STRAIGHT ? main2 : shape == StairsShape.INNER_LEFT || shape == StairsShape.INNER_RIGHT ? inner2 : outer2)
					.rotationX(half == Half.BOTTOM ? 0 : 180).rotationY(yRot).uvLock(uvlock)
					.nextModel()

					.weight(1)
					.modelFile(shape == StairsShape.STRAIGHT ? main3 : shape == StairsShape.INNER_LEFT || shape == StairsShape.INNER_RIGHT ? inner3 : outer3)
					.rotationX(half == Half.BOTTOM ? 0 : 180).rotationY(yRot).uvLock(uvlock)
					.build();
			}, StairBlock.WATERLOGGED);
	}

	protected void bisectedStairsBlock(DeferredHolder<Block, StairBlock> block, Identifier side, Identifier end, Identifier middle) {
		this.bisectedStairsBlock(block, block.getId().getPath(), side, end, middle);
	}

	protected void bisectedStairsBlock(DeferredHolder<Block, StairBlock> block, String name, Identifier side, Identifier end, Identifier middle) {
		ModelFile stairs = this.models().withExistingParent(name, prefix("block/util/bisected_stairs")).texture("side", side).texture("end", end).texture("middle", middle);
		ModelFile stairsInner = this.models().withExistingParent(name + "_inner", prefix("block/util/bisected_inner_stairs")).texture("side", side).texture("end", end).texture("middle", middle);
		ModelFile stairsOuter = this.models().withExistingParent(name + "_outer", prefix("block/util/bisected_outer_stairs")).texture("side", side).texture("end", end).texture("middle", middle);

		this.stairsBlock(block.get(), stairs, stairsInner, stairsOuter);
	}

	protected Identifier key(Block block) {
		return BuiltInRegistries.BLOCK.getKey(block);
	}

	protected String name(Block block) {
		return key(block).getPath();
	}
}
