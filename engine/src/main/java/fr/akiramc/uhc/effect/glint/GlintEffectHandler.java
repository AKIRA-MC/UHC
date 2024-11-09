package fr.akiramc.uhc.effect.glint;

import com.lunarclient.apollo.Apollo;
import com.lunarclient.apollo.player.ApolloPlayer;
import com.lunarclient.apollo.player.ApolloPlayerManager;
import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.event.ServerTickEvent;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.module.power.Power;
import fr.akiramc.uhc.module.power.RestrictionType;
import fr.akiramc.uhc.module.power.defaults.ItemPower;
import fr.akiramc.uhc.module.role.Role;
import fr.akiramc.uhc.profile.info.GameProfile;
import net.minecraft.server.v1_8_R3.NBTTagCompound;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftItemStack;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;

import java.util.Optional;

public class GlintEffectHandler implements Listener {
    private final GameEngine gameEngine;

    public GlintEffectHandler(GameEngine gameEngine) {
        this.gameEngine = gameEngine;

        gameEngine.getServer().getPluginManager().registerEvents(this, gameEngine);
    }

    @EventHandler
    public void onTick(ServerTickEvent event) {
        if (event.getTicks() % 20 == 0) {
            BukkitAPI.getExecutorService().execute(this::tick);
        }
    }

    private void tick() {
        ApolloPlayerManager playerManager = Apollo.getPlayerManager();
        for (Player player : Bukkit.getOnlinePlayers()) {
            GameProfile profile = gameEngine.getProfileHandler().getProfile(player);
            Optional<ApolloPlayer> apolloPlayerOptional = player == null ? Optional.empty() : playerManager.getPlayer(player.getUniqueId());

            if (apolloPlayerOptional.isEmpty() || profile.getRole() == null || !profile.isAlive()) {
                continue;
            }

            Role role = profile.getRole();
            for (Power power : role.getPowers()) {
                if (!(power instanceof ItemPower itemPower)) {
                    continue;
                }

                int slot = itemPower.first(player);
                if (slot == -1) {
                    continue;
                }

                ItemStack item = player.getInventory().getItem(slot);
                boolean valid = (itemPower.hasRestriction(RestrictionType.COOLDOWN) && itemPower.getCooldown().hasCooldown()) ||
                        itemPower.hasRestriction(RestrictionType.USES) && itemPower.getUses() >= itemPower.getMaxUses();
                if (valid && !itemPower.hasGlint()) {
                    itemPower.setGlint(true);
                    ItemStack newItem = addNBTTag(item);
                    player.getInventory().setItem(slot, newItem);
                } else if (!valid && itemPower.hasGlint()) {
                    itemPower.setGlint(false);
                    player.getInventory().setItem(slot, itemPower.getItemStack());
                }
            }
        }
    }

    public static ItemStack addNBTTag(ItemStack item) {
        net.minecraft.server.v1_8_R3.ItemStack nmsItem = CraftItemStack.asNMSCopy(item);
        NBTTagCompound tag = (nmsItem.hasTag()) ? nmsItem.getTag() : new NBTTagCompound();

        NBTTagCompound lunarTag = new NBTTagCompound();
        lunarTag.setString("glint", "#AA0000");
        tag.set("lunar", lunarTag);

        nmsItem.setTag(tag);
        return CraftItemStack.asBukkitCopy(nmsItem);
    }
}
