package net.flopzey.bot.commands;

import net.dv8tion.jda.api.interactions.IntegrationType;
import net.dv8tion.jda.api.interactions.InteractionContextType;
import net.dv8tion.jda.api.interactions.commands.build.SlashCommandData;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static net.flopzey.bot.commands.Command.Category.*;
import static org.junit.jupiter.api.Assertions.*;

class CommandAccessTest {

    @Test
    void registeredCommandsStayGuildOnly() {
        new CommandRegistry();
        assertTrue(CommandRegistry.getCommandMap().keySet()
                .containsAll(Set.of("clear", "activity", "onlinestatus", "shutdown", "debug", "help")));
        for (BaseCommand command : CommandRegistry.getCommandMap().values()) {
            SlashCommandData data = command.initCommand();
            assertEquals(Set.of(InteractionContextType.GUILD), data.getContexts(), data.getName());
            assertEquals(Set.of(IntegrationType.GUILD_INSTALL), data.getIntegrationTypes(), data.getName());
        }
    }

    @Test
    void publicCommandsRequireGuildMember() {
        assertTrue(CommandAccess.allows(GENERAL, "member", false, null));
        assertTrue(CommandAccess.allows(FUN, "member", false, null));
        assertFalse(CommandAccess.allows(GENERAL, null, false, null));
        assertFalse(CommandAccess.allows(HIDDEN, null, false, "operator"));
    }

    @Test
    void moderationRequiresGuildAdministrator() {
        assertTrue(CommandAccess.allows(MODERATION, "member", true, null));
        assertFalse(CommandAccess.allows(MODERATION, "member", false, null));
    }

    @Test
    void botWideCommandsRequireAdministratorAndConfiguredOperator() {
        for (Command.Category category : new Command.Category[]{ADMIN, HIDDEN}) {
            assertTrue(CommandAccess.allows(category, "operator", true, "operator"));
            assertFalse(CommandAccess.allows(category, "member", true, "operator"));
            assertFalse(CommandAccess.allows(category, "operator", false, "operator"));
            assertFalse(CommandAccess.allows(category, "operator", true, null));
            assertFalse(CommandAccess.allows(category, "operator", true, " "));
        }
    }
}
