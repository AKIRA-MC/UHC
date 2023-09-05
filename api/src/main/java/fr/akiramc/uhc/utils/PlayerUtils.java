package fr.akiramc.uhc.utils;

import com.google.common.base.Strings;
import fr.akiramc.bukkit.util.nms.util.BoundingBox;
import net.minecraft.server.v1_8_R3.AxisAlignedBB;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftEntity;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;


public class PlayerUtils {

    public static boolean isLookingAt(Player player, Entity target) {
        return isLookingAt(player, ((CraftEntity) target).getHandle());
    }

    public static boolean isLookingAt(Player player, net.minecraft.server.v1_8_R3.Entity entity) {
        if (player.getUniqueId().equals(entity.getUniqueID())) return false;

        AxisAlignedBB bb = entity.getBoundingBox();
        BoundingBox boundingBox = BoundingBox.of(new Vector(bb.a, bb.b, bb.c), new Vector(bb.d, bb.e, bb.f));
        boundingBox.expand(0.5);
        Vector startVector = player.getEyeLocation().toVector();
        Vector direction = player.getEyeLocation().getDirection();

        int currentDurability = player.getItemInHand().getDurability();
        int maxDurability = player.getItemInHand().getType().getMaxDurability();
        int maxHits = 8;

        ItemStack itemStack = player.getItemInHand();
        itemStack.setDurability((short) (currentDurability + (maxDurability / maxHits)));
        player.setItemInHand(itemStack);

        return boundingBox.rayTrace(startVector, direction, 100) != null;
    }

    public static boolean isLookingAt(Player player, Location location) {
        // Obtenir la position des yeux du joueur
        Vector playerEyeLocation = player.getEyeLocation().toVector();

        // Obtenir la position des yeux de la cible
        Vector targetEyeLocation = location.toVector();

        // Obtenir la direction du regard du joueur vers la cible
        Vector playerToTarget = targetEyeLocation.subtract(playerEyeLocation).normalize();

        // Obtenir la direction dans laquelle le joueur est en train de regarder
        Vector playerDirection = player.getEyeLocation().getDirection();

        // Comparer les deux vecteurs de direction pour voir s'ils pointent dans la mÃªme direction
        double dotProduct = playerDirection.dot(playerToTarget);

        // Si le produit scalaire est proche de 1, cela signifie que le joueur regarde la cible
        // Vous pouvez ajuster la tolÃ©rance (0.99 dans cet exemple) pour une vÃ©rification plus stricte ou laxiste
        return dotProduct > 0.98;
    }

    public static Vector formatVelocityLimit(Vector vector) {
        double limit = 3.99999;

        if (vector.getX() > limit) vector.setX(limit);
        if (vector.getY() > limit) vector.setY(limit);
        if (vector.getZ() > limit) vector.setZ(limit);

        if (vector.getX() < -limit) vector.setX(-limit);
        if (vector.getY() < -limit) vector.setY(-limit);
        if (vector.getZ() < -limit) vector.setZ(-limit);

        return vector;
    }

    public static Location lookAt(Location loc, Location lookat) {
        //Clone the loc to prevent applied changes to the input loc
        loc = loc.clone();
        // Values of change in distance (make it relative)
        double dx = lookat.getX() - loc.getX();
        double dy = lookat.getY() - loc.getY();
        double dz = lookat.getZ() - loc.getZ();
        // Set yaw
        if (dx != 0) {
            // Set yaw start value based on dx
            if (dx < 0) {
                loc.setYaw((float) (1.5 * Math.PI));
            } else {
                loc.setYaw((float) (0.5 * Math.PI));
            }
            loc.setYaw(loc.getYaw() - (float) Math.atan(dz / dx));
        } else if (dz < 0) {
            loc.setYaw((float) Math.PI);
        }
        // Get the distance from dx/dz
        double dxz = Math.sqrt(Math.pow(dx, 2) + Math.pow(dz, 2));
        // Set pitch
        loc.setPitch((float) -Math.atan(dy / dxz));
        // Set values, convert to degrees (invert the yaw since Bukkit uses a different yaw dimension format)
        loc.setYaw(-loc.getYaw() * 180f / (float) Math.PI);
        loc.setPitch(loc.getPitch() * 180f / (float) Math.PI);
        return loc;
    }

    public static String getFormattedPotionEffect(PotionEffectType type) {
        if (type.equals(PotionEffectType.ABSORPTION)) return "Absorption";
        if (type.equals(PotionEffectType.BLINDNESS)) return "CÃ©citÃ©";
        if (type.equals(PotionEffectType.CONFUSION)) return "Confusion";
        if (type.equals(PotionEffectType.DAMAGE_RESISTANCE)) return "RÃ©sistance";
        if (type.equals(PotionEffectType.FAST_DIGGING)) return "Vitesse de minage";
        if (type.equals(PotionEffectType.FIRE_RESISTANCE)) return "RÃ©sistance au feu";
        if (type.equals(PotionEffectType.HARM)) return "DÃ©gÃ¢ts";
        if (type.equals(PotionEffectType.HEAL)) return "Soins";
        if (type.equals(PotionEffectType.HEALTH_BOOST)) return "Vie supplÃ©mentaire";
        if (type.equals(PotionEffectType.HUNGER)) return "Faim";
        if (type.equals(PotionEffectType.INCREASE_DAMAGE)) return "Force";
        if (type.equals(PotionEffectType.INVISIBILITY)) return "InvisibilitÃ©";
        if (type.equals(PotionEffectType.JUMP)) return "Saut";
        if (type.equals(PotionEffectType.NIGHT_VISION)) return "Vision nocturne";
        if (type.equals(PotionEffectType.POISON)) return "Poison";
        if (type.equals(PotionEffectType.REGENERATION)) return "RÃ©gÃ©nÃ©ration";
        if (type.equals(PotionEffectType.SATURATION)) return "Saturation";
        if (type.equals(PotionEffectType.SLOW)) return "Lenteur";
        if (type.equals(PotionEffectType.SLOW_DIGGING)) return "Lenteur de minage";
        if (type.equals(PotionEffectType.SPEED)) return "Vitesse";
        if (type.equals(PotionEffectType.WATER_BREATHING)) return "Respiration aquatique";
        if (type.equals(PotionEffectType.WEAKNESS)) return "Faiblesse";
        if (type.equals(PotionEffectType.WITHER)) return "Wither";
        return "Inconnu";
    }

    public static String getProgressBar(int current, int max, int totalBars) {
        return getProgressBar(current, max, totalBars, /*'â±'*/'|', ChatColor.GOLD, ChatColor.YELLOW, ChatColor.GRAY);
    }

    public static String getProgressBar(int current, int max, int totalBars, char symbol, ChatColor completedColor, ChatColor middleColor, ChatColor notCompletedColor) {
        float percent = (float) current / max;
        int progressBars = (int) (totalBars * percent);

        try {
            return Strings.repeat(completedColor.toString() + symbol, progressBars)
                    + middleColor.toString() + symbol
                    + Strings.repeat(notCompletedColor.toString() + symbol, totalBars - progressBars);
        } catch (Exception ignored) {
        }

        return "";
    }
}