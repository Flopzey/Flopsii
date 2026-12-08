package net.flopzey.bot.commands.categories.moderation;

import net.dv8tion.jda.api.interactions.IntegrationType;
import net.dv8tion.jda.api.interactions.InteractionContextType;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.interactions.commands.DefaultMemberPermissions;
import net.dv8tion.jda.api.interactions.commands.OptionMapping;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.Commands;
import net.dv8tion.jda.api.interactions.commands.build.SlashCommandData;
import net.flopzey.bot.commands.BaseCommand;
import net.flopzey.bot.commands.Command;
import net.flopzey.bot.utils.MessageUtils;

@Command(
        alias = "clear",
        description = "Delete messages in the current text channel.",
        parameter = "value",
        parameterDescriptions = "Number of messages to delete",
        category = Command.Category.MODERATION
)
public class ClearCommand extends BaseCommand {

    @Override
    public SlashCommandData initCommand() {

        logger.debug("Initialize command " + getInfo().alias());
        return Commands.slash(getInfo().alias(),getInfo().description())
                .setContexts(InteractionContextType.GUILD)
                .setIntegrationTypes(IntegrationType.GUILD_INSTALL)
                .setDefaultPermissions(DefaultMemberPermissions.enabledFor(Permission.ADMINISTRATOR))
                .addOption(OptionType.INTEGER, getInfo().parameter(), getInfo().parameterDescriptions(),true);
    }

    @Override
    public void execute(String[] args, MessageReceivedEvent event) {}

    @Override
    public void execute(SlashCommandInteractionEvent event) {

        logger.info("Command called " + getInfo().alias());

        OptionMapping option = event.getOption(getInfo().parameter());
        long count = option == null ? 0 : option.getAsLong();

        if (count < 2 || count > 99) {
            event.replyEmbeds(MessageUtils.getWarnMessage("The value must be between 2 and 99!"))
                    .setEphemeral(true).queue();
            return;
        }

        if (!(event.getChannel() instanceof TextChannel)) {
            event.replyEmbeds(MessageUtils.getWarnMessage("This command requires a server text channel."))
                    .setEphemeral(true).queue();
            return;
        }

        TextChannel channel = event.getChannel().asTextChannel();
        if (!channel.getGuild().getSelfMember().hasPermission(channel, Permission.MESSAGE_HISTORY, Permission.MESSAGE_MANAGE)) {
            event.replyEmbeds(MessageUtils.getWarnMessage("The bot needs permission to read and manage messages in this channel."))
                    .setEphemeral(true).queue();
            return;
        }

        event.deferReply(true).queue(hook ->
            channel.getHistory().retrievePast((int) count).queue(messages -> {
                if (messages.size() < 2) {
                    hook.editOriginalEmbeds(MessageUtils.getWarnMessage("Fewer than two messages are available.")).queue();
                    return;
                }
                channel.deleteMessages(messages).queue(
                        unused -> hook.editOriginalEmbeds(MessageUtils.getSuccessMessage("Deleted messages: " + messages.size())).queue(),
                        error -> hook.editOriginalEmbeds(MessageUtils.getWarnMessage("Messages could not be deleted.")).queue()
                );
            }, error -> hook.editOriginalEmbeds(MessageUtils.getWarnMessage("Message history could not be read.")).queue())
        );
    }

}
