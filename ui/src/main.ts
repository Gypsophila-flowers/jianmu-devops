/**
 * 建木DevOps前端应用入口文件
 * 负责初始化Vue应用实例、安装插件（路由、状态管理、组件库、国际化）
 * 以及注册全局错误处理器
 */
import { ComponentPublicInstance, createApp } from 'vue';
import App from './app.vue';
import createRouter from './router';
import components from './components';
// 设置全局样式
import './global.less';
import store from './store';
import { globalErrorHandler } from './utils/global-error-handler';
import './utils/operation-btn-position.ts';
// 安装百度统计
import './utils/baidu-tongji.ts';
import i18n from './locales';
// 打印环境变量，用于调试
console.debug(import.meta.env);

/** 创建Vue应用根实例 */
const app = createApp(App);
// 创建路由（传入应用上下文，用于动态渲染登录弹窗等场景）
const router = createRouter(app._context);
// 全局注册公共组件
app.use(components);
// 注册路由器
app.use(router);
// 安装vuex
app.use(store);
// 安装国际化插件
app.use(i18n);

/**
 * 注册Vue全局错误处理器
 * 捕获组件渲染和生命周期中未处理的异常，统一进行错误页面跳转或提示
 */
app.config.errorHandler = (err, instance, info) => globalErrorHandler(err as Error, instance, info, router, store);

/**
 * 挂载全局抛出异常方法 $throw
 * 允许组件中通过 this.$throw(err, instance) 手动触发全局错误处理
 */
app.config.globalProperties.$throw = (err: Error, instance: ComponentPublicInstance | null) =>
  globalErrorHandler(err, instance, null, router, store);

// 将应用挂载到DOM中的#app元素
app.mount('#app');
