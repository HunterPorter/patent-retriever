package io.github.HunterPorter.patent.retriever.graph.node.dto;

import java.util.List;

public record KeywordInfo(String keyword, List<String> keywordVariants, List<String> antonyms, List<String> hypernyms,
		List<String> hyponyms) {
}
