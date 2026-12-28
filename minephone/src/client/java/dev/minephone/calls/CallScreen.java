package dev.minephone.calls;

import dev.minephone.networking.Payloads;
import dev.minephone.screen.PhoneScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Util;

public class CallScreen extends PhoneScreen {
    public CallScreen() { super("Call"); }

    @Override
    protected void drawApp(GuiGraphicsExtractor g) {
        g.centeredText(font, ClientCall.name, W / 2, 60, textColor());
        long secs = (Util.getMillis() - ClientCall.since) / 1000;
        String label = switch (ClientCall.state) {
            case Payloads.OUTGOING -> "Calling" + ".".repeat((int) (secs % 4));
            case Payloads.INCOMING -> "Incoming call";
            case Payloads.ACTIVE -> String.format("%02d:%02d", secs / 60, secs % 60);
            default -> "Call ended";
        };
        g.centeredText(font, label, W / 2, 76, textColor());
        if (ClientCall.state == Payloads.INCOMING) {
            button(g, 12, 160, 50, "Accept", GREEN, () -> ClientCall.send(Payloads.ACCEPT, ClientCall.peer));
            button(g, 68, 160, 50, "Decline", RED, () -> ClientCall.send(Payloads.DECLINE, ClientCall.peer));
        } else if (ClientCall.state != Payloads.ENDED) {
            if (ClientCall.state == Payloads.ACTIVE) {
                g.centeredText(font, fit(VoiceAudio.problem, 116), W / 2, 100, RED);
                button(g, 25, 135, 80, VoiceAudio.muted ? "Unmute mic" : "Mute mic", GREY,
                        () -> VoiceAudio.muted = !VoiceAudio.muted);
            }
            button(g, 25, 160, 80, "End call", RED, () -> ClientCall.send(Payloads.HANGUP, ClientCall.peer));
        }
    }
}
