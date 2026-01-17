document.addEventListener('DOMContentLoaded', function() {
    const form = document.getElementById('keywordForm');
    const resultDiv = document.getElementById('result');
    const loadingDiv = document.getElementById('loading');
    const resultActionsDiv = document.getElementById('resultActions');
    const copyBtn = document.getElementById('copyBtn');
    let lastResult = null;
    let displayResult = null;

    form.addEventListener('submit', async function(e) {
        e.preventDefault();
        
        // 显示加载状态
        loadingDiv.classList.remove('hidden');
        resultDiv.innerHTML = '';
        resultActionsDiv.classList.add('hidden');
        lastResult = null;
        displayResult = null;
        
        // 构建请求数据
        const requestData = {
            patent_content: document.getElementById('patentContent').value,
            enable_think: document.getElementById('enableThink').checked
        };
        
        try {
            const response = await fetch('/chat/keyword', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(requestData)
            });
            
            const data = await response.text();
            
            try {
                const keywords = JSON.parse(data);
                lastResult = keywords;
                displayResult = JSON.parse(JSON.stringify(keywords)); // 深拷贝
                displayKeywords(displayResult);
                resultActionsDiv.classList.remove('hidden');
            } catch (parseError) {
                resultDiv.innerHTML = '<pre>' + data + '</pre>';
            }
        } catch (error) {
            resultDiv.innerHTML = '<p>请求出错: ' + error.message + '</p>';
        } finally {
            loadingDiv.classList.add('hidden');
        }
    });

    // 使用事件委托处理删除按钮点击事件
    resultDiv.addEventListener('click', function(e) {
        if (e.target.classList.contains('delete-word')) {
            const keywordItem = e.target.closest('.keyword-item');
            const section = e.target.closest('.keyword-section');
            const card = e.target.closest('.keyword-card');
            
            // 获取索引信息
            const cardIndex = parseInt(card.dataset.index);
            const sectionType = section.dataset.type;
            const wordIndex = parseInt(keywordItem.dataset.index);
            
            // 从显示结果中移除该词条
            if (displayResult && displayResult[cardIndex] && displayResult[cardIndex][sectionType]) {
                displayResult[cardIndex][sectionType].splice(wordIndex, 1);
                
                // 重新渲染显示结果
                displayKeywords(displayResult);
            }
        }
    });

    copyBtn.addEventListener('click', function() {
        if (displayResult) {
            // 复制当前显示的调整后结果
            const jsonStr = JSON.stringify(displayResult, null, 2);
            navigator.clipboard.writeText(jsonStr).then(() => {
                // 显示复制成功提示
                const originalText = copyBtn.textContent;
                copyBtn.textContent = '已复制!';
                setTimeout(() => {
                    copyBtn.textContent = originalText;
                }, 2000);
            }).catch(err => {
                console.error('复制失败: ', err);
                alert('复制失败: ' + err.message);
            });
        }
    });

    function displayKeywords(keywords) {
        if (!Array.isArray(keywords) || keywords.length === 0) {
            resultDiv.innerHTML = '<p class="no-data">未提取到关键词</p>';
            return;
        }

        let html = '';
        keywords.forEach((keywordInfo, cardIndex) => {
            html += `
                <div class="keyword-card" data-index="${cardIndex}">
                    <h3>关键词 ${cardIndex + 1}: ${keywordInfo.keyword || '无'}</h3>
                    
                    <div class="keyword-section" data-type="keywordVariants">
                        <h4>相关词</h4>
                        ${renderKeywordList(keywordInfo.keywordVariants, 'keywordVariants', cardIndex)}
                    </div>
                    
                    <div class="keyword-section" data-type="antonyms">
                        <h4>反义词</h4>
                        ${renderKeywordList(keywordInfo.antonyms, 'antonyms', cardIndex)}
                    </div>
                    
                    <div class="keyword-section" data-type="hypernyms">
                        <h4>上位词 (Hypernyms)</h4>
                        ${renderKeywordList(keywordInfo.hypernyms, 'hypernyms', cardIndex)}
                    </div>
                    
                    <div class="keyword-section" data-type="hyponyms">
                        <h4>下位词 (Hyponyms)</h4>
                        ${renderKeywordList(keywordInfo.hyponyms, 'hyponyms', cardIndex)}
                    </div>
                </div>
            `;
        });

        resultDiv.innerHTML = html;
    }

    function renderKeywordList(list, type, cardIndex) {
        if (!Array.isArray(list) || list.length === 0) {
            return '<p class="no-data">无相关词汇</p>';
        }

        let html = '<div class="keyword-list">';
        list.forEach((item, wordIndex) => {
            html += `
                <span class="keyword-item" data-index="${wordIndex}">
                    ${item}
                    <span class="delete-word" title="删除该词">x</span>
                </span>
            `;
        });
        html += '</div>';
        return html;
    }
});