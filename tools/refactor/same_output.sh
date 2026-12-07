#!/usr/bin/env bash
# Compares what the level maker makes on this checkout and at another commit (default main): every level's recipe
# and, for every kind of recipe, the first candidates built from a fixed seed (see SameOutput.java). Prints the
# counts and exits with 1 if anything differs. Run from the repo root, in Git Bash on Windows.
#   tools/refactor/same_output.sh [REF] [CANDIDATES_PER_RECIPE]
set -euo pipefail
ref="${1:-main}"
per="${2:-5}"
root="$(pwd)"
work="$(mktemp -d)"
trap 'git worktree remove --force "$work/ref" >/dev/null 2>&1 || true' EXIT
sep=":"; case "$(uname -s)" in MINGW*|MSYS*|CYGWIN*) sep=";"; root="$(cygpath -m "$root")"; work="$(cygpath -m "$work")";; esac

run() {   # run DIR NAME: build the level maker in DIR, then SameOutput into $work/NAME.txt
  local dir="$1" name="$2"
  (cd "$dir" && mvn -q -B -o package -DskipTests -pl levels -am)
  local cp="$dir/engine/target/classes${sep}$dir/levels/target/classes${sep}$dir/levels/target/lib/*"
  javac -nowarn -d "$work/$name-classes" -cp "$cp" "$root/tools/refactor/SameOutput.java"
  (cd "$dir" && java -cp "$cp${sep}$work/$name-classes" io.github.mattyhamps.scareamouse.levels.SameOutput "$work/$name.txt" "$per")
}

git worktree add -q --detach "$work/ref" "$ref"
run "$work/ref" before &
run "$root" after
wait
f="$work/after.txt"
echo "levels: $(grep -c ' recipe ' "$f"), with a recipe: $(grep -c ' planned ' "$f"), simpler fallbacks: $(grep -c ' simpler ' "$f")"
echo "candidates: $(grep -c ' candidate ' "$f") for $(grep ' candidate ' "$f" | cut -d' ' -f1 | sort -u | wc -l) kinds of recipe:" \
     "$(grep ' candidate ' "$f" | grep -vc ' null$\| threw ') levels, $(grep -c ' candidate [0-9]* null$' "$f") gave up partway, $(grep -c ' threw ' "$f") threw"
if cmp -s "$work/before.txt" "$f"; then
  echo "Identical to $ref, byte for byte ($(wc -l < "$f") lines)."
else
  echo "DIFFERENT from $ref:"; diff "$work/before.txt" "$f" | head -20; exit 1
fi
