package fr.akiramc.uhc.overrider;

import fr.akiramc.bukkit.command.SubCommandOverrider;
import fr.akiramc.bukkit.command.annotations.MainCommand;
import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.log.LogProfile;
import fr.akiramc.uhc.module.power.Power;
import fr.akiramc.uhc.module.power.defaults.CommandPower;
import fr.akiramc.uhc.module.role.Role;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.log.impl.PowerGameProfileLog;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;

@RequiredArgsConstructor
public class GameSubCommandOverrider implements SubCommandOverrider {
    private final GameEngine gameEngine;

    @Override
    public boolean overrideSubCommand(Player player, MainCommand command, String commandName, String[] args) {
        GameProfile gameProfile = gameEngine.getProfileHandler().getProfile(player);
        if (gameProfile == null || gameProfile.getRole() == null) {
            return false;
        }

        Role role = gameProfile.getRole();
        for (Power power : role.getPowers()) {
            if (!(power instanceof CommandPower commandPower)) {
                continue;
            }

            if (commandPower.getArgument().equalsIgnoreCase(commandName)) {
                commandPower.setArgs(args);
                commandPower.usePower(player);

                LogProfile profile = gameEngine.getLogHandler().getLogProfile(player);
                profile.addLog(new PowerGameProfileLog(gameEngine.getGameHandler().getDuration(), commandPower));

                return true;
            }
        }

        return false;
    }
}
