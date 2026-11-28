package com.rustcraft.item;

import com.rustcraft.RustCraft;
import com.rustcraft.event.ModEvents;
import net.minecraft.block.material.Material;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

/** Right-click water to fill, right-click anywhere else to drink. */
public class ItemCanteen extends Item {
    public static final int MAX = 4;
    public static final float THIRST_PER_SIP = 5.0F;

    public ItemCanteen() {
        setRegistryName(RustCraft.MODID, "canteen");
        setUnlocalizedName(RustCraft.MODID + ".canteen");
        setCreativeTab(RustCraft.TAB);
        setMaxStackSize(1);
    }

    public static int getWater(ItemStack s) {
        NBTTagCompound t = s.getTagCompound();
        return t == null ? 0 : t.getInteger("water");
    }

    public static void setWater(ItemStack s, int v) {
        if (!s.hasTagCompound()) s.setTagCompound(new NBTTagCompound());
        s.getTagCompound().setInteger("water", Math.max(0, Math.min(MAX, v)));
    }

    public static ItemStack full() {
        ItemStack s = new ItemStack(ModItems.CANTEEN);
        setWater(s, MAX);
        return s;
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        RayTraceResult r = this.rayTrace(world, player, true);
        if (r != null && r.typeOfHit == RayTraceResult.Type.BLOCK
                && world.getBlockState(r.getBlockPos()).getMaterial() == Material.WATER) {
            if (getWater(stack) < MAX) {
                if (!world.isRemote) {
                    setWater(stack, MAX);
                    world.playSound(null, player.posX, player.posY, player.posZ,
                            SoundEvents.ITEM_BUCKET_FILL, SoundCategory.PLAYERS, 1.0F, 1.0F);
                }
                return new ActionResult<>(EnumActionResult.SUCCESS, stack);
            }
            return new ActionResult<>(EnumActionResult.FAIL, stack);
        }
        if (getWater(stack) > 0) {
            player.setActiveHand(hand);
            return new ActionResult<>(EnumActionResult.SUCCESS, stack);
        }
        return new ActionResult<>(EnumActionResult.FAIL, stack);
    }

    @Override
    public ItemStack onItemUseFinish(ItemStack stack, World world, EntityLivingBase entity) {
        if (!world.isRemote && entity instanceof EntityPlayer && getWater(stack) > 0) {
            setWater(stack, getWater(stack) - 1);
            ModEvents.addThirst((EntityPlayer) entity, THIRST_PER_SIP);
        }
        return stack;
    }

    @Override public EnumAction getItemUseAction(ItemStack stack) { return EnumAction.DRINK; }
    @Override public int getMaxItemUseDuration(ItemStack stack) { return 32; }

    @Override public boolean showDurabilityBar(ItemStack stack) { return getWater(stack) < MAX; }
    @Override public double getDurabilityForDisplay(ItemStack stack) { return 1.0D - (double) getWater(stack) / MAX; }
    @Override public int getRGBDurabilityForDisplay(ItemStack stack) { return 0x2F8BC4; }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || oldStack.getItem() != newStack.getItem();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
        tooltip.add(I18n.format("rustcraft.tooltip.water", getWater(stack), MAX));
    }
}
