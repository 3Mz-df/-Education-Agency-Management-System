import { describe, expect, it } from 'vite-plus/test';
import * as eams from './eams';

describe('套餐价格输入校验', () => {
  it.each([
    ['', false],
    ['   ', false],
    ['0', true],
    ['0.00', true],
    ['199.90', true],
    [' 199.90 ', true],
    ['99999999.99', true],
    ['100000000', false],
    ['199.999', false],
    ['-0.01', false],
    ['1e2', false],
    ['abc', false],
    ['NaN', false],
    ['Infinity', false]
  ] as const)('价格输入 %j 的合法性应为 %s', (value, valid) => {
    expect(eams.getPackagePriceError(value) === null).toBe(valid);
  });
});
