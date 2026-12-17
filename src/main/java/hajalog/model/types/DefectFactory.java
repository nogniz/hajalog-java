package hajalog.model.types;

import hajalog.model.Defect;
import hajalog.model.DefectType;

/** 유형 값으로 알맞은 Defect 하위 클래스 객체를 만든다 */
public final class DefectFactory {

    private DefectFactory() {}

    public static Defect create(DefectType type) {
        return switch (type) {
            case LEAK -> new LeakDefect();
            case MOLD -> new MoldDefect();
            case BOILER -> new BoilerDefect();
            case APPLIANCE -> new ApplianceDefect();
            case PEST -> new PestDefect();
        };
    }
}
