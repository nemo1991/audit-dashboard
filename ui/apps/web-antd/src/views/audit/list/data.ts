import type { VbenFormSchema } from '#/adapter/form';
import type { VxeTableGridOptions } from '#/adapter/vxe-table';
import type { AuditTaskApi } from '#/api/audit/task';
import { uploadAuditFile } from '#/api/audit/task'
import { getRangePickerDefaultProps } from '#/utils';
import { getDictOptions } from '@vben/hooks';

export function useFormSchema(): VbenFormSchema[] {
  return [
    {
      fieldName: 'id',
      component: 'Input',
      dependencies: {
        triggerFields: [''],
        show: () => false,
      },
    },
    {
      fieldName: 'name',
      label: '任务名称',
      rules: 'required',
      component: 'Input',
      componentProps: {
        placeholder: '请输入任务名称',
      },
    },
    {
      fieldName: 'inspectType',
      label: '审核类型',
      rules: 'required',
      component: 'Select',
      componentProps: {
        allowClear:true,
        mode:'multiple',
        options: getDictOptions("audit_inspect_type"),
      },
    },
    {
      fieldName: 'objectType',
      label: '对象类型',
      rules: 'required',
      component: 'Select',
      componentProps: {
        options: getDictOptions("audit_object_type"),
      },
    },
    {
      fieldName: 'text',
      label: '文本内容',
      component: 'Textarea',
      componentProps: {
        placeholder: '请输入文本内容',
      },
    },
    {
      fieldName: 'file',
      label: '文件',
      component: 'FileUpload',
      componentProps:{
        api:uploadAuditFile
      }
    },
    {
      fieldName: 'url',
      label: '链接',
      component: 'Input',
      componentProps: {
        placeholder: '请输入链接',
      },
    },
  ];
}

/** 列表的搜索表单 */
export function useGridFormSchema(): VbenFormSchema[] {
  return [
    {
      fieldName: 'name',
      label: '任务名称',
      component: 'Input',
      componentProps: {
        allowClear: true,
        placeholder: '请输入任务名称',
      },
    },
    {
      fieldName: 'inspectType',
      label: '审核类型',
      component:'Select',
      componentProps: {
        allowClear: true,
        options: getDictOptions("audit_inspect_type"),
        placeholder: '请选择对象类型',
      },
    },
    {
      fieldName: 'objectType',
      label: '对象类型',
      component: 'Select',
      componentProps: {
        allowClear: true,
        options: getDictOptions("audit_object_type"),
        placeholder: '请选择对象类型',
      },
    },
    {
      fieldName: 'createTime',
      label: '创建时间',
      component: 'RangePicker',
      componentProps: {
        ...getRangePickerDefaultProps(),
        allowClear: true,
      },
    },
  ];
}

/** 列表的字段 */
export function useGridColumns(): VxeTableGridOptions<AuditTaskApi.Task>['columns'] {
  return [
  { type: 'checkbox', width: 40 },
    {
      field: 'id',
      title: '编号',
      minWidth: 50,
    },
    {
      field: 'name',
      title: '任务名称',
      minWidth: 120,
    },
    {
      field: 'inspectType',
      title: '审核类型',
      minWidth: 150,
      slots: { default: 'inspectType' },
    },
    {
      field: 'objectType',
      title: '对象类型',
      minWidth: 120,
      cellRender: {
        name: 'CellDict',
        props: { type: 'audit_object_type' },
      },
    },
    {
      field: 'status',
      title: '状态',
      minWidth: 80,
      cellRender: {
        name: 'CellDict',
        props: { type: 'audit_inspect_status' },
      },
    },
    {
      field: 'text',
      title: '文本内容',
      minWidth: 120,
    },
    {
      field: 'file',
      title: '文件',
      minWidth: 120,
    },
    {
      field: 'url',
      title: '链接',
      minWidth: 120,
    },
    {
      field: 'createTime',
      title: '创建时间',
      minWidth: 120,
      formatter: 'formatDateTime',
    },
    {
      title: '操作',
      width: 200,
      fixed: 'right',
      slots: { default: 'actions' },
    },
  ];
}
