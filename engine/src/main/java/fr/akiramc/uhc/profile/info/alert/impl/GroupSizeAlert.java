package fr.akiramc.uhc.profile.info.alert.impl;

import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.group.EngineGroup;
import fr.akiramc.uhc.profile.info.GameProfile;
import fr.akiramc.uhc.profile.info.alert.EngineAlert;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public class GroupSizeAlert extends EngineAlert {
    private final String message;

    public GroupSizeAlert(GameEngine gameEngine, EngineGroup group) {
        super(gameEngine, "Group", new ItemStack(Material.LEASH), gameEngine.getGameHandler().getDuration());
        this.message = "§4⚠ §4" + group.getPlayersList().size() + " §cjoueurs dans le groupe de §4%s§c. §4[Group]";

        this.variables.put("group", group.getPlayersList().size() + "");
    }

    @Override
    public String getMessage(GameProfile gameProfile) {
        return message.formatted(gameProfile.getName());
    }
}
