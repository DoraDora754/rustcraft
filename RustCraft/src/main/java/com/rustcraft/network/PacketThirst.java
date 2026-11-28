package com.rustcraft.network;

import com.rustcraft.RustCraft;
import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** Server -> client: current thirst value. */
public class PacketThirst implements IMessage {
    public float value;

    public PacketThirst() {}
    public PacketThirst(float value) { this.value = value; }

    @Override public void fromBytes(ByteBuf buf) { value = buf.readFloat(); }
    @Override public void toBytes(ByteBuf buf) { buf.writeFloat(value); }

    public static class Handler implements IMessageHandler<PacketThirst, IMessage> {
        @Override
        public IMessage onMessage(PacketThirst msg, MessageContext ctx) {
            RustCraft.proxy.onThirst(msg.value);
            return null;
        }
    }
}
