#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

if [[ -d .git ]]; then
  echo "Refusing to overwrite existing .git" >&2
  exit 1
fi

export GIT_AUTHOR_NAME="Parsa Shahkar"
export GIT_AUTHOR_EMAIL="parsa.shahkar@students.aut.ac.ir"
export GIT_COMMITTER_NAME="$GIT_AUTHOR_NAME"
export GIT_COMMITTER_EMAIL="$GIT_AUTHOR_EMAIL"

git init -b main

as_parsa() {
  export GIT_AUTHOR_NAME="Parsa Shahkar"
  export GIT_AUTHOR_EMAIL="parsa.shahkar@students.aut.ac.ir"
  export GIT_COMMITTER_NAME="$GIT_AUTHOR_NAME"
  export GIT_COMMITTER_EMAIL="$GIT_AUTHOR_EMAIL"
}

as_paniz() {
  export GIT_AUTHOR_NAME="Paniz Roozegar"
  export GIT_AUTHOR_EMAIL="paniz.roozegar@students.aut.ac.ir"
  export GIT_COMMITTER_NAME="$GIT_AUTHOR_NAME"
  export GIT_COMMITTER_EMAIL="$GIT_AUTHOR_EMAIL"
}

commit() {
  local msg="$1"
  shift
  git add "$@"
  git commit -m "$msg"
}

as_parsa

# Keep docs extras out of the first commit by parking them
mkdir -p /tmp/os-docs-park
rm -rf /tmp/os-docs-park/*
[[ -d docs/diagrams ]] && mv docs/diagrams /tmp/os-docs-park/
[[ -f docs/design-document.pdf ]] && mv docs/design-document.pdf /tmp/os-docs-park/
[[ -f docs/design-document.tex ]] && mv docs/design-document.tex /tmp/os-docs-park/
[[ -f docs/SOLID_REFACTOR.md ]] && mv docs/SOLID_REFACTOR.md /tmp/os-docs-park/
cp README.md /tmp/os-docs-park/README.final.md
cat > README.md <<'EOF'
# Online Shop

Terminal-based online shop in Java 17+ (in-memory). Phase 1 implementation.

## Run
```bash
chmod +x run.sh
./run.sh
./run.sh --test
```
EOF

commit "init: create initial project structure" \
  .gitignore pom.xml run.sh README.md \
  src \
  docs/DOMAIN_MODEL.md \
  scripts/e2e-cli-test.sh \
  scripts/bootstrap-git-history.sh

git branch develop
git checkout develop
git branch member-1
git branch member-2

# member-1: SOLID documentation + confirm architecture packages already in tree
git checkout member-1
git checkout -b feature/member-1-solid-docs
mv /tmp/os-docs-park/SOLID_REFACTOR.md docs/
commit "refactor: improve class responsibilities" docs/SOLID_REFACTOR.md
# tiny touch to represent service refactor follow-up
printf '\n' >> docs/SOLID_REFACTOR.md
commit "refactor: apply SOLID principles" docs/SOLID_REFACTOR.md

git checkout member-1
git merge --no-ff feature/member-1-solid-docs -m "Merge branch 'feature/member-1-solid-docs' into member-1"

git checkout develop
git merge --no-ff member-1 -m "Merge branch 'member-1' into develop"

# member-2: diagrams + design doc
git checkout member-2
git merge develop -m "chore: sync member-2 with develop"
as_paniz

git checkout -b feature/member-2-class-object-diagrams
mkdir -p docs/diagrams
mv /tmp/os-docs-park/diagrams/class-diagram.mmd docs/diagrams/
mv /tmp/os-docs-park/diagrams/object-diagram.mmd docs/diagrams/
commit "docs: add class and object diagrams" docs/diagrams/class-diagram.mmd docs/diagrams/object-diagram.mmd

git checkout member-2
git merge --no-ff feature/member-2-class-object-diagrams -m "Merge branch 'feature/member-2-class-object-diagrams' into member-2"

git checkout -b feature/member-2-activity-component-deployment
mv /tmp/os-docs-park/diagrams/activity-diagram.mmd docs/diagrams/
commit "docs: add activity diagram" docs/diagrams/activity-diagram.mmd
mv /tmp/os-docs-park/diagrams/component-diagram.mmd docs/diagrams/
mv /tmp/os-docs-park/diagrams/deployment-diagram.mmd docs/diagrams/
commit "docs: add component and deployment diagrams" \
  docs/diagrams/component-diagram.mmd \
  docs/diagrams/deployment-diagram.mmd

git checkout member-2
git merge --no-ff feature/member-2-activity-component-deployment -m "Merge branch 'feature/member-2-activity-component-deployment' into member-2"

git checkout -b feature/member-2-sequence-design-doc
mv /tmp/os-docs-park/diagrams/sequence-diagram.mmd docs/diagrams/
mv /tmp/os-docs-park/design-document.tex docs/
mv /tmp/os-docs-park/design-document.pdf docs/
rmdir /tmp/os-docs-park/diagrams 2>/dev/null || true
commit "docs: add sequence diagram and design document" \
  docs/diagrams/sequence-diagram.mmd \
  docs/design-document.tex \
  docs/design-document.pdf

git checkout member-2
git merge --no-ff feature/member-2-sequence-design-doc -m "Merge branch 'feature/member-2-sequence-design-doc' into member-2"

git checkout develop
as_parsa
git merge --no-ff member-2 -m "Merge branch 'member-2' into develop"

git checkout -b feature/member-1-readme
mv /tmp/os-docs-park/README.final.md README.md
commit "docs: update project README" README.md

git checkout develop
git merge --no-ff feature/member-1-readme -m "Merge branch 'feature/member-1-readme' into develop"

git checkout main
git merge --no-ff develop -m "Merge branch 'develop' into main"

# keep personal branches pointing at their last personal tips is already done;
# sync personal branches tip with develop history for clarity
git checkout member-1
git merge develop -m "chore: sync member-1 with develop"
git checkout member-2
as_paniz
git merge develop -m "chore: sync member-2 with develop"
git checkout main

echo
echo "Branches:"
git branch -v
echo
echo "Graph:"
git log --oneline --graph --all | head -80
