<script setup lang="ts">
import { reactive, ref, shallowRef } from 'vue';
import type { FormInst, FormRules } from 'naive-ui';
import { displayText, getPackagePriceError } from '@/utils/eams';
import { fetchAddPackage } from '@/service/api';
import type { PackageAddDTO } from '@/service/api';

defineOptions({ name: 'CoursePackage' });

const formRef = ref<FormInst | null>(null);
const saving = ref(false);
const saveError = ref('');
const savedPackage = shallowRef<(PackageAddDTO & { id: number }) | null>(null);
const form = reactive({ packageName: '', description: '', price: '' });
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

function resetForm() {
  if (saving.value) return;
  Object.assign(form, { packageName: '', description: '', price: '' });
  saveError.value = '';
  formRef.value?.restoreValidation();
}

function createAnother() {
  if (saving.value) return;
  resetForm();
  savedPackage.value = null;
}

async function savePackage() {
  if (saving.value) return;
  saving.value = true;
  saveError.value = '';
  try {
    form.packageName = form.packageName.trim();
    form.price = form.price.trim();
    try {
      await formRef.value?.validate();
    } catch {
      return;
    }
    // 价格先按原始文本校验，通过后再转为JSON数值提交。
    const data: PackageAddDTO = {
      packageName: form.packageName,
      description: form.description.trim(),
      price: Number(form.price)
    };
    const result = await fetchAddPackage(data);
    if (result.error !== null) {
      saveError.value = result.error;
      return;
    }
    // 此处展示本次提交成功的回执，不作为全部套餐的列表。
    savedPackage.value = { ...data, id: result.data };
    window.$message?.success('套餐创建成功，已保存为草稿');
  } finally {
    saving.value = false;
  }
}
</script>

<template>
  <div class="package-page">
    <div class="package-heading">
      <div>
        <p class="package-eyebrow">课程套餐</p>
        <h1>{{ savedPackage ? '套餐已创建' : '新增套餐' }}</h1>
      </div>
      <NTag size="small" :bordered="false">草稿</NTag>
    </div>

    <NCard v-if="savedPackage" :bordered="false" class="card-wrapper">
      <NResult status="success" title="套餐创建成功" description="套餐资料已保存为草稿。" class="mb-24px" />
      <NDescriptions bordered :column="1" label-placement="left">
        <NDescriptionsItem label="套餐名称">
          <span class="break-all">{{ savedPackage.packageName }}</span>
        </NDescriptionsItem>
        <NDescriptionsItem label="套餐价格">
          <span class="package-price">¥ {{ savedPackage.price.toFixed(2) }}</span>
        </NDescriptionsItem>
        <NDescriptionsItem label="套餐简介">
          <span class="whitespace-pre-wrap break-all">{{ displayText(savedPackage.description) }}</span>
        </NDescriptionsItem>
        <NDescriptionsItem label="套餐 ID">{{ savedPackage.id }}</NDescriptionsItem>
        <NDescriptionsItem label="状态">草稿</NDescriptionsItem>
      </NDescriptions>
      <template #footer>
        <NSpace justify="end">
          <NButton type="primary" @click="createAnother">继续新增</NButton>
        </NSpace>
      </template>
    </NCard>

    <NCard v-else title="套餐资料" :bordered="false" class="card-wrapper">
      <p class="package-description">填写套餐名称、价格与简介，保存后默认为草稿。</p>
      <NAlert v-if="saveError" type="error" class="mb-20px" :show-icon="false">{{ saveError }}</NAlert>
      <NForm ref="formRef" :model="form" :rules="rules" :disabled="saving" label-placement="top">
        <NFormItem label="套餐名称" path="packageName">
          <NInput v-model:value="form.packageName" placeholder="例如：Java 入门套餐" :maxlength="100" show-count />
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
            placeholder="介绍套餐内容（选填）"
            :maxlength="1000"
            show-count
            :autosize="{ minRows: 5, maxRows: 10 }"
          />
        </NFormItem>
      </NForm>
      <template #footer>
        <NSpace justify="end">
          <NButton :disabled="saving" @click="resetForm">清空</NButton>
          <NButton type="primary" :loading="saving" @click="savePackage">保存草稿</NButton>
        </NSpace>
      </template>
    </NCard>
  </div>
</template>

<style scoped>
.package-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
  width: 100%;
  max-width: 860px;
  margin: 0 auto;
}

.package-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.package-eyebrow {
  margin-bottom: 6px;
  color: var(--eams-muted);
  font-size: 12px;
  letter-spacing: 0.12em;
}

.package-heading h1 {
  color: var(--eams-heading);
  font-family: var(--eams-display-font);
  font-size: 28px;
  font-weight: 600;
}

.package-description {
  margin-bottom: 24px;
  color: var(--eams-muted);
  font-size: 14px;
  line-height: 1.8;
}

.package-price {
  font-size: 18px;
  font-variant-numeric: tabular-nums;
}
</style>
