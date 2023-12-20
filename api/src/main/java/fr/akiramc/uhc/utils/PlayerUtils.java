package fr.akiramc.uhc.utils;

import com.google.common.base.Strings;
import fr.akiramc.bukkit.util.nms.util.BoundingBox;
import net.minecraft.server.v1_8_R3.AxisAlignedBB;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftEntity;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public class PlayerUtils {

    public static boolean isLookingAt(Player player, Entity target) {
        return isLookingAt(player, ((CraftEntity) target).getHandle());
    }

    public static boolean isLookingAt(Player player, net.minecraft.server.v1_8_R3.Entity entity) {
        if (player.getUniqueId().equals(entity.getUniqueID()))
            return false;

        AxisAlignedBB bb = entity.getBoundingBox();
        BoundingBox boundingBox = BoundingBox.of(new Vector(bb.a, bb.b, bb.c), new Vector(bb.d, bb.e, bb.f));
        boundingBox.expand(0.5);
        Vector startVector = player.getEyeLocation().toVector();
        Vector direction = player.getEyeLocation().getDirection();

        return boundingBox.rayTrace(startVector, direction, 100) != null;
    }

    public static boolean isLookingAt(Player player, Location location) {
        Vector playerEyeLocation = player.getEyeLocation().toVector();
        Vector targetEyeLocation = location.toVector();
        Vector playerToTarget = targetEyeLocation.subtract(playerEyeLocation).normalize();
        Vector playerDirection = player.getEyeLocation().getDirection();

        double dotProduct = playerDirection.dot(playerToTarget);
        return dotProduct > 0.98;
    }

    public static Vector formatVelocityLimit(Vector vector) {
        double limit = 3.99999;

        if (vector.getX() > limit)
            vector.setX(limit);
        if (vector.getY() > limit)
            vector.setY(limit);
        if (vector.getZ() > limit)
            vector.setZ(limit);

        if (vector.getX() < -limit)
            vector.setX(-limit);
        if (vector.getY() < -limit)
            vector.setY(-limit);
        if (vector.getZ() < -limit)
            vector.setZ(-limit);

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

    public static String getProgressBar(int current, int max, int totalBars) {
        return getProgressBar(current, max, totalBars, '|', ChatColor.GOLD, ChatColor.YELLOW, ChatColor.GRAY);
    }

    public static String getProgressBar(int current, int max, int totalBars, char symbol, ChatColor completedColor,
                                        ChatColor middleColor, ChatColor notCompletedColor) {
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