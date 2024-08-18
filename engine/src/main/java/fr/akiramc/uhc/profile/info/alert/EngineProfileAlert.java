package fr.akiramc.uhc.profile.info.alert;

import fr.akiramc.bukkit.scheduler.Scheduler;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.module.power.Power;
import fr.akiramc.uhc.profile.info.GameProfile;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.SneakyThrows;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

@Getter
@Setter
@RequiredArgsConstructor
public class EngineProfileAlert implements ProfileAlert {
    private final GameEngine gameEngine;
    private final GameProfile gameProfile;

    private final List<EngineAlert> alerts = new ArrayList<>();
    private boolean alerted = true;

    @Override
    public Collection<Alert> getAlerts() {
        return Collections.unmodifiableCollection(alerts);
    }

    @Override
    public void handleAlert(Class<? extends Alert> clazz, boolean silent, Object... objects) {
        Alert instance = getAlert(clazz);

        if (instance == null) {

            List<Class<?>> classes = new ArrayList<>();
            List<Object> objects1 = new ArrayList<>();
            classes.add(GameEngine.class);
            objects1.add(gameEngine);

            for (Object object : objects) {
                if (object instanceof Power) {
                    classes.add(Power.class);
                } else {
                    classes.add(object.getClass());
                }
                objects1.add(object);
            }

            try {

                Constructor<?> constructor = clazz.getConstructor(classes.toArray(Class[]::new));
                instance = (EngineAlert) constructor.newInstance(objects1.toArray());
                instance.onEnable();

                this.alerts.add((EngineAlert) instance);

                if (instance instanceof ScheduledAlert scheduledAlert) {
                    new Scheduler.Builder()
                            .asTimerTask(20)
                            .addSupplierCanceller(() -> !scheduledAlert.isActive(), () -> {
                                scheduledAlert.onEnd(gameProfile);
                                if (!silent) {
                                    scheduledAlert.alert(gameProfile);
                                }
                            })
                            .run();
                } else {
                    if (!silent) {
                        ((EngineAlert) instance).alert(gameProfile);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            instance.onEnable();
        }
    }

    @Override
    public <T extends Alert> T getAlert(Class<T> clazz) {
        for (EngineAlert alert : alerts) {

            if (!alert.isActive()) {
                continue;
            }

            if (clazz.isInstance(alert)) {
                return clazz.cast(alert);
            }
        }
        return null;
    }
}
