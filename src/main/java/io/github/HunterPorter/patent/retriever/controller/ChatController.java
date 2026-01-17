package io.github.HunterPorter.patent.retriever.controller;

import com.alibaba.cloud.ai.graph.CompileConfig;
import com.alibaba.cloud.ai.graph.CompiledGraph;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.RunnableConfig;
import com.alibaba.cloud.ai.graph.StateGraph;
import com.alibaba.cloud.ai.graph.checkpoint.config.SaverConfig;
import com.alibaba.cloud.ai.graph.checkpoint.constant.SaverEnum;
import com.alibaba.cloud.ai.graph.exception.GraphRunnerException;
import com.alibaba.cloud.ai.graph.exception.GraphStateException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.HunterPorter.patent.retriever.graph.PatentRetrieverGraphConfig;
import io.github.HunterPorter.patent.retriever.graph.PatentRetrieverProperties;
import io.github.HunterPorter.patent.retriever.graph.node.KeywordExtractorNode;
import io.github.HunterPorter.patent.retriever.graph.node.dto.KeywordInfo;
import io.github.HunterPorter.patent.retriever.service.KeywordExtractService;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.random.RandomGenerator;

/**
 * @author HunterPorter
 * @author <a href="mailto:zongpeng_hzp@163.com">HunterPorter</a>
 * @since 2025/9/14
 */
@RestController
@RequestMapping("/chat")
public class ChatController {

	private static final Logger logger = LoggerFactory.getLogger(ChatController.class);

	private final StateGraph stateGraph;
	private final CompiledGraph compiledGraph;

	private final ObjectMapper objectMapper;

	private final KeywordExtractService keywordExtractService;

	private final PatentRetrieverProperties patentRetrieverProperties;

	@Autowired
	public ChatController(StateGraph stateGraph, PatentRetrieverProperties patentRetrieverProperties,
			ObjectMapper objectMapper, KeywordExtractService keywordExtractService) throws GraphStateException {
		this.objectMapper = objectMapper;
		this.stateGraph = stateGraph;
		this.keywordExtractService = keywordExtractService;
		this.patentRetrieverProperties = patentRetrieverProperties;
		CompileConfig compileConfig = CompileConfig.builder()
				.saverConfig(SaverConfig.builder().build())
			.build();
		this.compiledGraph = stateGraph.compile(compileConfig);
    }

	@PostMapping("/call")
	public String call(@RequestBody Request request) {
		try {
			Map<String, Object> map = buildMap(request);

//			CompiledGraph compiledGraph = stateGraph.compile(); 方法一：每次编译；方法二：随机threadId；方法三：compileConfig指定不使用Saver
			compiledGraph.setMaxIterations(patentRetrieverProperties.getMaxIterations());
			OverAllState overAllState = compiledGraph.call(map, RunnableConfig.builder().threadId(UUID.randomUUID().toString()).build())
					.orElseThrow(() -> {
						logger.error("graph invoke fail, stateMap: {}", map);
						return new GraphRunnerException("图运行失败");
					});
			return objectMapper
				.writeValueAsString(overAllState.value(PatentRetrieverGraphConfig.GRAPH_OUTPUT, List.of()));
//			return getTestResult();
		}
		catch (Exception e) {
			logger.error("call Exception: {}", e.getMessage(), e);
			return "Error: " + e.getMessage();
		}
	}

    private String getTestResult() throws IOException {
        Resource resource = new ClassPathResource("testResult.json");
        InputStream inputStream = resource.getInputStream();
        String content = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        inputStream.close();
        return content;
    }

	@NotNull
	private static Map<String, Object> buildMap(Request request) {
		Map<String, Object> map = new HashMap<>();
		map.put(Request.PATENT_CONTENT, request.patentContent());
		map.put(Request.PATENT_DATE, request.patentDate());
		map.put(Request.PATENT_AUTHOR, request.patentAuthor());
		map.put(Request.ENABLE_ARXIV, request.enableArxiv());
		map.put(Request.ARXIV_MAX_RESULT, request.arxivMaxResult());
		map.put(Request.ENABLE_GOOGLE, request.enableGoogle());
		map.put(Request.GOOGLE_MAX_RESULT, request.googleMaxResult());
		map.put(Request.ENABLE_BAIDU, request.enableBaidu());
		map.put(Request.BAIDU_MAX_RESULT, request.baiduMaxResult());
		map.put(Request.ENABLE_METASO, request.enableMetaso());
		map.put(Request.METASO_MAX_RESULT, request.metasoMaxResult());
		map.put(Request.ENABLE_THINK, request.enableThink());
		map.put(Request.ENABLE_SUMMARY, request.enableSummary());
		map.put(KeywordExtractorNode.NODE_OUTPUT, request.keywordInfos());
		return map;
	}

	@PostMapping("/keyword")
	public String keyword(@RequestBody Request request) {
		try {

			List<KeywordInfo> keywordInfos = keywordExtractService.extract(request.patentContent(),
					request.enableThink());
			logger.info("extract keyword finish : {}", keywordInfos);
			return objectMapper.writeValueAsString(keywordInfos);
		}
		catch (Exception e) {
			logger.error("keyword extract Exception: {}", e.getMessage(), e);
			return "Error: " + e.getMessage();
		}
	}



}
