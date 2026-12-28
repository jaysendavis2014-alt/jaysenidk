package dev.minephone.contacts;

import java.util.List;

public class PlayersScreen extends PeopleListScreen {
    public PlayersScreen() { super("Online"); }

    @Override
    List<ContactStore.Contact> people() { return ContactStore.online(); }
}
