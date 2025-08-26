import { defineComponent, ref, watch } from 'vue';
import { ElSteps, ElStep } from 'element-plus';
import './AnalysisProgress.scss';

export default defineComponent({
  name: 'AnalysisProgress',
  props: {
    currentStep: {
      type: Number,
      required: true
    },
    steps: {
      type: Array as () => { title: string; description: string }[],
      default: () => [
        { 
          title: '提取关键要素',
          description: '分析案件基本信息、当事人、诉讼请求等要素'
        },
        {
          title: '法律适用分析',
          description: '分析法条引用、适用情况及其合理性'
        },
        {
          title: '裁判理由分析',
          description: '分析推理结构、论证方式及其质量'
        },
        {
          title: '生成分析报告',
          description: '整合分析结果，生成完整报告'
        }
      ]
    }
  },
  setup(props) {
    const status = ref<'wait' | 'process' | 'finish' | 'error'>('process');

    watch(() => props.currentStep, (step) => {
      status.value = step < props.steps.length ? 'process' : 'finish';
    });

    return () => (
      <div class="analysis-progress">
        <ElSteps
          active={props.currentStep}
          finish-status={status.value}
          align-center
        >
          {props.steps.map((step, index) => (
            <ElStep
              key={index}
              title={step.title}
              description={step.description}
            />
          ))}
        </ElSteps>
      </div>
    );
  }
});
