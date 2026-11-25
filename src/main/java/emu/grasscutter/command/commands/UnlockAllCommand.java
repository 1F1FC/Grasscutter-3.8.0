package emu.grasscutter.command.commands;

import static emu.grasscutter.utils.lang.Language.translate;

import emu.grasscutter.command.Command;
import emu.grasscutter.command.CommandHandler;
import emu.grasscutter.data.GameData;
import emu.grasscutter.game.player.Player;
import emu.grasscutter.game.player.MapProgress;
import emu.grasscutter.game.player.PlayerProgressManager;
import emu.grasscutter.server.packet.send.PacketOpenStateChangeNotify;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Command(
        label = "unlockall",
        usage = {""},
        permission = "player.unlockall",
        permissionTargeted = "player.unlockall.others")
public final class UnlockAllCommand implements CommandHandler {

    @Override
    public void execute(Player sender, Player targetPlayer, List<String> args) {
        Map<Integer, Integer> unlocked = new HashMap<>();
        int changed = 0;

        for (var state : GameData.getOpenStateList()) {
            // Don't unlock blacklisted open states.
            if (PlayerProgressManager.BLACKLIST_OPEN_STATES.contains(state.getId())) {
                continue;
            }

            int value = targetPlayer.getOpenStates().getOrDefault(state.getId(), 0);
            if (value == 0) {
                targetPlayer.getOpenStates().put(state.getId(), 1);
                value = 1;
                changed++;
            }
            // Replaying the command must also repair clients that missed an earlier notification.
            unlocked.put(state.getId(), value);
        }

        if (changed > 0) {
            targetPlayer.save();
        }
        targetPlayer.sendPacket(new PacketOpenStateChangeNotify(unlocked));
        MapProgress.replay(targetPlayer);

        CommandHandler.sendMessage(
                sender, translate(sender, "commands.unlockall.success",
                        targetPlayer.getNickname(), changed, unlocked.size()));
    }
}
