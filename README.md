<p align="center">
  <img src="./docs/images/palette-m3.png" width="480" alt="Palette M3 : sauge, bleu marine, crème, indigo">
</p>

<h1 align="center">M3 Design System</h1>

<p align="center">
  Français · <a href="#english">English</a>
</p>

---

## Français

M3 Design System est une bibliothèque Android de composants et de règles visuelles partagés par les applications de la famille M3. Elle est écrite en Kotlin avec Jetpack Compose et Material 3. Un module `demo` présente tous les composants.

### Deux identités visuelles

- **`ReadYouTheme`** : identité inspirée de ReadYou, avec palettes générées comme dans ReadYou (palettes tonales ZCAM), surfaces douces, formes généreuses et mouvement expressif.
- **`M3OriginalTheme`** : palette historique M3, conservée séparément, sans modification de ses valeurs d'origine.

Chaque application choisit son thème. Les composants utilisent les couleurs, formes, typographies et transitions du thème actif et ne mélangent pas les deux identités. L'ancien `M3Theme` reste disponible comme alias de `M3OriginalTheme`.

```kotlin
ReadYouTheme(darkTheme = isSystemInDarkTheme()) {
    M3Button(text = "Créer une note", onClick = { })
}
```

Chaque thème accepte un `accentColor` facultatif, qui ne remplace que les rôles primaires. Les fonds, surfaces et couleurs secondaires restent ceux du thème.

### Palette M3

La palette **M3** (`ReadYouPalette.M3`, position 0, par défaut) reprend les couleurs de l'icône des applications M3 :

| Rôle | Couleur |
|---|---|
| Surfaces | vert sauge `#B2C3B0` |
| Primaire | bleu marine `#22304C` |
| Secondaire | crème `#EBE8D5` |
| Tertiaire | indigo `#5151E6` |

Les autres palettes suivent : bleu, rose, violet, jaune, personnalisée, puis **Material You** (couleurs du système, Android 12 et plus, `ReadYouPalette.SYSTEM`). Le choix « Auto / Clair / Sombre » ne concerne que le mode clair ou sombre. Les jeux de couleurs M3 sont fixes, clairs et sombres, et leur contraste est vérifié par des tests unitaires. Une option AMOLED est disponible.

`M3AdaptiveTheme` active les couleurs dynamiques d'Android 12 avec `dynamicColor = true`, ce qui est désactivé par défaut pour garder les palettes stables.

### Composants

- **Actions :** boutons pleins et contour, boutons blocs (`M3BlockButton`, `M3BlockRadioGroup`), interrupteur (`M3Switch`), bouton flottant étendu (`M3ExtendedFab`).
- **Cartes et surfaces :** cartes et cartes extensibles animées, cartes sélectionnables, surfaces standard, tonales et élevées (`M3Surface`), bannières, bloc d'aide (`M3Tips`).
- **Saisie :** champs de texte, champ de recherche (`M3SearchField`), sélecteur segmenté, chips de sélection.
- **Navigation :** barre supérieure et grande barre supérieure, barre de navigation inférieure, barre de filtres du bas (`M3FilterBar`), disposition liste et détail adaptative (`M3ListDetail`), transitions d'axe partagé (`M3SharedAxis`).
- **Fenêtres :** dialogues (`M3Dialog`, `M3RadioDialog`), feuilles modales inférieures, menus déroulants.
- **Listes et réglages :** éléments de liste (`M3FeedItem`, `M3ArticleItem`), éléments de réglage (`M3SettingItem`, `M3SwitchSettingItem`, `M3SectionHeader`), sélecteur de palette (`M3PalettePicker`), ligne de filtre par date (`M3DateFilterRow`).
- **Divers :** transition de visibilité réutilisable (`M3AnimatedVisibility`).

**Réglages d'apparence partagés** par toutes les applications M3 (mode Auto, Clair ou Sombre, et pastilles de palettes) : `M3AppearanceSettingsCard`, `M3AppearanceSettingsSheet` et `M3AppearanceSettingsContent`, avec `m3IsDark(choix)` pour le mode effectif et `M3AppearanceStore(context, "nom_des_préférences")` pour mémoriser le choix.

