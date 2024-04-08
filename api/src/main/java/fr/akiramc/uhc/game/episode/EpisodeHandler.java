package fr.akiramc.uhc.game.episode;

public interface EpisodeHandler {

    int getEpisode();

    void setEpisode(int episode);

    void startEpisodeTask();

    int getTimeBeforeNextEpisode();
}
