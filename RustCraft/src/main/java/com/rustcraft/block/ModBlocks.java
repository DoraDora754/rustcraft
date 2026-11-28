package com.rustcraft.block;

import com.rustcraft.item.ModItems;
import net.minecraft.block.Block;

import java.util.ArrayList;
import java.util.List;

public class ModBlocks {
    public static final List<Block> ALL = new ArrayList<>();

    public static Block STONE_NODE, METAL_NODE, SULFUR_NODE;

    public static void init() {
        //                                name          hard lvl  drop                          min max
        STONE_NODE  = add(new BlockNode("stone_node",  2.0F, 0, () -> ModItems.STONES,      4, 8));
        METAL_NODE  = add(new BlockNode("metal_node",  3.0F, 1, () -> ModItems.METAL_ORE,   3, 6));
        SULFUR_NODE = add(new BlockNode("sulfur_node", 3.0F, 1, () -> ModItems.SULFUR_ORE,  3, 6));
    }

    private static Block add(Block b) {
        ALL.add(b);
        return b;
    }
}
