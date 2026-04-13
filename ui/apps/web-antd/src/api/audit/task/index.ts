import type { PageParam, PageResult } from '@vben/request';

import { requestClient } from '#/api/request';
import type { AxiosProgressEvent } from '#/api/infra/file';

export namespace AuditTaskApi {
  /** 审核任务信息 */
  export interface Task {
    id: number; // 编号
    name?: string; // 名字
    inspectType?: string; // 审核类型
    objectType?: string; // 对象类型
    text?: string;
    file: string;
    url: string;
    status:number;
  }
}

/** 查询审核任务分页 */
export function getTaskPage(params: PageParam) {
  return requestClient.get<PageResult<AuditTaskApi.Task>>(
    '/audit/task/page',
    { params },
  );
}




/** 查询审核任务详情 */
export function getTask(id: number) {
  return requestClient.get<AuditTaskApi.Task>(
    `/audit/task/get?id=${id}`,
  );
}

export function inspect(id: number) {
  return requestClient.post(
    '/audit/task/inspect',{id}
  );
}

/** 新增审核任务 */
export function createTask(data: AuditTaskApi.Task) {
  return requestClient.post('/audit/task/create', data);
}

/** 修改审核任务 */
export function updateTask(data: AuditTaskApi.Task) {
  return requestClient.put('/audit/task/update', data);
}

/** 删除审核任务 */
export function deleteTask(id: number) {
  return requestClient.delete(`/audit/task/delete?id=${id}`);
}

/** 批量删除审核任务 */
export function deleteTaskList(ids: number[]) {
  return requestClient.delete(
    `/audit/task/delete-list?ids=${ids.join(',')}`,
  );
}

/** 导出审核任务 */
export function exportTask(params: any) {
  return requestClient.download('/audit/task/export-excel', { params });
}

/** 上传文件 */
export function uploadAuditFile(
   file: File,
    onUploadProgress?: AxiosProgressEvent,
) {
  const data  =  { file,directory: "audit_task" };
  return requestClient.upload('/audit/task/upload', data, { onUploadProgress });
}
