package com.rustcraft.item;

import com.rustcraft.RustCraft;
import net.minecraft.item.Item;

import java.util.ArrayList;
import java.util.List;

public class ModItems {
    public static final List<Item> ALL = new ArrayList<>();

    // resources
    public static Item STONES, CLOTH, METAL_ORE, SULFUR_ORE, METAL_FRAGMENTS, SULFUR, GUNPOWDER, SCRAP;
    // ammo
    public static Item RIFLE_AMMO, PISTOL_AMMO;
    // tools
    public static Item ROCK, STONE_HATCHET, STONE_PICKAXE, METAL_HATCHET, METAL_PICKAXE;
    // misc
    public static Item CANTEEN;
    // guns
    public static ItemGun AK47, THOMPSON, BOLT_RIFLE;

    public static void init() {
        STONES = basic("stones");
        CLOTH = basic("cloth");
        METAL_ORE = basic("metal_ore");
        SULFUR_ORE = basic("sulfur_ore");
        METAL_FRAGMENTS = basic("metal_fragments");
        SULFUR = basic("sulfur");
        GUNPOWDER = basic("gunpowder");
        SCRAP = basic("scrap");
        RIFLE_AMMO = basic("rifle_ammo");
        PISTOL_AMMO = basic("pistol_ammo");

        //                                 name             tool       lvl uses eff   dmg
        ROCK           = add(new ItemRustTool("rock",          "pickaxe", 0,  60,  2.5F, 2.0D));
        STONE_HATCHET  = add(new ItemRustTool("stone_hatchet", "axe",     1, 131,  5.0F, 4.0D));
        STONE_PICKAXE  = add(new ItemRustTool("stone_pickaxe", "pickaxe", 1, 131,  5.0F, 2.5D));
        METAL_HATCHET  = add(new ItemRustTool("metal_hatchet", "axe",     2, 250,  8.0F, 6.0D));
        METAL_PICKAXE  = add(new ItemRustTool("metal_pickaxe", "pickaxe", 2, 250,  8.0F, 3.5D));

        CANTEEN = add(new ItemCanteen());

        //                       name       dmg  delay mag reload auto  spread recoil zoom  ammo
        AK47      = (ItemGun) add(new ItemGun("ak47",       7.0F, 3, 30, 55, true,  1.6F, 1.4F, 0.85F, () -> RIFLE_AMMO));
        THOMPSON  = (ItemGun) add(new ItemGun("thompson",   5.5F, 3, 20, 45, true,  2.0F, 1.0F, 0.88F, () -> PISTOL_AMMO));
        BOLT_RIFLE = (ItemGun) add(new ItemGun("bolt_rifle", 16.0F, 24, 4, 70, false, 0.15F, 3.5F, 0.35F, () -> RIFLE_AMMO));
    }

    private static Item basic(String name) {
        Item i = new Item();
        i.setRegistryName(RustCraft.MODID, name);
        i.setUnlocalizedName(RustCraft.MODID + "." + name);
        i.setCreativeTab(RustCraft.TAB);
        return add(i);
    }

    private static Item add(Item i) {
        ALL.add(i);
        return i;
    }
}
