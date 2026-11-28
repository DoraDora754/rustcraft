package com.rustcraft.block;

import com.rustcraft.RustCraft;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;

import java.util.Random;
import java.util.function.Supplier;

/** Resource node lying on the ground (like Rust ore nodes). */
public class BlockNode extends Block {
    private final Supplier<Item> drop;
    private final int min, max;

    public BlockNode(String name, float hardness, int harvestLevel, Supplier<Item> drop, int min, int max) {
        super(Material.ROCK);
        this.drop = drop;
        this.min = min;
        this.max = max;
        setRegistryName(RustCraft.MODID, name);
        setUnlocalizedName(RustCraft.MODID + "." + name);
        setCreativeTab(RustCraft.TAB);
        setHardness(hardness);
        setResistance(hardness * 3.0F);
        setSoundType(SoundType.STONE);
        setHarvestLevel("pickaxe", harvestLevel);
    }

    @Override
    public Item getItemDropped(IBlockState state, Random rand, int fortune) {
        return drop.get();
    }

    @Override
    public int quantityDropped(Random random) {
        return min + random.nextInt(max - min + 1);
    }
}
