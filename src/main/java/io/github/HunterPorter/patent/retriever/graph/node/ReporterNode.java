package io.github.HunterPorter.patent.retriever.graph.node;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.HunterPorter.patent.retriever.graph.PatentRetrieverGraphConfig;
import io.github.HunterPorter.patent.retriever.graph.node.dto.KeywordInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;

/**
 * @author HunterPorter
 * @author <a href="mailto:zongpeng_hzp@163.com">HunterPorter</a>
 * @since 2025/9/14
 */
public class ReporterNode implements NodeAction {

	public static final String NODE_NAME = "reporter";

	private final static Logger log = LoggerFactory.getLogger(ReporterNode.class);

	private ObjectMapper objectMapper;

	public ReporterNode(ObjectMapper objectMapper) {
		this.objectMapper = objectMapper;
	}

	@Override
	public Map<String, Object> apply(OverAllState state) throws Exception {
		log.info("ReporterNode start");
		List<KeywordInfo> keywordInfos = state.value(KeywordExtractorNode.NODE_OUTPUT, List.of());
		Map searchResults = state.value(RetrieverNode.NODE_OUTPUT, Map.of());
		Map searchAuthorResults = state.value(RetrieveByAuthorNode.NODE_OUTPUT, Map.of());
		Map<String, List> top5Results = state.value(SorterNode.NODE_OUTPUT, Map.of());

		log.info("ReporterNode end");
		Map<String, Object> output = Map.of(PatentRetrieverGraphConfig.GRAPH_OUTPUT,
				Map.of(KeywordExtractorNode.NODE_OUTPUT, keywordInfos,
						RetrieverNode.NODE_OUTPUT, searchResults,
						RetrieveByAuthorNode.NODE_OUTPUT, searchAuthorResults,
						SorterNode.KEYWORD_TOP_5_RESULT, top5Results.get(SorterNode.KEYWORD_TOP_5_RESULT),
						SorterNode.AUTHOR_TOP_5_RESULT, top5Results.get(SorterNode.AUTHOR_TOP_5_RESULT)));
		log.info("ReporterNode output: {}", objectMapper.writeValueAsString(output));
		return output;
	}

}
