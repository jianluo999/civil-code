// 案例分析结果展示组件
import { defineComponent, ref, onMounted } from 'vue';
import { ElCard, ElTabs, ElTabPane, ElProgress, ElTag, ElCollapse, ElCollapseItem } from 'element-plus';
import type { CaseAnalysis } from '@/types/case';
import './CaseAnalysisResult.scss';

export default defineComponent({
  name: 'CaseAnalysisResult',
  props: {
    analysisResult: {
      type: Object as () => CaseAnalysis,
      required: true
    }
  },
  setup(props) {
    const activeTab = ref('keyFactors');
    const activeCollapses = ref<string[]>([]);

    // 格式化评分
    const formatScore = (score: number) => {
      const color = score >= 80 ? '#67C23A' : score >= 60 ? '#E6A23C' : '#F56C6C';
      return {
        score,
        color,
        status: score >= 80 ? '优' : score >= 60 ? '良' : '需改进'
      };
    };

    // 渲染标签
    const renderTags = (tags: string[]) => {
      return tags.map((tag, index) => (
        <ElTag 
          key={index}
          class="mx-1"
          effect="light"
          size="small"
        >
          {tag}
        </ElTag>
      ));
    };

    return () => (
      <div class="case-analysis-result">
        <ElTabs v-model={activeTab.value} class="analysis-tabs">
          {/* 关键要素分析 */}
          <ElTabPane label="关键要素分析" name="keyFactors">
            <ElCard class="analysis-card">
              <div class="card-header">
                <h3>案件基本信息</h3>
                <ElTag type="success">{props.analysisResult.keyFactors.caseType}</ElTag>
              </div>
              <ElCollapse v-model={activeCollapses.value}>
                <ElCollapseItem title="当事人信息" name="parties">
                  <div class="parties-info">
                    <div class="party-group">
                      <h4>原告方：</h4>
                      {renderTags(props.analysisResult.keyFactors.parties.plaintiffs)}
                    </div>
                    <div class="party-group">
                      <h4>被告方：</h4>
                      {renderTags(props.analysisResult.keyFactors.parties.defendants)}
                    </div>
                  </div>
                </ElCollapseItem>
                <ElCollapseItem title="诉讼请求" name="claims">
                  <ul class="claims-list">
                    {props.analysisResult.keyFactors.claims.map((claim, index) => (
                      <li key={index}>{claim}</li>
                    ))}
                  </ul>
                </ElCollapseItem>
                <ElCollapseItem title="案件事实" name="facts">
                  <ul class="facts-list">
                    {props.analysisResult.keyFactors.facts.map((fact, index) => (
                      <li key={index}>{fact}</li>
                    ))}
                  </ul>
                </ElCollapseItem>
              </ElCollapse>
            </ElCard>
          </ElTabPane>

          {/* 法律适用分析 */}
          <ElTabPane label="法律适用分析" name="legalAnalysis">
            <ElCard class="analysis-card">
              <div class="legal-analysis">
                <div class="legal-provisions">
                  <h3>法条引用</h3>
                  <ul class="provisions-list">
                    {props.analysisResult.legalAnalysis.legalProvisions.map((provision, index) => (
                      <li key={index}>
                        <ElTag type="info">{provision}</ElTag>
                        <p class="provision-context">
                          {props.analysisResult.legalAnalysis.provisionContexts[provision]}
                        </p>
                      </li>
                    ))}
                  </ul>
                </div>
                <div class="application-analysis">
                  <h3>适用分析</h3>
                  <div class="analysis-scores">
                    <div class="score-item">
                      <span>事实关联度：</span>
                      <ElProgress
                        percentage={props.analysisResult.legalAnalysis.factRelevance * 100}
                        color={formatScore(props.analysisResult.legalAnalysis.factRelevance * 100).color}
                      />
                    </div>
                    <div class="score-item">
                      <span>法条完整性：</span>
                      <ElProgress
                        percentage={props.analysisResult.legalAnalysis.completeness.factCoverage * 100}
                        color={formatScore(props.analysisResult.legalAnalysis.completeness.factCoverage * 100).color}
                      />
                    </div>
                  </div>
                </div>
              </div>
            </ElCard>
          </ElTabPane>

          {/* 裁判理由分析 */}
          <ElTabPane label="裁判理由分析" name="reasoningAnalysis">
            <ElCard class="analysis-card">
              <div class="reasoning-analysis">
                <div class="reasoning-structure">
                  <h3>推理结构</h3>
                  <ElCollapse v-model={activeCollapses.value}>
                    <ElCollapseItem title="主要论点" name="mainArgument">
                      <p>{props.analysisResult.reasoningAnalysis.structure.mainArgument}</p>
                    </ElCollapseItem>
                    <ElCollapseItem title="次要论点" name="subArguments">
                      <ul>
                        {props.analysisResult.reasoningAnalysis.structure.subArguments.map((arg, index) => (
                          <li key={index}>{arg}</li>
                        ))}
                      </ul>
                    </ElCollapseItem>
                  </ElCollapse>
                </div>
                <div class="reasoning-quality">
                  <h3>推理质量评估</h3>
                  <div class="quality-scores">
                    <div class="score-item">
                      <span>结构完整性：</span>
                      <ElProgress
                        percentage={props.analysisResult.reasoningAnalysis.quality.structureScore}
                        color={formatScore(props.analysisResult.reasoningAnalysis.quality.structureScore).color}
                      />
                    </div>
                    <div class="score-item">
                      <span>论证多样性：</span>
                      <ElProgress
                        percentage={props.analysisResult.reasoningAnalysis.quality.methodScore}
                        color={formatScore(props.analysisResult.reasoningAnalysis.quality.methodScore).color}
                      />
                    </div>
                    <div class="score-item">
                      <span>逻辑连贯性：</span>
                      <ElProgress
                        percentage={props.analysisResult.reasoningAnalysis.quality.logicScore}
                        color={formatScore(props.analysisResult.reasoningAnalysis.quality.logicScore).color}
                      />
                    </div>
                  </div>
                </div>
                <div class="improvement-suggestions">
                  <h3>改进建议</h3>
                  <ul class="suggestions-list">
                    {props.analysisResult.reasoningAnalysis.quality.improvementSuggestions.map((suggestion, index) => (
                      <li key={index}>
                        <ElTag type="warning">{suggestion}</ElTag>
                      </li>
                    ))}
                  </ul>
                </div>
              </div>
            </ElCard>
          </ElTabPane>
        </ElTabs>
      </div>
    );
  }
});
