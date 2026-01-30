package pt.ipleiria.estg.dei.ei.dae.academics.entities;

/**
 * Enum representing scientific areas for categorizing tags and publications.
 */
public enum ScientificArea {
    COMPUTACAO("Computação"),
    MATEMATICA("Matemática"),
    FISICA("Física"),
    BIOLOGIA("Biologia"),
    ENGENHARIA("Engenharia"),
    OUTRO("Outro");

    private final String displayName;

    ScientificArea(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Finds a ScientificArea by its display name (e.g., "Computação").
     * @param displayName The display name to search for
     * @return The matching ScientificArea, or OUTRO if not found
     */
    public static ScientificArea fromDisplayName(String displayName) {
        if (displayName == null || displayName.isBlank()) {
            return OUTRO;
        }
        for (ScientificArea area : values()) {
            if (area.displayName.equalsIgnoreCase(displayName)) {
                return area;
            }
        }
        return OUTRO;
    }

    /**
     * Finds a ScientificArea by its enum name (e.g., "COMPUTACAO").
     * @param name The enum name to search for
     * @return The matching ScientificArea, or OUTRO if not found
     */
    public static ScientificArea fromName(String name) {
        if (name == null || name.isBlank()) {
            return OUTRO;
        }
        try {
            return ScientificArea.valueOf(name.toUpperCase());
        } catch (IllegalArgumentException e) {
            return OUTRO;
        }
    }
}
