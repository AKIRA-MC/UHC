package fr.akiramc.uhc.game.configuration.list;

public interface ConfigurationBorder {
    int getInitialBorder();

    void setInitialBorder(int initialBorder);

    int getFinalBorder();

    void setFinalBorder(int finalBorder);

    double getBorderBlockPerSecond();

    void setBorderBlockPerSecond(double borderBlockPerSecond);
}
