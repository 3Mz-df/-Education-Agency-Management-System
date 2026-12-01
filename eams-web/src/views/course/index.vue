<script setup lang="ts">
import { computed, h, onMounted, reactive, ref, shallowRef } from 'vue';
import { NButton, NSpace, NTag, NTooltip } from 'naive-ui';
import type { DataTableColumns, FormInst, FormRules } from 'naive-ui';
import { displayText, formatDateTime } from '@/utils/eams';
import {
  fetchAddCourse,
  fetchCourseDetail,
  fetchCoursePage,
  fetchDeleteCourse,
  fetchOffShelfCourse,
  fetchPublishCourse,
  fetchUpdateCourse
} from '@/service/api';
import type { Course } from '@/service/api';

defineOptions({ name: 'Course' });

const courses = shallowRef<Course[]>([]);
const loading = ref(false);
const loadError = ref('');
const filters = reactive({ keyword: '', status: null as number | null });
const detailCourse = shallowRef<Course | null>(null);
const detailLoadingId = ref<number | null>(null);
const showEditor = ref(false);
const editingCourse = shallowRef<Course | null>(null);
const editLoadingId = ref<number | null>(null);
const statusCourse = shallowRef<Course | null>(null);
const statusSaving = ref(false);
const deleteTarget = shallowRef<Course | null>(null);
const deleting = ref(false);
const saving = ref(false);
const formRef = ref<FormInst | null>(null);
const form = reactive({ courseName: '', description: '' });
const actionBlocked = computed(
  () =>
    detailLoadingId.value !== null ||
    editLoadingId.value !== null ||
    detailCourse.value !== null ||
    showEditor.value ||
    statusCourse.value !== null ||
    deleteTarget.value !== null ||
    saving.value ||
    deleting.value ||
    statusSaving.value
);
let requestVersion = 0;
const pagination = reactive({
  page: 1,
  pageSize: 10,
  itemCount: 0,
  showSizePicker: true,
  pageSizes: [10, 20, 50, 100]
});
const statusOptions = [
  { label: '草稿', value: 0 },
  { label: '上架', value: 1 },
  { label: '下架', value: 2 }
];
const rules: FormRules = {
  courseName: [
    { required: true, whitespace: true, message: '请输入课程名称', trigger: ['input', 'blur'] },
    { max: 100, message: '课程名称不能超过 100 个字符', trigger: 'blur' }
  ],
  description: { max: 1000, message: '课程简介不能超过 1000 个字符', trigger: 'blur' }
};
const columns: DataTableColumns<Course> = [
  {
    title: '序号',
    key: 'rowNumber',
    width: 80,
    // 根据当前分页位置编号，筛选后从第一页重新计算。
    render: (_row, index) => (pagination.page - 1) * pagination.pageSize + index + 1
  },
  { title: '课程名称', key: 'courseName', width: 220, ellipsis: { tooltip: true } },
  {
    title: '课程简介',
    key: 'description',
    minWidth: 240,
    ellipsis: { tooltip: true },
    render: row => displayText(row.description)
  },
  {
    title: '状态',
    key: 'status',
    width: 100,
    render: row =>
      h(
        NTag,
        { size: 'small', bordered: false, type: row.status === 1 ? 'success' : 'default' },
        { default: () => courseStatus(row.status) }
      )
  },
  { title: '创建时间', key: 'createTime', width: 180, render: row => formatDateTime(row.createTime) },
  { title: '更新时间', key: 'updateTime', width: 180, render: row => formatDateTime(row.updateTime) },
  {
    title: '操作',
    key: 'actions',
    width: 280,
    fixed: 'right',
    render: row =>
      h(
        NSpace,
        { size: 4, wrap: false },
        {
          default: () => [
            h(
              NButton,
              {
                size: 'small',
                quaternary: true,
                type: 'primary',
                loading: detailLoadingId.value === row.id,
                disabled: actionBlocked.value || loading.value,
                onClick: () => openDetail(row.id)
              },
              { default: () => '详情' }
            ),
            h(
              NButton,
              {
                size: 'small',
                quaternary: true,
                type: 'primary',
                loading: editLoadingId.value === row.id,
                disabled: actionBlocked.value || loading.value,
                onClick: () => openEdit(row.id)
              },
              { default: () => '编辑' }
            ),
            ...([0, 1, 2].includes(row.status)
              ? [
                  h(
                    NButton,
                    {
                      size: 'small',
                      quaternary: true,
                      type: row.status === 1 ? 'warning' : 'success',
                      disabled: actionBlocked.value || loading.value,
                      onClick: () => confirmStatus(row)
                    },
                    { default: () => (row.status === 1 ? '下架' : '上架') }
                  )
                ]
              : []),
            h(
              NTooltip,
              {},
              {
                trigger: () =>
                  h('span', { class: 'inline-flex' }, [
                    h(
                      NButton,
                      {
                        size: 'small',
                        quaternary: true,
                        type: 'error',
                        disabled: actionBlocked.value || loading.value || ![0, 2].includes(row.status),
                        onClick: () => confirmDelete(row)
                      },
                      { default: () => '删除' }
                    )
                  ]),
                default: () => (row.status === 1 ? '请先下架课程，再进行删除' : '删除课程后无法恢复')
              }
            )
          ]
        }
      )
  }
];

