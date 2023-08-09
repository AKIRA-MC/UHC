package fr.rhodless.uhc.module;

import fr.rhodless.uhc.module.camp.Camp;
import fr.rhodless.uhc.module.role.QuickRoleInfo;

import java.util.List;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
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
