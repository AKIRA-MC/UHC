package fr.akiramc.uhc;

import fr.akiramc.uhc.actionbar.ActionBarHandler;
import fr.akiramc.uhc.configuration.ConfigurationHandler;
import fr.akiramc.uhc.game.GameHandler;
import fr.akiramc.uhc.help.HelpHandler;
import fr.akiramc.uhc.item.ItemHandler;
import fr.akiramc.uhc.log.LogHandler;
import fr.akiramc.uhc.module.ModuleHandler;
import fr.akiramc.uhc.nametag.EffectNameTagHandler;
import fr.akiramc.uhc.npc.AttackNPCHandler;
import fr.akiramc.uhc.poll.PollHandler;
import fr.akiramc.uhc.profile.GameProfileHandler;
import fr.akiramc.uhc.world.WorldHandler;
import org.bukkit.plugin.java.JavaPlugin;

public class GameAPI {
    private static Implementation implementation;

    public static void setImplementation(Implementation implementation) {
        GameAPI.implementation = implementation;
    }

    public static JavaPlugin getPlugin() {
        return implementation.getPlugin();
    }

    public static GameHandler getGameHandler() {
        return implementation.getGameHandler();
    }

    public static GameProfileHandler getProfileHandler() {
        return implementation.getProfileHandler();
    }

    public static WorldHandler getWorldHandler() {
        return implementation.getWorldHandler();
    }

    public static ModuleHandler getModuleHandler() {
        return implementation.getModuleHandler();
    }

    public static ConfigurationHandler getConfigurationHandler() {
        return implementation.getConfigurationHandler();
    }

    public static ActionBarHandler getActionBarHandler() {
        return implementation.getActionBarHandler();
    }

    public static ItemHandler getItemHandler() {
        return implementation.getItemHandler();
    }

    public static AttackNPCHandler getAttackNPCHandler() {
        return implementation.getAttackNPCHandler();
    }

    public static HelpHandler getHelpHandler() {
        return implementation.getHelpHandler();
    }

    public static EffectNameTagHandler getEffectNameTagHandler() {
        return implementation.getEffectNameTagHandler();
    }

    public static LogHandler getLogHandler() {
        return implementation.getLogHandler();
    }

    public static PollHandler getPollHandler() {
        return implementation.getPollHandler();
    }

//    public static TeamHandler getTeamHandler() {
//        return implementation.getTeamHandler();
//    }

    public interface Implementation {
        JavaPlugin getPlugin();

        GameHandler getGameHandler();

        GameProfileHandler getProfileHandler();

        WorldHandler getWorldHandler();

        ModuleHandler getModuleHandler();

        ConfigurationHandler getConfigurationHandler();

        ActionBarHandler getActionBarHandler();

        AttackNPCHandler getAttackNPCHandler();

        ItemHandler getItemHandler();

        HelpHandler getHelpHandler();

        EffectNameTagHandler getEffectNameTagHandler();

        LogHandler getLogHandler();

        PollHandler getPollHandler();

//        TeamHandler getTeamHandler();
    }
}
