package fr.akiramc.uhc.profile.info.death;

import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import javax.annotation.Nullable;
import java.util.function.Consumer;

public interface GameProfileDeathProcess {
    /**
     * @return le tueur du joueur
     */
    Player getKiller();

    Location getDeathLocation();

    /**
     * Permet de commencer le processus de mort.
     */
    void start();

    /**
     * Permet de respawn le joueur. Si la location est null, le joueur sera respawn dans un endroit aléatoire.
     *
     * @param toRespawn la location de respawn
     */
    void respawn(@Nullable Location toRespawn);

    /**
     * Permet de terminer le processus de mort. Le joueur sera donc définitivement mort.
     */
    void end();

    /**
     * Permet de récupérer combien de temps après la mort l'annonce de mort est envoyée
     *
     * @return combien de temps après la mort l'annonce de mort est envoyée
     */
    int getAnnounceAfter();

    /**
     * Permet de définir combien de temps après la mort l'annonce de mort est envoyée
     *
     * @param seconds combien de temps après la mort l'annonce de mort est envoyée
     */
    void setAnnounceAfter(int seconds);

    void setEndAction(Consumer<GameProfile> consumer);

    ItemStack[] getInventory();

    void setInventory(ItemStack[] inventory);

    ItemStack[] getArmor();

    void setArmor(ItemStack[] armor);

}
