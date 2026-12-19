// 用法: node enc.js <明文路径> <base64数据>
const fs = require('fs');
eval(fs.readFileSync('/home/shirobana/web/aes.js','utf8'));
const p = process.argv[2];
const d = process.argv[3] || '';
const key = 'UDBydGFsVXBsb2FkS2V5MQ==';
process.stdout.write('path=' + encodeURIComponent(AESECB.encryptBase64(p, key)) +
  '&data=' + encodeURIComponent(AESECB.encryptBytesBase64(d, key)));
