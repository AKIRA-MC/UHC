package fr.rhodless.uhc.profile;

import fr.rhodless.uhc.profile.info.GameProfile;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.UUID;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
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
}
