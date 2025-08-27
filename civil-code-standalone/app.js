// 民法典单机学习系统 - 主要逻辑

class CivilCodeLearningSystem {
    constructor() {
        this.articles = [];
        this.chapters = [];
        this.currentArticle = null;
        this.currentMode = 'browse';
        this.learnedArticles = new Set();
        this.bookmarkedArticles = new Set();
        this.notes = new Map();
        this.quizQuestions = [];
        this.currentQuiz = null;
        
        this.init();
    }

    async init() {
        await this.loadCivilCodeData();
        this.setupEventListeners();
        this.renderChapterList();
        this.loadUserProgress();
        this.updateStats();
    }

    // 加载民法典数据
    async loadCivilCodeData() {
        // 模拟民法典数据 - 实际项目中可以从文件加载
        this.articles = [
            {
                id: 1,
                chapter: "第一编 总则",
                section: "第一章 基本规定",
                number: "第一条",
                content: "为了保护民事主体的合法权益，调整民事关系，维护社会和经济秩序，适应中国特色社会主义发展要求，弘扬社会主义核心价值观，根据宪法，制定本法。",
                keywords: ["民事主体", "合法权益", "民事关系", "社会主义核心价值观"]
            },
            {
                id: 2,
                chapter: "第一编 总则",
                section: "第一章 基本规定",
                number: "第二条",
                content: "民法调整平等主体的自然人、法人和非法人组织之间的人身关系和财产关系。",
                keywords: ["平等主体", "自然人", "法人", "人身关系", "财产关系"]
            },
            {
                id: 3,
                chapter: "第一编 总则",
                section: "第一章 基本规定",
                number: "第三条",
                content: "民事主体的人身权利、财产权利以及其他合法权益受法律保护，任何组织或者个人不得侵犯。",
                keywords: ["人身权利", "财产权利", "法律保护", "不得侵犯"]
            },
            {
                id: 4,
                chapter: "第一编 总则",
                section: "第一章 基本规定",
                number: "第四条",
                content: "民事主体在民事活动中的法律地位一律平等。",
                keywords: ["法律地位", "一律平等"]
            },
            {
                id: 5,
                chapter: "第一编 总则",
                section: "第一章 基本规定",
                number: "第五条",
                content: "民事主体从事民事活动，应当遵循自愿原则，按照自己的意思设立、变更、终止民事法律关系。",
                keywords: ["自愿原则", "民事法律关系", "设立", "变更", "终止"]
            },
            {
                id: 6,
                chapter: "第一编 总则",
                section: "第二章 自然人",
                number: "第十三条",
                content: "自然人从出生时起到死亡时止，具有民事权利能力，依法享有民事权利，承担民事义务。",
                keywords: ["自然人", "民事权利能力", "民事权利", "民事义务"]
            },
            {
                id: 7,
                chapter: "第一编 总则",
                section: "第二章 自然人",
                number: "第十七条",
                content: "十八周岁以上的自然人为成年人。不满十八周岁的自然人为未成年人。",
                keywords: ["成年人", "未成年人", "十八周岁"]
            },
            {
                id: 8,
                chapter: "第一编 总则",
                section: "第二章 自然人",
                number: "第十八条",
                content: "成年人为完全民事行为能力人，可以独立实施民事法律行为。",
                keywords: ["完全民事行为能力人", "独立实施", "民事法律行为"]
            }
        ];

        // 生成章节列表
        this.chapters = this.generateChapterList();
        
        // 生成测试题目
        this.generateQuizQuestions();
    }

    // 生成章节列表
    generateChapterList() {
        const chapterMap = new Map();
        
        this.articles.forEach(article => {
            if (!chapterMap.has(article.chapter)) {
                chapterMap.set(article.chapter, {
                    name: article.chapter,
                    sections: new Map(),
                    count: 0
                });
            }
            
            const chapter = chapterMap.get(article.chapter);
            if (!chapter.sections.has(article.section)) {
                chapter.sections.set(article.section, {
                    name: article.section,
                    articles: [],
                    count: 0
                });
            }
            
            chapter.sections.get(article.section).articles.push(article);
            chapter.sections.get(article.section).count++;
            chapter.count++;
        });
        
        return Array.from(chapterMap.values());
    }

    // 生成测试题目
    generateQuizQuestions() {
        this.quizQuestions = this.articles.map(article => {
            const wrongOptions = this.articles
                .filter(a => a.id !== article.id)
                .sort(() => Math.random() - 0.5)
                .slice(0, 3)
                .map(a => a.content);
            
            const options = [article.content, ...wrongOptions].sort(() => Math.random() - 0.5);
            
            return {
                id: article.id,
                question: `以下哪项是${article.number}的内容？`,
                options: options,
                correct: article.content,
                article: article
            };
        });
    }

