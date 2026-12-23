import {test} from 'node:test';
import assert from 'node:assert/strict';
import {cents, brl} from '../src/money.ts';
test('converts Brazilian decimal without floating point loss', () => {
  assert.equal(cents('12,90'),1290);
  assert.equal(cents('0.01'),1);
  assert.throws(()=>cents('2,999'));
  assert.throws(()=>cents('-1'));
  assert.match(brl(1290), /12,90/);
});
