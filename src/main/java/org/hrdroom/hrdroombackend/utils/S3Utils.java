package org.hrdroom.hrdroombackend.utils;

import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.SneakyThrows;
import org.hrdroom.hrdroombackend.exception.BadRequestException;
import org.hrdroom.hrdroombackend.exception.ResourceNotFoundException;
import org.hrdroom.hrdroombackend.exception.UnsupportedMediaUploadException;
import org.hrdroom.hrdroombackend.model.entity.FileMetaData;
import org.hrdroom.hrdroombackend.model.enumeration.StorageFolder;
import org.hrdroom.hrdroombackend.model.response.ErrorDetails;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

import java.io.InputStream;
import java.util.ArrayList;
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

    private final Set<String> IMAGE_EXTENSIONS = Set.of("jpg", "jpeg", "png", "gif", "bmp", "webp", "tiff");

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
        return uploadFile(null, file);
    }

    @SneakyThrows
    public List<FileMetaData> uploadFiles(List<MultipartFile> files) {
        return files.stream().map(this::uploadFile).toList();
    }

    @SneakyThrows
    public FileMetaData uploadFile(StorageFolder folder, MultipartFile file) {

        createBucketIfNotExists(bucketName);

        String originalFileName = file.getOriginalFilename();
        Long fileSize = file.getSize();
        String mimeType = file.getContentType();

        String extension = originalFileName.substring(originalFileName.lastIndexOf("."));

        if(!isImageFile(extension) && folder == StorageFolder.PROFILES){
           throw new UnsupportedMediaUploadException("Unsupported file type",
                   ErrorDetails.builder()
                           .field(null)
                           .reason(null)
                           .message("This file type is not supported for user profile image")
                           .allowedValues(IMAGE_EXTENSIONS.stream().toList())
                           .build());
        }

        String uniqueName = folder.getPath() + "/" + UUID.randomUUID() + extension;

        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(uniqueName)
                .contentType(mimeType)
                .build();

        s3Client.putObject(putObjectRequest, RequestBody.fromInputStream(file.getInputStream(), fileSize));

        String fileUrl = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/files/" + uniqueName)
                .toUriString();

        return FileMetaData.builder()
                .fileName(originalFileName)
                .resourceUrl(fileUrl)
                .mimeType(mimeType)
                .fileSize(fileSize)
                .build();
    }

    private Boolean isImageFile(String fileExtension){
        return IMAGE_EXTENSIONS.contains(fileExtension);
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
            throw new ResourceNotFoundException("File '" + fileName + "' not found in S3 bucket");
        }
    }
}
