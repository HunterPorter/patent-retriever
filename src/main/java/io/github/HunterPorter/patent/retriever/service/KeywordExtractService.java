package io.github.HunterPorter.patent.retriever.service;

import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import io.github.HunterPorter.patent.retriever.graph.PatentRetrieverProperties;
import io.github.HunterPorter.patent.retriever.graph.node.dto.KeywordInfo;
import io.github.HunterPorter.patent.retriever.prompt.PromptHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class KeywordExtractService {

	private static final Logger log = LoggerFactory.getLogger(KeywordExtractService.class);

	private ChatClient.Builder chatClientBuilder;


	public KeywordExtractService(ChatClient.Builder chatClientBuilder) {
		this.chatClientBuilder = chatClientBuilder;
    }

	public List<KeywordInfo> extract(String patentContent, Boolean enableThink) {
		log.info("start extract keyword");

		String prompt = PromptHelper.getKeywordExtractionPrompt(patentContent);

		return chatClientBuilder.build()
			.prompt()
			.options(DashScopeChatOptions.builder()
				.withEnableThinking(enableThink)
				.build())
			.user(prompt)
			.call()
			.entity(new ParameterizedTypeReference<List<KeywordInfo>>() {});
	}

}
