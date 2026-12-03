import { courseRequest } from '../request';
import type {
  Course,
  CourseAddDTO,
  CoursePackage,
  CourseQuery,
  CourseUpdateDTO,
  PackageAddDTO,
  PackageQuery,
  PackageUpdateDTO,
  PageResult
} from './types';

export function fetchCourseList() {
  return courseRequest<Course[]>({ url: '/course/list' });
}

export function fetchCoursePage(params: CourseQuery) {
  return courseRequest<PageResult<Course>>({ url: '/course/page', params });
}

export function fetchCourseDetail(id: number) {
  return courseRequest<Course>({ url: `/course/${id}` });
}

export function fetchAddCourse(data: CourseAddDTO) {
  return courseRequest<number>({ url: '/course', method: 'post', data });
}

export function fetchUpdateCourse(data: CourseUpdateDTO) {
  return courseRequest<void>({ url: '/course', method: 'put', data });
}

export function fetchPublishCourse(id: number) {
  return courseRequest<void>({ url: `/course/${id}/publish`, method: 'put' });
}

export function fetchOffShelfCourse(id: number) {
  return courseRequest<void>({ url: `/course/${id}/offShelf`, method: 'put' });
}

export function fetchDeleteCourse(id: number) {
  return courseRequest<void>({ url: `/course/${id}`, method: 'delete' });
}

export function fetchAddPackage(data: PackageAddDTO) {
  return courseRequest<number>({ url: '/package', method: 'post', data });
}

export function fetchPackagePage(params: PackageQuery) {
  return courseRequest<PageResult<CoursePackage>>({ url: '/package/page', params });
}

export function fetchPackageDetail(id: number) {
  return courseRequest<CoursePackage>({ url: `/package/${id}` });
}

export function fetchUpdatePackage(data: PackageUpdateDTO) {
  return courseRequest<void>({ url: '/package', method: 'put', data });
}

export function fetchPublishPackage(id: number) {
  return courseRequest<void>({ url: `/package/${id}/publish`, method: 'put' });
}

export function fetchOffShelfPackage(id: number) {
  return courseRequest<void>({ url: `/package/${id}/offShelf`, method: 'put' });
}

export function fetchDeletePackage(id: number) {
  return courseRequest<void>({ url: `/package/${id}`, method: 'delete' });
}
