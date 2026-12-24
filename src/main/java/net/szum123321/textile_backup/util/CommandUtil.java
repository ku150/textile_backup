package net.szum123321.textile_backup.util;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.szum123321.textile_backup.config.ConfigHelper;
import net.szum123321.textile_backup.config.ConfigPOJO;

public class CommandUtil {
    private static final SimpleCommandExceptionType NO_PERMISSION =
            new SimpleCommandExceptionType(Component.literal("You don't have permission to use this command."));

    public static boolean canUseCommand(CommandSourceStack source, Object commandLevel) {

        if (commandLevel instanceof Boolean) return (Boolean) commandLevel;
        String commandLevelString = commandLevel.toString();
        return switch (commandLevelString)
        {
            case "true"  -> true;
            case "false" -> false;
            case "ops"   -> CommandPermissionLevels.LEVEL_GAMEMASTERS.check(source.permissions()); // typical for other cheaty commands
            case "0" -> CommandPermissionLevels.LEVEL_ALL.check(source.permissions());
            case "1" -> CommandPermissionLevels.LEVEL_MODERATORS.check(source.permissions());
            case "2" -> CommandPermissionLevels.LEVEL_GAMEMASTERS.check(source.permissions());
            case "3" -> CommandPermissionLevels.LEVEL_ADMINS.check(source.permissions());
            case "4" -> CommandPermissionLevels.LEVEL_OWNERS.check(source.permissions());
            default -> false;
        };
    }

    public static boolean hasBackupPermission(CommandSourceStack source) {
        if (source.getEntity() == null) return true; // Console, command blocks, etc.

        ConfigPOJO cfg = ConfigHelper.INSTANCE.get();
        if (source.getServer().isSingleplayer() && cfg.alwaysSingleplayerAllowed) return true;

        String name = source.getEntity().getScoreboardName();
        return (cfg.playerWhitelist.contains(name) || canUseCommand(source, cfg.permissionLevel))
                && !cfg.playerBlacklist.contains(name);
    }

    public static Command<CommandSourceStack> requirePermission(Command<CommandSourceStack> command) {
        return ctx -> {
            if (!hasBackupPermission(ctx.getSource())) {
                throw NO_PERMISSION.create();
            }
            return command.run(ctx);
        };
    }

}