package fr.akiramc.uhc.world.tablist;

import fr.akiramc.bukkit.tablist.TabListAddon;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.module.role.Role;
import fr.akiramc.uhc.profile.EngineProfileHandler;
import fr.akiramc.uhc.profile.info.GameProfile;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.github.paperspigot.PaperSpigotConfig;

import java.util.Collection;
import java.util.List;

@RequiredArgsConstructor
public class GameEngineTabOverrider implements TabListAddon {
    private final GameEngine gameEngine;
    private final EngineProfileHandler profileHandler;

    @Override
    public String getFooter(Player player) {
        GameProfile gameProfile = profileHandler.getProfile(player);
        if (gameProfile == null || gameProfile.getRole() == null) {
            return null;
        }

        Role role = gameProfile.getRole();

        Collection<PotionEffect> activePotionEffects = player.getActivePotionEffects();
        PotionEffect speedEffect = activePotionEffects.stream().filter(potionEffect -> potionEffect.getType().equals(PotionEffectType.SPEED))
                .findFirst().orElse(null);
        int speedPercent = (int) Math.round(((role.getSpeedAmplifier() - 1) * 100.0) + (speedEffect == null ? 0 : (speedEffect.getAmplifier() + 1) * 20));

        PotionEffect strengthEffect = activePotionEffects.stream().filter(potionEffect -> potionEffect.getType().equals(PotionEffectType.INCREASE_DAMAGE))
                .findFirst().orElse(null);
        int strengthEffectModifier = (int) (PaperSpigotConfig.strengthEffectModifier * 100.0);
        int strengthPercent = (int) Math.round(((role.getStrengthAmplifier() - 1) * 100.0) + (strengthEffect == null ? 0 :
                (strengthEffect.getAmplifier() + 1) * strengthEffectModifier));

        PotionEffect resistanceEffect = activePotionEffects.stream()
                .filter(potionEffect -> potionEffect.getType().equals(PotionEffectType.DAMAGE_RESISTANCE))
                .findFirst().orElse(null);
        int resistancePercent = (int) Math.round(((1.0 - role.getResistanceAmplifier()) * 100.0) + (resistanceEffect == null ? 0 :
                (resistanceEffect.getAmplifier() + 1) * 20));

        return String.join("\n", List.of(
                " ",
                "§c§l⚔ §c" + strengthPercent + "% §8| §b✪ §b" + speedPercent + "% §8| §a☘ §a" + resistancePercent + "%",
                " "
        ).toArray(String[]::new));
    }
}
