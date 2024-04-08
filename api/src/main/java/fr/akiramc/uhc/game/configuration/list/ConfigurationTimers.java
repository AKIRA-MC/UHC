package fr.akiramc.uhc.game.configuration.list;

public interface ConfigurationTimers {
    int getCycleTimer();

    void setCycleTimer(int cycleTimer);

    int getDeconnexionTimer();

    void setDeconnexionTimer(int deconnexionTimer);

    int getPvPTimer();

    void setPvPTimer(int pvpTimer);

    int getBorderTimer();

    void setBorderTimer(int borderTimer);

    int getRolesTimer();

    void setRolesTimer(int rolesTimer);
}
