package com.sudha.aiintegration.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api")
public class PromptStuffingController {

	private static final Logger log = LoggerFactory.getLogger(PromptStuffingController.class);

	private ChatClient chatClient;

	public PromptStuffingController(ChatClient.Builder builder) {
		this.chatClient = builder.build();
	}

	@Value("classpath:/promptTemplates/systemPromptTemplate.st")
	Resource systemPromptTemplate;

	
	@GetMapping("/prompt-stuffing")
	public String emailResponse(
			@RequestParam("message") String message) {
		return chatClient
				.prompt().advisors(new SimpleLoggerAdvisor())
				.system(systemPromptTemplate)
				.user(message)
				.call().content();
	}
}
