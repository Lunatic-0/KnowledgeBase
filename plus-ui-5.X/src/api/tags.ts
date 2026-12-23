import request from '@/utils/request';
import { AxiosPromise } from 'axios';

export interface Tag {
  id?: number;
  tagName?: string;
  tagType?: string;
  color?: string;
  createTime?: string;
}

export interface CreateTagRequest {
  tagName: string;
  tagType?: string;
  color?: string;
}

export function getTagList(): AxiosPromise<any> {
  return request({
    url: '/api/tag/list',
    method: 'get',
  });
}

export function createTag(data: CreateTagRequest): AxiosPromise<any> {
  return request({
    url: '/api/tag/create',
    method: 'post',
    data,
  });
}

export function deleteTag(tagId: number | string): AxiosPromise<any> {
  return request({
    url: `/api/tag/delete/${tagId}`,
    method: 'delete',
  });
}

export default {
  getTagList,
  createTag,
  deleteTag,
};