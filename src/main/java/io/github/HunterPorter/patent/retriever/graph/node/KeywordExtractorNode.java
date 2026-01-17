package io.github.HunterPorter.patent.retriever.graph.node;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import io.github.HunterPorter.patent.retriever.graph.node.dto.KeywordInfo;
import io.github.HunterPorter.patent.retriever.service.KeywordExtractService;
import io.github.HunterPorter.patent.retriever.controller.Request;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;

/**
 * @author HunterPorter
 * @author <a href="mailto:zongpeng_hzp@163.com">HunterPorter</a>
 * @since 2025/9/14
 */
public class KeywordExtractorNode implements NodeAction {

	public static final String NODE_NAME = "keyword_extractor";

	public static final String NODE_OUTPUT = "keyword_extract_results";

	private final static Logger log = LoggerFactory.getLogger(KeywordExtractorNode.class);

	private KeywordExtractService keywordExtractService;

	public KeywordExtractorNode(KeywordExtractService keywordExtractService) {
		this.keywordExtractService = keywordExtractService;
	}

	@Override
	public Map<String, Object> apply(OverAllState state) throws Exception {
		log.info("KeywordExtractorNode start");

		List<KeywordInfo> keywordInfos = state.value(NODE_OUTPUT, List.class).orElseGet(() -> {

			Boolean enableThink = state.value(Request.ENABLE_THINK, false);
			String patentContent = state.value(Request.PATENT_CONTENT, String.class)
				.orElseThrow(() -> new IllegalArgumentException("patent_content is null"));

			return keywordExtractService.extract(patentContent, enableThink);
		});
		log.debug("keyword_extract_results: {}", keywordInfos);
		log.info("KeywordExtractorNode end");
		return Map.of(NODE_OUTPUT, keywordInfos);
	}

}
