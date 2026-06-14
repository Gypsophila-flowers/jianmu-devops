import { App } from 'vue';
import { locale } from 'element-plus';
import lang from 'element-plus/lib/locale/lang/zh-cn';
import 'dayjs/locale/zh-cn';
// 设置element-plus自定义主题色样式
import './theme/custom-element-plus/index.scss';
// 设置element-plus国际化
locale(lang);
// 设置公共组件全局样式
// 必须晚于element-plus全局样式加载，否则，无法覆盖
import './theme/index.less';
// 设置jm-icon样式
import './theme/icon/button/css/jm-icon-button.css';
import './theme/icon/tabs/css/jm-icon-tab.css';
import './theme/icon/link/css/jm-icon-link.css';
import './theme/icon/menu/css/jm-icon-menu.css';
import './theme/icon/input/css/jm-icon-input.css';
import './theme/icon/workflow/css/jm-icon-workflow.css';

import JmLoading from './notice/loading';
import JmMessage from './notice/message';
import JmMessageBox from './notice/message-box';
import JmInfiniteScroll from './infinite-scroll';

/**
 * 全局组件注册插件
 * 通过app.use()安装时自动注册所有公共组件、指令和全局属性
 */
export default {
  /**
   * Vue插件安装方法
   * 自动扫描组件目录，注册所有具名组件、全局指令和全局属性
   * @param app Vue应用实例
   */
  install: (app: App) => {
    // 动态加载组件
    Object.values(import.meta.globEager('./**/index.vue'))
      .concat(Object.values(import.meta.globEager('./**/index.ts')))
      // 全局注册组件
      .forEach(({ default: component }) => {
        if (!component.name) {
          return;
        }
        app.component(component.name, component);
      });

    // 全局注册指令
    app.directive('loading', JmLoading.directive);
    app.directive('scroll', JmInfiniteScroll.directive);
    // 全局注册变量
    app.config.globalProperties.$loading = JmLoading.service;
    app.config.globalProperties.$success = JmMessage.success;
    app.config.globalProperties.$warning = JmMessage.warning;
    app.config.globalProperties.$info = JmMessage.info;
    app.config.globalProperties.$error = JmMessage.error;
    app.config.globalProperties.$alert = JmMessageBox.alert;
    app.config.globalProperties.$confirm = JmMessageBox.confirm;
    app.config.globalProperties.$prompt = JmMessageBox.prompt;
  },
};
