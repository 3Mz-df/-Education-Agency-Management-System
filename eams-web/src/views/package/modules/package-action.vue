<script setup lang="ts">
import { computed, ref } from 'vue';
import { fetchDeletePackage, fetchOffShelfPackage, fetchPublishPackage } from '@/service/api';
import type { CoursePackage } from '@/service/api';

defineOptions({ name: 'PackageAction' });

const props = defineProps<{ packageData: CoursePackage; action: 'publish' | 'offShelf' | 'delete' }>();
const emit = defineEmits<{ close: []; finished: [] }>();
const submitting = ref(false);
const actionInfo = computed(
  () =>
    ({
      publish: { text: '上架', type: 'primary' as const, description: '确认后套餐状态将变为上架。' },
      offShelf: { text: '下架', type: 'warning' as const, description: '下架后可再次上架，也可删除。' },
      delete: { text: '删除', type: 'error' as const, description: '删除后无法恢复，请确认套餐资料已不再需要。' }
    })[props.action]
);
const requests = { publish: fetchPublishPackage, offShelf: fetchOffShelfPackage, delete: fetchDeletePackage };

function close() {
  if (!submitting.value) emit('close');
}

function handleVisible(show: boolean) {
  if (!show) close();
}

async function submit() {
  if (submitting.value) return;
  submitting.value = true;
  try {
    // 请求使用数据库中的套餐ID；提交期间阻止重复操作和关闭确认框。
    const result = await requests[props.action](props.packageData.id);
    if (result.error === null) window.$message?.success(`套餐已${actionInfo.value.text}`);
    // 请求封装统一显示失败提示；成功或失败后均刷新，读取后端的最新状态。
    emit('finished');
  } finally {
    submitting.value = false;
  }
}
</script>

<template>
  <NModal
    :show="true"
    preset="card"
    :title="`${actionInfo.text}套餐`"
    class="w-480px max-w-95vw"
    :mask-closable="!submitting"
    :close-on-esc="!submitting"
    :closable="!submitting"
    @update:show="handleVisible"
  >
    <p class="break-all leading-7">确定{{ actionInfo.text }}套餐「{{ packageData.packageName }}」吗？</p>
    <p class="mt-8px text-14px" style="color: var(--eams-muted)">{{ actionInfo.description }}</p>
    <template #footer>
      <NSpace justify="end">
        <NButton :disabled="submitting" @click="close">取消</NButton>
        <NButton :type="actionInfo.type" :loading="submitting" :disabled="submitting" @click="submit">
          确认{{ actionInfo.text }}
        </NButton>
      </NSpace>
    </template>
  </NModal>
</template>
