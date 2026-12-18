package hajalog;

import hajalog.model.*;
import hajalog.model.types.DefectFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

/** 테스트에서 함께 쓰는 예제 기록 */
public final class TestData {

    private TestData() {}

    /** 욕실 천장 누수, 사흘 전 발견, 전기 설비 근처 */
    public static Defect leak() {
        Defect d = DefectFactory.create(DefectType.LEAK);
        d.setPlace(Place.BATHROOM);
        d.setFoundDate(LocalDate.now().minusDays(3));
        d.getAnswers().set(Defect.ITEM_Q, "ceiling");
        d.getAnswers().set(Defect.SYMPTOMS_Q, "dripping", "spreading");
        d.getAnswers().set("electric", "yes");
        return d;
    }

    /** 1x1 크기의 진짜 png 파일 */
    public static Path tinyPng(Path dir, String name) throws IOException {
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(4, 3, java.awt.image.BufferedImage.TYPE_INT_RGB);
        Path file = dir.resolve(name);
        javax.imageio.ImageIO.write(img, "png", file.toFile());
        return file;
    }

    public static Path textFile(Path dir) throws IOException {
        return Files.writeString(dir.resolve("note.txt"), "not a photo");
    }
}
