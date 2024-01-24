package fr.akiramc.uhc;

import fr.akiramc.uhc.actionbar.ActionBarHandler;
import fr.akiramc.uhc.game.GameHandler;
import fr.akiramc.uhc.help.HelpHandler;
import fr.akiramc.uhc.item.ItemHandler;
import fr.akiramc.uhc.log.LogHandler;
import fr.akiramc.uhc.module.ModuleHandler;
import fr.akiramc.uhc.nametag.EffectNameTagHandler;
import fr.akiramc.uhc.npc.AttackNPCHandler;
import fr.akiramc.uhc.poll.PollHandler;
import fr.akiramc.uhc.profile.GameProfileHandler;
import fr.akiramc.uhc.saves.SavedConfigurationHandler;
import fr.akiramc.uhc.team.TeamHandler;
import fr.akiramc.uhc.world.WorldHandler;
import org.bukkit.plugin.java.JavaPlugin;

public class GameAPI {
    private static Implementation implementation;

    /**
     * Permet de définir l'implémentation de l'GameAPI.
     * Si l'implémentation est déjà définie, une exception sera lancée.
     *
     * @param implementation l'implémentation de l'API
     */
    public static void setImplementation(Implementation implementation) {
        GameAPI.implementation = implementation;
    }

    /**
     * Permet de récupérer le plugin bukkit de l'GameAPI.
     *
     * @return le plugin bukkit de l'API
     */
    public static JavaPlugin getPlugin() {
        return implementation.getPlugin();
    }

    /**
     * Permet de récupérer le gestionnaire de partie.
     *
     * @return le gestionnaire de partie
     */
    public static GameHandler getGameHandler() {
        return implementation.getGameHandler();
    }

    /**
     * Permet de récupérer le gestionnaire de joueurs.
     *
     * @return le gestionnaire de joueurs
     */
    public static GameProfileHandler getProfileHandler() {
        return implementation.getProfileHandler();
    }

    /**
     * Permet de récupérer le gestionnaire de monde.
     *
     * @return le gestionnaire de monde
     */
    public static WorldHandler getWorldHandler() {
        return implementation.getWorldHandler();
    }

    /**
     * Permet de récupérer le gestionnaire de modules.
     *
     * @return le gestionnaire de modules
     */
    public static ModuleHandler getModuleHandler() {
        return implementation.getModuleHandler();
    }

    /**
     * Permet de récupérer le gestionnaire de configuration.
     *
     * @return le gestionnaire de configuration
     */
    public static SavedConfigurationHandler getSavedConfigurationHandler() {
        return implementation.getSavedConfigurationHandler();
    }

    /**
     * Permet de récupérer le gestionnaire de l'actionbar.
     *
     * @return le gestionnaire d'actionbar
     */
    public static ActionBarHandler getActionBarHandler() {
        return implementation.getActionBarHandler();
    }

    /**
     * Permet de récupérer le gestionnaire d'item.
     *
     * @return le gestionnaire d'item
     */
    public static ItemHandler getItemHandler() {
        return implementation.getItemHandler();
    }

    /**
     * Retrieves the AttackNPCHandler manager.
     *
     * @return the AttackNPCHandler manager
     */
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

        SavedConfigurationHandler getSavedConfigurationHandler();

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
