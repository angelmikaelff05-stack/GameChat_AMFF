package server;

import common.GameConstants;

public class Player {
    private final String nick;
    private final ClientHandler handler;
    private int hitPoints;
    private int coins;

    public Player(String nick, ClientHandler handler) {
        this.nick = nick;
        this.handler = handler;
        this.hitPoints = GameConstants.PV_START;
        this.coins = GameConstants.COINS_START;
    }

    public void subtractHitPoints(){
        hitPoints = Math.max(0, hitPoints - GameConstants.DAMAGE);
        hitPoints = Math.min(GameConstants.PV_MAX, hitPoints);
    }

    public void payAttackCost() {
        if (coins >= GameConstants.ATTACK_COST){
            coins -= GameConstants.ATTACK_COST;
        }

    }

    public void giveDonationToPlayer(int amount){
        if (coins >= amount){
            coins -= amount;
        }
    }

    public void receiveDonation(int amount){
        if (amount > 0){
            coins += amount;
        }
    }
    public String getNick() {
        return nick;
    }

    public ClientHandler getHandler() {
        return handler;
    }

    public int getHitPoints() {
        return hitPoints;
    }

    public int getCoins() {
        return coins;
    }
}
