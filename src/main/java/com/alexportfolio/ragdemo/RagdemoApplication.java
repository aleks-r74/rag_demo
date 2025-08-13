package com.alexportfolio.ragdemo;

import com.alexportfolio.service.ContextRetriever;
import com.alexportfolio.service.DocumentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.event.EventListener;

@SpringBootApplication
@ComponentScan({"com.alexportfolio"})
public class RagdemoApplication {
	@Autowired
	DocumentService documentService;

	public static void main(String[] args) {
		SpringApplication.run(RagdemoApplication.class, args);
	}

	@EventListener(ApplicationReadyEvent.class)
	void run(){
		documentService.updateStore();
	}
}
