package org.hrdroom.hrdroombackend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.hrdroom.hrdroombackend.config.AppConfig;
import org.hrdroom.hrdroombackend.model.entity.FileMetaData;
import org.springframework.core.io.Resource;
import org.hrdroom.hrdroombackend.model.response.ApiResponse;
import org.hrdroom.hrdroombackend.service.FileService;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/" + AppConfig.API_VERSION + "/files")
@Tag(name = "File Controller")
public class FileController {

    private final FileService fileService;

    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Upload file")
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<FileMetaData>> uploadFile(@RequestParam("file") MultipartFile file) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success("File uploaded successfully", fileService.uploadFile(file)));
    }

    @SneakyThrows
    @Operation(summary = "Read file")
    @GetMapping("/{filename}")
    public ResponseEntity<Resource> readFile(@PathVariable String filename, HttpServletRequest request) {
        Resource resource = fileService.readFile(filename);

        String contentType = request.getServletContext().getMimeType(filename);

        if (contentType == null) contentType = "application/octet-stream";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, contentType)
                .body(resource);
    }
}