    // 设置事件监听器
    setupEventListeners() {
        // 模式切换
        document.querySelectorAll('.mode-btn').forEach(btn => {
            btn.addEventListener('click', (e) => {
                this.switchMode(e.target.dataset.mode);
            });
        });

        // 搜索功能
        document.getElementById('search-btn').addEventListener('click', () => {
            this.performSearch();
        });
        
        document.getElementById('search-input').addEventListener('keypress', (e) => {
            if (e.key === 'Enter') {
                this.performSearch();
            }
        });

        // 文章导航
        document.getElementById('prev-article').addEventListener('click', () => {
            this.navigateArticle(-1);
        });
        
        document.getElementById('next-article').addEventListener('click', () => {
            this.navigateArticle(1);
        });

        // 文章操作
        document.getElementById('mark-learned').addEventListener('click', () => {
            this.markAsLearned();
        });
        
        document.getElementById('add-note').addEventListener('click', () => {
            this.showNoteModal();
        });
        
        document.getElementById('bookmark').addEventListener('click', () => {
            this.toggleBookmark();
        });

        // 随机学习
        document.getElementById('random-article').addEventListener('click', () => {
            this.showRandomArticle();
        });

        // 测试功能
        document.getElementById('submit-answer').addEventListener('click', () => {
            this.submitQuizAnswer();
        });
        
        document.getElementById('next-question').addEventListener('click', () => {
            this.nextQuestion();
        });

        // 笔记弹窗
        document.getElementById('close-note').addEventListener('click', () => {
            this.hideNoteModal();
        });
        
        document.getElementById('save-note').addEventListener('click', () => {
            this.saveNote();
        });
    }

    // 渲染章节列表
    renderChapterList() {
        const chapterList = document.getElementById('chapter-list');
        chapterList.innerHTML = '';

        this.chapters.forEach(chapter => {
            const chapterElement = document.createElement('div');
            chapterElement.className = 'chapter-item';
            chapterElement.innerHTML = `
                <div class="chapter-title">${chapter.name}</div>
                <div class="chapter-count">${chapter.count} 个法条</div>
            `;
            
            chapterElement.addEventListener('click', () => {
                this.selectChapter(chapter);
            });
            
            chapterList.appendChild(chapterElement);
        });
    }

    // 选择章节
    selectChapter(chapter) {
        // 更新选中状态
        document.querySelectorAll('.chapter-item').forEach(item => {
            item.classList.remove('active');
        });
        event.target.closest('.chapter-item').classList.add('active');

        // 显示该章节的第一个法条
        const firstSection = Array.from(chapter.sections.values())[0];
        if (firstSection && firstSection.articles.length > 0) {
            this.showArticle(firstSection.articles[0]);
        }
    }

    // 显示法条
    showArticle(article) {
        this.currentArticle = article;
        
        const titleElement = document.getElementById('article-title');
        const contentElement = document.getElementById('article-content');
        
        titleElement.textContent = `${article.number} - ${article.section}`;
        
        contentElement.innerHTML = `
            <div class="article-text">
                <strong>${article.number}</strong><br>
                ${article.content}
            </div>
            <div class="article-keywords">
                <strong>关键词：</strong>
                ${article.keywords.map(keyword => `<span class="keyword">${keyword}</span>`).join(', ')}
            </div>
        `;

        // 更新导航按钮状态
        this.updateNavigationButtons();
        
        // 更新操作按钮状态
        this.updateActionButtons();
    }

    // 更新导航按钮
    updateNavigationButtons() {
        const prevBtn = document.getElementById('prev-article');
        const nextBtn = document.getElementById('next-article');
        
        const currentIndex = this.articles.findIndex(a => a.id === this.currentArticle.id);
        
        prevBtn.disabled = currentIndex <= 0;
        nextBtn.disabled = currentIndex >= this.articles.length - 1;
    }

    // 更新操作按钮
    updateActionButtons() {
        const markBtn = document.getElementById('mark-learned');
        const bookmarkBtn = document.getElementById('bookmark');
        
        if (this.learnedArticles.has(this.currentArticle.id)) {
            markBtn.innerHTML = '<i class="fas fa-check"></i> 已学习';
            markBtn.classList.add('learned');
        } else {
            markBtn.innerHTML = '<i class="fas fa-check"></i> 标记已学';
            markBtn.classList.remove('learned');
        }
        
        if (this.bookmarkedArticles.has(this.currentArticle.id)) {
            bookmarkBtn.innerHTML = '<i class="fas fa-bookmark"></i> 已收藏';
            bookmarkBtn.classList.add('bookmarked');
        } else {
            bookmarkBtn.innerHTML = '<i class="fas fa-bookmark"></i> 收藏';
            bookmarkBtn.classList.remove('bookmarked');
        }
    }

