package com.trippick.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.trippick.service.TourApiService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
	
	private final TourApiService tourApiService;
	
	@Override
	public void run(String... args) throws Exception {
		// 서버 시작 시 실행
//		tourApiService.fetchAndSaveAttractions();
	}
}
