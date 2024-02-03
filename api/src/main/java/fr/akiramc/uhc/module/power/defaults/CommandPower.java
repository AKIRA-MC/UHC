package fr.akiramc.uhc.module.power.defaults;

import fr.akiramc.uhc.module.power.Power;
import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.entity.Player;

public abstract class CommandPower extends Power {
    private String[] args;

    public CommandPower(GameProfile gameProfile, int cooldown, int maxUses) {
        super(gameProfile, cooldown, maxUses);
    }

    @Override
    public final boolean onEnable(Player player) {
        return this.onEnable(player, args);
    }

    public abstract boolean onEnable(Player player, String[] args);

    public abstract String getArgument();

    public String[] getArgs() {
        return args;
    }

    public void setArgs(String[] args) {
        this.args = args;
    }
}