    // 导航到上一条/下一条
    navigateArticle(direction) {
        const currentIndex = this.articles.findIndex(a => a.id === this.currentArticle.id);
        const newIndex = currentIndex + direction;
        
        if (newIndex >= 0 && newIndex < this.articles.length) {
            this.showArticle(this.articles[newIndex]);
        }
    }

    // 切换模式
    switchMode(mode) {
        this.currentMode = mode;
        
        // 更新按钮状态
        document.querySelectorAll('.mode-btn').forEach(btn => {
            btn.classList.remove('active');
        });
        document.querySelector(`[data-mode="${mode}"]`).classList.add('active');
        
        // 显示对应内容
        document.querySelectorAll('.mode-content').forEach(content => {
            content.classList.remove('active');
        });
        document.getElementById(`${mode}-mode`).classList.add('active');
        
        // 初始化模式
        if (mode === 'quiz') {
            this.startQuiz();
        } else if (mode === 'random') {
            this.showRandomArticle();
        }
    }

    // 搜索功能
    performSearch() {
        const query = document.getElementById('search-input').value.trim();
        if (!query) return;
        
        const results = this.articles.filter(article => 
            article.content.includes(query) || 
            article.keywords.some(keyword => keyword.includes(query)) ||
            article.number.includes(query)
        );
        
        if (results.length > 0) {
            this.showArticle(results[0]);
            this.switchMode('browse');
        } else {
            alert('未找到相关法条');
        }
    }

    // 标记为已学习
    markAsLearned() {
        if (this.learnedArticles.has(this.currentArticle.id)) {
            this.learnedArticles.delete(this.currentArticle.id);
        } else {
            this.learnedArticles.add(this.currentArticle.id);
        }
        
        this.updateActionButtons();
        this.updateStats();
        this.saveUserProgress();
    }

    // 切换收藏状态
    toggleBookmark() {
        if (this.bookmarkedArticles.has(this.currentArticle.id)) {
            this.bookmarkedArticles.delete(this.currentArticle.id);
        } else {
            this.bookmarkedArticles.add(this.currentArticle.id);
        }
        
        this.updateActionButtons();
        this.saveUserProgress();
    }

    // 显示笔记弹窗
    showNoteModal() {
        const modal = document.getElementById('note-modal');
        const textarea = document.getElementById('note-text');
        
        textarea.value = this.notes.get(this.currentArticle.id) || '';
        modal.classList.add('show');
    }

    // 隐藏笔记弹窗
    hideNoteModal() {
        document.getElementById('note-modal').classList.remove('show');
    }

    // 保存笔记
    saveNote() {
        const noteText = document.getElementById('note-text').value.trim();
        
        if (noteText) {
            this.notes.set(this.currentArticle.id, noteText);
        } else {
            this.notes.delete(this.currentArticle.id);
        }
        
        this.hideNoteModal();
        this.saveUserProgress();
    }

    // 随机显示法条
    showRandomArticle() {
        const randomIndex = Math.floor(Math.random() * this.articles.length);
        const randomArticle = this.articles[randomIndex];
        
        document.getElementById('random-content').innerHTML = `
            <div class="article-text">
                <strong>${randomArticle.number}</strong><br>
                ${randomArticle.content}
            </div>
            <div class="article-keywords">
                <strong>关键词：</strong>
                ${randomArticle.keywords.map(keyword => `<span class="keyword">${keyword}</span>`).join(', ')}
            </div>
            <div class="article-actions" style="margin-top: 1rem;">
                <button onclick="app.showArticle(app.articles.find(a => a.id === ${randomArticle.id})); app.switchMode('browse');" class="action-btn">
                    <i class="fas fa-eye"></i> 查看详情
                </button>
            </div>
        `;
    }

    // 开始测试
    startQuiz() {
        this.currentQuiz = {
            questions: this.quizQuestions.sort(() => Math.random() - 0.5).slice(0, 10),
            currentIndex: 0,
            score: 0,
            answers: []
        };
        
        this.showCurrentQuestion();
    }

