"""Ambil semua literal string Kotlin yang tampil ke pengguna. $x / ${...} -> {0},{1}."""
import os, re, sys, json
ROOT = r"D:\Proyek\Rawatin\app\src\main\java\id\rawatin\app"
FILES = []
for d, _, fs in os.walk(ROOT):
    for f in fs:
        if f.endswith(".kt"): FILES.append(os.path.join(d, f))
SKIP_FILES = {"Daos.kt", "Entities.kt", "Theme.kt", "Nav.kt", "Ikon.kt", "Foto.kt"}

def literals(src):
    i, n = 0, len(src)
    while i < n:
        c = src[i]
        if src.startswith("//", i):
            j = src.find("\n", i); i = n if j < 0 else j; continue
        if src.startswith("/*", i):
            j = src.find("*/", i); i = n if j < 0 else j + 2; continue
        if src.startswith('"""', i):
            j = src.find('"""', i + 3); i = j + 3; continue
        if c == "'":
            j = i + 1
            while src[j] != "'": j += 2 if src[j] == "\\" else 1
            i = j + 1; continue
        if c == '"':
            j = i + 1; parts = []; args = 0; buf = ""
            while src[j] != '"':
                if src[j] == "\\":
                    esc = src[j+1]; buf += {"n": "\n", "t": "\t", '"': '"', "\\": "\\", "$": "$"}.get(esc, esc); j += 2
                elif src[j] == "$" and src[j+1] == "{":
                    depth = 1; k = j + 2
                    while depth:
                        if src[k] == "{": depth += 1
                        elif src[k] == "}": depth -= 1
                        elif src[k] == '"':  # string di dalam ${}
                            k += 1
                            while src[k] != '"': k += 2 if src[k] == "\\" else 1
                        k += 1
                    buf += "{%d}" % args; args += 1; j = k
                elif src[j] == "$" and (src[j+1].isalpha() or src[j+1] == "_"):
                    k = j + 1
                    while src[k].isalnum() or src[k] == "_": k += 1
                    buf += "{%d}" % args; args += 1; j = k
                else:
                    buf += src[j]; j += 1
            yield buf
            i = j + 1; continue
        i += 1

out = {}
for p in FILES:
    if os.path.basename(p) in SKIP_FILES: continue
    src = open(p, encoding="utf-8").read()
    for s in literals(src):
        t = s.strip()
        if not re.search(r"[a-z]", t): continue
        if re.fullmatch(r"[A-Z0-9_]+", t): continue
        if re.fullmatch(r"[a-z_]+", t) and t not in ("besok",): continue   # kunci internal
        if re.search(r"(yyyy|MMM|application/|\.zip|\.json|\.csv|content://|https?://|%0\d|id-ID|SELECT |INSERT )", t): continue
        if re.fullmatch(r"\{\d\}", t): continue
        out.setdefault(s, os.path.relpath(p, ROOT))
json.dump(out, open("teks.json", "w", encoding="utf-8"), ensure_ascii=False, indent=0)
print(len(out))
