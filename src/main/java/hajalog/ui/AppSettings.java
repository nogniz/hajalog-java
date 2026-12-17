package hajalog.ui;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** 방 이름 같은 간단한 설정을 settings.properties 파일에 저장한다 */
public class AppSettings {

    private final Path file;
    private final Properties props = new Properties();

    public AppSettings(Path baseDir) {
        this.file = baseDir.resolve("settings.properties");
        if (Files.exists(file)) {
            try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                props.load(r);
            } catch (IOException ignored) {
                // 설정을 못 읽으면 기본값으로 시작한다
            }
        }
    }

    public String getRoomName() {
        return props.getProperty("roomName", "");
    }

    public void setRoomName(String roomName) {
        props.setProperty("roomName", roomName == null ? "" : roomName.trim());
        save();
    }

    private void save() {
        try (Writer w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            props.store(w, "hajalog settings");
        } catch (IOException ignored) {
            // 설정 저장 실패는 기록에 영향을 주지 않으므로 넘어간다
        }
    }
}
