<script setup lang="ts">
import { computed, h, onMounted, reactive, ref, shallowRef } from 'vue';
import { NButton, NSpace, NTag, NTooltip } from 'naive-ui';
import type { DataTableColumns } from 'naive-ui';
import { displayText, formatDateTime, packageStatusText } from '@/utils/eams';
import { fetchPackageDetail, fetchPackagePage } from '@/service/api';
import type { CoursePackage } from '@/service/api';
import { useAppStore } from '@/store/modules/app';
import PackageAction from './modules/package-action.vue';
import PackageDetail from './modules/package-detail.vue';
import PackageEditor from './modules/package-editor.vue';

defineOptions({ name: 'CoursePackage' });

const appStore = useAppStore();
const packages = shallowRef<CoursePackage[]>([]);
const loading = ref(false);
const loadError = ref('');
const filters = reactive({ keyword: '', status: null as number | null });
// 翻页和操作后的刷新沿用已提交的条件，输入框中的待查询文字不会提前生效。
const queryFilters = reactive({ keyword: '', status: null as number | null });
const editorOpen = ref(false);
const editingPackage = shallowRef<CoursePackage | null>(null);
const detailPackage = shallowRef<CoursePackage | null>(null);
const opening = shallowRef<{ id: number; mode: 'detail' | 'edit' } | null>(null);
const actionTarget = shallowRef<{ packageData: CoursePackage; action: 'publish' | 'offShelf' | 'delete' } | null>(null);
const actionBlocked = computed(
  () =>
    loading.value ||
    opening.value !== null ||
    editorOpen.value ||
    detailPackage.value !== null ||
    actionTarget.value !== null
);
const pagination = reactive({
  page: 1,
  pageSize: 10,
  itemCount: 0,
  showSizePicker: true,
  pageSizes: [5, 10, 20, 50, 100]
});
const statusOptions = [
  { label: '草稿', value: 0 },
  { label: '上架', value: 1 },
  { label: '下架', value: 2 }
];
let requestVersion = 0;

const columns = computed<DataTableColumns<CoursePackage>>(() => [
  {
    title: '序号',
    key: 'rowNumber',
    width: 80,
    render: (_row, index) => (pagination.page - 1) * pagination.pageSize + index + 1
  },
  { title: '套餐名称', key: 'packageName', width: 220, ellipsis: { tooltip: true } },
  {
    title: '价格（元）',
    key: 'price',
    width: 130,
    render: row => h('span', { class: 'tabular-nums' }, `¥ ${row.price.toFixed(2)}`)
  },
  {
    title: '套餐简介',
    key: 'description',
    minWidth: 200,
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
        { default: () => packageStatusText(row.status) }
      )
  },
  { title: '创建时间', key: 'createTime', width: 180, render: row => formatDateTime(row.createTime) },
  { title: '更新时间', key: 'updateTime', width: 180, render: row => formatDateTime(row.updateTime) },
  {
    title: '操作',
    key: 'actions',
    width: 280,
    // 窄屏下允许操作列随表格滚动，避免遮住套餐名称等内容。
    fixed: appStore.isMobile ? undefined : 'right',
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
                disabled: actionBlocked.value,
                loading: opening.value?.id === row.id && opening.value.mode === 'detail',
                onClick: () => openPackage(row.id, 'detail')
              },
              { default: () => '详情' }
            ),
            h(
              NButton,
              {
                size: 'small',
                quaternary: true,
                type: 'primary',
                disabled: actionBlocked.value,
                loading: opening.value?.id === row.id && opening.value.mode === 'edit',
                onClick: () => openPackage(row.id, 'edit')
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
                      disabled: actionBlocked.value,
                      onClick: () => confirmAction(row, 'status')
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
                        disabled: actionBlocked.value || ![0, 2].includes(row.status),
                        onClick: () => confirmAction(row, 'delete')
                      },
                      { default: () => '删除' }
                    )
                  ]),
                default: () => {
                  if (row.status === 1) return '请先下架套餐，再进行删除';
                  return [0, 2].includes(row.status) ? '删除套餐后无法恢复' : '当前套餐状态不允许删除';
                }
              }
            )
          ]
        }
      )
  }
]);

function rowKey(row: CoursePackage) {
  return row.id;
}

async function loadPackages() {
  const version = ++requestVersion;
  loading.value = true;
  try {
    const result = await fetchPackagePage({
      pageNum: pagination.page,
      pageSize: pagination.pageSize,
      keyword: queryFilters.keyword || undefined,
      status: queryFilters.status ?? undefined
    });
    // 较早请求的结果不能覆盖最新查询或保存后的刷新结果。
    if (version !== requestVersion) return;
    if (result.error !== null) {
      loadError.value = result.error;
      packages.value = [];
      pagination.itemCount = 0;
      return;
    }
    loadError.value = '';
    pagination.itemCount = result.data.total;
    const lastPage = Math.max(1, Math.ceil(result.data.total / pagination.pageSize));
    if (pagination.page > lastPage) {
      pagination.page = lastPage;
      await loadPackages();
      return;
    }
    packages.value = result.data.list;
  } finally {
    if (version === requestVersion) loading.value = false;
  }
}

