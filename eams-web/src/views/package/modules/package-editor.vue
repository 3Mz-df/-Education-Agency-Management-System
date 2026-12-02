<script setup lang="ts">
import { reactive, ref } from 'vue';
import type { FormInst, FormRules } from 'naive-ui';
import { getPackagePriceError, packageStatusText } from '@/utils/eams';
import { fetchAddPackage, fetchUpdatePackage } from '@/service/api';
import type { CoursePackage, PackageAddDTO } from '@/service/api';

defineOptions({ name: 'PackageEditor' });

const props = defineProps<{ packageData: CoursePackage | null }>();
const emit = defineEmits<{ close: []; saved: [] }>();
const formRef = ref<FormInst | null>(null);
const saving = ref(false);
const saveError = ref('');
// 表单使用独立数据，输入或取消编辑不会直接修改列表中的对象。
const form = reactive({
  packageName: props.packageData?.packageName ?? '',
  description: props.packageData?.description ?? '',
  price: props.packageData ? props.packageData.price.toFixed(2) : ''
});
const rules: FormRules = {
  packageName: [
    { required: true, whitespace: true, message: '请输入套餐名称', trigger: ['input', 'blur'] },
    { max: 100, message: '套餐名称不能超过 100 个字符', trigger: 'blur' }
  ],
  description: { max: 1000, message: '套餐简介不能超过 1000 个字符', trigger: 'blur' },
  price: {
    required: true,
    validator: (_rule, value: string) => {
      const error = getPackagePriceError(value);
      return error ? new Error(error) : true;
    },
    trigger: ['input', 'blur']
  }
};

function close() {
  if (!saving.value) emit('close');
}

function handleVisible(show: boolean) {
  if (!show) close();
}

async function save() {
  if (saving.value || !formRef.value) return;
  saving.value = true;
  saveError.value = '';
  try {
    form.packageName = form.packageName.trim();
    form.price = form.price.trim();
    try {
      await formRef.value.validate();
    } catch {
      return;
    }
    // 先校验原始价格文本，再转换为数值；简介为空时仍提交空字符串。
    const data: PackageAddDTO = {
      packageName: form.packageName,
      description: form.description.trim(),
      price: Number(form.price)
    };
    const result = props.packageData
      ? await fetchUpdatePackage({ ...data, id: props.packageData.id })
      : await fetchAddPackage(data);
    if (result.error !== null) {
      saveError.value = result.error;
      return;
    }
    window.$message?.success(props.packageData ? '套餐修改成功' : '套餐创建成功，已保存为草稿');
    emit('saved');
  } finally {
    saving.value = false;
  }
}
</script>

<template>
  <NModal
    :show="true"
    preset="card"
    :title="packageData ? '编辑套餐' : '新增套餐'"
    class="w-620px max-w-95vw"
    content-style="max-height: 65vh; overflow-y: auto"
    :mask-closable="!saving"
    :close-on-esc="!saving"
    :closable="!saving"
    @update:show="handleVisible"
  >
    <p class="mb-20px text-14px" style="color: var(--eams-muted)">
      {{ packageData ? `当前状态：${packageStatusText(packageData.status)}` : '新套餐默认保存为草稿。' }}
    </p>
    <NAlert v-if="saveError" type="error" class="mb-20px" :show-icon="false">{{ saveError }}</NAlert>
    <NForm ref="formRef" :model="form" :rules="rules" :disabled="saving" label-placement="top">
      <NFormItem label="套餐名称" path="packageName">
        <NInput v-model:value="form.packageName" placeholder="请输入套餐名称" :maxlength="100" show-count />
      </NFormItem>
      <NFormItem label="套餐价格（元）" path="price">
        <div class="w-full">
          <NInput v-model:value="form.price" placeholder="请输入价格，例如 199.00" inputmode="decimal">
            <template #prefix>¥</template>
          </NInput>
          <p class="mt-8px text-12px" style="color: var(--eams-muted)">允许为 0，最多保留两位小数。</p>
        </div>
      </NFormItem>
      <NFormItem label="套餐简介" path="description">
        <NInput
          v-model:value="form.description"
          type="textarea"
          :placeholder="packageData ? '选填，留空将清空原有简介' : '介绍套餐内容（选填）'"
          :maxlength="1000"
          show-count
          :autosize="{ minRows: 4, maxRows: 8 }"
        />
      </NFormItem>
    </NForm>
    <template #footer>
      <NSpace justify="end">
        <NButton :disabled="saving" @click="close">取消</NButton>
        <NButton type="primary" :loading="saving" @click="save">{{ packageData ? '保存修改' : '保存草稿' }}</NButton>
      </NSpace>
    </template>
  </NModal>
</template>
