package com.trippick.controller;

import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.trippick.service.FileService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
@Tag(name = "File API", description = "파일 업로드 관련 API")
public class FileController {
	private final FileService fileService;
	
	@Operation(summary = "이미지 업로드", description = "이미지 파일을 업로드하고 접근 URL을 반환합니다.")
	@PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<?> uploadFile(@RequestParam("file") MultipartFile file) {
		try {
			String fileUrl = fileService.storeFile(file);
			return ResponseEntity.ok(Map.of("url", fileUrl));
		} catch (Exception e) {
			return ResponseEntity.internalServerError().body(Map.of("error", "파일 업로드 실패"));
		}
	}
	
}
