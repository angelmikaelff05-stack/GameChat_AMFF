package common;
public class GameConstants {
    public static final String DISCOVER = "DISCOVER";
    public static final String ROOM = "ROOM";

    public static final int MIN_PORT = 1;
    public static final int MAX_PORT = 65535;
    public static final int UDP_BUFFER_SIZE = 256;

    public static final int PV_START = 50;
    public static final int COINS_START = 25;
    public static final int PV_MAX = 100;
    public static final int DAMAGE = 10;
    public static final int ATTACK_COST = 5;

    public static final int UDP_PORT = 5000;
    public static final String HOST = "localhost";
    public static final int UDP_TIMEOUT_MS = 1000;
    public static final int UDP_MAX_ATTEMPTS = 3;

    public static final String SERVER_TEXT = "[SERVIDOR]";

    public static final String COMMAND_PREFIX = "/";
    public static final String EXIT_COMMAND = "/salir";
    public static final String SUMMARY_COMMAND = "/resumen";
    public static final String HELP_COMMAND = "/ayuda";
    public static final String ATTACK_COMMAND = "/atacar";
    public static final String MINE_COMMAND = "/mio";
    public static final String GIVE_COMMAND = "/dar";

}
