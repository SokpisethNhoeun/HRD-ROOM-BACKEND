package org.hrdroom.hrdroombackend.service.impl;

import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.model.entity.FileMetaData;
import org.hrdroom.hrdroombackend.service.FileService;
import org.hrdroom.hrdroombackend.utils.S3Utils;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    private final S3Utils s3Utils;

    @Override
    public FileMetaData uploadFile(MultipartFile file) {
        return s3Utils.uploadFile(file);
    }

    @Override
    public Resource readFile(String filename) {
        return s3Utils.getFileByFileName(filename);
    }
}
