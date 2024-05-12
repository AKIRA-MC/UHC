package fr.akiramc.uhc.configuration.menu;

import fr.akiramc.uhc.configuration.Configuration;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;

import java.util.function.BiPredicate;

@Getter
@RequiredArgsConstructor
public enum ConfigurationFilter {
    MINE(0, "Mes configurations", (savedConfiguration, player) -> savedConfiguration.getAuthorId().equals(player.getUniqueId())),
    PUBLIC(0, "Configurations publics", (savedConfiguration, player) -> savedConfiguration.isPublicConfiguration()),
    ALL(100, "Toutes les configurations", (savedConfiguration, player) -> true);

    private final int weight;
    private final String name;
    private final BiPredicate<Configuration, Player> predicate;

    public ConfigurationFilter next() {
        return values()[(ordinal() + 1) % values().length];
    }
}
