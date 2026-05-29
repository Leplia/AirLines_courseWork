package com.courcach.Server.Services.Admin.Responce;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

public class NotificationResponse {
    public void saveNotification(String notification) {
        Path filePath = Paths.get("src/main/java/com/courcach/Server/Services/Client/ClientResponse/Announcement.txt");
        try {
            // Создаем директорию, если не существует
            if (!Files.exists(filePath.getParent())) {
                Files.createDirectories(filePath.getParent());
            }

            // Полностью перезаписываем файл
            Files.writeString(
                    filePath,
                    notification.trim(),
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.WRITE
            );

        } catch (IOException e) {
            System.err.println("Ошибка сохранения уведомления: " + e.getMessage());
            throw new RuntimeException("Не удалось сохранить уведомление", e);
        }
    }

    public String getNotification() {
        Path filePath = Paths.get("src/main/java/com/courcach/Server/Services/Client/ClientResponse/Announcement.txt");
        String notification = "";

        try {
            if (Files.exists(filePath) && Files.isReadable(filePath)) {
                notification = Files.readString(filePath).trim();
            }
        } catch (IOException e) {
            System.err.println("Ошибка чтения уведомления: " + e.getMessage());
        }
        return notification;
    }
}