```kotlin
val store = M3AppearanceStore(applicationContext, "m3_monapp")
M3AdaptiveTheme(darkTheme = m3IsDark(darkChoice), readYouThemeIndex = themeIndex) { … }
```

Les mesures de certains composants (`M3FilterBar`, `M3SearchField`, `M3LargeTopBar`…) viennent de maquettes Figma et n'ont pas toutes été vérifiées à l'écran.

### Accessibilité et mouvement

- Les composants de sélection reposent sur les composants Material 3 natifs.
- Les cartes extensibles exposent leur état développé ou réduit aux services d'accessibilité, et les icônes décoratives ne sont pas annoncées deux fois.
- `ReadYouTheme` active `MotionScheme.expressive()` (ressorts), que les composants animés utilisent ; `M3Motion` garde les durées et courbes de l'identité M3 d'origine.
- La typographie Google Sans Flex est embarquée et appliquée par `ReadYouTheme`. `readYouFontFamily` permet d'en passer une autre à `M3AdaptiveTheme`.

### Utiliser le design system dans une application

Le design system s'ajoute comme **sous-module Git épinglé sur un tag** :

```bash
git submodule add https://github.com/M3-Ecosystem/M3DesignSystem.git M3DesignSystem
cd M3DesignSystem && git checkout v0.6.1 && cd ..
```

Puis dans `settings.gradle.kts` et dans le module de l'application :

```kotlin
include(":m3-design-system")
project(":m3-design-system").projectDir = file("M3DesignSystem/m3-design-system")
```

```kotlin
dependencies {
    implementation(project(":m3-design-system"))
}
```

Pour cloner une application qui l'utilise : `git clone --recurse-submodules`. Pour changer de version : `git -C M3DesignSystem fetch --tags && git -C M3DesignSystem checkout <tag>`, puis commiter le sous-module. Les applications [M3Calculatrice](https://github.com/M3-Ecosystem/M3Calculatrice), [M3Notes](https://github.com/M3-Ecosystem/M3Notes-Android-) et [M3 Charge Monitor](https://github.com/M3-Ecosystem/M3ChargeMonitor) l'utilisent ainsi.

### Application de démonstration

Chaque push sur `main` publie un APK de démonstration dans une release `demo-v<tag>-b<build>`, marquée « pre-release ». Chaque tag `v*` publie une release du design system avec le même APK : `M3DesignSystem-demo-v<version>.apk`. Ouvrir la page des [Releases](../../releases), télécharger l'APK et l'installer, en autorisant l'installation depuis cette source si Android le demande. Android 11 ou plus est nécessaire.

Le sélecteur de palette de la démonstration correspond à l'index du thème ReadYou (6 = Material You). Tous les APK sont signés avec la même clé : une nouvelle version s'installe par-dessus la précédente.

### Compiler

Prérequis : JDK 17, SDK Android 36 et Gradle 8.13.

```bash
gradle :m3-design-system:compileDebugKotlin :demo:compileDebugKotlin
gradle :m3-design-system:testDebugUnitTest
gradle :demo:assembleDebug
```

L'intégration continue (`.github/workflows/android-library.yml`) compile et teste à chaque push et pull request. Elle construit et publie l'APK de démonstration à chaque push sur `main` et pour chaque tag `v*`. Elle lit la clé de signature dans les secrets GitHub `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` et `KEY_PASSWORD`.

**Compatibilité :** Android `minSdk 30` et `compileSdk 36`, Kotlin 2.2.21, Jetpack Compose avec Material 3, Java 17.

### Principes d'implémentation

- Palette M3 d'origine préservée, thèmes clair et sombre séparés pour chaque identité.
- Pas de dépendance aux modules RSS, base de données ou préférences de ReadYou.
- Les composants héritent du thème Compose actif.
- Les destinations de navigation et le contenu métier restent sous le contrôle de chaque application.

### Reprises de ReadYou

Du code de ReadYou est repris dans `ReadYouTheme` : génération des palettes (`themeIndex` de 0 à 6 : M3, bleu, rose, violet, jaune, personnalisé, Material You), les composants Banner, RYSelectionChip, RYExtensibleVisibility, RYSwitch, Tips, BlockButton (package `com.m3.designsystem.readyou`) et les transitions d'axe partagé (package `motion`).

