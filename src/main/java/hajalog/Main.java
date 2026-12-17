package hajalog;

import hajalog.storage.RecordRepository;
import hajalog.ui.AppSettings;
import hajalog.ui.MainFrame;
import hajalog.ui.Theme;

import javax.swing.*;
import java.io.IOException;
import java.nio.file.Path;

/** 하자로그 실행 파일. 기록은 실행 폴더의 hajalog-data에 저장된다. */
public class Main {

    public static void main(String[] args) {
        Theme.install();
        SwingUtilities.invokeLater(() -> {
            try {
                RecordRepository repo = new RecordRepository(Path.of("hajalog-data"));
                repo.loadAll();
                AppSettings settings = new AppSettings(repo.getBaseDir());
                new MainFrame(repo, settings).setVisible(true);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null, "기록 폴더를 열 수 없어요.\n" + e.getMessage(),
                        "하자로그", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
