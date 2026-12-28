package dev.minephone.screen;

/** Text box that scales with the phone (vanilla widgets would not). */
public final class TextField {
    public String value = "";
    public final String hint;
    public final int max;
    public boolean secret;

    public TextField(String hint, int max) {
        this.hint = hint;
        this.max = max;
    }

    public void insert(String text) {
        String clean = text.replaceAll("[\\p{Cntrl}§]", "");
        int room = max - value.length();
        value += clean.substring(0, Math.max(0, Math.min(room, clean.length())));
    }
}
