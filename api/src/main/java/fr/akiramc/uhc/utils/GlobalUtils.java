package fr.akiramc.uhc.utils;

import com.google.common.base.Strings;
import fr.akiramc.bukkit.util.particle.ParticleEffect;
import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.module.camp.Camp;
import fr.akiramc.uhc.module.role.QuickRoleInfo;
import fr.akiramc.uhc.module.role.Role;
import fr.akiramc.uhc.profile.info.GameProfile;
import net.minecraft.server.v1_8_R3.*;
import org.apache.commons.lang.ArrayUtils;
import org.bukkit.Material;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.util.Vector;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public class GlobalUtils {
    private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#.##");

    public static DecimalFormat getDecimalFormat() {
        return DECIMAL_FORMAT;
    }

    public static void spawnParticle(final Location loc, final EnumParticle particle) {
        for (final Player online : Bukkit.getOnlinePlayers()) {
            spawnParticle(online, loc, particle);
        }
    }

    public static String getBeautyHealth(final Player player) {
        return getDecimalFormat().format(player.getHealth() + ((CraftPlayer) player).getHandle().getAbsorptionHearts());
    }

    public static void spawnParticle(final Location loc, final EnumParticle particle, final float xOffset, final float yOffset,
                                     final float zOffset, final float speed, final int count) {
        for (final Player online : Bukkit.getOnlinePlayers()) {
            spawnParticle(online, loc, particle, xOffset, yOffset, zOffset, speed, count);
        }
    }

    public static void spawnColoredParticle(final Location loc, final EnumParticle particle, final float red, final float green,
                                            final float blue) {
        for (final Player online : Bukkit.getOnlinePlayers()) {
            spawnColoredParticle(online, loc, particle, red, green, blue);
        }
    }

    public static void spawnParticle(final Player player, final Location loc, final EnumParticle particle) {
        spawnParticle(player, loc, particle, 0.0f, 0.0f, 0.0f, 0.0f, 1);
    }

    public static void spawnParticle(final Player player, final Location loc, final EnumParticle particle, final float xOffset,
                                     final float yOffset, final float zOffset, final float speed, final int count) {
        final PacketPlayOutWorldParticles packet = new PacketPlayOutWorldParticles(particle, true, (float) loc.getX(), (
                float) loc.getY(), (float) loc.getZ(), xOffset, yOffset, zOffset, speed, count);
        ((CraftPlayer) player).getHandle().playerConnection.sendPacket(packet);
    }

    public static void spawnColoredParticle(final Player player, final Location loc, final EnumParticle particle, final float red,
                                            final float green, final float blue) {
        final PacketPlayOutWorldParticles packet = new PacketPlayOutWorldParticles(particle, true, (float) loc.getX(),
                (float) loc.getY(), (float) loc.getZ(), red, green, blue, 1.0f, 0);
        ((CraftPlayer) player).getHandle().playerConnection.sendPacket(packet);
    }

    public static void spawnParticle(final Location loc, final Effect particle) {
        loc.getWorld().playEffect(loc, particle, 1);
    }

    public static void spawnFakeLightning(final Player player, final Location loc) {
        spawnFakeLightning(player, loc, false);
    }

    public static void spawnFakeLightning(final Player player, final Location loc, final boolean isEffect) {
        EntityPlayer nmsPlayer = ((CraftPlayer) player).getHandle();
        EntityLightning lightning = new EntityLightning(nmsPlayer.getWorld(), loc.getX(), loc.getY(), loc.getZ(), isEffect, false);
        nmsPlayer.playerConnection.sendPacket(new PacketPlayOutSpawnEntityWeather(lightning));
        player.playSound(player.getLocation(), Sound.AMBIENCE_THUNDER, 1.0f, 1.0f);
    }

    public static double getDistanceBetweenTwoLocations(final Location one, final Location two) {
        double minX = Math.min(one.getX(), two.getX());
        double maxX = Math.max(one.getX(), two.getX());
        double minZ = Math.min(one.getZ(), two.getZ());
        double maxZ = Math.max(one.getZ(), two.getZ());
        double xDiff = maxX - minX;
        double zDiff = maxZ - minZ;
        return Math.sqrt(xDiff * xDiff + zDiff * zDiff);
    }

    public static void createBeautyExplosion(final Location loc, final int power) {
        createBeautyExplosion(loc, power, false);
    }

    public static void createBeautyExplosion(final Location loc, final int power, final boolean fire) {
        List<Location> blocks = generateSphere(loc, power, false);
        for (final Location blockLoc : blocks) {
            final Block block = blockLoc.getBlock();
            if (block.getType() != Material.AIR && block.getType() != Material.BEDROCK) {
                blockLoc.getBlock().setType(Material.AIR);
            }
        }
    }

    public static List<Player> getNearbyPlayers(final Location loc, final double radius, Player... exclude) {
        List<Player> toExclude = new ArrayList<>(Arrays.asList(exclude));
        List<Player> list = new ArrayList<>();
        for (Entity entity : loc.getWorld().getNearbyEntities(loc, radius, radius, radius)) {
            if (entity instanceof Player player) {

                if (GameAPI.getGameHandler().getPlayers().contains(player.getUniqueId()) && !toExclude.contains(player)
                        && player.getGameMode() == GameMode.SURVIVAL) {
                    list.add(player);
                }
            }
        }
        return list;
    }

    public static List<Player> getNearbyPlayersUUID(final Location loc, final double radius, UUID... exclude) {
        List<UUID> toExclude = new ArrayList<>(Arrays.asList(exclude));
        List<Player> list = new ArrayList<>();
        for (Entity entity : loc.getWorld().getNearbyEntities(loc, radius, radius, radius)) {
            if (entity instanceof Player player) {

                if (GameAPI.getGameHandler().getPlayers().contains(player.getUniqueId()) && !toExclude.contains(player.getUniqueId())
                        && player.getGameMode() == GameMode.SURVIVAL) {
                    list.add(player);
                }
            }
        }
        return list;
    }

    public static List<Player> getNearbyPlayersUUID(final Player p, final double radius, UUID... exclude) {
        List<UUID> toExclude = new ArrayList<>(Arrays.asList(exclude));
        List<Player> list = new ArrayList<>();
        for (Entity entity : p.getNearbyEntities(radius, radius, radius)) {
            if (entity instanceof Player) {
                Player player = (Player) entity;

                if (GameAPI.getGameHandler().getPlayers().contains(player.getUniqueId()) && !toExclude.contains(player.getUniqueId())
                        && player.getGameMode() == GameMode.SURVIVAL) {
                    list.add(player);
                }
            }
        }
        return list;
    }

    public static List<Player> getNearbyPlayers(final Player playerToLook, final double radius, Player... exclude) {
        List<Player> toExclude = new ArrayList<>(Arrays.asList(exclude));
        List<Player> list = new ArrayList<>();
        for (Entity entity : playerToLook.getNearbyEntities(radius, radius, radius)) {
            if (entity instanceof Player player) {

                if (GameAPI.getGameHandler().getPlayers().contains(player.getUniqueId()) && !toExclude.contains(player)
                        && player.getGameMode() == GameMode.SURVIVAL) {
                    list.add(player);
                }
            }
        }
        return list;
    }

    public static List<Location> generateSphere(final Location centerBlock, final int radius, final boolean hollow) {
        if (centerBlock == null)
            return new ArrayList<>();

        List<Location> circleBlocks = new ArrayList<>();
        int bx = centerBlock.getBlockX();
        int by = centerBlock.getBlockY();
        int bz = centerBlock.getBlockZ();
        for (int x = bx - radius; x <= bx + radius; ++x) {
            for (int y = by - radius; y <= by + radius; ++y) {
                for (int z = bz - radius; z <= bz + radius; ++z) {
                    final double distance = (bx - x) * (bx - x) + (bz - z) * (bz - z) + (by - y) * (by - y);
                    if (distance < radius * radius && (!hollow || distance >= (radius - 1) * (radius - 1))) {
                        final Location l = new Location(centerBlock.getWorld(), x, y, z);
                        circleBlocks.add(l);
                    }
                }
            }
        }
        return circleBlocks;
    }

    public static String getArrow(Location from, Location to) {
        if (from == null || to == null)
            return "?";
        if (!from.getWorld().getName().equals(to.getWorld().getName()))
            return "?";

        from.setY(0.0D);
        to.setY(0.0D);
        String[] arrows = {"⬆", "⬈", "➡", "⬊", "⬇", "⬋", "⬅", "⬉", "⬆"};
        Vector d = from.getDirection();
        Vector v = to.subtract(from).toVector().normalize();

        double a = Math.toDegrees(Math.atan2(d.getX(), d.getZ()));
        a -= Math.toDegrees(Math.atan2(v.getX(), v.getZ()));
        a = ((int) (a + 22.5D) % 360);
        if (a < 0.0D)
            a += 360.0D;

        return arrows[(int) a / 45];
    }

    public static String getProgressBar(int current, int max, int totalBars) {
        return getProgressBar(current, max, totalBars, '|', ChatColor.GREEN, ChatColor.GOLD, ChatColor.GRAY);
    }

    public static String getProgressBar(int current, int max, int totalBars, char symbol, ChatColor completedColor,
                                        ChatColor middleColor, ChatColor notCompletedColor) {
        float percent = (float) current / max;
        int progressBars = (int) (totalBars * percent);

        try {
            return Strings.repeat(completedColor.toString() + symbol, progressBars) + middleColor.toString() + symbol
                    + Strings.repeat(notCompletedColor.toString() + symbol, totalBars - progressBars);
        } catch (Exception ignored) {
        }

        return "";
    }

    public static String formatShortNumber(int number) {
        if (number < 1000) {
            return Integer.toString(number);
        } else if (number < 10000) {
            double num = number / 1000.0;
            String formatted = String.format("%.2f", num);
            if (formatted.endsWith(".00")) {
                return String.format("%.0fk", num);
            } else if (formatted.endsWith("0")) {
                return String.format("%.1fk", num);
            } else {
                return String.format("%.2fk", num);
            }
        } else {
            return String.format("%.0fk", number / 1000.0);
        }
    }

    public static void generateParticleSphere(Location centerBlock, float radius, boolean hollow, Color color) {
        if (centerBlock == null) {
            return;
        }

        float cx = centerBlock.getBlockX() + 0.5f; // Ajout de 0,5 au centre en X
        float cy = centerBlock.getBlockY() + 0.5f; // Ajout de 0,5 au centre en Y
        float cz = centerBlock.getBlockZ() + 0.5f; // Ajout de 0,5 au centre en Z

        for (float x = cx - radius; x <= cx + radius; x += 0.1) {
            for (float y = cy - radius; y <= cy + radius; y += 0.1) {
                for (float z = cz - radius; z <= cz + radius; z += 0.1) {
                    double distance = (cx - x) * (cx - x) + (cz - z) * (cz - z) + (cy - y) * (cy - y);

                    if (distance < radius * radius && (!hollow || distance >= (radius - 1) * (radius - 1))) {
                        Location l = new Location(centerBlock.getWorld(), x, y, z);

                        ParticleEffect.REDSTONE.display(new ParticleEffect.OrdinaryColor(color), l, 100);
                    }
                }
            }
        }
    }

    public static Player getLookingPlayer(Player player, int radius) {
        for (Player nearbyPlayer : getNearbyPlayers(player, radius)) {
            if (PlayerUtils.isLookingAt(player, nearbyPlayer)) {
                return nearbyPlayer;
            }
        }

        return null;
    }

    public static String formatLine(String line, int maxChar, int firstMaxChar, int margin) {
        StringBuilder formattedLine = new StringBuilder();
        String[] words = line.split(" ");
        int currentChar = 0;

        boolean firstLine = true;
        for (String word : words) {
            int length = word.replaceAll("§.", "").length();

            if (currentChar + length > (firstLine ? firstMaxChar : maxChar)) {
                firstLine = false;
                formattedLine.append("\n");
                formattedLine.append(Strings.repeat(" ", Math.max(0, margin)));
                currentChar = 0;
            }
            formattedLine.append(word).append(" ");
            currentChar += length + 1;
        }

        return formattedLine.toString();
    }

    public static List<String> formatLineList(String line, int maxChar, int firstMaxChar, int margin) {
        List<String> formattedLine = new ArrayList<>();
        String[] words = line.split(" ");
        int currentChar = 0;

        boolean firstLine = true;
        StringBuilder currentLine = new StringBuilder();
        for (String word : words) {
            int length = word.replaceAll("§.", "").length();

            if (currentChar + length > (firstLine ? firstMaxChar : maxChar)) {
                firstLine = false;
                formattedLine.add(currentLine.toString());
                currentLine = new StringBuilder();
                currentLine.append(Strings.repeat(" ", Math.max(0, margin)));
                currentChar = 0;
            }
            currentLine.append(word).append(" ");
            currentChar += length + 1;
        }

        formattedLine.add(currentLine.toString());

        return formattedLine;
    }

    public static String fromEnchant(org.bukkit.enchantments.Enchantment enchantment) {
        if (enchantment.equals(org.bukkit.enchantments.Enchantment.PROTECTION_ENVIRONMENTAL)) {
            return "Protection";
        } else if (enchantment.equals(org.bukkit.enchantments.Enchantment.PROTECTION_FIRE)) {
            return "Fire Protection";
        } else if (enchantment.equals(org.bukkit.enchantments.Enchantment.PROTECTION_FALL)) {
            return "Feather Falling";
        } else if (enchantment.equals(org.bukkit.enchantments.Enchantment.PROTECTION_EXPLOSIONS)) {
            return "Blast Protection";
        } else if (enchantment.equals(org.bukkit.enchantments.Enchantment.PROTECTION_PROJECTILE)) {
            return "Projectile Protection";
        } else if (enchantment.equals(org.bukkit.enchantments.Enchantment.OXYGEN)) {
            return "Respiration";
        } else if (enchantment.equals(org.bukkit.enchantments.Enchantment.WATER_WORKER)) {
            return "Aqua Infinity";
        } else if (enchantment.equals(org.bukkit.enchantments.Enchantment.THORNS)) {
            return "Thorns";
        } else if (enchantment.equals(org.bukkit.enchantments.Enchantment.DEPTH_STRIDER)) {
            return "Depth Strider";
        } else if (enchantment.equals(org.bukkit.enchantments.Enchantment.DAMAGE_ALL)) {
            return "Sharpness";
        } else if (enchantment.equals(org.bukkit.enchantments.Enchantment.DAMAGE_UNDEAD)) {
            return "Smite";
        } else if (enchantment.equals(org.bukkit.enchantments.Enchantment.DAMAGE_ARTHROPODS)) {
            return "Bane of Arthropods";
        } else if (enchantment.equals(org.bukkit.enchantments.Enchantment.KNOCKBACK)) {
            return "Knockback";
        } else if (enchantment.equals(org.bukkit.enchantments.Enchantment.FIRE_ASPECT)) {
            return "Fire Aspect";
        } else if (enchantment.equals(org.bukkit.enchantments.Enchantment.LOOT_BONUS_MOBS)) {
            return "Looting";
        } else if (enchantment.equals(org.bukkit.enchantments.Enchantment.DIG_SPEED)) {
            return "Efficiency";
        } else if (enchantment.equals(org.bukkit.enchantments.Enchantment.SILK_TOUCH)) {
            return "Silk Touch";
        } else if (enchantment.equals(org.bukkit.enchantments.Enchantment.DURABILITY)) {
            return "Unbreaking";
        } else if (enchantment.equals(org.bukkit.enchantments.Enchantment.LOOT_BONUS_BLOCKS)) {
            return "Fortune";
        } else if (enchantment.equals(org.bukkit.enchantments.Enchantment.ARROW_DAMAGE)) {
            return "Power";
        } else if (enchantment.equals(org.bukkit.enchantments.Enchantment.ARROW_KNOCKBACK)) {
            return "Punch";
        } else if (enchantment.equals(org.bukkit.enchantments.Enchantment.ARROW_FIRE)) {
            return "Flame";
        } else if (enchantment.equals(org.bukkit.enchantments.Enchantment.ARROW_INFINITE)) {
            return "Infinity";
        } else if (enchantment.equals(org.bukkit.enchantments.Enchantment.LUCK)) {
            return "Luck of the Sea";
        } else if (enchantment.equals(Enchantment.LURE)) {
            return "Lure";
        } else {
            return "Unknown";
        }
    }

    public static void createSafeExplosion(Location loc, int power, boolean fire) {
        for (Player nearbyPlayer : getNearbyPlayers(loc, power * 10)) {
            GameProfile profile = GameAPI.getProfileHandler().getProfile(nearbyPlayer.getUniqueId());
            profile.addDamageInvulnerability(EntityDamageEvent.DamageCause.ENTITY_EXPLOSION, 5);
            profile.addDamageInvulnerability(EntityDamageEvent.DamageCause.BLOCK_EXPLOSION, 5);
        }
        loc.getWorld().createExplosion(loc, power, fire);
    }

    public static Player getNearestPlayer(Player player, int i) {
        Player nearest = null;
        double distance = 0;
        for (Player otherPlayer : getNearbyPlayers(player, i)) {
            if (nearest == null) {
                nearest = otherPlayer;
                distance = otherPlayer.getLocation().distance(player.getLocation());
            } else {
                if (otherPlayer.getLocation().distance(player.getLocation()) < distance) {
                    nearest = otherPlayer;
                    distance = otherPlayer.getLocation().distance(player.getLocation());
                }
            }
        }
        return nearest;
    }

    public static Block getNearestYBlock(Location location, int radius, Material... materials) {
        for (int i = radius; i > -radius; i--) {
            Location blockLocation = location.clone().add(0, i, 0);
            Material type = blockLocation.getBlock().getType();
            if (isValidBlock(type) && ArrayUtils.contains(materials, type)) {
                return blockLocation.getBlock();
            }
        }

        return null;
    }

    // max height is 150
    public static Block getHighestBlockAt(Location location) {
        for (int i = 150; i > 0; i--) {
            Location blockLocation = location.clone().add(0, i, 0);
            Material type = blockLocation.getBlock().getType();
            if (type != Material.AIR) {
                return blockLocation.clone().add(0, 1, 0).getBlock();
            }
        }

        return location.getBlock();
    }

    public static Block getHighestBlockAt(Block block) {
        return getHighestBlockAt(block.getLocation());
    }

    public static int getHighestBlockYAt(Location location) {
        for (int i = 150; i > 0; i--) {
            Location blockLocation = location.clone().add(0, i, 0);
            Material type = blockLocation.getBlock().getType();
            if (type != Material.AIR) {
                return blockLocation.getBlockY() + 2;
            }
        }

        return location.getBlockY();
    }

    public static int getHighestBlockYAt(Block block) {
        return getHighestBlockYAt(block.getLocation());
    }

    public static boolean isValidBlock(Material material) {
        return material != Material.AIR
                && material != Material.WATER && material != Material.STATIONARY_WATER
                && material != Material.LAVA && material != Material.STATIONARY_LAVA
                && material != Material.LONG_GRASS && material != Material.DEAD_BUSH
                && material != Material.YELLOW_FLOWER && material != Material.RED_ROSE
                && material != Material.BROWN_MUSHROOM && material != Material.RED_MUSHROOM
                && material != Material.SAPLING && material != Material.VINE
                && material != Material.CROPS && material != Material.CARROT
                && material != Material.POTATO && material != Material.NETHER_WARTS
                && material != Material.COCOA && material != Material.SUGAR_CANE_BLOCK
                && material != Material.CACTUS && material != Material.PUMPKIN_STEM
                && material != Material.MELON_STEM && material != Material.WATER_LILY;
    }
}