package org.hrdroom.hrdroombackend.service;


import org.hrdroom.hrdroombackend.model.entity.FileMetaData;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface FileService {
    FileMetaData uploadFile(MultipartFile file);
    Resource readFile(String filename);
}
