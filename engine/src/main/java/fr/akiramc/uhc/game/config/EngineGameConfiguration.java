package fr.akiramc.uhc.game.config;

import fr.akiramc.uhc.game.EngineGameHandler;
import fr.akiramc.uhc.game.config.list.*;
import fr.akiramc.uhc.game.scenario.Scenario;
import fr.akiramc.uhc.module.camp.Camp;
import fr.akiramc.uhc.module.role.QuickRoleInfo;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.*;

@Getter
@Setter
@AllArgsConstructor
public class EngineGameConfiguration implements GameConfiguration, Cloneable {
    private transient final EngineGameHandler gameHandler;

    private List<QuickRoleInfo> enabledRoles = new ArrayList<>();
    private List<Scenario> enabledScenarios = new ArrayList<>();

    private EngineConfigurationBorder border = new EngineConfigurationBorder();
    private EngineConfigurationEnchantments enchantments = new EngineConfigurationEnchantments();
    private EngineConfigurationRates rates = new EngineConfigurationRates();
    private EngineConfigurationLimits limits = new EngineConfigurationLimits();
    private EngineConfigurationTimers timers = new EngineConfigurationTimers();
    private EngineConfigurationRules rules = new EngineConfigurationRules();
    private EngineConfigurationInventories inventories = new EngineConfigurationInventories();

    private UUID uniqueId = UUID.randomUUID();
    private boolean whitelist = true;
    private String name = "UHC";
    private int slots = 30;
    private boolean spectator = true;
    private boolean hiddenComposition = false;
    private boolean automaticGroup = false;

    public EngineGameConfiguration(EngineGameHandler gameHandler) {
        this.gameHandler = gameHandler;
    }

    @Override
    public void addEnabledRole(QuickRoleInfo quickRoleInfo) {
        this.enabledRoles.add(quickRoleInfo);
    }

    @Override
    public void removeEnabledRole(QuickRoleInfo quickRoleInfo) {
        this.enabledRoles.remove(quickRoleInfo);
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
    public void addEnabledScenario(Scenario scenario) {
        this.enabledScenarios.add(scenario);
    }

    @Override
    public void removeEnabledScenario(Scenario scenario) {
        this.enabledScenarios.remove(scenario);
    }

    @Override
    public Collection<Scenario> getEnabledScenarios() {
        this.enabledScenarios.removeIf(Objects::isNull);

        return Collections.unmodifiableCollection(this.enabledScenarios);
    }

    @Override
    public EngineGameConfiguration clone() {
        return new EngineGameConfiguration(
                this.gameHandler,
                new ArrayList<>(this.enabledRoles),
                new ArrayList<>(this.enabledScenarios),
                this.border.clone(),
                this.enchantments.clone(),
                this.rates.clone(),
                this.limits.clone(),
                this.timers.clone(),
                this.rules.clone(),
                this.inventories.clone(),
                this.uniqueId,
                this.whitelist,
                this.name,
                this.slots,
                this.spectator,
                this.hiddenComposition,
                this.automaticGroup
        );
    }
}
