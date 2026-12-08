package net.flopzey.bot.core;

import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class LocalIniTest {

    @Test
    void shippedTemplateDefaultsToDevelopmentWithoutTokens() throws Exception {
        try (BufferedReader reader = Files.newBufferedReader(Path.of("config.example.ini"))) {
            var values = LocalIni.read(reader);
            assertEquals("false", values.get("Setup").get("ProductionMode"));
            assertEquals("", values.get("BotConfig").get("Token_Dev"));
            assertEquals("", values.get("BotConfig").get("Token_Prod"));
        }
    }

    @Test
    void preservesLiteralConfigValues() throws Exception {
        try (BufferedReader reader = new BufferedReader(new StringReader(
                "\uFEFF[BotConfig]\n# comment\nInvite_Link = https://example.invalid/?x=y#z\n"))) {
            assertEquals("https://example.invalid/?x=y#z", LocalIni.read(reader).get("BotConfig").get("Invite_Link"));
        }
    }

    @Test
    void rejectsDuplicateEntriesWithoutEchoingTheValue() {
        try (BufferedReader reader = new BufferedReader(new StringReader(
                "[BotConfig]\nSomeKey = first\nSomeKey = second\n"))) {
            var error = assertThrows(IllegalArgumentException.class, () -> LocalIni.read(reader));
            assertEquals("Invalid entry in config.ini at line 3.", error.getMessage());
        } catch (java.io.IOException unexpected) {
            fail(unexpected);
        }
    }
}
