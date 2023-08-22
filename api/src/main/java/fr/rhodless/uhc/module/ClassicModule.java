package fr.rhodless.uhc.module;

import fr.rhodless.uhc.module.camp.Camp;
import fr.rhodless.uhc.module.role.QuickRoleInfo;

import java.util.List;

public abstract class ClassicModule extends Module {
    public ClassicModule(String name, String documentURL, String version) {
        super(name, documentURL, version);
    }

    @Override
    public boolean hasRoles() {
        return false;
    }

    @Override
    public Camp getHeroesCamp() {
        return null;
    }

    @Override
    public Camp getVillainsCamp() {
        return null;
    }

    @Override
    public Camp getOtherCamp() {
        return null;
    }

    @Override
    public List<Camp> getCamps() {
        return null;
    }

    @Override
    public List<QuickRoleInfo> getRoles() {
        return null;
    }
}