    // 显示当前题目
    showCurrentQuestion() {
        const quiz = this.currentQuiz;
        const question = quiz.questions[quiz.currentIndex];
        
        document.getElementById('current-question').textContent = quiz.currentIndex + 1;
        document.getElementById('total-questions').textContent = quiz.questions.length;
        document.getElementById('question-text').textContent = question.question;
        
        const optionsContainer = document.getElementById('quiz-options');
        optionsContainer.innerHTML = '';
        
        question.options.forEach((option, index) => {
            const optionElement = document.createElement('div');
            optionElement.className = 'option';
            optionElement.textContent = option;
            optionElement.addEventListener('click', () => {
                document.querySelectorAll('.option').forEach(opt => opt.classList.remove('selected'));
                optionElement.classList.add('selected');
            });
            optionsContainer.appendChild(optionElement);
        });
        
        document.getElementById('submit-answer').style.display = 'inline-block';
        document.getElementById('next-question').style.display = 'none';
    }

    // 提交答案
    submitQuizAnswer() {
        const selectedOption = document.querySelector('.option.selected');
        if (!selectedOption) {
            alert('请选择一个答案');
            return;
        }
        
        const quiz = this.currentQuiz;
        const question = quiz.questions[quiz.currentIndex];
        const isCorrect = selectedOption.textContent === question.correct;
        
        // 显示正确答案
        document.querySelectorAll('.option').forEach(option => {
            if (option.textContent === question.correct) {
                option.classList.add('correct');
            } else if (option.classList.contains('selected') && !isCorrect) {
                option.classList.add('incorrect');
            }
        });
        
        if (isCorrect) {
            quiz.score++;
        }
        
        quiz.answers.push({
            question: question,
            selected: selectedOption.textContent,
            correct: isCorrect
        });
        
        document.getElementById('submit-answer').style.display = 'none';
        
        if (quiz.currentIndex < quiz.questions.length - 1) {
            document.getElementById('next-question').style.display = 'inline-block';
        } else {
            this.showQuizResult();
        }
    }

    // 下一题
    nextQuestion() {
        this.currentQuiz.currentIndex++;
        this.showCurrentQuestion();
    }

    // 显示测试结果
    showQuizResult() {
        const quiz = this.currentQuiz;
        const accuracy = Math.round((quiz.score / quiz.questions.length) * 100);
        
        document.getElementById('quiz-options').innerHTML = `
            <div class="quiz-result">
                <h3>测试完成！</h3>
                <p>正确率：${accuracy}%</p>
                <p>答对：${quiz.score} / ${quiz.questions.length}</p>
                <button onclick="app.startQuiz()" class="action-btn">重新测试</button>
            </div>
        `;
        
        document.getElementById('submit-answer').style.display = 'none';
        document.getElementById('next-question').style.display = 'none';
        
        this.updateStats();
    }

    // 更新统计信息
    updateStats() {
        document.getElementById('learned-count').textContent = this.learnedArticles.size;
        
        // 计算正确率（基于测试结果）
        const accuracy = this.learnedArticles.size > 0 ? 
            Math.round((this.learnedArticles.size / this.articles.length) * 100) : 0;
        document.getElementById('accuracy').textContent = `${accuracy}%`;
    }

    // 保存用户进度
    saveUserProgress() {
        const progress = {
            learned: Array.from(this.learnedArticles),
            bookmarked: Array.from(this.bookmarkedArticles),
            notes: Array.from(this.notes.entries())
        };
        
        localStorage.setItem('civilCodeProgress', JSON.stringify(progress));
    }

    // 加载用户进度
    loadUserProgress() {
        const saved = localStorage.getItem('civilCodeProgress');
        if (saved) {
            const progress = JSON.parse(saved);
            this.learnedArticles = new Set(progress.learned || []);
            this.bookmarkedArticles = new Set(progress.bookmarked || []);
            this.notes = new Map(progress.notes || []);
        }
    }
}

// 初始化应用
let app;
document.addEventListener('DOMContentLoaded', () => {
    app = new CivilCodeLearningSystem();
});

// 添加样式
const style = document.createElement('style');
style.textContent = `
    .keyword {
        background: #e3f2fd;
        color: #1976d2;
        padding: 0.2rem 0.5rem;
        border-radius: 4px;
        font-size: 0.9rem;
        margin: 0 0.2rem;
    }
    
    .article-keywords {
        margin-top: 1rem;
        padding-top: 1rem;
        border-top: 1px solid #f0f0f0;
        color: #666;
    }
    
    .learned {
        background: #27ae60 !important;
    }
    
    .bookmarked {
        background: #f39c12 !important;
    }
    
    .quiz-result {
        text-align: center;
        padding: 2rem;
        background: #f8f9fa;
        border-radius: 10px;
    }
    
    .quiz-result h3 {
        color: #2c3e50;
        margin-bottom: 1rem;
    }
    
    .quiz-result p {
        font-size: 1.1rem;
        margin: 0.5rem 0;
    }
`;
document.head.appendChild(style);