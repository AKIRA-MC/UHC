package fr.akiramc.uhc.actionbar;

public class ActionBarValue {
    private final String id;
    private final String name;
    private final String value;
    private final long time;
    private final boolean permanent;

    /**
     * @param id        l'id de la valeur
     * @param name      le nom de la valeur
     * @param value     la valeur
     * @param permanent si la valeur est permanente
     */
    public ActionBarValue(String id, String name, String value, boolean permanent) {
        this.id = id;
        this.name = name;
        this.value = value;
        this.time = System.currentTimeMillis();
        this.permanent = permanent;
    }

    public ActionBarValue(String id, String name, String value) {
        this(id, name, value, false);
    }

    /**
     * Permet de récupérer l'id de la valeur.
     *
     * @return l'id de la valeur
     */
    public String getId() {
        return id;
    }

    /**
     * Permet de récupérer le nom de la valeur.
     *
     * @return le nom de la valeur
     */
    public String getName() {
        return name;
    }

    /**
     * Permet de récupérer la valeur.
     *
     * @return la valeur
     */
    public String getValue() {
        return value;
    }

    public long getTime() {
        return time;
    }

    public boolean isPermanent() {
        return permanent;
    }
}
