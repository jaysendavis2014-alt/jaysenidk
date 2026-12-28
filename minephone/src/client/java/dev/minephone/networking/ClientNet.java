package dev.minephone.networking;

import dev.minephone.calls.ClientCall;
import dev.minephone.calls.VoiceAudio;
import dev.minephone.messages.MessageStore;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public final class ClientNet {
    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(Payloads.Message.TYPE,
                (p, context) -> context.client().execute(() -> MessageStore.receive(p)));
        ClientPlayNetworking.registerGlobalReceiver(Payloads.CallStatus.TYPE,
                (p, context) -> context.client().execute(() -> ClientCall.status(context.client(), p)));
        ClientPlayNetworking.registerGlobalReceiver(Payloads.VoiceDown.TYPE,
                (p, context) -> VoiceAudio.play(p.data()));
    }

    public static boolean serverHasPhone() {
        return ClientPlayNetworking.canSend(Payloads.SendMessage.TYPE);
    }
}
