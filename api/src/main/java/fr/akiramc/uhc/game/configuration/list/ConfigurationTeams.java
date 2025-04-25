package fr.akiramc.uhc.game.configuration.list;

public interface ConfigurationTeams {
    int getTeamSize();

    void setTeamSize(int teamSize);

    boolean isFriendlyFire();

    void setFriendlyFire(boolean friendlyFire);

    boolean isRandomTeams();

    void setRandomTeams(boolean randomTeams);

    boolean isInventory();

    void setInventory(boolean inventory);

    TeamView getTeamView();

    void setTeamView(TeamView teamView);

    static enum TeamView {
        NONE("Aucun"),
        ACTION_BAR("Action Bar"),
        LUNAR_CLIENT("Lunar Client"),
        BOTH("Lunar Client & Action Bar");


        private final String name;

        TeamView(String name) {
            this.name = name;
        }

        public TeamView next() {
            return values()[(ordinal() + 1) % values().length];
        }

        public String getName() {
            return name;
        }
    }
}
