import { ActionContext, Module } from 'vuex';
import { IRootState } from '@/model';
import { IState } from '@/model/modules/workflow-execution-record';
import { ITaskExecutionRecordVo, IWorkflowExecutionRecordVo } from '@/api/dto/workflow-execution-record';
import {
  fetchProjectDetail,
  fetchWorkflow,
  listAsyncTaskInstance,
  listWorkflowExecutionRecord,
} from '@/api/view-no-auth';
import yaml from 'yaml';
import { INodeDefVo, IProjectDetailVo } from '@/api/dto/project';

/**
 * 命名空间
 */
export const namespace = 'workflow-execution-record';

export default {
  namespaced: true,
  /**
   * 状态工厂函数
   * 初始化流程执行记录详情的空状态
   */
  state: () => {
    return {
      recordDetail: {
        project: undefined,
        navScrollLeft: 0,
        allRecords: [],
        record: undefined,
        recordDsl: undefined,
        taskRecords: [],
        nodeInfos: [],
      },
    };
  },
  mutations: {
    /**
     * 更新流程执行记录详情
     * 将获取到的项目信息、所有执行记录、当前记录、DSL、任务记录等批量更新到state中
     * @param state 当前模块状态
     * @param param1 包含project、allRecords、record、recordDsl、taskRecords、nodeInfos的部分对象
     */
    mutateRecordDetail(
      state: IState,
      {
        project,
        allRecords = [],
        record,
        recordDsl,
        taskRecords = [],
        nodeInfos = [],
      }: Partial<{
        project: IProjectDetailVo;
        allRecords: IWorkflowExecutionRecordVo[];
        record: IWorkflowExecutionRecordVo;
        recordDsl: string;
        taskRecords: ITaskExecutionRecordVo[];
        nodeInfos: INodeDefVo[];
      }>,
    ) {
      const { recordDetail } = state;
      recordDetail.project = project;
      recordDetail.allRecords = allRecords;
      recordDetail.record = record;
      recordDetail.recordDsl = recordDsl;
      recordDetail.taskRecords = taskRecords;
      recordDetail.nodeInfos = nodeInfos;
    },
    /**
     * 更新导航栏的水平滚动位置
     * 用于在执行记录列表中记住用户的滚动位置
     * @param state 当前模块状态
     * @param navScrollLeft 导航栏水平滚动偏移量（像素）
     */
    mutateRecordDetailNavScrollLeft(state: IState, navScrollLeft) {
      const { recordDetail } = state;
      recordDetail.navScrollLeft = navScrollLeft;
    },
  },
  actions: {
    /**
     * 获取流程执行记录的完整详情
     * 包括项目详情、全部执行记录、指定记录的DSL和任务实例列表
     * 如果没有指定记录ID，则默认选择最新的一条记录
     * @param param0 ActionContext
     * @param param1 包含projectId（项目ID）和可选的workflowExecutionRecordId（执行记录ID）
     */
    async fetchDetail(
      { commit }: ActionContext<IState, IRootState>,
      {
        projectId,
        workflowExecutionRecordId,
      }: {
        projectId: string;
        workflowExecutionRecordId?: string;
      },
    ): Promise<void> {
      const project = await fetchProjectDetail(projectId);
      const allRecords = await listWorkflowExecutionRecord(project.workflowRef);
      let record =
        allRecords.length === 0
          ? undefined
          : workflowExecutionRecordId
            ? allRecords.find(item => item.id === workflowExecutionRecordId)
            : allRecords[0];
      const { dslText, nodes } = await fetchWorkflow(
        record ? record.workflowRef : project.workflowRef,
        record ? record.workflowVersion : project.workflowVersion,
      );
      const recordDsl = dslText;
      const nodeInfos = nodes.filter(({ metadata }) => metadata).map(({ metadata }) => JSON.parse(metadata as string));
      if (!record) {
        const dsl = yaml.parse(recordDsl);
        const description = dsl.workflow?.description || dsl.pipeline?.description;

        record = {
          id: '',
          serialNo: 0,
          name: project.workflowName,
          workflowRef: project.workflowRef,
          workflowVersion: project.workflowVersion,
          description,
          startTime: '',
          status: '',
          triggerId: '',
          triggerType: project.triggerType,
        };
      }
      const taskRecords = !record.triggerId
        ? []
        : (await listAsyncTaskInstance(record.triggerId)).map(instance => {
          return {
            instanceId: '',
            businessId: instance.id,
            nodeName: instance.asyncTaskRef,
            defKey: instance.asyncTaskType,
            startTime: instance.startTime,
            endTime: instance.endTime,
            status: instance.status,
            taskCaches: instance.taskCaches,
          };
        });
      commit('mutateRecordDetail', { project, allRecords, record, recordDsl, taskRecords, nodeInfos });
    },
  },
} as Module<IState, IRootState>;
