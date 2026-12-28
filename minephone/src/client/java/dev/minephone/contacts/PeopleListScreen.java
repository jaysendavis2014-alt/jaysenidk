package dev.minephone.contacts;

import dev.minephone.screen.PhoneScreen;
import dev.minephone.screen.TextField;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.List;

/** Searchable list of people. */
abstract class PeopleListScreen extends PhoneScreen {
    private final TextField search = new TextField("Search", 16);
    private int offset;

    PeopleListScreen(String title) { super(title); }

    abstract List<ContactStore.Contact> people();

    @Override
    protected void drawApp(GuiGraphicsExtractor g) {
        field(g, search, 10, 28, 110);
        List<ContactStore.Contact> list = people().stream()
                .filter(c -> c.name().toLowerCase().contains(search.value.toLowerCase())).toList();
        offset = Math.max(0, Math.min(offset, list.size() - 8));
        for (int i = offset; i < Math.min(list.size(), offset + 8); i++) {
            ContactStore.Contact c = list.get(i);
            int y = 50 + (i - offset) * 20;
            g.fill(10, y, 120, y + 18, 0x40808080);
            g.fill(14, y + 6, 20, y + 12, ContactStore.isOnline(c.id()) ? GREEN : GREY);
            text(g, fit(c.name(), 92), 24, y + 5, textColor());
            spot(10, y, 110, 18, () -> open(new ContactScreen(c)));
        }
        if (list.isEmpty()) g.centeredText(font, "Nobody here", W / 2, 80, textColor());
    }

    @Override
    protected void scroll(int amount) { offset += amount; }
}
