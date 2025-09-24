package io.github.radengoots.springai.ragtemplate.service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.jsoup.JsoupDocumentReader;
import org.springframework.ai.reader.jsoup.config.JsoupDocumentReaderConfig;
import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;

import io.github.radengoots.springai.ragtemplate.model.DocumentMetadata;
import io.github.radengoots.springai.ragtemplate.repository.DocumentMetadataRepository;
import io.github.radengoots.springai.ragtemplate.util.HashUtil;

@Service
public class HtmlIngestionService {

	private static Logger log = LoggerFactory.getLogger(HtmlIngestionService.class);

	private final JsoupDocumentReaderConfig readerConfig = JsoupDocumentReaderConfig.builder()
			.selector("#content .entry-content, #content article, #content .post-content, #content .article-body")
			.charset("UTF-8")
			.metadataTags(List.of("title", "author", "date"))
			.build();

	private final VectorStore vectorStore;
	private final DocumentMetadataRepository documentMetadataRepository;

	private static List<String> loadUrls(String resourceName) {
		try (BufferedReader reader = new BufferedReader(
				new InputStreamReader(new ClassPathResource(resourceName).getInputStream()))) {
			return reader.lines().filter(line -> !line.isBlank() && !line.startsWith("#")) // allow comments
					.collect(Collectors.toList());
		} catch (Exception e) {
			throw new RuntimeException("Failed to load URLs from resource: " + resourceName, e);
		}
	}

	public HtmlIngestionService(DocumentMetadataRepository documentMetadataRepository, VectorStore vectorStore) {
		this.documentMetadataRepository = documentMetadataRepository;
		this.vectorStore = vectorStore;
	}

	public void processAllHtmls() {
		List<String> urls = loadUrls("urls.txt");

		urls.forEach(this::processSingleHtml);
	}
	
	public void processSingleHtml(String url) {
		try {
			List<Document> docs = parseAndEnrichHtml(url);

			String htmlHash = HashUtil.sha256(docs.getFirst().getText());
			if (documentMetadataRepository.existsByFileHash(htmlHash)) {
				log.info("Skipping {}, already ingested", url);
				return;
			}

			cleanupOldDocuments(docs);

			DocumentMetadata metadata = new DocumentMetadata(url, htmlHash);
			documentMetadataRepository.save(metadata);

			storeDocuments(docs);

			log.info("Ingested {} pages from {}", 
					docs.getFirst().getMetadata().get("title"),
					docs.getFirst().getMetadata().get("url"));

		} catch (Exception e) {
			throw new RuntimeException("Failed to load HTML from " + url, e);
		}
	}
	
	protected List<Document> parseAndEnrichHtml(String url) throws IOException {
		Resource urlResource = new UrlResource(url);
		JsoupDocumentReader reader = new JsoupDocumentReader(urlResource, readerConfig);
		
		return reader.read().stream().map(doc -> {
			Map<String, Object> newMetadata = new HashMap<>(doc.getMetadata());
			newMetadata.put("url", url);

			return doc.mutate().metadata(newMetadata).build();
		}).toList();	
	}
	
	protected void cleanupOldDocuments(List<Document> docs) {
        String title = (String) docs.getFirst().getMetadata().get("title");
        vectorStore.delete("title == '" + title + "'");
    }
    
	protected void storeDocuments(List<Document> docs) {
        TextSplitter splitter = new TokenTextSplitter();
        List<Document> splitDocs = splitter.apply(docs);
        vectorStore.add(splitDocs);
    }

}
