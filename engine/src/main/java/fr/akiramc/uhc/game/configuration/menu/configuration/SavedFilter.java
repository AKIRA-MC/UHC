package fr.akiramc.uhc.game.configuration.menu.configuration;

import fr.akiramc.uhc.configuration.SavedConfiguration;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;

import java.util.function.BiPredicate;

@Getter
@RequiredArgsConstructor
public enum SavedFilter {
    MINE(0, "Mes configurations", (savedConfiguration, player) -> savedConfiguration.getAuthorId().equals(player.getUniqueId())),
    PUBLIC(0, "Configurations publiques", (savedConfiguration, player) -> savedConfiguration.isPublicConfiguration()),
    ALL(100, "Toutes les configurations", (savedConfiguration, player) -> true);

    private final int weight;
    private final String name;
    private final BiPredicate<SavedConfiguration, Player> predicate;

    public SavedFilter next() {
        return values()[(ordinal() + 1) % values().length];
    }
}
