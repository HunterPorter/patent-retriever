package io.github.HunterPorter.patent.retriever.node;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.OverAllStateBuilder;
import com.alibaba.cloud.ai.toolcalling.googlescholar.GoogleScholarService;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.HunterPorter.patent.retriever.controller.Request;
import io.github.HunterPorter.patent.retriever.graph.node.RetrieveByAuthorNode;
import io.github.HunterPorter.patent.retriever.graph.node.TranslatorNode;
import io.github.HunterPorter.patent.retriever.graph.node.dto.KeywordInfo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class RetrieveByAuthorNodeTest {

	@Autowired
	private GoogleScholarService googleScholarService;

	@Test
	void testRetrieveByAuthorNodeApply() throws Exception {

		RetrieveByAuthorNode retrieveByAuthorNode = new RetrieveByAuthorNode(googleScholarService);

		Map<String, Object> input = Map.of(Request.PATENT_AUTHOR, List.of("Fang Wang"), Request.ENABLE_GOOGLE, true,
				Request.ENABLE_ARXIV, true, TranslatorNode.NODE_OUTPUT, List.of(
						new KeywordInfo(
								"Structured Query Language Translation",
								List.of("SQL Natural Language Translation", "SQL Statement to Natural Language",
										"Database Query Translation", "SQL to NLG"),
								List.of(), List.of("Natural Language Processing", "Semantic Conversion"), List.of()),
						new KeywordInfo("Structural Diagram",
								List.of("Query Statement Graph Structure", "SQL Graph Representation",
										"Relationship Graph", "Semantic Graph"),
								List.of(), List.of("Graph Data Structure", "Knowledge Graph"), List.of()),
						new KeywordInfo("Multi-order Adjacency Matrix",
								List.of("Multi-order Graph Adjacency Information", "High-order Neighbor Matrix",
										"Multi-scale Adjacency Matrix", "K-order Adjacency Matrix"),
								List.of("Single-order Adjacency Matrix", "First-order Adjacency Information"),
								List.of("Graph Neural Network Input", "Graph Topology Representation"), List.of()),
						new KeywordInfo("Graph Convolutional Network",
								List.of("GCN Model", "Graph Convolution Layer", "Graph Neural Network", "GNN Encoder"),
								List.of(), List.of("Deep Learning Model", "Neural Network Architecture"), List.of())));
		OverAllState overAllState = OverAllStateBuilder.builder().withData(input).build();
		Map<String, Object> map = retrieveByAuthorNode.apply(overAllState);
		assertNotNull(map);
		assertTrue(map.containsKey(RetrieveByAuthorNode.NODE_OUTPUT));
		System.out.println(new ObjectMapper().writeValueAsString(map.get(RetrieveByAuthorNode.NODE_OUTPUT)));
	}

}