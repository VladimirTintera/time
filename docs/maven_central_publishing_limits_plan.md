# Optimalizace počtu souborů pro Maven Central

Tento plán popisuje kroky ke snížení počtu souborů nahrávaných na Maven Central při vydání verze naší Kotlin Multiplatform (KMP) knihovny. Cílem je minimalizovat footprint naší organizace `eu.tintera` pod novými limity Maven Central (vynucovanými od 11. srpna 2026) a připravit podklady pro žádost o výjimku.

---

## Analýza problému

Knihovna se skládá z **5 modulů**, z nichž každý cílí na **11 platformních cílů** + **1 společný multiplatformní cíl**. To generuje celkem **60 publikací** na jedno vydání.

Při standardním sestavení Gradle generuje pro každou z 60 publikací:
1. **5 hlavních souborů** (`.jar`/`.aar`, `.pom`, `.module`, `-sources.jar`, `-javadoc.jar`).
2. **5 podpisů `.asc`** pro tyto soubory.
3. **20 kontrolních součtů** (`.md5`, `.sha1`, `.sha256`, `.sha512`) pro hlavní soubory.
4. **20 kontrolních součtů** (`.md5`, `.sha1`, `.sha256`, `.sha512`) pro podpisy `.asc`.

Dohromady to dělá **50 souborů na publikaci**, což při 60 publikacích (plus `maven-metadata.xml` a jejich součty) generuje **cca 3 400 až 4 000 souborů na jeden release**. Limit Maven Central je 1 000 souborů na měsíc.

---

## Větev 1: Pouhé technické optimalizace (Snížení na ~1 720 souborů)

Navrhujeme provést dvě technické optimalizace přímo v projektu a následně požádat o navýšení kvóty (výjimku) u Sonatype.

### 1. Globální vypnutí SHA-256 a SHA-512
Maven Central vyžaduje pouze MD5 a SHA-1. SHA-256 a SHA-512 jsou generovány navíc a pro účely publikace jsou nadbytečné.

### 2. Vyloučení kontrolních součtů pro podpisy (`.asc.*`)
Podpisové soubory `.asc` samy o sobě kontrolní součty nevyžadují a Maven Central je nekontroluje. Vyloučíme je z finálního ZIP archivu vytvářeného agregační úlohou pluginu NMCP.

Díky těmto dvěma změnám klesne počet souborů na **cca 1 700 souborů na release (snížení o 60 %)**.

---

## Větev 2: Optimalizace + Odstranění watchOS a tvOS (Snížení na ~920 souborů)

Pokud chceme splnit limit 1 000 souborů na měsíc zcela bez nutnosti žádat o výjimku, můžeme z projektu odebrat cílové platformy **watchOS** a **tvOS**.

Projekt neobsahuje žádný kód specifický pro watchOS ani tvOS (vše běží přes sdílený `appleMain` a `commonMain`), takže odebrání spočívá pouze v smazání definic cílů v Gradle skriptech.

### Matematika po odebrání watchOS a tvOS:
* **Počet publikací:** Klesne z 60 na **40 publikací** na jeden release (5 modulů * 8 cílů: JVM, JS, WasmJS, Android, iOS Arm64, iOS Simulator, macOS Arm64, kotlinMultiplatform).
* **Počet souborů při standardním buildu:** Cca 2 000 souborů.
* **Počet souborů po technických optimalizacích (Větev 1):** Klesne na **cca 920 souborů na release**.
* **Výsledek:** Vejdeme se pod limit 1 000 souborů bez nutnosti komunikace s podporou.

---

## Proposed Changes

### Gradle Configuration (Pro obě větve)

#### [MODIFY] [gradle.properties](file:///Users/vladimirtintera/Develop/time-dev/gradle.properties)
* Přidáme systémovou vlastnost pro vypnutí generování SHA-256 a SHA-512 kontrolních součtů.

```properties
# Disable SHA-256 and SHA-512 checksums generation during publishing
systemProp.org.gradle.internal.publish.checksums.insecure=true
```

