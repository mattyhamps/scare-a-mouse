# Splits levels FROM..TO evenly between MACHINES, for the Build levels workflow's pool method (the slots don't depend on
# each other, so any split works). Prints the matrix as JSON: [{"from":201,"to":208},...]
#   python3 tools/levels/split.py FROM TO MACHINES
import json
import sys

a, b, m = int(sys.argv[1]), int(sys.argv[2]), int(sys.argv[3])
n = b - a + 1
m = max(1, min(m, n, 20))
out, s = [], a
for i in range(m):
    size = n // m + (1 if i < n % m else 0)
    out.append({'from': s, 'to': s + size - 1})
    s += size
print(json.dumps(out, separators=(',', ':')))
