package emu.grasscutter.command.commands;

import emu.grasscutter.command.Command;
import emu.grasscutter.command.CommandHandler;
import emu.grasscutter.game.player.Player;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

@Command(
        label = "time",
        usage = {"", "<hh:mm>"},
        permission = "player.time",
        permissionTargeted = "player.time.others")
public final class TimeCommand implements CommandHandler {
    private static final Pattern CLOCK_TIME = Pattern.compile("(?:[01]?[0-9]|2[0-3]):[0-5][0-9]");

    private static String format(int minutes) {
        return String.format(Locale.ROOT, "%02d:%02d", minutes / 60, minutes % 60);
    }

    @Override
    public void execute(Player sender, Player targetPlayer, List<String> args) {
        var world = targetPlayer == null ? null : targetPlayer.getWorld();
        if (world == null) {
            CommandHandler.sendTranslatedMessage(sender, "commands.time.no_world");
            return;
        }
        if (args.isEmpty()) {
            CommandHandler.sendTranslatedMessage(sender, "commands.time.status", format(world.getGameTime()));
            return;
        }
        if (args.size() != 1 || !CLOCK_TIME.matcher(args.get(0)).matches()) {
            CommandHandler.sendTranslatedMessage(sender, "commands.time.invalid");
            return;
        }
        var parts = args.get(0).split(":");
        int minutes = Integer.parseInt(parts[0]) * 60 + Integer.parseInt(parts[1]);
        world.setTimeOfDay(minutes);
        CommandHandler.sendTranslatedMessage(sender, "commands.time.success", format(minutes));
    }
}
