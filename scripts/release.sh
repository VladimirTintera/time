#!/bin/zsh

# Vydání nové verze knihovny přímo z tohoto repozitáře.
# Předpoklad: v gradle.properties je již nastavena release verze (bez -SNAPSHOT)
# a tato změna je commitnutá na větvi main.

# Ukončí skript, pokud jakýkoli příkaz selže
set -e

REMOTE="origin"
MAIN_BRANCH="main"
REPO="VladimirTintera/time"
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
git fetch "$REMOTE" --tags
if [ "$(git rev-parse HEAD)" != "$(git rev-parse "$REMOTE/$MAIN_BRANCH")" ]; then
    if git merge-base --is-ancestor "$REMOTE/$MAIN_BRANCH" HEAD; then
        echo "ℹ️ Lokální '$MAIN_BRANCH' obsahuje nepushnuté commity, budou odeslány spolu s release."
    else
        echo "❌ Chyba: Lokální '$MAIN_BRANCH' není aktuální vůči '$REMOTE/$MAIN_BRANCH'. Nejdřív udělej 'git pull'."
        exit 1
    fi
fi

# 4. Načtení a kontrola verze
VERSION_PROP=$(grep "^version=" gradle.properties | cut -d'=' -f2)
if [[ "$VERSION_PROP" == *-SNAPSHOT ]]; then
    echo "❌ Chyba: gradle.properties obsahuje SNAPSHOT verzi ($VERSION_PROP)."
    echo "   Nastav release verzi a commitni ji: 'Prepare release vX.Y.Z'."
    exit 1
fi
TAG="v$VERSION_PROP"
if git rev-parse -q --verify "refs/tags/$TAG" > /dev/null; then
    echo "❌ Chyba: Tag '$TAG' již existuje."
    exit 1
fi

# 5. Spuštění testů
echo "🧪 Spouštím unit testy..."
./gradlew clean check

# 6. Generování Dokka dokumentace
echo "📚 Generuji Dokka HTML dokumentaci..."
./gradlew dokkaGenerateHtml

# 7. Sestavení JS webové aplikace a zkopírování do docs/demo
echo "💻 Sestavuji JS webovou aplikaci a kopíruji do docs/demo..."
./gradlew :webApp:copyJsDistToDocs

# 8. Commitování změn v dokumentaci a dema
echo "📝 Kontroluji změny v generovaných docs a demo..."
git add docs/
if ! git diff-index --cached --quiet HEAD --; then
    echo "💾 Ukládám vygenerovanou dokumentaci a demo..."
    git commit -m "docs: update generated API docs and web demo for release"
else
    echo "✅ Dokumentace a demo jsou beze změn."
fi

# 9. Odeslání main
echo "🚀 Odesílám '$MAIN_BRANCH' do '$REMOTE'..."
git push "$REMOTE" "$MAIN_BRANCH"

echo ""
echo "========================================================================="
echo "🎉 PRERELEASE FÁZE BYLA ÚSPĚŠNĚ DOKONČENA!"
echo "========================================================================="
echo ""

# 10. Tagování a push (spustí GitHub Actions publish na Maven Central)
echo -n "❓ Chceš vytvořit a odeslat git tag '$TAG' (spustí publikaci na Maven Central)? [y/N]: "
read -r choice
if [[ "$choice" =~ ^[Yy]$ ]]; then
    PREVIOUS_TAG=$(git describe --tags --abbrev=0 --match 'v*' 2>/dev/null || true)

    echo "🏷️ Vytvářím a odesílám git tag '$TAG'..."
    git tag -a "$TAG" -m "Release $TAG"
    git push "$REMOTE" "$TAG"
    echo "✅ Tag '$TAG' byl úspěšně vytvořen a odeslán."

    # 11. Pokus o vytvoření GitHub Release pomocí gh CLI
    echo ""
    if command -v gh &> /dev/null; then
        echo "🌐 Detekován GitHub CLI (gh). Pokouším se vytvořit GitHub Release..."
        if [ -n "$PREVIOUS_TAG" ]; then
            NOTES_ARGS=(--generate-notes --notes-start-tag "$PREVIOUS_TAG")
        else
            NOTES_ARGS=(--generate-notes)
        fi
        if gh release create "$TAG" --repo "$REPO" --title "Release $TAG" "${NOTES_ARGS[@]}"; then
            echo "✅ GitHub Release '$TAG' byl úspěšně vytvořen!"
        else
            echo "❌ Nepodařilo se vytvořit GitHub Release přes CLI (možná chybí přihlášení 'gh auth login')."
            echo "Odkaz pro ruční vytvoření:"
            echo "👉 https://github.com/$REPO/releases/new?tag=$TAG"
        fi
    else
        echo "ℹ️ Pokud si nainstaluješ GitHub CLI (brew install gh && gh auth login), příště se vytvoří i GitHub Release automaticky."
        echo "Odkaz pro ruční vytvoření Release:"
        echo "👉 https://github.com/$REPO/releases/new?tag=$TAG"
    fi
else
    echo "⏭️ Vytvoření tagu přeskočeno."
    echo "Odkaz pro ruční vytvoření Release:"
    echo "👉 https://github.com/$REPO/releases/new?tag=$TAG"
fi
echo "========================================================================="
echo ""
