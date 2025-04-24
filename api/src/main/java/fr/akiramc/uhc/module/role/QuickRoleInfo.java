package fr.akiramc.uhc.module.role;

import fr.akiramc.uhc.module.camp.Camp;

public interface QuickRoleInfo {
    String name();

    String getDefaultName();

    String getName();

    void setName(String name);

    Camp getCamp();

    void setCamp(Camp camp);

    Class<? extends Role> getRoleClass();

    void setRoleClass(Class<? extends Role> roleClass);

    boolean isEnabled();

    default int getMaxAmount() {
        return 1;
    }
}
