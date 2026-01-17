package io.github.HunterPorter.patent.retriever.graph.node;

import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import io.github.HunterPorter.patent.retriever.controller.Request;
import io.github.HunterPorter.patent.retriever.graph.PatentRetrieverProperties;
import io.github.HunterPorter.patent.retriever.graph.node.dto.SearchResult;
import io.github.HunterPorter.patent.retriever.prompt.PromptHelper;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class SorterNode implements NodeAction {

	private final static Logger log = LoggerFactory.getLogger(SorterNode.class);

	public static final String NODE_NAME = "sorter";

	public static final String NODE_OUTPUT = "sort_results";
	public static final String KEYWORD_TOP_5_RESULT = "keywordTop5Result";
	public static final String AUTHOR_TOP_5_RESULT = "authorTop5Result";

	private ChatClient.Builder chatClientBuilder;


	public SorterNode(ChatClient.Builder chatClientBuilder) {
		this.chatClientBuilder = chatClientBuilder;
    }

	@Override
	public Map<String, Object> apply(OverAllState state) throws Exception {
		log.info("SorterNode start");
		Map<String, List<SearchResult>> keywordResult = state.value(RetrieverNode.NODE_OUTPUT, Map.of());
		Map<String, List<SearchResult>> authorResult = state.value(RetrieveByAuthorNode.NODE_OUTPUT, Map.of());
		String patentContent = state.value(Request.PATENT_CONTENT, "");
		Boolean enableThink = state.value(Request.ENABLE_THINK, false);

		List<SearchResult> keywordSortedResult = getSortedResult(keywordResult, enableThink, patentContent);
		List<SearchResult> authorSortedResult = getSortedResult(authorResult, enableThink, patentContent);

		log.info("SorterNode end");
		return Map.of(NODE_OUTPUT, Map.of(KEYWORD_TOP_5_RESULT, keywordSortedResult, AUTHOR_TOP_5_RESULT, authorSortedResult));
	}

	@NotNull
	private List<SearchResult> getSortedResult(Map<String, List<SearchResult>> retrieveResult, Boolean enableThink, String patentContent) {
		List<SearchResult> searchResultList = retrieveResult.values().stream()
			.flatMap(List::stream)
			.toList();

		if (searchResultList.isEmpty()) {
			return List.of();
		}

		List<SortInput> sortInputs = new ArrayList<>();
		for (int i = 1; i <= searchResultList.size(); i++) {
			SearchResult searchResult = searchResultList.get(i - 1);
			sortInputs.add(new SortInput(i, searchResult.getSummary()));
		}

		String ids = chatClientBuilder.build()
			.prompt()
			.options(DashScopeChatOptions.builder()
				.withEnableThinking(enableThink)
				.build())
			.user(PromptHelper.getSortPrompt(sortInputs.toString(), patentContent))
			.call()
			.content();

		List<SearchResult> sortedResult = Arrays.stream(ids.split(","))
			.map(id -> searchResultList.get(Integer.parseInt(id) - 1))
			.toList();
		return sortedResult;
	}

	record SortInput(Integer id, String summary) {
	}

}
