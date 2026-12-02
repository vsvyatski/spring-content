package gettingstarted;

import java.util.Date;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import org.springframework.content.commons.annotations.ContentId;
import org.springframework.content.commons.annotations.ContentLength;
import org.springframework.content.commons.annotations.MimeType;

@Entity
public class File {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;

	private String name;

	private Date created = new Date();

	private String summary;

	@ContentId
	private String contentId;

	@ContentLength
	private long contentLength;

	@MimeType
	private String contentMimeType;

	@ContentId
	private
	UUID renditionId;

	@ContentLength
	private Long renditionLen;

	@MimeType
	private String renditionMimeType;

	public File() {
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Date getCreated() {
		return created;
	}

	public void setCreated(Date created) {
		this.created = created;
	}

	public String getSummary() {
		return summary;
	}

	public void setSummary(String summary) {
		this.summary = summary;
	}

	public String getContentId() {
		return contentId;
	}

	public void setContentId(String contentId) {
		this.contentId = contentId;
	}

	public long getContentLength() {
		return contentLength;
	}

	public void setContentLength(long contentLength) {
		this.contentLength = contentLength;
	}

	public String getContentMimeType() {
		return contentMimeType;
	}

	public void setContentMimeType(String contentMimeType) {
		this.contentMimeType = contentMimeType;
	}

	public UUID getRenditionId() {
		return renditionId;
	}

	public void setRenditionId(UUID renditionId) {
		this.renditionId = renditionId;
	}

	public Long getRenditionLen() {
		return renditionLen;
	}

	public void setRenditionLen(Long renditionLen) {
		this.renditionLen = renditionLen;
	}

	public String getRenditionMimeType() {
		return renditionMimeType;
	}

	public void setRenditionMimeType(String renditionMimeType) {
		this.renditionMimeType = renditionMimeType;
	}
}
