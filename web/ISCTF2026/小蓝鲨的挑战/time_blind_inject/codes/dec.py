import sys
# 与 ScanEnv.java / flagread.py 保持一致：BASE 3.1s，档距 600ms，容差 300ms
BASE_S, STEP_MS, TOL_MS, SENTINEL_S = 3.1, 600, 300, 13.5
t = float(sys.stdin.read().strip())
if t > SENTINEL_S:
    print(f"t={t:.3f} -> 哨兵:没扫到/越界")
    sys.exit()
rem = round((t - BASE_S) * 1000)
h = 0
for w, bit in zip([4800, 2400, 1200, 600], [3, 2, 1, 0]):   # 每档 600ms，从大到小贪心
    if rem >= w - TOL_MS:
        h |= 1 << bit
        rem -= w
print(f"t={t:.3f} -> 字符 {'0123456789abcdef'[h]}  (h={h}, 余={rem}ms)")
