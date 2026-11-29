#!/usr/bin/env bash
# Publishes the built site (./site) to the gh-pages branch: a pull request's preview in pr-preview/pr-<n>/
# (or removes it when the pull request is closed), or the live site at the top level from main.
# Needs GH_TOKEN, EVENT (github.event_name), ACTION (github.event.action) and PR (the pull request number).
set -euo pipefail
remote="https://x-access-token:${GH_TOKEN}@github.com/${GITHUB_REPOSITORY}.git"
if git ls-remote --exit-code --heads "$remote" gh-pages >/dev/null; then
  git clone --quiet --depth 1 --branch gh-pages "$remote" pages
else
  git init --quiet pages
  git -C pages checkout --quiet --orphan gh-pages
  git -C pages remote add origin "$remote"
fi
cd pages
if [ "$EVENT" = "pull_request" ]; then
  target="pr-preview/pr-$PR"
  rm -rf "$target"
  if [ "$ACTION" != "closed" ]; then
    mkdir -p "$target"
    cp -R ../site/. "$target/"
  fi
  message="Preview for pull request #$PR ($ACTION)"
else
  # Live site at the top level; leave the previews and the frozen old versions (v1, v2...) alone.
  find . -mindepth 1 -maxdepth 1 ! -name .git ! -name pr-preview ! -regex '\./v[0-9]+' -exec rm -rf {} +
  cp -R ../site/. .
  message="Publish ${GITHUB_SHA::7} from main"
fi
touch .nojekyll
git add -A
if git diff --cached --quiet; then
  echo "Nothing to publish."
  exit 0
fi
git -c user.name="github-actions[bot]" -c user.email="41898282+github-actions[bot]@users.noreply.github.com" \
  commit --quiet -m "$message"
git push --quiet origin gh-pages
