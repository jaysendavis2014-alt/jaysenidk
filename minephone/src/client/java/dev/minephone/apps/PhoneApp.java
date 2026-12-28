package dev.minephone.apps;

import dev.minephone.MinePhone;
import dev.minephone.ai.AiScreen;
import dev.minephone.contacts.ContactsScreen;
import dev.minephone.contacts.PlayersScreen;
import dev.minephone.games.FlappyScreen;
import dev.minephone.games.MemoryScreen;
import dev.minephone.games.MinesweeperScreen;
import dev.minephone.games.SnakeScreen;
import dev.minephone.games.TicTacToeScreen;
import dev.minephone.messages.ThreadsScreen;
import dev.minephone.screen.PhoneScreen;
import dev.minephone.settings.PhoneSettings;
import dev.minephone.settings.SettingsScreen;
import net.minecraft.resources.Identifier;

import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;

public enum PhoneApp {
    CALLS("Phone", true, "Call online players", PlayersScreen::new),
    MESSAGES("Texts", true, "Message players", ThreadsScreen::new),
    CONTACTS("People", true, "Your contacts", ContactsScreen::new),
    STORE("Store", true, "Get apps", AppStoreScreen::new),
    AI("AI", true, "Chatbot", AiScreen::new),
    SETTINGS("Setup", true, "Phone settings", SettingsScreen::new),
    SNAKE("Snake", false, "Eat and grow", SnakeScreen::new),
    TICTACTOE("TicTac", false, "Beat the bot", TicTacToeScreen::new),
    FLAPPY("Flappy", false, "Dodge the pipes", FlappyScreen::new),
    MINES("Mines", false, "Find the safe tiles", MinesweeperScreen::new),
    MEMORY("Memory", false, "Match the pairs", MemoryScreen::new);

    public final String label, about;
    public final boolean builtIn;
    public final Supplier<PhoneScreen> open;

    PhoneApp(String label, boolean builtIn, String about, Supplier<PhoneScreen> open) {
        this.label = label;
        this.builtIn = builtIn;
        this.about = about;
        this.open = open;
    }

    public Identifier icon() {
        return Identifier.fromNamespaceAndPath(MinePhone.ID, "textures/gui/" + name().toLowerCase(java.util.Locale.ROOT) + ".png");
    }

    public boolean isInstalled() { return builtIn || PhoneSettings.data().installed.contains(name()); }

    public static List<PhoneApp> installed() {
        return Arrays.stream(values()).filter(PhoneApp::isInstalled).toList();
    }
}
