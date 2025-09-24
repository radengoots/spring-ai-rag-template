package io.github.radengoots.springai.ragtemplate.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import io.github.radengoots.springai.ragtemplate.model.DocumentMetadata;


public interface DocumentMetadataRepository extends JpaRepository<DocumentMetadata, Long>, JpaSpecificationExecutor<DocumentMetadata>{
	Optional<DocumentMetadata> findByFileHash(String fileHash);
	boolean existsByFileHash(String hash);
}
