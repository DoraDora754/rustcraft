package com.rustcraft.item;

import com.rustcraft.RustCraft;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;
import net.minecraftforge.registries.IForgeRegistry;

public class ModRecipes {
    private static final ResourceLocation GROUP = new ResourceLocation(RustCraft.MODID, "main");

    public static void register(IForgeRegistry<IRecipe> r) {
        // components
        shapeless(r, "rock", new ItemStack(ModItems.ROCK), ModItems.STONES, ModItems.STONES);
        shaped(r, "scrap", new ItemStack(ModItems.SCRAP), "MM", "MM", 'M', ModItems.METAL_FRAGMENTS);
        shapeless(r, "gunpowder", new ItemStack(ModItems.GUNPOWDER, 2),
                ModItems.SULFUR, ModItems.SULFUR, new ItemStack(Items.COAL, 1, 1));
        shapeless(r, "pistol_ammo", new ItemStack(ModItems.PISTOL_AMMO, 8), ModItems.GUNPOWDER, ModItems.METAL_FRAGMENTS);
        shapeless(r, "rifle_ammo", new ItemStack(ModItems.RIFLE_AMMO, 6),
                ModItems.GUNPOWDER, ModItems.METAL_FRAGMENTS, ModItems.METAL_FRAGMENTS);
        shapeless(r, "canteen", new ItemStack(ModItems.CANTEEN),
                ModItems.CLOTH, ModItems.CLOTH, ModItems.CLOTH, ModItems.METAL_FRAGMENTS);

        // tools
        shaped(r, "stone_hatchet", new ItemStack(ModItems.STONE_HATCHET), "SS", "S|", " |", 'S', ModItems.STONES, '|', "stickWood");
        shaped(r, "stone_pickaxe", new ItemStack(ModItems.STONE_PICKAXE), "SSS", " | ", " | ", 'S', ModItems.STONES, '|', "stickWood");
        shaped(r, "metal_hatchet", new ItemStack(ModItems.METAL_HATCHET), "MM", "M|", " |", 'M', ModItems.METAL_FRAGMENTS, '|', "stickWood");
        shaped(r, "metal_pickaxe", new ItemStack(ModItems.METAL_PICKAXE), "MMM", " | ", " | ", 'M', ModItems.METAL_FRAGMENTS, '|', "stickWood");

        // guns
        shaped(r, "ak47", new ItemStack(ModItems.AK47), "MMS", "WMM", " W ",
                'M', ModItems.METAL_FRAGMENTS, 'S', ModItems.SCRAP, 'W', "plankWood");
        shaped(r, "thompson", new ItemStack(ModItems.THOMPSON), "MMS", "WMW", " M ",
                'M', ModItems.METAL_FRAGMENTS, 'S', ModItems.SCRAP, 'W', "plankWood");
        shaped(r, "bolt_rifle", new ItemStack(ModItems.BOLT_RIFLE), "  M", "MMS", "WW ",
                'M', ModItems.METAL_FRAGMENTS, 'S', ModItems.SCRAP, 'W', "plankWood");
    }

    private static void shaped(IForgeRegistry<IRecipe> r, String name, ItemStack out, Object... in) {
        IRecipe rec = new ShapedOreRecipe(GROUP, out, in);
        rec.setRegistryName(new ResourceLocation(RustCraft.MODID, name));
        r.register(rec);
    }

    private static void shapeless(IForgeRegistry<IRecipe> r, String name, ItemStack out, Object... in) {
        IRecipe rec = new ShapelessOreRecipe(GROUP, out, in);
        rec.setRegistryName(new ResourceLocation(RustCraft.MODID, name));
        r.register(rec);
    }
}
