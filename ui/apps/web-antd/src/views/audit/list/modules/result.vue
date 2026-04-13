<script lang="ts" setup>
import { watch, ref, computed } from 'vue';

import { getDictOptions } from '@vben/hooks';

import { getTaskInspectRecordListByTaskId } from '#/api/audit/taskinspectrecord';

interface InspectDetail {
  result: boolean;
  items?: Array<{
    item: string;
    reason: string;
    suggestion: string;
    risk: string;
    position: string;
  }>;
  summary?: string;
}

// 审核类型字典
const inspectTypeDict = getDictOptions('audit_inspect_type');

// 根据字典获取标签
function getDictLabel(value: string): string {
  const dict = inspectTypeDict.find((item) => String(item.value) === value);
  return dict ? dict.label : value;
}

// 解析审核详情 JSON
function parseInspectJson(jsonStr: string): InspectDetail | null {
  if (!jsonStr) return null;
  try {
    return JSON.parse(jsonStr);
  } catch {
    return null;
  }
}

// 优化：缓存解析结果，避免重复调用 JSON.parse
const inspectDetailCache = new Map<string, InspectDetail | null>();

function getInspectDetail(jsonStr: string): InspectDetail | null {
  if (!jsonStr) return null;
  const cached = inspectDetailCache.get(jsonStr);
  if (cached !== undefined) return cached;

  const result = parseInspectJson(jsonStr);
  inspectDetailCache.set(jsonStr, result);
  return result;
}

const props = defineProps<{
  taskId?: number;
  taskName?: string;
}>();

// 存储处理后的数据
const processedData = ref<Array<{
  row: any;
  detail: InspectDetail | null;
}>>([]);

// 审核类型标签
const inspectTypeLabels = computed(() => {
  return processedData.value.map(item => {
    if (item.row.inspectType) {
      const types = item.row.inspectType.split(',').map((t: string) => getDictLabel(t));
      return types.join(', ');
    }
    return '';
  });
});

// 监听 props 变化，加载数据
watch(
  () => props.taskId,
  async (newTaskId) => {
    if (!newTaskId) return;

    try {
      const res = await getTaskInspectRecordListByTaskId(newTaskId);
      // 确保 res 是数组
      const dataArray = Array.isArray(res) ? res : [];
      // 预先处理数据，解析 JSON
      processedData.value = dataArray.map(row => ({
        row,
        detail: getInspectDetail(row.inspectJson || ''),
      }));
    } catch (error) {
      console.error('加载审核结果失败:', error);
    }
  },
  { immediate: true },
);
</script>

<template>
  <div class="p-4">
    <!-- 任务名称 -->
    <div v-if="taskName" class="mb-4 font-medium">
      任务名称：{{ taskName }}
    </div>

    <!-- 审核详情列表 -->
    <div class="space-y-6">
      <div
        v-for="(item, index) in processedData"
        :key="item.row.id"
        class="border rounded-lg p-4"
      >
        <!-- 标题行 -->
        <div class="flex items-center justify-between mb-4 pb-3 border-b">
          <div class="flex items-center gap-4">
            <span class="text-gray-500">审核类型：</span>
            <span class="font-medium">{{ inspectTypeLabels[index] }}</span>
          </div>
          <div class="text-gray-500 text-sm">
            审核时间：{{ item.row.createTime }}
          </div>
        </div>

        <div v-if="item.detail" class="space-y-4">
          <!-- 审核结果 -->
          <div>
            <span class="font-medium">审核结果：</span>
            <span :style="{
              color: item.detail.result ? '#52c41a' : '#ff4d4f',
              padding: '2px 8px',
              background: item.detail.result ? '#f6ffed' : '#fff1f0',
              border: item.detail.result ? '1px solid #b7eb8f' : '1px solid #ffa39e',
              borderRadius: '2px'
            }">
              {{ item.detail.result ? '通过' : '不通过' }}
            </span>
          </div>

          <!-- 未通过项目列表 -->
          <div v-if="item.detail.items?.length">
            <div class="font-semibold text-gray-900 mb-2">未通过项目</div>
            <div
              v-for="(detailItem, detailIndex) in item.detail.items"
              :key="detailIndex"
              class="border rounded-lg p-3 mb-2 bg-gray-50"
            >
              <div class="font-medium mb-2">项目 {{ detailIndex + 1 }}: {{ detailItem.item }}</div>
              <div class="grid gap-2">
                <div>
                  <span class="text-gray-600">原因：</span>
                  <span class="text-red-600">{{ detailItem.reason }}</span>
                </div>
                <div>
                  <span class="text-gray-600">风险评估：</span>
                  <span class="text-orange-500 bg-orange-50 px-2 py-1 rounded">{{ detailItem.risk }}</span>
                </div>
                <div>
                  <span class="text-gray-600">位置：</span>
                  <code class="bg-white px-2 py-1 rounded border">{{ detailItem.position }}</code>
                </div>
                <div>
                  <span class="text-gray-600">合规建议：</span>
                  {{ detailItem.suggestion }}
                </div>
              </div>
            </div>
          </div>

          <!-- 总结 -->
          <div v-if="item.detail.summary" class="bg-gray-50 p-3 rounded-lg">
            <div class="font-semibold text-gray-900 mb-2">总结</div>
            <p class="text-gray-600 m-0 leading-relaxed">{{ item.detail.summary }}</p>
          </div>
        </div>
        <div v-else class="text-gray-500 py-4 text-center">
          暂无审核详情
        </div>
      </div>

      <!-- 空状态 -->
      <div v-if="processedData.length === 0" class="text-center py-12">
        <div class="text-gray-400">暂无审核结果数据</div>
      </div>
    </div>
  </div>
</template>

<style scoped>
</style>
