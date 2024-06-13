package fr.akiramc.uhc.events.game.list.player.list;

import fr.akiramc.uhc.events.game.list.player.GamePlayerEvent;
import fr.akiramc.uhc.profile.info.GameProfile;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.potion.PotionEffect;

public class GamePotionEffectOnTargetEvent extends GamePlayerEvent {
    public static final HandlerList HANDLERS = new HandlerList();

    private final Player target;
    private final PotionEffect potionEffect;

    private boolean cancelled;

    public GamePotionEffectOnTargetEvent(Player player, GameProfile gameProfile, Player target, PotionEffect potionEffect) {
        super(player, gameProfile);
        this.target = target;
        this.potionEffect = potionEffect;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    public static void callEvent(Player player, GameProfile gameProfile, Player target, PotionEffect potionEffect) {
        GamePotionEffectOnTargetEvent event = new GamePotionEffectOnTargetEvent(player, gameProfile, target, potionEffect);
        Bukkit.getPluginManager().callEvent(event);
    }

    public Player getTarget() {
        return target;
    }

    public PotionEffect getPotionEffect() {
        return potionEffect;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }
}
