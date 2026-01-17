package io.github.HunterPorter.patent.retriever.graph.node.dto;

import com.alibaba.cloud.ai.reader.arxiv.client.ArxivResult;
import com.alibaba.cloud.ai.toolcalling.common.interfaces.SearchService;
import com.alibaba.cloud.ai.toolcalling.googlescholar.GoogleScholarService;
import com.alibaba.cloud.ai.toolcalling.metaso.MetasoService;

import java.util.Arrays;
import java.util.List;

public class SearchResult {

	private String entryId; // URL in the format https://arxiv.org/abs/{id}

	private String updated; // Last update time

	private String published; // Initial publication time

	private String title; // Title

	private List<String> authors; // List of authors

	private String summary; // Abstract

	private String comment; // Author comments (optional)

	private String journalRef; // Journal reference (optional)

	private String doi; // DOI link (optional)

	private String primaryCategory; // Primary category

	private List<String> categories; // All categories

	private List<Link> links; // Related links (up to 3)

	private String pdfUrl; // PDF link (if available)

	private String queryParam;

	private Integer paramCount;

	private String finalResult;

	public SearchResult() {
	}

	public SearchResult(ArxivResult arxivResult, String queryParam, Integer paramCount) {
		this.entryId = arxivResult.getEntryId();
		this.updated = arxivResult.getUpdated().toString();
		this.published = arxivResult.getPublished().toString();
		this.title = arxivResult.getTitle();
		this.authors = arxivResult.getAuthors().stream().map(ArxivResult.ArxivAuthor::getName).toList();
		this.summary = arxivResult.getSummary();
		this.comment = arxivResult.getComment();
		this.journalRef = arxivResult.getJournalRef();
		this.doi = arxivResult.getDoi();
		this.primaryCategory = arxivResult.getPrimaryCategory();
		this.categories = arxivResult.getCategories();
		this.links = arxivResult.getLinks()
			.stream()
			.map(link -> new Link(link.getHref(), link.getTitle(), link.getRel(), link.getTextType()))
			.toList();
		this.pdfUrl = arxivResult.getPdfUrl();
		this.queryParam = queryParam;
		this.paramCount = paramCount;
	}

	public SearchResult(SearchService.SearchContent searchContent, String queryParam, Integer paramCount) {
		this.title = searchContent.title();
		this.entryId = searchContent.url();
		this.summary = searchContent.content();
		this.queryParam = queryParam;
		this.paramCount = paramCount;
	}

	public SearchResult(GoogleScholarService.ScholarResult googleResult, String queryParam, Integer paramCount) {
		this.entryId = googleResult.url();
		this.published = googleResult.year().toString();
		this.title = googleResult.title();
		this.authors = Arrays.stream(googleResult.authors().split(",")).toList();
		this.summary = googleResult.snippet();
		this.pdfUrl = googleResult.pdfUrl();
		this.queryParam = queryParam;
		this.paramCount = paramCount;
	}

	public SearchResult(MetasoService.Response.WebPage metasoResult, String queryParam, int paramCount) {
		this.entryId = metasoResult.link();
		this.title = metasoResult.title();
		this.published = metasoResult.date();
		this.summary = metasoResult.summary() == null ? metasoResult.snippet() : metasoResult.summary();
		this.authors = metasoResult.authors();
	}

	public record Link(String href, String title, String rel, String contentType) {
	}

	public String getEntryId() {
		return entryId;
	}

	public void setEntryId(String entryId) {
		this.entryId = entryId;
	}

	public String getUpdated() {
		return updated;
	}

	public void setUpdated(String updated) {
		this.updated = updated;
	}

	public String getPublished() {
		return published;
	}

	public void setPublished(String published) {
		this.published = published;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getSummary() {
		return summary;
	}

	public void setSummary(String summary) {
		this.summary = summary;
	}

	public String getComment() {
		return comment;
	}

	public void setComment(String comment) {
		this.comment = comment;
	}

	public String getJournalRef() {
		return journalRef;
	}

	public void setJournalRef(String journalRef) {
		this.journalRef = journalRef;
	}

	public String getDoi() {
		return doi;
	}

	public void setDoi(String doi) {
		this.doi = doi;
	}

	public String getPrimaryCategory() {
		return primaryCategory;
	}

	public void setPrimaryCategory(String primaryCategory) {
		this.primaryCategory = primaryCategory;
	}

	public List<String> getCategories() {
		return categories;
	}

	public void setCategories(List<String> categories) {
		this.categories = categories;
	}

	public List<String> getAuthors() {
		return authors;
	}

	public void setAuthors(List<String> authors) {
		this.authors = authors;
	}

	public List<Link> getLinks() {
		return links;
	}

	public void setLinks(List<Link> links) {
		this.links = links;
	}

	public String getPdfUrl() {
		return pdfUrl;
	}

	public void setPdfUrl(String pdfUrl) {
		this.pdfUrl = pdfUrl;
	}

	public String getQueryParam() {
		return queryParam;
	}

	public void setQueryParam(String queryParam) {
		this.queryParam = queryParam;
	}

	public Integer getParamCount() {
		return paramCount;
	}

	public void setParamCount(Integer paramCount) {
		this.paramCount = paramCount;
	}

	public String getFinalResult() {
		return finalResult;
	}

	public void setFinalResult(String finalResult) {
		this.finalResult = finalResult;
	}

}
