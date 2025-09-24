package io.github.radengoots.springai.ragtemplate;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import io.github.radengoots.springai.ragtemplate.service.HtmlIngestionService;
import io.github.radengoots.springai.ragtemplate.service.PdfIngestionService;

@Component
public class IngestionRunner implements CommandLineRunner {
	
	private static final Logger log = LoggerFactory.getLogger(IngestionRunner.class);
	private final PdfIngestionService ingestionService;
	private final HtmlIngestionService htmlIngestionService;

	public IngestionRunner(PdfIngestionService ingestionService, HtmlIngestionService htmlIngestionService) {
		this.ingestionService = ingestionService;
		this.htmlIngestionService = htmlIngestionService;
	}

	@Override
	public void run(String... args) throws Exception {
		try {
			ingestionService.processAllPdfs();
            log.info("All PDF documents have been processed");
		} catch (IOException e) {
			log.error("Failed to process PDF documents", e);
		}
		
		try {
            htmlIngestionService.processAllHtmls();
            log.info("All HTML pages have been processed");
		} catch (Exception e) {
			log.error("Failed to process HTML documents", e);
		}
		

	}

}
