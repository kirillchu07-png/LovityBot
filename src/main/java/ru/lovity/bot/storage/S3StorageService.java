package ru.lovity.bot.storage;

import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

import java.io.File;
import java.time.Duration;

public class S3StorageService {

    private static final String BUCKET = "telegram-photos";

    private final S3Client s3Client;

    public S3StorageService() {
        this.s3Client = S3Config.createS3Client();
    }

    public void uploadPhoto(File file, String key) {

        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(BUCKET)
                .key(key)
                .build();

        s3Client.putObject(request, file.toPath());
    }

    public void deletePhoto(String key) {

        DeleteObjectRequest request = DeleteObjectRequest.builder()
                .bucket(BUCKET)
                .key(key)
                .build();

        s3Client.deleteObject(request);
    }

    public String getPhotoUrl(String key) {

        try (S3Presigner presigner = S3Presigner.builder()
                .endpointOverride(
                        java.net.URI.create(
                                "https://storage.yandexcloud.net"
                        )
                )
                .region(software.amazon.awssdk.regions.Region.of("ru-central1"))
                .credentialsProvider(
                        software.amazon.awssdk.auth.credentials.StaticCredentialsProvider
                                .create(
                                        software.amazon.awssdk.auth.credentials.AwsBasicCredentials.create(
                                                System.getenv("YC_STORAGE_ACCESS_KEY"),
                                                System.getenv("YC_STORAGE_SECRET_KEY")
                                        )
                                )
                )
                .build()) {

            GetObjectRequest getRequest = GetObjectRequest.builder()
                    .bucket(BUCKET)
                    .key(key)
                    .build();

            GetObjectPresignRequest presignRequest =
                    GetObjectPresignRequest.builder()
                            .signatureDuration(Duration.ofMinutes(15))
                            .getObjectRequest(getRequest)
                            .build();

            return presigner.presignGetObject(presignRequest)
                    .url()
                    .toString();
        }
    }
}
