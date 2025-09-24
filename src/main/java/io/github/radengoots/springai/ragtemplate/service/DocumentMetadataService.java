package io.github.radengoots.springai.ragtemplate.service;

import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.hilla.BrowserCallable;
import com.vaadin.hilla.crud.CrudRepositoryService;

import io.github.radengoots.springai.ragtemplate.model.DocumentMetadata;
import io.github.radengoots.springai.ragtemplate.repository.DocumentMetadataRepository;

@BrowserCallable
@AnonymousAllowed
public class DocumentMetadataService extends CrudRepositoryService<DocumentMetadata, Long, DocumentMetadataRepository> {

}
