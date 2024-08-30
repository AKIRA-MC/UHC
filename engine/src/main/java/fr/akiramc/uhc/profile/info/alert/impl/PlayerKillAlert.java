package fr.akiramc.uhc.profile.info.alert.impl;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.profile.info.EngineGameProfile;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.profile.info.alert.EngineAlert;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public class PlayerKillAlert extends EngineAlert {
    private final String message;

    public PlayerKillAlert(GameEngine gameEngine, EngineGameProfile killedProfile) {
        super(gameEngine, "Kill", new ItemStack(Material.DIAMOND_SWORD), gameEngine.getGameHandler().getDuration());
        this.message = "§8[§cS§8] (§4Kill§8) §4%s §8» §c" + killedProfile.getName();
    }

    @Override
    public String getMessage(GameProfile gameProfile) {
        return message.formatted(gameProfile.getName());
    }
}