function courseStatus(status: number) {
  return ({ 0: '草稿', 1: '上架', 2: '下架' } as Record<number, string>)[status] ?? String(status);
}

function rowKey(row: Course) {
  return row.id;
}

async function loadCourses() {
  const version = ++requestVersion;
  loading.value = true;
  try {
    const result = await fetchCoursePage({
      pageNum: pagination.page,
      pageSize: pagination.pageSize,
      keyword: filters.keyword.trim() || undefined,
      status: filters.status ?? undefined
    });
    // 操作后的刷新优先，较早发出的列表请求不能覆盖最新结果。
    if (version !== requestVersion) return;
    if (result.error !== null) {
      loadError.value = result.error;
      return;
    }
    loadError.value = '';
    pagination.itemCount = result.data.total;
    const lastPage = Math.max(1, Math.ceil(result.data.total / pagination.pageSize));
    if (pagination.page > lastPage) {
      pagination.page = lastPage;
      await loadCourses();
      return;
    }
    courses.value = result.data.list;
  } finally {
    if (version === requestVersion) loading.value = false;
  }
}

function openAdd() {
  if (actionBlocked.value) return;
  editingCourse.value = null;
  Object.assign(form, { courseName: '', description: '' });
  formRef.value?.restoreValidation();
  showEditor.value = true;
}

function closeEditor() {
  if (!saving.value) showEditor.value = false;
}

function handleModalChange(show: boolean) {
  if (!show) closeEditor();
}

async function openEdit(id: number) {
  if (actionBlocked.value) return;
  editLoadingId.value = id;
  try {
    // 编辑前重新读取详情，表单使用独立副本，取消时不会改动列表。
    const result = await fetchCourseDetail(id);
    if (result.error !== null) return;
    editingCourse.value = result.data;
    Object.assign(form, { courseName: result.data.courseName, description: result.data.description ?? '' });
    formRef.value?.restoreValidation();
    showEditor.value = true;
  } finally {
    editLoadingId.value = null;
  }
}

async function openDetail(id: number) {
  if (actionBlocked.value) return;
  detailLoadingId.value = id;
  try {
    // 每次打开都按 ID 查询最新详情，避免直接使用列表里的旧数据。
    const result = await fetchCourseDetail(id);
    if (result.error !== null) return;
    detailCourse.value = result.data;
  } finally {
    detailLoadingId.value = null;
  }
}

function closeDetail() {
  detailCourse.value = null;
}

function handleDetailVisible(show: boolean) {
  if (!show) closeDetail();
}

function search() {
  pagination.page = 1;
  void loadCourses();
}

function resetFilters() {
  Object.assign(filters, { keyword: '', status: null });
  search();
}

function changePage(page: number) {
  pagination.page = page;
  void loadCourses();
}

function changePageSize(size: number) {
  pagination.pageSize = size;
  search();
}

async function saveCourse() {
  if (saving.value) return;
  saving.value = true;
  try {
    form.courseName = form.courseName.trim();
    try {
      await formRef.value?.validate();
    } catch {
      return;
    }
    const data = { courseName: form.courseName, description: form.description.trim() };
    const result = editingCourse.value
      ? await fetchUpdateCourse({ ...data, id: editingCourse.value.id })
      : await fetchAddCourse(data);
    if (result.error !== null) return;
    window.$message?.success(editingCourse.value ? '课程修改成功' : `课程创建成功，ID：${result.data}`);
    showEditor.value = false;
    if (!editingCourse.value) {
      // 新课程以草稿保存，清除筛选后回到第一页，便于立即查看。
      Object.assign(filters, { keyword: '', status: null });
      pagination.page = 1;
    }
    await loadCourses();
  } finally {
    saving.value = false;
  }
}

