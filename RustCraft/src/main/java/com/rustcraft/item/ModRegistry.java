package com.rustcraft.item;

import com.rustcraft.block.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.crafting.IRecipe;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = "rustcraft")
public class ModRegistry {

    @SubscribeEvent
    public static void registerBlocks(RegistryEvent.Register<Block> e) {
        ModBlocks.init();
        for (Block b : ModBlocks.ALL) e.getRegistry().register(b);
    }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> e) {
        ModItems.init();
        for (Item i : ModItems.ALL) e.getRegistry().register(i);
        for (Block b : ModBlocks.ALL) {
            Item ib = new ItemBlock(b);
            ib.setRegistryName(b.getRegistryName());
            e.getRegistry().register(ib);
        }
    }

    @SubscribeEvent
    public static void registerRecipes(RegistryEvent.Register<IRecipe> e) {
        ModRecipes.register(e.getRegistry());
    }
}
