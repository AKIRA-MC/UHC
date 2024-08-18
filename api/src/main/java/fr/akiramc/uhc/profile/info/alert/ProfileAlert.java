package fr.akiramc.uhc.profile.info.alert;

import java.util.Collection;

public interface ProfileAlert {
    Collection<Alert> getAlerts();

    void handleAlert(Class<? extends Alert> alert, boolean silent, Object... objects);

    <T extends Alert> T getAlert(Class<T> clazz);

    boolean isAlerted();

    void setAlerted(boolean alerted);
}
