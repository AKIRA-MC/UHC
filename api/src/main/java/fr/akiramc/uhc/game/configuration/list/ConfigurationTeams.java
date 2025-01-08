package fr.akiramc.uhc.game.configuration.list;

public interface ConfigurationTeams {
    int getTeamSize();

    void setTeamSize(int teamSize);

    boolean isFriendlyFire();

    void setFriendlyFire(boolean friendlyFire);

    boolean isRandomTeams();

    void setRandomTeams(boolean randomTeams);
}
