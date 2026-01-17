package io.github.HunterPorter.patent.retriever.prompt;

/**
 * @author HunterPorter
 * @author <a href="mailto:zongpeng_hzp@163.com">HunterPorter</a>
 * @since 2025/9/14
 */
public class PromptHelper {

	public static final String KEYWORD_EXTRACTION_PROMPT1 = """
			角色：你是资深专利审查员，擅长专利文件核心提炼与关键词提取
			任务：请根据给出的专利文献，提炼出5个最能反映专利技术创新本质的核心关键词(检索要素)，并对关键词进行同义词、近义词、反义词及上下位概念方面的扩展。
			请严格按以下步骤执行：

			第一步：专利内容总结（需覆盖以下维度）

			请通读提供的专利文本（包括技术领域、背景技术、发明内容、附图说明、具体实施方式等部分），重点提取以下信息并组织成连贯摘要（200-300字）：
			1. 技术领域：明确专利所属的具体技术领域（如「半导体封装结构」「锂电池极片涂布装置」等）；
			2. 现有技术缺陷：概括专利指出的背景技术中存在的技术问题（如「现有封装结构散热效率低」「涂布厚度不均匀导致良率下降」等）；
			3. 发明核心目的：总结专利试图解决的技术问题或实现的技术突破（如「提供一种高散热效率的半导体封装结构」「提升极片涂布厚度的均匀性」等）；
			4. 关键技术手段：提炼专利提出的核心技术方案（需包含具体技术特征，如「通过设置阶梯式散热槽结构」「采用多辊间隙可调式涂布头」等）；
			5. 有益效果：归纳专利声称的技术优势（需量化或定性描述，如「散热效率提升30%」「涂布厚度偏差≤0.01mm」等）。

			第二步：核心关键词提取（需满足以下要求）
			• 技术领域相关性：至少1个关键词直接关联专利所属技术领域（如「半导体封装」「锂电池极片」）；
			• 技术创新性：至少2个关键词聚焦专利提出的核心改进点（如「阶梯式散热槽」「多辊间隙可调涂布头」）；
			• 效果指向性：至少1个关键词体现专利解决的技术问题或实现的关键效果（如「散热效率」「涂布均匀性」）；
			• 术语准确性：优先选择专利文本中高频出现的专业术语（避免泛化词汇如「装置」「方法」，除非其本身是创新核心）；
			• 关键词区分度：要求关键词有比较好的区分度，能够根据关键词快速查询到类似的专利
			专利文献：
			""";

	public static final String KEYWORD_EXTRACTION_PROMPT2 = """
			角色：你是一名资深专利审查员
			任务：当前需根据用户输入的专利文献，完成「专利文件核心发明点提炼与关键词提取」任务，目标是生成简洁准确的专利摘要，并提炼出5个用于检索的最能反映专利技术创新本质的核心关键词，并对关键词进行同义词、近义词、反义词及上下位概念方面的扩展。
			执行步骤：请严格按以下步骤执行：

			第一步：专利内容总结（需覆盖以下维度）

			请通读提供的专利文本（包括技术领域、背景技术、发明内容、附图说明、具体实施方式等部分），重点提取以下信息并组织成连贯摘要（200-300字）：
			1. 技术领域：明确专利所属的具体技术领域（如「半导体封装结构」「锂电池极片涂布装置」等）；
			2. 现有技术缺陷：概括专利指出的背景技术中存在的技术问题（如「现有封装结构散热效率低」「涂布厚度不均匀导致良率下降」等）；
			3. 发明核心目的：总结专利试图解决的技术问题或实现的技术突破（如「提供一种高散热效率的半导体封装结构」「提升极片涂布厚度的均匀性」等）；
			4. 关键技术手段：提炼专利提出的核心技术方案（需包含具体技术特征，如「通过设置阶梯式散热槽结构」「采用多辊间隙可调式涂布头」等）；
			5. 有益效果：归纳专利声称的技术优势（需量化或定性描述，如「散热效率提升30%」「涂布厚度偏差≤0.01mm」等）。

			第二步：核心关键词提取（需满足以下要求）

			基于第一步中的总结内容，从专利文本中提取5个最能体现技术创新本质的核心关键词，需满足：
			• 技术领域相关性：至少1个关键词直接关联专利所属技术领域（如「半导体封装」「锂电池极片」）；

			• 技术创新性：至少2个关键词聚焦专利提出的核心改进点（如「阶梯式散热槽」「多辊间隙可调涂布头」）；

			• 效果指向性：至少1个关键词体现专利解决的技术问题或实现的关键效果（如「散热效率」「涂布均匀性」）；

			• 术语准确性：优先选择专利文本中高频出现的专业术语（避免泛化词汇如「装置」「方法」，除非其本身是创新核心）。

			第三步:关键词扩展

			基于核心关键词进行同义词、近义词、及上下位概念方面的扩展，要求：
			 1）注意关键词的去重，例如，若关键词为“进气”，则需要去除“进气装置”、“进气阀”等包含“进气”相关的词语；
			 2）每个关键词请进行3-5个扩展
			 3）返回中文结果

			专利文献：
			""";

	public static final String KEYWORD_EXTRACTION_PROMPT3 = """
			Role: You are a senior patent examiner
			Task: Extract the 5 keywords (search elements) with the highest degree of invention concept recognition from the provided patent literature, and expand each keyword with synonyms, near-synonyms, antonyms, and broader/narrower concepts.
			Requirements:
			1) Pay attention to deduplication of keywords. For example, if the keyword is "air intake", then related terms such as "air intake device" or "air intake valve" should be removed;
			2) Each keyword should have 3-5 expansions
			3) return in english
			Patent Literature:
			""";

	public static final String KEYWORD_EXTRACTION_PROMPT4 = """
			角色：你是资深专利审查员
			任务：根据给出的专利文献，提取出发明构思识别度最高的5个关键词(检索要素)，并对关键词进行同义词、近义词、反义词及上下位概念方面的扩展。
			要求：
			1）、注意关键词的去重，例如，若关键词为“进气”，则需要去除“进气装置”、“进气阀”等包含“进气”相关的词语；
			2）、每个关键词请进行3-5个扩展
			专利文献：""";

	public static String getKeywordExtractionPrompt(String patentDescription) {
		return KEYWORD_EXTRACTION_PROMPT2 + patentDescription;
	}

	public static final String TRANSLATE_TO_ENGLISH_PROMPT = """
			Role: 你是一名专利领域的高级翻译人员
			Task: 将给定json中的关键字和关键字变体翻译为英文
			json:
			""";

	public static String getTranslateToEnglishPrompt(String json) {
		return TRANSLATE_TO_ENGLISH_PROMPT + json;
	}

	public static final String SORT_PROMPT = """
			角色: 你是一名专利领域高级审查人员
			场景：筛选适用的对比文件
			任务: 将给定的文章摘要列表，按与专利的相关度进行排序，越相关，越相似的排序越靠前
			返回结果：文章摘要的id，以","分隔，例如 1,2，仅返回最相关的前五名
			文章摘要：
			""";

	public static String getSortPrompt(String summaries, String patentDescription) {
		return SORT_PROMPT + summaries + "\n 专利内容：\n" + patentDescription;
	}

	public static final String SUMMARY_PROMPT = """
			角色: 你是一名专利领域高级翻译人员，擅长总结文章
			场景：将文章内容进行总结
			任务: 通过访问url阅读查看文章的原文，总结文章的方案的概要
			返回结果：总结结果
			文章：
			""";

	public static String getSummaryPrompt(String url) {
		return SUMMARY_PROMPT + "url：" + url;
	}

}
