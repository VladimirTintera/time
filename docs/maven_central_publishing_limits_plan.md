# Optimalizace počtu souborů pro Maven Central

Tento dokument popisuje kroky ke snížení počtu souborů nahrávaných na Maven Central při vydání verze naší Kotlin Multiplatform (KMP) knihovny. Cílem je vejít se pod nové limity Maven Central (vynucované od 11. srpna 2026) — **1 000 souborů na měsíc**.

**Stav: implementováno (Větev 2 + prázdný javadoc JAR).**

---

## Analýza problému

Počet souborů v release je dán součinem `počet modulů × počet cílů`. Knihovna má **5 modulů** (`locale`, `time:core`, `time:core-context`, `time:format`, `time:format-context`).

Původně každý modul cílil na **11 platforem** + společnou multiplatformní publikaci, tedy **12 publikací na modul** = **60 publikací na release**.

Pro každou publikaci Gradle standardně generuje:
1. **5–6 hlavních artefaktů** (`.jar`/`.aar`/`.klib`, `.pom`, `.module`, `-sources.jar`, `-javadoc.jar`, u Apple cílů navíc `-metadata.jar`).
2. **1 podpis `.asc`** pro každý z nich.
3. **4 kontrolní součty** (`.md5`, `.sha1`, `.sha256`, `.sha512`) pro každý artefakt.
4. **4 kontrolní součty** pro každý podpis `.asc`.

To dělá cca 50 souborů na publikaci → **cca 3 400 až 4 000 souborů na jeden release**, tedy 3–4× nad limitem.

---

## Zvažované a zamítnuté alternativy

### Kotlin Toolchain 0.12 (zamítnuto)

