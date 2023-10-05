package fr.akiramc.uhc.module.role;

import fr.akiramc.uhc.module.camp.Camp;

public class QuickRoleInfo {
    private final String name;
    private final Camp camp;
    private final Class<? extends Role> roleClass;

    /**
     * @param name      le nom du rôle
     * @param camp      le camp du rôle
     * @param roleClass la classe du rôle
     */
    public QuickRoleInfo(String name, Camp camp, Class<? extends Role> roleClass) {
        this.name = name;
        this.camp = camp;
        this.roleClass = roleClass;
    }

    /**
     * Permet de récupérer le nom du rôle
     *
     * @return le nom du rôle
     */
    public String getName() {
        return name;
    }

    /**
     * Permet de récupérer le camp du rôle
     *
     * @return le camp du rôle
     */
    public Camp getCamp() {
        return camp;
    }

    /**
     * Permet de récupérer la classe du rôle
     *
     * @return la classe du rôle
     */
    public Class<? extends Role> getRoleClass() {
        return roleClass;
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof QuickRoleInfo quickRoleInfo)) {
            return false;
        }

        return quickRoleInfo.getName().equals(this.name);
    }

    @Override
    public int hashCode() {
        return name.hashCode();
    }
}
