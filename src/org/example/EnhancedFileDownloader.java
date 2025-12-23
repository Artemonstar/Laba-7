//Сделано с помощью ИИ "DeepSeek"
package org.example;

import java.awt.Desktop;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicLong;

public class EnhancedFileDownloader {

    // Константы для оформления
    private static final String RESET = "\u001B[0m";
    private static final String GREEN = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String BLUE = "\u001B[34m";
    private static final String CYAN = "\u001B[36m";
    private static final String PURPLE = "\u001B[35m";
    private static final String RED = "\u001B[31m";
    private static final String BOLD = "\u001B[1m";
    private static final String MAGENTA = "\u001B[35m";

    // Форматтеры
    private static final DecimalFormat SIZE_FORMATTER = new DecimalFormat("#,##0.00");
    private static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern("HH:mm:ss");

    // Переменные для отслеживания прогресса
    private static long totalBytesRead = 0;
    private static long startTime = 0;

    public static void main(String[] args) {
        displayWelcomeBanner();

        // URL для загрузки
        String musicURL = "https://dl3s5.muzika.fun/aHR0cDovL2YubXAzcG9pc2submV0L21wMy8wMDkvNDkzLzkzMi85NDkzOTMyLm1wMw==";
        String imageURL = "https://upload.wikimedia.org/wikipedia/commons/2/2c/Battle_of_Gaugamela%2C_331_BC_-_Opening_movements.png";

        // Директория для сохранения
        String saveDirectory = System.getProperty("user.home") +
                "/Documents/программирование/системное программирование/10 лаба (запуск и скачивание)";

        System.out.println(CYAN + BOLD + "\n══════════════════════════════════════════════════════" + RESET);
        System.out.println(PURPLE + BOLD + "             ПАРАМЕТРЫ ЗАГРУЗКИ                " + RESET);
        System.out.println(CYAN + BOLD + "══════════════════════════════════════════════════════" + RESET);

        displayDownloadPlan(musicURL, imageURL, saveDirectory);

        try {
            // Создаем директорию если её нет
            createDirectoryIfNotExists(saveDirectory);

            System.out.println(CYAN + BOLD + "\n══════════════════════════════════════════════════════" + RESET);
            System.out.println(MAGENTA + BOLD + "           ЗАГРУЗКА МУЗЫКАЛЬНОГО ФАЙЛА            " + RESET);
            System.out.println(CYAN + BOLD + "══════════════════════════════════════════════════════" + RESET);

            startTime = System.currentTimeMillis();
            String musicFilePath = downloadMusicFileNIO(musicURL, saveDirectory);

            System.out.println(CYAN + BOLD + "\n══════════════════════════════════════════════════════" + RESET);
            System.out.println(MAGENTA + BOLD + "           ЗАГРУЗКА ИЗОБРАЖЕНИЯ                " + RESET);
            System.out.println(CYAN + BOLD + "══════════════════════════════════════════════════════" + RESET);

            String imageFilePath = downloadImageFileIO(imageURL, saveDirectory);

            displayFinalSummary(musicFilePath, imageFilePath);

            // Предложение открыть файлы
            askToOpenFiles(musicFilePath, imageFilePath);

        } catch (Exception e) {
            displayErrorMessage("Ошибка выполнения программы", e);
        }

        displayGoodbyeMessage();
    }

