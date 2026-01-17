package io.github.HunterPorter.patent.retriever.graph.node;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import com.alibaba.cloud.ai.reader.arxiv.client.ArxivClient;
import com.alibaba.cloud.ai.reader.arxiv.client.ArxivResult;
import com.alibaba.cloud.ai.reader.arxiv.client.ArxivSearch;
import com.alibaba.cloud.ai.toolcalling.googlescholar.GoogleScholarService;
import io.github.HunterPorter.patent.retriever.controller.Request;
import io.github.HunterPorter.patent.retriever.graph.node.dto.KeywordInfo;
import io.github.HunterPorter.patent.retriever.graph.node.dto.SearchResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class RetrieveByAuthorNode implements NodeAction {

	private final static Logger log = LoggerFactory.getLogger(RetrieveByAuthorNode.class);

	public static final String NODE_NAME = "retrieve_author";

	public static final String NODE_OUTPUT = "retrieve_author_results";

	private GoogleScholarService googleScholarService;

	public RetrieveByAuthorNode(GoogleScholarService googleScholarService) {
		this.googleScholarService = googleScholarService;
	}

	@Override
	public Map<String, Object> apply(OverAllState state) throws Exception {
		log.info("RetrieveByAuthorNode start");

		List<String> authors = state.value(Request.PATENT_AUTHOR, List.of());
		List<KeywordInfo> keywordInfosEn = state.value(TranslatorNode.NODE_OUTPUT, List.of());

		if (authors.isEmpty() || keywordInfosEn.isEmpty()) {
			log.info("authors or en keyword is empty");
			return Map.of();
		}

		String query = keywordInfosEn.stream()
			.map(keywordInfo -> Stream.concat(keywordInfo.keywordVariants().stream(), Stream.of(keywordInfo.keyword()))
				.collect(Collectors.joining("\" OR \"", "\"", "\"")))
			.collect(Collectors.joining(" OR ", "(", ")"));

		List<SearchResult> arxivResults = arxivSearch(state, authors, query);
		List<SearchResult> googleResults = googleScholarSearch(state, authors, query);

		log.info("RetrieverNode end");
		return Map.of(NODE_OUTPUT, Map.of("google_author_result", googleResults, "arxiv_author_result", arxivResults));
	}

	private List<SearchResult> googleScholarSearch(OverAllState state, List<String> authors, String query) {
		List<SearchResult> resultList = new ArrayList<>();
		if (state.value(Request.ENABLE_GOOGLE, false)) {
			log.info("start search google");

			Integer maxResult = state.value(Request.GOOGLE_MAX_RESULT, 10);

			try {
				for (String author : authors) {
					log.info("start search google by author {}", author);
					GoogleScholarService.Request request = new GoogleScholarService.Request(
							"author:\"" + author + "\" AND " + query, null, null, null, null,
							maxResult);
					GoogleScholarService.Response response = googleScholarService.apply(request);
					response.results().forEach(arxivResult -> resultList.add(new SearchResult(arxivResult, query, 0)));
					log.info("author {} result size {}", author, response.results().size());
				}
			}
			catch (Exception e) {
				log.error("google search author error", e);
			}

			log.info("google search finish");
		}
		return resultList;
	}

	private List<SearchResult> arxivSearch(OverAllState state, List<String> authors, String query)
			throws IOException {
		List<SearchResult> resultList = new ArrayList<>();
		if (state.value(Request.ENABLE_ARXIV, false)) {
			log.info("start search arxiv");

			Integer maxResult = state.value(Request.ARXIV_MAX_RESULT, 10);

			ArxivClient arxivClient = new ArxivClient();
			ArxivSearch search = new ArxivSearch();
			search.setMaxResults(maxResult);

			try {
				for (String author : authors) {
					log.info("start search arxiv by author {}", author);
					search.setQuery("au:\"" + author + "\" AND " + query);
					Iterator<ArxivResult> results = arxivClient.results(search, 0);
					results.forEachRemaining(arxivResult -> {
						resultList.add(new SearchResult(arxivResult, query, 0));
					});
					log.info(" total result size {}", resultList.size());
				}
			}
			catch (IOException e) {
				log.error("arxiv author search error", e);
			}

			log.info("arxiv search finish");
		}
		return resultList;
	}

}
