package hajalog.model;

/** 하자 유형. 화면의 유형 선택 버튼과 저장 파일에서 이 값을 쓴다. */
public enum DefectType {
    LEAK("누수", "천장·벽에서 물이 샘, 젖은 자국"),
    MOLD("곰팡이·결로", "검은 점, 물방울, 곰팡이 냄새"),
    BOILER("보일러·온수", "온수 안 나옴, 난방 안 됨"),
    APPLIANCE("옵션 가전", "에어컨, 냉장고, 세탁기"),
    PEST("벌레", "바퀴벌레, 개미, 날벌레");

    private final String label;
    private final String blurb;

    DefectType(String label, String blurb) {
        this.label = label;
        this.blurb = blurb;
    }

    public String getLabel() { return label; }
    public String getBlurb() { return blurb; }
}
