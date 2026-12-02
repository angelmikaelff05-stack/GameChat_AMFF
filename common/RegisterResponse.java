package common;

import java.io.Serializable;

public class RegisterResponse implements Serializable {
    private static final long serialVersionUID = 2L;

    private final boolean accept;
    private final String reason;


    public RegisterResponse(boolean accept, String reason) {
        this.accept = accept;
        this.reason = reason;
    }

    public boolean isAccept() {
        return accept;
    }

    public String getReason() {
        return reason;
    }
}
