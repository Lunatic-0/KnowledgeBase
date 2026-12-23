<template>
  <div class="p-2 materials-page">
    <el-card shadow="hover" class="mb-[10px]">
      <div class="flex items-center justify-between gap-3 flex-wrap">
        <div class="flex items-center gap-3 flex-wrap">
          <el-select v-model="queryParams.tagType" placeholder="资料分类" clearable style="width: 160px">
            <el-option label="全部" value="全部" />
            <el-option label="笔记" value="笔记" />
            <el-option label="课件" value="课件" />
            <el-option label="真题" value="真题" />
          </el-select>

          <el-select v-model="queryParams.isLiked" placeholder="收藏状态" clearable style="width: 160px">
            <el-option label="已收藏" :value="1" />
            <el-option label="未收藏" :value="0" />
          </el-select>

          <el-button type="primary" icon="Search" @click="handleQuery">查询</el-button>
          <el-button icon="Refresh" @click="resetQuery">重置</el-button>
        </div>

        <el-button type="primary" icon="Upload" @click="openUploadDialog">资料上传</el-button>
      </div>
    </el-card>

    <el-card shadow="hover">
      <el-table v-loading="loading" border :data="materialList" style="width: 100%" empty-text="暂无资料数据">
        <el-table-column label="资料名称" prop="originalName" min-width="220" show-overflow-tooltip />
        <el-table-column label="分类" prop="tagType" min-width="120" />
        <el-table-column label="收藏状态" min-width="120">
          <template #default="scope">
            <el-tag :type="scope.row.isLiked === 1 ? 'warning' : 'info'">{{ scope.row.isLiked === 1 ? '已收藏' : '未收藏' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="上传时间" prop="createTime" min-width="170" />
        <el-table-column label="摘要" prop="summary" min-width="220" show-overflow-tooltip />
        <el-table-column label="详情" width="80" align="center">
          <template #default="scope">
            <el-button link type="primary" @click="openDetailDialog(scope.row)">详情</el-button>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="scope">
            <el-button link type="primary" @click="openEditDialog(scope.row)">编辑</el-button>
            <el-button link type="primary" @click="handleOpenPath(scope.row)">打开路径</el-button>
            <el-button link type="danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <pagination
        v-show="total > 0"
        v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize"
        :total="total"
        @pagination="getList"
      />
    </el-card>

    <el-dialog v-model="uploadDialog.visible" title="资料上传" width="520px" append-to-body>
      <el-form :model="uploadDialog.form" label-width="90px">
        <el-form-item label="分类">
          <el-select v-model="uploadDialog.form.tagType" placeholder="请选择分类">
            <el-option label="全部" value="全部" />
            <el-option label="笔记" value="笔记" />
            <el-option label="课件" value="课件" />
            <el-option label="真题" value="真题" />
          </el-select>
        </el-form-item>
        <el-form-item label="文件">
          <el-upload
            ref="uploadRef"
            :auto-upload="false"
            :show-file-list="true"
            :on-change="handleFileChange"
            :on-remove="handleFileRemove"
            :limit="1"
            :file-list="uploadDialog.fileList"
          >
            <el-button type="primary" plain>选择文件</el-button>
            <template #tip>
              <div class="el-upload__tip">仅支持单文件上传</div>
            </template>
          </el-upload>
        </el-form-item>
        <el-form-item label="上传进度">
          <el-progress v-if="uploadDialog.uploading" :percentage="uploadDialog.progress" />
          <span v-else>-</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="uploadDialog.visible = false">取消</el-button>
        <el-button type="primary" :loading="uploadDialog.uploading" @click="submitUpload">上传</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="editDialog.visible" title="编辑资料" width="560px" append-to-body>
      <el-form :model="editDialog.form" label-width="100px">
        <el-form-item label="资料名称">
          <el-input v-model="editDialog.form.originalName" placeholder="请输入资料名称" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="editDialog.form.tagType" placeholder="请选择分类">
            <el-option label="全部" value="全部" />
            <el-option label="笔记" value="笔记" />
            <el-option label="课件" value="课件" />
            <el-option label="真题" value="真题" />
          </el-select>
        </el-form-item>
        <el-form-item label="收藏状态">
          <el-select v-model="editDialog.form.isLiked" placeholder="请选择收藏状态">
            <el-option label="已收藏" :value="1" />
            <el-option label="未收藏" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="资料链接">
          <el-input v-model="editDialog.form.link" placeholder="可选，http(s)链接" />
        </el-form-item>
        <el-form-item label="摘要">
          <el-input v-model="editDialog.form.summary" type="textarea" :rows="4" placeholder="请输入摘要" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialog.visible = false">取消</el-button>
        <el-button type="primary" :loading="editDialog.submitting" @click="submitEdit">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailDialog.visible" title="资料详情" width="620px" append-to-body>
      <el-descriptions :column="1" border>
        <el-descriptions-item label="资料名称">{{ detailDialog.data.originalName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="分类">{{ detailDialog.data.tagType || '-' }}</el-descriptions-item>
        <el-descriptions-item label="收藏状态">{{ detailDialog.data.isLiked === 1 ? '已收藏' : '未收藏' }}</el-descriptions-item>
        <el-descriptions-item label="上传时间">{{ detailDialog.data.createTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="存储路径">{{ detailDialog.data.filePath || detailDialog.data.storageName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="资料链接">{{ detailDialog.data.link || '-' }}</el-descriptions-item>
        <el-descriptions-item label="摘要">{{ detailDialog.data.summary || '-' }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailDialog.visible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="MaterialsManager" lang="ts">
import { useUserStore } from '@/store/modules/user';
import { deleteMaterial, getMaterialById, getMaterials, updateMaterial, uploadMaterial } from '@/api/materials';
import { to } from 'await-to-js';
import type { UploadInstance, UploadProps, UploadUserFile } from 'element-plus';

interface MaterialItem {
  fileId?: number;
  id?: number;
  userId?: string;
  originalName?: string;
  storageName?: string;
  filePath?: string;
  tagType?: string;
  isLiked?: number;
  link?: string;
  summary?: string;
  createTime?: string;
}

interface MaterialQuery {
  pageNum: number;
  pageSize: number;
  userId: string;
  isLiked?: number;
  tagType?: string;
}

const userStore = useUserStore();
const uploadRef = ref<UploadInstance>();

const loading = ref(false);
const total = ref(0);
const materialList = ref<MaterialItem[]>([]);

const queryParams = reactive<MaterialQuery>({
  pageNum: 1,
  pageSize: 10,
  userId: '',
  isLiked: undefined,
  tagType: undefined
});

const uploadDialog = reactive({
  visible: false,
  uploading: false,
  progress: 0,
  form: {
    tagType: '全部'
  },
  fileList: [] as UploadUserFile[],
  fileRaw: undefined as File | undefined
});

const editDialog = reactive({
  visible: false,
  submitting: false,
  form: {
    fileId: undefined as number | undefined,
    originalName: '',
    tagType: '全部',
    isLiked: 0,
    link: '',
    summary: ''
  }
});

const detailDialog = reactive({
  visible: false,
  data: {} as MaterialItem
});

const normalizeUserId = () => {
  const uid = userStore.userId;
  if (uid !== undefined && uid !== null && String(uid) !== '') {
    queryParams.userId = String(uid);
  }
};

const buildQueryParams = () => {
  const params: Record<string, any> = {
    pageNum: queryParams.pageNum,
    pageSize: queryParams.pageSize,
    userId: queryParams.userId
  };
  if (queryParams.isLiked !== undefined && queryParams.isLiked !== null) {
    params.isLiked = queryParams.isLiked;
  }
  if (queryParams.tagType && queryParams.tagType !== '全部') {
    params.tagType = queryParams.tagType;
  }
  return params;
};

const getList = async () => {
  normalizeUserId();
  if (!queryParams.userId) {
    materialList.value = [];
    total.value = 0;
    return;
  }
  loading.value = true;
  const [err, res] = await to(getMaterials(buildQueryParams()));
  loading.value = false;
  if (err || !res) {
    materialList.value = [];
    total.value = 0;
    return;
  }
  const data = (res as any).data ?? res;
  materialList.value = data.records ?? data.rows ?? data.list ?? [];
  total.value = data.total ?? materialList.value.length;
};

const handleQuery = () => {
  queryParams.pageNum = 1;
  getList();
};

const resetQuery = () => {
  queryParams.pageNum = 1;
  queryParams.pageSize = 10;
  queryParams.isLiked = undefined;
  queryParams.tagType = undefined;
  getList();
};

const openUploadDialog = () => {
  uploadDialog.visible = true;
  uploadDialog.progress = 0;
  uploadDialog.uploading = false;
  uploadDialog.form.tagType = '全部';
  uploadDialog.fileList = [];
  uploadDialog.fileRaw = undefined;
};

const handleFileChange: UploadProps['onChange'] = (uploadFile) => {
  uploadDialog.fileList = [uploadFile as UploadUserFile];
  uploadDialog.fileRaw = uploadFile.raw;
};

const handleFileRemove: UploadProps['onRemove'] = () => {
  uploadDialog.fileList = [];
  uploadDialog.fileRaw = undefined;
};

const submitUpload = async () => {
  normalizeUserId();
  if (!queryParams.userId) {
    ElMessage.warning('未获取到当前登录用户');
    return;
  }
  if (!uploadDialog.fileRaw) {
    ElMessage.warning('请先选择上传文件');
    return;
  }
  const formData = new FormData();
  formData.append('userId', queryParams.userId);
  formData.append('file', uploadDialog.fileRaw);
  if (uploadDialog.form.tagType) {
    formData.append('tagType', uploadDialog.form.tagType);
  }
  uploadDialog.uploading = true;
  uploadDialog.progress = 0;
  const [err] = await to(
    uploadMaterial(formData, (evt: ProgressEvent) => {
      if (!evt.total) return;
      uploadDialog.progress = Math.min(100, Math.round((evt.loaded / evt.total) * 100));
    })
  );
  uploadDialog.uploading = false;
  if (err) return;
  ElMessage.success('上传成功');
  uploadDialog.visible = false;
  uploadDialog.fileList = [];
  uploadDialog.fileRaw = undefined;
  await getList();
};

const openEditDialog = async (row: MaterialItem) => {
  const id = row.fileId ?? row.id;
  if (!id) return;
  const [err, res] = await to(getMaterialById(id));
  if (err || !res) return;
  const detail = (res as any).data ?? res;
  editDialog.form.fileId = detail.fileId ?? detail.id;
  editDialog.form.originalName = detail.originalName ?? '';
  editDialog.form.tagType = detail.tagType ?? '全部';
  editDialog.form.isLiked = Number(detail.isLiked ?? 0);
  editDialog.form.link = detail.link ?? '';
  editDialog.form.summary = detail.summary ?? '';
  editDialog.visible = true;
};

const openDetailDialog = async (row: MaterialItem) => {
  const id = row.fileId ?? row.id;
  if (!id) return;
  const [err, res] = await to(getMaterialById(id));
  if (err || !res) return;
  const detail = (res as any).data ?? res;
  detailDialog.data = detail;
  detailDialog.visible = true;
};

const submitEdit = async () => {
  const id = editDialog.form.fileId;
  if (!id) {
    ElMessage.warning('缺少资料ID');
    return;
  }
  editDialog.submitting = true;
  const payload = {
    fileId: editDialog.form.fileId,
    originalName: editDialog.form.originalName,
    tagType: editDialog.form.tagType,
    isLiked: editDialog.form.isLiked,
    link: editDialog.form.link || null,
    summary: editDialog.form.summary || null
  };
  const [err] = await to(updateMaterial(id, payload));
  editDialog.submitting = false;
  if (err) return;
  ElMessage.success('编辑成功');
  editDialog.visible = false;
  await getList();
};

const handleDelete = async (row: MaterialItem) => {
  const id = row.fileId ?? row.id;
  if (!id) return;
  const [confirmErr] = await to(ElMessageBox.confirm('确认删除当前资料吗？', '提示', { type: 'warning' }));
  if (confirmErr) return;
  const [err] = await to(deleteMaterial(id));
  if (err) return;
  ElMessage.success('删除成功');
  await getList();
};

const handleOpenPath = (row: MaterialItem) => {
  const target = row.link || row.filePath || row.storageName;
  if (!target) {
    ElMessage.warning('无可打开路径');
    return;
  }
  if (/^https?:\/\//i.test(target)) {
    window.open(target, '_blank');
    return;
  }
  window.open(`file:///${target.replace(/\\/g, '/')}`, '_blank');
};

onMounted(() => {
  getList();
});
</script>

<style scoped>
.path-text {
  color: var(--el-color-primary);
}
</style>