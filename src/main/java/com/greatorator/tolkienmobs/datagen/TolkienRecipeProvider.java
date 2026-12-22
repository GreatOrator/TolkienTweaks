package com.greatorator.tolkienmobs.datagen;

import com.greatorator.tolkienmobs.datagen.helpers.TolkienRecipeHelper;
import com.greatorator.tolkienmobs.init.TolkienBlocks;
import com.greatorator.tolkienmobs.init.TolkienItems;
import com.greatorator.tolkienmobs.init.TolkienTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class TolkienRecipeProvider extends TolkienRecipeHelper {
    public TolkienRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
        super(registries, output);
    }

    @Override
    protected void buildRecipes() {
        // 1.21.4 keeps the output on the provider; the local alias keeps the body's call sites as they were.
        RecipeOutput pRecipeOutput = this.output;
            //Smelting & Blasting
        List<ItemLike> MITHRIL_SMELTABLES = List.of(TolkienItems.RAW_MITHRIL,
                TolkienBlocks.ORE_MITHRIL, TolkienBlocks.ORE_END_MITHRIL, TolkienBlocks.ORE_NETHER_MITHRIL, TolkienBlocks.ORE_DEEPSLATE_MITHRIL);
        List<ItemLike> MORGULIRON_SMELTABLES = List.of(TolkienItems.RAW_MORGULIRON,
                TolkienBlocks.ORE_MORGULIRON, TolkienBlocks.ORE_END_MORGULIRON, TolkienBlocks.ORE_NETHER_MORGULIRON, TolkienBlocks.ORE_DEEPSLATE_MORGULIRON);
        List<ItemLike> AMMOLITE_SMELTABLES = List.of(TolkienItems.GEM_AMMOLITE,
                TolkienBlocks.ORE_AMMOLITE, TolkienBlocks.ORE_END_AMMOLITE, TolkienBlocks.ORE_NETHER_AMMOLITE, TolkienBlocks.ORE_DEEPSLATE_AMMOLITE);

        fireplaceRecipe(pRecipeOutput, SizedIngredient.of(TolkienItems.CRAM.get(), 1), SizedIngredient.of(TolkienItems.FOOD_HONEY.get(), 1), TolkienItems.LEMBAS.get(), 1);
        fireplaceFoodRecipe(pRecipeOutput, SizedIngredient.of(Items.POTATO, 1), Items.BAKED_POTATO, 1);
        fireplaceFoodRecipe(pRecipeOutput, SizedIngredient.of(Items.BEEF, 1), Items.COOKED_BEEF, 1);
        fireplaceFoodRecipe(pRecipeOutput, SizedIngredient.of(Items.PORKCHOP, 1), Items.COOKED_PORKCHOP, 1);
        fireplaceFoodRecipe(pRecipeOutput, SizedIngredient.of(Items.MUTTON, 1), Items.COOKED_MUTTON, 1);
        fireplaceFoodRecipe(pRecipeOutput, SizedIngredient.of(Items.CHICKEN, 1), Items.COOKED_CHICKEN, 1);
        fireplaceFoodRecipe(pRecipeOutput, SizedIngredient.of(Items.COD, 1), Items.COOKED_COD, 1);
        fireplaceFoodRecipe(pRecipeOutput, SizedIngredient.of(Items.RABBIT, 1), Items.COOKED_RABBIT, 1);
        fireplaceFoodRecipe(pRecipeOutput, SizedIngredient.of(Items.SALMON, 1), Items.COOKED_SALMON, 1);
        fireplaceFoodRecipe(pRecipeOutput, SizedIngredient.of(TolkienItems.MONSTER_FLESH, 1), Items.LEATHER, 1);
        fireplaceFoodRecipe(pRecipeOutput, SizedIngredient.of(Items.WHEAT, 3), Items.BREAD, 2);
        fireplaceRecipe(pRecipeOutput, SizedIngredient.of(Items.WHEAT, 2), SizedIngredient.of(Items.COCOA_BEANS, 1), Items.COOKIE, 12);
        fireplaceRecipe(pRecipeOutput, SizedIngredient.of(Items.CAKE, 1), SizedIngredient.of(TolkienItems.FOOD_HONEY, 1), TolkienItems.HONEY_CAKE, 1);

        oreSmelting(pRecipeOutput, MITHRIL_SMELTABLES, RecipeCategory.MISC, TolkienItems.INGOT_MITHRIL.get(), 0.25f, 200, "ingot_mithril");
        oreSmelting(pRecipeOutput, MORGULIRON_SMELTABLES, RecipeCategory.MISC, TolkienItems.INGOT_MORGULIRON.get(), 0.25f, 200, "ingot_morguliron");
        oreSmelting(pRecipeOutput, AMMOLITE_SMELTABLES, RecipeCategory.MISC, TolkienItems.GEM_AMMOLITE.get(), 0.25f, 200, "gem_ammolite");

        oreBlasting(pRecipeOutput, MITHRIL_SMELTABLES, RecipeCategory.MISC, TolkienItems.INGOT_MITHRIL.get(), 0.25f, 100, "ingot_mithril");
        oreBlasting(pRecipeOutput, MORGULIRON_SMELTABLES, RecipeCategory.MISC, TolkienItems.INGOT_MORGULIRON.get(), 0.25f, 100, "ingot_morguliron");
        oreBlasting(pRecipeOutput, AMMOLITE_SMELTABLES, RecipeCategory.MISC, TolkienItems.GEM_AMMOLITE.get(), 0.25f, 100, "gem_ammolite");

        smeltingList(TolkienBlocks.COBBLED_DARK_STONE, pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, TolkienBlocks.DARK_STONE, 0.25F, 200);
        smeltingList(TolkienBlocks.DARK_STONE, pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, TolkienBlocks.SMOOTH_DARK_STONE, 0.25F, 200);
        smeltingList(TolkienBlocks.COBBLED_DWARVEN_STONE, pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, TolkienBlocks.DWARVEN_STONE, 0.25F, 200);
        smeltingList(TolkienBlocks.DWARVEN_STONE, pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, TolkienBlocks.SMOOTH_DWARVEN_STONE, 0.25F, 200);
        smeltingList(TolkienBlocks.COBBLED_ELVEN_MARBLE, pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, TolkienBlocks.ELVEN_MARBLE, 0.25F, 200);
        smeltingList(TolkienBlocks.ELVEN_MARBLE, pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, TolkienBlocks.SMOOTH_ELVEN_MARBLE, 0.25F, 200);
        smeltingList(TolkienBlocks.COBBLED_MOUNTAIN_STONE, pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, TolkienBlocks.MOUNTAIN_STONE, 0.25F, 200);
        smeltingList(TolkienBlocks.MOUNTAIN_STONE, pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, TolkienBlocks.SMOOTH_MOUNTAIN_STONE, 0.25F, 200);
        smeltingList(TolkienBlocks.COBBLED_IRON_STONE, pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, TolkienBlocks.IRON_STONE, 0.25F, 200);
        smeltingList(TolkienBlocks.IRON_STONE, pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, TolkienBlocks.SMOOTH_IRON_STONE, 0.25F, 200);
        smeltingList(TolkienBlocks.COBBLED_ANGAINOR, pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, TolkienBlocks.ANGAINOR, 0.25F, 200);
        smeltingList(TolkienBlocks.ANGAINOR, pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, TolkienBlocks.SMOOTH_ANGAINOR, 0.25F, 200);

        blastingList(TolkienBlocks.COBBLED_DARK_STONE, pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, TolkienBlocks.DARK_STONE, 0.25F, 100);
        blastingList(TolkienBlocks.DARK_STONE, pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, TolkienBlocks.SMOOTH_DARK_STONE, 0.25F, 100);
        blastingList(TolkienBlocks.COBBLED_DWARVEN_STONE, pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, TolkienBlocks.DWARVEN_STONE, 0.25F, 100);
        blastingList(TolkienBlocks.DWARVEN_STONE, pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, TolkienBlocks.SMOOTH_DWARVEN_STONE, 0.25F, 100);
        blastingList(TolkienBlocks.COBBLED_ELVEN_MARBLE, pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, TolkienBlocks.ELVEN_MARBLE, 0.25F, 100);
        blastingList(TolkienBlocks.ELVEN_MARBLE, pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, TolkienBlocks.SMOOTH_ELVEN_MARBLE, 0.25F, 100);
        blastingList(TolkienBlocks.COBBLED_MOUNTAIN_STONE, pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, TolkienBlocks.MOUNTAIN_STONE, 0.25F, 100);
        blastingList(TolkienBlocks.MOUNTAIN_STONE, pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, TolkienBlocks.SMOOTH_MOUNTAIN_STONE, 0.25F, 100);
        blastingList(TolkienBlocks.COBBLED_IRON_STONE, pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, TolkienBlocks.IRON_STONE, 0.25F, 100);
        blastingList(TolkienBlocks.IRON_STONE, pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, TolkienBlocks.SMOOTH_IRON_STONE, 0.25F, 100);
        blastingList(TolkienBlocks.COBBLED_ANGAINOR, pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, TolkienBlocks.ANGAINOR, 0.25F, 100);
        blastingList(TolkienBlocks.ANGAINOR, pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, TolkienBlocks.SMOOTH_ANGAINOR, 0.25F, 100);

        //Everything Else
        woodListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "mallorn", TolkienBlocks.PLANKS_MALLORN.get(), TolkienBlocks.LOG_MALLORN.get(), TolkienBlocks.WOOD_MALLORN.get(), TolkienBlocks.STAIRS_MALLORN.get(), TolkienBlocks.SLAB_MALLORN.get(), TolkienBlocks.PRESSURE_PLATE_MALLORN.get(), TolkienBlocks.MALLORN_BUTTON.get(), TolkienBlocks.DOOR_MALLORN.get(), TolkienBlocks.TRAPDOOR_MALLORN.get(), TolkienBlocks.FENCE_MALLORN.get(), TolkienBlocks.FENCE_GATE_MALLORN.get(), TolkienBlocks.MALLORN_SIGN.get(), TolkienBlocks.MALLORN_HANGING_SIGN.get(), TolkienBlocks.LADDER_MALLORN.get(), TolkienItems.MALLORN_BOAT, TolkienItems.MALLORN_CHEST_BOAT, TolkienBlocks.TORCH_MALLORN, TolkienBlocks.BARREL_MALLORN, TolkienBlocks.LEAFPILE_MALLORN, TolkienBlocks.LEAVES_MALLORN);
        shelfRecipe(pRecipeOutput, "mallorn", TolkienBlocks.SHELF_MALLORN.get(), TolkienBlocks.STRIPPED_MALLORN_LOG.get());
        woodListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "mirkwood", TolkienBlocks.PLANKS_MIRKWOOD.get(), TolkienBlocks.LOG_MIRKWOOD.get(), TolkienBlocks.WOOD_MIRKWOOD.get(), TolkienBlocks.STAIRS_MIRKWOOD.get(), TolkienBlocks.SLAB_MIRKWOOD.get(), TolkienBlocks.PRESSURE_PLATE_MIRKWOOD.get(), TolkienBlocks.MIRKWOOD_BUTTON.get(), TolkienBlocks.DOOR_MIRKWOOD.get(), TolkienBlocks.TRAPDOOR_MIRKWOOD.get(), TolkienBlocks.FENCE_MIRKWOOD.get(), TolkienBlocks.FENCE_GATE_MIRKWOOD.get(), TolkienBlocks.MIRKWOOD_SIGN.get(), TolkienBlocks.MIRKWOOD_HANGING_SIGN.get(), TolkienBlocks.LADDER_MIRKWOOD.get(), TolkienItems.MIRKWOOD_BOAT, TolkienItems.MIRKWOOD_CHEST_BOAT, TolkienBlocks.TORCH_MIRKWOOD, TolkienBlocks.BARREL_MIRKWOOD, TolkienBlocks.LEAFPILE_MIRKWOOD, TolkienBlocks.LEAVES_MIRKWOOD);
        shelfRecipe(pRecipeOutput, "mirkwood", TolkienBlocks.SHELF_MIRKWOOD.get(), TolkienBlocks.STRIPPED_MIRKWOOD_LOG.get());
        woodListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "culumalda", TolkienBlocks.PLANKS_CULUMALDA.get(), TolkienBlocks.LOG_CULUMALDA.get(), TolkienBlocks.WOOD_CULUMALDA.get(), TolkienBlocks.STAIRS_CULUMALDA.get(), TolkienBlocks.SLAB_CULUMALDA.get(), TolkienBlocks.PRESSURE_PLATE_CULUMALDA.get(), TolkienBlocks.CULUMALDA_BUTTON.get(), TolkienBlocks.DOOR_CULUMALDA.get(), TolkienBlocks.TRAPDOOR_CULUMALDA.get(), TolkienBlocks.FENCE_CULUMALDA.get(), TolkienBlocks.FENCE_GATE_CULUMALDA.get(), TolkienBlocks.CULUMALDA_SIGN.get(), TolkienBlocks.CULUMALDA_HANGING_SIGN.get(), TolkienBlocks.LADDER_CULUMALDA.get(), TolkienItems.CULUMALDA_BOAT, TolkienItems.CULUMALDA_CHEST_BOAT, TolkienBlocks.TORCH_CULUMALDA, TolkienBlocks.BARREL_CULUMALDA, TolkienBlocks.LEAFPILE_CULUMALDA, TolkienBlocks.LEAVES_CULUMALDA);
        shelfRecipe(pRecipeOutput, "culumalda", TolkienBlocks.SHELF_CULUMALDA.get(), TolkienBlocks.STRIPPED_CULUMALDA_LOG.get());
        woodListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "lebethron", TolkienBlocks.PLANKS_LEBETHRON.get(), TolkienBlocks.LOG_LEBETHRON.get(), TolkienBlocks.WOOD_LEBETHRON.get(), TolkienBlocks.STAIRS_LEBETHRON.get(), TolkienBlocks.SLAB_LEBETHRON.get(), TolkienBlocks.PRESSURE_PLATE_LEBETHRON.get(), TolkienBlocks.LEBETHRON_BUTTON.get(), TolkienBlocks.DOOR_LEBETHRON.get(), TolkienBlocks.TRAPDOOR_LEBETHRON.get(), TolkienBlocks.FENCE_LEBETHRON.get(), TolkienBlocks.FENCE_GATE_LEBETHRON.get(), TolkienBlocks.LEBETHRON_SIGN.get(), TolkienBlocks.LEBETHRON_HANGING_SIGN.get(), TolkienBlocks.LADDER_LEBETHRON.get(), TolkienItems.LEBETHRON_BOAT, TolkienItems.LEBETHRON_CHEST_BOAT, TolkienBlocks.TORCH_LEBETHRON, TolkienBlocks.BARREL_LEBETHRON, TolkienBlocks.LEAFPILE_LEBETHRON, TolkienBlocks.LEAVES_LEBETHRON);
        shelfRecipe(pRecipeOutput, "lebethron", TolkienBlocks.SHELF_LEBETHRON.get(), TolkienBlocks.STRIPPED_LEBETHRON_LOG.get());
        woodListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "fangornoak", TolkienBlocks.PLANKS_FANGORNOAK.get(), TolkienBlocks.LOG_FANGORNOAK.get(), TolkienBlocks.WOOD_FANGORNOAK.get(), TolkienBlocks.STAIRS_FANGORNOAK.get(), TolkienBlocks.SLAB_FANGORNOAK.get(), TolkienBlocks.PRESSURE_PLATE_FANGORNOAK.get(), TolkienBlocks.FANGORNOAK_BUTTON.get(), TolkienBlocks.DOOR_FANGORNOAK.get(), TolkienBlocks.TRAPDOOR_FANGORNOAK.get(), TolkienBlocks.FENCE_FANGORNOAK.get(), TolkienBlocks.FENCE_GATE_FANGORNOAK.get(), TolkienBlocks.FANGORNOAK_SIGN.get(), TolkienBlocks.FANGORNOAK_HANGING_SIGN.get(), TolkienBlocks.LADDER_FANGORNOAK.get(), TolkienItems.FANGORNOAK_BOAT, TolkienItems.FANGORNOAK_CHEST_BOAT, TolkienBlocks.TORCH_FANGORNOAK, TolkienBlocks.BARREL_FANGORNOAK, TolkienBlocks.LEAFPILE_FANGORNOAK, TolkienBlocks.LEAVES_FANGORNOAK);
        shelfRecipe(pRecipeOutput, "fangornoak", TolkienBlocks.SHELF_FANGORNOAK.get(), TolkienBlocks.STRIPPED_FANGORNOAK_LOG.get());
        woodListRecipeNoLeaves(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "deadwood", TolkienBlocks.PLANKS_DEADWOOD.get(), TolkienBlocks.LOG_DEADWOOD.get(), TolkienBlocks.WOOD_DEADWOOD.get(), TolkienBlocks.STAIRS_DEADWOOD.get(), TolkienBlocks.SLAB_DEADWOOD.get(), TolkienBlocks.PRESSURE_PLATE_DEADWOOD.get(), TolkienBlocks.DEADWOOD_BUTTON.get(), TolkienBlocks.DOOR_DEADWOOD.get(), TolkienBlocks.TRAPDOOR_DEADWOOD.get(), TolkienBlocks.FENCE_DEADWOOD.get(), TolkienBlocks.FENCE_GATE_DEADWOOD.get(), TolkienBlocks.DEADWOOD_SIGN.get(), TolkienBlocks.DEADWOOD_HANGING_SIGN.get(), TolkienBlocks.LADDER_DEADWOOD.get(), TolkienItems.DEADWOOD_BOAT, TolkienItems.DEADWOOD_CHEST_BOAT, TolkienBlocks.TORCH_DEADWOOD, TolkienBlocks.BARREL_DEADWOOD);
        shelfRecipe(pRecipeOutput, "deadwood", TolkienBlocks.SHELF_DEADWOOD.get(), TolkienBlocks.STRIPPED_DEADWOOD_LOG.get());
        woodListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "dwarven_maple", TolkienBlocks.PLANKS_DWARVEN_MAPLE.get(), TolkienBlocks.LOG_DWARVEN_MAPLE.get(), TolkienBlocks.WOOD_DWARVEN_MAPLE.get(), TolkienBlocks.STAIRS_DWARVEN_MAPLE.get(), TolkienBlocks.SLAB_DWARVEN_MAPLE.get(), TolkienBlocks.PRESSURE_PLATE_DWARVEN_MAPLE.get(), TolkienBlocks.DWARVEN_MAPLE_BUTTON.get(), TolkienBlocks.DOOR_DWARVEN_MAPLE.get(), TolkienBlocks.TRAPDOOR_DWARVEN_MAPLE.get(), TolkienBlocks.FENCE_DWARVEN_MAPLE.get(), TolkienBlocks.FENCE_GATE_DWARVEN_MAPLE.get(), TolkienBlocks.DWARVEN_MAPLE_SIGN.get(), TolkienBlocks.DWARVEN_MAPLE_HANGING_SIGN.get(), TolkienBlocks.LADDER_DWARVEN_MAPLE.get(), TolkienItems.DWARVEN_MAPLE_BOAT, TolkienItems.DWARVEN_MAPLE_CHEST_BOAT, TolkienBlocks.TORCH_DWARVEN_MAPLE, TolkienBlocks.BARREL_DWARVEN_MAPLE, TolkienBlocks.LEAFPILE_DWARVEN_MAPLE, TolkienBlocks.LEAVES_DWARVEN_MAPLE);
        shelfRecipe(pRecipeOutput, "dwarven_maple", TolkienBlocks.SHELF_DWARVEN_MAPLE.get(), TolkienBlocks.STRIPPED_DWARVEN_MAPLE_LOG.get());

        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "dark_stone", TolkienBlocks.WALL_DARK_STONE.get(), TolkienBlocks.DARK_STONE_BUTTON.get(), TolkienBlocks.STAIRS_DARK_STONE.get(), TolkienBlocks.DARK_STONE.get(), TolkienBlocks.SLAB_DARK_STONE.get(), TolkienBlocks.PRESSURE_PLATE_DARK_STONE.get());
        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "chiseled_dark_stone_bricks", TolkienBlocks.WALL_CHISELED_DARK_STONE_BRICKS.get(), TolkienBlocks.CHISELED_DARK_STONE_BRICKS_BUTTON.get(), TolkienBlocks.STAIRS_CHISELED_DARK_STONE_BRICKS.get(), TolkienBlocks.CHISELED_DARK_STONE_BRICKS.get(), TolkienBlocks.SLAB_CHISELED_DARK_STONE_BRICKS.get(), TolkienBlocks.PRESSURE_PLATE_CHISELED_DARK_STONE_BRICKS.get());
        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "dark_stone_bricks", TolkienBlocks.WALL_DARK_STONE_BRICKS.get(), TolkienBlocks.DARK_STONE_BRICKS_BUTTON.get(), TolkienBlocks.STAIRS_DARK_STONE_BRICKS.get(), TolkienBlocks.DARK_STONE_BRICKS.get(), TolkienBlocks.SLAB_DARK_STONE_BRICKS.get(), TolkienBlocks.PRESSURE_PLATE_DARK_STONE_BRICKS.get());
        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "mossy_cobbled_dark_stone", TolkienBlocks.WALL_MOSSY_COBBLED_DARK_STONE.get(), TolkienBlocks.MOSSY_COBBLED_DARK_STONE_BUTTON.get(), TolkienBlocks.STAIRS_MOSSY_COBBLED_DARK_STONE.get(), TolkienBlocks.MOSSY_COBBLED_DARK_STONE.get(), TolkienBlocks.SLAB_MOSSY_COBBLED_DARK_STONE.get(), TolkienBlocks.PRESSURE_PLATE_MOSSY_COBBLED_DARK_STONE.get());
        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "mossy_dark_stone_bricks", TolkienBlocks.WALL_MOSSY_DARK_STONE_BRICKS.get(), TolkienBlocks.MOSSY_DARK_STONE_BRICKS_BUTTON.get(), TolkienBlocks.STAIRS_MOSSY_DARK_STONE_BRICKS.get(), TolkienBlocks.MOSSY_DARK_STONE_BRICKS.get(), TolkienBlocks.SLAB_MOSSY_DARK_STONE_BRICKS.get(), TolkienBlocks.PRESSURE_PLATE_MOSSY_DARK_STONE_BRICKS.get());
        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "cracked_dark_stone_bricks", TolkienBlocks.WALL_CRACKED_DARK_STONE_BRICKS.get(), TolkienBlocks.CRACKED_DARK_STONE_BRICKS_BUTTON.get(), TolkienBlocks.STAIRS_CRACKED_DARK_STONE_BRICKS.get(), TolkienBlocks.CRACKED_DARK_STONE_BRICKS.get(), TolkienBlocks.SLAB_CRACKED_DARK_STONE_BRICKS.get(), TolkienBlocks.PRESSURE_PLATE_CRACKED_DARK_STONE_BRICKS.get());
        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "cobbled_dark_stone", TolkienBlocks.WALL_COBBLED_DARK_STONE.get(), TolkienBlocks.COBBLED_DARK_STONE_BUTTON.get(), TolkienBlocks.STAIRS_COBBLED_DARK_STONE.get(), TolkienBlocks.COBBLED_DARK_STONE.get(), TolkienBlocks.SLAB_COBBLED_DARK_STONE.get(), TolkienBlocks.PRESSURE_PLATE_COBBLED_DARK_STONE.get());
        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "smooth_dark_stone", TolkienBlocks.WALL_SMOOTH_DARK_STONE.get(), TolkienBlocks.SMOOTH_DARK_STONE_BUTTON.get(), TolkienBlocks.STAIRS_SMOOTH_DARK_STONE.get(), TolkienBlocks.SMOOTH_DARK_STONE.get(), TolkienBlocks.SLAB_SMOOTH_DARK_STONE.get(), TolkienBlocks.PRESSURE_PLATE_SMOOTH_DARK_STONE.get());
        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "dwarven_stone", TolkienBlocks.WALL_DWARVEN_STONE.get(), TolkienBlocks.DWARVEN_STONE_BUTTON.get(), TolkienBlocks.STAIRS_DWARVEN_STONE.get(), TolkienBlocks.DWARVEN_STONE.get(), TolkienBlocks.SLAB_DWARVEN_STONE.get(), TolkienBlocks.PRESSURE_PLATE_DWARVEN_STONE.get());
        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "cobbled_dwarven_stone", TolkienBlocks.WALL_COBBLED_DWARVEN_STONE.get(), TolkienBlocks.COBBLED_DWARVEN_STONE_BUTTON.get(), TolkienBlocks.STAIRS_COBBLED_DWARVEN_STONE.get(), TolkienBlocks.COBBLED_DWARVEN_STONE.get(), TolkienBlocks.SLAB_COBBLED_DWARVEN_STONE.get(), TolkienBlocks.PRESSURE_PLATE_COBBLED_DWARVEN_STONE.get());
        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "mossy_dwarven_stone_bricks", TolkienBlocks.WALL_MOSSY_DWARVEN_STONE_BRICKS.get(), TolkienBlocks.MOSSY_DWARVEN_STONE_BRICKS_BUTTON.get(), TolkienBlocks.STAIRS_MOSSY_DWARVEN_STONE_BRICKS.get(), TolkienBlocks.MOSSY_DWARVEN_STONE_BRICKS.get(), TolkienBlocks.SLAB_MOSSY_DWARVEN_STONE_BRICKS.get(), TolkienBlocks.PRESSURE_PLATE_MOSSY_DWARVEN_STONE_BRICKS.get());
        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "mossy_cobbled_dwarven_stone", TolkienBlocks.WALL_MOSSY_COBBLED_DWARVEN_STONE.get(), TolkienBlocks.MOSSY_COBBLED_DWARVEN_STONE_BUTTON.get(), TolkienBlocks.STAIRS_MOSSY_COBBLED_DWARVEN_STONE.get(), TolkienBlocks.MOSSY_COBBLED_DWARVEN_STONE.get(), TolkienBlocks.SLAB_MOSSY_COBBLED_DWARVEN_STONE.get(), TolkienBlocks.PRESSURE_PLATE_MOSSY_COBBLED_DWARVEN_STONE.get());
        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "smooth_dwarven_stone", TolkienBlocks.WALL_SMOOTH_DWARVEN_STONE.get(), TolkienBlocks.SMOOTH_DWARVEN_STONE_BUTTON.get(), TolkienBlocks.STAIRS_SMOOTH_DWARVEN_STONE.get(), TolkienBlocks.SMOOTH_DWARVEN_STONE.get(), TolkienBlocks.SLAB_SMOOTH_DWARVEN_STONE.get(), TolkienBlocks.PRESSURE_PLATE_SMOOTH_DWARVEN_STONE.get());
        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "chiseled_dwarven_stone_bricks", TolkienBlocks.WALL_CHISELED_DWARVEN_STONE_BRICKS.get(), TolkienBlocks.CHISELED_DWARVEN_STONE_BRICKS_BUTTON.get(), TolkienBlocks.STAIRS_CHISELED_DWARVEN_STONE_BRICKS.get(), TolkienBlocks.CHISELED_DWARVEN_STONE_BRICKS.get(), TolkienBlocks.SLAB_CHISELED_DWARVEN_STONE_BRICKS.get(), TolkienBlocks.PRESSURE_PLATE_CHISELED_DWARVEN_STONE_BRICKS.get());
        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "dwarven_stone_bricks", TolkienBlocks.WALL_DWARVEN_STONE_BRICKS.get(), TolkienBlocks.DWARVEN_STONE_BRICKS_BUTTON.get(), TolkienBlocks.STAIRS_DWARVEN_STONE_BRICKS.get(), TolkienBlocks.DWARVEN_STONE_BRICKS.get(), TolkienBlocks.SLAB_DWARVEN_STONE_BRICKS.get(), TolkienBlocks.PRESSURE_PLATE_DWARVEN_STONE_BRICKS.get());
        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "cracked_dwarven_stone_bricks", TolkienBlocks.WALL_CRACKED_DWARVEN_STONE_BRICKS.get(), TolkienBlocks.CRACKED_DWARVEN_STONE_BRICKS_BUTTON.get(), TolkienBlocks.STAIRS_CRACKED_DWARVEN_STONE_BRICKS.get(), TolkienBlocks.CRACKED_DWARVEN_STONE_BRICKS.get(), TolkienBlocks.SLAB_CRACKED_DWARVEN_STONE_BRICKS.get(), TolkienBlocks.PRESSURE_PLATE_CRACKED_DWARVEN_STONE_BRICKS.get());
        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "mountain_stone", TolkienBlocks.WALL_MOUNTAIN_STONE.get(), TolkienBlocks.MOUNTAIN_STONE_BUTTON.get(), TolkienBlocks.STAIRS_MOUNTAIN_STONE.get(), TolkienBlocks.MOUNTAIN_STONE.get(), TolkienBlocks.SLAB_MOUNTAIN_STONE.get(), TolkienBlocks.PRESSURE_PLATE_MOUNTAIN_STONE.get());
        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "chiseled_mountain_stone_bricks", TolkienBlocks.WALL_CHISELED_MOUNTAIN_STONE_BRICKS.get(), TolkienBlocks.CHISELED_MOUNTAIN_STONE_BRICKS_BUTTON.get(), TolkienBlocks.STAIRS_CHISELED_MOUNTAIN_STONE_BRICKS.get(), TolkienBlocks.CHISELED_MOUNTAIN_STONE_BRICKS.get(), TolkienBlocks.SLAB_CHISELED_MOUNTAIN_STONE_BRICKS.get(), TolkienBlocks.PRESSURE_PLATE_CHISELED_MOUNTAIN_STONE_BRICKS.get());
        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "mountain_stone_bricks", TolkienBlocks.WALL_MOUNTAIN_STONE_BRICKS.get(), TolkienBlocks.MOUNTAIN_STONE_BRICKS_BUTTON.get(), TolkienBlocks.STAIRS_MOUNTAIN_STONE_BRICKS.get(), TolkienBlocks.MOUNTAIN_STONE_BRICKS.get(), TolkienBlocks.SLAB_MOUNTAIN_STONE_BRICKS.get(), TolkienBlocks.PRESSURE_PLATE_MOUNTAIN_STONE_BRICKS.get());
        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "cracked_mountain_stone_bricks", TolkienBlocks.WALL_CRACKED_MOUNTAIN_STONE_BRICKS.get(), TolkienBlocks.CRACKED_MOUNTAIN_STONE_BRICKS_BUTTON.get(), TolkienBlocks.STAIRS_CRACKED_MOUNTAIN_STONE_BRICKS.get(), TolkienBlocks.CRACKED_MOUNTAIN_STONE_BRICKS.get(), TolkienBlocks.SLAB_CRACKED_MOUNTAIN_STONE_BRICKS.get(), TolkienBlocks.PRESSURE_PLATE_CRACKED_MOUNTAIN_STONE_BRICKS.get());
        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "cobbled_mountain_stone", TolkienBlocks.WALL_COBBLED_MOUNTAIN_STONE.get(), TolkienBlocks.COBBLED_MOUNTAIN_STONE_BUTTON.get(), TolkienBlocks.STAIRS_COBBLED_MOUNTAIN_STONE.get(), TolkienBlocks.COBBLED_MOUNTAIN_STONE.get(), TolkienBlocks.SLAB_COBBLED_MOUNTAIN_STONE.get(), TolkienBlocks.PRESSURE_PLATE_COBBLED_MOUNTAIN_STONE.get());
        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "smooth_mountain_stone", TolkienBlocks.WALL_SMOOTH_MOUNTAIN_STONE.get(), TolkienBlocks.SMOOTH_MOUNTAIN_STONE_BUTTON.get(), TolkienBlocks.STAIRS_SMOOTH_MOUNTAIN_STONE.get(), TolkienBlocks.SMOOTH_MOUNTAIN_STONE.get(), TolkienBlocks.SLAB_SMOOTH_MOUNTAIN_STONE.get(), TolkienBlocks.PRESSURE_PLATE_SMOOTH_MOUNTAIN_STONE.get());
        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "mossy_cobbled_mountain_stone", TolkienBlocks.WALL_MOSSY_COBBLED_MOUNTAIN_STONE.get(), TolkienBlocks.MOSSY_COBBLED_MOUNTAIN_STONE_BUTTON.get(), TolkienBlocks.STAIRS_MOSSY_COBBLED_MOUNTAIN_STONE.get(), TolkienBlocks.MOSSY_COBBLED_MOUNTAIN_STONE.get(), TolkienBlocks.SLAB_MOSSY_COBBLED_MOUNTAIN_STONE.get(), TolkienBlocks.PRESSURE_PLATE_MOSSY_COBBLED_MOUNTAIN_STONE.get());
        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "mossy_mountain_stone_bricks", TolkienBlocks.WALL_MOSSY_MOUNTAIN_STONE_BRICKS.get(), TolkienBlocks.MOSSY_MOUNTAIN_STONE_BRICKS_BUTTON.get(), TolkienBlocks.STAIRS_MOSSY_MOUNTAIN_STONE_BRICKS.get(), TolkienBlocks.MOSSY_MOUNTAIN_STONE_BRICKS.get(), TolkienBlocks.SLAB_MOSSY_MOUNTAIN_STONE_BRICKS.get(), TolkienBlocks.PRESSURE_PLATE_MOSSY_MOUNTAIN_STONE_BRICKS.get());
        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "elven_marble", TolkienBlocks.WALL_ELVEN_MARBLE.get(), TolkienBlocks.ELVEN_MARBLE_BUTTON.get(), TolkienBlocks.STAIRS_ELVEN_MARBLE.get(), TolkienBlocks.ELVEN_MARBLE.get(), TolkienBlocks.SLAB_ELVEN_MARBLE.get(), TolkienBlocks.PRESSURE_PLATE_ELVEN_MARBLE.get());
        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "chiseled_elven_marble_bricks", TolkienBlocks.WALL_CHISELED_ELVEN_MARBLE_BRICKS.get(), TolkienBlocks.CHISELED_ELVEN_MARBLE_BRICKS_BUTTON.get(), TolkienBlocks.STAIRS_CHISELED_ELVEN_MARBLE_BRICKS.get(), TolkienBlocks.CHISELED_ELVEN_MARBLE_BRICKS.get(), TolkienBlocks.SLAB_CHISELED_ELVEN_MARBLE_BRICKS.get(), TolkienBlocks.PRESSURE_PLATE_CHISELED_ELVEN_MARBLE_BRICKS.get());
        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "elven_marble_bricks", TolkienBlocks.WALL_ELVEN_MARBLE_BRICKS.get(), TolkienBlocks.ELVEN_MARBLE_BRICKS_BUTTON.get(), TolkienBlocks.STAIRS_ELVEN_MARBLE_BRICKS.get(), TolkienBlocks.ELVEN_MARBLE_BRICKS.get(), TolkienBlocks.SLAB_ELVEN_MARBLE_BRICKS.get(), TolkienBlocks.PRESSURE_PLATE_ELVEN_MARBLE_BRICKS.get());
        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "cracked_elven_marble_bricks", TolkienBlocks.WALL_CRACKED_ELVEN_MARBLE_BRICKS.get(), TolkienBlocks.CRACKED_ELVEN_MARBLE_BRICKS_BUTTON.get(), TolkienBlocks.STAIRS_CRACKED_ELVEN_MARBLE_BRICKS.get(), TolkienBlocks.CRACKED_ELVEN_MARBLE_BRICKS.get(), TolkienBlocks.SLAB_CRACKED_ELVEN_MARBLE_BRICKS.get(), TolkienBlocks.PRESSURE_PLATE_CRACKED_ELVEN_MARBLE_BRICKS.get());
        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "cobbled_elven_marble", TolkienBlocks.WALL_COBBLED_ELVEN_MARBLE.get(), TolkienBlocks.COBBLED_ELVEN_MARBLE_BUTTON.get(), TolkienBlocks.STAIRS_COBBLED_ELVEN_MARBLE.get(), TolkienBlocks.COBBLED_ELVEN_MARBLE.get(), TolkienBlocks.SLAB_COBBLED_ELVEN_MARBLE.get(), TolkienBlocks.PRESSURE_PLATE_COBBLED_ELVEN_MARBLE.get());
        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "smooth_elven_marble", TolkienBlocks.WALL_SMOOTH_ELVEN_MARBLE.get(), TolkienBlocks.SMOOTH_ELVEN_MARBLE_BUTTON.get(), TolkienBlocks.STAIRS_SMOOTH_ELVEN_MARBLE.get(), TolkienBlocks.SMOOTH_ELVEN_MARBLE.get(), TolkienBlocks.SLAB_SMOOTH_ELVEN_MARBLE.get(), TolkienBlocks.PRESSURE_PLATE_SMOOTH_ELVEN_MARBLE.get());
        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "mossy_elven_marble_bricks", TolkienBlocks.WALL_MOSSY_ELVEN_MARBLE_BRICKS.get(), TolkienBlocks.MOSSY_ELVEN_MARBLE_BRICKS_BUTTON.get(), TolkienBlocks.STAIRS_MOSSY_ELVEN_MARBLE_BRICKS.get(), TolkienBlocks.MOSSY_ELVEN_MARBLE_BRICKS.get(), TolkienBlocks.SLAB_MOSSY_ELVEN_MARBLE_BRICKS.get(), TolkienBlocks.PRESSURE_PLATE_MOSSY_ELVEN_MARBLE_BRICKS.get());
        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "mossy_cobbled_elven_marble", TolkienBlocks.WALL_MOSSY_COBBLED_ELVEN_MARBLE.get(), TolkienBlocks.MOSSY_COBBLED_ELVEN_MARBLE_BUTTON.get(), TolkienBlocks.STAIRS_MOSSY_COBBLED_ELVEN_MARBLE.get(), TolkienBlocks.MOSSY_COBBLED_ELVEN_MARBLE.get(), TolkienBlocks.SLAB_MOSSY_COBBLED_ELVEN_MARBLE.get(), TolkienBlocks.PRESSURE_PLATE_MOSSY_COBBLED_ELVEN_MARBLE.get());
        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "angainor", TolkienBlocks.WALL_ANGAINOR.get(), TolkienBlocks.ANGAINOR_BUTTON.get(), TolkienBlocks.STAIRS_ANGAINOR.get(), TolkienBlocks.ANGAINOR.get(), TolkienBlocks.SLAB_ANGAINOR.get(), TolkienBlocks.PRESSURE_PLATE_ANGAINOR.get());
        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "cobbled_angainor", TolkienBlocks.WALL_COBBLED_ANGAINOR.get(), TolkienBlocks.COBBLED_ANGAINOR_BUTTON.get(), TolkienBlocks.STAIRS_COBBLED_ANGAINOR.get(), TolkienBlocks.COBBLED_ANGAINOR.get(), TolkienBlocks.SLAB_COBBLED_ANGAINOR.get(), TolkienBlocks.PRESSURE_PLATE_COBBLED_ANGAINOR.get());
        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "mossy_angainor_bricks", TolkienBlocks.WALL_MOSSY_ANGAINOR_BRICKS.get(), TolkienBlocks.MOSSY_ANGAINOR_BRICKS_BUTTON.get(), TolkienBlocks.STAIRS_MOSSY_ANGAINOR_BRICKS.get(), TolkienBlocks.MOSSY_ANGAINOR_BRICKS.get(), TolkienBlocks.SLAB_MOSSY_ANGAINOR_BRICKS.get(), TolkienBlocks.PRESSURE_PLATE_MOSSY_ANGAINOR_BRICKS.get());
        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "mossy_cobbled_angainor", TolkienBlocks.WALL_MOSSY_COBBLED_ANGAINOR.get(), TolkienBlocks.MOSSY_COBBLED_ANGAINOR_BUTTON.get(), TolkienBlocks.STAIRS_MOSSY_COBBLED_ANGAINOR.get(), TolkienBlocks.MOSSY_COBBLED_ANGAINOR.get(), TolkienBlocks.SLAB_MOSSY_COBBLED_ANGAINOR.get(), TolkienBlocks.PRESSURE_PLATE_MOSSY_COBBLED_ANGAINOR.get());
        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "smooth_angainor", TolkienBlocks.WALL_SMOOTH_ANGAINOR.get(), TolkienBlocks.SMOOTH_ANGAINOR_BUTTON.get(), TolkienBlocks.STAIRS_SMOOTH_ANGAINOR.get(), TolkienBlocks.SMOOTH_ANGAINOR.get(), TolkienBlocks.SLAB_SMOOTH_ANGAINOR.get(), TolkienBlocks.PRESSURE_PLATE_SMOOTH_ANGAINOR.get());
        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "chiseled_angainor_bricks", TolkienBlocks.WALL_CHISELED_ANGAINOR_BRICKS.get(), TolkienBlocks.CHISELED_ANGAINOR_BRICKS_BUTTON.get(), TolkienBlocks.STAIRS_CHISELED_ANGAINOR_BRICKS.get(), TolkienBlocks.CHISELED_ANGAINOR_BRICKS.get(), TolkienBlocks.SLAB_CHISELED_ANGAINOR_BRICKS.get(), TolkienBlocks.PRESSURE_PLATE_CHISELED_ANGAINOR_BRICKS.get());
        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "angainor_bricks", TolkienBlocks.WALL_ANGAINOR_BRICKS.get(), TolkienBlocks.ANGAINOR_BRICKS_BUTTON.get(), TolkienBlocks.STAIRS_ANGAINOR_BRICKS.get(), TolkienBlocks.ANGAINOR_BRICKS.get(), TolkienBlocks.SLAB_ANGAINOR_BRICKS.get(), TolkienBlocks.PRESSURE_PLATE_ANGAINOR_BRICKS.get());
        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "cracked_angainor_bricks", TolkienBlocks.WALL_CRACKED_ANGAINOR_BRICKS.get(), TolkienBlocks.CRACKED_ANGAINOR_BRICKS_BUTTON.get(), TolkienBlocks.STAIRS_CRACKED_ANGAINOR_BRICKS.get(), TolkienBlocks.CRACKED_ANGAINOR_BRICKS.get(), TolkienBlocks.SLAB_CRACKED_ANGAINOR_BRICKS.get(), TolkienBlocks.PRESSURE_PLATE_CRACKED_ANGAINOR_BRICKS.get());
        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "iron_stone", TolkienBlocks.WALL_IRON_STONE.get(), TolkienBlocks.IRON_STONE_BUTTON.get(), TolkienBlocks.STAIRS_IRON_STONE.get(), TolkienBlocks.IRON_STONE.get(), TolkienBlocks.SLAB_IRON_STONE.get(), TolkienBlocks.PRESSURE_PLATE_IRON_STONE.get());
        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "cobbled_iron_stone", TolkienBlocks.WALL_COBBLED_IRON_STONE.get(), TolkienBlocks.COBBLED_IRON_STONE_BUTTON.get(), TolkienBlocks.STAIRS_COBBLED_IRON_STONE.get(), TolkienBlocks.COBBLED_IRON_STONE.get(), TolkienBlocks.SLAB_COBBLED_IRON_STONE.get(), TolkienBlocks.PRESSURE_PLATE_COBBLED_IRON_STONE.get());
        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "mossy_iron_stone_bricks", TolkienBlocks.WALL_MOSSY_IRON_STONE_BRICKS.get(), TolkienBlocks.MOSSY_IRON_STONE_BRICKS_BUTTON.get(), TolkienBlocks.STAIRS_MOSSY_IRON_STONE_BRICKS.get(), TolkienBlocks.MOSSY_IRON_STONE_BRICKS.get(), TolkienBlocks.SLAB_MOSSY_IRON_STONE_BRICKS.get(), TolkienBlocks.PRESSURE_PLATE_MOSSY_IRON_STONE_BRICKS.get());
        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "mossy_cobbled_iron_stone", TolkienBlocks.WALL_MOSSY_COBBLED_IRON_STONE.get(), TolkienBlocks.MOSSY_COBBLED_IRON_STONE_BUTTON.get(), TolkienBlocks.STAIRS_MOSSY_COBBLED_IRON_STONE.get(), TolkienBlocks.MOSSY_COBBLED_IRON_STONE.get(), TolkienBlocks.SLAB_MOSSY_COBBLED_IRON_STONE.get(), TolkienBlocks.PRESSURE_PLATE_MOSSY_COBBLED_IRON_STONE.get());
        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "smooth_iron_stone", TolkienBlocks.WALL_SMOOTH_IRON_STONE.get(), TolkienBlocks.SMOOTH_IRON_STONE_BUTTON.get(), TolkienBlocks.STAIRS_SMOOTH_IRON_STONE.get(), TolkienBlocks.SMOOTH_IRON_STONE.get(), TolkienBlocks.SLAB_SMOOTH_IRON_STONE.get(), TolkienBlocks.PRESSURE_PLATE_SMOOTH_IRON_STONE.get());
        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "chiseled_iron_stone_bricks", TolkienBlocks.WALL_CHISELED_IRON_STONE_BRICKS.get(), TolkienBlocks.CHISELED_IRON_STONE_BRICKS_BUTTON.get(), TolkienBlocks.STAIRS_CHISELED_IRON_STONE_BRICKS.get(), TolkienBlocks.CHISELED_IRON_STONE_BRICKS.get(), TolkienBlocks.SLAB_CHISELED_IRON_STONE_BRICKS.get(), TolkienBlocks.PRESSURE_PLATE_CHISELED_IRON_STONE_BRICKS.get());
        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "iron_stone_bricks", TolkienBlocks.WALL_IRON_STONE_BRICKS.get(), TolkienBlocks.IRON_STONE_BRICKS_BUTTON.get(), TolkienBlocks.STAIRS_IRON_STONE_BRICKS.get(), TolkienBlocks.IRON_STONE_BRICKS.get(), TolkienBlocks.SLAB_IRON_STONE_BRICKS.get(), TolkienBlocks.PRESSURE_PLATE_IRON_STONE_BRICKS.get());
        stoneListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "cracked_iron_stone_bricks", TolkienBlocks.WALL_CRACKED_IRON_STONE_BRICKS.get(), TolkienBlocks.CRACKED_IRON_STONE_BRICKS_BUTTON.get(), TolkienBlocks.STAIRS_CRACKED_IRON_STONE_BRICKS.get(), TolkienBlocks.CRACKED_IRON_STONE_BRICKS.get(), TolkienBlocks.SLAB_CRACKED_IRON_STONE_BRICKS.get(), TolkienBlocks.PRESSURE_PLATE_CRACKED_IRON_STONE_BRICKS.get());

        mossyRecipe(pRecipeOutput, TolkienBlocks.MOSSY_COBBLED_ELVEN_MARBLE, TolkienBlocks.COBBLED_ELVEN_MARBLE);
        mossyRecipe(pRecipeOutput, TolkienBlocks.MOSSY_ELVEN_MARBLE_BRICKS, TolkienBlocks.ELVEN_MARBLE_BRICKS);
        mossyRecipe(pRecipeOutput, TolkienBlocks.MOSSY_COBBLED_IRON_STONE, TolkienBlocks.COBBLED_IRON_STONE);
        mossyRecipe(pRecipeOutput, TolkienBlocks.MOSSY_IRON_STONE_BRICKS, TolkienBlocks.IRON_STONE_BRICKS);
        mossyRecipe(pRecipeOutput, TolkienBlocks.MOSSY_COBBLED_DARK_STONE, TolkienBlocks.COBBLED_DARK_STONE);
        mossyRecipe(pRecipeOutput, TolkienBlocks.MOSSY_DARK_STONE_BRICKS, TolkienBlocks.DARK_STONE_BRICKS);
        mossyRecipe(pRecipeOutput, TolkienBlocks.MOSSY_COBBLED_DWARVEN_STONE, TolkienBlocks.COBBLED_DWARVEN_STONE);
        mossyRecipe(pRecipeOutput, TolkienBlocks.MOSSY_DWARVEN_STONE_BRICKS, TolkienBlocks.DWARVEN_STONE_BRICKS);
        mossyRecipe(pRecipeOutput, TolkienBlocks.MOSSY_COBBLED_MOUNTAIN_STONE, TolkienBlocks.COBBLED_MOUNTAIN_STONE);
        mossyRecipe(pRecipeOutput, TolkienBlocks.MOSSY_MOUNTAIN_STONE_BRICKS, TolkienBlocks.MOUNTAIN_STONE_BRICKS);
        mossyRecipe(pRecipeOutput, TolkienBlocks.MOSSY_COBBLED_ANGAINOR, TolkienBlocks.COBBLED_ANGAINOR);
        mossyRecipe(pRecipeOutput, TolkienBlocks.MOSSY_ANGAINOR_BRICKS, TolkienBlocks.ANGAINOR_BRICKS);

        metalListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "mithril", TolkienBlocks.WALL_MITHRIL.get(), TolkienBlocks.DOOR_MITHRIL.get(), TolkienBlocks.TRAPDOOR_MITHRIL.get(), TolkienBlocks.BARREL_MITHRIL, TolkienBlocks.MITHRIL_BUTTON.get(), TolkienBlocks.STAIRS_MITHRIL.get(), TolkienBlocks.BLOCK_MITHRIL.get(), TolkienBlocks.SLAB_MITHRIL.get(), TolkienBlocks.PRESSURE_PLATE_MITHRIL.get(), TolkienBlocks.MITHRIL_BARS, TolkienBlocks.ELVEN_LANTERN, TolkienBlocks.TORCH_MALLORN, TolkienItems.INGOT_MITHRIL.get(), TolkienItems.NUGGET_MITHRIL.get(), TolkienItems.GALADHRIM_ARROW.get());
        metalListRecipe(pRecipeOutput, RecipeCategory.BUILDING_BLOCKS, "morguliron", TolkienBlocks.WALL_MORGULIRON.get(), TolkienBlocks.DOOR_MORGULIRON.get(), TolkienBlocks.TRAPDOOR_MORGULIRON.get(), TolkienBlocks.BARREL_MORGULIRON, TolkienBlocks.MORGULIRON_BUTTON.get(), TolkienBlocks.STAIRS_MORGULIRON.get(), TolkienBlocks.BLOCK_MORGULIRON.get(), TolkienBlocks.SLAB_MORGULIRON.get(), TolkienBlocks.PRESSURE_PLATE_MORGULIRON.get(), TolkienBlocks.MORGULIRON_BARS, TolkienBlocks.MORGUL_LANTERN, TolkienBlocks.TORCH_MIRKWOOD, TolkienItems.INGOT_MORGULIRON.get(), TolkienItems.NUGGET_MORGULIRON.get(), TolkienItems.UTUMNO_ARROW.get());

        gemListRecipe(pRecipeOutput, TolkienItems.GEM_AMMOLITE.get(), TolkienBlocks.BLOCK_AMMOLITE.get(), TolkienBlocks.PANE_AMMOLITE);

        toolListRecipe(pRecipeOutput, RecipeCategory.TOOLS, "mithril", TolkienItems.PICKAXE_MITHRIL.get(), TolkienItems.AXE_MITHRIL.get(), TolkienItems.SHOVEL_MITHRIL.get(), TolkienItems.HOE_MITHRIL.get(), TolkienItems.SWORD_MITHRIL.get(), TolkienItems.SHEARS_MITHRIL.get(), TolkienItems.INGOT_MITHRIL.get());
        toolListRecipe(pRecipeOutput, RecipeCategory.TOOLS, "morguliron", TolkienItems.PICKAXE_MORGULIRON.get(), TolkienItems.AXE_MORGULIRON.get(), TolkienItems.SHOVEL_MORGULIRON.get(), TolkienItems.HOE_MORGULIRON.get(), TolkienItems.SWORD_MORGULIRON.get(), TolkienItems.SHEARS_MORGULIRON.get(), TolkienItems.INGOT_MORGULIRON.get());
        toolListRecipe(pRecipeOutput, RecipeCategory.TOOLS, "ammolite", TolkienItems.PICKAXE_AMMOLITE.get(), TolkienItems.AXE_AMMOLITE.get(), TolkienItems.SHOVEL_AMMOLITE.get(), TolkienItems.HOE_AMMOLITE.get(), TolkienItems.SWORD_AMMOLITE.get(), TolkienItems.SHEARS_AMMOLITE.get(), TolkienItems.GEM_AMMOLITE.get());

        paneRecipe(pRecipeOutput, TolkienBlocks.WALL_DECAY_BLOOM.get(), TolkienBlocks.MUSHROOM_DECAY_BLOOM);
        paneRecipe(pRecipeOutput, TolkienBlocks.WALL_MUSHROOM_RED.get(), Blocks.RED_MUSHROOM);
        paneRecipe(pRecipeOutput, TolkienBlocks.WALL_MUSHROOM_BROWN.get(), Blocks.BROWN_MUSHROOM);
        paneRecipe(pRecipeOutput, TolkienBlocks.ROCKPILE.get(), Blocks.COBBLESTONE_SLAB);

        containerRecipe(pRecipeOutput, RecipeCategory.TOOLS, "ammolite", TolkienItems.COIN_POUCH, TolkienItems.MUMAKIL_LEATHER, Blocks.CHEST, TolkienItems.GEM_AMMOLITE);
        containerRecipe(pRecipeOutput, RecipeCategory.TOOLS, "ammolite", TolkienItems.KEY_RING, TolkienItems.INGOT_MITHRIL, Blocks.CHEST, TolkienItems.GEM_AMMOLITE);

        doorBuilder(TolkienBlocks.DOOR_DURIN.get(), Ingredient.of(TolkienBlocks.BLOCK_AMMOLITE.get())).group("ammolite")
                .unlockedBy("has_ammolite", has(TolkienBlocks.BLOCK_AMMOLITE.get())).save(pRecipeOutput);

        addLampRecipe(pRecipeOutput,TolkienBlocks.SILMARIL_LANTERN, TolkienBlocks.TORCH_LEBETHRON, TolkienItems.GEM_AMMOLITE);
        // A crystal brazier: a dark stone bowl on a chiseled dark stone pedestal, with ammolite crystals rising from the bowl.
        shaped(RecipeCategory.DECORATIONS, TolkienBlocks.CRYSTAL_BRAZIER.get())
                .define('S', TolkienBlocks.DARK_STONE_BRICKS.get())
                .define('B', TolkienBlocks.CHISELED_DARK_STONE_BRICKS.get())
                .define('C', TolkienItems.GEM_AMMOLITE.get())
                .pattern(" C ")
                .pattern("CSC")
                .pattern(" B ")
                .unlockedBy("has_ammolite", has(TolkienItems.GEM_AMMOLITE))
                .save(pRecipeOutput);
        // A hanging crystal cluster: the same dark stone and ammolite, turned over so the chiseled stone boss is
        // the ceiling mount and the crystals hang below it.
        shaped(RecipeCategory.DECORATIONS, TolkienBlocks.HANGING_CRYSTAL_CLUSTER.get())
                .define('S', TolkienBlocks.DARK_STONE_BRICKS.get())
                .define('B', TolkienBlocks.CHISELED_DARK_STONE_BRICKS.get())
                .define('C', TolkienItems.GEM_AMMOLITE.get())
                .pattern(" B ")
                .pattern("CSC")
                .pattern(" C ")
                .unlockedBy("has_ammolite", has(TolkienItems.GEM_AMMOLITE))
                .save(pRecipeOutput);

        placardRecipe(pRecipeOutput, TolkienBlocks.PLACARD, TolkienBlocks.PLANKS_MALLORN, TolkienItems.INGOT_MITHRIL);

        oneToOneConversionRecipe(pRecipeOutput, Items.WHITE_DYE, TolkienBlocks.FLOWER_NIPHREDIL.get(), "white_dye", 2);
        oneToOneConversionRecipe(pRecipeOutput, Items.LIGHT_GRAY_DYE, TolkienBlocks.FLOWER_SIMBELMYNE.get(), "light_gray_dye", 2);
        // Gray
        oneToOneConversionRecipe(pRecipeOutput, Items.BLACK_DYE, TolkienBlocks.FLOWER_BRAMBLES.get(), "black_dye", 2);
        oneToOneConversionRecipe(pRecipeOutput, Items.BROWN_DYE, TolkienBlocks.FLOWER_MALLOS.get(), "brown_dye", 2);
        oneToOneConversionRecipe(pRecipeOutput, Items.RED_DYE, TolkienBlocks.FLOWER_MIRKWOOD.get(), "red_dye", 2);
        oneToOneConversionRecipe(pRecipeOutput, Items.ORANGE_DYE, TolkienBlocks.FLOWER_ALFIRIN.get(), "orange_dye", 2);
        oneToOneConversionRecipe(pRecipeOutput, Items.YELLOW_DYE, TolkienBlocks.FLOWER_ELANOR.get(), "yellow_dye", 2);
        oneToOneConversionRecipe(pRecipeOutput, Items.YELLOW_DYE, TolkienBlocks.FLOWER_IRIS.get(), "yellow_dye", 2);
        // Lime
        oneToOneConversionRecipe(pRecipeOutput, Items.GREEN_DYE, TolkienBlocks.FLOWER_ATHELAS.get(), "green_dye", 2);
        oneToOneConversionRecipe(pRecipeOutput, Items.CYAN_DYE, TolkienBlocks.FLOWER_SWAMPMILKWEED.get(), "cyan_dye", 2);
        oneToOneConversionRecipe(pRecipeOutput, Items.LIGHT_BLUE_DYE, TolkienBlocks.FLOWER_AEGLOS.get(), "light_blue_dye", 2);
        oneToOneConversionRecipe(pRecipeOutput, Items.BLUE_DYE, TolkienBlocks.FLOWER_LISSUIN.get(), "blue_dye", 2);
        oneToOneConversionRecipe(pRecipeOutput, Items.PURPLE_DYE, TolkienBlocks.MUSHROOM_BLOOM_DECAY.get(), "purple_dye", 2);
        oneToOneConversionRecipe(pRecipeOutput, Items.MAGENTA_DYE, TolkienBlocks.MUSHROOM_DECAY_BLOOM.get(), "magenta_dye", 2);
        oneToOneConversionRecipe(pRecipeOutput, Items.PINK_DYE, TolkienBlocks.FLOWER_LILLYOFTHEVALLEY.get(), "pink_dye", 2);

        twoToTwoConversionRecipe(pRecipeOutput, TolkienItems.TEMPLATE_MITHRIL.get(), TolkienItems.INGOT_MITHRIL.get(), "mithril");
        twoToTwoConversionRecipe(pRecipeOutput, TolkienItems.TEMPLATE_MORGULIRON.get(), TolkienItems.INGOT_MORGULIRON.get(), "morguliron");
        twoToTwoConversionRecipe(pRecipeOutput, TolkienItems.TEMPLATE_AMMOLITE.get(), TolkienItems.GEM_AMMOLITE.get(), "ammolite");

        sleepingRecipe(pRecipeOutput, TolkienBlocks.SLEEPING_BAG_RED, Blocks.RED_CARPET);
        sleepingRecipe(pRecipeOutput, TolkienBlocks.SLEEPING_BAG_BLUE, Blocks.BLUE_CARPET);
        sleepingRecipe(pRecipeOutput, TolkienBlocks.SLEEPING_BAG_BLACK, Blocks.BLACK_CARPET);
        sleepingRecipe(pRecipeOutput, TolkienBlocks.SLEEPING_BAG_BROWN, Blocks.BROWN_CARPET);
        sleepingRecipe(pRecipeOutput, TolkienBlocks.SLEEPING_BAG_CYAN, Blocks.CYAN_CARPET);
        sleepingRecipe(pRecipeOutput, TolkienBlocks.SLEEPING_BAG_GRAY, Blocks.GRAY_CARPET);
        sleepingRecipe(pRecipeOutput, TolkienBlocks.SLEEPING_BAG_GREEN, Blocks.GREEN_CARPET);
        sleepingRecipe(pRecipeOutput, TolkienBlocks.SLEEPING_BAG_LIGHT_BLUE, Blocks.LIGHT_BLUE_CARPET);
        sleepingRecipe(pRecipeOutput, TolkienBlocks.SLEEPING_BAG_LIGHT_GRAY, Blocks.LIGHT_GRAY_CARPET);
        sleepingRecipe(pRecipeOutput, TolkienBlocks.SLEEPING_BAG_LIME, Blocks.LIME_CARPET);
        sleepingRecipe(pRecipeOutput, TolkienBlocks.SLEEPING_BAG_MAGENTA, Blocks.MAGENTA_CARPET);
        sleepingRecipe(pRecipeOutput, TolkienBlocks.SLEEPING_BAG_ORANGE, Blocks.ORANGE_CARPET);
        sleepingRecipe(pRecipeOutput, TolkienBlocks.SLEEPING_BAG_PINK, Blocks.PINK_CARPET);
        sleepingRecipe(pRecipeOutput, TolkienBlocks.SLEEPING_BAG_PURPLE, Blocks.PURPLE_CARPET);
        sleepingRecipe(pRecipeOutput, TolkienBlocks.SLEEPING_BAG_WHITE, Blocks.WHITE_CARPET);
        sleepingRecipe(pRecipeOutput, TolkienBlocks.SLEEPING_BAG_YELLOW, Blocks.YELLOW_CARPET);

        upgradeRecipe(pRecipeOutput, TolkienItems.ITEM_BACKPACK_UPGRADE_SIZE, TolkienItems.ITEM_BACKPACK_UPGRADE_BASE, TolkienItems.GEM_AMMOLITE);
        upgradeRecipe(pRecipeOutput, TolkienItems.ITEM_BACKPACK_UPGRADE_FLUID, TolkienItems.ITEM_BACKPACK_UPGRADE_BASE, TolkienItems.BOTTLE_FANCY);
        upgradeRecipe(pRecipeOutput, TolkienItems.ITEM_BACKPACK_UPGRADE_CRAFTING, TolkienItems.ITEM_BACKPACK_UPGRADE_BASE, Blocks.CRAFTING_TABLE);
        upgradeRecipe(pRecipeOutput, TolkienItems.ITEM_BACKPACK_UPGRADE_CAMPFIRE, TolkienItems.ITEM_BACKPACK_UPGRADE_BASE, Blocks.CAMPFIRE);
        upgradeRecipe2(pRecipeOutput, TolkienItems.ITEM_BACKPACK_UPGRADE_SLEEPING, TolkienItems.ITEM_BACKPACK_UPGRADE_BASE, TolkienTags.Items.SLEEPING_BAG);
        upgradeRecipe3(pRecipeOutput, TolkienItems.ITEM_BACKPACK_UPGRADE_SIZE_2, TolkienItems.ITEM_BACKPACK_UPGRADE_SIZE, Items.IRON_INGOT);
        upgradeRecipe3(pRecipeOutput, TolkienItems.ITEM_BACKPACK_UPGRADE_FLUID_2, TolkienItems.ITEM_BACKPACK_UPGRADE_FLUID, Items.IRON_INGOT);
        upgradeRecipe3(pRecipeOutput, TolkienItems.ITEM_BACKPACK_UPGRADE_FLUID_3, TolkienItems.ITEM_BACKPACK_UPGRADE_FLUID_2, Items.GOLD_INGOT);
        upgradeRecipe3(pRecipeOutput, TolkienItems.ITEM_BACKPACK_UPGRADE_FLUID_4, TolkienItems.ITEM_BACKPACK_UPGRADE_FLUID_3, TolkienItems.INGOT_MITHRIL);
        upgradeRecipe3(pRecipeOutput, TolkienItems.ITEM_BACKPACK_UPGRADE_FLUID_5, TolkienItems.ITEM_BACKPACK_UPGRADE_FLUID_4, TolkienItems.GEM_AMMOLITE);
        magnetRecipe(pRecipeOutput, TolkienItems.ITEM_BACKPACK_UPGRADE_MAGNET_1, TolkienItems.ITEM_BACKPACK_UPGRADE_BASE, Items.IRON_INGOT, TolkienItems.GEM_AMMOLITE);
        magnetRecipe(pRecipeOutput, TolkienItems.ITEM_BACKPACK_UPGRADE_MAGNET_2, TolkienItems.ITEM_BACKPACK_UPGRADE_MAGNET_1, Items.GOLD_INGOT, TolkienItems.GEM_AMMOLITE);
        magnetRecipe(pRecipeOutput, TolkienItems.ITEM_BACKPACK_UPGRADE_MAGNET_3, TolkienItems.ITEM_BACKPACK_UPGRADE_MAGNET_2, TolkienItems.INGOT_MITHRIL, TolkienItems.GEM_AMMOLITE);

        conversionRecipe(pRecipeOutput, TolkienBlocks.BLOCK_HALLOWED, Blocks.GRASS_BLOCK, TolkienItems.GEM_AMMOLITE);
        conversionRecipe(pRecipeOutput, TolkienBlocks.STONE_PATH, Blocks.MOSSY_COBBLESTONE, Items.IRON_PICKAXE);

        List.of(TolkienItems.TRINKET_RING, TolkienItems.TRINKET_AMULET, TolkienItems.TRINKET_CHARM,
                TolkienItems.TRINKET_BELT, TolkienItems.TRINKET_GLOVE, TolkienItems.TRINKET_HAT,
                TolkienItems.TRINKET_CLOAK).forEach(trinket ->
                trinketRecipe(pRecipeOutput, trinket, SizedIngredient.of(TolkienItems.GEM_AMMOLITE.get(), 1), Items.POTION));

        smithingUpgrade(pRecipeOutput, "mithril", TolkienItems.SWORD_MITHRIL.get(), TolkienItems.TEMPLATE_MITHRIL.get(), Items.NETHERITE_SWORD, TolkienItems.INGOT_MITHRIL.get());
        smithingUpgrade(pRecipeOutput, "mithril", TolkienItems.PICKAXE_MITHRIL.get(), TolkienItems.TEMPLATE_MITHRIL.get(), Items.NETHERITE_PICKAXE, TolkienItems.INGOT_MITHRIL.get());
        smithingUpgrade(pRecipeOutput, "mithril", TolkienItems.AXE_MITHRIL.get(), TolkienItems.TEMPLATE_MITHRIL.get(), Items.NETHERITE_AXE, TolkienItems.INGOT_MITHRIL.get());
        smithingUpgrade(pRecipeOutput, "mithril", TolkienItems.SHOVEL_MITHRIL.get(), TolkienItems.TEMPLATE_MITHRIL.get(), Items.NETHERITE_SHOVEL, TolkienItems.INGOT_MITHRIL.get());
        smithingUpgrade(pRecipeOutput, "mithril", TolkienItems.HOE_MITHRIL.get(), TolkienItems.TEMPLATE_MITHRIL.get(), Items.NETHERITE_HOE, TolkienItems.INGOT_MITHRIL.get());
        smithingUpgrade(pRecipeOutput, "mithril", TolkienItems.HELMET_MITHRIL.get(), TolkienItems.TEMPLATE_MITHRIL.get(), Items.NETHERITE_HELMET, TolkienItems.INGOT_MITHRIL.get());
        smithingUpgrade(pRecipeOutput, "mithril", TolkienItems.CHESTPLATE_MITHRIL.get(), TolkienItems.TEMPLATE_MITHRIL.get(), Items.NETHERITE_CHESTPLATE, TolkienItems.INGOT_MITHRIL.get());
        smithingUpgrade(pRecipeOutput, "mithril", TolkienItems.LEGGINGS_MITHRIL.get(), TolkienItems.TEMPLATE_MITHRIL.get(), Items.NETHERITE_LEGGINGS, TolkienItems.INGOT_MITHRIL.get());
        smithingUpgrade(pRecipeOutput, "mithril", TolkienItems.BOOTS_MITHRIL.get(), TolkienItems.TEMPLATE_MITHRIL.get(), Items.NETHERITE_BOOTS, TolkienItems.INGOT_MITHRIL.get());
        smithingUpgrade(pRecipeOutput, "morguliron", TolkienItems.SWORD_MORGULIRON.get(), TolkienItems.TEMPLATE_MORGULIRON.get(), Items.NETHERITE_SWORD, TolkienItems.INGOT_MORGULIRON.get());
        smithingUpgrade(pRecipeOutput, "morguliron", TolkienItems.PICKAXE_MORGULIRON.get(), TolkienItems.TEMPLATE_MORGULIRON.get(), Items.NETHERITE_PICKAXE, TolkienItems.INGOT_MORGULIRON.get());
        smithingUpgrade(pRecipeOutput, "morguliron", TolkienItems.AXE_MORGULIRON.get(), TolkienItems.TEMPLATE_MORGULIRON.get(), Items.NETHERITE_AXE, TolkienItems.INGOT_MORGULIRON.get());
        smithingUpgrade(pRecipeOutput, "morguliron", TolkienItems.SHOVEL_MORGULIRON.get(), TolkienItems.TEMPLATE_MORGULIRON.get(), Items.NETHERITE_SHOVEL, TolkienItems.INGOT_MORGULIRON.get());
        smithingUpgrade(pRecipeOutput, "morguliron", TolkienItems.HOE_MORGULIRON.get(), TolkienItems.TEMPLATE_MORGULIRON.get(), Items.NETHERITE_HOE, TolkienItems.INGOT_MORGULIRON.get());
        smithingUpgrade(pRecipeOutput, "morguliron", TolkienItems.HELMET_MORGULIRON.get(), TolkienItems.TEMPLATE_MORGULIRON.get(), Items.NETHERITE_HELMET, TolkienItems.INGOT_MORGULIRON.get());
        smithingUpgrade(pRecipeOutput, "morguliron", TolkienItems.CHESTPLATE_MORGULIRON.get(), TolkienItems.TEMPLATE_MORGULIRON.get(), Items.NETHERITE_CHESTPLATE, TolkienItems.INGOT_MORGULIRON.get());
        smithingUpgrade(pRecipeOutput, "morguliron", TolkienItems.LEGGINGS_MORGULIRON.get(), TolkienItems.TEMPLATE_MORGULIRON.get(), Items.NETHERITE_LEGGINGS, TolkienItems.INGOT_MORGULIRON.get());
        smithingUpgrade(pRecipeOutput, "morguliron", TolkienItems.BOOTS_MORGULIRON.get(), TolkienItems.TEMPLATE_MORGULIRON.get(), Items.NETHERITE_BOOTS, TolkienItems.INGOT_MORGULIRON.get());
        smithingUpgrade(pRecipeOutput, "ammolite", TolkienItems.SWORD_AMMOLITE.get(), TolkienItems.TEMPLATE_AMMOLITE.get(), Items.NETHERITE_SWORD, TolkienItems.GEM_AMMOLITE.get());
        smithingUpgrade(pRecipeOutput, "ammolite", TolkienItems.PICKAXE_AMMOLITE.get(), TolkienItems.TEMPLATE_AMMOLITE.get(), Items.NETHERITE_PICKAXE, TolkienItems.GEM_AMMOLITE.get());
        smithingUpgrade(pRecipeOutput, "ammolite", TolkienItems.AXE_AMMOLITE.get(), TolkienItems.TEMPLATE_AMMOLITE.get(), Items.NETHERITE_AXE, TolkienItems.GEM_AMMOLITE.get());
        smithingUpgrade(pRecipeOutput, "ammolite", TolkienItems.SHOVEL_AMMOLITE.get(), TolkienItems.TEMPLATE_AMMOLITE.get(), Items.NETHERITE_SHOVEL, TolkienItems.GEM_AMMOLITE.get());
        smithingUpgrade(pRecipeOutput, "ammolite", TolkienItems.HOE_AMMOLITE.get(), TolkienItems.TEMPLATE_AMMOLITE.get(), Items.NETHERITE_HOE, TolkienItems.GEM_AMMOLITE.get());
        smithingUpgrade(pRecipeOutput, "ammolite", TolkienItems.HELMET_AMMOLITE.get(), TolkienItems.TEMPLATE_AMMOLITE.get(), Items.NETHERITE_HELMET, TolkienItems.GEM_AMMOLITE.get());
        smithingUpgrade(pRecipeOutput, "ammolite", TolkienItems.CHESTPLATE_AMMOLITE.get(), TolkienItems.TEMPLATE_AMMOLITE.get(), Items.NETHERITE_CHESTPLATE, TolkienItems.GEM_AMMOLITE.get());
        smithingUpgrade(pRecipeOutput, "ammolite", TolkienItems.LEGGINGS_AMMOLITE.get(), TolkienItems.TEMPLATE_AMMOLITE.get(), Items.NETHERITE_LEGGINGS, TolkienItems.GEM_AMMOLITE.get());
        smithingUpgrade(pRecipeOutput, "ammolite", TolkienItems.BOOTS_AMMOLITE.get(), TolkienItems.TEMPLATE_AMMOLITE.get(), Items.NETHERITE_BOOTS, TolkienItems.GEM_AMMOLITE.get());

        // A hobbit's pipe: a bowl and a stem of wood, cut to sit in the hand.
        shaped(RecipeCategory.TOOLS, TolkienItems.TOBACCO_PIPE, 1)
                .define('P', ItemTags.PLANKS)
                .define('S', Items.STICK)
                .pattern("  S")
                .pattern(" P ")
                .pattern("P  ")
                .unlockedBy("has_pipeweed", has(TolkienItems.PIPEWEED_ITEM))
                .save(pRecipeOutput);

        // Special Tools
        shaped(RecipeCategory.TOOLS, TolkienItems.HOBBIT_RING, 1)
                .define('A', Blocks.BONE_BLOCK)
                .define('G', TolkienItems.GEM_AMMOLITE)
                .define('R', TolkienItems.TRINKET_RING)
                .pattern("AGA")
                .pattern("GRG")
                .pattern("AGA")
                .unlockedBy("has_ammolite", has(TolkienItems.GEM_AMMOLITE))
                .save(pRecipeOutput);
        shaped(RecipeCategory.TOOLS, TolkienItems.TRINKET_AMULET, 1)
                .pattern("GMG")
                .pattern("G G")
                .pattern("MAM")
                .define('A', TolkienItems.GEM_AMMOLITE.get())
                .define('M', TolkienItems.INGOT_MITHRIL.get())
                .define('G', TolkienItems.MUMAKIL_LEATHER.get())
                .unlockedBy("has_mithril", has(TolkienItems.INGOT_MITHRIL.get()))
                .save(pRecipeOutput);
        shaped(RecipeCategory.TOOLS, TolkienItems.TRINKET_BELT, 1)
                .pattern("GGG")
                .pattern("M G")
                .pattern("AMG")
                .define('A', TolkienItems.GEM_AMMOLITE.get())
                .define('M', TolkienItems.INGOT_MITHRIL.get())
                .define('G', TolkienItems.MUMAKIL_LEATHER.get())
                .unlockedBy("has_mithril", has(TolkienItems.INGOT_MITHRIL))
                .save(pRecipeOutput);
        shaped(RecipeCategory.TOOLS, TolkienItems.TRINKET_CHARM, 1)
                .pattern("MMG")
                .pattern("CAC")
                .pattern("MMM")
                .define('A', TolkienItems.GEM_AMMOLITE.get())
                .define('M', TolkienItems.INGOT_MITHRIL.get())
                .define('G', TolkienItems.MUMAKIL_LEATHER.get())
                .define('C', Blocks.TERRACOTTA)
                .unlockedBy("has_mithril", has(TolkienItems.INGOT_MITHRIL))
                .save(pRecipeOutput);
        shaped(RecipeCategory.TOOLS, TolkienItems.TRINKET_RING, 1)
                .pattern("GM ")
                .pattern("M M")
                .pattern(" M ")
                .define('G', TolkienItems.GEM_AMMOLITE.get())
                .define('M', TolkienItems.INGOT_MITHRIL.get())
                .unlockedBy("has_mithril", has(TolkienItems.INGOT_MITHRIL))
                .save(pRecipeOutput);
        shaped(RecipeCategory.TOOLS, TolkienItems.TRINKET_GLOVE, 1)
                .pattern(" MM")
                .pattern("AGA")
                .pattern("MMM")
                .define('G', TolkienItems.GEM_AMMOLITE.get())
                .define('A', TolkienItems.INGOT_MITHRIL.get())
                .define('M', TolkienItems.MUMAKIL_LEATHER.get())
                .unlockedBy("has_mithril", has(TolkienItems.INGOT_MITHRIL))
                .save(pRecipeOutput);
        shaped(RecipeCategory.TOOLS, TolkienItems.TRINKET_HAT, 1)
                .pattern("AAA")
                .pattern("MGM")
                .pattern("   ")
                .define('G', TolkienItems.GEM_AMMOLITE.get())
                .define('A', TolkienItems.INGOT_MITHRIL.get())
                .define('M', TolkienItems.MUMAKIL_LEATHER.get())
                .unlockedBy("has_mithril", has(TolkienItems.INGOT_MITHRIL))
                .save(pRecipeOutput);
        shaped(RecipeCategory.TOOLS, TolkienItems.TRINKET_CLOAK, 1)
                .pattern("M M")
                .pattern("AGA")
                .pattern("MMM")
                .define('G', TolkienItems.GEM_AMMOLITE.get())
                .define('A', TolkienItems.INGOT_MITHRIL.get())
                .define('M', TolkienItems.MUMAKIL_LEATHER.get())
                .unlockedBy("has_mithril", has(TolkienItems.INGOT_MITHRIL))
                .save(pRecipeOutput);
        shaped(RecipeCategory.TOOLS, TolkienItems.DWARVEN_HAMMER, 1)
                .define('A', TolkienBlocks.DWARVEN_STONE)
                .define('G', Items.STICK)
                .define('R', TolkienItems.GEM_AMMOLITE)
                .pattern(" AR")
                .pattern(" GA")
                .pattern("G  ")
                .unlockedBy("has_ammolite", has(TolkienItems.GEM_AMMOLITE))
                .save(pRecipeOutput);

        // Special Blocks
        shaped(RecipeCategory.DECORATIONS, TolkienBlocks.LOG_BENCH, 1)
                .pattern(" T ")
                .pattern("LLL")
                .pattern("S S")
                .define('T', ItemTags.WOODEN_TRAPDOORS)
                .define('L', ItemTags.LOGS)
                .define('S', Items.STICK)
                .unlockedBy("has_logs", has(ItemTags.LOGS))
                .save(pRecipeOutput);

        shaped(RecipeCategory.DECORATIONS, TolkienBlocks.COOKING_RACK, 1)
                .pattern(" S ")
                .pattern("SBS")
                .pattern(" I ")
                .define('S', Items.STICK)
                .define('B', Items.IRON_BARS)
                .define('I', Items.IRON_INGOT)
                .unlockedBy("has_iron_bars", has(Items.IRON_BARS))
                .save(pRecipeOutput);

        shaped(RecipeCategory.DECORATIONS, TolkienBlocks.FIREPLACE, 1)
                .pattern("SSS")
                .pattern("BIB")
                .pattern("SSS")
                .define('S', Items.STONE_SLAB)
                .define('B', Items.BRICK)
                .define('I', Items.IRON_BARS)
                .unlockedBy("has_brick", has(Items.BRICK))
                .save(pRecipeOutput);
        // The campfire's own shape, as the game builds its campfire and soul campfire: a stick arch over a log
        // bed, with the one block that decides the flame in the middle. Here that is the mirkwood torch, so the
        // fire is the pack's green one and not the game's coal fire.
        shaped(RecipeCategory.DECORATIONS, TolkienBlocks.CAMPFIRE_MIRKWOOD, 1)
                .pattern(" S ")
                .pattern("STS")
                .pattern("LLL")
                .define('S', Items.STICK)
                .define('T', TolkienItems.MIRKWOOD_TORCH_ITEM.get())
                .define('L', ItemTags.LOGS)
                .unlockedBy("has_torch", has(TolkienItems.MIRKWOOD_TORCH_ITEM.get()))
                .save(pRecipeOutput);

        // A chain slung between short morguliron posts: four nuggets hold the chain, and three fences come back.
        shaped(RecipeCategory.DECORATIONS, TolkienBlocks.CHAIN_FENCE, 3)
                .pattern("N N")
                .pattern("NCN")
                .define('N', TolkienItems.NUGGET_MORGULIRON.get())
                .define('C', Items.IRON_CHAIN)
                .unlockedBy("has_chain", has(Items.IRON_CHAIN))
                .save(pRecipeOutput);

        shaped(RecipeCategory.DECORATIONS, TolkienBlocks.PIGGYBANK, 1)
                .pattern("SSS")
                .pattern("BIB")
                .pattern("SSS")
                .define('S', Items.STONE_SLAB)
                .define('B', Items.BRICK)
                .define('I', TolkienTags.Items.COINS)
                .unlockedBy("has_brick", has(Items.BRICK))
                .save(pRecipeOutput);
        shaped(RecipeCategory.DECORATIONS, TolkienBlocks.WELL, 1)
                .pattern("FSF")
                .pattern("FBF")
                .pattern("XYX")
                .define('F', ItemTags.FENCES)
                .define('S', ItemTags.WOODEN_SLABS)
                .define('B', Items.BUCKET)
                .define('X', ItemTags.STONE_BRICKS)
                .define('Y', ItemTags.SLABS)
                .unlockedBy("has_bucket", has(Items.BUCKET))
                .save(pRecipeOutput);
    }

    /**
     * 1.21.4 splits the data provider from the recipe provider: the runner is the {@code DataProvider} that opens
     * the output and hands it to a fresh {@link TolkienRecipeProvider}.
     */
    public static class Runner extends RecipeProvider.Runner {
        public Runner(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> registries) {
            super(packOutput, registries);
        }

        @Override
        protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
            return new TolkienRecipeProvider(registries, output);
        }

        @Override
        public String getName() {
            return "Tolkien Tweaks recipes";
        }
    }
}