package fr.akiramc.uhc.module.power.defaults;

import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.module.power.Power;
import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.Bukkit;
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

    public boolean onPreCommand(Player player) {
        return false;
    }

    public String[] getArgs() {
        return args;
    }

    public void setArgs(String[] args) {
        this.args = args;
    }

    protected Player validatePlayer(Player player, int index, boolean canBeSelf) {
        if (args.length <= index) {
            return null;
        }

        Player target = Bukkit.getPlayer(args[index]);
        GameProfile gameProfile = target == null ? null : GameAPI.getProfileHandler().getProfile(target);
        if (gameProfile == null) {
            player.sendMessage(CC.prefix("§cLe joueur §4" + args[index] + "§c n'est pas connecté.", CC.GAME_PREFIX));
            return null;
        }
        if (!gameProfile.isAlive()) {
            player.sendMessage(CC.prefix("§cLe joueur §4" + args[index] + "§c est mort.", CC.GAME_PREFIX));
            return null;

        }
        if (!canBeSelf && player.equals(target)) {
            player.sendMessage(CC.prefix("§cTu ne peux pas te cibler.", CC.GAME_PREFIX));
            return null;
        }
        return target;
    }
}
