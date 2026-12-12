import sys, glob, os
src, out = sys.argv[1], sys.argv[2]
seen = {}
cats = []
dups = []
for i, f in enumerate(sorted(glob.glob(os.path.join(src, '*.txt')))):
    lines = [l.strip() for l in open(f, encoding='utf-8') if l.strip()]
    name, emoji = lines[0].lstrip('# ').split('|')
    words = []
    for w in lines[1:]:
        if w in seen:
            dups.append((w, seen[w], name)); continue
        seen[w] = name
        words.append(w)
    cats.append((f"category{i+1:02d}", name, emoji, words))
os.makedirs(out, exist_ok=True)
for f in glob.glob(os.path.join(out, 'Category*.kt')): os.remove(f)
def q(s): return '"' + s.replace('\\', '\\\\').replace('"', '\\"').replace('$', '\\$') + '"'
for ident, name, emoji, words in cats:
    body = ",\n".join("        " + q(w) for w in words)
    with open(os.path.join(out, ident[0].upper() + ident[1:] + '.kt'), 'w', encoding='utf-8') as fh:
        fh.write(f"// Generated word list. Edit the list and keep one word or phrase per line.\npackage com.aliasgame.hebrew.words\n\ninternal val {ident} = Category(\n    name = {q(name)},\n    emoji = {q(emoji)},\n    words = listOf(\n{body},\n    ),\n)\n")
with open(os.path.join(out, 'WordBank.kt'), 'w', encoding='utf-8') as fh:
    fh.write("package com.aliasgame.hebrew.words\n\ndata class Category(val name: String, val emoji: String, val words: List<String>)\n\nobject WordBank {\n    val categories: List<Category> = listOf(\n" + "".join(f"        {c[0]},\n" for c in cats) + "    )\n}\n")
print("total", len(seen), "dups", len(dups))
for d in dups: print(d)
for c in cats: print(c[1], len(c[3]))
