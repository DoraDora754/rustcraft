package com.rustcraft;

import com.rustcraft.item.ModItems;
import com.rustcraft.network.NetworkHandler;
import com.rustcraft.proxy.CommonProxy;
import com.rustcraft.world.WorldGenNodes;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;

@Mod(modid = RustCraft.MODID, name = RustCraft.NAME, version = RustCraft.VERSION, acceptedMinecraftVersions = "[1.12.2]")
public class RustCraft {
    public static final String MODID = "rustcraft";
    public static final String NAME = "RustCraft";
    public static final String VERSION = "1.0.0";

    @SidedProxy(clientSide = "com.rustcraft.proxy.ClientProxy", serverSide = "com.rustcraft.proxy.CommonProxy")
    public static CommonProxy proxy;

    public static final CreativeTabs TAB = new CreativeTabs(MODID) {
        @Override
        public ItemStack getTabIconItem() {
            return new ItemStack(ModItems.AK47);
        }
    };

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent e) {
        NetworkHandler.init();
        GameRegistry.registerWorldGenerator(new WorldGenNodes(), 3);
        proxy.preInit();
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent e) {
        GameRegistry.addSmelting(new ItemStack(ModItems.METAL_ORE), new ItemStack(ModItems.METAL_FRAGMENTS, 2), 0.5F);
        GameRegistry.addSmelting(new ItemStack(ModItems.SULFUR_ORE), new ItemStack(ModItems.SULFUR, 2), 0.3F);
        proxy.init();
    }
}
