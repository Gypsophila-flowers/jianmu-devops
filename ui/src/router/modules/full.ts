import { RouteLocationNormalizedLoaded, RouteRecordRaw } from 'vue-router';

/**
 * 全屏布局下的路由配置
 * 用于不需要平台侧边栏/头部的全屏页面，如管道编辑器、流程执行记录详情等
 */
export default [
  {
    name: 'create-pipeline',
    path: 'project/pipeline-editor',
    component: () => import('@/views/project/pipeline-editor.vue'),
    meta: {
      title: '创建管道项目',
    },
  },
  {
    name: 'update-pipeline',
    path: 'project/pipeline-editor/:id',
    component: () => import('@/views/project/pipeline-editor.vue'),
    meta: {
      title: '编辑管道项目',
    },
    props: ({ params: { id } }: RouteLocationNormalizedLoaded) => ({ id }),
  },
  {
    name: 'workflow-execution-record-detail',
    path: 'workflow-execution-record/detail',
    component: () => import('@/views/workflow-execution-record/detail.vue'),
    props: ({ query: { projectId, workflowExecutionRecordId } }: RouteLocationNormalizedLoaded) => ({
      projectId,
      workflowExecutionRecordId,
    }),
    meta: {
      title: '执行记录',
    },
  },
  {
    path: 'example',
    component: () => import('@/views/project/example.vue'),
  },
] as RouteRecordRaw[];
