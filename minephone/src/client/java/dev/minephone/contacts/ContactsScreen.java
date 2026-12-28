package dev.minephone.contacts;

import java.util.List;

public class ContactsScreen extends PeopleListScreen {
    public ContactsScreen() { super("Contacts"); }

    @Override
    List<ContactStore.Contact> people() { return ContactStore.all(); }
}
