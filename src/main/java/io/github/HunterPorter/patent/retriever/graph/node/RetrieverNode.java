package io.github.HunterPorter.patent.retriever.graph.node;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import com.alibaba.cloud.ai.reader.arxiv.client.ArxivClient;
import com.alibaba.cloud.ai.reader.arxiv.client.ArxivResult;
import com.alibaba.cloud.ai.reader.arxiv.client.ArxivSearch;
import com.alibaba.cloud.ai.toolcalling.baidusearch.BaiduSearchService;
import com.alibaba.cloud.ai.toolcalling.googlescholar.GoogleScholarService;
import com.alibaba.cloud.ai.toolcalling.metaso.MetasoService;
import io.github.HunterPorter.patent.retriever.controller.Request;
import io.github.HunterPorter.patent.retriever.graph.node.dto.KeywordInfo;
import io.github.HunterPorter.patent.retriever.graph.node.dto.SearchResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class RetrieverNode implements NodeAction {

	private final static Logger log = LoggerFactory.getLogger(RetrieverNode.class);

	public static final String NODE_NAME = "retriever";

	public static final String NODE_OUTPUT = "retrieve_results";

	private GoogleScholarService googleScholarService;

	private BaiduSearchService baiduSearchService;

	private MetasoService metasoService;

	public RetrieverNode(GoogleScholarService googleScholarService, BaiduSearchService baiduSearchService,
			MetasoService metasoService) {
		this.googleScholarService = googleScholarService;
		this.baiduSearchService = baiduSearchService;
		this.metasoService = metasoService;
	}

	@Override
	public Map<String, Object> apply(OverAllState state) throws Exception {
		log.info("RetrieverNode start");

		List<KeywordInfo> keywordInfos = state.value(KeywordExtractorNode.NODE_OUTPUT, List.of());
		List<KeywordInfo> keywordInfosEn = state.value(TranslatorNode.NODE_OUTPUT, List.of());
		String patentDateStr = state.value(Request.PATENT_DATE, LocalDate.now().toString());
		LocalDate patentDate = LocalDate.parse(patentDateStr);

		List<String> queryItem = keywordInfos.stream()
			.map(keywordInfo -> Stream.concat(keywordInfo.keywordVariants().stream(), Stream.of(keywordInfo.keyword()))
				.collect(Collectors.joining("\" OR \"", "(\"", "\")")))
			.toList();

		List<String> queryItemEn = keywordInfosEn.stream()
			.map(keywordInfo -> Stream.concat(keywordInfo.keywordVariants().stream(), Stream.of(keywordInfo.keyword()))
				.collect(Collectors.joining("\" OR \"", "(\"", "\")")))
			.toList();

		// List<String> queryItem = List.of(
		// "(\"AI translation model\" OR \"machine translation model\" OR \"neural
		// translation model\" OR \"language translation AI\" OR \"artificial intelligence
		// translation model\")",
		// "(\"smart parsing model\" OR \"semantic splitting model\" OR \"text
		// fragmentation model\" OR \"phrase extraction model\" OR \"intelligent
		// segmentation model\")",
		// "(\"SQL generation model\" OR \"query construction model\" OR \"database query
		// synthesizer\" OR \"SQL structure assembler\" OR \"SQL syntax combination
		// model\")",
		// "(\"user feedback system\" OR \"correction input module\" OR \"model refinement
		// interface\" OR \"response collection unit\" OR \"feedback module\")",
		// "(\"multilingual user command\" OR \"cross-lingual natural language\" OR
		// \"non-English query input\" OR \"international language input\" OR
		// \"multi-language natural language input\")"
		// );

		List<SearchResult> arxivResults = arxivSearch(state, queryItemEn, patentDate);
		List<SearchResult> googleResults = googleScholarSearch(state, queryItemEn, patentDate);
		List<SearchResult> baiduResults = baiduSearch(state, keywordInfos);
		List<SearchResult> metasoResults = metasoSearch(state, queryItem, patentDate);

		log.info("RetrieverNode end");
		return Map.of(NODE_OUTPUT, Map.of("google_result", googleResults, "arxiv_result", arxivResults, "baidu_result",
				baiduResults, "metaso_result", metasoResults));
	}

	private List<SearchResult> metasoSearch(OverAllState state, List<String> queryItem, LocalDate patentDate) {
		List<SearchResult> resultList = new ArrayList<>();
		if (state.value(Request.ENABLE_METASO, false)) {
			log.info("start search metaso");

			Integer maxResult = state.value(Request.METASO_MAX_RESULT, 10);

			try {
				for (int i = queryItem.size(); i > 1; i--) {

					log.info("start search by {} words", i);
					List<String> querys = buildQuery(queryItem, i);
					for (String query : querys) {
						log.info("metaso query is {}", query);
						MetasoService.Request request = new MetasoService.Request(query, "scholar", maxResult, true,
								true);
						MetasoService.Response response = metasoService.apply(request);
						int finalI = i;
						response.scholars().forEach(arxivResult -> {
							if (LocalDate.parse(arxivResult.date()).isBefore(patentDate)) {
								resultList.add(new SearchResult(arxivResult, query, finalI));
							}
						});
						log.info("result size {}", response.scholars().size());
					}
					if (resultList.size() >= maxResult) {
						break;
					}
				}
			}
			catch (Exception e) {
				log.error("metaso search error", e);
			}

			log.info("metaso search finish");
		}
		return resultList;
	}

	private List<SearchResult> baiduSearch(OverAllState state, List<KeywordInfo> keywordInfos) {
		List<String> queryItem = keywordInfos.stream()
			.map(keywordInfo -> Stream.concat(keywordInfo.keywordVariants().stream(), Stream.of(keywordInfo.keyword()))
				.collect(Collectors.joining("\"\" OR \"\"", "(\"\"", "\"\")")))
			.toList();

		List<SearchResult> resultList = new ArrayList<>();
		if (state.value(Request.ENABLE_BAIDU, false)) {
			log.info("start search baidu");

			Integer maxResult = state.value(Request.BAIDU_MAX_RESULT, 10);

			try {
				for (int i = queryItem.size(); i > 1; i--) {

					log.info("start search by {} words", i);

					List<String> querys = buildQuery(queryItem, i);
					for (String query : querys) {
						log.info("baidu query is {}", query);
						BaiduSearchService.Request request = new BaiduSearchService.Request(query, maxResult);
						BaiduSearchService.Response response = baiduSearchService.apply(request);
						int finalI = i;
						response.getSearchResult()
							.results()
							.forEach(arxivResult -> resultList.add(new SearchResult(arxivResult, query, finalI)));
						log.info("result size {}", response.getSearchResult().results().size());
					}
					if (resultList.size() >= maxResult) {
						break;
					}
				}
			}
			catch (Exception e) {
				log.error("baidu search error ", e);
			}

			log.info("baidu search finish");
		}
		return resultList;
	}

	private List<SearchResult> googleScholarSearch(OverAllState state, List<String> queryItem, LocalDate patentDate) {
		List<SearchResult> resultList = new ArrayList<>();
		if (state.value(Request.ENABLE_GOOGLE, false)) {
			log.info("start search google");

			Integer maxResult = state.value(Request.GOOGLE_MAX_RESULT, 10);

			try {
				for (int i = queryItem.size(); i > 1; i--) {
					log.info("start search by {} words", i);
					List<String> querys = buildQuery(queryItem, i);
					for (String query : querys) {
						log.info("google query is {}", query);
						GoogleScholarService.Request request = new GoogleScholarService.Request(query, null, null, null,
								patentDate.getYear(), maxResult);
						GoogleScholarService.Response response = googleScholarService.apply(request);
						int finalI = i;
						response.results()
							.forEach(arxivResult -> resultList.add(new SearchResult(arxivResult, query, finalI)));
						log.info("result size {}", response.results().size());
					}
					if (resultList.size() >= maxResult) {
						break;
					}
				}
			}
			catch (Exception e) {
				log.error("google search error", e);
			}

			log.info("google search finish");
		}
		return resultList;
	}

	private List<SearchResult> arxivSearch(OverAllState state, List<String> queryItem, LocalDate patentDate)
			throws IOException {
		List<SearchResult> resultList = new ArrayList<>();
		if (state.value(Request.ENABLE_ARXIV, false)) {
			log.info("start search arxiv");

			Integer maxResult = state.value(Request.ARXIV_MAX_RESULT, 10);

			ArxivClient arxivClient = new ArxivClient();
			ArxivSearch search = new ArxivSearch();
			search.setMaxResults(maxResult);

			try {
				for (int i = queryItem.size(); i > 1; i--) {
					log.info("start search by {} words", i);
					List<String> querys = buildQuery(queryItem, i);
					for (String query : querys) {
						search.setQuery(query);
						log.info("arxiv query is {}", search.getQuery());
						int finalI = i;
						Iterator<ArxivResult> results = arxivClient.results(search, 0);
						results.forEachRemaining(arxivResult -> {
							if (arxivResult.getPublished().toLocalDate().isBefore(patentDate)) {
								resultList.add(new SearchResult(arxivResult, query, finalI));
							}
						});
						log.info("total result size {}", resultList.size());
					}
					if (resultList.size() >= maxResult) {
						break;
					}
				}
			}
			catch (IOException e) {
				log.error("arxiv search error", e);
			}

			log.info("arxiv search finish");
		}
		return resultList;
	}

	protected List<String> buildQuery(List<String> middleQuery, int combinationSize) {

		// 根据combinationSize参数控制组合数量
		if (middleQuery.size() <= combinationSize) {
			return List.of(String.join(" AND ", middleQuery));
		}

		List<String> combinedQueries = new ArrayList<>();
		combine(middleQuery, combinationSize, 0, new ArrayList<>(), combinedQueries);

		return combinedQueries;
	}

	/**
	 * 递归生成指定大小的组合
	 * @param allItems 所有项目
	 * @param combinationSize 组合大小
	 * @param startIndex 开始索引
	 * @param current 当前组合
	 * @param result 结果列表
	 */
	private void combine(List<String> allItems, int combinationSize, int startIndex, List<String> current,
			List<String> result) {
		if (current.size() == combinationSize) {
			result.add(String.join(" AND ", current));
			return;
		}

		for (int i = startIndex; i < allItems.size(); i++) {
			current.add(allItems.get(i));
			combine(allItems, combinationSize, i + 1, current, result);
			current.remove(current.size() - 1);
		}
	}

}
