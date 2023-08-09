package fr.rhodless.uhc;

import fr.rhodless.uhc.actionbar.ActionBarHandler;
import fr.rhodless.uhc.game.GameHandler;
import fr.rhodless.uhc.help.HelpHandler;
import fr.rhodless.uhc.item.ItemHandler;
import fr.rhodless.uhc.module.ModuleHandler;
import fr.rhodless.uhc.npc.AttackNPCHandler;
import fr.rhodless.uhc.profile.GameProfileHandler;
import fr.rhodless.uhc.saves.SavedConfigurationHandler;
import fr.rhodless.uhc.world.WorldHandler;
import org.bukkit.plugin.java.JavaPlugin;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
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
    }
}
