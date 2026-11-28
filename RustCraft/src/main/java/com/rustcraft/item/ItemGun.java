package com.rustcraft.item;

import com.rustcraft.RustCraft;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Supplier;

/**
 * Hitscan firearm. LMB fires (handled client-side -> PacketFire), R reloads, RMB zooms.
 * Magazine state lives in the stack NBT: ammo, nextShot, reloadEnd.
 */
public class ItemGun extends Item {
    public final float damage;
    public final int fireDelay;
    public final int magSize;
    public final int reloadTicks;
    public final boolean automatic;
    public final float spread;   // degrees
    public final float recoil;   // degrees of pitch kick
    public final float zoom;     // FOV multiplier while RMB is held
    private final Supplier<Item> ammo;

    public ItemGun(String name, float damage, int fireDelay, int magSize, int reloadTicks,
                   boolean automatic, float spread, float recoil, float zoom, Supplier<Item> ammo) {
        this.damage = damage;
        this.fireDelay = fireDelay;
        this.magSize = magSize;
        this.reloadTicks = reloadTicks;
        this.automatic = automatic;
        this.spread = spread;
        this.recoil = recoil;
        this.zoom = zoom;
        this.ammo = ammo;
        setRegistryName(RustCraft.MODID, name);
        setUnlocalizedName(RustCraft.MODID + "." + name);
        setCreativeTab(RustCraft.TAB);
        setMaxStackSize(1);
    }

    public Item getAmmoItem() { return ammo.get(); }

    // ---------- NBT helpers ----------
    private static NBTTagCompound tag(ItemStack s) {
        if (!s.hasTagCompound()) s.setTagCompound(new NBTTagCompound());
        return s.getTagCompound();
    }

    public static int getAmmo(ItemStack s) {
        NBTTagCompound t = s.getTagCompound();
        return t == null ? 0 : t.getInteger("ammo");
    }

    public static boolean isReloading(ItemStack s) {
        NBTTagCompound t = s.getTagCompound();
        return t != null && t.getLong("reloadEnd") > 0;
    }

    public static long getNextShot(ItemStack s) {
        NBTTagCompound t = s.getTagCompound();
        return t == null ? 0 : t.getLong("nextShot");
    }

    public static int countAmmo(EntityPlayer p, Item item) {
        int n = 0;
        for (ItemStack s : p.inventory.mainInventory) {
            if (!s.isEmpty() && s.getItem() == item) n += s.getCount();
        }
        return n;
    }

    // ---------- server logic ----------
    public static void handleFire(EntityPlayerMP p) {
        ItemStack stack = p.getHeldItemMainhand();
        if (!(stack.getItem() instanceof ItemGun) || p.isSpectator()) return;
        ItemGun gun = (ItemGun) stack.getItem();
        World w = p.world;
        long now = w.getTotalWorldTime();
        NBTTagCompound t = tag(stack);

        if (t.getLong("reloadEnd") > 0) return;
        if (now < t.getLong("nextShot")) return;

        if (t.getInteger("ammo") <= 0) {
            t.setLong("nextShot", now + 10);
            w.playSound(null, p.posX, p.posY, p.posZ, SoundEvents.BLOCK_DISPENSER_FAIL,
                    SoundCategory.PLAYERS, 0.6F, 1.8F);
            return;
        }
        t.setInteger("ammo", t.getInteger("ammo") - 1);
        t.setLong("nextShot", now + gun.fireDelay);
        gun.shoot(p);
    }

    public static void startReload(EntityPlayerMP p) {
        ItemStack stack = p.getHeldItemMainhand();
        if (!(stack.getItem() instanceof ItemGun)) return;
        ItemGun gun = (ItemGun) stack.getItem();
        NBTTagCompound t = tag(stack);
        if (t.getLong("reloadEnd") > 0) return;
        if (t.getInteger("ammo") >= gun.magSize) return;
        if (countAmmo(p, gun.getAmmoItem()) <= 0) return;
        t.setLong("reloadEnd", p.world.getTotalWorldTime() + gun.reloadTicks);
        p.world.playSound(null, p.posX, p.posY, p.posZ, SoundEvents.BLOCK_IRON_TRAPDOOR_CLOSE,
                SoundCategory.PLAYERS, 0.8F, 1.4F);
    }

