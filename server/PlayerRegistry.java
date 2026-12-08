package server;

import common.GameConstants;
import common.ServerMessage;

import java.io.IOException;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class PlayerRegistry{
    private final Map<String, Player> players = new HashMap<>();

    public synchronized String register(String nick, ClientHandler handler){
        String nickMin = nick.toLowerCase().trim();
        String showNick = nick.trim();
        if (nickMin.isEmpty()){
            return "El nickname está vacio...";
        }else if (nickMin.contains(" ")) {
            return "El nickname tiene espacios";
        }else if (players.containsKey(nickMin)){
            return "Ese nickname ya esta siendo usado";
        }else {
            players.put(nickMin, new Player(showNick, handler));
            return null;
        }
    }

    public synchronized void broadcast(Object message, ClientHandler exclude){
        Collection<Player> listPlayerValue = players.values();
        for (Player p : listPlayerValue) {
            ClientHandler c = p.getHandler();
            if (c.equals(exclude)) {
                continue;
            }
            try {
                c.send(message);
            } catch (IOException e) {
                System.err.println("Error al mandar mensaje");
            }
        }
    }

    public synchronized void summaryCommand(){
        StringBuilder sb = new StringBuilder();
        sb.append(GameConstants.SERVER_TEXT)
                .append(" Estado de los jugadores");
        for (Player p : players.values()) {
            sb.append("\n")
                    .append(p.getNick())
                    .append(" - PV: ")
                    .append(p.getHitPoints())
                    .append(", Dinero: ")
                    .append(p.getCoins());

        }
        String resumen = sb.toString();
        ServerMessage message = new ServerMessage(resumen);
        broadcast(message, null);
    }

    public synchronized String attackCommand(String attackerNick, String targetNick){
        String target = targetNick.toLowerCase().trim();
        String attacker = attackerNick.toLowerCase().trim();

        Player pAttacker = players.get(attacker);
        if (pAttacker == null){
            return "El atacante ya no existe";
        }
        Player pTarget = players.get(target);
        if (pTarget == null){
            return "El objetivo no existe";
        }
        if (pAttacker.equals(pTarget)){
            return "No puedes atacarte a ti mismo";
        }
        if (pAttacker.getCoins() < GameConstants.ATTACK_COST){
            return "No tienes dinero suficiente";
        }
        if (pTarget.getHitPoints() < GameConstants.DAMAGE){
            return "El objetivo no tiene PV";
        }
        pAttacker.payAttackCost();
        pTarget.subtractHitPoints();

        String message = GameConstants.SERVER_TEXT + " "
                + pAttacker.getNick() + " atacó a " + pTarget.getNick()
                + " (-" + GameConstants.DAMAGE + " PV).";
        broadcast(new ServerMessage(message), null);
        return null;
    }

    public synchronized String mineCommand(String nick){
        String nickMine = nick.trim().toLowerCase();
        Player nickMap = players.get(nickMine);
        if (nickMap == null){
            return null;
        }
        StringBuilder sb = new StringBuilder();
        sb.append(GameConstants.SERVER_TEXT)
                .append(" Tus datos")
                .append("\n")
                .append("Nombre: ").append(nickMap.getNick())
                .append("\n")
                .append("PV: ").append(nickMap.getHitPoints())
                .append("\n")
                .append("Dinero: ").append(nickMap.getCoins());
        String data = sb.toString();
        return data;
    }

    public synchronized String giveCommand(String transmitterNick, String receiverNick, int amount){
        String transmitter = transmitterNick.toLowerCase().trim();
        String receiver = receiverNick.toLowerCase().trim();

        Player pTransmitter = players.get(transmitter);
        Player pReceiver = players.get(receiver);
        if (pTransmitter == null){
            return "El donador no existe";
        }
        if (pReceiver == null){
            return "El objetivo no existe";
        }
        if (pTransmitter.equals(pReceiver)){
            return "No puedes donarte a ti mismo";
        }
        if (pTransmitter.getCoins() < amount){
            return "No puedes donar una cantidad que no tienes";
        }
        pTransmitter.giveDonationToPlayer(amount);
        pReceiver.receiveDonation(amount);

        String messageReceiver = GameConstants.SERVER_TEXT + " " + pTransmitter.getNick()
                + " te ha donado " + amount + " monedas";
        String messageTransmitter = GameConstants.SERVER_TEXT + " Has donado " + amount
                + " monedas a " + pReceiver.getNick();
        try {
            ServerMessage textReceiver = new ServerMessage(messageReceiver);
            pReceiver.getHandler().send(textReceiver);
        }catch (IOException e) {
            System.err.println("Error de la donación");
        }
        try {
            ServerMessage textTransmitter = new ServerMessage(messageTransmitter);
            pTransmitter.getHandler().send(textTransmitter);
        } catch (IOException e) {
            System.err.println("Error de la donación");;
        }
        return null;
    }
    public synchronized void remove(String nick){players.remove(nick.toLowerCase().trim());}

}
