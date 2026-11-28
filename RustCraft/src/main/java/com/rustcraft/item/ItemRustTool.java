package com.rustcraft.item;

import com.google.common.collect.Multimap;
import com.rustcraft.RustCraft;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Simple pickaxe / hatchet without vanilla ToolMaterial. */
public class ItemRustTool extends Item {
    private final String toolClass;
    private final float efficiency;
    private final double damage;

    public ItemRustTool(String name, String toolClass, int harvestLevel, int uses, float efficiency, double damage) {
        this.toolClass = toolClass;
        this.efficiency = efficiency;
        this.damage = damage;
        setRegistryName(RustCraft.MODID, name);
        setUnlocalizedName(RustCraft.MODID + "." + name);
        setCreativeTab(RustCraft.TAB);
        setMaxStackSize(1);
        setMaxDamage(uses);
        setHarvestLevel(toolClass, harvestLevel);
    }

    @Override
    public float getDestroySpeed(ItemStack stack, IBlockState state) {
        Material m = state.getMaterial();
        if ("pickaxe".equals(toolClass)) {
            if (m == Material.ROCK || m == Material.IRON || m == Material.ANVIL) return efficiency;
        } else if ("axe".equals(toolClass)) {
            if (m == Material.WOOD || m == Material.PLANTS || m == Material.VINE) return efficiency;
        }
        return 1.0F;
    }

    @Override
    public boolean onBlockDestroyed(ItemStack stack, World world, IBlockState state, BlockPos pos, EntityLivingBase entity) {
        if (!world.isRemote && state.getBlockHardness(world, pos) != 0.0F) {
            stack.damageItem(1, entity);
        }
        return true;
    }

    @Override
    public boolean hitEntity(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
        stack.damageItem(2, attacker);
        return true;
    }

    @Override
    public Multimap<String, AttributeModifier> getItemAttributeModifiers(EntityEquipmentSlot slot) {
        Multimap<String, AttributeModifier> map = super.getItemAttributeModifiers(slot);
        if (slot == EntityEquipmentSlot.MAINHAND) {
            map.put(SharedMonsterAttributes.ATTACK_DAMAGE.getName(),
                    new AttributeModifier(ATTACK_DAMAGE_MODIFIER, "Weapon modifier", damage, 0));
            map.put(SharedMonsterAttributes.ATTACK_SPEED.getName(),
                    new AttributeModifier(ATTACK_SPEED_MODIFIER, "Weapon modifier", -2.4D, 0));
        }
        return map;
    }
}
