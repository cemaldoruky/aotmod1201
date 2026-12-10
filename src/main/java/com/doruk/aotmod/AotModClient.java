package com.doruk.aotmod;

import com.doruk.aotmod.network.ModNetworking;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class AotModClient implements ClientModInitializer {
    public static KeyBinding fireHookKey;

    @Override
    public void onInitializeClient() {
        fireHookKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.aotmod.fire_hook",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                "key.categories.aotmod"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (fireHookKey.wasPressed()) {
                if (client.player != null) {
                    ClientPlayNetworking.send(ModNetworking.FIRE_HOOK_ID, PacketByteBufs.create());
                }
            }
        });
    }
}
