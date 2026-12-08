package net.flopzey.bot.commands;

import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Member;
import net.flopzey.bot.core.BotConfig;

public final class CommandAccess {

    private CommandAccess() {}

    public static boolean allows(Command.Category category, Member member) {
        if (member == null) {
            return false;
        }
        if (category == Command.Category.FUN || category == Command.Category.GENERAL) {
            return true;
        }
        String operatorId = category == Command.Category.MODERATION ? null : BotConfig.getDevID();
        return allows(category, member.getId(), member.hasPermission(Permission.ADMINISTRATOR), operatorId);
    }

    static boolean allows(Command.Category category, String memberId, boolean administrator, String operatorId) {
        if (memberId == null || category == null) {
            return false;
        }
        switch (category) {
            case FUN:
            case GENERAL:
                return true;
            case MODERATION:
                return administrator;
            case ADMIN:
            case HIDDEN:
                return administrator && operatorId != null && !operatorId.isBlank()
                        && operatorId.equals(memberId);
            default:
                return false;
        }
    }
}
