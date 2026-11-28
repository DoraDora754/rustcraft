package com.rustcraft.event;

import com.rustcraft.item.ItemCanteen;
import com.rustcraft.item.ItemGun;
import com.rustcraft.item.ModItems;
import com.rustcraft.network.NetworkHandler;
import com.rustcraft.network.PacketThirst;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

/** Thirst, starter kit, cloth drops from grass, no melee with guns. */
@Mod.EventBusSubscriber(modid = "rustcraft")
public class ModEvents {
    public static final float MAX_THIRST = 20.0F;
    private static final String KEY = "rc_thirst";
    private static final String STARTED = "rc_started";

    // ---------- thirst data (stored in persisted player NBT) ----------
    private static NBTTagCompound persisted(EntityPlayer p) {
        NBTTagCompound data = p.getEntityData();
        if (!data.hasKey(EntityPlayer.PERSISTED_NBT_TAG, 10)) {
            data.setTag(EntityPlayer.PERSISTED_NBT_TAG, new NBTTagCompound());
        }
        return data.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
    }

    public static float getThirst(EntityPlayer p) {
        NBTTagCompound d = persisted(p);
        return d.hasKey(KEY) ? d.getFloat(KEY) : MAX_THIRST;
    }

    public static void setThirst(EntityPlayer p, float v) {
        persisted(p).setFloat(KEY, Math.max(0.0F, Math.min(MAX_THIRST, v)));
    }

    public static void addThirst(EntityPlayer p, float amount) {
        setThirst(p, getThirst(p) + amount);
        if (p instanceof EntityPlayerMP) sync((EntityPlayerMP) p);
    }

    private static void sync(EntityPlayerMP p) {
        NetworkHandler.CHANNEL.sendTo(new PacketThirst(getThirst(p)), p);
    }

    // ---------- events ----------
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.side != Side.SERVER) return;
        EntityPlayer p = e.player;
        if (p.capabilities.isCreativeMode || p.isSpectator() || !p.isEntityAlive()) return;

        float drain = 0.0011F;                    // ~15 minutes from full to empty
        if (p.isSprinting()) drain *= 2.5F;
        float t = Math.max(0.0F, getThirst(p) - drain);
        setThirst(p, t);

        if (t <= 0.0F && p.ticksExisted % 40 == 0) {
            p.attackEntityFrom(DamageSource.STARVE, 1.0F);
        }
        if (p.ticksExisted % 20 == 0) sync((EntityPlayerMP) p);
    }

    @SubscribeEvent
    public static void onLogin(net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent e) {
        if (e.player.world.isRemote) return;
        EntityPlayer p = e.player;
        NBTTagCompound d = persisted(p);
        if (!d.getBoolean(STARTED)) {
            d.setBoolean(STARTED, true);
            p.inventory.addItemStackToInventory(new ItemStack(ModItems.ROCK));
            p.inventory.addItemStackToInventory(ItemCanteen.full());
        }
        sync((EntityPlayerMP) p);
    }

    @SubscribeEvent
    public static void onRespawn(net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerRespawnEvent e) {
        if (e.player.world.isRemote) return;
        setThirst(e.player, MAX_THIRST);
        sync((EntityPlayerMP) e.player);
    }

    @SubscribeEvent
    public static void onAttack(AttackEntityEvent e) {
        if (e.getEntityPlayer().getHeldItemMainhand().getItem() instanceof ItemGun) {
            e.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onHarvest(BlockEvent.HarvestDropsEvent e) {
        if (e.getState().getBlock() == Blocks.TALLGRASS && !e.isSilkTouching()
                && e.getWorld().rand.nextFloat() < 0.25F) {
            e.getDrops().add(new ItemStack(ModItems.CLOTH));
        }
    }
}