#### [MODIFY] [build.gradle.kts](file:///Users/vladimirtintera/Develop/time-dev/build.gradle.kts)
* Nakonfigurujeme agregační ZIP úlohu `nmcpZipAggregation` tak, aby do výsledného archivu nepřidávala kontrolní součty podpisů (`.asc.md5`, `.asc.sha1` atd.).

```kotlin
tasks.named<Zip>("nmcpZipAggregation") {
    exclude("**/*.asc.md5")
    exclude("**/*.asc.sha1")
    exclude("**/*.asc.sha256")
    exclude("**/*.asc.sha512")
}
```

---

### Odstranění watchOS a tvOS cílů (Pouze pro Větev 2)

Pro odebrání těchto platforem smažeme následující řádky v build skriptech všech 5 modulů:
* `locale/build.gradle.kts`
* `time/core/build.gradle.kts`
* `time/core-context/build.gradle.kts`
* `time/format/build.gradle.kts`
* `time/format-context/build.gradle.kts`

#### [MODIFY] `[module]/build.gradle.kts`
```diff
 kotlin {
     jvmToolchain(11)
     ...
     iosArm64()
     iosSimulatorArm64()
 
-    watchosArm64()
-    watchosSimulatorArm64()
-
     macosArm64()
-
-    tvosArm64()
-    tvosSimulatorArm64()
 
     js {
         browser()
     }
```

---

## Postup pro získání výjimky (Sonatype Exemption - Pouze pro Větev 1)

Pokud se rozhodneme zachovat watchOS a tvOS, zažádáme u Sonatype o navýšení limitů pro namespace `eu.tintera`.

### Návrh textu žádosti (E-mail na `central-support@sonatype.com`)

```text
Subject: Limit Exemption Request for Namespace: eu.tintera

Dear Maven Central Support Team,

We are writing to request an exemption and quota increase for our organization/namespace "eu.tintera" regarding the new monthly publishing limits (File Count and Release Size).

Our project is a community open-source Kotlin Multiplatform (KMP) library (https://github.com/VladimirTintera/time). Due to the architecture of Kotlin Multiplatform, we publish 5 modules, and each module targets 11 native and desktop platforms (including JVM, JS, WasmJS, Android, iOS, macOS, tvOS, and watchOS) plus the standard multiplatform metadata targets.

This naturally results in 60 separate publication targets per release. We have already optimized our build to:
1. Disable unnecessary SHA-256 and SHA-512 checksum uploads.
2. Remove redundant checksums of signature files (.asc.md5, .asc.sha1).

Despite these optimizations, a single release still produces approximately 1,700 files. To support our future monthly releases, we would like to request an increase of our monthly File Count limit to 5,000 files and our monthly Release Size limit to 250 MB.

Thank you very much for supporting the Kotlin Multiplatform open-source community.

Best regards,
[Your Name]
```

---

## Verification Plan

### Automated Verification

Pro ověření provedeme lokální sestavení a zkontrolujeme, zda se vygenerovaly soubory ve správném počtu a formátu:

1. **Vyčištění a lokální publikace:**
   ```bash
   rm -rf build/local-repo
   ./gradlew publishAllPublicationsToLocalRepoRepository -Pversion=1.0.4-SNAPSHOT --no-build-cache
   ```
2. **Kontrola nepřítomnosti SHA-256/SHA-512:**
   Ověříme, že v `build/local-repo` neexistují `.sha256` ani `.sha512` soubory.
3. **Kontrola výsledného agregačního ZIPu:**
   Spustíme agregační úlohu a zkontrolujeme obsah vygenerovaného ZIP souboru:
   ```bash
   ./gradlew nmcpZipAggregation
   unzip -l build/nmcp/zip/aggregation.zip | grep -E "\.asc\.(md5|sha1)"
   ```
   *Očekávaný výsledek:* Příkaz `unzip -l` by neměl vrátit žádné soubory končící na `.asc.md5` nebo `.asc.sha1`.
