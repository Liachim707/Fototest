import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.FileDownloadMode;
import com.codeborne.selenide.SelenideElement;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.*;
import static org.junit.jupiter.api.Assertions.*;

public class FileDownloadTest {

    private static final Path DOWNLOAD_DIR =
            Path.of("downloads");
    private Path downloadedFile;

    @BeforeAll
    static void setUp() throws IOException {
        Configuration.browser = "chrome";
        Configuration.downloadsFolder = DOWNLOAD_DIR.toString();
        Configuration.timeout = 190000;
        Configuration.pageLoadStrategy = "eager";

        Files.createDirectories(DOWNLOAD_DIR);
    }

    @Test
    void uploadDownloadAndCheckPng() throws IOException {

        // Указываем режим скачивания файлов
        Configuration.fileDownload = FileDownloadMode.FOLDER;

        // Указываем директорию для сохранения скачанных файлов
        Configuration.downloadsFolder = "src/test/resources";

        // Исходный файл
        Path originalFile =
                Path.of("src/test/resources/test-image.png");

        // Открываем страницу с формой загрузки файла
        open("https://www.resizepixel.com/");

        // Находим элемент <input type="file"> по его атрибуту name
        $("input[name='imageFile']");

        // Загружаем файл, указывая абсолютный путь к файлу
        $("input[type='file']")
                .uploadFile(originalFile.toFile());

        // Кликнуть по кнопке "Перейти к скачиванию"
        $$("a, button")
                .filterBy(text("Перейти к Скачиванию"))
                .first()
                .click();

        // Кликнуть по кнопке "Скачать Изображение"
        File downloaded = $(byText("Скачать Изображение")).download();

        // Проверяем, что файл успешно скачался
        assertNotNull(downloaded, "Файл не был скачан");

        // Проверяем, что скачанный файл существует
        assertTrue(
                downloaded.exists(),
                "Скачанный файл не существует"
        );

        // Проверяем, что файл не пустой
        assertTrue(
                downloaded.length() > 0,
                "Скачанный файл пустой"
        );
    }
}
