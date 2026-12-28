package dev.minephone.calls;

import dev.minephone.networking.Payloads;
import dev.minephone.settings.PhoneSettings;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;
import javax.sound.sampled.TargetDataLine;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

/** Call audio: 8 kHz mono, sent as 8 bit mu-law in 100 ms chunks. */
public final class VoiceAudio {
    private static final AudioFormat FORMAT = new AudioFormat(8000f, 16, 1, true, false);
    private static final BlockingQueue<byte[]> incoming = new ArrayBlockingQueue<>(10);
    private static volatile Object session;
    public static volatile boolean muted;
    public static volatile String problem = "";

    public static void start() {
        stop();
        Object mine = new Object();
        session = mine;
        muted = false;
        problem = "";
        run("minephone-mic", () -> record(mine));
        run("minephone-speaker", () -> speak(mine));
    }

    public static void stop() {
        session = null;
        incoming.clear();
    }

    public static void play(byte[] data) {
        if (session != null) incoming.offer(data);
    }

    private static void run(String name, Runnable task) {
        Thread t = new Thread(task, name);
        t.setDaemon(true);
        t.start();
    }

    private static void record(Object mine) {
        try (TargetDataLine line = AudioSystem.getTargetDataLine(FORMAT)) {
            line.open(FORMAT);
            line.start();
            byte[] pcm = new byte[Payloads.VOICE_BYTES * 2];
            while (session == mine) {
                int read = line.read(pcm, 0, pcm.length);
                if (read < pcm.length || muted) continue;
                byte[] out = new byte[Payloads.VOICE_BYTES];
                for (int i = 0; i < out.length; i++) {
                    out[i] = encode((short) ((pcm[i * 2] & 0xFF) | (pcm[i * 2 + 1] << 8)));
                }
                Minecraft.getInstance().execute(() -> {
                    if (session == mine && ClientPlayNetworking.canSend(Payloads.VoiceUp.TYPE)) {
                        ClientPlayNetworking.send(new Payloads.VoiceUp(out));
                    }
                });
            }
        } catch (LineUnavailableException | IllegalArgumentException | SecurityException e) {
            problem = "No microphone";
        }
    }

    private static void speak(Object mine) {
        try (SourceDataLine line = AudioSystem.getSourceDataLine(FORMAT)) {
            line.open(FORMAT, 8000);
            line.start();
            while (session == mine) {
                byte[] data = incoming.poll(100, TimeUnit.MILLISECONDS);
                if (data == null) continue;
                float volume = PhoneSettings.data().volume / 100f;
                byte[] pcm = new byte[data.length * 2];
                for (int i = 0; i < data.length; i++) {
                    int s = Math.round(decode(data[i]) * volume);
                    pcm[i * 2] = (byte) s;
                    pcm[i * 2 + 1] = (byte) (s >> 8);
                }
                line.write(pcm, 0, pcm.length);
            }
        } catch (LineUnavailableException | IllegalArgumentException | SecurityException e) {
            problem = "No speaker";
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    static byte encode(short sample) {
        int sign = sample < 0 ? 0x80 : 0;
        int magnitude = Math.min(Math.abs((int) sample), 32635) + 132;
        int exponent = 31 - Integer.numberOfLeadingZeros(magnitude) - 7;
        int mantissa = (magnitude >> (exponent + 3)) & 0x0F;
        return (byte) ~(sign | (exponent << 4) | mantissa);
    }

    static short decode(byte value) {
        int u = ~value & 0xFF;
        int magnitude = ((((u & 0x0F) << 3) + 132) << ((u >> 4) & 7)) - 132;
        return (short) ((u & 0x80) != 0 ? -magnitude : magnitude);
    }
}
