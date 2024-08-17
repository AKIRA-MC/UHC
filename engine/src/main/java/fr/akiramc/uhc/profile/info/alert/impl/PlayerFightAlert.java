package fr.akiramc.uhc.profile.info.alert.impl;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.profile.info.EngineGameProfile;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.profile.info.alert.EngineAlert;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.Map;

public class PlayerFightAlert extends EngineAlert {
    private final String message;

    public PlayerFightAlert(GameEngine gameEngine, EngineGameProfile targetProfile) {
        super(gameEngine, "Combat", new ItemStack(Material.IRON_SWORD), gameEngine.getGameHandler().getDuration());
        this.message = "§4⚠ §4%s §cvient de commencer un combat contre §4" + targetProfile.getName() + "§c. §4[Combat]";

        this.variables.put("Cible", targetProfile.getName());
    }

    @Override
    public String getMessage(GameProfile gameProfile) {
        return message.formatted(gameProfile.getName());
    }
}
