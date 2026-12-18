package hajalog.ui;

import hajalog.model.*;
import hajalog.model.types.DefectFactory;
import hajalog.storage.RecordRepository;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Random;

/**
 * 처음 실행했을 때 화면을 바로 둘러볼 수 있도록 예제 기록 3건과 그림 사진을 만든다.
 * 사진은 실제 촬영본이 아니라 코드로 그린 그림이다.
 */
public final class SampleData {

    private SampleData() {}

    public static void create(RecordRepository repo) throws IOException, InvalidInputException {
        Path tmp = Files.createTempDirectory("hajalog-sample");
        LocalDate today = LocalDate.now();

        // 1. 욕실 천장 누수 — 집주인에게 전달함, 이후 번짐
        Defect leak = DefectFactory.create(DefectType.LEAK);
        leak.setPlace(Place.BATHROOM);
        leak.setFoundDate(today.minusDays(6));
        leak.getAnswers().set(Defect.ITEM_Q, "ceiling");
        leak.getAnswers().set(Defect.SYMPTOMS_Q, "dripping", "stain", "spreading");
        leak.getAnswers().set("source", "upstairs");
        leak.getAnswers().set("electric", "no");
        DefectRecord r1 = new DefectRecord(leak, today.minusDays(6));
        r1.setMemo("샤워하고 나면 물이 더 많이 떨어져요.");
        repo.importPhoto(r1, "물이 샌 자리 전체", stain(tmp, "leak1.jpg", new Color(0xE9E4DA), 90, 42));
        repo.importPhoto(r1, "가까이 (물방울·얼룩)", stain(tmp, "leak2.jpg", new Color(0xE9E4DA), 200, 7));
        r1.addFollowUp(new FollowUp(today.minusDays(5), FollowUpKind.SENT, "문자로 사진과 함께 전달"));
        FollowUp spread = new FollowUp(today.minusDays(2), FollowUpKind.CHANGE, "얼룩이 처음보다 두 배 정도 넓어짐");
        repo.importFollowUpPhoto(r1, spread, stain(tmp, "leak3.jpg", new Color(0xE9E4DA), 150, 99));
        r1.addFollowUp(spread);
        repo.save(r1);

        // 2. 방 창틀 곰팡이 — 수리 완료
        Defect mold = DefectFactory.create(DefectType.MOLD);
        mold.setPlace(Place.ROOM);
        mold.setFoundDate(today.minusDays(24));
        mold.getAnswers().set(Defect.ITEM_Q, "window");
        mold.getAnswers().set(Defect.SYMPTOMS_Q, "black", "drops");
        mold.getAnswers().set("size", "medium");
        mold.getAnswers().set("recurring", "yes");
        DefectRecord r2 = new DefectRecord(mold, today.minusDays(24));
        repo.importPhoto(r2, "곰팡이가 생긴 자리 전체", dots(tmp, "mold1.jpg", 11));
        r2.addFollowUp(new FollowUp(today.minusDays(22), FollowUpKind.SENT, "전화로 알림"));
        r2.addFollowUp(new FollowUp(today.minusDays(15), FollowUpKind.REPAIRED, "창틀 실리콘 다시 시공"));
        repo.save(r2);

        // 3. 베란다 세탁기 오염 — 방금 기록
        Defect washer = DefectFactory.create(DefectType.APPLIANCE);
        washer.setPlace(Place.VERANDA);
        washer.setFoundDate(today.minusDays(1));
        washer.getAnswers().set(Defect.ITEM_Q, "washer");
        washer.getAnswers().set(Defect.SYMPTOMS_Q, "dirty", "smell");
        washer.getAnswers().set(Defect.USABLE_Q, "partly");
        DefectRecord r3 = new DefectRecord(washer, today.minusDays(1));
        r3.setMemo("입주할 때부터 세탁조 안쪽이 오염돼 있었어요.");
        repo.importPhoto(r3, "가전 전체", dots(tmp, "washer1.jpg", 23));
        repo.save(r3);
    }

    /** 벽·천장에 번진 물 얼룩 그림 */
    private static Path stain(Path dir, String name, Color wall, int size, long seed) throws IOException {
        BufferedImage img = canvas(wall);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Random rnd = new Random(seed);
        for (int i = 0; i < 6; i++) {
            int s = size + rnd.nextInt(size);
            g.setColor(new Color(150, 120, 80, 40 + rnd.nextInt(30)));
            g.fill(new Ellipse2D.Float(400 - s / 2f + rnd.nextInt(80) - 40, 280 - s / 2f + rnd.nextInt(60) - 30, s * 1.3f, s));
        }
        g.dispose();
        return save(img, dir.resolve(name));
    }

    /** 검은 곰팡이 점 그림 */
    private static Path dots(Path dir, String name, long seed) throws IOException {
        BufferedImage img = canvas(new Color(0xDCD8CF));
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Random rnd = new Random(seed);
        for (int i = 0; i < 260; i++) {
            float r = 2 + rnd.nextFloat() * 7;
            double x = 160 + rnd.nextGaussian() * 110, y = 420 + rnd.nextGaussian() * 70;
            g.setColor(new Color(40, 45, 35, 90 + rnd.nextInt(120)));
            g.fill(new Ellipse2D.Double(x, y, r, r));
        }
        g.dispose();
        return save(img, dir.resolve(name));
    }

    private static BufferedImage canvas(Color base) {
        BufferedImage img = new BufferedImage(800, 600, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setPaint(new GradientPaint(0, 0, base.brighter(), 800, 600, base.darker()));
        g.fillRect(0, 0, 800, 600);
        g.dispose();
        return img;
    }

    private static Path save(BufferedImage img, Path file) throws IOException {
        ImageIO.write(img, "jpg", file.toFile());
        return file;
    }
}
