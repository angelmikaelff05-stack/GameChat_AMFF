package common;

import java.io.Serializable;

public class CommandMessage implements Serializable {
    private static final long serialVersionUID = 5L;

    private final String command;
    public CommandMessage(String command) {this.command = command;}
    public String getCommand() {return command;}
}
