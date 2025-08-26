import { defineComponent, ref, onMounted } from 'vue';
import { useRoute } from 'vue-router';
import { ElButton, ElMessage } from 'element-plus';
import CaseAnalysisResult from '@/components/cases/CaseAnalysisResult';
import LoadingOverlay from '@/components/common/LoadingOverlay';
import ErrorMessage from '@/components/common/ErrorMessage';
import AnalysisProgress from '@/components/cases/AnalysisProgress';
import type { CaseAnalysis } from '@/types/case';
import './CaseDetail.scss';

export default defineComponent({
  name: 'CaseDetail',
  components: {
    CaseAnalysisResult
  },
  setup() {
    const route = useRoute();
    const caseId = route.params.id as string;
    const loading = ref(false);
    const error = ref<string | null>(null);
    const currentStep = ref(0);
    const analysisResult = ref<CaseAnalysis | null>(null);

    // 获取案例详情
    const fetchCaseDetail = async () => {
      try {
        const response = await fetch(`/api/v1/cases/${caseId}`);
        if (!response.ok) throw new Error('获取案例详情失败');
        return await response.json();
      } catch (error) {
        ElMessage.error('获取案例详情失败');
        console.error(error);
      }
    };

    // 获取分析结果
    const fetchAnalysisResult = async () => {
      try {
        const response = await fetch(`/api/v1/case-analysis/${caseId}/latest`);
        if (!response.ok) throw new Error('获取分析结果失败');
        return await response.json();
      } catch (error) {
        ElMessage.error('获取分析结果失败');
        console.error(error);
        return null;
      }
    };

    // 执行案例分析
    const analyzeCaseDetail = async () => {
      loading.value = true;
      error.value = null;
      currentStep.value = 0;
      
      try {
        // 步骤1：获取案例详情
        currentStep.value = 1;
        const caseDetail = await fetchCaseDetail();
        
        // 步骤2：开始分析
        currentStep.value = 2;
        const response = await fetch(`/api/v1/case-analysis/${caseId}/analyze`, {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json'
          },
          body: JSON.stringify(caseDetail)
        });

        if (!response.ok) throw new Error('案例分析失败');
        
        // 步骤3：处理分析结果
        currentStep.value = 3;
        const result = await response.json();
        
        // 步骤4：完成分析
        currentStep.value = 4;
        analysisResult.value = result;
        ElMessage.success('案例分析完成');
      } catch (err) {
        error.value = err instanceof Error ? err.message : '案例分析失败';
        ElMessage.error(error.value);
        console.error(err);
      } finally {
        loading.value = false;
      }
    };

    onMounted(async () => {
      // 获取现有分析结果
      const result = await fetchAnalysisResult();
      if (result) {
        analysisResult.value = result;
      }
    });

    return () => (
      <div class="case-detail">
        <ErrorMessage error={error.value} />
        <LoadingOverlay 
          show={loading.value}
          text={`正在分析案例（${currentStep.value}/4）...`}
        />

        <div class="case-header">
          <h2>案例分析</h2>
          <ElButton
            type="primary"
            loading={loading.value}
            onClick={analyzeCaseDetail}
          >
            {loading.value ? '分析中...' : '开始分析'}
          </ElButton>
        </div>

        {loading.value && (
          <AnalysisProgress currentStep={currentStep.value} />
        )}

        {analysisResult.value && !loading.value && (
          <CaseAnalysisResult analysisResult={analysisResult.value} />
        )}
      </div>
    );
  }
});
