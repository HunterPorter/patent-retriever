document.addEventListener('DOMContentLoaded', function() {
    const form = document.getElementById('patentForm');
    const loadingDiv = document.getElementById('loading');
    const resultTabs = document.getElementById('resultTabs');
    const tabButtons = document.querySelectorAll('.tab-button');
    const tabContents = document.querySelectorAll('.result-tab-content');
    
    // 子标签页相关元素
    const subTabButtons = document.querySelectorAll('.sub-tab-button');
    const subTabContents = document.querySelectorAll('.sub-tab-content');

    // 标签页切换功能
    tabButtons.forEach(button => {
        button.addEventListener('click', () => {
            const tabName = button.getAttribute('data-tab');
            
            // 更新激活的标签按钮
            tabButtons.forEach(btn => btn.classList.remove('active'));
            button.classList.add('active');
            
            // 显示对应的内容区域
            tabContents.forEach(content => {
                content.classList.add('hidden');
                if (content.id === tabName) {
                    content.classList.remove('hidden');
                }
            });
        });
    });
    
    // 子标签页切换功能
    subTabButtons.forEach(button => {
        button.addEventListener('click', () => {
            const subTabName = button.getAttribute('data-sub-tab');
            
            // 更新激活的子标签按钮
            subTabButtons.forEach(btn => btn.classList.remove('active'));
            button.classList.add('active');
            
            // 显示对应的子内容区域
            subTabContents.forEach(content => {
                content.classList.add('hidden');
                if (content.id === subTabName) {
                    content.classList.remove('hidden');
                }
            });
        });
    });

    form.addEventListener('submit', async function(e) {
        e.preventDefault();
        
        // 显示加载状态
        loadingDiv.classList.remove('hidden');
        resultTabs.classList.add('hidden');
        tabContents.forEach(content => content.classList.add('hidden'));
        document.getElementById('keywordTop5Result').classList.remove('hidden');
        
        // 获取关键词JSON数据
        let keywordInfos = null;
        const keywordJson = document.getElementById('keywordJson').value.trim();
        if (keywordJson) {
            try {
                keywordInfos = JSON.parse(keywordJson);
            } catch (parseError) {
                alert('关键词JSON格式错误: ' + parseError.message);
                loadingDiv.classList.add('hidden');
                return;
            }
        }
        
        // 构建请求数据
        const requestData = {
            patent_content: document.getElementById('patentContent').value,
            patent_date: document.getElementById('patentDate').value,
            patent_author: document.getElementById('patentAuthor').value.split(',').map(s => s.trim()).filter(s => s),
            enable_arxiv: document.getElementById('enableArxiv').checked,
            arxiv_max_result: parseInt(document.getElementById('arxivMaxResult').value),
            enable_google: document.getElementById('enableGoogle').checked,
            google_max_result: parseInt(document.getElementById('googleMaxResult').value),
            enable_baidu: document.getElementById('enableBaidu').checked,
            baidu_max_result: parseInt(document.getElementById('baiduMaxResult').value),
            enable_metaso: document.getElementById('enableMetaso').checked,
            metaso_max_result: parseInt(document.getElementById('metasoMaxResult').value),
            enable_think: document.getElementById('enableThink').checked,
            enable_summary:document.getElementById('enableSummary').checked
        };
        
        // 如果提供了关键词JSON，则添加到请求中
        if (keywordInfos) {
            requestData.keywordInfos = keywordInfos;
        }
        
        try {
            const response = await fetch('/chat/call', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(requestData)
            });
            
            const data = await response.text();
            
            try {
                const resultData = JSON.parse(data);
                displayResults(resultData);
                resultTabs.classList.remove('hidden');
            } catch (parseError) {
                document.getElementById('keywordTop5ResultContent').innerHTML = '<pre>' + data + '</pre>';
                resultTabs.classList.remove('hidden');
            }
        } catch (error) {
            document.getElementById('keywordTop5ResultContent').textContent = '请求出错: ' + error.message;
            resultTabs.classList.remove('hidden');
        } finally {
            loadingDiv.classList.add('hidden');
        }
    });

    function displayResults(data) {
        // 显示关键字检索结果Top5
        displayKeywordTop5Results(data.keywordTop5Result || []);
        
        // 显示作者检索结果Top5
        displayAuthorTop5Results(data.authorTop5Result || []);
        
        // 显示关键字全量检索结果 (对应 retrieve_results)
        displayKeywordSearchResults(data.retrieve_results || {});
        
        // 显示作者全量检索结果 (对应 retrieve_author_results)
        displayAuthorSearchResults(data.retrieve_author_results || {});
        
        // 显示关键字信息 (对应 keyword_extract_results)
        displayKeywordInfo(data.keyword_extract_results || []);
    }

    function displayKeywordTop5Results(results) {
        const container = document.getElementById('keywordTop5ResultContent');
        
        if (!results || results.length === 0) {
            container.innerHTML = '<p class="no-data">无关键字检索结果Top5</p>';
            return;
        }
        
        let html = '';
        results.forEach((result, index) => {
            html += `
                <div class="result-item">
                    <h4>${index + 1}. ${result.title || '无标题'}</h4>
                    ${result.published ? `<p><strong>发布日期:</strong> ${result.published}</p>` : ''}
                    ${result.authors ? `<p><strong>作者:</strong> ${Array.isArray(result.authors) ? result.authors.join(', ') : result.authors}</p>` : ''}
                    ${result.summary ? `<p><strong>摘要:</strong> ${result.summary}</p>` : ''}
                    ${result.finalResult ? `<p><strong>最终结果:</strong> ${result.finalResult}</p>` : ''}
                    ${result.entryId ? `<p><strong>链接:</strong> <a href="${result.entryId}" target="_blank">${result.entryId}</a></p>` : ''}
                    ${result.pdfUrl ? `<p><strong>PDF:</strong> <a href="${result.pdfUrl}" target="_blank">${result.pdfUrl}</a></p>` : ''}
                    ${result.doi ? `<p><strong>DOI:</strong> ${result.doi}</p>` : ''}
                    ${result.queryParam ? `<p><strong>查询参数:</strong> ${result.queryParam}</p>` : ''}
                    ${result.paramCount ? `<p><strong>参数数量:</strong> ${result.paramCount}</p>` : ''}
                </div>
            `;
        });
        
        container.innerHTML = html;
    }
    
    function displayAuthorTop5Results(results) {
        const container = document.getElementById('authorTop5ResultContent');
        
        if (!results || results.length === 0) {
            container.innerHTML = '<p class="no-data">无作者检索结果Top5</p>';
            return;
        }
        
        let html = '';
        results.forEach((result, index) => {
            html += `
                <div class="result-item">
                    <h4>${index + 1}. ${result.title || '无标题'}</h4>
                    ${result.published ? `<p><strong>发布日期:</strong> ${result.published}</p>` : ''}
                    ${result.authors ? `<p><strong>作者:</strong> ${Array.isArray(result.authors) ? result.authors.join(', ') : result.authors}</p>` : ''}
                    ${result.summary ? `<p><strong>摘要:</strong> ${result.summary}</p>` : ''}
                    ${result.finalResult ? `<p><strong>最终结果:</strong> ${result.finalResult}</p>` : ''}
                    ${result.entryId ? `<p><strong>链接:</strong> <a href="${result.entryId}" target="_blank">${result.entryId}</a></p>` : ''}
                    ${result.pdfUrl ? `<p><strong>PDF:</strong> <a href="${result.pdfUrl}" target="_blank">${result.pdfUrl}</a></p>` : ''}
                    ${result.doi ? `<p><strong>DOI:</strong> ${result.doi}</p>` : ''}
                    ${result.queryParam ? `<p><strong>查询参数:</strong> ${result.queryParam}</p>` : ''}
                    ${result.paramCount ? `<p><strong>参数数量:</strong> ${result.paramCount}</p>` : ''}
                </div>
            `;
        });
        
        container.innerHTML = html;
    }

    function displayKeywordSearchResults(results) {
        const container = document.getElementById('keywordSearchContent');
        
        if (!results) {
            container.innerHTML = '<p class="no-data">无关键字检索结果</p>';
            return;
        }
        
        // 显示Google检索结果
        let html = '<h4>Google检索结果</h4>';
        const googleResults = results.google_result || [];
        if (googleResults.length === 0) {
            html += '<p class="no-data">无Google检索结果</p>';
        } else {
            googleResults.forEach((result, index) => {
                html += `
                    <div class="result-item">
                        <h5>${index + 1}. ${result.title || '无标题'}</h5>
                        ${result.published ? `<p><strong>发布日期:</strong> ${result.published}</p>` : ''}
                        ${result.authors ? `<p><strong>作者:</strong> ${Array.isArray(result.authors) ? result.authors.join(', ') : result.authors}</p>` : ''}
                        ${result.summary ? `<p><strong>摘要:</strong> ${result.summary}</p>` : ''}
                        ${result.finalResult ? `<p><strong>最终结果:</strong> ${result.finalResult}</p>` : ''}
                        ${result.entryId ? `<p><strong>链接:</strong> <a href="${result.entryId}" target="_blank">${result.entryId}</a></p>` : ''}
                        ${result.pdfUrl ? `<p><strong>PDF:</strong> <a href="${result.pdfUrl}" target="_blank">${result.pdfUrl}</a></p>` : ''}
                        ${result.doi ? `<p><strong>DOI:</strong> ${result.doi}</p>` : ''}
                    </div>
                `;
            });
        }
        
        // 显示Arxiv检索结果
        html += '<h4>Arxiv检索结果</h4>';
        const arxivResults = results.arxiv_result || [];
        if (arxivResults.length === 0) {
            html += '<p class="no-data">无Arxiv检索结果</p>';
        } else {
            arxivResults.forEach((result, index) => {
                html += `
                    <div class="result-item">
                        <h5>${index + 1}. ${result.title || '无标题'}</h5>
                        ${result.published ? `<p><strong>发布日期:</strong> ${result.published}</p>` : ''}
                        ${result.authors ? `<p><strong>作者:</strong> ${Array.isArray(result.authors) ? result.authors.join(', ') : result.authors}</p>` : ''}
                        ${result.summary ? `<p><strong>摘要:</strong> ${result.summary}</p>` : ''}
                        ${result.finalResult ? `<p><strong>最终结果:</strong> ${result.finalResult}</p>` : ''}
                        ${result.entryId ? `<p><strong>链接:</strong> <a href="${result.entryId}" target="_blank">${result.entryId}</a></p>` : ''}
                        ${result.pdfUrl ? `<p><strong>PDF:</strong> <a href="${result.pdfUrl}" target="_blank">${result.pdfUrl}</a></p>` : ''}
                        ${result.doi ? `<p><strong>DOI:</strong> ${result.doi}</p>` : ''}
                        ${result.primaryCategory ? `<p><strong>主要分类:</strong> ${result.primaryCategory}</p>` : ''}
                    </div>
                `;
            });
        }
        
        // 显示百度检索结果
        html += '<h4>百度检索结果</h4>';
        const baiduResults = results.baidu_result || [];
        if (baiduResults.length === 0) {
            html += '<p class="no-data">无百度检索结果</p>';
        } else {
            baiduResults.forEach((result, index) => {
                html += `
                    <div class="result-item">
                        <h5>${index + 1}. ${result.title || '无标题'}</h5>
                        ${result.published ? `<p><strong>发布日期:</strong> ${result.published}</p>` : ''}
                        ${result.authors ? `<p><strong>作者:</strong> ${Array.isArray(result.authors) ? result.authors.join(', ') : result.authors}</p>` : ''}
                        ${result.summary ? `<p><strong>摘要:</strong> ${result.summary}</p>` : ''}
                        ${result.finalResult ? `<p><strong>最终结果:</strong> ${result.finalResult}</p>` : ''}
                        ${result.entryId ? `<p><strong>链接:</strong> <a href="${result.entryId}" target="_blank">${result.entryId}</a></p>` : ''}
                        ${result.pdfUrl ? `<p><strong>PDF:</strong> <a href="${result.pdfUrl}" target="_blank">${result.pdfUrl}</a></p>` : ''}
                        ${result.doi ? `<p><strong>DOI:</strong> ${result.doi}</p>` : ''}
                    </div>
                `;
            });
        }
        
        // 显示秘塔检索结果
        html += '<h4>秘塔检索结果</h4>';
        const metasoResults = results.metaso_result || [];
        if (metasoResults.length === 0) {
            html += '<p class="no-data">无秘塔检索结果</p>';
        } else {
            metasoResults.forEach((result, index) => {
                html += `
                    <div class="result-item">
                        <h5>${index + 1}. ${result.title || '无标题'}</h5>
                        ${result.published ? `<p><strong>发布日期:</strong> ${result.published}</p>` : ''}
                        ${result.authors ? `<p><strong>作者:</strong> ${Array.isArray(result.authors) ? result.authors.join(', ') : result.authors}</p>` : ''}
                        ${result.summary ? `<p><strong>摘要:</strong> ${result.summary}</p>` : ''}
                        ${result.finalResult ? `<p><strong>最终结果:</strong> ${result.finalResult}</p>` : ''}
                        ${result.entryId ? `<p><strong>链接:</strong> <a href="${result.entryId}" target="_blank">${result.entryId}</a></p>` : ''}
                        ${result.pdfUrl ? `<p><strong>PDF:</strong> <a href="${result.pdfUrl}" target="_blank">${result.pdfUrl}</a></p>` : ''}
                        ${result.doi ? `<p><strong>DOI:</strong> ${result.doi}</p>` : ''}
                    </div>
                `;
            });
        }
        
        container.innerHTML = html;
    }

    function displayAuthorSearchResults(results) {
        const container = document.getElementById('authorSearchContent');
        
        if (!results) {
            container.innerHTML = '<p class="no-data">无作者检索结果</p>';
            return;
        }
        
        let html = '';
        
        // 显示Arxiv作者检索结果
        html += '<h4>Arxiv作者检索结果</h4>';
        const arxivAuthorResults = results.arxiv_author_result || [];
        if (arxivAuthorResults.length === 0) {
            html += '<p class="no-data">无Arxiv作者检索结果</p>';
        } else {
            arxivAuthorResults.forEach((result, index) => {
                html += `
                    <div class="result-item">
                        <h5>${index + 1}. ${result.title || '无标题'}</h5>
                        ${result.published ? `<p><strong>发布日期:</strong> ${result.published}</p>` : ''}
                        ${result.authors ? `<p><strong>作者:</strong> ${Array.isArray(result.authors) ? result.authors.join(', ') : result.authors}</p>` : ''}
                        ${result.summary ? `<p><strong>摘要:</strong> ${result.summary}</p>` : ''}
                        ${result.finalResult ? `<p><strong>最终结果:</strong> ${result.finalResult}</p>` : ''}
                        ${result.entryId ? `<p><strong>链接:</strong> <a href="${result.entryId}" target="_blank">${result.entryId}</a></p>` : ''}
                        ${result.pdfUrl ? `<p><strong>PDF:</strong> <a href="${result.pdfUrl}" target="_blank">${result.pdfUrl}</a></p>` : ''}
                        ${result.doi ? `<p><strong>DOI:</strong> ${result.doi}</p>` : ''}
                        ${result.primaryCategory ? `<p><strong>主要分类:</strong> ${result.primaryCategory}</p>` : ''}
                    </div>
                `;
            });
        }
        
        // 显示Google作者检索结果
        html += '<h4>Google作者检索结果</h4>';
        const googleAuthorResults = results.google_author_result || [];
        if (googleAuthorResults.length === 0) {
            html += '<p class="no-data">无Google作者检索结果</p>';
        } else {
            googleAuthorResults.forEach((result, index) => {
                html += `
                    <div class="result-item">
                        <h5>${index + 1}. ${result.title || '无标题'}</h5>
                        ${result.published ? `<p><strong>发布日期:</strong> ${result.published}</p>` : ''}
                        ${result.authors ? `<p><strong>作者:</strong> ${Array.isArray(result.authors) ? result.authors.join(', ') : result.authors}</p>` : ''}
                        ${result.summary ? `<p><strong>摘要:</strong> ${result.summary}</p>` : ''}
                        ${result.finalResult ? `<p><strong>最终结果:</strong> ${result.finalResult}</p>` : ''}
                        ${result.entryId ? `<p><strong>链接:</strong> <a href="${result.entryId}" target="_blank">${result.entryId}</a></p>` : ''}
                        ${result.pdfUrl ? `<p><strong>PDF:</strong> <a href="${result.pdfUrl}" target="_blank">${result.pdfUrl}</a></p>` : ''}
                        ${result.doi ? `<p><strong>DOI:</strong> ${result.doi}</p>` : ''}
                    </div>
                `;
            });
        }
        
        container.innerHTML = html;
    }

    function displayKeywordInfo(keywords) {
        const container = document.getElementById('keywordInfoContent');
        
        if (!keywords || keywords.length === 0) {
            container.innerHTML = '<p class="no-data">无关键字信息</p>';
            return;
        }
        
        let html = '';
        keywords.forEach((keywordInfo, index) => {
            html += `
                <div class="keyword-card">
                    <h4>关键字 ${index + 1}: ${keywordInfo.keyword || '无'}</h4>
                    
                    <div class="keyword-section">
                        <h5>相关词</h5>
                        ${renderKeywordList(keywordInfo.keywordVariants)}
                    </div>
                    
                    <div class="keyword-section">
                        <h5>反义词</h5>
                        ${renderKeywordList(keywordInfo.antonyms)}
                    </div>
                    
                    <div class="keyword-section">
                        <h5>上位词</h5>
                        ${renderKeywordList(keywordInfo.hypernyms)}
                    </div>
                    
                    <div class="keyword-section">
                        <h5>下位词</h5>
                        ${renderKeywordList(keywordInfo.hyponyms)}
                    </div>
                </div>
            `;
        });
        
        container.innerHTML = html;
    }

    function renderKeywordList(list) {
        if (!Array.isArray(list) || list.length === 0) {
            return '<p class="no-data">无相关词汇</p>';
        }

        let html = '<div class="keyword-list">';
        list.forEach(item => {
            html += `<span class="keyword-item">${item}</span>`;
        });
        html += '</div>';
        return html;
    }
});