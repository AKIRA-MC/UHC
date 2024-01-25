package fr.akiramc.uhc.game.configuration.list;

public interface ConfigurationRates {
    /**
     * Permet de récupérer le taux d'apple de la partie.
     *
     * @return l'apple rate de la partie
     */
    int getAppleRate();

    /**
     * Permet de définir le taux d'apple de la partie.
     *
     * @param appleRate l'apple rate de la partie
     */
    void setAppleRate(int appleRate);

    /**
     * Permet de récupérer le taux de flint de la partie.
     *
     * @return le taux de flint de la partie
     */
    int getFlintRate();

    /**
     * Permet de définir le taux de flint de la partie.
     *
     * @param flintRate le taux de flint de la partie
     */
    void setFlintRate(int flintRate);

    /**
     * Permet de récupérer le taux de gold de la partie.
     *
     * @return le taux d'ender pearl de la partie
     */
    int getEnderPearlRate();

    /**
     * Permet de définir le taux de gold de la partie.
     *
     * @param enderPearlRate le taux d'ender pearl de la partie
     */
    void setEnderPearlRate(int enderPearlRate);

    int getExperienceRate();

    void setExperienceRate(int experienceRate);
}
