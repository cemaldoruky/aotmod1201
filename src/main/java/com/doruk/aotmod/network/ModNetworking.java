package com.doruk.aotmod.network;

import com.doruk.aotmod.AotMod;
import com.doruk.aotmod.item.ModItems;
import com.doruk.aotmod.item.OdmGearItem;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

public class ModNetworking {
    public static final Identifier FIRE_HOOK_ID = new Identifier(AotMod.MOD_ID, "fire_hook");

    public static void registerC2SPackets() {
        ServerPlayNetworking.registerGlobalReceiver(FIRE_HOOK_ID, (server, player, handler, buf, responseSender) -> {
            server.execute(() -> {
                // Oyuncunun envanterinde veya elinde ODM Gear varsa kanca ateşle
                ItemStack odmStack = findOdmGear(player);
                if (!odmStack.isEmpty()) {
                    OdmGearItem.activateHook(player.getWorld(), player, odmStack);
                }
            });
        });
    }

    private static ItemStack findOdmGear(net.minecraft.entity.player.PlayerEntity player) {
        if (player.getMainHandStack().isOf(ModItems.ODM_GEAR)) return player.getMainHandStack();
        if (player.getOffHandStack().isOf(ModItems.ODM_GEAR)) return player.getOffHandStack();
        for (int i = 0; i < player.getInventory().size(); i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (stack.isOf(ModItems.ODM_GEAR)) return stack;
        }
        return ItemStack.EMPTY;
    }
}
