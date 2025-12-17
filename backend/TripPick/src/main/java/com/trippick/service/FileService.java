package com.trippick.service;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileService {
	
	@Value("${file.upload-dir}")
	private String uploadDir;
	
	public String storeFile(MultipartFile file) throws IOException {
		// 파일명 중복 방지 (UUID 사용)
		String originalFilename = file.getOriginalFilename();
		String storeFilename = UUID.randomUUID() + "_" + originalFilename;
		
		// 파일 저장 (디렉토리 없으면 생성)
		File directory = new File(uploadDir);
		if (!directory.exists()) {
			directory.mkdirs();
		}
		
		file.transferTo(new File(uploadDir + storeFilename));
		
		// 접근 URL 반환 (예: /uploads/파일명)
		return "/uploads/" + storeFilename;
	}
}
