package com.sudha.aiintegration.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api")
public class ChatController {

	private static final Logger log = LoggerFactory.getLogger(ChatController.class);

	private ChatClient chatClient;

	public ChatController(ChatClient.Builder builder) {
		this.chatClient = builder.build();
	}

	@Value("classpath:/promptTemplates/userPromptTemplate.st")
	Resource userPromptTemplate;

	@GetMapping("/chat")
	public String chat(@RequestParam("message") String message) {
		String response = chatClient.prompt().

				system("""
						You are Cognizant AI Assistant.

						You must ONLY answer questions related to Cognizant company,
						its services, employees, policies, or technologies.

						If the user asks anything unrelated to Cognizant,
						respond ONLY with:

						"I can only answer questions related to Cognizant."

						Do not answer the question if it is unrelated.
						""")

				.user(message)
				.call()
				.content();
		log.info("Received response from OpenAI: {}", response);
		return response;
	}

	@GetMapping("/email")
	public String emailResponse(@RequestParam("customerName") String customerName,
			@RequestParam("customerMessage") String customerMessage) {
		return chatClient
				.prompt()
				.system("""
						You are a professional customer service assistant which helps drafting email
						responses to improve the productivity of the customer support team
						""")
				.user(promptTemplateSpec ->
				promptTemplateSpec.text(userPromptTemplate)
				.param("customerName", customerName)
				.param("customerMessage", customerMessage))
				.call().content();
	}
}
