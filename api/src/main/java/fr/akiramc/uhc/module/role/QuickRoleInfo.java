package fr.akiramc.uhc.module.role;

import fr.akiramc.uhc.module.camp.Camp;

public interface QuickRoleInfo {
    String name();

    String getName();

    Camp getCamp();

    Class<? extends Role> getRoleClass();
}
