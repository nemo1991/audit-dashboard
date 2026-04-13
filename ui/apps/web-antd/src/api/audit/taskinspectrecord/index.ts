import type { PageParam, PageResult } from '@vben/request';

import { requestClient } from '#/api/request';

export namespace AuditTaskInspectRecordApi {
  /** 审核结果记录信息 */
  export interface TaskInspectRecord {
    id: number; // 编号
    taskId: number; // 任务编号
    inspectType?: string; // 审核类型
    inspectResult?: string; // 审核结果
    inspectJson?: string; // 审核结果 JSON
    createTime?: string; // 创建时间
  }

  /** 审核结果记录分页请求参数 */
  export interface TaskInspectRecordPageParam extends PageParam {
    taskId?: number; // 任务编号
    inspectType?: string; // 审核类型
  }
}

/** 查询审核结果记录分页 */
export function getTaskInspectRecordPage(params: AuditTaskInspectRecordApi.TaskInspectRecordPageParam) {
  return requestClient.get<PageResult<AuditTaskInspectRecordApi.TaskInspectRecord>>(
    '/audit/task-inspect-record/page',
    { params },
  );
}

/** 根据任务编号查询审核结果记录列表 */
export function getTaskInspectRecordListByTaskId(taskId: number) {
  return requestClient.get<AuditTaskInspectRecordApi.TaskInspectRecord[]>(
    `/audit/task-inspect-record/list-by-task-id?taskId=${taskId}`,
  );
}

/** 查询审核结果记录详情 */
export function getTaskInspectRecord(id: number) {
  return requestClient.get<AuditTaskInspectRecordApi.TaskInspectRecord>(
    `/audit/task-inspect-record/get?id=${id}`,
  );
}

/** 新增审核结果记录 */
export function createTaskInspectRecord(data: AuditTaskInspectRecordApi.TaskInspectRecord) {
  return requestClient.post('/audit/task-inspect-record/create', data);
}

/** 修改审核结果记录 */
export function updateTaskInspectRecord(data: AuditTaskInspectRecordApi.TaskInspectRecord) {
  return requestClient.put('/audit/task-inspect-record/update', data);
}

/** 删除审核结果记录 */
export function deleteTaskInspectRecord(id: number) {
  return requestClient.delete(`/audit/task-inspect-record/delete?id=${id}`);
}

/** 批量删除审核结果记录 */
export function deleteTaskInspectRecordList(ids: number[]) {
  return requestClient.delete(
    `/audit/task-inspect-record/delete-list?ids=${ids.join(',')}`,
  );
}

/** 导出审核结果记录 */
export function exportTaskInspectRecord(params: any) {
  return requestClient.download('/audit/task-inspect-record/export-excel', { params });
}
