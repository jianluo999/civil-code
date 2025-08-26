import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'
import AutoImport from 'unplugin-auto-import/vite'
import Components from 'unplugin-vue-components/vite'
import { VantResolver } from 'unplugin-vue-components/resolvers'

// 移动端配置 - 如法律条文般精确适配移动设备
export default defineConfig({
  plugins: [
    vue(),
    // 自动导入 - 如法律原则般自然而然
    AutoImport({
      resolvers: [VantResolver()],
      imports: [
        'vue',
        'vue-router',
        'pinia',
        {
          'axios': ['default', 'AxiosResponse', 'AxiosRequestConfig'],
          'lodash-es': ['debounce', 'throttle', 'cloneDeep', 'merge'],
          'dayjs': ['default']
        }
      ],
      dts: true,
      eslintrc: {
        enabled: true
      }
    }),
    // 自动导入Vant组件 - 如移动法律助手般便捷
    Components({
      resolvers: [VantResolver()],
      dts: true
    })
  ],
  resolve: {
    alias: {
      '@': resolve(__dirname, 'src'),
      '@components': resolve(__dirname, 'src/components'),
      '@views': resolve(__dirname, 'src/views'),
      '@utils': resolve(__dirname, 'src/utils'),
      '@api': resolve(__dirname, 'src/api'),
      '@stores': resolve(__dirname, 'src/stores'),
      '@assets': resolve(__dirname, 'src/assets'),
      '@types': resolve(__dirname, 'src/types')
    }
  },
  css: {
    preprocessorOptions: {
      scss: {
        additionalData: `
          @import "@/styles/variables.scss";
          @import "@/styles/mixins.scss";
        `
      }
    },
    postcss: {
      plugins: [
        require('autoprefixer'),
        require('postcss-px-to-viewport')({
          viewportWidth: 375, // 设计稿宽度
          viewportHeight: 667, // 设计稿高度
          unitPrecision: 3, // 转换后的精度
          viewportUnit: 'vw', // 希望使用的视口单位
          selectorBlackList: ['.ignore', '.hairlines'], // 需要忽略的CSS选择器
          minPixelValue: 1, // 最小的转换数值
          mediaQuery: false, // 是否在媒体查询的css代码中也进行转换
          exclude: [/node_modules/] // 忽略某些文件夹下的文件
        })
      ]
    }
  },
  server: {
    port: 3001,
    host: '0.0.0.0',
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, '/api')
      }
    }
  },
  build: {
    target: 'es2015',
    outDir: 'dist',
    assetsDir: 'assets',
    sourcemap: false,
    rollupOptions: {
      output: {
        chunkFileNames: 'js/[name]-[hash].js',
        entryFileNames: 'js/[name]-[hash].js',
        assetFileNames: '[ext]/[name]-[hash].[ext]'
      }
    }
  },
  define: {
    __VUE_OPTIONS_API__: false,
    __VUE_PROD_DEVTOOLS__: false
  }
})