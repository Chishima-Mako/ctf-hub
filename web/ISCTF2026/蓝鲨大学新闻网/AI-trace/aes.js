/*!
 * 旧版移动端上传组件内置的 AES 实现（AES-128-ECB + PKCS7 填充）
 * 暴露两个入口（入参/出参均为 base64）：
 *   encryptBase64(text, keyBase64)              —— 加密路径等文本
 *   encryptBytesBase64(dataBase64, keyBase64)   —— 加密图片/稿件等字节流
 * ES5 语法（兼容老移动端内核）；查表由构建脚本生成，避免手抄出错。
 */
var AESECB = (function () {
  'use strict';

  function fromHex(h) {
    var a = [], i;
    for (i = 0; i < h.length; i += 2) { a.push(parseInt(h.substr(i, 2), 16)); }
    return a;
  }

  // AES S 盒 / 逆 S 盒
  var SBOX = fromHex('637c777bf26b6fc53001672bfed7ab76ca82c97dfa5947f0add4a2af9ca472c0b7fd9326363ff7cc34a5e5f171d8311504c723c31896059a071280e2eb27b27509832c1a1b6e5aa0523bd6b329e32f8453d100ed20fcb15b6acbbe394a4c58cfd0efaafb434d338545f9027f503c9fa851a3408f929d38f5bcb6da2110fff3d2cd0c13ec5f974417c4a77e3d645d197360814fdc222a908846eeb814de5e0bdbe0323a0a4906245cc2d3ac629195e479e7c8376d8dd54ea96c56f4ea657aae08ba78252e1ca6b4c6e8dd741f4bbd8b8a703eb5664803f60e613557b986c11d9ee1f8981169d98e949b1e87e9ce5528df8ca1890dbfe6426841992d0fb054bb16');
  var INV_SBOX = fromHex('52096ad53036a538bf40a39e81f3d7fb7ce339829b2fff87348e4344c4dee9cb547b9432a6c2233dee4c950b42fac34e082ea16628d924b2765ba2496d8bd12572f8f66486689816d4a45ccc5d65b6926c704850fdedb9da5e154657a78d9d8490d8ab008cbcd30af7e45805b8b34506d02c1e8fca3f0f02c1afbd0301138a6b3a9111414f67dcea97f2cfcef0b4e67396ac7422e7ad3585e2f937e81c75df6e47f11a711d29c5896fb7620eaa18be1bfc563e4bc6d279209adbc0fe78cd5af41fdda8338807c731b11210592780ec5f60517fa919b54a0d2de57a9f93c99cefa0e03b4dae2af5b0c8ebbb3c83539961172b047eba77d626e169146355210c7d');
  var RCON = [0x01, 0x02, 0x04, 0x08, 0x10, 0x20, 0x40, 0x80, 0x1b, 0x36];

  function expandKey(key) {
    var w = [], r, i, t, prev, nw, rk = [];
    for (r = 0; r < 4; r++) { w.push([key[4 * r], key[4 * r + 1], key[4 * r + 2], key[4 * r + 3]]); }
    for (r = 4; r < 44; r++) {
      t = w[r - 1].slice();
      if (r % 4 === 0) {
        t = [t[1], t[2], t[3], t[0]];
        for (i = 0; i < 4; i++) { t[i] = SBOX[t[i]]; }
        t[0] ^= RCON[r / 4 - 1];
      }
      prev = w[r - 4];
      nw = [prev[0] ^ t[0], prev[1] ^ t[1], prev[2] ^ t[2], prev[3] ^ t[3]];
      w.push(nw);
    }
    for (r = 0; r < 11; r++) {
      rk.push([
        w[4 * r][0], w[4 * r][1], w[4 * r][2], w[4 * r][3],
        w[4 * r + 1][0], w[4 * r + 1][1], w[4 * r + 1][2], w[4 * r + 1][3],
        w[4 * r + 2][0], w[4 * r + 2][1], w[4 * r + 2][2], w[4 * r + 2][3],
        w[4 * r + 3][0], w[4 * r + 3][1], w[4 * r + 3][2], w[4 * r + 3][3]
      ]);
    }
    return rk;
  }

  function addRoundKey(s, rk) {
    var i;
    for (i = 0; i < 16; i++) { s[i] ^= rk[i]; }
  }

  function shiftRows(s) {
    var out = s.slice(), r, c;
    for (r = 1; r < 4; r++) {
      for (c = 0; c < 4; c++) { out[r + 4 * c] = s[r + 4 * ((c + r) % 4)]; }
    }
    return out;
  }

  function gmul(a, b) {
    var p = 0, i, hi;
    for (i = 0; i < 8; i++) {
      if (b & 1) { p ^= a; }
      hi = a & 0x80;
      a = (a << 1) & 0xff;
      if (hi) { a ^= 0x1b; }
      b >>= 1;
    }
    return p;
  }

  function mixColumns(s) {
    var out = s.slice(), c, a0, a1, a2, a3;
    for (c = 0; c < 4; c++) {
      a0 = s[4 * c]; a1 = s[4 * c + 1]; a2 = s[4 * c + 2]; a3 = s[4 * c + 3];
      out[4 * c]     = gmul(a0, 2) ^ gmul(a1, 3) ^ a2 ^ a3;
      out[4 * c + 1] = a0 ^ gmul(a1, 2) ^ gmul(a2, 3) ^ a3;
      out[4 * c + 2] = a0 ^ a1 ^ gmul(a2, 2) ^ gmul(a3, 3);
      out[4 * c + 3] = gmul(a0, 3) ^ a1 ^ a2 ^ gmul(a3, 2);
    }
    return out;
  }

  function encryptBlock(block, rk) {
    var s = block.slice(), i, round;
    addRoundKey(s, rk[0]);
    for (round = 1; round <= 9; round++) {
      for (i = 0; i < 16; i++) { s[i] = SBOX[s[i]]; }
      s = shiftRows(s);
      s = mixColumns(s);
      addRoundKey(s, rk[round]);
    }
    for (i = 0; i < 16; i++) { s[i] = SBOX[s[i]]; }
    s = shiftRows(s);
    addRoundKey(s, rk[10]);
    return s;
  }

  function pkcs7Pad(bytes) {
    var pad = 16 - (bytes.length % 16), i;
    for (i = 0; i < pad; i++) { bytes.push(pad); }
    return bytes;
  }

  function encryptBytes(data, key) {
    var rk = expandKey(key), out = [], i, blk;
    pkcs7Pad(data);
    for (i = 0; i < data.length; i += 16) {
      blk = encryptBlock(data.slice(i, i + 16), rk);
      out = out.concat(blk);
    }
    return out;
  }

  // ---- base64（自带实现，不依赖 atob/btoa） ----
  var B64CHARS = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/';

  function b64encode(bytes) {
    var out = '', i, b0, b1, b2;
    for (i = 0; i < bytes.length; i += 3) {
      b0 = bytes[i];
      b1 = (i + 1 < bytes.length) ? bytes[i + 1] : 0;
      b2 = (i + 2 < bytes.length) ? bytes[i + 2] : 0;
      out += B64CHARS.charAt(b0 >> 2);
      out += B64CHARS.charAt(((b0 & 3) << 4) | (b1 >> 4));
      out += (i + 1 < bytes.length) ? B64CHARS.charAt(((b1 & 15) << 2) | (b2 >> 6)) : '=';
      out += (i + 2 < bytes.length) ? B64CHARS.charAt(b2 & 63) : '=';
    }
    return out;
  }

  function b64decode(str) {
    var clean = '', i, c, idx, out = [], bits = 0, nbits = 0;
    for (i = 0; i < str.length; i++) {
      c = str.charAt(i);
      if (c === '=') { break; }
      idx = B64CHARS.indexOf(c);
      if (idx >= 0) { clean += c; }
    }
    for (i = 0; i < clean.length; i++) {
      bits = ((bits << 6) | B64CHARS.indexOf(clean.charAt(i))) & 0xffffff;
      nbits += 6;
      if (nbits >= 8) {
        nbits -= 8;
        out.push((bits >> nbits) & 0xff);
        bits &= (1 << nbits) - 1;
      }
    }
    return out;
  }

  function encryptBase64(text, keyBase64) {
    var key = b64decode(keyBase64), utf8 = text, i, bytes = [];
    if (key.length !== 16) { throw new Error('AES-128 key must be 16 bytes'); }
    try { utf8 = unescape(encodeURIComponent(text)); } catch (e) { utf8 = text; }
    for (i = 0; i < utf8.length; i++) { bytes.push(utf8.charCodeAt(i) & 0xff); }
    return b64encode(encryptBytes(bytes, key));
  }

  // 字节流内容（图片、稿件）与路径同规则加密，避免经过 UTF-8 转换破坏二进制
  function encryptBytesBase64(dataBase64, keyBase64) {
    var key = b64decode(keyBase64);
    if (key.length !== 16) { throw new Error('AES-128 key must be 16 bytes'); }
    return b64encode(encryptBytes(b64decode(dataBase64), key));
  }

  // 标准测试向量自检（FIPS-197 附录 B）：600...f / 0011...ff => 69c4e0d8...c55a
  function selfTest() {
    var key = fromHex('000102030405060708090a0b0c0d0e0f');
    var pt = fromHex('00112233445566778899aabbccddeeff');
    var ct = encryptBlock(pt, expandKey(key));
    var hex = '', i;
    for (i = 0; i < 16; i++) { hex += (ct[i] < 16 ? '0' : '') + ct[i].toString(16); }
    return hex === '69c4e0d86a7b0430d8cdb78070b4c55a';
  }

  return { encryptBase64: encryptBase64, encryptBytesBase64: encryptBytesBase64, selfTest: selfTest, _invSBoxLen: INV_SBOX.length };
})();