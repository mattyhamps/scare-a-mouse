"""Checks that splitting a Java class into smaller ones only moved code.

Every member (method, field, nested class) of the old class, read from a git ref, must be found in the new files
with the same text. The only differences allowed are:
  - a class name in front of a call to a member that now lives in another class (Draft.path(...));
  - 'private' dropped where a member is now used from another class;
  - indentation, where a nested class became a file of its own;
  - javadoc links that now name the moved member's class;
  - a class name dropped in front of a call, where the member moved into that class.
And the new files may add nothing but empty private constructors. A file that already existed at the ref (a class
that members moved into) must keep everything it had, unchanged.

Usage, from the repo root:
  python tools/refactor/check_moves.py main levels/src/.../ChainBuilder.java levels/src/.../ChainBuilder.java \
      levels/src/.../Draft.java ...
(the old file at the ref, then every file its members went to, including the old file if it still exists).
Exits with 1 if anything differs.
"""
import os
import re
import subprocess
import sys

BACKSLASH = chr(92)


def code_chars(text):
    """Yield (index, char, depth) for code only: strings, chars and comments are skipped."""
    i, n, depth = 0, len(text), 0
    while i < n:
        c = text[i]
        if text.startswith('//', i):
            j = text.find('\n', i)
            i = n if j < 0 else j
            continue
        if text.startswith('/*', i):
            i = text.index('*/', i) + 2
            continue
        if c in '"\'':
            j = i + 1
            while text[j] != c:
                j += 2 if text[j] == BACKSLASH else 1
            i = j + 1
            continue
        yield i, c, depth
        if c == '{':
            depth += 1
        elif c == '}':
            depth -= 1
        i += 1


def code_only(text):
    return ''.join(c for _, c, _ in code_chars(text))


def class_members(text):
    """The members of the file's top-level class, each with its leading comments, as exact text."""
    open_i = close_i = None
    ends = []
    for i, c, d in code_chars(text):
        if c == '{' and d == 0 and open_i is None:
            open_i = i
        elif c == '}' and d == 1:
            close_i = i
        elif (c == '}' and d == 2) or (c == ';' and d == 1):
            ends.append(i)
    chunks, start = [], text.index('\n', open_i) + 1
    for e in ends:
        if e > close_i:
            break
        stop = text.index('\n', e) + 1
        if stop > start:
            chunks.append(text[start:stop])
            start = stop
    out, buf = [], ''
    for ch in chunks:   # an array initialiser ends at depth 2 before its ';': keep going until braces balance
        buf += ch
        code = code_only(buf)
        if code.count('{') == code.count('}') and code.rstrip().endswith((';', '}')):
            decl = [l for l in buf.split('\n') if l.strip() and not l.strip().startswith(('/', '*', '@'))][0]
            if re.fullmatch(r'static\s*\{', decl.strip()):
                # a static initialiser has no name: tell them apart by their first line
                first = lines_of(buf)[1] if len(lines_of(buf)) > 1 else ''
                names, decl = ['<static block>'], 'static { ' + first
            else:
                names = declared_names(decl)
            out.append({'name': names[0], 'names': names, 'text': buf, 'decl': decl.strip()})
            buf = ''
    assert buf == '', buf[:300]
    return out


def declared_names(decl):
    """The names a member declares: a class, a method, or one or more fields ('int A = 1, B = 2;')."""
    k = re.search(r'\b(?:class|enum|interface|record)\s+(\w+)', decl)
    if k:
        return [k.group(1)]
    paren, eq = decl.find('('), decl.find('=')
    if paren >= 0 and (eq < 0 or paren < eq):
        return [re.search(r'(\w+)\s*\(', decl).group(1)]
    return [re.search(r'(\w+)\s*(?:=|;)', decl).group(1)] + re.findall(r',\s*(\w+)\s*=', decl.split('(')[0])


def signature(m, classes=()):
    """A member's declaration without modifiers or class names in front of types, to find it in another file."""
    if classes:
        decl = re.sub(r'\b(?:' + '|'.join(classes) + r')\.(?=\w)', '', m['decl'])
    else:
        decl = m['decl']
    if m['name'] == '<static block>':
        return re.sub(r'\s+', ' ', decl)
    decl = re.sub(r'\b(public|private|protected|static|final)\s+', '', decl)
    return re.sub(r'\s+', ' ', decl.split('{')[0].split('=')[0]).strip()


