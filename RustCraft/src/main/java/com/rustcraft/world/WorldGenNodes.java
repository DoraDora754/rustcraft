package com.rustcraft.world;

import com.rustcraft.block.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.fml.common.IWorldGenerator;

import java.util.Random;

/** Scatters stone / metal / sulfur nodes on the overworld surface. */
public class WorldGenNodes implements IWorldGenerator {

    @Override
    public void generate(Random rand, int chunkX, int chunkZ, World world, IChunkGenerator gen, IChunkProvider provider) {
        if (world.provider.getDimension() != 0) return;
        spawn(world, rand, chunkX, chunkZ, ModBlocks.STONE_NODE, 2, 0.50F);
        spawn(world, rand, chunkX, chunkZ, ModBlocks.METAL_NODE, 1, 0.30F);
        spawn(world, rand, chunkX, chunkZ, ModBlocks.SULFUR_NODE, 1, 0.20F);
    }

    private void spawn(World world, Random rand, int cx, int cz, Block node, int tries, float chance) {
        for (int i = 0; i < tries; i++) {
            if (rand.nextFloat() > chance) continue;
            int x = cx * 16 + 8 + rand.nextInt(16);
            int z = cz * 16 + 8 + rand.nextInt(16);
            BlockPos top = world.getHeight(new BlockPos(x, 0, z));
            if (top.getY() < 2 || !world.isAirBlock(top)) continue;
            IBlockState below = world.getBlockState(top.down());
            Material m = below.getMaterial();
            if (m == Material.GRASS || m == Material.GROUND || m == Material.SAND || m == Material.ROCK) {
                world.setBlockState(top, node.getDefaultState(), 2);
            }
        }
    }
}
