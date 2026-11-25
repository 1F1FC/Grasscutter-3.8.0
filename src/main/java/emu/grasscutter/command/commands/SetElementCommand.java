package emu.grasscutter.command.commands;

import emu.grasscutter.GameConstants;
import emu.grasscutter.command.Command;
import emu.grasscutter.command.CommandHandler;
import emu.grasscutter.data.GameData;
import emu.grasscutter.game.player.Player;
import emu.grasscutter.game.props.ElementType;
import emu.grasscutter.server.packet.send.PacketAbilityChangeNotify;
import emu.grasscutter.server.packet.send.PacketAvatarFightPropNotify;
import emu.grasscutter.server.packet.send.PacketAvatarSkillDepotChangeNotify;
import java.util.List;
import java.util.Locale;

@Command(
        label = "setelement",
        aliases = {"se"},
        usage = {"<wind|rock|electric|grass>"},
        permission = "player.setelement",
        permissionTargeted = "player.setelement.others")
public final class SetElementCommand implements CommandHandler {
    @Override
    public void execute(Player sender, Player targetPlayer, List<String> args) {
        if (args.size() != 1) {
            sendUsageMessage(sender);
            return;
        }
        ElementType element = switch (args.get(0).toLowerCase(Locale.ROOT)) {
            case "wind", "anemo" -> ElementType.Wind;
            case "rock", "geo" -> ElementType.Rock;
            case "electric", "electro" -> ElementType.Electric;
            case "grass", "dendro" -> ElementType.Grass;
            case "water", "hydro" -> ElementType.Water;
            case "fire", "pyro" -> ElementType.Fire;
            case "ice", "cryo" -> ElementType.Ice;
            default -> null;
        };
        if (element == null) {
            CommandHandler.sendTranslatedMessage(sender, "commands.setelement.invalid");
            return;
        }
        if (element == ElementType.Water || element == ElementType.Fire || element == ElementType.Ice) {
            CommandHandler.sendTranslatedMessage(sender, "commands.setelement.unavailable", element.name());
            return;
        }
        var entity = targetPlayer.getTeamManager().getCurrentAvatarEntity();
        if (entity == null || entity.getAvatar() == null) {
            CommandHandler.sendTranslatedMessage(sender, "commands.setelement.no_active");
            return;
        }
        var avatar = entity.getAvatar();
        if (avatar.getAvatarId() != GameConstants.MAIN_CHARACTER_MALE
                && avatar.getAvatarId() != GameConstants.MAIN_CHARACTER_FEMALE) {
            CommandHandler.sendTranslatedMessage(sender, "commands.setelement.traveler_only");
            return;
        }
        var avatarData = avatar.getAvatarData();
        var candidates = avatarData == null ? null : avatarData.getCandSkillDepotIds();
        int index = element.getDepotIndex();
        var depot = candidates == null || index >= candidates.size() ? null
                : GameData.getAvatarSkillDepotDataMap().get((int) candidates.get(index));
        if (depot == null || depot.getElementType() != element) {
            CommandHandler.sendTranslatedMessage(sender, "commands.setelement.unavailable", element.name());
            return;
        }
        boolean already = avatar.getSkillDepot() != null && avatar.getSkillDepot().getElementType() == element;
        if (already) {
            // Replay the current state when a previous notification was missed.
            targetPlayer.sendPacket(new PacketAvatarSkillDepotChangeNotify(avatar));
            targetPlayer.sendPacket(new PacketAvatarFightPropNotify(avatar));
            targetPlayer.sendPacket(new PacketAbilityChangeNotify(entity));
        } else if (avatar.changeElement(element)) {
            avatar.save();
            targetPlayer.save();
        } else {
            CommandHandler.sendTranslatedMessage(sender, "commands.setelement.unavailable", element.name());
            return;
        }
        CommandHandler.sendTranslatedMessage(sender, already ? "commands.setelement.resynced" : "commands.setelement.success",
                targetPlayer.getUid(), element.name(), avatar.getSkillDepotId());
    }
}