function confirmStatus(course: Course) {
  if (actionBlocked.value || ![0, 1, 2].includes(course.status)) return;
  statusCourse.value = course;
}

function closeStatus() {
  if (!statusSaving.value) statusCourse.value = null;
}

function handleStatusVisible(show: boolean) {
  if (!show) closeStatus();
}

async function changeStatus() {
  if (statusSaving.value || !statusCourse.value) return;
  statusSaving.value = true;
  const course = statusCourse.value;
  try {
    const result = course.status === 1 ? await fetchOffShelfCourse(course.id) : await fetchPublishCourse(course.id);
    if (result.error === null) window.$message?.success(course.status === 1 ? '课程已下架' : '课程已上架');
    statusCourse.value = null;
    // 后端负责校验真实状态；无论成功还是状态已被其他请求修改，都重新读取列表。
    await loadCourses();
  } finally {
    statusSaving.value = false;
  }
}

function confirmDelete(course: Course) {
  if (actionBlocked.value || ![0, 2].includes(course.status)) return;
  deleteTarget.value = course;
}

function closeDelete() {
  if (!deleting.value) deleteTarget.value = null;
}

function handleDeleteVisible(show: boolean) {
  if (!show) closeDelete();
}

async function removeCourse() {
  if (deleting.value || !deleteTarget.value) return;
  deleting.value = true;
  try {
    // 请求使用真实ID，页面序号只负责显示。
    const result = await fetchDeleteCourse(deleteTarget.value.id);
    if (result.error === null) window.$message?.success('课程已删除');
    deleteTarget.value = null;
    // 保留筛选，最后一页删空时由列表加载逻辑自动回到有效页码。
    await loadCourses();
  } finally {
    deleting.value = false;
  }
}

onMounted(loadCourses);
</script>

