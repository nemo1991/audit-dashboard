<script lang="ts" setup>
import type { VxeTableGridOptions } from '#/adapter/vxe-table';
import type { AuditTaskApi } from '#/api/audit/task';

import { ref } from 'vue';

import { confirm, Page, useVbenModal } from '@vben/common-ui';
import { isEmpty } from '@vben/utils';

import { message } from 'ant-design-vue';

import { ACTION_ICON, TableAction, useVbenVxeGrid } from '#/adapter/vxe-table';
import { getDictOptions } from '@vben/hooks';
import {
  deleteTask,
  deleteTaskList,
  inspect,
  getTaskPage,
} from '#/api/audit/task';
import { $t } from '#/locales';

import { useGridColumns, useGridFormSchema } from './data';
import Form from './modules/form.vue';
import ResultContent from './modules/result.vue';

// 审核类型字典
const inspectTypeDict = getDictOptions('audit_inspect_type');

/** 根据字典获取标签 */
function getDictLabel(value: string) {
  const dict = inspectTypeDict.find((item) => String(item.value) === value);
  return dict ? dict.label : value;
}

const [FormModal, formModalApi] = useVbenModal({
  connectedComponent: Form,
  destroyOnClose: true,
});

const [ResultModal, resultModalApi] = useVbenModal({
  destroyOnClose: true,
  fullscreen: true,
  title: '审核结果',
});

/** 查看审核结果 */
function handleViewResult(row: AuditTaskApi.Task) {
  resultModalApi.setData({ taskId: row.id, taskName: row.name }).open();
}

/** 刷新表格 */
function handleRefresh() {
  gridApi.query();
}

/** 创建审核任务 */
function handleCreate() {
  formModalApi.setData(null).open();
}

/** 编辑审核任务 */
function handleEdit(row: AuditTaskApi.Task) {
  formModalApi.setData(row).open();
}

/** 删除审核任务 */
async function handleDelete(row: AuditTaskApi.Task) {
  const hideLoading = message.loading({
    content: $t('ui.actionMessage.deleting', [row.id]),
    duration: 0,
  });
  try {
    await deleteTask(row.id!);
    message.success($t('ui.actionMessage.deleteSuccess', [row.id]));
    handleRefresh();
  } finally {
    hideLoading();
  }
}

async function handleInspect(row: AuditTaskApi.Task) {
  const hideLoading = message.loading({
    content:  `审核中，[${row.id}]`,
    duration: 0,
  });
  try {
    await inspect(row.id!);
    message.success(`审核请求成功，[${row.id}]`);
    handleRefresh();
  } finally {
    hideLoading();
  }
}



/** 批量删除审核任务 */
async function handleDeleteBatch() {
  await confirm($t('ui.actionMessage.deleteBatchConfirm'));
  const hideLoading = message.loading({
    content: $t('ui.actionMessage.deletingBatch'),
    duration: 0,
  });
  try {
    await deleteTaskList(checkedIds.value);
    checkedIds.value = [];
    message.success($t('ui.actionMessage.deleteSuccess'));
    handleRefresh();
  } finally {
    hideLoading();
  }
}

const checkedIds = ref<number[]>([]);
function handleRowCheckboxChange({
  records,
}: {
  records: AuditTaskApi.Task[];
}) {
  checkedIds.value = records.map((item) => item.id!);
}


const [Grid, gridApi] = useVbenVxeGrid({
  formOptions: {
    schema: useGridFormSchema(),
  },
  gridOptions: {
    columns: useGridColumns(),
    height: 'auto',
    keepSource: true,
    proxyConfig: {
      ajax: {
        query: async ({ page }, formValues) => {
          return await getTaskPage({
            pageNo: page.currentPage,
            pageSize: page.pageSize,
            ...formValues,
          });
        },
      },
    },
    rowConfig: {
      keyField: 'id',
      isHover: true,
    },
    toolbarConfig: {
      refresh: true,
      search: true,
    },
  } as VxeTableGridOptions<AuditTaskApi.Task>,
  gridEvents: {
    checkboxAll: handleRowCheckboxChange,
    checkboxChange: handleRowCheckboxChange,
  },
});
</script>

<template>
  <Page auto-content-height>
    <FormModal @success="handleRefresh" />
    <ResultModal>
      <ResultContent v-bind="resultModalApi.getData()" />
    </ResultModal>
    <Grid table-title="审核任务列表">
      <template #toolbar-tools>
        <TableAction
          :actions="[
            {
              label: $t('ui.actionTitle.create', ['审核任务']),
              type: 'primary',
              icon: ACTION_ICON.ADD,
              onClick: handleCreate,
            },
            {
              label: $t('ui.actionTitle.deleteBatch'),
              type: 'primary',
              danger: true,
              icon: ACTION_ICON.DELETE,
              disabled: isEmpty(checkedIds),
              onClick: handleDeleteBatch,
            },
          ]"
        />
      </template>
      <template #inspectType="{ row }">
        <template v-if="row.inspectType">
          <a-tag
            v-for="(type, index) in row.inspectType.split(',')"
            :key="index"
            class="mr-1 mb-1"
          >
            {{ getDictLabel(type) }}
          </a-tag>
        </template>
      </template>
      <template #actions="{ row }">
        <TableAction
          :actions="[
            {
              label: $t('common.edit'),
              type: 'link',
              icon: ACTION_ICON.EDIT,
              onClick: handleEdit.bind(null, row),
              ifShow: row.status === 0,
            },
            {
              label: '审核',
              type: 'link',
              icon: ACTION_ICON.AUDIT,
              onClick: handleInspect.bind(null, row),
              // 状态为审核完成 (2) 或审核中 (1) 时不显示
              ifShow: row.status === 0,
            },
            {
              label: '结果',
              type: 'link',
              icon: ACTION_ICON.VIEW,
              onClick: handleViewResult.bind(null, row),
              // 状态为新建 (0) 或审核中 (1) 时不显示
              ifShow: row.status === 2,
            },
            {
              label: $t('common.delete'),
              type: 'link',
              danger: true,
              icon: ACTION_ICON.DELETE,
              popConfirm: {
                title: $t('ui.actionMessage.deleteConfirm', [row.id]),
                confirm: handleDelete.bind(null, row),
              },
            },
          ]"
        />
      </template>
    </Grid>
  </Page>
</template>
