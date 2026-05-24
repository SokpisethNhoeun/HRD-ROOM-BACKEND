package org.hrdroom.hrdroombackend.utils;

import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.SneakyThrows;
import org.hrdroom.hrdroombackend.config.AppConfig;
import org.hrdroom.hrdroombackend.exception.ResourceNotFoundException;
import org.hrdroom.hrdroombackend.exception.UnsupportedMediaUploadException;
import org.hrdroom.hrdroombackend.model.entity.FileMetaData;
import org.hrdroom.hrdroombackend.model.enumeration.StorageFolder;
import org.hrdroom.hrdroombackend.model.response.ErrorDetails;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.MimeType;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

import java.awt.*;
import java.io.InputStream;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Setter
public class S3Utils {

    private final S3Client s3Client;

    @Value("${S3_BUCKET_NAME}")
    private String bucketName;

//    private final Set<PageAttributes.MediaType> IMAGE_EXTENSIONS = Set.of("jpg", "jpeg", "png", "gif", "bmp", "webp", "tiff");
    private final Set<MediaType> IMAGE_EXTENSIONS = Set.of(MediaType.IMAGE_GIF, MediaType.IMAGE_JPEG,
                                                           MediaType.IMAGE_PNG, MediaType.valueOf("image/jpg"),
                                                           MediaType.valueOf("image/webp"));

    private void createBucketIfNotExists(String bucketName) {
        if (bucketName == null || bucketName.trim().isEmpty()) {
            throw new IllegalArgumentException("S3 Bucket name is not configured");
        }

        try {
            s3Client.headBucket(HeadBucketRequest.builder().bucket(bucketName).build());
        } catch (NoSuchBucketException e) {
            s3Client.createBucket(CreateBucketRequest.builder().bucket(bucketName).build());
        } catch (S3Exception e) {
            if (e.statusCode() == 404) {
                s3Client.createBucket(CreateBucketRequest.builder().bucket(bucketName).build());
            } else {
                throw e;
            }
        }
    }

    @SneakyThrows
    public FileMetaData uploadFile(MultipartFile file) {
        return uploadFile(StorageFolder.OTHERS, file);
    }

    @SneakyThrows
    public List<FileMetaData> uploadFiles(List<MultipartFile> files) {
        return files.stream().map(this::uploadFile).toList();
    }

    @SneakyThrows
    public FileMetaData uploadFile(StorageFolder storageFolder, MultipartFile file) {

        createBucketIfNotExists(bucketName);

        String originalFileName = file.getOriginalFilename();
        Long fileSize = file.getSize();
        String mimeType = file.getContentType();

        String extension = originalFileName.substring(originalFileName.lastIndexOf("."))
                .replace(".", "");

        if(!isImageFile(extension) && storageFolder == StorageFolder.PROFILES){
           throw new UnsupportedMediaUploadException("Unsupported file type",
                   ErrorDetails.builder()
                           .field(null)
                           .reason(null)
                           .message("This file type is not supported for user profile image")
                           .allowedValues(IMAGE_EXTENSIONS.stream().map(MimeType::getSubtype).toList())
                           .build());
        }

        String uniqueName = UUID.randomUUID() + "." + extension;

        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(uniqueName)
                .contentType(mimeType)
                .build();

        s3Client.putObject(putObjectRequest, RequestBody.fromInputStream(file.getInputStream(), fileSize));

        String fileUrl = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/" + AppConfig.API_VERSION + "/files/" + uniqueName)
                .toUriString();

        return FileMetaData.builder()
                .fileName(originalFileName)
                .resourceUrl(fileUrl)
                .mimeType(mimeType)
                .fileSize(fileSize)
                .build();
    }

    private Boolean isImageFile(String fileExtension){
        return IMAGE_EXTENSIONS.stream().map(MediaType::getSubtype).toList().contains(fileExtension);
    }

    public Resource getFileByFileName(String fileName) {
        try {
            InputStream inputStream = s3Client.getObject(
                    GetObjectRequest.builder()
                            .bucket(bucketName)
                            .key(fileName)
                            .build());
            return new InputStreamResource(inputStream);
        } catch (NoSuchKeyException e) {
            throw new ResourceNotFoundException("This file doesn't exist");
        }
    }
}
