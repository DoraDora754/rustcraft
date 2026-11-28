package com.rustcraft.proxy;

public class CommonProxy {
    public void preInit() {}
    public void init() {}
    /** Called on the client when the server syncs the thirst value. */
    public void onThirst(float value) {}
}
