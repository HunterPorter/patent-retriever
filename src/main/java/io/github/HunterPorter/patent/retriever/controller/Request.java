package io.github.HunterPorter.patent.retriever.controller;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import io.github.HunterPorter.patent.retriever.graph.node.KeywordExtractorNode;
import io.github.HunterPorter.patent.retriever.graph.node.dto.KeywordInfo;

import java.io.Serializable;
import java.util.List;

/**
 * @author HunterPorter
 * @author <a href="mailto:zongpeng_hzp@163.com">HunterPorter</a>
 * @since 2025/9/14
 */
public record Request(@JsonProperty(PATENT_CONTENT) @JsonPropertyDescription("专利内容") String patentContent,
		@JsonProperty(PATENT_DATE) @JsonPropertyDescription("专利日期") String patentDate,
		@JsonProperty(PATENT_AUTHOR) @JsonPropertyDescription("专利作者") List<String> patentAuthor,
		@JsonProperty(ENABLE_ARXIV) @JsonPropertyDescription("开启arxiv搜索") Boolean enableArxiv,
		@JsonProperty(ARXIV_MAX_RESULT) @JsonPropertyDescription("arxiv最大结果数") Integer arxivMaxResult,
		@JsonProperty(ENABLE_GOOGLE) @JsonPropertyDescription("开启谷歌搜索") Boolean enableGoogle,
		@JsonProperty(GOOGLE_MAX_RESULT) @JsonPropertyDescription("谷歌最大结果数") Integer googleMaxResult,
		@JsonProperty(ENABLE_BAIDU) @JsonPropertyDescription("开启百度搜索") Boolean enableBaidu,
		@JsonProperty(BAIDU_MAX_RESULT) @JsonPropertyDescription("百度最大结果数") Integer baiduMaxResult,
		@JsonProperty(ENABLE_METASO) @JsonPropertyDescription("开启秘塔搜索") Boolean enableMetaso,
		@JsonProperty(METASO_MAX_RESULT) @JsonPropertyDescription("秘塔最大结果数") Integer metasoMaxResult,
		@JsonProperty(ENABLE_THINK) @JsonPropertyDescription("开启深度思考") Boolean enableThink,
		@JsonProperty(ENABLE_SUMMARY) @JsonPropertyDescription("开启总结") Boolean enableSummary,
		@JsonProperty("keywordInfos") @JsonPropertyDescription("关键词") List<KeywordInfo> keywordInfos)
		implements
			Serializable {

	public static final String PATENT_CONTENT = "patent_content";

	public static final String PATENT_DATE = "patent_date";

	public static final String ENABLE_ARXIV = "enable_arxiv";

	public static final String ARXIV_MAX_RESULT = "arxiv_max_result";

	public static final String ENABLE_GOOGLE = "enable_google";

	public static final String GOOGLE_MAX_RESULT = "google_max_result";

	public static final String ENABLE_BAIDU = "enable_baidu";

	public static final String BAIDU_MAX_RESULT = "baidu_max_result";

	public static final String ENABLE_METASO = "enable_metaso";

	public static final String METASO_MAX_RESULT = "metaso_max_result";

	public static final String ENABLE_THINK = "enable_think";
	public static final String ENABLE_SUMMARY = "enable_summary";

	public static final String PATENT_AUTHOR = "patent_author";

}
