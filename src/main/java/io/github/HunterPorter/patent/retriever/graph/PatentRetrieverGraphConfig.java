/*
 * Copyright 2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.github.HunterPorter.patent.retriever.graph;

import com.alibaba.cloud.ai.graph.GraphRepresentation;
import com.alibaba.cloud.ai.graph.KeyStrategy;
import com.alibaba.cloud.ai.graph.KeyStrategyFactory;
import com.alibaba.cloud.ai.graph.StateGraph;
import com.alibaba.cloud.ai.graph.exception.GraphStateException;
import com.alibaba.cloud.ai.graph.state.strategy.ReplaceStrategy;
import com.alibaba.cloud.ai.toolcalling.baidusearch.BaiduSearchService;
import com.alibaba.cloud.ai.toolcalling.firecrawl.FireCrawlService;
import com.alibaba.cloud.ai.toolcalling.googlescholar.GoogleScholarProperties;
import com.alibaba.cloud.ai.toolcalling.googlescholar.GoogleScholarService;
import com.alibaba.cloud.ai.toolcalling.metaso.MetasoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.HunterPorter.patent.retriever.graph.node.RetrieveByAuthorNode;
import io.github.HunterPorter.patent.retriever.graph.node.SorterNode;
import io.github.HunterPorter.patent.retriever.graph.node.SummaryNode;
import io.github.HunterPorter.patent.retriever.graph.node.TranslatorNode;
import io.github.HunterPorter.patent.retriever.service.KeywordExtractService;
import io.github.HunterPorter.patent.retriever.graph.node.KeywordExtractorNode;
import io.github.HunterPorter.patent.retriever.graph.node.ReporterNode;
import io.github.HunterPorter.patent.retriever.graph.node.RetrieverNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;

import static com.alibaba.cloud.ai.graph.StateGraph.END;
import static com.alibaba.cloud.ai.graph.StateGraph.START;
import static com.alibaba.cloud.ai.graph.action.AsyncNodeAction.node_async;

/**
 * @author HunterPorter
 * @author <a href="mailto:zongpeng_hzp@163.com">HunterPorter</a>
 * @since 2025/9/14
 */
@Configuration
@EnableConfigurationProperties({ PatentRetrieverProperties.class })
public class PatentRetrieverGraphConfig {

	private static final Logger logger = LoggerFactory.getLogger(PatentRetrieverGraphConfig.class);

	public static final String GRAPH_OUTPUT = "output";

	@Autowired
	private ChatClient.Builder chatClientBuilder;

	@Autowired
	private GoogleScholarService googleScholarService;

	@Autowired
	private GoogleScholarProperties googleScholarProperties;

	@Autowired
	private BaiduSearchService baiduSearchService;

	@Autowired
	private MetasoService metasoService;

	@Autowired
	private KeywordExtractService keywordExtractService;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private FireCrawlService fireCrawlService;

	@Bean
	public StateGraph patentRetrieverGraph() throws GraphStateException {
		ChatClient chatClient = chatClientBuilder.build();

		googleScholarProperties.setBaseUrl("https://so.673.org");
		// googleScholarProperties.setBaseUrl("https://sc.panda985.com");

		KeyStrategyFactory keyStrategyFactory = () -> {
			HashMap<String, KeyStrategy> keyStrategyHashMap = new HashMap<>();
			// 用户输入
			keyStrategyHashMap.put("patent_content", new ReplaceStrategy());
			keyStrategyHashMap.put("patent_date", new ReplaceStrategy());

			// 节点输出
			keyStrategyHashMap.put(KeywordExtractorNode.NODE_OUTPUT, new ReplaceStrategy());
			keyStrategyHashMap.put(RetrieverNode.NODE_OUTPUT, new ReplaceStrategy());
			keyStrategyHashMap.put(GRAPH_OUTPUT, new ReplaceStrategy());

			// for (int i = 0; i < patentRetrieverProperties.getParallelNodeCount(); i++)
			// {
			// keyStrategyHashMap.put("researcher_content_" + i, new ReplaceStrategy());
			// }

			return keyStrategyHashMap;
		};

		StateGraph stateGraph = new StateGraph("patent-retriever", keyStrategyFactory)
			.addNode(KeywordExtractorNode.NODE_NAME, node_async(new KeywordExtractorNode(keywordExtractService)))
			.addNode(TranslatorNode.NODE_NAME, node_async(new TranslatorNode(chatClientBuilder, objectMapper)))
			.addNode(RetrieverNode.NODE_NAME,
					node_async(new RetrieverNode(googleScholarService, baiduSearchService, metasoService)))
			.addNode(RetrieveByAuthorNode.NODE_NAME, node_async(new RetrieveByAuthorNode(googleScholarService)))
			.addNode(SorterNode.NODE_NAME, node_async(new SorterNode(chatClientBuilder)))
			.addNode(SummaryNode.NODE_NAME, node_async(new SummaryNode(chatClientBuilder, fireCrawlService)))
			.addNode(ReporterNode.NODE_NAME, node_async(new ReporterNode(objectMapper)));

		// 添加并行节点块
		// configureParallelNodes(stateGraph);

		// stateGraph.addEdge(START, RetrieverNode.NODE_NAME)
		stateGraph.addEdge(START, KeywordExtractorNode.NODE_NAME)
			.addEdge(KeywordExtractorNode.NODE_NAME, TranslatorNode.NODE_NAME)
			.addEdge(TranslatorNode.NODE_NAME, RetrieverNode.NODE_NAME)
			.addEdge(RetrieverNode.NODE_NAME, RetrieveByAuthorNode.NODE_NAME)
			.addEdge(RetrieveByAuthorNode.NODE_NAME, SorterNode.NODE_NAME)
			.addEdge(SorterNode.NODE_NAME, SummaryNode.NODE_NAME)
			.addEdge(SummaryNode.NODE_NAME, ReporterNode.NODE_NAME)
//			.addEdge(SorterNode.NODE_NAME, ReporterNode.NODE_NAME)
			.addEdge(ReporterNode.NODE_NAME, END);

		GraphRepresentation graphRepresentation = stateGraph.getGraph(GraphRepresentation.Type.PLANTUML,
				"workflow graph");

		logger.info("\n\n");
		logger.info(graphRepresentation.content());
		logger.info("\n\n");

		return stateGraph;
	}

}
