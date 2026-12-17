package hajalog.model;

/** 하자가 생긴 장소 */
public enum Place {
    ROOM("방"), KITCHEN("주방"), BATHROOM("욕실"), ENTRANCE("현관"), VERANDA("베란다"), LIVING("거실");

    private final String label;

    Place(String label) { this.label = label; }

    public String getLabel() { return label; }
}
