package dev.minephone.contacts;

import dev.minephone.calls.ClientCall;
import dev.minephone.messages.ChatScreen;
import dev.minephone.screen.PhoneScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class ContactScreen extends PhoneScreen {
    private final ContactStore.Contact contact;

    public ContactScreen(ContactStore.Contact contact) {
        super("Profile");
        this.contact = contact;
    }

    @Override
    protected void drawApp(GuiGraphicsExtractor g) {
        boolean online = ContactStore.isOnline(contact.id());
        g.centeredText(font, contact.name(), W / 2, 45, textColor());
        g.centeredText(font, online ? "Online" : "Offline", W / 2, 58, online ? GREEN : GREY);
        button(g, 15, 80, 100, "Call", online ? GREEN : GREY, () -> ClientCall.dial(contact.id()));
        button(g, 15, 102, 100, "Message", BLUE, () -> open(new ChatScreen(contact.id(), contact.name())));
        if (ContactStore.has(contact.id())) {
            button(g, 15, 124, 100, "Remove contact", RED, () -> ContactStore.remove(contact.id()));
        } else {
            button(g, 15, 124, 100, "Save contact", GREY, () -> ContactStore.add(contact));
        }
    }
}
