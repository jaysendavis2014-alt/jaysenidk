package dev.minephone.calls;

import dev.minephone.networking.Payloads;
import dev.minephone.networking.ServerNet;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Server side call state. Both players map to the same Call. */
public final class CallManager {
    private static final class Call {
        final UUID caller, callee;
        boolean active;
        int ringTicks;
        Call(UUID caller, UUID callee) { this.caller = caller; this.callee = callee; }
        UUID other(UUID id) { return id.equals(caller) ? callee : caller; }
    }

    private static final Map<UUID, Call> calls = new HashMap<>();
    private static final Map<UUID, int[]> voiceCount = new HashMap<>();

    public static void handle(MinecraftServer server, ServerPlayer player, Payloads.CallAction action) {
        UUID id = player.getUUID();
        Call call = calls.get(id);
        if (action.action() == Payloads.DIAL) {
            ServerPlayer target = server.getPlayerList().getPlayer(action.target());
            String error = null;
            if (call != null) return;
            if (ServerNet.isMuted(id)) error = "You are muted";
            else if (target == null || target == player) error = "Player is offline";
            else if (!ServerPlayNetworking.canSend(target, Payloads.CallStatus.TYPE)) error = "They don't have MinePhone";
            else if (calls.containsKey(target.getUUID())) error = "Line busy";
            if (error != null) {
                ServerPlayNetworking.send(player, new Payloads.CallStatus(Payloads.ENDED, action.target(), "", error));
                return;
            }
            Call created = new Call(id, target.getUUID());
            calls.put(created.caller, created);
            calls.put(created.callee, created);
            status(server, id, Payloads.OUTGOING, target.getUUID(), "");
            status(server, target.getUUID(), Payloads.INCOMING, id, "");
        } else if (call != null) {
            if (action.action() == Payloads.ACCEPT && !call.active && id.equals(call.callee)) {
                call.active = true;
                status(server, call.caller, Payloads.ACTIVE, call.callee, "");
                status(server, call.callee, Payloads.ACTIVE, call.caller, "");
            } else if (action.action() == Payloads.DECLINE) {
                drop(server, id, "Declined");
            } else if (action.action() == Payloads.HANGUP) {
                drop(server, id, "Call ended");
            }
        }
    }

    public static void voice(MinecraftServer server, ServerPlayer player, byte[] data) {
        Call call = calls.get(player.getUUID());
        if (call == null || !call.active || ServerNet.isMuted(player.getUUID())) return;
        int[] count = voiceCount.computeIfAbsent(player.getUUID(), k -> new int[2]);
        int second = (int) (System.currentTimeMillis() / 1000);
        if (count[0] != second) { count[0] = second; count[1] = 0; }
        if (++count[1] > 15) return;
        ServerPlayer other = server.getPlayerList().getPlayer(call.other(player.getUUID()));
        if (other != null) ServerPlayNetworking.send(other, new Payloads.VoiceDown(data));
    }

    public static void drop(MinecraftServer server, UUID id, String reason) {
        Call call = calls.get(id);
        if (call == null) return;
        calls.remove(call.caller);
        calls.remove(call.callee);
        status(server, call.caller, Payloads.ENDED, call.callee, reason);
        status(server, call.callee, Payloads.ENDED, call.caller, reason);
    }

    public static void tick(MinecraftServer server) {
        for (Call call : new ArrayList<>(calls.values())) {
            if (!call.active && ++call.ringTicks > 1200) drop(server, call.caller, "No answer");
        }
    }

    public static void clear() {
        calls.clear();
        voiceCount.clear();
    }

    private static void status(MinecraftServer server, UUID to, int state, UUID peer, String info) {
        ServerPlayer player = server.getPlayerList().getPlayer(to);
        if (player == null) return;
        ServerPlayer other = server.getPlayerList().getPlayer(peer);
        String name = other == null ? "" : other.getName().getString();
        ServerPlayNetworking.send(player, new Payloads.CallStatus(state, peer, name, info));
    }
}
