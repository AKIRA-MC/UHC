package fr.akiramc.uhc.task;

import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.nms.Title;
import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.start.task.FinalStartTask;
import fr.akiramc.uhc.profile.info.GameProfile;
import net.minecraft.server.v1_8_R3.ChunkSection;
import net.minecraft.server.v1_8_R3.IBlockData;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

public class TeleportPlayersTask extends BukkitRunnable {
    private int done = 0;
    private final int initialSize = GameAPI.getGameHandler().getPlayers().size();
    private final List<UUID> remaining = new ArrayList<>(GameAPI.getGameHandler().getPlayers());

    public TeleportPlayersTask() {
        this.runTaskTimer(GameAPI.getPlugin(), 0, 2);

        Collections.shuffle(remaining);
    }

    @Override
    public void run() {
        if (this.remaining.isEmpty()) {
            GameAPI.getWorldHandler().removeLobby();

            new FinalStartTask();
            this.cancel();
            return;
        }

        this.done++;

        UUID uuid = this.remaining.remove(0);
        GameProfile profile = GameAPI.getProfileHandler().getProfile(uuid);

        if (profile == null || profile.getPlate() == null || profile.getPlayer() == null) {
            GameAPI.getGameHandler().getPlayers().remove(uuid);
            return;
        }
        Player player = profile.getPlayer();
        player.teleport(profile.getPlate().getCenter());

        Title.sendActionBar(CC.prefix("§fTéléportation de §a" + player.getName() + " §8(§a" + done + "§8/§a" + initialSize + "§8)"));
    }
}
