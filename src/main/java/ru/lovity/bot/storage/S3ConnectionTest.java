package ru.lovity.bot.storage;

import software.amazon.awssdk.services.s3.model.HeadBucketRequest;

public class S3ConnectionTest {

    public static void main(String[] args) {

        try (var client = S3Config.createS3Client()) {

            client.headBucket(HeadBucketRequest.builder()
                    .bucket("telegram-photos")
                    .build());

            System.out.println("Успешное подключение к Yandex Object Storage!");

        } catch (Exception e) {
            System.out.println("Ошибка подключения:");
            e.printStackTrace();
        }
    }
}
