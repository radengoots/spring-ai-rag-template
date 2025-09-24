package io.github.radengoots.springai.ragtemplate.tools;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.generation.augmentation.ContextualQueryAugmenter;
import org.springframework.ai.rag.preretrieval.query.expansion.MultiQueryExpander;
import org.springframework.ai.rag.preretrieval.query.transformation.TranslationQueryTransformer;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;

@Component
public class StringResultConverter {
	
	private static Logger log = LoggerFactory.getLogger(StringResultConverter.class);
	
    private final ChatClient.Builder chatClientBuilder;
    private final VectorStore vectorStore;
    
    private static final PromptTemplate MULTI_QUERY_EXPANDER_PROMPT = new PromptTemplate("""
			You are an expert in information retrieval and search optimization.
			
			Your task is to generate {number} different versions of the given query optimized 
			for a vector store/database.
			
			Only generate query variants that are related to the LatentGOLD statistical software package 
			or statistics.
			
			When creating query variants:
			1. Use concise, statement-like forms that highlight the core terminology 
			   (e.g., LatentGOLD features, statistical terms, specific model types).
			2. Explore different phrasings and terminology, including synonyms, abbreviations, 
			   and related statistical concepts.
			3. Cover both supportive and skeptical perspectives by including variants about 
			   feature availability as well as variants about limitations.
			4. Normalize user assumptions into neutral search statements. Avoid yes/no questions.
			5. Do not reinforce unverified claims. Reframe them into fact-seeking statements.
			6. Provide only the query variants, separated by newlines. Do not add explanations 
			   or extra text.
			
			Do not explain your choices or add any other text.
			
			Provide the query variants separated by newlines.
			
			Original query: {query}
			
			Query variants:
			""");
	
	private static final PromptTemplate QUERY_AUGMENTER_PROMPT_TEMPLATE = new PromptTemplate("""
			Context information is below.

			---------------------
			{context}
			---------------------
			
			Given the context information, answer the query. If the context does not fully answer it, you may 
			optionally add information from your prior knowledge — but only if you are confident in its accuracy.

			Follow these rules:

			1. When the answer is supported by the context, answer directly and naturally. Do not mention 
			the context.
			2. Add reference to your answer at the end. IMPORTANT: use metadata from the retrieved documents. 
			file_name (for exampe document.pdf) and/or url is super important reference. Other metadata are nice to have.
			3. If you add information from your prior knowledge, make it explicitly clear. 
			Start the statement with "Based on my prior knowledge…" 
			4. Do not blend prior knowledge and context without clear separation. If both are used, 
			answer the context part first (with references), then add prior knowledge after.
			5. If the answer cannot be confirmed from the context and you are not confident in 
			your prior knowledge, reply with: "I don’t know."
			
			Query: {query}
			
			Answer:
			""");
    
    public StringResultConverter(ChatClient.Builder builder, VectorStore vectorStore) {
    	this.chatClientBuilder = builder;
    	this.vectorStore = vectorStore;
    }
    
    @Tool(description = "Retrieve in-depth, authoritative information from the LatentGOLD documentation. "
    	    + "Use this tool for detailed explanations, technical concepts, or solving complex questions. "
    	    + " If user query is not written in English, you MUST translate it to english."
    	    + "IMPORTANT: Always pass the user query EXACTLY as provided, without rephrasing, summarizing, "
    	    + "or altering it in any way. The method itself will handle expanding the query into multiple "
    	    + "variations for retrieval from the vector database.",
    		returnDirect = true,
    		resultConverter = StringToolCallResultConverter.class)
    String latentGoldDocumentRetriever(@ToolParam(description = "Original or translated to english user prompt") String query) {
    	log.info("Complex retrieval. \n Query: {}", query);
    	return chatClientBuilder.clone().build().prompt()
    			.advisors(
    					RetrievalAugmentationAdvisor.builder()
        					.queryExpander(MultiQueryExpander.builder()
        							.chatClientBuilder(chatClientBuilder.clone())
        							.promptTemplate(MULTI_QUERY_EXPANDER_PROMPT)
        							.numberOfQueries(3)
        							.includeOriginal(false)
        							.build()
        					)
        					.documentRetriever(
        							VectorStoreDocumentRetriever.builder()
        								.vectorStore(vectorStore)
        								.similarityThreshold(0.0d)
        								.topK(4)
        								.build()
        					)
        					.queryAugmenter(
        							ContextualQueryAugmenter.builder()
        								.promptTemplate(QUERY_AUGMENTER_PROMPT_TEMPLATE)
        								.build())
    					.build())
    			.user(query)
    			.call()
    			.content();
    			
    }
    
    @Tool(description = "Translate the user’s LatentGold-related query into English only if it "
    		+ "is written in another language. Do not use this tool if the query is already in English.", 
    		resultConverter = StringToolCallResultConverter.class)
    String englishTranslator(@ToolParam(description = "Original user prompt") String query) {
    	log.info("Translate to english. \n Query: {}", query);
    	var transformer = TranslationQueryTransformer.builder()
    	        .chatClientBuilder(chatClientBuilder.clone())
    	        .targetLanguage("english")
    	        .build();
    	log.info("Translation result {}", transformer.transform(new Query(query)).text());
    	return transformer.transform(new Query(query)).text();
    }

}
