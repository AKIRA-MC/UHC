package fr.akiramc.uhc.game.configuration;

import fr.akiramc.shared.API;
import fr.akiramc.shared.mode.impl.uhc.UHCMode;
import fr.akiramc.shared.mode.impl.uhc.WorldType;
import fr.akiramc.uhc.GameAPI;
import fr.akiramc.uhc.GameEngine;
import fr.akiramc.uhc.game.EngineGameHandler;
import fr.akiramc.uhc.game.configuration.list.*;
import fr.akiramc.uhc.game.scenario.Scenario;
import fr.akiramc.uhc.module.Module;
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
    private transient final GameEngine gameEngine;
    private transient final EngineGameHandler gameHandler;

    private UUID uniqueId = UUID.randomUUID();

    private List<QuickRoleInfo> enabledRoles = new ArrayList<>();
    private List<Scenario> enabledScenarios = new ArrayList<>();

    private EngineConfigurationBorder border = new EngineConfigurationBorder();
    private EngineConfigurationEnchantments enchantments = new EngineConfigurationEnchantments();
    private EngineConfigurationRates rates = new EngineConfigurationRates();
    private EngineConfigurationLimits limits = new EngineConfigurationLimits();
    private EngineConfigurationTimers timers = new EngineConfigurationTimers();
    private EngineConfigurationRules rules = new EngineConfigurationRules();
    private EngineConfigurationInventories inventories = new EngineConfigurationInventories();
    private EngineConfigurationTeams teams = new EngineConfigurationTeams();
    private EngineConfigurationNether nether = new EngineConfigurationNether();

    private String name = "UHC";
    private int slots = 30;
    private boolean spectator = true;

    private boolean hiddenComposition = false;
    private boolean automaticGroup = false;

    public EngineGameConfiguration(GameEngine gameEngine, EngineGameHandler gameHandler) {
        this.gameEngine = gameEngine;
        this.gameHandler = gameHandler;
    }

    // deserialization
    public EngineGameConfiguration(UUID uniqueId, List<QuickRoleInfo> enabledRoles, List<Scenario> enabledScenarios, EngineConfigurationBorder border,
                                   EngineConfigurationEnchantments enchantments, EngineConfigurationRates rates, EngineConfigurationLimits limits,
                                   EngineConfigurationTimers timers, EngineConfigurationRules rules, EngineConfigurationInventories inventories,
                                   EngineConfigurationTeams teams, EngineConfigurationNether nether, String name, int slots, boolean spectator, boolean hiddenComposition,
                                   boolean automaticGroup) {
        this.gameEngine = GameEngine.getInstance();
        this.gameHandler = this.gameEngine.getGameHandler();
        this.uniqueId = uniqueId;
        this.enabledRoles = enabledRoles;
        this.enabledScenarios = enabledScenarios;
        this.border = border;
        this.enchantments = enchantments;
        this.rates = rates;
        this.limits = limits;
        this.timers = timers;
        this.rules = rules;
        this.inventories = inventories;
        this.teams = teams;
        this.nether = nether;
        this.name = name;
        this.slots = slots;
        this.spectator = spectator;
        this.hiddenComposition = hiddenComposition;
        this.automaticGroup = automaticGroup;
    }

    @Override
    public int getSlots() {
        Module module = GameAPI.getModuleHandler().getCurrentModule();
        if (module.hasRoles() && !module.isRoleDistributionPerTeam()) {
            return enabledRoles.size();
        }

        return slots;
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
        // in case scenarios get deleted (we never know)
        this.enabledScenarios.removeIf(Objects::isNull);

        return Collections.unmodifiableCollection(this.enabledScenarios);
    }

    @Override
    public EngineGameConfiguration clone() {
        return new EngineGameConfiguration(
                gameEngine,
                gameHandler,
                uniqueId,
                new ArrayList<>(enabledRoles),
                new ArrayList<>(enabledScenarios),
                border.clone(),
                enchantments.clone(),
                rates.clone(),
                limits.clone(),
                timers.clone(),
                rules.clone(),
                inventories.clone(),
                teams.clone(),
                nether.clone(),
                name,
                slots,
                spectator,
                hiddenComposition,
                automaticGroup
        );
    }
}
