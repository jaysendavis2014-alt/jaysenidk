package dev.minephone.client;

import dev.minephone.settings.PhoneSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

public final class Notify {
    public static void toast(String title, String text) {
        if (!PhoneSettings.data().notifications) return;
        SystemToast.add(Minecraft.getInstance().gui.toastManager(), SystemToast.SystemToastId.PERIODIC_NOTIFICATION,
                Component.literal(title), Component.literal(text));
        beep(1.4f);
    }

    public static void beep(float pitch) {
        float volume = PhoneSettings.data().volume / 100f;
        if (volume <= 0 || !PhoneSettings.data().notifications) return;
        Minecraft.getInstance().getSoundManager().play(
                SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_PLING.value(), pitch, volume));
    }
}
