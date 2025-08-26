import { defineComponent } from 'vue';
import { ElIcon } from 'element-plus';
import { Loading } from '@element-plus/icons-vue';
import './LoadingOverlay.scss';

export default defineComponent({
  name: 'LoadingOverlay',
  props: {
    text: {
      type: String,
      default: '加载中...'
    },
    show: {
      type: Boolean,
      required: true
    }
  },
  setup(props) {
    return () => (
      <div class={['loading-overlay', { 'is-visible': props.show }]}>
        <div class="loading-content">
          <ElIcon class="loading-icon">
            <Loading />
          </ElIcon>
          <span class="loading-text">{props.text}</span>
        </div>
      </div>
    );
  }
});
