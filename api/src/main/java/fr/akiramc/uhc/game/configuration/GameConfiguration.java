package fr.akiramc.uhc.game.configuration;

import fr.akiramc.uhc.game.configuration.list.*;
import fr.akiramc.uhc.game.scenario.Scenario;
import fr.akiramc.uhc.module.camp.Camp;
import fr.akiramc.uhc.module.role.QuickRoleInfo;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface GameConfiguration {

    UUID getUniqueId();

    void setUniqueId(UUID uniqueId);

    String getName();

    void setName(String name);

    boolean isSpectator();

    void setSpectator(boolean spectator);

    int getSlots();

    void setSlots(int slots);

    boolean isHiddenComposition();

    void setHiddenComposition(boolean hiddenComposition);

    boolean isAutomaticGroup();

    void setAutomaticGroup(boolean automaticGroup);

    List<QuickRoleInfo> getEnabledRoles();

    void addEnabledRole(QuickRoleInfo quickRoleInfo);

    void removeEnabledRole(QuickRoleInfo quickRoleInfo);

    List<QuickRoleInfo> getEnabledRoles(Camp camp);

    int getEnabledRolesCount(QuickRoleInfo quickRoleInfo);

    ConfigurationBorder getBorder();

    ConfigurationLimits getLimits();

    ConfigurationRates getRates();

    ConfigurationTimers getTimers();

    ConfigurationEnchantments getEnchantments();

    ConfigurationRules getRules();

    ConfigurationInventories getInventories();

    ConfigurationTeams getTeams();

    ConfigurationNether getNether();

    Collection<Scenario> getEnabledScenarios();

    void addEnabledScenario(Scenario scenario);

    void removeEnabledScenario(Scenario scenario);
}