[Kotlin Toolchain 0.12](https://blog.jetbrains.com/kotlin/2026/09/kotlin-toolchain-0-12-multiplatform-library-publishing-wasm-apps-and-more/) přinesl multiplatformní publishing a byl zvažován jako řešení. **Neřeší náš problém**, protože publikuje identický Maven layout — "one artifact per platform, the sources, and the module publication metadata" — takže počet publikací zůstává stejný. Sources i javadoc JAR jsou navíc povinné.

Jediný přínos by byl konfigurovatelný `settings.publishing.checksums`, což je funkčně totéž co náš `systemProp.org.gradle.internal.publish.checksums.insecure`. Výsledné číslo by bylo stejné jako u Větve 1 níže.

Cena by přitom byla vysoká: Toolchain není Gradle plugin, ale **náhrada Gradle**. Repozitář obsahuje `androidApp`, `desktopApp`, `webApp`, `iosApp` a `shared` (Compose Multiplatform aplikace), takže by šlo buď o migraci celého buildu, nebo o odštěpení knihovny do samostatného buildu — se ztrátou typesafe project accessorů, sdíleného version catalogu a lokálního vývojového cyklu. Toolchain je navíc ve stavu **Alpha**, podporuje publishing pouze pro library moduly a nepublikuje Compose resources (KTC-5698).

**Závěr:** stabilní funkční build neměníme za Alpha nástroj se stejným výsledkem. K přehodnocení až po stabilizaci.

### Větev 1: pouze technické optimalizace + žádost o výjimku (zamítnuto)

Ponechat všech 11 cílů, provést jen optimalizace checksumů a podpisů, a požádat Sonatype o navýšení kvóty. Vede na **cca 1 700 souborů na release**, tedy stále nad limitem — vyžadovalo by to komunikaci s podporou a závislost na jejich vstřícnosti. Návrh textu žádosti je zachován v příloze na konci dokumentu pro případ, že by byl v budoucnu potřeba.

### Sloučení modulů (odloženo)

Druhý činitel součinu — počet modulů — zatím neřešíme. Sloučení `core` + `core-context` a `format` + `format-context` na 3 moduly by srazilo počet publikací na 24 a soubory na cca 550.

**Proč zatím ne:** kontextové moduly jsou oddělené záměrně. Vyžadují `-Xcontext-parameters` a díky separaci si lze vzít `time-core` bez opt-inu do experimentální featury. Sloučení by tento opt-in vnutilo všem konzumentům.

**Kdy to přehodnotit:** až budou context parameters v Kotlinu stabilní a opt-in nebude potřeba. Pak sloučení nic nestojí a stane se z něj čistá výhra.

---

## Zvolené řešení: Větev 2

Kombinace tří změn, které dohromady vejdou pod limit bez nutnosti žádat o výjimku.

### 1. Odstranění watchOS a tvOS cílů

Projekt neobsahoval žádný kód specifický pro watchOS ani tvOS — vše běží přes sdílený `appleMain` a `commonMain`, a v žádném modulu neexistovaly odpovídající source sety. Odebrání spočívalo pouze ve smazání definic cílů.

Odstraněno z `locale`, `time:core`, `time:core-context`, `time:format`, `time:format-context`:

```diff
     iosArm64()
     iosSimulatorArm64()
 
-    watchosArm64()
-    watchosSimulatorArm64()
-
     macosArm64()
-
-    tvosArm64()
-    tvosSimulatorArm64()
```

**Dopad:** 60 → **40 publikací** (8 na modul: JVM, JS, WasmJS, Android, iOS Arm64, iOS Simulator, macOS Arm64, kotlinMultiplatform).

### 2. Vypnutí SHA-256 a SHA-512

Maven Central vyžaduje pouze MD5 a SHA-1. SHA-256 a SHA-512 jsou nadbytečné.

`gradle.properties`:
```properties
systemProp.org.gradle.internal.publish.checksums.insecure=true
```

**Dopad:** 4 → 2 kontrolní součty na artefakt.

### 3. Vyloučení kontrolních součtů podpisů

Soubory `.asc` samy kontrolní součty nevyžadují a Maven Central je nekontroluje.

`build.gradle.kts`:
```kotlin
tasks.named<Zip>("nmcpZipAggregation") {
    exclude("**/*.asc.md5")
    exclude("**/*.asc.sha1")
    exclude("**/*.asc.sha256")
    exclude("**/*.asc.sha512")
}
```

**Dopad:** 2 soubory ušetřené na každý publikovaný artefakt.

---

## Prázdný javadoc JAR

Samostatná změna, která neřeší počet souborů, ale **velikost release** (limit 250 MB).

Konvenční plugin `eu.tintera.publish` dříve balil kompletní Dokka HTML výstup do javadoc JARu **každé** publikace — tedy 40 kopií celé dokumentace v jednom release. Maven Central přitom vyžaduje pouze přítomnost javadoc JARu, nikoli jeho obsah.

Plná dokumentace se nadále generuje do `docs/` a hostuje na [GitHub Pages](https://vladimirtintera.github.io/time/).

**Naměřený dopad:** javadoc JARy zabírají celkem **10,2 KB** (40 × 261 B) místo desítek MB.

---

## Naměřené výsledky

Lokální ověření (`publishAllPublicationsToLocalRepoRepository` + `nmcpZipAggregation`, verze `1.0.4-SNAPSHOT`):

| Metrika | Hodnota |
|---|---|
| Publikací | **40** (bylo 60) |
| Hlavních artefaktů | 220 |
| Souborů v `aggregation.zip` (nepodepsáno) | **660** |
| Souborů `.sha256` / `.sha512` | **0** |
| `maven-metadata.xml` v archivu | **0** (generuje si Central sám) |
| Velikost lokálního repa | 4,1 MB |

**Odvozený počet pro podepsaný release:** 660 + 220 podpisů `.asc` = **cca 880 souborů**, tedy pod limitem 1 000.

> **Pozn.:** Podpisy nebylo možné ověřit lokálně (podepisovací klíč je jen na CI). Číslo 880 je odvozeno z 220 artefaktů; vyloučení `.asc.*` kontrolních součtů bylo ověřeno nepřímo — dočasný `exclude("**/*.pom.sha1")` srazil počet `.pom.sha1` v archivu ze 40 na 0, čímž je potvrzeno, že `exclude` filtruje obsah archivu, a ne jen vstupní kolekci. **Při prvním release na CI je vhodné počet souborů v archivu zkontrolovat.**

---

## Verification Plan

### Automatizované ověření

1. **Vyčištění a lokální publikace:**
   ```bash
   rm -rf build/local-repo && ./gradlew publishAllPublicationsToLocalRepoRepository -Pversion=1.0.4-SNAPSHOT
   ```
2. **Kontrola nepřítomnosti SHA-256/SHA-512:**
   ```bash
   find build/local-repo -name "*.sha256" -o -name "*.sha512" | wc -l   # očekáváno: 0
   ```
3. **Kontrola agregačního archivu:**
   ```bash
   ./gradlew nmcpZipAggregation
   unzip -Z1 build/nmcp/zip/aggregation.zip | grep -v '/$' | wc -l      # očekáváno: 660 (nepodepsáno)
   unzip -Z1 build/nmcp/zip/aggregation.zip | grep -E "\.asc\.(md5|sha1)" | wc -l   # očekáváno: 0
   ```
4. **Kontrola prázdných javadoc JARů:**
   ```bash
   unzip -Z1 "$(find build/local-repo -name '*-javadoc.jar' | head -1)"  # jen META-INF/
   ```

### Ověření na CI

Při prvním podepsaném release zkontrolovat, že archiv obsahuje **cca 880 souborů** a žádné `.asc.md5` / `.asc.sha1`.

---

## Známé problémy mimo rozsah této optimalizace

### Nekonzistentní `artifactId` u platformních publikací

Prefixování `time-` v `build-logic/src/main/kotlin/eu/tintera/publish.gradle.kts` se uplatní pouze na publikace `kotlinMultiplatform` a `android`. Platformní publikace si `artifactId` nastavují později a prefix přepíší.

Výsledné souřadnice jsou proto nekonzistentní:

```
eu.tintera.time:time-core            ✅  (kořenová publikace)
eu.tintera.time:time-core-android    ✅
eu.tintera.time:core-jvm             ❌  (očekáváno time-core-jvm)
eu.tintera.time:core-js              ❌
eu.tintera.time:core-iosarm64        ❌
...
```

Gradle module metadata jsou vnitřně konzistentní (`available-at` míří na skutečné souřadnice), takže **rozlišení pro Gradle konzumenty funguje**. Problém nastává pro konzumenty používající čistý Maven, kteří by na platformní artefakt odkazovali přímo.

Jde o **stávající chování už publikovaných verzí**; jeho oprava změní publikované souřadnice, což je rozhodnutí o kompatibilitě, ne technická drobnost. Řešit samostatně.

---

## Příloha: žádost o výjimku u Sonatype

Zachováno pro případ, že by v budoucnu bylo potřeba (např. při přidání dalších modulů nebo cílů).

```text
Subject: Limit Exemption Request for Namespace: eu.tintera

Dear Maven Central Support Team,

We are writing to request an exemption and quota increase for our organization/namespace "eu.tintera" regarding the new monthly publishing limits (File Count and Release Size).

Our project is a community open-source Kotlin Multiplatform (KMP) library (https://github.com/VladimirTintera/time). Due to the architecture of Kotlin Multiplatform, we publish 5 modules, each targeting multiple native and desktop platforms (JVM, JS, WasmJS, Android, iOS, macOS) plus the standard multiplatform metadata targets.

We have already optimized our build to:
1. Disable unnecessary SHA-256 and SHA-512 checksum uploads.
2. Remove redundant checksums of signature files (.asc.md5, .asc.sha1).
3. Publish empty javadoc JARs (full documentation is hosted on GitHub Pages).
4. Drop the watchOS and tvOS targets.

To support our future monthly releases, we would like to request an increase of our monthly File Count limit to 5,000 files and our monthly Release Size limit to 250 MB.

Thank you very much for supporting the Kotlin Multiplatform open-source community.

Best regards,
Vladimír Tintěra
```
