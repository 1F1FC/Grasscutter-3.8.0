package emu.grasscutter.command.commands;

import emu.grasscutter.command.Command;
import emu.grasscutter.command.CommandHandler;
import emu.grasscutter.data.GameData;
import emu.grasscutter.game.player.Player;
import java.util.List;

@Command(
        label = "buff",
        usage = {"<buffId> [seconds]"},
        permission = "player.buff",
        permissionTargeted = "player.buff.others")
public final class BuffCommand implements CommandHandler {
    @Override
    public void execute(Player sender, Player targetPlayer, List<String> args) {
        if (targetPlayer == null || targetPlayer.getTeamManager().getCurrentAvatarEntity() == null) {
            CommandHandler.sendMessage(sender, "当前没有可添加 Buff 的出战角色。");
            return;
        }
        if (args.isEmpty() || args.size() > 2) {
            CommandHandler.sendMessage(sender, "用法：/buff <Buff ID> [持续秒数]，省略秒数时使用原始配置时长。");
            return;
        }
        int id;
        float duration = -1f;
        try {
            id = Integer.parseInt(args.get(0));
            if (args.size() == 2) {
                duration = Float.parseFloat(args.get(1));
                if (!Float.isFinite(duration) || duration <= 0f || duration > 86400f) {
                    throw new NumberFormatException();
                }
            }
        } catch (NumberFormatException exception) {
            CommandHandler.sendMessage(sender, "Buff ID 必须是整数；持续秒数必须大于 0 且不超过 86400。");
            return;
        }
        var data = GameData.getBuffDataMap().get(id);
        if (data == null) {
            CommandHandler.sendMessage(sender, "未找到 Buff ID：" + id + "。请使用 BuffExcelConfigData 中的 serverBuffId。");
            return;
        }
        var avatar = targetPlayer.getTeamManager().getCurrentAvatarEntity().getAvatar();
        if (!targetPlayer.getBuffManager().addAvatarBuff(id, duration, avatar)) {
            CommandHandler.sendMessage(sender, "添加 Buff 失败：该 Buff 没有有效的持续效果或对应能力资源。");
            return;
        }
        CommandHandler.sendMessage(sender, "已为当前角色添加 Buff " + id + "。");
    }
}
