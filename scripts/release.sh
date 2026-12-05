#!/bin/zsh

# Vydání nové verze knihovny přímo z tohoto repozitáře.
#
# Použití:
#   ./scripts/release.sh            navrhne verzi podle štítků PR od posledního release a nechá ji potvrdit
#   ./scripts/release.sh 2.1.0      vydá zadanou verzi
#   ./scripts/release.sh --suggest  jen vypíše navrženou verzi a náhled poznámek k vydání, nic nemění
#
# Verze se nikde předem nenastavuje: určuje ji až tag vX.Y.Z, ze kterého ji bere publikační workflow
# (-Pversion). V gradle.properties zůstává stálá vývojová verze.
#
# Návrh verze podle PR sloučených od posledního tagu (štítky viz .github/release.yml):
#   breaking -> major, enhancement -> minor, jinak patch.

# Ukončí skript, pokud jakýkoli příkaz selže
set -e

REMOTE="origin"
MAIN_BRANCH="main"
REPO="VladimirTintera/time"

if ! command -v gh > /dev/null; then
    echo "❌ Chyba: Chybí GitHub CLI (gh), potřebuje ho návrh verze a náhled poznámek k vydání."
    exit 1
fi

SUGGEST_ONLY=false
REQUESTED_VERSION=""
case "$1" in
    --suggest) SUGGEST_ONLY=true ;;
    "") ;;
    *) REQUESTED_VERSION="$1" ;;
esac

if [ -n "$REQUESTED_VERSION" ] && [[ ! "$REQUESTED_VERSION" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]]; then
    echo "❌ Chyba: Verze '$REQUESTED_VERSION' nemá tvar X.Y.Z (např. 2.1.0)."
    exit 1
fi

# Návrh verze podle štítků PR sloučených od posledního release
git fetch --quiet "$REMOTE" --tags
LAST_TAG=$(git tag --list 'v[0-9]*.[0-9]*.[0-9]*' --merged HEAD --sort=-v:refname | head -n 1)
if [ -z "$LAST_TAG" ]; then
    echo "❌ Chyba: Nenašel jsem žádný předchozí release tag vX.Y.Z."
    exit 1
fi

RELEASE_COMMITS=$(git rev-list "$LAST_TAG..HEAD")
LABELS=$(gh pr list --repo "$REPO" --state merged --base "$MAIN_BRANCH" --limit 200 \
    --json mergeCommit,labels --jq '.[] | "\(.mergeCommit.oid) \(.labels | map(.name) | join(","))"' |
    while read -r oid labels; do
        if [ -n "$oid" ] && print -r -- "$RELEASE_COMMITS" | grep -q "^$oid$"; then
            print -r -- "$labels"
        fi
    done)

IFS=. read -r MAJOR MINOR PATCH <<< "${LAST_TAG#v}"
if [ -z "$LABELS" ]; then
    BUMP="žádné sloučené PR, patch"
    SUGGESTED_VERSION="$MAJOR.$MINOR.$((PATCH + 1))"
elif print -r -- "$LABELS" | tr ',' '\n' | grep -qx "breaking"; then
    BUMP="breaking, major"
    SUGGESTED_VERSION="$((MAJOR + 1)).0.0"
elif print -r -- "$LABELS" | tr ',' '\n' | grep -qx "enhancement"; then
    BUMP="enhancement, minor"
    SUGGESTED_VERSION="$MAJOR.$((MINOR + 1)).0"
else
    BUMP="opravy a interní změny, patch"
    SUGGESTED_VERSION="$MAJOR.$MINOR.$((PATCH + 1))"
fi

echo "🏷️ Poslední release: $LAST_TAG"
echo "💡 Navržená verze: $SUGGESTED_VERSION ($BUMP)"

if [ "$SUGGEST_ONLY" = true ]; then
    echo ""
    echo "📝 Náhled poznámek k vydání:"
    gh api "repos/$REPO/releases/generate-notes" -f tag_name="v$SUGGESTED_VERSION" \
        -f target_commitish="$MAIN_BRANCH" -f previous_tag_name="$LAST_TAG" --jq .body
    exit 0
fi

