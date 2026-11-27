import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.FileDownloadMode;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;
import static org.junit.jupiter.api.Assertions.*;

class FileDownloadTest {

    private static final Path DOWNLOAD_DIR = Path.of("target", "downloads");
    private static final Path ORIGINAL_FILE =
            Path.of("src", "test", "resources", "test-image.png");

    @BeforeAll
    static void setUp() throws IOException {
        Configuration.browser = "chrome";
        Configuration.timeout = 190000;
        Configuration.pageLoadStrategy = "eager";
        Configuration.fileDownload = FileDownloadMode.FOLDER;
        Configuration.downloadsFolder = DOWNLOAD_DIR.toAbsolutePath().toString();

        Files.createDirectories(DOWNLOAD_DIR);
        try (var files = Files.list(DOWNLOAD_DIR)) {
            files.forEach(path -> {
                try {
                    Files.deleteIfExists(path);
                } catch (IOException e) {
                    throw new RuntimeException("Не удалось очистить папку загрузок: " + path, e);
                }
            });
        }

        assertTrue(Files.isRegularFile(ORIGINAL_FILE),
                "Исходное изображение не найдено: " + ORIGINAL_FILE);
    }

    @Test
    @DisplayName("Загрузка PNG на ResizePixel, скачивание и проверка содержимого")
    void uploadDownloadAndCheckPng() throws IOException {
        open("https://www.resizepixel.com/");

        $("input[name='imageFile']").uploadFile(ORIGINAL_FILE.toAbsolutePath().toFile());

        $(byText("Перейти к Скачиванию")).click();

        File downloaded = $(byText("Скачать Изображение")).download();

        assertNotNull(downloaded, "Selenide не вернул скачанный файл");
        assertTrue(downloaded.isFile(), "Скачанный файл не существует");
        assertTrue(downloaded.length() > 0, "Скачанный файл пустой");

        byte[] signature = new byte[8];
        try (var input = Files.newInputStream(downloaded.toPath())) {
            assertEquals(8, input.read(signature), "Не удалось прочитать заголовок файла");
        }
        byte[] pngSignature = {
                (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A
        };
        assertTrue(Arrays.equals(pngSignature, signature),
                "Скачанный файл не имеет сигнатуру PNG");

        BufferedImage image = ImageIO.read(downloaded);
        assertNotNull(image, "Не удалось прочитать содержимое PNG-изображения");
        assertTrue(image.getWidth() > 0, "Ширина изображения должна быть больше нуля");
        assertTrue(image.getHeight() > 0, "Высота изображения должна быть больше нуля");
    }
}
