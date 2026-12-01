import { createServer } from 'node:http';
import type { Server } from 'node:http';
import type { AddressInfo } from 'node:net';
import { afterAll, beforeAll, describe, expect, it, vi } from 'vite-plus/test';
import * as courseApi from './course';

let server: Server;
let baseURL = '';

// 仅替换服务地址，保留真实的请求封装和 HTTP 传输。
vi.mock('../request', async () => {
  const { createEamsClient } = await import('../request/eams');
  return {
    courseRequest: (config: Parameters<ReturnType<typeof createEamsClient>>[0]) => createEamsClient({ baseURL })(config)
  };
});

beforeAll(async () => {
  server = createServer(async (req, res) => {
    res.setHeader('Content-Type', 'application/json');
    if (req.method === 'DELETE') {
      const code = req.url === '/course/8' ? 200 : req.url === '/course/9' ? 600 : 404;
      const message = code === 200 ? '操作成功' : code === 600 ? '请先下架课程再进行删除操作' : '课程不存在';
      res.end(JSON.stringify({ code, message, data: null }));
      return;
    }
    if (req.method === 'POST' && req.url === '/package') {
      const chunks: Buffer[] = [];
      for await (const chunk of req) chunks.push(Buffer.from(chunk));
      const data = JSON.parse(Buffer.concat(chunks).toString()) as Record<string, unknown>;
      const valid =
        data.packageName === 'Java入门套餐' && data.description === '' && (data.price === 199.99 || data.price === 0);
      res.end(
        JSON.stringify({
          code: valid ? 200 : 400,
          message: valid ? '操作成功' : '套餐参数不匹配',
          data: valid ? 81 : null
        })
      );
      return;
    }
    if (req.method !== 'PUT') {
      res.end(JSON.stringify({ code: 400, message: '必须使用 PUT 请求', data: null }));
      return;
    }
    if (req.url === '/course') {
      const chunks: Buffer[] = [];
      for await (const chunk of req) chunks.push(Buffer.from(chunk));
      const data = JSON.parse(Buffer.concat(chunks).toString()) as Record<string, unknown>;
      // 空字符串必须实际发送到后端，才能清空课程简介。
      const valid = data.id === 8 && data.courseName === 'Java基础' && data.description === '';
      res.end(JSON.stringify({ code: valid ? 200 : 400, message: valid ? '操作成功' : '修改参数不匹配', data: null }));
      return;
    }
    if (req.url === '/course/8/publish' || req.url === '/course/8/offShelf') {
      res.end(JSON.stringify({ code: 200, message: '操作成功', data: null }));
      return;
    }
    if (req.url === '/course/9/publish') {
      res.end(JSON.stringify({ code: 600, message: '课程已上架，请勿重复操作', data: null }));
      return;
    }
    res.end(JSON.stringify({ code: 404, message: '课程不存在', data: null }));
  });
  await new Promise<void>(resolve => server.listen(0, '127.0.0.1', resolve));
  baseURL = `http://127.0.0.1:${(server.address() as AddressInfo).port}`;
});

afterAll(async () => {
  await new Promise<void>((resolve, reject) => server.close(error => (error ? reject(error) : resolve())));
});

describe('课程与套餐接口协议', () => {
  it('修改携带课程 ID，并保留用于清空简介的空字符串', async () => {
    expect(await courseApi.fetchUpdateCourse({ id: 8, courseName: 'Java基础', description: '' })).toEqual({
      data: null,
      error: null
    });
  });

  it('上架使用课程 ID 对应的 PUT 地址，接受空业务数据', async () => {
    expect(await courseApi.fetchPublishCourse(8)).toEqual({ data: null, error: null });
  });

  it('下架匹配后端 offShelf 地址的大小写', async () => {
    expect(await courseApi.fetchOffShelfCourse(8)).toEqual({ data: null, error: null });
  });

  it('重复上架的业务错误不会被当作成功', async () => {
    expect(await courseApi.fetchPublishCourse(9)).toEqual({ data: null, error: '课程已上架，请勿重复操作' });
  });

  it('不存在的课程保留后端错误提示', async () => {
    expect(await courseApi.fetchOffShelfCourse(999)).toEqual({ data: null, error: '课程不存在' });
  });

  it('按真实课程 ID 发送 DELETE，接受删除成功的空数据', async () => {
    expect(await courseApi.fetchDeleteCourse(8)).toEqual({ data: null, error: null });
  });

  it('删除时保留后端的上架状态限制', async () => {
    expect(await courseApi.fetchDeleteCourse(9)).toEqual({ data: null, error: '请先下架课程再进行删除操作' });
  });

  it('删除不存在的课程不能显示成功', async () => {
    expect(await courseApi.fetchDeleteCourse(999)).toEqual({ data: null, error: '课程不存在' });
  });

  it.each([199.99, 0])('新增套餐通过 POST 提交数值价格 %s 和可选简介，并返回新 ID', async price => {
    expect(await courseApi.fetchAddPackage({ packageName: 'Java入门套餐', description: '', price })).toEqual({
      data: 81,
      error: null
    });
  });
});
