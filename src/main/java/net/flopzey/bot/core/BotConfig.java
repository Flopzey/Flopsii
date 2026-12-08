package net.flopzey.bot.core;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public class BotConfig {

    private static final String SECTION_SETUP = "Setup";
    private static final String SECTION_BOT_CONFIG = "BotConfig";

    private static final Map<String, String> setup;
    private static final Map<String, String> botConfig;
    private static final String mode;

    static {

        try (BufferedReader reader = Files.newBufferedReader(Path.of("config.ini"))) {
            Map<String, Map<String, String>> ini = LocalIni.read(reader);
            setup = ini.get(SECTION_SETUP);
            botConfig = ini.get(SECTION_BOT_CONFIG);

            if (setup == null || botConfig == null) {
                throw new IllegalStateException("config.ini must contain [Setup] and [BotConfig].");
            }
            String productionMode = setup.get("ProductionMode");
            if (!"true".equalsIgnoreCase(productionMode) && !"false".equalsIgnoreCase(productionMode)) {
                throw new IllegalStateException("Set ProductionMode to true or false in config.ini.");
            }
            mode = Boolean.parseBoolean(productionMode) ? "_Prod" : "_Dev";
        } catch (IOException ex) {
            throw new IllegalStateException("Cannot read config.ini. Copy config.example.ini to config.ini and configure it.");
        }

    }

    protected static String getBotToken() {
        String variable = "_Prod".equals(mode) ? "FLOPSII_TOKEN_PROD" : "FLOPSII_TOKEN_DEV";
        String token = System.getenv(variable);
        if (token == null || token.isBlank()) {
            token = botConfig.get("Token" + mode);
        }
        if (token == null || token.isBlank()) {
            throw new IllegalStateException("Missing Discord bot token. Set " + variable + " or configure it locally.");
        }
        return token.trim();
    }

    public static String getVersion() { return setup.get("Version"); }

    @Deprecated
    public static String getCommandPrefix() {
        return botConfig.get("Command_Prefix");
    }

    public static String getBotName() {
        return botConfig.get("Bot_Name");
    }

    public static String getInviteLink() {
        return botConfig.get("Invite_Link");
    }

    public static String getDevID() {
        return botConfig.get("Dev_ID");
    }

    public static Boolean isProductionMode() { return Boolean.parseBoolean(setup.get("ProductionMode")); }

}
