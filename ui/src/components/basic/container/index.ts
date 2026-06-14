import { ElContainer } from 'element-plus';
import { Component, computed, VNode } from 'vue';

/**
 * 自定义容器组件
 * 扩展Element Plus的ElContainer，增加自动检测布局方向的功能
 * 当包含jm-header或jm-footer子组件时，自动切换为垂直布局
 */
export default {
  ...ElContainer,
  name: 'jm.container',
  setup(props: any, { slots }: { slots: any }) {
    /**
     * 计算容器是否为垂直布局
     * 优先级：props.direction > 自动检测子组件类型
     */
    const isVertical = computed(() => {
      if (props.direction === 'vertical') {
        return true;
      } else if (props.direction === 'horizontal') {
        return false;
      }
      // 自动检测：如果包含header或footer，则为垂直布局
      if (slots && slots.default) {
        const vNodes: VNode[] = slots.default();
        return vNodes.some(vNode => {
          const tag = (vNode.type as Component).name;
          return tag === 'jm-header' || tag === 'jm-footer';
        });
      } else {
        return false;
      }
    });
    return {
      isVertical,
    };
  },
};
