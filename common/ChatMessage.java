package common;

import java.io.Serializable;

public class ChatMessage implements Serializable {
    private static final long serialVersionUID = 4L;

    private final String player;
    private final String text;

    public ChatMessage(String player, String text) {
        this.player = player;
        this.text = text;
    }


    public String getPlayer() {
        return player;
    }

    public String getText() {
        return text;
    }
}
