package fr.rhodless.uhc.module.power.defaults;

import org.bukkit.entity.Player;


/**
 * Ce pouvoir s'active lorsque le joueur touche un joueur avec l'item
 */
public abstract class PlayerDamagePower extends ItemPower {
    private Player target;

    public PlayerDamagePower(int cooldown, int maxUses, String... metadata) {
        super(cooldown, maxUses, metadata);
    }

    /**
     * Permet de récupérer le joueur ciblé
     *
     * @return le joueur ciblé
     */
    public Player getTarget() {
        return target;
    }

    /**
     * Permet de définir le joueur ciblé
     *
     * @param target le joueur ciblé
     */
    public void setTarget(Player target) {
        this.target = target;
    }
}
