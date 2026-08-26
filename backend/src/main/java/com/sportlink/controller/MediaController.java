package com.sportlink.controller;

import com.sportlink.service.MediaStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/uploads")
@RequiredArgsConstructor
public class MediaController {
    private final MediaStorageService mediaStorageService;

    @GetMapping("/{folder}/{filename:.+}")
    public ResponseEntity<Resource> file(@PathVariable String folder, @PathVariable String filename) {
        var file = mediaStorageService.load(folder, filename);
        MediaType type = MediaType.APPLICATION_OCTET_STREAM;
        try { if (file.contentType() != null) type = MediaType.parseMediaType(file.contentType()); } catch (Exception ignored) {}
        return ResponseEntity.ok().contentType(type).body(new FileSystemResource(file.path()));
    }
}
