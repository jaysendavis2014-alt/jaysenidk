package dev.minephone.networking;

import dev.minephone.MinePhone;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.UUID;

public final class Payloads {
    public static final int MAX_TEXT = 200, VOICE_BYTES = 800;

    private static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> id(String name) {
        return new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(MinePhone.ID, name));
    }

    public record SendMessage(UUID to, String text) implements CustomPacketPayload {
        public static final Type<SendMessage> TYPE = id("send_message");
        public static final StreamCodec<RegistryFriendlyByteBuf, SendMessage> CODEC = StreamCodec.composite(
                UUIDUtil.STREAM_CODEC, SendMessage::to,
                ByteBufCodecs.stringUtf8(MAX_TEXT), SendMessage::text,
                SendMessage::new);
        @Override public Type<SendMessage> type() { return TYPE; }
    }

    /** incoming=true: peer sent this to you. incoming=false: result of your own send. */
    public record Message(boolean incoming, UUID peer, String name, String text, String error) implements CustomPacketPayload {
        public static final Type<Message> TYPE = id("message");
        public static final StreamCodec<RegistryFriendlyByteBuf, Message> CODEC = StreamCodec.composite(
                ByteBufCodecs.BOOL, Message::incoming,
                UUIDUtil.STREAM_CODEC, Message::peer,
                ByteBufCodecs.stringUtf8(64), Message::name,
                ByteBufCodecs.stringUtf8(MAX_TEXT), Message::text,
                ByteBufCodecs.stringUtf8(100), Message::error,
                Message::new);
        @Override public Type<Message> type() { return TYPE; }
    }

    public static final int DIAL = 0, ACCEPT = 1, DECLINE = 2, HANGUP = 3;

    public record CallAction(int action, UUID target) implements CustomPacketPayload {
        public static final Type<CallAction> TYPE = id("call_action");
        public static final StreamCodec<RegistryFriendlyByteBuf, CallAction> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, CallAction::action,
                UUIDUtil.STREAM_CODEC, CallAction::target,
                CallAction::new);
        @Override public Type<CallAction> type() { return TYPE; }
    }

    public static final int ENDED = 0, OUTGOING = 1, INCOMING = 2, ACTIVE = 3;

    public record CallStatus(int state, UUID peer, String name, String info) implements CustomPacketPayload {
        public static final Type<CallStatus> TYPE = id("call_status");
        public static final StreamCodec<RegistryFriendlyByteBuf, CallStatus> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, CallStatus::state,
                UUIDUtil.STREAM_CODEC, CallStatus::peer,
                ByteBufCodecs.stringUtf8(64), CallStatus::name,
                ByteBufCodecs.stringUtf8(100), CallStatus::info,
                CallStatus::new);
        @Override public Type<CallStatus> type() { return TYPE; }
    }

    public record VoiceUp(byte[] data) implements CustomPacketPayload {
        public static final Type<VoiceUp> TYPE = id("voice_up");
        public static final StreamCodec<RegistryFriendlyByteBuf, VoiceUp> CODEC = StreamCodec.composite(
                ByteBufCodecs.byteArray(VOICE_BYTES), VoiceUp::data, VoiceUp::new);
        @Override public Type<VoiceUp> type() { return TYPE; }
    }

    public record VoiceDown(byte[] data) implements CustomPacketPayload {
        public static final Type<VoiceDown> TYPE = id("voice_down");
        public static final StreamCodec<RegistryFriendlyByteBuf, VoiceDown> CODEC = StreamCodec.composite(
                ByteBufCodecs.byteArray(VOICE_BYTES), VoiceDown::data, VoiceDown::new);
        @Override public Type<VoiceDown> type() { return TYPE; }
    }

    public static void register() {
        PayloadTypeRegistry.serverboundPlay().register(SendMessage.TYPE, SendMessage.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(CallAction.TYPE, CallAction.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(VoiceUp.TYPE, VoiceUp.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(Message.TYPE, Message.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(CallStatus.TYPE, CallStatus.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(VoiceDown.TYPE, VoiceDown.CODEC);
    }
}
