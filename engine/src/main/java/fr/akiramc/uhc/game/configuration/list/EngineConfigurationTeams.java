package fr.akiramc.uhc.game.configuration.list;

import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.game.scenario.list.MysteryTeamsScenario;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class EngineConfigurationTeams implements ConfigurationTeams, Cloneable {

    private int teamSize = 1;
    private boolean friendlyFire = false;
    private boolean randomTeams = false;
    private boolean inventory = false;
    private TeamView teamView = TeamView.NONE;

    public EngineConfigurationTeams(EngineConfigurationTeams other) {
        this.teamSize = other.teamSize;
        this.friendlyFire = other.friendlyFire;
        this.randomTeams = other.randomTeams;
        this.teamView = other.teamView;
        this.inventory = other.inventory;
    }

    @Override
    public EngineConfigurationTeams clone() {
        return new EngineConfigurationTeams(this);
    }
}
