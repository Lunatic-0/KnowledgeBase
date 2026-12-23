import request from '@/utils/request';
import { AxiosPromise } from 'axios';

export interface MaterialQuery {
  pageNum?: number;
  pageSize?: number;
  userId?: string;
  isLiked?: number;
  tagType?: string;
}

export interface MaterialUpdateBody {
  fileId?: number;
  originalName?: string;
  tagType?: string;
  isLiked?: number;
  link?: string | null;
  summary?: string | null;
  userId?: string;
}

const getCurrentUserId = () => {
  const userInfo = localStorage.getItem('userInfo');
  if (userInfo) {
    const parsed = JSON.parse(userInfo);
    return parsed.userId || parsed.username || '';
  }
  return '';
};

// 获取分页列表
export function getMaterials(params: MaterialQuery): AxiosPromise<any> {
  // 动态拼接，空值不传
  const qp: any = {};
  if (params.pageNum) qp.pageNum = params.pageNum;
  if (params.pageSize) qp.pageSize = params.pageSize;
  qp.userId = params.userId || getCurrentUserId();
  if (params.isLiked !== undefined && params.isLiked !== '') qp.isLiked = params.isLiked;
  if (params.tagType) qp.tagType = params.tagType;
  return request({
    url: '/materials',
    method: 'get',
    params: qp,
    silent: true,
  });
}

// 上传文件
export function uploadMaterial(formData: FormData, onUploadProgress?: (e: ProgressEvent) => void) {
  const userId = getCurrentUserId();
  formData.append('userId', userId);
  return request({
    url: '/materials/upload',
    method: 'post',
    data: formData,
    headers: { 'Content-Type': 'multipart/form-data' },
    onUploadProgress,
  });
}

// 获取详情
export function getMaterialById(id: number | string): AxiosPromise<any> {
  return request({
    url: `/materials/${id}`,
    method: 'get',
  });
}

// 编辑资料（幂等：按需传字段）
export function updateMaterial(id: number | string, data: MaterialUpdateBody): AxiosPromise<any> {
  const updateData = { ...data };
  if (!updateData.userId) {
    updateData.userId = getCurrentUserId();
  }
  return request({
    url: `/materials/${id}`,
    method: 'put',
    data: updateData,
  });
}

// 软删除
export function deleteMaterial(id: number | string, operator?: string): AxiosPromise<any> {
  // operator=admin 按后端规范
  return request({
    url: `/materials/${id}`,
    method: 'delete',
    params: { operator: operator || 'admin' },
  });
}

export default {
  getMaterials,
  uploadMaterial,
  getMaterialById,
  updateMaterial,
  deleteMaterial,
};