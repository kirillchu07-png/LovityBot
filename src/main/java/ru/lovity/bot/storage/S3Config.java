package ru.lovity.bot.storage;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;

import java.net.URI;

public class S3Config {

    public static S3Client createS3Client() {

        String accessKey = System.getenv("YC_STORAGE_ACCESS_KEY");
        String secretKey = System.getenv("YC_STORAGE_SECRET_KEY");

        if (accessKey == null || secretKey == null) {
            throw new IllegalStateException(
                    "Не заданы ключи Yandex Object Storage"
            );
        }

        AwsBasicCredentials credentials =
                AwsBasicCredentials.create(accessKey, secretKey);

        return S3Client.builder()
                .endpointOverride(
                        URI.create("https://storage.yandexcloud.net")
                )
                .region(Region.of("ru-central1"))
                .credentialsProvider(
                        StaticCredentialsProvider.create(credentials)
                )
                .build();
    }
}
