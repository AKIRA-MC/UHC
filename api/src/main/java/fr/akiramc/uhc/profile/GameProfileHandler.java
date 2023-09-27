package fr.akiramc.uhc.profile;

import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.UUID;

public interface GameProfileHandler {
    /**
     * Permet de récupérer la liste des profils.
     *
     * @return la liste des profils
     */
    Collection<? extends GameProfile> getProfiles();

    /**
     * Permet de récupérer le profil du joueur.
     * Si le joueur n'a pas de profil, il sera créé.
     *
     * @param player le joueur
     * @return le profil du joueur
     */
    GameProfile getProfile(Player player);

    /**
     * Permet de récupérer le profil du joueur.
     * Si le joueur n'a pas de profil, la méthode retournera null.
     *
     * @param uuid l'uuid du joueur
     * @return le profil du joueur
     */
    GameProfile getProfile(UUID uuid);

    GameProfile getProfile(String name);
}
