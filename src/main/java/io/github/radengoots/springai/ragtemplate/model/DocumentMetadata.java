package io.github.radengoots.springai.ragtemplate.model;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "document_metadata")
public class DocumentMetadata {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(nullable = false)
	private String filename;
	
	@Column(name = "file_hash", nullable = false, length = 64, unique = true)
	private String fileHash;
	
	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt = Instant.now();
	
	DocumentMetadata() {};

	public DocumentMetadata(String filename, String fileHash) {
		super();
		this.filename = filename;
		this.fileHash = fileHash;
	}

	public Long getId() {
		return id;
	}

	public String getFilename() {
		return filename;
	}

	public String getFileHash() {
		return fileHash;
	}

	public Instant getUploadedAt() {
		return createdAt;
	}
	
	
}
