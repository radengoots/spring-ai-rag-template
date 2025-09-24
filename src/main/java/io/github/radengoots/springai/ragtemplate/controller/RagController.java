package io.github.radengoots.springai.ragtemplate.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.github.radengoots.springai.ragtemplate.endpoint.RagEndpoint;
import reactor.core.publisher.Flux;

@RestController
public class RagController {
	
	private final RagEndpoint ragVectorStoreService;
	private static final String DEFAULT_CONVERSATION_ID = "007";
	
	public RagController (RagEndpoint ragVectorStoreService) {
		this.ragVectorStoreService = ragVectorStoreService;
	}
	
	@GetMapping("/bot")
	public String chat(@RequestParam String message) {
		return ragVectorStoreService.chat(message);
	}
	
	@GetMapping("/bot/routing")
	public String botWithTools(@RequestParam String message) {
		return ragVectorStoreService.chatWithTools(message, DEFAULT_CONVERSATION_ID, null);
	}
	
	@GetMapping("/bot/routing/stream")
	public Flux<String> botWithToolsStreaming(@RequestParam String message) {
		return ragVectorStoreService.streamWithTools(message, DEFAULT_CONVERSATION_ID);
	}
	
}
