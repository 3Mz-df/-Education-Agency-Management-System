<script setup lang="ts">
import { displayText, formatDateTime, packageStatusText } from '@/utils/eams';
import type { CoursePackage } from '@/service/api';

defineOptions({ name: 'PackageDetail' });

defineProps<{ packageData: CoursePackage }>();
const emit = defineEmits<{ close: [] }>();

function close() {
  emit('close');
}

function handleVisible(show: boolean) {
  if (!show) close();
}
</script>

<template>
  <NModal
    :show="true"
    preset="card"
    title="套餐详情"
    class="w-640px max-w-95vw"
    content-style="max-height: 65vh; overflow-y: auto"
    @update:show="handleVisible"
  >
    <NDescriptions bordered :column="1" label-placement="left">
      <NDescriptionsItem label="套餐名称">
        <span class="break-all">{{ packageData.packageName }}</span>
      </NDescriptionsItem>
      <NDescriptionsItem label="套餐价格">
        <span class="text-18px tabular-nums">¥ {{ packageData.price.toFixed(2) }}</span>
      </NDescriptionsItem>
      <NDescriptionsItem label="状态">
        <NTag size="small" :bordered="false" :type="packageData.status === 1 ? 'success' : 'default'">
          {{ packageStatusText(packageData.status) }}
        </NTag>
      </NDescriptionsItem>
      <NDescriptionsItem label="套餐简介">
        <span class="whitespace-pre-wrap break-all">{{ displayText(packageData.description) }}</span>
      </NDescriptionsItem>
      <NDescriptionsItem label="套餐 ID">{{ packageData.id }}</NDescriptionsItem>
      <NDescriptionsItem label="创建时间">{{ formatDateTime(packageData.createTime) }}</NDescriptionsItem>
      <NDescriptionsItem label="更新时间">{{ formatDateTime(packageData.updateTime) }}</NDescriptionsItem>
    </NDescriptions>
    <template #footer>
      <NSpace justify="end">
        <NButton @click="close">关闭</NButton>
      </NSpace>
    </template>
  </NModal>
</template>
