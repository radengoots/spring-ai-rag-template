package io.github.radengoots.springai.ragtemplate.service;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.ExtractedTextFormatter;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Service;
import org.springframework.ai.document.DocumentReader;

import io.github.radengoots.springai.ragtemplate.IngestionRunner;
import io.github.radengoots.springai.ragtemplate.model.DocumentMetadata;
import io.github.radengoots.springai.ragtemplate.repository.DocumentMetadataRepository;
import io.github.radengoots.springai.ragtemplate.util.HashUtil;

@Service
public class PdfIngestionService {

	private static final String CLASSPATH_DOCS_PDF = "classpath:docs/*.pdf";
	private static Logger log = LoggerFactory.getLogger(IngestionRunner.class);
	private final VectorStore vectorStore;
	private final ResourcePatternResolver resolver;
	private final DocumentMetadataRepository documentMetadataRepository;
	
	private final PdfDocumentReaderConfig pdfDocumentReaderConfig = PdfDocumentReaderConfig.builder()
			.withPageTopMargin(0)
			.withPagesPerDocument(1)
			.withPageExtractedTextFormatter(
					ExtractedTextFormatter.builder()
						.withNumberOfTopTextLinesToDelete(0)
						.build())
			.build();

	public PdfIngestionService(
			ResourcePatternResolver resolver, 
			DocumentMetadataRepository documentMetadataRepository,
			VectorStore vectorStore) {
		this.resolver = resolver;
		this.documentMetadataRepository = documentMetadataRepository;
		this.vectorStore = vectorStore;
	}
	
	public void processAllPdfs() throws IOException {
		Resource[] pdfs = resolver.getResources(CLASSPATH_DOCS_PDF);

		for (Resource pdf : pdfs) {
			processSinglePdf(pdf);
		}

		log.info("All PDF documents have been processed");
	}

	protected void processSinglePdf(Resource pdf) throws IOException {
		String filename = pdf.getFilename();
		log.info("Found PDF: {}", filename);

		String fileHash = HashUtil.sha256(pdf);
		if (documentMetadataRepository.existsByFileHash(fileHash)) {
			log.info("Skipping {}, already ingested", filename);
			return;
		}

		logPdfDetails(pdf);

		DocumentMetadata metadata = new DocumentMetadata(filename, fileHash);
		documentMetadataRepository.save(metadata);

		storeDocuments(pdf);
	}

	protected void logPdfDetails(Resource pdf) throws IOException {
		try (InputStream inputStream = pdf.getInputStream()) {
			log.info("Reading content of {}", pdf.getFilename());
			log.info("File size: {} bytes", inputStream.available());
		}
	}

	protected void storeDocuments(Resource pdf) throws IOException {
		DocumentReader pdfReader = new PagePdfDocumentReader(pdf, pdfDocumentReaderConfig);

		TextSplitter splitter = new TokenTextSplitter();
		List<Document> documents = splitter.apply(pdfReader.read());

		vectorStore.add(documents);
		log.info("Ingested {} pages from {}", documents.size(), pdf.getFilename());
	}
}
