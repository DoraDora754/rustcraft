package com.rustcraft.network;

import com.rustcraft.RustCraft;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

public class NetworkHandler {
    public static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel(RustCraft.MODID);

    public static void init() {
        CHANNEL.registerMessage(PacketFire.Handler.class, PacketFire.class, 0, Side.SERVER);
        CHANNEL.registerMessage(PacketReload.Handler.class, PacketReload.class, 1, Side.SERVER);
        CHANNEL.registerMessage(PacketThirst.Handler.class, PacketThirst.class, 2, Side.CLIENT);
    }
}