CURRENT_BRANCH=$(git branch --show-current)
echo "🚦 Spouštím release z větve: '$CURRENT_BRANCH'"

# 1. Kontrola větve
if [ "$CURRENT_BRANCH" != "$MAIN_BRANCH" ]; then
    echo "❌ Chyba: Release se spouští pouze z větve '$MAIN_BRANCH'."
    exit 1
fi

# 2. Kontrola, zda je pracovní adresář čistý
if ! git diff-index --quiet HEAD --; then
    echo "❌ Chyba: V repozitáři jsou neodevzdané změny. Commitni nebo stasni je před spuštěním release."
    exit 1
fi

# 3. Kontrola, zda je lokální main shodný s remote
if [ "$(git rev-parse HEAD)" != "$(git rev-parse "$REMOTE/$MAIN_BRANCH")" ]; then
    if git merge-base --is-ancestor "$REMOTE/$MAIN_BRANCH" HEAD; then
        echo "ℹ️ Lokální '$MAIN_BRANCH' obsahuje nepushnuté commity, budou odeslány spolu s release."
    else
        echo "❌ Chyba: Lokální '$MAIN_BRANCH' není aktuální vůči '$REMOTE/$MAIN_BRANCH'. Nejdřív udělej 'git pull'."
        exit 1
    fi
fi

# 4. Volba verze
if [ -z "$REQUESTED_VERSION" ]; then
    echo -n "❓ Verze k vydání [$SUGGESTED_VERSION]: "
    read -r REQUESTED_VERSION
    REQUESTED_VERSION=${REQUESTED_VERSION:-$SUGGESTED_VERSION}
    if [[ ! "$REQUESTED_VERSION" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]]; then
        echo "❌ Chyba: Verze '$REQUESTED_VERSION' nemá tvar X.Y.Z (např. 2.1.0)."
        exit 1
    fi
elif [ "$REQUESTED_VERSION" != "$SUGGESTED_VERSION" ]; then
    echo "⚠️ Zadaná verze $REQUESTED_VERSION se liší od navržené $SUGGESTED_VERSION."
fi

TAG="v$REQUESTED_VERSION"
if git rev-parse -q --verify "refs/tags/$TAG" > /dev/null; then
    echo "❌ Chyba: Tag '$TAG' již existuje."
    exit 1
fi

echo ""
echo "📝 Náhled poznámek k vydání $TAG:"
gh api "repos/$REPO/releases/generate-notes" -f tag_name="$TAG" \
    -f target_commitish="$MAIN_BRANCH" -f previous_tag_name="$LAST_TAG" --jq .body
echo ""

# 5. Spuštění testů
echo "🧪 Spouštím unit testy..."
./gradlew clean check

# Dokumentaci a web demo sestaví a nasadí na GitHub Pages publikační workflow,
# až když je release na Maven Central (.github/workflows/pages.yml).

# 6. Odeslání main
echo "🚀 Odesílám '$MAIN_BRANCH' do '$REMOTE'..."
git push "$REMOTE" "$MAIN_BRANCH"

echo ""
echo "========================================================================="
echo "🎉 PRERELEASE FÁZE BYLA ÚSPĚŠNĚ DOKONČENA!"
echo "========================================================================="
echo ""

# 7. Tagování a push (spustí GitHub Actions: publikaci na Maven Central, GitHub Release a pak GitHub Pages)
echo -n "❓ Chceš vytvořit a odeslat git tag '$TAG' (spustí publikaci na Maven Central)? [y/N]: "
read -r choice
if [[ "$choice" =~ ^[Yy]$ ]]; then
    echo "🏷️ Vytvářím a odesílám git tag '$TAG'..."
    git tag -a "$TAG" -m "Release $TAG"
    git push "$REMOTE" "$TAG"
    echo "✅ Tag '$TAG' byl úspěšně vytvořen a odeslán."
    echo "   Workflow publikuje na Maven Central, založí GitHub Release s poznámkami"
    echo "   vygenerovanými z oštítkovaných PR a nasadí dokumentaci a demo na GitHub Pages:"
    echo "   https://github.com/$REPO/actions"
else
    echo "⏭️ Vytvoření tagu přeskočeno."
fi
echo "========================================================================="
echo ""
