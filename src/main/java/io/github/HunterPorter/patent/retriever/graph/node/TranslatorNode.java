package io.github.HunterPorter.patent.retriever.graph.node;

import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.HunterPorter.patent.retriever.controller.Request;
import io.github.HunterPorter.patent.retriever.graph.PatentRetrieverProperties;
import io.github.HunterPorter.patent.retriever.graph.node.dto.KeywordInfo;
import io.github.HunterPorter.patent.retriever.prompt.PromptHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.ParameterizedTypeReference;

import java.util.List;
import java.util.Map;

public class TranslatorNode implements NodeAction {

	private final static Logger log = LoggerFactory.getLogger(TranslatorNode.class);

	public static final String NODE_NAME = "translator";

	public static final String NODE_OUTPUT = "keyword_extract_results_en";

	private ChatClient.Builder chatClientBuilder;

	private final ObjectMapper objectMapper;

	public TranslatorNode(ChatClient.Builder chatClientBuilder, ObjectMapper objectMapper) {
		this.chatClientBuilder = chatClientBuilder;
		this.objectMapper = objectMapper;
    }

	@Override
	public Map<String, Object> apply(OverAllState state) throws Exception {
		log.info("TranslatorNode start");

		List<KeywordInfo> keywordInfosEnglish = List.of();

		Boolean enableArxiv = state.value(Request.ENABLE_ARXIV, false);
		Boolean enableGoogle = state.value(Request.ENABLE_GOOGLE, false);
		if (enableArxiv || enableGoogle) {
			List<KeywordInfo> keywordInfos = state.value(KeywordExtractorNode.NODE_OUTPUT, List.of());
			if (keywordInfos.isEmpty()) {
				throw new IllegalArgumentException("keyword_extract_results is required");
			}
			Boolean enableThink = state.value(Request.ENABLE_THINK, false);

			String prompt = PromptHelper.getTranslateToEnglishPrompt(objectMapper.writeValueAsString(keywordInfos));

			keywordInfosEnglish = chatClientBuilder.build()
				.prompt()
				.options(DashScopeChatOptions.builder()
					.withEnableThinking(enableThink)
					.build())
				.user(prompt)
				.call()
				.entity(new ParameterizedTypeReference<List<KeywordInfo>>() {
				});
		}

		log.info("TranslatorNode end");
		return Map.of(NODE_OUTPUT, keywordInfosEnglish);
	}

}
