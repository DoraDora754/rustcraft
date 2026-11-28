package com.rustcraft.client;

import com.rustcraft.block.ModBlocks;
import com.rustcraft.item.ModItems;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(value = Side.CLIENT, modid = "rustcraft")
public class ClientModels {

    @SubscribeEvent
    public static void onModels(ModelRegistryEvent e) {
        for (Item i : ModItems.ALL) reg(i);
        for (Block b : ModBlocks.ALL) reg(Item.getItemFromBlock(b));
    }

    private static void reg(Item i) {
        ModelLoader.setCustomModelResourceLocation(i, 0, new ModelResourceLocation(i.getRegistryName(), "inventory"));
    }
}