    private static void displayWelcomeBanner() {
        System.out.println(GREEN + BOLD);
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║           УМНЫЙ ЗАГРУЗЧИК ФАЙЛОВ С АВТОЗАПУСКОМ            ║");
        System.out.println("║           (Аудио + Изображения + Desktop API)             ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝" + RESET);
        System.out.println(YELLOW + "🎵 Начало работы: " +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss")) + RESET);
    }

    private static void displayDownloadPlan(String musicURL, String imageURL, String saveDir) {
        System.out.println("\n📋 " + BLUE + "План загрузки:" + RESET);
        System.out.println(YELLOW + "   ──────────────────────────────────────" + RESET);
        System.out.println("   📁 Директория сохранения:");
        System.out.println("     " + GREEN + saveDir + RESET);

        System.out.println("\n   🎵 Музыкальный файл:");
        System.out.println("     URL: " + CYAN + truncateString(musicURL, 60) + RESET);
        System.out.println("     Метод: " + PURPLE + "NIO (Files.copy)" + RESET);
        System.out.println("     Действие после загрузки: " + GREEN + "Автозапуск" + RESET);

        System.out.println("\n   🖼️  Изображение:");
        System.out.println("     URL: " + CYAN + truncateString(imageURL, 60) + RESET);
        System.out.println("     Метод: " + PURPLE + "IO (Stream)" + RESET);
        System.out.println("     User-Agent: " + YELLOW + "Имитация браузера" + RESET);
        System.out.println("     Действие после загрузки: " + GREEN + "Автооткрытие" + RESET);
    }

    public static String downloadMusicFileNIO(String fileURL, String saveDirectory) throws IOException {
        System.out.println("\n🎵 " + PURPLE + "Инициализация загрузки аудиофайла..." + RESET);

        URL url = new URL(fileURL);
        String fileName = getFileNameFromURL(url, "audio");
        String filePath = saveDirectory + File.separator + fileName;

        System.out.println("\n📄 " + BLUE + "Информация о файле:" + RESET);
        System.out.println("   • Имя файла: " + CYAN + fileName + RESET);
        System.out.println("   • Тип: " + YELLOW + "MP3 Аудиофайл" + RESET);
        System.out.println("   • Путь сохранения: " + GREEN + filePath + RESET);

        long fileSize = 0;
        try {
            fileSize = url.openConnection().getContentLengthLong();
            System.out.println("   • Размер файла: " + formatFileSize(fileSize));
        } catch (Exception e) {
            System.out.println("   • Размер файла: " + YELLOW + "неизвестен" + RESET);
        }

        System.out.println("\n⏳ " + YELLOW + "Загрузка начата..." + RESET);
        System.out.println("   " + getProgressBar(0));

        long downloadStartTime = System.currentTimeMillis();

        try (InputStream input = url.openStream()) {
            Files.copy(input, Paths.get(filePath), StandardCopyOption.REPLACE_EXISTING);

            // Прогресс завершен
            System.out.println("   " + getProgressBar(100));

            long downloadEndTime = System.currentTimeMillis();
            long downloadTime = downloadEndTime - downloadStartTime;

            File downloadedFile = new File(filePath);
            long actualSize = downloadedFile.length();

            System.out.println("\n✅ " + GREEN + BOLD + "Аудиофайл успешно загружен!" + RESET);
            System.out.println(YELLOW + "   ──────────────────────────────────────" + RESET);
            System.out.println("   • Время загрузки: " + formatTime(downloadTime));
            System.out.println("   • Фактический размер: " + formatFileSize(actualSize));

            if (fileSize > 0 && actualSize == fileSize) {
                System.out.println("   • " + GREEN + "✓ Целостность файла проверена" + RESET);
            }

            System.out.println("\n▶️  " + BLUE + "Попытка воспроизведения аудиофайла..." + RESET);

            // Воспроизведение аудиофайла
            if (Desktop.isDesktopSupported()) {
                Desktop desktop = Desktop.getDesktop();
                if (desktop.isSupported(Desktop.Action.OPEN)) {
                    try {
                        if (downloadedFile.exists()) {
                            desktop.open(downloadedFile);
                            System.out.println("   " + GREEN + "✅ Аудиофайл отправлен в медиаплеер" + RESET);
                        } else {
                            System.out.println("   " + RED + "❌ Файл не найден по указанному пути" + RESET);
                        }
                    } catch (Exception e) {
                        System.out.println("   " + YELLOW + "⚠ Не удалось открыть файл: " + e.getMessage() + RESET);
                    }
                } else {
                    System.out.println("   " + YELLOW + "⚠ Действие OPEN не поддерживается" + RESET);
                }
            } else {
                System.out.println("   " + YELLOW + "⚠ Desktop API не поддерживается" + RESET);
            }

            return filePath;

        } catch (IOException e) {
            System.err.println(RED + "❌ Ошибка загрузки аудиофайла!" + RESET);
            throw e;
        }
    }

    public static String downloadImageFileIO(String fileURL, String saveDirectory) throws IOException {
        System.out.println("\n🖼️  " + PURPLE + "Инициализация загрузки изображения..." + RESET);

        URL url = new URL(fileURL);
        String fileName = getFileNameFromURL(url, "image");
        String filePath = saveDirectory + File.separator + fileName;

        System.out.println("\n📸 " + BLUE + "Информация об изображении:" + RESET);
        System.out.println("   • Имя файла: " + CYAN + fileName + RESET);
        System.out.println("   • Тип: " + YELLOW + "PNG Изображение" + RESET);
        System.out.println("   • Путь сохранения: " + GREEN + filePath + RESET);

        // Настройка соединения для имитации браузера
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestProperty("User-Agent",
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36");
        connection.setRequestProperty("Accept", "image/webp,image/apng,image/*,*/*;q=0.8");
        connection.setRequestProperty("Referer", "https://commons.wikimedia.org/");

        System.out.println("\n🌐 " + BLUE + "Настройки соединения:" + RESET);
        System.out.println("   • User-Agent: " + YELLOW + "Chrome 91.0.4472.124" + RESET);
        System.out.println("   • Referer: " + YELLOW + "Wikimedia Commons" + RESET);

        System.out.println("\n⏳ " + YELLOW + "Установка соединения..." + RESET);

        int responseCode = connection.getResponseCode();

        System.out.println("   • Код ответа: " +
                (responseCode == HttpURLConnection.HTTP_OK ? GREEN + responseCode + " (OK)" :
                        RED + responseCode + " (Ошибка)") + RESET);

        if (responseCode == HttpURLConnection.HTTP_OK) {
            long contentLength = connection.getContentLengthLong();
            System.out.println("   • Размер изображения: " + formatFileSize(contentLength));

            System.out.println("\n⏳ " + YELLOW + "Загрузка начата..." + RESET);
            System.out.println("   " + getProgressBar(0));

            long downloadStartTime = System.currentTimeMillis();

            try (InputStream input = connection.getInputStream();
                 FileOutputStream output = new FileOutputStream(filePath)) {

                byte[] buffer = new byte[4096];
                int bytesRead;
                totalBytesRead = 0;
                long lastUpdateTime = System.currentTimeMillis();

                while ((bytesRead = input.read(buffer)) != -1) {
                    output.write(buffer, 0, bytesRead);
                    totalBytesRead += bytesRead;

                    // Обновляем прогресс каждые 500мс
                    long currentTime = System.currentTimeMillis();
                    if (currentTime - lastUpdateTime > 500) {
                        if (contentLength > 0) {
                            int progress = (int) ((totalBytesRead * 100) / contentLength);
                            System.out.println("   " + getProgressBar(progress));
                        }
                        lastUpdateTime = currentTime;
                    }
                }

                // Последнее обновление прогресса
                System.out.println("   " + getProgressBar(100));

                long downloadEndTime = System.currentTimeMillis();
                long downloadTime = downloadEndTime - downloadStartTime;

                File downloadedFile = new File(filePath);
                long actualSize = downloadedFile.length();

                System.out.println("\n✅ " + GREEN + BOLD + "Изображение успешно загружено!" + RESET);
                System.out.println(YELLOW + "   ──────────────────────────────────────" + RESET);
                System.out.println("   • Время загрузки: " + formatTime(downloadTime));
                System.out.println("   • Скорость: " + calculateSpeed(actualSize, downloadTime));
                System.out.println("   • Фактический размер: " + formatFileSize(actualSize));

                System.out.println("\n👁️  " + BLUE + "Попытка открытия изображения..." + RESET);

                // Открытие изображения
                if (Desktop.isDesktopSupported()) {
                    try {
                        Desktop.getDesktop().open(downloadedFile);
                        System.out.println("   " + GREEN + "✅ Изображение отправлено в программу просмотра" + RESET);
                    } catch (Exception e) {
                        System.out.println("   " + YELLOW + "⚠ Не удалось открыть изображение: " + e.getMessage() + RESET);
                    }
                } else {
                    System.out.println("   " + YELLOW + "⚠ Desktop API не поддерживается" + RESET);
                }

                return filePath;

            }
        } else {
            System.out.println(RED + "❌ Ошибка: сервер вернул код " + responseCode + RESET);
            throw new IOException("HTTP код ошибки: " + responseCode);
        }
    }

    private static String getFileNameFromURL(URL url, String fileType) {
        String path = url.getPath();
        String fileName = path.substring(path.lastIndexOf('/') + 1);

        // Улучшенная логика именования файлов
        if (fileName.length() > 50 || !fileName.contains(".")) {
            switch (fileType) {
                case "audio":
                    return "downloaded_music_" + System.currentTimeMillis() + ".mp3";
                case "image":
                    return "downloaded_image_" + System.currentTimeMillis() + ".png";
                default:
                    return "downloaded_file_" + System.currentTimeMillis();
            }
        }

        // Очистка имени файла от нежелательных символов
        fileName = fileName.replaceAll("[^a-zA-Z0-9._-]", "_");
        return fileName;
    }

    private static void createDirectoryIfNotExists(String dirPath) {
        File directory = new File(dirPath);
        if (!directory.exists()) {
            System.out.println("\n📁 " + BLUE + "Создание директории..." + RESET);
            if (directory.mkdirs()) {
                System.out.println("   ✅ " + GREEN + "Директория создана: " + dirPath + RESET);
            } else {
                System.out.println("   ❌ " + RED + "Не удалось создать директорию!" + RESET);
            }
        } else {
            System.out.println("\n📁 " + GREEN + "Директория уже существует: " + dirPath + RESET);
        }
    }

    private static void displayFinalSummary(String musicPath, String imagePath) {
        long endTime = System.currentTimeMillis();
        long totalTime = endTime - startTime;

        System.out.println(CYAN + BOLD + "\n══════════════════════════════════════════════════════" + RESET);
        System.out.println(PURPLE + BOLD + "               ИТОГИ РАБОТЫ                 " + RESET);
        System.out.println(CYAN + BOLD + "══════════════════════════════════════════════════════" + RESET);

        System.out.println("\n📊 " + BLUE + "Сводка по загрузкам:" + RESET);
        System.out.println(YELLOW + "   ──────────────────────────────────────" + RESET);

        System.out.println("\n   🎵 Музыкальный файл:");
        displayFileInfo(musicPath);

        System.out.println("\n   🖼️  Изображение:");
        displayFileInfo(imagePath);

        System.out.println("\n   ⏱️  Общая статистика:");
        System.out.println("     • Общее время выполнения: " + formatTime(totalTime));
        System.out.println("     • Завершено: " + GREEN + LocalDateTime.now().format(TIME_FORMATTER) + RESET);
        System.out.println("     • Статус: " + GREEN + "УСПЕШНО" + RESET);
    }

    private static void displayFileInfo(String filePath) {
        File file = new File(filePath);
        if (file.exists()) {
            System.out.println("     ✓ " + file.getName() + " (" + formatFileSize(file.length()) + ")");
            System.out.println("       " + CYAN + file.getParent() + RESET);
        } else {
            System.out.println("     ✗ Файл не найден: " + filePath);
        }
    }

    private static void askToOpenFiles(String musicPath, String imagePath) {
        System.out.println(CYAN + BOLD + "\n══════════════════════════════════════════════════════" + RESET);
        System.out.println(YELLOW + BOLD + "           ДОПОЛНИТЕЛЬНЫЕ ОПЦИИ                " + RESET);
        System.out.println(CYAN + BOLD + "══════════════════════════════════════════════════════" + RESET);

        System.out.println("\n❓ " + BLUE + "Хотите открыть загруженные файлы?" + RESET);
        System.out.println("   1. Открыть оба файла");
        System.out.println("   2. Только аудиофайл");
        System.out.println("   3. Только изображение");
        System.out.println("   4. Ничего не открывать");
        System.out.print(YELLOW + "   Выберите опцию (1-4): " + RESET);

        try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
            String choice = reader.readLine().trim();

            if (Desktop.isDesktopSupported()) {
                Desktop desktop = Desktop.getDesktop();

                switch (choice) {
                    case "1":
                        openFile(musicPath, desktop, "аудиофайл");
                        openFile(imagePath, desktop, "изображение");
                        break;
                    case "2":
                        openFile(musicPath, desktop, "аудиофайл");
                        break;
                    case "3":
                        openFile(imagePath, desktop, "изображение");
                        break;
                    case "4":
                        System.out.println("\n👌 " + GREEN + "Файлы не будут открыты." + RESET);
                        break;
                    default:
                        System.out.println(RED + "   Неверный выбор, файлы не будут открыты." + RESET);
                }
            } else {
                System.out.println(YELLOW + "   Desktop API не поддерживается на этой системе." + RESET);
            }

        } catch (Exception e) {
            System.out.println(RED + "   Ошибка чтения ввода: " + e.getMessage() + RESET);
        }
    }

    private static void openFile(String filePath, Desktop desktop, String fileType) {
        File file = new File(filePath);
        if (file.exists()) {
            try {
                desktop.open(file);
                System.out.println("   ✅ " + fileType + " открыт: " + file.getName());
            } catch (Exception e) {
                System.out.println("   ❌ Не удалось открыть " + fileType + ": " + e.getMessage());
            }
        } else {
            System.out.println("   ⚠ " + fileType + " не найден: " + filePath);
        }
    }

    private static void displayErrorMessage(String message, Exception e) {
        System.out.println("\n" + RED + BOLD + "══════════════════════════════════════════════════════" + RESET);
        System.out.println(RED + BOLD + "                    ОШИБКА                      " + RESET);
        System.out.println(RED + BOLD + "══════════════════════════════════════════════════════" + RESET);
        System.out.println("\n💥 " + RED + message + RESET);
        System.out.println(YELLOW + "   Причина: " + e.getMessage() + RESET);
    }

    private static void displayGoodbyeMessage() {
        System.out.println(CYAN + BOLD + "\n══════════════════════════════════════════════════════" + RESET);
        System.out.println(GREEN + BOLD + "         ПРОГРАММА УСПЕШНО ЗАВЕРШЕНА           " + RESET);
        System.out.println(CYAN + BOLD + "══════════════════════════════════════════════════════" + RESET);
        System.out.println(YELLOW + "🎵 Время окончания: " +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss")) + RESET);
        System.out.println("\n" + PURPLE + "Спасибо за использование умного загрузчика! 🚀" + RESET);
    }

    // Вспомогательные методы
    private static String formatFileSize(long bytes) {
        if (bytes < 1024) {
            return bytes + " байт";
        } else if (bytes < 1024 * 1024) {
            return SIZE_FORMATTER.format(bytes / 1024.0) + " КБ";
        } else if (bytes < 1024 * 1024 * 1024) {
            return SIZE_FORMATTER.format(bytes / (1024.0 * 1024.0)) + " МБ";
        } else {
            return SIZE_FORMATTER.format(bytes / (1024.0 * 1024.0 * 1024.0)) + " ГБ";
        }
    }

    private static String formatTime(long millis) {
        if (millis < 1000) {
            return millis + " мс";
        } else if (millis < 60000) {
            return SIZE_FORMATTER.format(millis / 1000.0) + " сек";
        } else {
            long minutes = millis / 60000;
            long seconds = (millis % 60000) / 1000;
            return minutes + " мин " + seconds + " сек";
        }
    }

    private static String calculateSpeed(long bytes, long millis) {
        if (millis == 0) return "∞";
        double seconds = millis / 1000.0;
        double speed = bytes / seconds;

        if (speed < 1024) {
            return SIZE_FORMATTER.format(speed) + " Б/с";
        } else if (speed < 1024 * 1024) {
            return SIZE_FORMATTER.format(speed / 1024.0) + " КБ/с";
        } else {
            return SIZE_FORMATTER.format(speed / (1024.0 * 1024.0)) + " МБ/с";
        }
    }

    private static String getProgressBar(int percentage) {
        int bars = percentage / 2;
        StringBuilder progressBar = new StringBuilder();
        progressBar.append("[");

        String color = percentage < 50 ? YELLOW : percentage < 90 ? BLUE : GREEN;

        for (int i = 0; i < 50; i++) {
            if (i < bars) {
                progressBar.append(color).append("█");
            } else {
                progressBar.append(RESET).append("░");
            }
        }

        progressBar.append(RESET).append("] ");
        progressBar.append(color).append(String.format("%3d", percentage)).append("%").append(RESET);

        return progressBar.toString();
    }

    private static String truncateString(String str, int maxLength) {
        if (str.length() <= maxLength) return str;
        return str.substring(0, maxLength - 3) + "...";
    }
}