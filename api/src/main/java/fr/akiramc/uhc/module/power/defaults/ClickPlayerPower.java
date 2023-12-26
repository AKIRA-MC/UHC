package fr.akiramc.uhc.module.power.defaults;

import org.bukkit.entity.Player;

public abstract class ClickPlayerPower extends ItemPower {
    private Player target;

    public ClickPlayerPower(int cooldown, int maxUses, String... metadata) {
        super(cooldown, maxUses, metadata);
    }

    /**
     * @return la distance maximale pour le click
     */
    public abstract int getDistance();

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

    public boolean sendNoTargetMessage() {
        return true;
    }
}
