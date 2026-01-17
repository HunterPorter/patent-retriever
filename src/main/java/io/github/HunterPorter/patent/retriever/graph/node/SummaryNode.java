package io.github.HunterPorter.patent.retriever.graph.node;

import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import com.alibaba.cloud.ai.toolcalling.firecrawl.FireCrawlService;
import io.github.HunterPorter.patent.retriever.controller.Request;
import io.github.HunterPorter.patent.retriever.graph.PatentRetrieverProperties;
import io.github.HunterPorter.patent.retriever.graph.node.dto.SearchResult;
import io.github.HunterPorter.patent.retriever.prompt.PromptHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.function.FunctionToolCallback;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;

public class SummaryNode implements NodeAction {

	private final static Logger log = LoggerFactory.getLogger(SummaryNode.class);

	public static final String NODE_NAME = "summary";

	public static final String NODE_OUTPUT = "summary_results";

	private ChatClient.Builder chatClientBuilder;

	private FireCrawlService fireCrawlService;

	private ChatClient chatClient;

	public SummaryNode(ChatClient.Builder chatClientBuilder, FireCrawlService fireCrawlService) {
		this.chatClientBuilder = chatClientBuilder;
		this.fireCrawlService = fireCrawlService;
		ToolCallback toolCallback = FunctionToolCallback
				.builder("fireCrawl", fireCrawlService)
				.description("Scrape single url and return the markdown")
				.inputType(FireCrawlService.Request.class)
				.build();
		this.chatClient = chatClientBuilder.clone()
				.defaultToolCallbacks(toolCallback)
			.build();
    }

	@Override
	public Map<String, Object> apply(OverAllState state) throws Exception {
		log.info("SummaryNode start");
		Map<String, List<SearchResult>> searchResults = state.value(SorterNode.NODE_OUTPUT, Map.of());



		Boolean enableThink = state.value(Request.ENABLE_THINK, false);
		Boolean enableSummary = state.value(Request.ENABLE_SUMMARY, false);

        if (enableSummary) {
            searchResults.values().forEach(list ->
                    list.forEach(searchResult -> {
                        String url = StringUtils.hasText(searchResult.getPdfUrl()) ? searchResult.getPdfUrl() : searchResult.getEntryId();
                        log.info("start get url content : {}", url);
                        try {
                            String summary = chatClient.prompt()
                                    .options(DashScopeChatOptions.builder()
                                            .withEnableThinking(enableThink)
                                            .withEnableSearch(true)
                                            .build())
                                .user(PromptHelper.getSummaryPrompt(url))
                                .call()
                                .content();
                            searchResult.setFinalResult(summary);
                        } catch (Exception e) {
                            log.error("SummaryNode error", e);
                        }
}));
        }

        log.info("SummaryNode end");
		return Map.of(NODE_OUTPUT, searchResults);
	}

}