def normalize(text, names, classes, own=None):
    names = '|'.join(sorted(names, key=len, reverse=True))
    classes = '|'.join(classes)
    text = re.sub(r'\b(?:' + classes + r')\.(?=(?:' + names + r')\b)', '', text)
    if own:   # a call into the class the member now lives in, which may drop the class name
        text = re.sub(r'\b' + own + r'\.(?=\w)', '', text)
    text = re.sub(r'\{@link (?:' + classes + r')#', '{@link #', text)
    text = re.sub(r'^(\s*)private static ', r'\1static ', text, flags=re.M)
    return '\n'.join(l.strip() for l in text.split('\n') if l.strip())


def lines_of(text):
    return [l.strip() for l in text.split('\n') if l.strip() and not l.strip().startswith(('/', '*'))]


def main():
    ref, old_path, new_paths = sys.argv[1], sys.argv[2], sys.argv[3:]
    old_name = os.path.basename(old_path)[:-5]
    old = subprocess.run(['git', 'show', ref + ':' + old_path], capture_output=True, encoding='utf-8',
                         check=True).stdout
    old_members = class_members(old)
    classes = [os.path.basename(p)[:-5] for p in new_paths]
    new_members = {}
    for p in new_paths:
        for m in class_members(open(p, encoding='utf-8').read()):
            m['file'] = os.path.basename(p)[:-5]
            new_members.setdefault(signature(m, classes), []).append(m)
    names = {n for m in old_members for n in m['names']}
    exact = same = 0
    problems, where, nested = [], {}, {}
    for p in new_paths:   # a class that existed before: what it had must still be there, unchanged
        name = os.path.basename(p)[:-5]
        before = subprocess.run(['git', 'show', ref + ':' + p.replace(os.sep, '/')], capture_output=True,
                                encoding='utf-8')
        if name == old_name or before.returncode != 0:
            continue
        kept = 0
        for m in class_members(before.stdout):
            match = [n for n in new_members.get(signature(m, classes), []) if n['file'] == name and n['text'] == m['text']]
            if match:
                new_members[signature(m, classes)].remove(match[0])
                kept += 1
            else:
                problems.append(f'{name}: {m["decl"]} changed or went missing')
        print(f'{name} already existed: its {kept} members are unchanged.')
    for m in old_members:
        if m['name'] in classes and m['name'] != old_name and re.search(r'\bclass\b', m['decl']):
            # a nested class that became a file of its own: every line of its body must be in that file
            body = lines_of(m['text'])[1:-1]
            nested[m['name']] = set(body)
            new_text = open(new_paths[classes.index(m['name'])], encoding='utf-8').read()
            new_lines = set(l.strip() for l in new_text.split('\n'))
            missing = [l for l in body if l not in new_lines]
            if missing:
                problems.append(f'class {m["name"]}: lines missing from {m["name"]}.java: {missing[:3]}')
            else:
                same += 1
                where.setdefault(m['name'], []).append(m['name'])
            continue
        found = new_members.get(signature(m, classes), [])
        if not found:
            problems.append(f'{signature(m, classes)}: not found in any new file')
            continue
        n = found.pop(0)
        if n['text'] == m['text']:
            exact += 1
        elif (normalize(n['text'], names, classes, n['file'])
              == normalize(m['text'], names, classes, n['file'])):
            same += 1
        else:
            problems.append(f'{signature(m, classes)}: the text differs in {n["file"]}')
            continue
        where.setdefault(n['file'], []).append(m['name'])
    for left in new_members.values():
        for m in left:
            lines = lines_of(m['text'])
            if re.fullmatch(r'private \w+\(\) \{', lines[0]) and lines[1:] == ['}']:
                continue   # the new class's empty private constructor
            if all(l in nested.get(m['file'], ()) for l in lines):
                continue   # part of a nested class that became this file
            problems.append(f'{m["file"]}: new code that was not in {old_name}: {m["decl"]}')
    print(f'{len(old_members)} members of {old_name} checked: {exact} byte-for-byte identical, {same} identical apart '
          f'from class names in front of moved calls, an opened "private" or indentation; {len(problems)} problems.')
    for f, ms in where.items():
        print(f'  {f}: {len(ms)}')
    for p in problems:
        print('  PROBLEM ' + p)
    if not problems:
        print('The new files add nothing but empty private constructors.')
    sys.exit(1 if problems else 0)


if __name__ == '__main__':
    main()