function search() {
  Object.assign(queryFilters, { keyword: filters.keyword.trim(), status: filters.status });
  pagination.page = 1;
  void loadPackages();
}

function resetFilters() {
  Object.assign(filters, { keyword: '', status: null });
  search();
}

function changePage(page: number) {
  pagination.page = page;
  void loadPackages();
}

function changePageSize(size: number) {
  pagination.pageSize = size;
  pagination.page = 1;
  void loadPackages();
}

function openAdd() {
  if (actionBlocked.value) return;
  editingPackage.value = null;
  editorOpen.value = true;
}

function closeEditor() {
  editorOpen.value = false;
}

function closeDetail() {
  detailPackage.value = null;
}

async function openPackage(id: number, mode: 'detail' | 'edit') {
  if (actionBlocked.value) return;
  opening.value = { id, mode };
  try {
    // 详情和编辑都重新按ID查询，不直接使用可能过期的列表数据。
    const result = await fetchPackageDetail(id);
    if (result.error !== null) {
      await loadPackages();
      return;
    }
    if (mode === 'edit') {
      editingPackage.value = result.data;
      editorOpen.value = true;
    } else {
      detailPackage.value = result.data;
    }
  } finally {
    opening.value = null;
  }
}

async function handleSaved() {
  closeEditor();
  if (!editingPackage.value) {
    // 新增后清除筛选并回到第一页，让新建的草稿立即可见。
    Object.assign(filters, { keyword: '', status: null });
    Object.assign(queryFilters, { keyword: '', status: null });
    pagination.page = 1;
  }
  await loadPackages();
}

function confirmAction(packageData: CoursePackage, mode: 'status' | 'delete') {
  if (actionBlocked.value || ![0, 1, 2].includes(packageData.status)) return;
  if (mode === 'delete' && ![0, 2].includes(packageData.status)) return;
  actionTarget.value = {
    packageData,
    action: mode === 'delete' ? 'delete' : packageData.status === 1 ? 'offShelf' : 'publish'
  };
}

function closeAction() {
  actionTarget.value = null;
}

async function handleActionFinished() {
  closeAction();
  // 沿用已查询的筛选条件；删空末页时由列表加载逻辑回到有效页码。
  await loadPackages();
}

onMounted(loadPackages);
</script>

<template>
  <div class="flex-col-stretch gap-16px">
    <NCard title="课程套餐" :bordered="false" class="card-wrapper">
      <template #header-extra>
        <NSpace>
          <NButton :loading="loading" @click="loadPackages">刷新</NButton>
          <NButton type="primary" :disabled="actionBlocked" @click="openAdd">新增套餐</NButton>
        </NSpace>
      </template>
      <div class="mb-16px flex flex-wrap items-center gap-12px">
        <NInput
          v-model:value="filters.keyword"
          placeholder="搜索套餐名称"
          aria-label="套餐名称关键词"
          :maxlength="100"
          clearable
          class="w-260px max-w-full"
          @keyup.enter="search"
        />
        <NSelect
          v-model:value="filters.status"
          :options="statusOptions"
          placeholder="全部状态"
          aria-label="套餐状态筛选"
          clearable
          class="w-140px"
        />
        <NButton type="primary" :loading="loading" @click="search">查询</NButton>
        <NButton :disabled="loading" @click="resetFilters">重置</NButton>
      </div>
      <p v-if="!loadError" class="mb-16px text-14px" style="color: var(--eams-muted)">
        符合条件共 {{ pagination.itemCount }} 个套餐，新建套餐默认保存为草稿。
      </p>
      <NAlert v-if="loadError" type="error" :show-icon="false" class="mb-16px">{{ loadError }}</NAlert>
      <NDataTable
        remote
        :columns="columns"
        :data="packages"
        :loading="loading"
        :row-key="rowKey"
        :pagination="pagination"
        :scroll-x="1370"
        @update:page="changePage"
        @update:page-size="changePageSize"
      />
    </NCard>
    <PackageEditor
      v-if="editorOpen"
      :key="editingPackage?.id ?? 'new'"
      :package-data="editingPackage"
      @close="closeEditor"
      @saved="handleSaved"
    />
    <PackageDetail v-if="detailPackage" :package-data="detailPackage" @close="closeDetail" />
    <PackageAction
      v-if="actionTarget"
      :package-data="actionTarget.packageData"
      :action="actionTarget.action"
      @close="closeAction"
      @finished="handleActionFinished"
    />
  </div>
</template>
