package fr.akiramc.uhc.game.listener;

import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.player.Equipment;
import com.github.retrooper.packetevents.protocol.player.EquipmentSlot;
import com.github.retrooper.packetevents.protocol.player.GameMode;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityEquipment;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPlayerInfo;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.module.power.defaults.ItemPower;
import fr.akiramc.uhc.profile.info.GameProfile;
import io.github.retrooper.packetevents.util.SpigotConversionUtil;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

@RequiredArgsConstructor
public class FakeItemListener extends PacketListenerAbstract {
    public static final ItemStack FAKE_ITEM = new ItemStack(Material.NETHER_STAR);

    private final GameEngine gameEngine;

    @Override
    public void onPacketSend(PacketSendEvent event) {
        if (event.getPacketType() == PacketType.Play.Server.ENTITY_EQUIPMENT) {
            WrapperPlayServerEntityEquipment packet = new WrapperPlayServerEntityEquipment(event);

            Equipment equipment = packet.getEquipment().stream()
                    .filter(equipment2 -> equipment2.getSlot() == EquipmentSlot.MAIN_HAND)
                    .findFirst()
                    .orElse(null);
            if (equipment == null || equipment.getItem() == null) {
                return;
            }

            ItemStack itemStack = SpigotConversionUtil.toBukkitItemStack(equipment.getItem());
            if (itemStack.hasItemMeta() && itemStack.getItemMeta().hasDisplayName()) {
                Material material = itemStack.getType();
                switch (material) {
                    case DIAMOND_SWORD, IRON_SWORD, GOLD_SWORD, STONE_SWORD, WOOD_SWORD,
                         DIAMOND_AXE, IRON_AXE, GOLD_AXE, STONE_AXE, WOOD_AXE,
                         DIAMOND_PICKAXE, IRON_PICKAXE, GOLD_PICKAXE, STONE_PICKAXE, WOOD_PICKAXE,
                         BOW, FISHING_ROD -> {
                    }
                    default -> {
                        if (ItemPower.isPowerName(itemStack.getItemMeta().getDisplayName())) {
                            equipment.setItem(SpigotConversionUtil.fromBukkitItemStack(FAKE_ITEM));
                        }
                    }
                }
            }
        }

        if (event.getPacketType() == PacketType.Play.Server.PLAYER_INFO) {
            WrapperPlayServerPlayerInfo packet = new WrapperPlayServerPlayerInfo(event);
            Player player = (Player) event.getPlayer();
            if (player != null && packet.getAction() == WrapperPlayServerPlayerInfo.Action.UPDATE_GAME_MODE) {
                packet.getPlayerDataList().removeIf(playerData -> {
                    GameProfile profile = gameEngine.getProfileHandler().getProfile(playerData.getUserProfile().getUUID());
                    if (player.getUniqueId().equals(playerData.getUserProfile().getUUID()) || profile == null || !profile.isAlive()) {
                        return false;
                    }

                    return playerData.getGameMode() == GameMode.SPECTATOR;
                });

                if (packet.getPlayerDataList().isEmpty()) {
                    event.setCancelled(true);
                }
            }
        }
    }
}
