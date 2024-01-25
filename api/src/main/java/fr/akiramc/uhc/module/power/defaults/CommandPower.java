package fr.akiramc.uhc.module.power.defaults;

import fr.akiramc.uhc.module.power.Power;
import org.bukkit.entity.Player;

public abstract class CommandPower extends Power {
    private String[] args;

    public CommandPower(int cooldown, int maxUses, String... metadata) {
        super(cooldown, maxUses, metadata);
    }

    @Override
    public boolean onEnable(Player player) {
        return this.onEnable(player, args);
    }

    public abstract boolean onEnable(Player player, String[] args);

    public abstract String getArgument();

    public void setArgs(String[] args) {
        this.args = args;
    }
}