Ne sont pas repris : BottomDrawer (dépend de `androidx.compose.material`, déprécié), les champs de texte RYTextField et la FilterBar d'origine, liée au modèle de données de ReadYou. `M3FilterBar` en est une version générique.

### Limites connues

- Interface de la démonstration en français uniquement.
- Les APK de démonstration ne servent qu'à voir les composants.
- Avant toute publication hors usage personnel, vérifier la licence de la police Google Sans Flex et du code MusicYou.

### Crédits et licence

M3 Design System reprend du code de [ReadYou](https://github.com/Ashinch/ReadYou), sous GPL-3.0. Il est donc distribué sous licence [GNU GPLv3](LICENSE). Les crédits détaillés sont dans [NOTICE.md](NOTICE.md).

---

<a id="english"></a>

## English

M3 Design System is an Android library of components and visual rules shared by the apps of the M3 family. It is written in Kotlin with Jetpack Compose and Material 3. A `demo` module shows every component.

### Two visual identities

- **`ReadYouTheme`**: an identity inspired by ReadYou, with palettes generated as in ReadYou (ZCAM tonal palettes), soft surfaces, generous shapes and expressive motion.
- **`M3OriginalTheme`**: the historical M3 palette, kept separate, with its original values unchanged.

Each app picks its theme. Components use the active theme's colors, shapes, typography and transitions and never mix the two identities. The former `M3Theme` remains available as an alias of `M3OriginalTheme`.

```kotlin
ReadYouTheme(darkTheme = isSystemInDarkTheme()) {
    M3Button(text = "Create a note", onClick = { })
}
```

Each theme accepts an optional `accentColor`, which only replaces the primary roles. Backgrounds, surfaces and secondary colors stay those of the theme.

### M3 palette

The **M3** palette (`ReadYouPalette.M3`, position 0, default) takes the colors of the M3 apps' icon:

| Role | Color |
|---|---|
| Surfaces | sage green `#B2C3B0` |
| Primary | navy blue `#22304C` |
| Secondary | cream `#EBE8D5` |
| Tertiary | indigo `#5151E6` |

The other palettes follow: blue, pink, purple, yellow, custom, then **Material You** (system colors, Android 12 and later, `ReadYouPalette.SYSTEM`). The "Auto / Light / Dark" choice only concerns light or dark mode. The M3 color sets are fixed, light and dark, and their contrast is checked by unit tests. An AMOLED option is available.

`M3AdaptiveTheme` turns on Android 12 dynamic colors with `dynamicColor = true`, which is off by default to keep the palettes stable.

### Components

- **Actions:** filled and outlined buttons, block buttons (`M3BlockButton`, `M3BlockRadioGroup`), switch (`M3Switch`), extended floating button (`M3ExtendedFab`).
- **Cards and surfaces:** cards and animated expandable cards, selectable cards, standard, tonal and elevated surfaces (`M3Surface`), banners, help block (`M3Tips`).
- **Input:** text fields, search field (`M3SearchField`), segmented selector, selection chips.
- **Navigation:** top bar and large top bar, bottom navigation bar, bottom filter bar (`M3FilterBar`), adaptive list and detail layout (`M3ListDetail`), shared axis transitions (`M3SharedAxis`).
- **Windows:** dialogs (`M3Dialog`, `M3RadioDialog`), bottom modal sheets, dropdown menus.
- **Lists and settings:** list items (`M3FeedItem`, `M3ArticleItem`), setting items (`M3SettingItem`, `M3SwitchSettingItem`, `M3SectionHeader`), palette picker (`M3PalettePicker`), date filter row (`M3DateFilterRow`).
- **Other:** reusable visibility transition (`M3AnimatedVisibility`).

**Appearance settings shared** by all M3 apps (Auto, Light or Dark mode, and palette swatches): `M3AppearanceSettingsCard`, `M3AppearanceSettingsSheet` and `M3AppearanceSettingsContent`, with `m3IsDark(choice)` for the effective mode and `M3AppearanceStore(context, "preferences_name")` to remember the choice.

```kotlin
val store = M3AppearanceStore(applicationContext, "m3_myapp")
M3AdaptiveTheme(darkTheme = m3IsDark(darkChoice), readYouThemeIndex = themeIndex) { … }
```

The measurements of some components (`M3FilterBar`, `M3SearchField`, `M3LargeTopBar`…) come from Figma mockups and have not all been checked on screen.

### Accessibility and motion

- Selection components rely on the native Material 3 components.
- Expandable cards expose their expanded or collapsed state to accessibility services, and decorative icons are not announced twice.
- `ReadYouTheme` turns on `MotionScheme.expressive()` (springs), which animated components use; `M3Motion` keeps the durations and curves of the original M3 identity.
- The Google Sans Flex typeface is bundled and applied by `ReadYouTheme`. `readYouFontFamily` lets you pass another one to `M3AdaptiveTheme`.

### Using the design system in an app

The design system is added as a **Git submodule pinned to a tag**:

```bash
git submodule add https://github.com/M3-Ecosystem/M3DesignSystem.git M3DesignSystem
cd M3DesignSystem && git checkout v0.6.1 && cd ..
```

Then in `settings.gradle.kts` and in the app module:

```kotlin
include(":m3-design-system")
project(":m3-design-system").projectDir = file("M3DesignSystem/m3-design-system")
```

```kotlin
dependencies {
    implementation(project(":m3-design-system"))
}
```

To clone an app that uses it: `git clone --recurse-submodules`. To change version: `git -C M3DesignSystem fetch --tags && git -C M3DesignSystem checkout <tag>`, then commit the submodule. The apps [M3Calculatrice](https://github.com/M3-Ecosystem/M3Calculatrice), [M3Notes](https://github.com/M3-Ecosystem/M3Notes-Android-) and [M3 Charge Monitor](https://github.com/M3-Ecosystem/M3ChargeMonitor) use it this way.

### Demo app

Every push to `main` publishes a demo APK in a `demo-v<tag>-b<build>` release, marked "pre-release". Every `v*` tag publishes a design system release with the same APK: `M3DesignSystem-demo-v<version>.apk`. Open the [Releases](../../releases) page, download the APK and install it, allowing installs from this source if Android asks. Android 11 or newer is required.

The demo's palette picker matches the ReadYou theme index (6 = Material You). All APKs are signed with the same key: a new version installs over the previous one.

### Building

Requirements: JDK 17, Android SDK 36 and Gradle 8.13.

```bash
gradle :m3-design-system:compileDebugKotlin :demo:compileDebugKotlin
gradle :m3-design-system:testDebugUnitTest
gradle :demo:assembleDebug
```

Continuous integration (`.github/workflows/android-library.yml`) builds and tests every push and pull request. It builds and publishes the demo APK on every push to `main` and for every `v*` tag. It reads the signing key from the GitHub secrets `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD`.

**Compatibility:** Android `minSdk 30` and `compileSdk 36`, Kotlin 2.2.21, Jetpack Compose with Material 3, Java 17.

### Implementation principles

- Original M3 palette preserved, separate light and dark themes for each identity.
- No dependency on ReadYou's RSS, database or preferences modules.
- Components inherit the active Compose theme.
- Navigation destinations and business content stay under each app's control.

### Code taken from ReadYou

Code from ReadYou is used in `ReadYouTheme`: palette generation (`themeIndex` from 0 to 6: M3, blue, pink, purple, yellow, custom, Material You), the Banner, RYSelectionChip, RYExtensibleVisibility, RYSwitch, Tips and BlockButton components (package `com.m3.designsystem.readyou`) and the shared axis transitions (package `motion`).

Not taken: BottomDrawer (depends on the deprecated `androidx.compose.material`), the RYTextField text fields and the original FilterBar, tied to ReadYou's data model. `M3FilterBar` is a generic version of it.

### Known limitations

- The demo's interface is in French only.
- The demo APKs are only for looking at the components.
- Before any release beyond personal use, check the license of the Google Sans Flex typeface and of the MusicYou code.

### Credits and license

M3 Design System reuses code from [ReadYou](https://github.com/Ashinch/ReadYou), under GPL-3.0. It is therefore released under the [GNU GPLv3](LICENSE) license. Detailed credits are in [NOTICE.md](NOTICE.md).
