#!/usr/bin/env bash
# Open the next set of pull requests. Never approve, merge or force-push.
set -euo pipefail
cd "$(dirname "$0")/.."
repo=parsashahkar21/online-shop
url="https://github.com/$repo.git"
stage=${1:-check}
case "$stage" in
  check|features|members|release) ;;
  *) echo "Usage: $0 [check|features|members|release]" >&2; exit 2 ;;
esac
export GH_HOST=github.com GH_PROMPT_DISABLED=1 GIT_TERMINAL_PROMPT=0
unset GH_TOKEN GITHUB_TOKEN
[[ "$(git remote get-url origin)" == "$url" ]] || { echo "Unexpected origin" >&2; exit 1; }

as_user() {
  local user=$1
  shift
  GH_TOKEN="$(gh auth token --hostname github.com --user "$user")"
  [[ -n "$GH_TOKEN" ]] || exit 1
  export GH_TOKEN
  [[ "$(gh api user --jq .login)" == "$user" ]] || { echo "Cannot verify $user" >&2; exit 1; }
  [[ "$(gh api "repos/$repo" --jq .permissions.push)" == true ]] ||
    { echo "$user needs write access to $repo" >&2; exit 1; }
  echo "Verified $user"
  "$@"
  unset GH_TOKEN
}

remote_git() {
  git -c credential.helper= -c 'credential.helper=!gh auth git-credential' "$@"
}

open_pr() {
  local head=$1 base=$2 title=$3 body=$4 existing
  existing="$(gh pr list --repo "$repo" --head "$head" --base "$base" --state open --json url --jq '.[].url')"
  if [[ -n "$existing" ]]; then
    echo "$existing"
    return
  fi
  gh pr create --repo "$repo" --head "$head" --base "$base" --title "$title" --body "$body"
}

features=(member-1-verification member-1-order-lifecycle member-2-checkout-scenario member-2-design)
titles=("chore: consolidate Java verification and retire history generation"
        "refactor: isolate inventory and enforce payment contracts"
        "fix: validate checkout inputs and exercise the retry scenario"
        "docs: align the UML report and walkthrough with checkout behavior")

publish_member() {
  local base=$1 index name branch body
  for index in "${!features[@]}"; do
    name=${features[$index]}
    [[ "$name" == "$base-"* ]] || continue
    branch="feature/$name"
    if git merge-base --is-ancestor "$branch" "origin/$base"; then
      echo "$branch already integrated"
      continue
    fi
    remote_git push "$url" "refs/heads/$branch:refs/heads/$branch"
    body="$(git log --reverse --format='- %s' "main..$branch")"
    open_pr "$branch" "$base" "${titles[$index]}" "$body"
  done
}

check_base() {
  local branch=$1
  git merge-base --is-ancestor "origin/$branch" main || {
    echo "$branch has new commits. Reconcile them before publishing." >&2
    exit 1
  }
}

as_user parsashahkar21 remote_git fetch "$url" \
  'refs/heads/main:refs/remotes/origin/main' \
  'refs/heads/develop:refs/remotes/origin/develop' \
  'refs/heads/member-1:refs/remotes/origin/member-1' \
  'refs/heads/member-2:refs/remotes/origin/member-2'
as_user paniizz true
case "$stage" in
  check|features)
    for base in main develop member-1 member-2; do check_base "$base"; done
    for name in "${features[@]}"; do
      git merge-base --is-ancestor main "refs/heads/feature/$name" || exit 1
    done
    if [[ "$stage" == features ]]; then
      as_user parsashahkar21 publish_member member-1
      as_user paniizz publish_member member-2
    fi ;;
  members|release)
    for name in "${features[@]}"; do
      base=${name:0:8}
      [[ "$stage" == members ]] || base=develop
      git merge-base --is-ancestor "feature/$name" "origin/$base" || {
        echo "Waiting for feature/$name to merge into $base with its commits intact." >&2
        exit 1
      }
    done
    if [[ "$stage" == members ]]; then
      as_user parsashahkar21 open_pr member-1 develop "refactor: integrate order and verification changes" "Please review inventory, payment and Java test changes before merging."
      as_user paniizz open_pr member-2 develop "docs: integrate checkout validation and the design report" "Please review CLI behavior, scenario checks and UML before merging."
    else
      git merge-base --is-ancestor origin/main origin/develop || {
        echo "Sync new main changes into develop first." >&2; exit 1
      }
      [[ "$(git rev-parse origin/develop^{tree})" == "$(git rev-parse review/phase2^{tree})" ]] ||
        { echo "Integrated tree differs from the tested preview. Review before release." >&2; exit 1; }
      as_user parsashahkar21 open_pr develop main "chore: release the reviewed phase 2 shop" "Verify the integrated tests and design report before merging."
    fi ;;
esac
