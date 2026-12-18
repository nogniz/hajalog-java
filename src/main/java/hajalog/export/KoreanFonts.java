package hajalog.export;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * PDF에 넣을 한글 글꼴(.ttf) 파일을 찾는다.
 * 운영체제마다 기본 한글 글꼴 위치가 달라서 후보 경로를 차례로 확인한다.
 * 시스템 속성 hajalog.font / hajalog.fontBold로 직접 지정할 수도 있다.
 */
public final class KoreanFonts {

    private KoreanFonts() {}

    /** [보통 글꼴, 굵은 글꼴] 후보 */
    private static final String[][] CANDIDATES = {
            {"C:/Windows/Fonts/malgun.ttf", "C:/Windows/Fonts/malgunbd.ttf"},                  // Windows 맑은 고딕
            {"C:/Windows/Fonts/NanumGothic.ttf", "C:/Windows/Fonts/NanumGothicBold.ttf"},
            {"/Library/Fonts/NanumGothic.ttf", "/Library/Fonts/NanumGothicBold.ttf"},           // macOS
            {"/System/Library/Fonts/Supplemental/AppleGothic.ttf", null},
            {"/usr/share/fonts/truetype/nanum/NanumGothic.ttf", "/usr/share/fonts/truetype/nanum/NanumGothicBold.ttf"}, // Linux
    };

    public static Path regular() {
        return find(0);
    }

    /** 굵은 글꼴. 없으면 보통 글꼴을 돌려준다. */
    public static Path bold() {
        Path p = find(1);
        return p != null ? p : regular();
    }

    public static boolean available() {
        return regular() != null;
    }

    private static Path find(int index) {
        String override = System.getProperty(index == 0 ? "hajalog.font" : "hajalog.fontBold");
        List<String> paths = new ArrayList<>();
        if (override != null) paths.add(override);
        for (String[] pair : CANDIDATES) {
            if (pair[index] != null) paths.add(pair[index]);
        }
        for (String p : paths) {
            Path path = Path.of(p);
            if (Files.isRegularFile(path)) return path;
        }
        return null;
    }
}
