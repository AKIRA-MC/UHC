package fr.rhodless.uhc.overrider;

import fr.rhodless.bukkit.command.SubCommandOverrider;
import fr.rhodless.bukkit.command.annotations.MainCommand;
import fr.rhodless.uhc.GameEngine;
import fr.rhodless.uhc.module.power.Power;
import fr.rhodless.uhc.module.power.defaults.CommandPower;
import fr.rhodless.uhc.module.role.Role;
import fr.rhodless.uhc.profile.info.GameProfile;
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
                return true;
            }
        }

        return false;
    }
}
