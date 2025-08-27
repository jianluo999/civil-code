// 民法典单机学习系统 - 增强版本

class EnhancedCivilCodeSystem {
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
        this.studyPlan = null;
        this.dailyGoal = 5; // 每日学习目标
        
        this.init();
    }

    async init() {
        await this.loadCivilCodeData();
        this.setupEventListeners();
        this.renderChapterList();
        this.loadUserProgress();
        this.updateStats();
        this.initStudyPlan();
    }

    // 加载完整的民法典数据
    async loadCivilCodeData() {
        // 如果有外部数据文件，优先加载
        if (typeof CIVIL_CODE_DATA !== 'undefined') {
            this.articles = CIVIL_CODE_DATA;
        } else {
            // 使用内置的示例数据
            this.articles = this.getBuiltinData();
        }
        
        // 生成章节列表
        this.chapters = this.generateChapterList();
        
        // 生成测试题目
        this.generateQuizQuestions();
        
        console.log(`已加载 ${this.articles.length} 个法条`);
    }

    // 内置数据（更完整的版本）
    getBuiltinData() {
        return [
            {
                id: 1,
                chapter: "第一编 总则",
                section: "第一章 基本规定",
                number: "第一条",
                content: "为了保护民事主体的合法权益，调整民事关系，维护社会和经济秩序，适应中国特色社会主义发展要求，弘扬社会主义核心价值观，根据宪法，制定本法。",
                keywords: ["民事主体", "合法权益", "民事关系", "社会主义核心价值观", "宪法"]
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
                keywords: ["法律地位", "一律平等", "民事活动"]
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
                section: "第一章 基本规定",
                number: "第六条",
                content: "民事主体从事民事活动，应当遵循公平原则，合理确定各方的权利和义务。",
                keywords: ["公平原则", "权利", "义务", "合理确定"]
            },
            {
                id: 7,
                chapter: "第一编 总则",
                section: "第一章 基本规定",
                number: "第七条",
                content: "民事主体从事民事活动，应当遵循诚信原则，秉持诚实，恪守承诺。",
                keywords: ["诚信原则", "诚实", "恪守承诺"]
            },
            {
                id: 8,
                chapter: "第一编 总则",
                section: "第一章 基本规定",
                number: "第八条",
                content: "民事主体从事民事活动，不得违反法律，不得违背公序良俗。",
                keywords: ["违反法律", "公序良俗", "民事活动"]
            },
            {
                id: 9,
                chapter: "第一编 总则",
                section: "第二章 自然人",
                number: "第十三条",
                content: "自然人从出生时起到死亡时止，具有民事权利能力，依法享有民事权利，承担民事义务。",
                keywords: ["自然人", "民事权利能力", "民事权利", "民事义务"]
            },
            {
                id: 10,
                chapter: "第一编 总则",
                section: "第二章 自然人",
                number: "第十七条",
                content: "十八周岁以上的自然人为成年人。不满十八周岁的自然人为未成年人。",
                keywords: ["成年人", "未成年人", "十八周岁"]
            },
            {
                id: 11,
                chapter: "第一编 总则",
                section: "第二章 自然人",
                number: "第十八条",
                content: "成年人为完全民事行为能力人，可以独立实施民事法律行为。",
                keywords: ["完全民事行为能力人", "独立实施", "民事法律行为"]
            },
            {
                id: 12,
                chapter: "第一编 总则",
                section: "第二章 自然人",
                number: "第十九条",
                content: "八周岁以上的未成年人为限制民事行为能力人，实施民事法律行为由其法定代理人代理或者经其法定代理人同意、追认；但是，可以独立实施纯获利益的民事法律行为或者与其年龄、智力相适应的民事法律行为。",
                keywords: ["限制民事行为能力人", "法定代理人", "纯获利益", "年龄智力相适应"]
            },
            {
                id: 13,
                chapter: "第一编 总则",
                section: "第二章 自然人",
                number: "第二十条",
                content: "不满八周岁的未成年人为无民事行为能力人，由其法定代理人代理实施民事法律行为。",
                keywords: ["无民事行为能力人", "八周岁", "法定代理人", "代理实施"]
            },
            {
                id: 14,
                chapter: "第一编 总则",
                section: "第二章 自然人",
                number: "第二十六条",
                content: "父母对未成年子女负有抚养、教育和保护的义务。成年子女对父母负有赡养、扶助和保护的义务。",
                keywords: ["父母", "未成年子女", "抚养", "教育", "赡养"]
            },
            {
                id: 15,
                chapter: "第一编 总则",
                section: "第二章 自然人",
                number: "第二十七条",
                content: "父母是未成年子女的监护人。",
                keywords: ["父母", "监护人", "未成年子女"]
            }
        ];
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
                .map(a => a.content.substring(0, 50) + "...");
            
            const correctOption = article.content.substring(0, 50) + "...";
            const options = [correctOption, ...wrongOptions].sort(() => Math.random() - 0.5);
            
            return {
                id: article.id,
                question: `${article.number}的内容是什么？`,
                options: options,
                correct: correctOption,
                article: article
            };
        });
    }

    // 初始化学习计划
    initStudyPlan() {
        const saved = localStorage.getItem('civilCodeStudyPlan');
        if (saved) {
            this.studyPlan = JSON.parse(saved);
        } else {
            this.studyPlan = {
                dailyGoal: this.dailyGoal,
                startDate: new Date().toISOString().split('T')[0],
                totalDays: Math.ceil(this.articles.length / this.dailyGoal),
                completedDays: 0,
                streak: 0,
                lastStudyDate: null
            };
            this.saveStudyPlan();
        }
        
        this.updateStudyPlanDisplay();
    }

    // 更新学习计划显示
    updateStudyPlanDisplay() {
        const today = new Date().toISOString().split('T')[0];
        const todayLearned = this.getTodayLearnedCount();
        const progress = Math.min((todayLearned / this.studyPlan.dailyGoal) * 100, 100);
        
        // 更新进度显示
        const progressHtml = `
            <div class="study-plan-widget">
                <h4><i class="fas fa-calendar-check"></i> 今日学习计划</h4>
                <div class="progress-bar">
                    <div class="progress-fill" style="width: ${progress}%"></div>
                </div>
                <p>今日进度: ${todayLearned}/${this.studyPlan.dailyGoal} 条 (${Math.round(progress)}%)</p>
                <p>连续学习: ${this.studyPlan.streak} 天</p>
            </div>
        `;
        
        // 如果存在学习计划容器，更新它
        const planContainer = document.getElementById('study-plan-container');
        if (planContainer) {
            planContainer.innerHTML = progressHtml;
        }
    }

    // 获取今日学习数量
    getTodayLearnedCount() {
        const today = new Date().toISOString().split('T')[0];
        const todayLearned = localStorage.getItem(`learned_${today}`);
        return todayLearned ? JSON.parse(todayLearned).length : 0;
    }

    // 记录今日学习
    recordTodayLearning(articleId) {
        const today = new Date().toISOString().split('T')[0];
        const todayLearned = localStorage.getItem(`learned_${today}`);
        const learnedList = todayLearned ? JSON.parse(todayLearned) : [];
        
        if (!learnedList.includes(articleId)) {
            learnedList.push(articleId);
            localStorage.setItem(`learned_${today}`, JSON.stringify(learnedList));
            
            // 更新连续学习天数
            this.updateStreak();
            this.updateStudyPlanDisplay();
        }
    }

    // 更新连续学习天数
    updateStreak() {
        const today = new Date().toISOString().split('T')[0];
        const yesterday = new Date(Date.now() - 24 * 60 * 60 * 1000).toISOString().split('T')[0];
        
        if (this.studyPlan.lastStudyDate === yesterday || this.studyPlan.lastStudyDate === null) {
            if (this.studyPlan.lastStudyDate !== today) {
                this.studyPlan.streak++;
            }
        } else {
            this.studyPlan.streak = 1;
        }
        
        this.studyPlan.lastStudyDate = today;
        this.saveStudyPlan();
    }

    // 保存学习计划
    saveStudyPlan() {
        localStorage.setItem('civilCodeStudyPlan', JSON.stringify(this.studyPlan));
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

        // 键盘快捷键
        document.addEventListener('keydown', (e) => {
            this.handleKeyboardShortcuts(e);
        });
    }

    // 键盘快捷键处理
    handleKeyboardShortcuts(e) {
        if (e.ctrlKey || e.metaKey) {
            switch(e.key) {
                case 'ArrowLeft':
                    e.preventDefault();
                    this.navigateArticle(-1);
                    break;
                case 'ArrowRight':
                    e.preventDefault();
                    this.navigateArticle(1);
                    break;
                case 'Enter':
                    e.preventDefault();
                    if (this.currentArticle) {
                        this.markAsLearned();
                    }
                    break;
                case 'b':
                    e.preventDefault();
                    if (this.currentArticle) {
                        this.toggleBookmark();
                    }
                    break;
                case 'n':
                    e.preventDefault();
                    if (this.currentArticle) {
                        this.showNoteModal();
                    }
                    break;
            }
        }
    }

    // 渲染章节列表
    renderChapterList() {
        const chapterList = document.getElementById('chapter-list');
        chapterList.innerHTML = '';

        this.chapters.forEach(chapter => {
            const chapterElement = document.createElement('div');
            chapterElement.className = 'chapter-item';
            
            const learnedCount = this.getChapterLearnedCount(chapter);
            const progressPercent = Math.round((learnedCount / chapter.count) * 100);
            
            chapterElement.innerHTML = `
                <div class="chapter-title">${chapter.name}</div>
                <div class="chapter-count">${chapter.count} 个法条</div>
                <div class="chapter-progress">
                    <div class="progress-bar">
                        <div class="progress-fill" style="width: ${progressPercent}%"></div>
                    </div>
                    <span class="progress-text">${learnedCount}/${chapter.count} (${progressPercent}%)</span>
                </div>
            `;
            
            chapterElement.addEventListener('click', () => {
                this.selectChapter(chapter);
            });
            
            chapterList.appendChild(chapterElement);
        });
    }

    // 获取章节已学习数量
    getChapterLearnedCount(chapter) {
        let count = 0;
        chapter.sections.forEach(section => {
            section.articles.forEach(article => {
                if (this.learnedArticles.has(article.id)) {
                    count++;
                }
            });
        });
        return count;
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
        
        // 检查是否有笔记
        const hasNote = this.notes.has(article.id);
        const noteIndicator = hasNote ? '<i class="fas fa-sticky-note" style="color: #f39c12;"></i>' : '';
        
        contentElement.innerHTML = `
            <div class="article-text">
                <strong>${article.number}</strong> ${noteIndicator}<br>
                ${article.content}
            </div>
            <div class="article-keywords">
                <strong>关键词：</strong>
                ${article.keywords.map(keyword => `<span class="keyword">${keyword}</span>`).join(', ')}
            </div>
            ${hasNote ? `<div class="article-note">
                <strong>我的笔记：</strong>
                <p>${this.notes.get(article.id)}</p>
            </div>` : ''}
        `;

        // 更新导航按钮状态
        this.updateNavigationButtons();
        
        // 更新操作按钮状态
        this.updateActionButtons();
        
        // 添加阅读动画
        contentElement.style.opacity = '0';
        setTimeout(() => {
            contentElement.style.opacity = '1';
        }, 100);
    }

    // 更新导航按钮
    updateNavigationButtons() {
        const prevBtn = document.getElementById('prev-article');
        const nextBtn = document.getElementById('next-article');
        
        const currentIndex = this.articles.findIndex(a => a.id === this.currentArticle.id);
        
        prevBtn.disabled = currentIndex <= 0;
        nextBtn.disabled = currentIndex >= this.articles.length - 1;
        
        // 添加快捷键提示
        prevBtn.title = '上一条 (Ctrl+←)';
        nextBtn.title = '下一条 (Ctrl+→)';
    }

    // 更新操作按钮
    updateActionButtons() {
        const markBtn = document.getElementById('mark-learned');
        const bookmarkBtn = document.getElementById('bookmark');
        
        if (this.learnedArticles.has(this.currentArticle.id)) {
            markBtn.innerHTML = '<i class="fas fa-check"></i> 已学习';
            markBtn.classList.add('learned');
            markBtn.title = '取消已学标记 (Ctrl+Enter)';
        } else {
            markBtn.innerHTML = '<i class="fas fa-check"></i> 标记已学';
            markBtn.classList.remove('learned');
            markBtn.title = '标记为已学习 (Ctrl+Enter)';
        }
        
        if (this.bookmarkedArticles.has(this.currentArticle.id)) {
            bookmarkBtn.innerHTML = '<i class="fas fa-bookmark"></i> 已收藏';
            bookmarkBtn.classList.add('bookmarked');
            bookmarkBtn.title = '取消收藏 (Ctrl+B)';
        } else {
            bookmarkBtn.innerHTML = '<i class="fas fa-bookmark"></i> 收藏';
            bookmarkBtn.classList.remove('bookmarked');
            bookmarkBtn.title = '收藏此法条 (Ctrl+B)';
        }
        
        // 更新笔记按钮
        const noteBtn = document.getElementById('add-note');
        if (this.notes.has(this.currentArticle.id)) {
            noteBtn.innerHTML = '<i class="fas fa-edit"></i> 编辑笔记';
            noteBtn.title = '编辑笔记 (Ctrl+N)';
        } else {
            noteBtn.innerHTML = '<i class="fas fa-sticky-note"></i> 添加笔记';
            noteBtn.title = '添加笔记 (Ctrl+N)';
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
            article.number.includes(query) ||
            article.section.includes(query) ||
            article.chapter.includes(query)
        );
        
        if (results.length > 0) {
            this.showSearchResults(results, query);
        } else {
            this.showNoResults(query);
        }
    }

    // 显示搜索结果
    showSearchResults(results, query) {
        this.switchMode('browse');
        
        const contentElement = document.getElementById('article-content');
        const titleElement = document.getElementById('article-title');
        
        titleElement.textContent = `搜索结果 - "${query}"`;
        
        let resultsHtml = `
            <div class="search-results">
                <p>找到 ${results.length} 个相关法条：</p>
        `;
        
        results.forEach(article => {
            const highlightedContent = article.content.replace(
                new RegExp(query, 'gi'), 
                `<mark>$&</mark>`
            );
            
            resultsHtml += `
                <div class="search-result-item" onclick="app.showArticle(app.articles.find(a => a.id === ${article.id}))">
                    <h4>${article.number} - ${article.section}</h4>
                    <p>${highlightedContent}</p>
                    <div class="result-keywords">
                        ${article.keywords.map(k => `<span class="keyword">${k}</span>`).join(' ')}
                    </div>
                </div>
            `;
        });
        
        resultsHtml += '</div>';
        contentElement.innerHTML = resultsHtml;
    }

    // 显示无结果
    showNoResults(query) {
        const contentElement = document.getElementById('article-content');
        const titleElement = document.getElementById('article-title');
        
        titleElement.textContent = `搜索结果 - "${query}"`;
        contentElement.innerHTML = `
            <div class="no-results">
                <i class="fas fa-search" style="font-size: 3rem; color: #ccc; margin-bottom: 1rem;"></i>
                <h3>未找到相关法条</h3>
                <p>请尝试使用其他关键词搜索</p>
                <div class="search-suggestions">
                    <p>搜索建议：</p>
                    <ul>
                        <li>使用更简短的关键词</li>
                        <li>尝试搜索法条编号，如"第一条"</li>
                        <li>搜索法律概念，如"民事主体"、"监护人"</li>
                    </ul>
                </div>
            </div>
        `;
    }

    // 标记为已学习
    markAsLearned() {
        if (this.learnedArticles.has(this.currentArticle.id)) {
            this.learnedArticles.delete(this.currentArticle.id);
        } else {
            this.learnedArticles.add(this.currentArticle.id);
            this.recordTodayLearning(this.currentArticle.id);
            
            // 显示学习成就
            this.showLearningAchievement();
        }
        
        this.updateActionButtons();
        this.updateStats();
        this.renderChapterList();
        this.saveUserProgress();
    }

    // 显示学习成就
    showLearningAchievement() {
        const learnedCount = this.learnedArticles.size;
        const milestones = [1, 5, 10, 25, 50, 100, 200, 500, 1000];
        
        if (milestones.includes(learnedCount)) {
            this.showAchievementNotification(learnedCount);
        }
    }

    // 显示成就通知
    showAchievementNotification(count) {
        const achievements = {
            1: { title: "初学者", desc: "学习了第一个法条", icon: "🎯" },
            5: { title: "入门者", desc: "学习了5个法条", icon: "📚" },
            10: { title: "学习者", desc: "学习了10个法条", icon: "🎓" },
            25: { title: "进步者", desc: "学习了25个法条", icon: "⭐" },
            50: { title: "勤奋者", desc: "学习了50个法条", icon: "🏆" },
            100: { title: "专家", desc: "学习了100个法条", icon: "👑" },
            200: { title: "大师", desc: "学习了200个法条", icon: "🎖️" },
            500: { title: "学者", desc: "学习了500个法条", icon: "📜" },
            1000: { title: "法律通", desc: "学习了1000个法条", icon: "⚖️" }
        };
        
        const achievement = achievements[count];
        if (achievement) {
            const notification = document.createElement('div');
            notification.className = 'achievement-notification';
            notification.innerHTML = `
                <div class="achievement-content">
                    <div class="achievement-icon">${achievement.icon}</div>
                    <div class="achievement-text">
                        <h3>获得成就：${achievement.title}</h3>
                        <p>${achievement.desc}</p>
                    </div>
                </div>
            `;
            
            document.body.appendChild(notification);
            
            setTimeout(() => {
                notification.classList.add('show');
            }, 100);
            
            setTimeout(() => {
                notification.classList.remove('show');
                setTimeout(() => {
                    document.body.removeChild(notification);
                }, 300);
            }, 3000);
        }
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
        textarea.focus();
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
        this.updateActionButtons();
        this.showArticle(this.currentArticle); // 刷新显示
        this.saveUserProgress();
    }

    // 随机显示法条
    showRandomArticle() {
        const randomIndex = Math.floor(Math.random() * this.articles.length);
        const randomArticle = this.articles[randomIndex];
        
        document.getElementById('random-content').innerHTML = `
            <div class="random-article">
                <div class="article-text">
                    <strong>${randomArticle.number}</strong><br>
                    ${randomArticle.content}
                </div>
                <div class="article-keywords">
                    <strong>关键词：</strong>
                    ${randomArticle.keywords.map(keyword => `<span class="keyword">${keyword}</span>`).join(', ')}
                </div>
                <div class="random-actions">
                    <button onclick="app.showArticle(app.articles.find(a => a.id === ${randomArticle.id})); app.switchMode('browse');" class="action-btn">
                        <i class="fas fa-eye"></i> 查看详情
                    </button>
                    <button onclick="app.learnedArticles.add(${randomArticle.id}); app.updateStats(); app.saveUserProgress();" class="action-btn">
                        <i class="fas fa-check"></i> 标记已学
                    </button>
                </div>
            </div>
        `;
    }

    // 开始测试
    startQuiz() {
        const availableQuestions = this.quizQuestions.filter(q => 
            this.learnedArticles.has(q.id)
        );
        
        if (availableQuestions.length < 5) {
            document.getElementById('quiz-options').innerHTML = `
                <div class="quiz-notice">
                    <h3>测试提示</h3>
                    <p>请先学习至少5个法条再进行测试</p>
                    <p>当前已学习：${this.learnedArticles.size} 个法条</p>
                    <button onclick="app.switchMode('browse')" class="action-btn">去学习</button>
                </div>
            `;
            return;
        }
        
        this.currentQuiz = {
            questions: availableQuestions.sort(() => Math.random() - 0.5).slice(0, 10),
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
        
        let resultClass = 'excellent';
        let resultMessage = '优秀！';
        let resultIcon = '🏆';
        
        if (accuracy < 60) {
            resultClass = 'poor';
            resultMessage = '需要加强学习';
            resultIcon = '📚';
        } else if (accuracy < 80) {
            resultClass = 'good';
            resultMessage = '良好！';
            resultIcon = '👍';
        }
        
        document.getElementById('quiz-options').innerHTML = `
            <div class="quiz-result ${resultClass}">
                <div class="result-icon">${resultIcon}</div>
                <h3>测试完成！</h3>
                <div class="result-score">
                    <div class="score-circle">
                        <span class="score-number">${accuracy}%</span>
                    </div>
                </div>
                <p class="result-message">${resultMessage}</p>
                <p>答对：${quiz.score} / ${quiz.questions.length}</p>
                <div class="result-actions">
                    <button onclick="app.startQuiz()" class="action-btn">重新测试</button>
                    <button onclick="app.showQuizReview()" class="action-btn">查看解析</button>
                </div>
            </div>
        `;
        
        document.getElementById('submit-answer').style.display = 'none';
        document.getElementById('next-question').style.display = 'none';
        
        this.updateStats();
    }

    // 显示测试解析
    showQuizReview() {
        const quiz = this.currentQuiz;
        let reviewHtml = '<div class="quiz-review"><h3>答题解析</h3>';
        
        quiz.answers.forEach((answer, index) => {
            const statusIcon = answer.correct ? '✅' : '❌';
            const statusClass = answer.correct ? 'correct' : 'incorrect';
            
            reviewHtml += `
                <div class="review-item ${statusClass}">
                    <h4>${statusIcon} 第${index + 1}题</h4>
                    <p><strong>题目：</strong>${answer.question.question}</p>
                    <p><strong>你的答案：</strong>${answer.selected}</p>
                    <p><strong>正确答案：</strong>${answer.question.correct}</p>
                    <p><strong>相关法条：</strong>${answer.question.article.number}</p>
                </div>
            `;
        });
        
        reviewHtml += '</div>';
        document.getElementById('quiz-options').innerHTML = reviewHtml;
    }

    // 更新统计信息
    updateStats() {
        document.getElementById('learned-count').textContent = this.learnedArticles.size;
        
        // 计算学习进度百分比
        const progress = this.learnedArticles.size > 0 ? 
            Math.round((this.learnedArticles.size / this.articles.length) * 100) : 0;
        document.getElementById('accuracy').textContent = `${progress}%`;
    }

    // 保存用户进度
    saveUserProgress() {
        const progress = {
            learned: Array.from(this.learnedArticles),
            bookmarked: Array.from(this.bookmarkedArticles),
            notes: Array.from(this.notes.entries()),
            lastUpdate: new Date().toISOString()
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

    // 导出学习数据
    exportProgress() {
        const progress = {
            learned: Array.from(this.learnedArticles),
            bookmarked: Array.from(this.bookmarkedArticles),
            notes: Array.from(this.notes.entries()),
            studyPlan: this.studyPlan,
            exportDate: new Date().toISOString(),
            totalArticles: this.articles.length
        };
        
        const dataStr = JSON.stringify(progress, null, 2);
        const dataBlob = new Blob([dataStr], {type: 'application/json'});
        
        const link = document.createElement('a');
        link.href = URL.createObjectURL(dataBlob);
        link.download = `civil-code-progress-${new Date().toISOString().split('T')[0]}.json`;
        link.click();
    }

    // 导入学习数据
    importProgress(file) {
        const reader = new FileReader();
        reader.onload = (e) => {
            try {
                const progress = JSON.parse(e.target.result);
                this.learnedArticles = new Set(progress.learned || []);
                this.bookmarkedArticles = new Set(progress.bookmarked || []);
                this.notes = new Map(progress.notes || []);
                if (progress.studyPlan) {
                    this.studyPlan = progress.studyPlan;
                }
                
                this.saveUserProgress();
                this.updateStats();
                this.renderChapterList();
                
                alert('学习数据导入成功！');
            } catch (error) {
                alert('导入失败：文件格式不正确');
            }
        };
        reader.readAsText(file);
    }
}

// 初始化应用
let app;
document.addEventListener('DOMContentLoaded', () => {
    app = new EnhancedCivilCodeSystem();
});

// 添加增强样式
const enhancedStyle = document.createElement('style');
enhancedStyle.textContent = `
    /* 成就通知样式 */
    .achievement-notification {
        position: fixed;
        top: 20px;
        right: 20px;
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        color: white;
        padding: 1rem;
        border-radius: 10px;
        box-shadow: 0 4px 20px rgba(0,0,0,0.3);
        transform: translateX(400px);
        transition: transform 0.3s ease;
        z-index: 1000;
        max-width: 300px;
    }
    
    .achievement-notification.show {
        transform: translateX(0);
    }
    
    .achievement-content {
        display: flex;
        align-items: center;
        gap: 1rem;
    }
    
    .achievement-icon {
        font-size: 2rem;
    }
    
    .achievement-text h3 {
        margin: 0 0 0.5rem 0;
        font-size: 1.1rem;
    }
    
    .achievement-text p {
        margin: 0;
        opacity: 0.9;
        font-size: 0.9rem;
    }
    
    /* 搜索结果样式 */
    .search-results {
        max-height: 600px;
        overflow-y: auto;
    }
    
    .search-result-item {
        background: #f8f9fa;
        border: 1px solid #e0e0e0;
        border-radius: 8px;
        padding: 1rem;
        margin-bottom: 1rem;
        cursor: pointer;
        transition: all 0.3s;
    }
    
    .search-result-item:hover {
        background: #e3f2fd;
        border-color: #3498db;
        transform: translateY(-2px);
    }
    
    .search-result-item h4 {
        color: #2c3e50;
        margin-bottom: 0.5rem;
    }
    
    .search-result-item p {
        line-height: 1.6;
        margin-bottom: 0.5rem;
    }
    
    .result-keywords {
        display: flex;
        flex-wrap: wrap;
        gap: 0.3rem;
    }
    
    mark {
        background: #fff3cd;
        padding: 0.1rem 0.2rem;
        border-radius: 3px;
    }
    
    /* 无结果样式 */
    .no-results {
        text-align: center;
        padding: 3rem 1rem;
        color: #666;
    }
    
    .search-suggestions {
        text-align: left;
        max-width: 400px;
        margin: 2rem auto;
        background: #f8f9fa;
        padding: 1rem;
        border-radius: 8px;
    }
    
    .search-suggestions ul {
        margin: 0.5rem 0;
        padding-left: 1.5rem;
    }
    
    /* 章节进度样式 */
    .chapter-progress {
        margin-top: 0.5rem;
    }
    
    .progress-text {
        font-size: 0.8rem;
        color: #666;
        margin-top: 0.3rem;
    }
    
    /* 学习计划样式 */
    .study-plan-widget {
        background: #f8f9fa;
        border-radius: 10px;
        padding: 1rem;
        margin-bottom: 1rem;
    }
    
    .study-plan-widget h4 {
        color: #2c3e50;
        margin-bottom: 1rem;
    }
    
    /* 测试结果样式 */
    .quiz-result {
        text-align: center;
        padding: 2rem;
        border-radius: 10px;
    }
    
    .quiz-result.excellent {
        background: linear-gradient(135deg, #27ae60, #2ecc71);
        color: white;
    }
    
    .quiz-result.good {
        background: linear-gradient(135deg, #f39c12, #e67e22);
        color: white;
    }
    
    .quiz-result.poor {
        background: linear-gradient(135deg, #e74c3c, #c0392b);
        color: white;
    }
    
    .result-icon {
        font-size: 3rem;
        margin-bottom: 1rem;
    }
    
    .score-circle {
        width: 100px;
        height: 100px;
        border: 4px solid rgba(255,255,255,0.3);
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        margin: 1rem auto;
        background: rgba(255,255,255,0.1);
    }
    
    .score-number {
        font-size: 1.5rem;
        font-weight: bold;
    }
    
    .result-actions {
        margin-top: 1.5rem;
        display: flex;
        gap: 1rem;
        justify-content: center;
    }
    
    /* 测试解析样式 */
    .quiz-review {
        max-height: 500px;
        overflow-y: auto;
    }
    
    .review-item {
        background: #f8f9fa;
        border-radius: 8px;
        padding: 1rem;
        margin-bottom: 1rem;
        border-left: 4px solid #ddd;
    }
    
    .review-item.correct {
        border-left-color: #27ae60;
        background: #d5f4e6;
    }
    
    .review-item.incorrect {
        border-left-color: #e74c3c;
        background: #ffeaea;
    }
    
    /* 笔记显示样式 */
    .article-note {
        background: #fff3cd;
        border: 1px solid #ffeaa7;
        border-radius: 8px;
        padding: 1rem;
        margin-top: 1rem;
    }
    
    .article-note strong {
        color: #856404;
    }
    
    .article-note p {
        margin: 0.5rem 0 0 0;
        color: #856404;
        font-style: italic;
    }
    
    /* 随机学习样式 */
    .random-article {
        background: #f8f9fa;
        border-radius: 10px;
        padding: 1.5rem;
    }
    
    .random-actions {
        margin-top: 1.5rem;
        display: flex;
        gap: 1rem;
        justify-content: center;
    }
    
    /* 测试提示样式 */
    .quiz-notice {
        text-align: center;
        padding: 3rem 1rem;
        background: #f8f9fa;
        border-radius: 10px;
    }
    
    .quiz-notice h3 {
        color: #2c3e50;
        margin-bottom: 1rem;
    }
    
    .quiz-notice p {
        color: #666;
        margin-bottom: 1rem;
    }
`;
document.head.appendChild(enhancedStyle);