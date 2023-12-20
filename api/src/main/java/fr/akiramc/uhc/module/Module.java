package fr.akiramc.uhc.module;

import fr.akiramc.bukkit.scoreboard.sidebar.SidebarAddon;
import fr.akiramc.shared.server.bukkit.impl.uhc.UHCGameMode;
import fr.akiramc.uhc.module.camp.Camp;
import fr.akiramc.uhc.module.role.QuickRoleInfo;
import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class Module {
    private final String name;
    private final String documentURL;
    private final String version;

    /**
     * @param name        le nom du module
     * @param documentURL l'URL du document du module
     * @param version     la version du module
     */
    public Module(String name, String documentURL, String version) {
        this.name = name;
        this.documentURL = documentURL;
        this.version = version;
    }

    public abstract UHCGameMode getGameMode();

    public abstract String getDisplayName();

    /**
     * Permet de savoir si les rôles sont activés
     *
     * @return si les rôles sont activés
     */
    public abstract boolean hasRoles();

    /**
     * Permet de récupérer la couleur principale du module
     *
     * @return la couleur principale du module
     */
    public abstract ChatColor getMainColor();

    /**
     * Permet de récupérer le préfixe des commandes du module
     * Par exemple, si vous faites un Loup-Garou, le préfixe sera "lg", et les commandes seront "lg me", "lg roles", etc...
     *
     * @return le préfixe des commandes du module
     */
    public abstract String getCommandPrefix();

    /**
     * Permet de récupérer les développeurs du module
     *
     * @return les développeurs du module
     */
    public abstract String[] getDevelopers();

    /**
     * Permet de récupérer les game designers du module
     *
     * @return les game designers du module
     */
    public abstract String[] getGameDesigners();

    /**
     * Permet de récupérer les contributeurs du module
     *
     * @return les contributeurs du module
     */
    public abstract String[] getContributors();

    /**
     * Permet de récupérer le camp des héros.
     * Le camp des héros sera affiché en premier dans le menu de configuration des rôles.
     *
     * @return le camp des héros
     */
    public abstract Camp getHeroesCamp();

    /**
     * Permet de récupérer le camp des vilains.
     * Le camp des vilains sera affiché en deuxième dans le menu de configuration des rôles.
     *
     * @return le camp des vilains
     */
    public abstract Camp getVillainsCamp();

    public abstract Camp getSoloCamp();

    /**
     * Permet de récupérer le 3ème camp.
     * Le 3ème camp sera affiché en troisième dans le menu de configuration des rôles.
     * Si vous n'avez pas de 3ème camp, retournez null.
     *
     * @return le 3ème camp
     */
    public abstract Camp getOtherCamp();

    /**
     * Permet de récupérer la liste des camps.
     *
     * @return la liste des camps
     */
    public abstract List<Camp> getCamps();

    /**
     * Permet de récupérer la liste des rôles.
     *
     * @return la liste des rôles
     */
    public abstract List<QuickRoleInfo> getRoles();

    /**
     * Méthode appelée au démarrage de la partie
     */
    public void onStart() {
    }

    /**
     * Méthode appelée à la fin de la partie
     *
     * @param gameDuration la durée de la partie
     */
    public void onEnd(long gameDuration) {
    }

    /**
     * Méthode appelée lors d'un nouvel épisode
     *
     * @param episode l'épisode actuel
     */
    public void onEpisode(int episode) {
    }

    /**
     * Méthode appelée lors d'un nouveau jour
     */
    public void onDay() {
    }

    /**
     * Méthode appelée lors d'une nouvelle nuit
     */
    public void onNight() {
    }

    /**
     * Méthode appelée lors de l'annonce des rôles
     */
    public void onRoles() {
    }

    /**
     * Retourne si le module doit annoncer la mort des joueurs
     *
     * @return si le module doit annoncer la mort des joueurs
     */
    public boolean shouldAnnounceDeath() {
        return true;
    }

    /**
     * Retourne si le module doit attendre avant de tuer les joueurs.
     * Par exemple, si un joueur meurt, il ne sera pas tué tout de suite, mais après 10 secondes
     * si personne ne le sauve.
     * Si vous ne voulez pas que l'uhc attende, retournez false.
     *
     * @return si le module doit attendre avant de tuer les joueurs
     */
    public boolean shouldWaitBeforeGameDeath() {
        return true;
    }

    /**
     * Retourne si le module doit drop les items de mort
     *
     * @return si le module doit drop les items de mort
     */
    public boolean shouldDropDeathStuff() {
        return true;
    }

    /**
     * Permet de récupérer le nom du module
     *
     * @return le nom du module
     */
    public String getName() {
        return name;
    }

    /**
     * Permet de récupérer l'URL du document du module
     *
     * @return l'URL du document du module
     */
    public String getDocumentURL() {
        return documentURL;
    }

    /**
     * Permet de récupérer la version du module
     *
     * @return la version du module
     */
    public String getVersion() {
        return version;
    }

    public SidebarAddon getModuleAddon() {
        return null;
    }

    /**
     * Permet de récupérer le nombre de joueurs que l'uhc doit afficher (sur le scoreboard, le tab, etc)
     * Si vous ne voulez pas forcer le nombre de joueurs, retournez -1.
     * Par exemple, si vous désirez afficher le nombre de joueurs vivants + 1,
     * il faut retourner GameAPI.getGameHandler().getPlayers().size() + 1
     *
     * @param player le joueur qui demande le nombre de joueurs à forcer
     * @return le nombre de joueurs à forcer
     */
    public int overridePlayerCount(Player player) {
        return -1;
    }

    public Map<String, String> getAdditionalSpectatorInformation(GameProfile gameProfile) {
        return new HashMap<>();
    }

    public abstract String getColoredName();
}
