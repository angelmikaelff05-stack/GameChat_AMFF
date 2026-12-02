package server;

import java.util.HashMap;
import java.util.Map;

public class PlayerRegistry{
    private final Map<String, ClientHandler> players = new HashMap<>();


    public synchronized String register(String nick, ClientHandler handler){
        nick = nick.trim().toLowerCase();
        if (nick.isEmpty()){
            return "El nickname está vacio...";
        }else if (nick.contains(" ")) {
            return "El nickname tiene espacios";
        }else if (players.containsKey(nick)){
            return "Ese nickname ya esta siendo usado";
        }else {
            players.put(nick.toLowerCase(), handler);
            return null;
        }
    }

    public synchronized void remove(String nick){
        players.remove(nick.toLowerCase().trim());

    }

}