<template>
  <div class="flex-col-stretch gap-16px">
    <NCard title="课程管理" :bordered="false" class="card-wrapper">
      <template #header-extra>
        <NSpace>
          <NButton :loading="loading" @click="loadCourses">刷新</NButton>
          <NButton type="primary" :disabled="actionBlocked || loading" @click="openAdd">新增课程</NButton>
        </NSpace>
      </template>
      <div class="mb-16px flex flex-wrap items-center gap-12px">
        <NInput
          v-model:value="filters.keyword"
          placeholder="搜索课程名称"
          aria-label="课程名称关键词"
          :maxlength="100"
          clearable
          class="w-260px max-w-full"
          @keyup.enter="search"
        />
        <NSelect
          v-model:value="filters.status"
          :options="statusOptions"
          clearable
          placeholder="全部状态"
          aria-label="课程状态筛选"
          class="w-140px"
        />
        <NButton type="primary" :loading="loading" @click="search">查询</NButton>
        <NButton :disabled="loading" @click="resetFilters">重置</NButton>
      </div>
      <p class="mb-16px text-14px text-gray-500">
        符合条件共 {{ pagination.itemCount }} 门课程，新建课程默认保存为草稿。
      </p>
      <NAlert v-if="loadError" type="error" :show-icon="false" class="mb-16px">{{ loadError }}</NAlert>
      <NDataTable
        remote
        :columns="columns"
        :data="courses"
        :loading="loading"
        :row-key="rowKey"
        :pagination="pagination"
        :scroll-x="1320"
        @update:page="changePage"
        @update:page-size="changePageSize"
      />
    </NCard>
    <NModal
      v-if="detailCourse"
      :show="true"
      preset="card"
      title="课程详情"
      class="w-620px max-w-95vw"
      content-style="max-height: 65vh; overflow-y: auto"
      @update:show="handleDetailVisible"
    >
      <NDescriptions bordered :column="1" label-placement="left">
        <NDescriptionsItem label="课程 ID">{{ detailCourse.id }}</NDescriptionsItem>
        <NDescriptionsItem label="课程名称">
          <span class="break-all">{{ detailCourse.courseName }}</span>
        </NDescriptionsItem>
        <NDescriptionsItem label="状态">
          <NTag size="small" :bordered="false" :type="detailCourse.status === 1 ? 'success' : 'default'">
            {{ courseStatus(detailCourse.status) }}
          </NTag>
        </NDescriptionsItem>
        <NDescriptionsItem label="课程简介">
          <span class="whitespace-pre-wrap break-all">{{ displayText(detailCourse.description) }}</span>
        </NDescriptionsItem>
        <NDescriptionsItem label="创建时间">{{ formatDateTime(detailCourse.createTime) }}</NDescriptionsItem>
        <NDescriptionsItem label="更新时间">{{ formatDateTime(detailCourse.updateTime) }}</NDescriptionsItem>
      </NDescriptions>
      <template #footer>
        <NSpace justify="end">
          <NButton @click="closeDetail">关闭</NButton>
        </NSpace>
      </template>
    </NModal>
    <NModal
      :show="showEditor"
      preset="card"
      :title="editingCourse ? '编辑课程' : '新增课程'"
      class="w-580px max-w-95vw"
      :mask-closable="!saving"
      :close-on-esc="!saving"
      :closable="!saving"
      content-style="max-height: 65vh; overflow-y: auto"
      @update:show="handleModalChange"
    >
      <p v-if="editingCourse" class="mb-16px text-14px" style="color: var(--eams-muted)">
        课程 ID：{{ editingCourse.id }} · 当前状态：{{ courseStatus(editingCourse.status) }}
      </p>
      <NForm ref="formRef" :model="form" :rules="rules" :disabled="saving" label-placement="top">
        <NFormItem label="课程名称" path="courseName">
          <NInput v-model:value="form.courseName" placeholder="请输入课程名称" :maxlength="100" show-count />
        </NFormItem>
        <NFormItem label="课程简介" path="description">
          <NInput
            v-model:value="form.description"
            type="textarea"
            :placeholder="editingCourse ? '选填，留空将清空原有简介' : '请输入课程简介（选填）'"
            :maxlength="1000"
            show-count
            :autosize="{ minRows: 4, maxRows: 8 }"
          />
        </NFormItem>
      </NForm>
      <template #footer>
        <NSpace justify="end">
          <NButton :disabled="saving" @click="closeEditor">取消</NButton>
          <NButton type="primary" :loading="saving" @click="saveCourse">
            {{ editingCourse ? '保存修改' : '保存草稿' }}
          </NButton>
        </NSpace>
      </template>
    </NModal>
    <NModal
      v-if="statusCourse"
      :show="true"
      preset="card"
      :title="statusCourse.status === 1 ? '下架课程' : '上架课程'"
      class="w-480px max-w-95vw"
      :mask-closable="!statusSaving"
      :close-on-esc="!statusSaving"
      :closable="!statusSaving"
      @update:show="handleStatusVisible"
    >
      <p class="break-all leading-7">
        确定{{ statusCourse.status === 1 ? '下架' : '上架' }}课程「{{ statusCourse.courseName }}」吗？
      </p>
      <p class="mt-8px text-14px" style="color: var(--eams-muted)">
        {{ statusCourse.status === 1 ? '下架后可再次上架。' : '确认后课程状态将变为上架。' }}
      </p>
      <template #footer>
        <NSpace justify="end">
          <NButton :disabled="statusSaving" @click="closeStatus">取消</NButton>
          <NButton
            :type="statusCourse.status === 1 ? 'warning' : 'primary'"
            :loading="statusSaving"
            @click="changeStatus"
          >
            {{ statusCourse.status === 1 ? '确认下架' : '确认上架' }}
          </NButton>
        </NSpace>
      </template>
    </NModal>
    <NModal
      v-if="deleteTarget"
      :show="true"
      preset="card"
      title="删除课程"
      class="w-480px max-w-95vw"
      :mask-closable="!deleting"
      :close-on-esc="!deleting"
      :closable="!deleting"
      @update:show="handleDeleteVisible"
    >
      <p class="break-all leading-7">确定删除课程「{{ deleteTarget.courseName }}」吗？</p>
      <p class="mt-8px text-14px" style="color: var(--eams-muted)">删除后无法恢复，请确认课程资料已不再需要。</p>
      <template #footer>
        <NSpace justify="end">
          <NButton :disabled="deleting" @click="closeDelete">取消</NButton>
          <NButton type="error" :loading="deleting" @click="removeCourse">确认删除</NButton>
        </NSpace>
      </template>
    </NModal>
  </div>
</template>
