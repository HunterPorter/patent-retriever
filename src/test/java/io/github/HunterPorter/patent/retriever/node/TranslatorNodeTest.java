package io.github.HunterPorter.patent.retriever.node;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.OverAllStateBuilder;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.HunterPorter.patent.retriever.graph.PatentRetrieverProperties;
import io.github.HunterPorter.patent.retriever.graph.node.KeywordExtractorNode;
import io.github.HunterPorter.patent.retriever.graph.node.TranslatorNode;
import io.github.HunterPorter.patent.retriever.graph.node.dto.KeywordInfo;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class TranslatorNodeTest {

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private ChatClient.Builder chatClientBuilder;

	@Test
	void testTranslatorNodeCreation() throws Exception {

		TranslatorNode translatorNode = new TranslatorNode(chatClientBuilder, objectMapper);

		Map<String, Object> input = Map.of(KeywordExtractorNode.NODE_OUTPUT,
				List.of(new KeywordInfo("结构化查询语言翻译", List.of("SQL自然语言翻译", "SQL语句转自然语言", "数据库查询语句翻译", "SQL到NLG"),
						List.of(), List.of("自然语言处理", "语义转换"), List.of()),
						new KeywordInfo("结构图", List.of("查询语句图结构", "SQL图表示", "关系图谱", "语义图"), List.of(),
								List.of("图数据结构", "知识图谱"), List.of()),
						new KeywordInfo("多阶邻接矩阵", List.of("多阶图邻接信息", "高阶邻居矩阵", "多尺度邻接矩阵", "K阶邻接矩阵"),
								List.of("单阶邻接矩阵", "一阶邻接信息"), List.of("图神经网络输入", "图拓扑表示"), List.of()),
						new KeywordInfo("图卷积网络", List.of("GCN模型", "图卷积层", "图神经网络", "GNN编码器"), List.of(),
								List.of("深度学习模型", "神经网络架构"), List.of())));
		OverAllState overAllState = OverAllStateBuilder.builder().withData(input).build();
		Map<String, Object> map = translatorNode.apply(overAllState);
		assertNotNull(map);
		assertTrue(map.containsKey(TranslatorNode.NODE_OUTPUT));
		System.out.println(objectMapper.writeValueAsString(map.get(TranslatorNode.NODE_OUTPUT)));
	}

}