package com.rustcraft.client;

import com.rustcraft.item.ItemGun;
import com.rustcraft.network.NetworkHandler;
import com.rustcraft.network.PacketFire;
import com.rustcraft.network.PacketReload;
import com.rustcraft.proxy.ClientProxy;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.FOVUpdateEvent;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(value = Side.CLIENT, modid = "rustcraft")
public class ClientEvents {
    private static boolean wasDown = false;
    private static long nextClientShot = 0;

    // ---------- shooting input + recoil ----------
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.world == null) {
            wasDown = false;
            return;
        }
        boolean down = mc.currentScreen == null && mc.inGameHasFocus && mc.gameSettings.keyBindAttack.isKeyDown();
        ItemStack held = mc.player.getHeldItemMainhand();
        if (down && held.getItem() instanceof ItemGun && !mc.player.isSpectator()) {
            ItemGun gun = (ItemGun) held.getItem();
            if (gun.automatic || !wasDown) {
                NetworkHandler.CHANNEL.sendToServer(new PacketFire());
                long now = mc.world.getTotalWorldTime();
                if (ItemGun.getAmmo(held) > 0 && !ItemGun.isReloading(held)
                        && now >= nextClientShot && now >= ItemGun.getNextShot(held)) {
                    nextClientShot = now + gun.fireDelay;
                    mc.player.rotationPitch = Math.max(-90.0F, mc.player.rotationPitch - gun.recoil);
                    mc.player.rotationYaw += (mc.world.rand.nextFloat() - 0.5F) * gun.recoil * 0.6F;
                }
            }
        }
        wasDown = down;
    }

    @SubscribeEvent
    public static void onKey(InputEvent.KeyInputEvent e) {
        if (ClientProxy.RELOAD != null && ClientProxy.RELOAD.isPressed()) {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.player != null && mc.player.getHeldItemMainhand().getItem() instanceof ItemGun) {
                NetworkHandler.CHANNEL.sendToServer(new PacketReload());
            }
        }
    }

    @SubscribeEvent
    public static void onFov(FOVUpdateEvent e) {
        Minecraft mc = Minecraft.getMinecraft();
        ItemStack held = e.getEntity().getHeldItemMainhand();
        if (held.getItem() instanceof ItemGun && mc.currentScreen == null && mc.gameSettings.keyBindUseItem.isKeyDown()) {
            e.setNewfov(e.getNewfov() * ((ItemGun) held.getItem()).zoom);
        }
    }

    // ---------- Rust-style inventory ----------
    @SubscribeEvent
    public static void onGuiOpen(GuiOpenEvent e) {
        if (e.getGui() != null && e.getGui().getClass() == GuiInventory.class) {
            EntityPlayer p = Minecraft.getMinecraft().player;
            if (p != null && !p.capabilities.isCreativeMode) {
                e.setGui(new GuiRustInventory(p));
            }
        }
    }

    // ---------- HUD ----------
    @SubscribeEvent
    public static void onOverlayPre(RenderGameOverlayEvent.Pre e) {
        switch (e.getType()) {
            case HEALTH:
            case FOOD:
            case ARMOR:
                e.setCanceled(true);
                break;
            default:
                break;
        }
    }

    @SubscribeEvent
    public static void onOverlayPost(RenderGameOverlayEvent.Post e) {
        if (e.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings.hideGUI || mc.player == null || !mc.playerController.shouldDrawHUD()) return;

        ScaledResolution res = e.getResolution();
        int w = res.getScaledWidth();
        int h = res.getScaledHeight();
        EntityPlayer p = mc.player;

        GlStateManager.enableBlend();
        int x = 6;
        int y = h - 6 - 3 * 14 + 2;
        bar(mc, x, y,      I18n.format("rustcraft.hud.health"), p.getHealth(), p.getMaxHealth(), 0xFFC4442F);
        bar(mc, x, y + 14, I18n.format("rustcraft.hud.food"),   p.getFoodStats().getFoodLevel(), 20.0F, 0xFFD38C2B);
        bar(mc, x, y + 28, I18n.format("rustcraft.hud.water"),  ClientData.thirst, 20.0F, 0xFF2F8BC4);

        ItemStack held = p.getHeldItemMainhand();
        if (held.getItem() instanceof ItemGun) {
            drawAmmo(mc, p, held, w, h);
        }
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private static void bar(Minecraft mc, int x, int y, String label, float value, float max, int color) {
        float pct = Math.max(0.0F, Math.min(1.0F, value / max));
        int w = 96, h = 12;
        Gui.drawRect(x - 1, y - 1, x + w + 1, y + h + 1, 0xAA000000);
        Gui.drawRect(x, y, x + w, y + h, 0xFF202020);
        int c = color;
        if (pct < 0.25F && (System.currentTimeMillis() / 300) % 2 == 0) c = 0xFF7A2A1E;
        Gui.drawRect(x, y, x + (int) (w * pct), y + h, c);
        FontRenderer fr = mc.fontRenderer;
        fr.drawStringWithShadow(label, x + 3, y + 2, 0xFFFFFFFF);
        String v = String.valueOf((int) Math.ceil(value));
        fr.drawStringWithShadow(v, x + w - 3 - fr.getStringWidth(v), y + 2, 0xFFFFFFFF);
    }

    private static void drawAmmo(Minecraft mc, EntityPlayer p, ItemStack held, int w, int h) {
        ItemGun gun = (ItemGun) held.getItem();
        FontRenderer fr = mc.fontRenderer;
        int mag = ItemGun.getAmmo(held);
        int reserve = ItemGun.countAmmo(p, gun.getAmmoItem());
        String text = mag + " / " + reserve;
        int color = mag == 0 ? 0xFFFF5555 : 0xFFFFFFFF;

        GlStateManager.pushMatrix();
        GlStateManager.translate(w - 10 - fr.getStringWidth(text) * 2, h - 34, 0);
        GlStateManager.scale(2.0F, 2.0F, 1.0F);
        fr.drawStringWithShadow(text, 0, 0, color);
        GlStateManager.popMatrix();

        String name = held.getDisplayName();
        if (ItemGun.isReloading(held)) name = I18n.format("rustcraft.hud.reloading");
        fr.drawStringWithShadow(name, w - 10 - fr.getStringWidth(name), h - 16, 0xFFCCCCCC);
    }
}
