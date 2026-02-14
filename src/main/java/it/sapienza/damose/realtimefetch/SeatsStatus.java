package it.sapienza.damose.realtimefetch;
/**
 * Enum dedicato agli stati di occupazione posti
 */
public enum SeatsStatus {
    EMPTY("vuoto"),
    MANY_SEATS_AVAILABLE("molti posti disponibili"),
    FEW_SEATS_AVAILABLE("pochi posti disponibili"),
    STANDING_ROOM_ONLY("solo posti in piedi"),
    CRUSHED_STANDING_ROOM_ONLY("solo pochi posti in piedi"),
    FULL("pieno"),
    NOT_ACCEPTING_PASSENGERS("non accetta passeggeri"),
    NO_DATA_AVAILABLE("nessun dato"),
    NOT_BOARDABLE("non fa salire");

    private final String value;

    SeatsStatus(String value) {
        this.value = value;
    }
    /**
     *
     * @return ritorna valore
     */
    public String getValue() {
        return value;
    }

    /**
     *
     * @param value
     * @return stato corrispondente
     */
    public static SeatsStatus fromValue(String value) {
        if (value == null) {
			return null;
		}

        for (SeatsStatus s : values()) {
            if (s.value.equalsIgnoreCase(value)) {
                return s;
            }
        }
        return null;
    }
}
