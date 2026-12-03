package common;

import java.io.Serializable;

public class ServerMessage implements Serializable {
    private static final long serialVersionUID = 3L;
    private final String text;

    public ServerMessage(String text) {
        this.text = text;
    }

    public String getText() {return text;}
}
