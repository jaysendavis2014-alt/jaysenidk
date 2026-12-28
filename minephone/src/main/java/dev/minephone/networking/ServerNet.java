package dev.minephone.networking;

import dev.minephone.calls.CallManager;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class ServerNet {
    private static final Set<UUID> muted = new HashSet<>();
    private static final Map<UUID, Long> lastMessage = new HashMap<>();

    public static boolean isMuted(UUID id) { return muted.contains(id); }

    public static void register() {
        ServerPlayNetworking.registerGlobalReceiver(Payloads.SendMessage.TYPE, (payload, context) -> {
            ServerPlayer from = context.player();
            ServerPlayer to = context.server().getPlayerList().getPlayer(payload.to());
            String text = payload.text().replaceAll("[\\p{Cntrl}§]", "").trim();
            long now = System.currentTimeMillis();
            String error = "";
            if (text.isEmpty()) error = "Empty message";
            else if (muted.contains(from.getUUID())) error = "You are muted";
            else if (now - lastMessage.getOrDefault(from.getUUID(), 0L) < 500) error = "Slow down";
            else if (to == null || to == from) error = "Player is offline";
            else if (!ServerPlayNetworking.canSend(to, Payloads.Message.TYPE)) error = "They don't have MinePhone";
            if (error.isEmpty()) {
                lastMessage.put(from.getUUID(), now);
                ServerPlayNetworking.send(to, new Payloads.Message(true, from.getUUID(), from.getName().getString(), text, ""));
            }
            String name = to == null ? "" : to.getName().getString();
            ServerPlayNetworking.send(from, new Payloads.Message(false, payload.to(), name, text, error));
        });
        ServerPlayNetworking.registerGlobalReceiver(Payloads.CallAction.TYPE,
                (payload, context) -> CallManager.handle(context.server(), context.player(), payload));
        ServerPlayNetworking.registerGlobalReceiver(Payloads.VoiceUp.TYPE,
                (payload, context) -> CallManager.voice(context.server(), context.player(), payload.data()));

        ServerTickEvents.END_SERVER_TICK.register(CallManager::tick);
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            CallManager.drop(server, handler.player.getUUID(), "Disconnected");
            lastMessage.remove(handler.player.getUUID());
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            CallManager.clear();
            lastMessage.clear();
            muted.clear();
        });

        // Operators can mute phone abuse. Lasts until server restart.
        CommandRegistrationCallback.EVENT.register((dispatcher, registries, environment) -> dispatcher.register(
                Commands.literal("minephone")
                        .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .then(Commands.literal("mute").then(Commands.argument("player", EntityArgument.player())
                                .executes(c -> mute(c.getSource(), EntityArgument.getPlayer(c, "player"), true))))
                        .then(Commands.literal("unmute").then(Commands.argument("player", EntityArgument.player())
                                .executes(c -> mute(c.getSource(), EntityArgument.getPlayer(c, "player"), false))))));
    }

    private static int mute(CommandSourceStack source, ServerPlayer player, boolean on) {
        if (on) muted.add(player.getUUID()); else muted.remove(player.getUUID());
        String text = (on ? "Muted " : "Unmuted ") + player.getName().getString() + " on MinePhone";
        source.sendSuccess(() -> Component.literal(text), true);
        return 1;
    }
}
