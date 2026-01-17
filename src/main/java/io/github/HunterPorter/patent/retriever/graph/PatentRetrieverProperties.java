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

import org.springframework.boot.context.properties.ConfigurationProperties;


/**
 * @author HunterPorter
 * @author <a href="mailto:zongpeng_hzp@163.com">HunterPorter</a>
 * @since 2025/9/14
 */
@ConfigurationProperties(prefix = PatentRetrieverProperties.PREFIX)
public class PatentRetrieverProperties {

	public static final String PREFIX = "patent-retriever";

	/**
	 * Parallel node count
	 */
	private Integer parallelNodeCount = 4;

	/**
	 * 图执行的最大迭代次数
	 */
	private int maxIterations = 50;

	private String exportPath;

	private String model;

	public int getMaxIterations() {
		return maxIterations;
	}

	public void setMaxIterations(int maxIterations) {
		this.maxIterations = maxIterations;
	}

	public Integer getParallelNodeCount() {
		return parallelNodeCount;
	}

	public void setParallelNodeCount(Integer parallelNodeCount) {
		this.parallelNodeCount = parallelNodeCount;
	}

	public String getExportPath() {
		return exportPath;
	}

	public void setExportPath(String exportPath) {
		this.exportPath = exportPath;
	}

	public String getModel() {
		return model;
	}

	public void setModel(String model) {
		this.model = model;
	}
}
