import { defineComponent, ref, watch } from 'vue';
import { ElAlert } from 'element-plus';
import './ErrorMessage.scss';

export default defineComponent({
  name: 'ErrorMessage',
  props: {
    error: {
      type: [Error, String],
      default: null
    },
    duration: {
      type: Number,
      default: 5000
    }
  },
  setup(props) {
    const visible = ref(false);
    const message = ref('');

    watch(() => props.error, (newError) => {
      if (newError) {
        message.value = newError instanceof Error ? newError.message : newError;
        visible.value = true;
        if (props.duration > 0) {
          setTimeout(() => {
            visible.value = false;
          }, props.duration);
        }
      } else {
        visible.value = false;
      }
    });

    return () => (
      <div class={['error-message', { 'is-visible': visible.value }]}>
        <ElAlert
          type="error"
          show-icon
          closable
          title={message.value}
          onClose={() => visible.value = false}
        />
      </div>
    );
  }
});