    private void finishReload(ItemStack stack, EntityPlayer p) {
        NBTTagCompound t = tag(stack);
        int need = magSize - t.getInteger("ammo");
        int taken = 0;
        Item item = getAmmoItem();
        for (int i = 0; i < p.inventory.mainInventory.size() && need > 0; i++) {
            ItemStack s = p.inventory.getStackInSlot(i);
            if (!s.isEmpty() && s.getItem() == item) {
                ItemStack removed = p.inventory.decrStackSize(i, Math.min(need, s.getCount()));
                need -= removed.getCount();
                taken += removed.getCount();
            }
        }
        t.setInteger("ammo", t.getInteger("ammo") + taken);
        t.setLong("reloadEnd", 0);
        p.world.playSound(null, p.posX, p.posY, p.posZ, SoundEvents.BLOCK_IRON_TRAPDOOR_OPEN,
                SoundCategory.PLAYERS, 0.8F, 1.6F);
    }

    private void shoot(EntityPlayerMP p) {
        World w = p.world;
        Vec3d eye = p.getPositionEyes(1.0F);
        Vec3d look = p.getLookVec();
        double s = spread * 0.0175D * (p.isSneaking() ? 0.5D : 1.0D);
        Vec3d dir = look.addVector(w.rand.nextGaussian() * s, w.rand.nextGaussian() * s, w.rand.nextGaussian() * s).normalize();
        double range = 120.0D;
        Vec3d end = eye.add(dir.scale(range));

        RayTraceResult blockHit = w.rayTraceBlocks(eye, end, false, true, false);
        double best = blockHit != null ? blockHit.hitVec.distanceTo(eye) : range;

        Entity hit = null;
        Vec3d hitVec = null;
        AxisAlignedBB box = p.getEntityBoundingBox().expand(dir.x * range, dir.y * range, dir.z * range).grow(1.0D);
        List<Entity> list = w.getEntitiesWithinAABBExcludingEntity(p, box);
        for (Entity e : list) {
            if (!e.canBeCollidedWith() || e.isDead) continue;
            AxisAlignedBB bb = e.getEntityBoundingBox().grow(e.getCollisionBorderSize());
            RayTraceResult ri = bb.calculateIntercept(eye, end);
            if (ri != null) {
                double d = eye.distanceTo(ri.hitVec);
                if (d < best) {
                    best = d;
                    hit = e;
                    hitVec = ri.hitVec;
                }
            }
        }

        w.playSound(null, p.posX, p.posY, p.posZ, SoundEvents.ENTITY_GENERIC_EXPLODE,
                SoundCategory.PLAYERS, 0.5F, 1.6F + w.rand.nextFloat() * 0.3F);

        WorldServer ws = (WorldServer) w;
        if (hit != null) {
            float dmg = damage;
            boolean head = false;
            if (hit instanceof EntityLivingBase && hitVec.y > hit.posY + hit.getEyeHeight() - 0.25D) {
                dmg *= 2.0F;
                head = true;
            }
            hit.hurtResistantTime = 0;
            hit.attackEntityFrom(DamageSource.causePlayerDamage(p), dmg);
            ws.spawnParticle(EnumParticleTypes.CRIT, hitVec.x, hitVec.y, hitVec.z, 6, 0.1D, 0.1D, 0.1D, 0.05D);
            w.playSound(null, p.posX, p.posY, p.posZ, SoundEvents.ENTITY_ARROW_HIT_PLAYER,
                    SoundCategory.PLAYERS, 0.5F, head ? 1.5F : 1.0F);
        } else if (blockHit != null && blockHit.typeOfHit == RayTraceResult.Type.BLOCK) {
            Vec3d v = blockHit.hitVec;
            ws.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, v.x, v.y, v.z, 4, 0.05D, 0.05D, 0.05D, 0.01D);
        }
    }

    // ---------- item behaviour ----------
    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        if (world.isRemote || !(entity instanceof EntityPlayer)) return;
        NBTTagCompound t = stack.getTagCompound();
        if (t == null) return;
        long end = t.getLong("reloadEnd");
        if (end > 0) {
            if (!selected) {
                t.setLong("reloadEnd", 0);       // switched weapon -> reload cancelled
            } else if (world.getTotalWorldTime() >= end) {
                finishReload(stack, (EntityPlayer) entity);
            }
        }
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || oldStack.getItem() != newStack.getItem();
    }

    @Override public float getDestroySpeed(ItemStack stack, IBlockState state) { return 0.0F; }

    @Override
    public boolean canDestroyBlockInCreative(World world, BlockPos pos, ItemStack stack, EntityPlayer player) {
        return false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
        tooltip.add(I18n.format("rustcraft.tooltip.ammo", getAmmo(stack), magSize));
        tooltip.add(I18n.format("rustcraft.tooltip.damage", damage));
    }
}
