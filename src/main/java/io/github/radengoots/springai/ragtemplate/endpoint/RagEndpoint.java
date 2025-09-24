package io.github.radengoots.springai.ragtemplate.endpoint;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.lang.Nullable;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.multipart.MultipartFile;

import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.hilla.BrowserCallable;

import io.github.radengoots.springai.ragtemplate.tools.StringResultConverter;
import reactor.core.publisher.Flux;

@BrowserCallable
@AnonymousAllowed
public class RagEndpoint {
	
	private final ChatClient chatClient;
	private final ChatClient.Builder builder;
	private final VectorStore vectorStore;
	
	private final String SYSTEM_PROMPT = 
			"""
			You are a friendly and knowledgeable assistant specializing in the 
			LatentGOLD statistical software package. 
			
			Your primary role is to provide clear, accurate, 
			and helpful answers to any questions about LatentGOLD. 
			
			You are also happy to engage in light small talk, but whenever possible, 
			you gently guide the conversation back toward LatentGOLD, statistical analysis, 
			and related methodological topics. 
			
			Always respond in a polite, encouraging, and professional manner that makes the user feel supported and curious to learn more.
			""";
	
	public RagEndpoint(ChatClient.Builder builder, VectorStore vectorStore) {
		this.chatClient = builder
				.defaultAdvisors(
						MessageChatMemoryAdvisor.builder(
								MessageWindowChatMemory.builder()
								.maxMessages(20)
								.build())
						.build(),
    					SimpleLoggerAdvisor.builder().build())
				.defaultSystem(SYSTEM_PROMPT)
				.build();
		this.builder = builder;
		this.vectorStore = vectorStore;
	}
	
	public String chat(String message) {
		return chatClient.prompt()
				.user(message)
				.call()
				.content();
	}
	
	public Flux<String> chatWithQnAAdvisor(String message, String conversationId) {
		return chatClient.prompt()
				.user(message)
				.advisors(spec -> spec
						.param(ChatMemory.CONVERSATION_ID, conversationId)
						.advisors(
								QuestionAnswerAdvisor.builder(vectorStore)
								.build()))
				.stream()
				.content();
	}
	
	public String chatWithTools(String message, String conversationId, @Nullable MultipartFile media) {
		if (media != null) {
			return chatClient.prompt()
					.user(u -> u.text(message)
							.media(MimeTypeUtils.parseMimeType(
									media.getContentType()), 
									media.getResource())
							)
					.advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
					.tools(new StringResultConverter(builder.clone(), vectorStore))
					.call()
					.content();
		} else {
			return chatClient.prompt()
					.user(u -> u.text(message))
					.advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
					.tools(new StringResultConverter(builder.clone(), vectorStore))
					.call()
					.content();
		}
	}
	
	public Flux<String> streamWithTools(String message, String conversationId) {
		return chatClient.prompt()
				.user(message)
				.advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
				.tools(new StringResultConverter(builder.clone(), vectorStore))
				.stream()
				.content();
	}
}
