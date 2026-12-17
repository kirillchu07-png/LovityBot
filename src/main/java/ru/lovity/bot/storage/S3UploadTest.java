
package ru.lovity.bot.storage;

import java.io.File;

public class S3UploadTest {

    public static void main(String[] args) {

        S3StorageService storage = new S3StorageService();

        File photo = new File("test-photo.jpg");

        if (!photo.exists()) {
            System.out.println("Файл test-photo.jpg не найден!");
            return;
        }

        String key = "test/" + photo.getName();

        try {
            storage.uploadPhoto(photo, key);

            System.out.println("Фотография успешно загружена!");
            System.out.println("Ключ: " + key);

            String url = storage.getPhotoUrl(key);

            System.out.println("Временная ссылка: " + url);

        } catch (Exception e) {
            System.out.println("Ошибка загрузки:");
            e.printStackTrace();
        }
    }
}
