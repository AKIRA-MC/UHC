package fr.rhodless.uhc.game.config;

import fr.rhodless.uhc.GameAPI;
import fr.rhodless.uhc.game.scenario.Scenario;
import fr.rhodless.uhc.module.camp.Camp;
import fr.rhodless.uhc.module.role.QuickRoleInfo;
import fr.rhodless.uhc.game.EngineGameHandler;
import fr.rhodless.uhc.game.config.list.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
@Getter
@Setter
public class EngineGameConfiguration implements GameConfiguration {
    private transient final EngineGameHandler gameHandler;
    private UUID uniqueId = UUID.randomUUID();

    private boolean whitelist = true;
    private String name = "UHC";
    private int slots = 30;
    private boolean spectator = true;
    private boolean hiddenComposition = false;
    private int groups = 5;

    private transient List<QuickRoleInfo> enabledRoles;
    private transient List<Scenario> enabledScenarios;

    private List<String> enabledStringRoles = new ArrayList<>();
    private List<String> enabledStringScenarios = new ArrayList<>();

    private transient List<Scenario> enabledScenarios;
    private List<String> enabledStringScenarios = new ArrayList<>();

    private final EngineConfigurationBorder border = new EngineConfigurationBorder();
    private final EngineConfigurationEnchantments enchantments = new EngineConfigurationEnchantments();
    private final EngineConfigurationRates rates = new EngineConfigurationRates();
    private final EngineConfigurationLimits limits = new EngineConfigurationLimits();
    private final EngineConfigurationTimers timers = new EngineConfigurationTimers();
    private final EngineConfigurationRules rules = new EngineConfigurationRules();
    private final EngineConfigurationInventories inventories = new EngineConfigurationInventories();

    public EngineGameConfiguration(EngineGameHandler gameHandler) {
        this.gameHandler = gameHandler;
    }


    @Override
    public List<QuickRoleInfo> getEnabledRoles() {
        if (this.enabledRoles == null){
            this.enabledRoles = new ArrayList<>();
        }

        this.enabledRoles.clear();

        for (String enabledStringRole : enabledStringRoles) {
            GameAPI.getModuleHandler().getCurrentModule().getRoles().stream()
                    .filter(qRI -> qRI.getName().equals(enabledStringRole))
                    .findFirst().ifPresent(qRI -> this.enabledRoles.add(qRI));
        }

        return this.enabledRoles;
    }

    @Override
    public void addEnabledRole(QuickRoleInfo quickRoleInfo) {
        this.enabledRoles.add(quickRoleInfo);
        this.enabledStringRoles.add(quickRoleInfo.getName());
    }

    @Override
    public void removeEnabledRole(QuickRoleInfo quickRoleInfo) {
        this.enabledRoles.remove(quickRoleInfo);
        this.enabledStringRoles.remove(quickRoleInfo.getName());
    }

    @Override
    public List<QuickRoleInfo> getEnabledRoles(Camp camp) {
        List<QuickRoleInfo> list = new ArrayList<>();
        for (QuickRoleInfo quickRoleInfo : this.getEnabledRoles()) {
            if (quickRoleInfo.getCamp() == camp) {
                list.add(quickRoleInfo);
            }
        }
        return list;
    }

    @Override
    public int getEnabledRolesCount(QuickRoleInfo quickRoleInfo) {
        int count = 0;
        for (QuickRoleInfo quickRoleInfo1 : getEnabledRoles()) {
            if (quickRoleInfo1.getRoleClass() == quickRoleInfo.getRoleClass()) {
                count++;
            }
        }

        return count;
    }

    @Override
    public List<Scenario> getEnabledScenarios() {
        if (this.enabledScenarios == null) {
            this.enabledScenarios = new ArrayList<>();

            for (String enabledStringScenario : enabledStringScenarios) {
                GameAPI.getGameHandler().getScenarioHandler().getScenarios().stream()
                        .filter(scenario -> scenario.getName().equals(enabledStringScenario))
                        .findFirst().ifPresent(scenario -> this.enabledScenarios.add(scenario));
            }
        }

        return this.enabledScenarios;
    }

    @Override
    public void addEnabledScenario(Scenario scenario) {
        this.enabledScenarios.add(scenario);
        this.enabledStringScenarios.add(scenario.getName());
    }

    @Override
    public void removeEnabledScenario(Scenario scenario) {
        this.enabledScenarios.remove(scenario);
        this.enabledStringScenarios.remove(scenario.getName());
    }
}
