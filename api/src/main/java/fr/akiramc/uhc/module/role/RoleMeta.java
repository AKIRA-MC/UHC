package fr.akiramc.uhc.module.role;

import fr.akiramc.uhc.module.camp.Camp;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
public @interface RoleMeta {
    String name();

    Class<? extends Camp> camp();
}
