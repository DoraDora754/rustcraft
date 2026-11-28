package com.rustcraft.proxy;

import com.rustcraft.client.ClientData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import org.lwjgl.input.Keyboard;

public class ClientProxy extends CommonProxy {
    public static KeyBinding RELOAD;

    @Override
    public void init() {
        RELOAD = new KeyBinding("key.rustcraft.reload", Keyboard.KEY_R, "key.categories.rustcraft");
        ClientRegistry.registerKeyBinding(RELOAD);
    }

    @Override
    public void onThirst(final float value) {
        Minecraft.getMinecraft().addScheduledTask(() -> ClientData.thirst = value);
    }
}
