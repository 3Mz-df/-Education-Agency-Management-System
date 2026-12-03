import { createServer } from 'node:http';
import type { Server } from 'node:http';
import type { AddressInfo } from 'node:net';
import { afterAll, beforeAll, describe, expect, it, vi } from 'vite-plus/test';
import * as packageApi from './course';

let server: Server;
let baseURL = '';
const packageRecord = {
  id: 81,
  packageName: 'Java入门套餐',
  description: null,
  price: 199.99,
  status: 0,
  createTime: '2026-12-01T10:00:00',
  updateTime: '2026-12-01T10:00:00'
};

// 仅替换请求的服务地址，保留真实HTTP传输和业务响应处理。
vi.mock('../request', async () => {
  const { createEamsClient } = await import('../request/eams');
  return {
    courseRequest: (config: Parameters<ReturnType<typeof createEamsClient>>[0]) => createEamsClient({ baseURL })(config)
  };
});

beforeAll(async () => {
  server = createServer(async (req, res) => {
    res.setHeader('Content-Type', 'application/json');
    const url = new URL(req.url ?? '/', 'http://127.0.0.1');
    if (req.method === 'GET' && url.pathname === '/package/page') {
      const params = url.searchParams;
      const filtered =
        params.get('pageNum') === '2' &&
        params.get('pageSize') === '5' &&
        params.get('keyword') === 'Java入门' &&
        params.get('status') === '0';
      const unfiltered =
        params.get('pageNum') === '1' &&
        params.get('pageSize') === '10' &&
        !params.has('keyword') &&
        !params.has('status');
      res.end(
        JSON.stringify({
          code: filtered || unfiltered ? 200 : 400,
          message: '分页参数不匹配',
          data: filtered
            ? { pageNum: 2, pageSize: 5, total: 6, pages: 2, list: [packageRecord] }
            : { pageNum: 1, pageSize: 10, total: 1, pages: 1, list: [packageRecord] }
        })
      );
      return;
    }
    if (req.method === 'GET' && url.pathname === '/package/81') {
      res.end(JSON.stringify({ code: 200, message: '操作成功', data: packageRecord }));
      return;
    }
    if (req.method === 'PUT' && url.pathname === '/package') {
      const chunks: Buffer[] = [];
      for await (const chunk of req) chunks.push(Buffer.from(chunk));
      const data = JSON.parse(Buffer.concat(chunks).toString()) as Record<string, unknown>;
      if (data.id === 999) {
        res.end(JSON.stringify({ code: 404, message: '套餐不存在', data: null }));
        return;
      }
      const valid =
        data.id === 81 &&
        data.packageName === 'Java进阶套餐' &&
        data.description === '' &&
        (data.price === 0 || data.price === 299.99);
      res.end(JSON.stringify({ code: valid ? 200 : 400, message: '修改参数不匹配', data: null }));
      return;
    }
    if (
      (req.method === 'PUT' && ['/package/81/publish', '/package/82/offShelf'].includes(url.pathname)) ||
      (req.method === 'DELETE' && url.pathname === '/package/83')
    ) {
      res.end(JSON.stringify({ code: 200, message: '操作成功', data: null }));
      return;
    }
    const actionErrors: Record<string, string> = {
      'PUT /package/82/publish': '套餐已上架，请勿重复操作',
      'PUT /package/81/offShelf': '当前套餐状态不允许下架',
      'DELETE /package/82': '已上架的套餐要求先下架'
    };
    const actionError = actionErrors[`${req.method} ${url.pathname}`];
    if (actionError) {
      res.end(JSON.stringify({ code: 600, message: actionError, data: null }));
      return;
    }
    res.end(JSON.stringify({ code: 404, message: '套餐不存在', data: null }));
  });
  await new Promise<void>(resolve => server.listen(0, '127.0.0.1', resolve));
  baseURL = `http://127.0.0.1:${(server.address() as AddressInfo).port}`;
});

afterAll(async () => {
  await new Promise<void>((resolve, reject) => server.close(error => (error ? reject(error) : resolve())));
});

describe('套餐查询、修改与状态操作接口协议', () => {
  it('分页发送页码、每页条数、中文关键词和草稿状态0', async () => {
    expect(await packageApi.fetchPackagePage({ pageNum: 2, pageSize: 5, keyword: 'Java入门', status: 0 })).toEqual({
      data: { pageNum: 2, pageSize: 5, total: 6, pages: 2, list: [packageRecord] },
      error: null
    });
  });

  it('全部状态查询不发送未定义的筛选参数', async () => {
    expect(
      await packageApi.fetchPackagePage({ pageNum: 1, pageSize: 10, keyword: undefined, status: undefined })
    ).toEqual({
      data: { pageNum: 1, pageSize: 10, total: 1, pages: 1, list: [packageRecord] },
      error: null
    });
  });

  it('按真实套餐ID获取完整详情，保留空简介', async () => {
    expect(await packageApi.fetchPackageDetail(81)).toEqual({ data: packageRecord, error: null });
  });

  it('详情不存在时返回业务错误', async () => {
    expect(await packageApi.fetchPackageDetail(999)).toEqual({ data: null, error: '套餐不存在' });
  });

  it.each([0, 299.99])('修改通过PUT提交真实ID、空简介和数值价格%s', async price => {
    expect(
      await packageApi.fetchUpdatePackage({ id: 81, packageName: 'Java进阶套餐', description: '', price })
    ).toEqual({
      data: null,
      error: null
    });
  });

  it('保存已不存在的套餐不能显示成功', async () => {
    expect(
      await packageApi.fetchUpdatePackage({ id: 999, packageName: 'Java进阶套餐', description: '', price: 0 })
    ).toEqual({
      data: null,
      error: '套餐不存在'
    });
  });

  it('上架通过PUT请求发送真实套餐ID，接受空业务数据', async () => {
    expect(await packageApi.fetchPublishPackage(81)).toEqual({ data: null, error: null });
  });

  it('下架匹配后端offShelf路径，使用PUT请求', async () => {
    expect(await packageApi.fetchOffShelfPackage(82)).toEqual({ data: null, error: null });
  });

  it('删除通过DELETE请求发送真实套餐ID', async () => {
    expect(await packageApi.fetchDeletePackage(83)).toEqual({ data: null, error: null });
  });

  it('重复上架保留后端错误，不能显示为成功', async () => {
    expect(await packageApi.fetchPublishPackage(82)).toEqual({ data: null, error: '套餐已上架，请勿重复操作' });
  });

  it('草稿下架保留后端状态限制', async () => {
    expect(await packageApi.fetchOffShelfPackage(81)).toEqual({ data: null, error: '当前套餐状态不允许下架' });
  });

  it('上架套餐删除失败时保留后端提示', async () => {
    expect(await packageApi.fetchDeletePackage(82)).toEqual({ data: null, error: '已上架的套餐要求先下架' });
  });

  it.each([
    { action: '上架', request: packageApi.fetchPublishPackage },
    { action: '下架', request: packageApi.fetchOffShelfPackage },
    { action: '删除', request: packageApi.fetchDeletePackage }
  ])('$action已不存在的套餐时返回业务错误', async ({ request }) => {
    expect(await request(999)).toEqual({ data: null, error: '套餐不存在' });
  });
});
