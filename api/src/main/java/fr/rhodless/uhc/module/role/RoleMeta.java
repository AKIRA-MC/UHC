package fr.rhodless.uhc.module.role;

import fr.rhodless.uhc.module.camp.Camp;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
public @interface RoleMeta {
    /**
     * Permet de récupérer le nom du rôle.
     *
     * @return le nom du rôle
     */
    String name();

    /**
     * Permet de récupérer le camp du rôle
     *
     * @return la class du camp
     */
    Class<? extends Camp> camp();
}
