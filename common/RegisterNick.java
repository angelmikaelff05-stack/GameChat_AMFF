package common;

import java.io.Serializable;

public class RegisterNick implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String nick;

    public RegisterNick(String nick) {
        this.nick = nick;
    }

    public String getNick() {
        return nick;
    }
}

