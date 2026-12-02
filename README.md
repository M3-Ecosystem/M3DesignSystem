# M3 Design System

Bibliothèque Android native de composants et de règles visuelles partagées pour les applications de la famille M3.

**État :** fondation évolutive — version de développement 0.4.0.

## Deux identités visuelles indépendantes

Le Design System expose deux thèmes explicites :

- **ReadYouTheme** : identité inspirée de l'expérience visuelle ReadYou, avec palette vert/ivoire, surfaces douces, formes généreuses et mouvement plus expressif.
- **M3OriginalTheme** : palette historique M3, conservée séparément et sans modification de ses tokens d'origine.

Chaque application choisit son thème. Les composants communs utilisent les couleurs, formes, typographies et transitions du thème actif ; ils ne mélangent pas les deux identités.

L'ancien point d'entrée `M3Theme` reste disponible comme alias de compatibilité vers `M3OriginalTheme`.

## Utilisation

```kotlin
ReadYouTheme(darkTheme = isSystemInDarkTheme()) {
    M3Button(text = "Créer une note", onClick = { })
}
```

Ou pour conserver l'identité M3 historique :

```kotlin
M3OriginalTheme(darkTheme = isSystemInDarkTheme()) {
    M3Button(text = "Créer une note", onClick = { })
}
```

Chaque thème accepte un `accentColor` facultatif. Cette surcharge ne remplace que les rôles primaires (ReadYou : dérivation tonale approchée ; M3 d'origine : comportement historique) ; les fonds, surfaces et couleurs secondaires restent propres au thème sélectionné.

## Composants

- Boutons pleins et contour
- Cartes et cartes extensibles animées
- Dialogues adaptés à chaque identité
- Champs de texte
- Barre supérieure
- Barre de navigation inférieure
- Sélecteur segmenté à choix unique
- Menus déroulants ancrés
- Feuilles modales inférieures
- Surfaces standard, tonales et élevées
- Chips de sélection
- Bannières de contenu
- Transition de visibilité réutilisable
- Barre de filtres du bas (`M3FilterBar`, équivalent FilterBar de ReadYou)
- Disposition liste/détail adaptative (`M3ListDetail`)
- Transitions d'axe partagé (`M3SharedAxis`)
- Interrupteur, boutons blocs, bloc d'aide (`M3Switch`, `M3BlockButton`, `M3BlockRadioGroup`, `M3Tips`)

## Couleurs système et surfaces

`M3AdaptiveTheme` permet d'activer explicitement les couleurs dynamiques Android 12+ avec `dynamicColor = true`. Cette option est désactivée par défaut : les palettes M3 et ReadYou restent donc stables tant que l'application ne demande pas les couleurs système. `M3Surface` expose des variantes standard, tonale et élevée ; les menus, dialogues et feuilles modales adoptent les formes de l'identité active.

## Accessibilité

Les composants de sélection reposent sur les composants Material 3 natifs. Les cartes extensibles exposent leur état développé/réduit aux services d'accessibilité ; les icônes décoratives ne sont pas annoncées deux fois.

## Mouvement

`ReadYouTheme` active `MotionScheme.expressive()` (ressorts) et les composants animés l'utilisent ; `M3Motion` conserve les durées/courbes de l'identité M3 d'origine.

## Principes d'implémentation

- Palette M3 originale préservée.
- Thèmes clair/sombre séparés pour chaque identité.
- Pas de dépendance aux modules RSS, base de données ou préférences de ReadYou.
- Pas de code Kotlin GPL-3.0 copié depuis ReadYou dans cette bibliothèque.
- Typographie : échelle M3 par défaut (comme ReadYou). ReadYou utilise Google Sans Flex, non embarquée ici ; passer `readYouFontFamily` à `M3AdaptiveTheme` pour l'appliquer.
- Les composants héritent du thème Compose actif.
- Les destinations de navigation et le contenu métier restent sous le contrôle de chaque application.

## Compatibilité initiale

- Android `minSdk 30`, `compileSdk 36`.
- Kotlin 2.2.21, Jetpack Compose et Material 3.
- Java 17.

La compilation doit être validée par Android Gradle Plugin et GitHub Actions avant de considérer cette version comme stable.

## Licence

Aucune licence open source n'est définie pour M3 Design System à ce stade. Choisir une licence avant toute publication publique.


## Identité ReadYou : code repris de ReadYou

`ReadYouTheme` n'utilise plus de couleurs figées : il génère les palettes comme ReadYou (palettes tonales ZCAM, `themeIndex` 0..5,
5 = couleurs système/fond d'écran par défaut, option AMOLED), applique Google Sans Flex et `MotionScheme.expressive()`.
`accentColor` est converti en palette tonale complète. Composants repris : Banner, RYSelectionChip, RYExtensibleVisibility, RYSwitch, Tips,
BlockButton (package `com.m3.designsystem.readyou`), et transitions d'axe partagé (package `motion`).
Non repris : BottomDrawer (dépend de `androidx.compose.material` déprécié), champs texte RYTextField, FilterBar d'origine (liée au modèle de données ReadYou ; `M3FilterBar` en est une version générique).

Par défaut, `ReadYouTheme` utilise les couleurs système/fond d'écran (`themeIndex = 5`), comme l'application ReadYou. Le vert du Figma reste disponible : `ReadYouTheme(themeIndex = 4)` (palette personnalisée 3C6A1C).

## Composants issus du Figma (mesures relevées sur captures, non vérifiées à l'écran)

`M3FilterBar` (style `IconLabelHorizontal` par défaut : pilule icône + libellé en majuscules), `M3SearchField`, `M3DateFilterRow`,
`M3FeedItem`, `M3LargeTopBar`, `M3ExtendedFab`, `M3SelectableCard`, et en-tête de groupe de `M3ExpandableCard` (chevron dans un cercle).

Composants issus de l'application réelle : `M3ArticleItem`, `M3PalettePicker`, `M3SettingItem`, `M3SwitchSettingItem`, `M3SectionHeader`.

Réglages d'apparence partagés par toutes les applications M3 (mode Auto / Clair / Sombre et pastilles de palettes nommées, dont Material You) :
`M3AppearanceSettingsCard` (dans la page), `M3AppearanceSettingsSheet` (feuille « Réglages », pour le paysage), `M3AppearanceSettingsContent` (contenu seul),
`m3IsDark(choix)` pour obtenir le mode effectif et `M3AppearanceStore(context, "nom_des_préférences")` pour mémoriser le choix.
Exemple : `val store = M3AppearanceStore(applicationContext, "m3_monapp")`, puis `M3AdaptiveTheme(darkTheme = m3IsDark(darkChoice), readYouThemeIndex = themeIndex) { … }`.

Dialogues : `M3Dialog` (avec icône optionnelle, titre centré), `M3RadioDialog`. Feuille modale ReadYou : poignée 30x4 dp, marge 28 dp, élévation tonale 6 dp.
Le module `demo` présente tous les composants ; sélecteur de palette = index du thème ReadYou (5 = couleurs système).

## Calculatrice pilote (`:calculator`)

Petite application qui utilise M3DesignSystem : `M3AdaptiveTheme` (identité ReadYou), `M3TopBar`, `M3Card`, `M3SegmentedButton`,
`M3AnimatedVisibility`, `M3PalettePicker`. Fonctions : calcul avec priorités, parenthèses, fonctions scientifiques (sin, cos, tan, ln, log, √, x², xʸ, n!, π, e, DEG/RAD), historique conservé entre les lancements, copie du résultat par appui long, disposition adaptée au paysage et aux grands écrans. La logique (`CalculatorEngine`, `CalcModel`, `HistoryCodec`) est en Kotlin pur, testée par
`:calculator:testDebugUnitTest` (79 tests). L'APK est publié par la CI (artefact `m3-calculator-debug-apk`).

### Convertisseur (13 catégories)

Longueur, surface, volume, masse, température, vitesse, puissance, énergie, pression, temps, angle, données et devises.
Chaque catégorie propose toutes ses unités avec recherche et épinglage ; le choix des unités est mémorisé.
Le moteur (`converter/UnitConverter`) travaille en BigDecimal avec les définitions exactes des unités (ex. 1 Mio = 1 048 576 o,
1 gallon US = 3,785411784 L) ; les tests vérifient aussi l'aller-retour de chaque paire d'unités.
Les devises (≈ 50, dont FCFA) utilisent des taux téléchargés (fawazahmed0/currency-api), gardés en cache hors ligne.

### Palette M3 et icône officielle

La palette **M3** (`ReadYouPalette.M3`, position 0, défaut) reprend les couleurs de l'icône des applications M3 :
surfaces vert sauge (`#B2C3B0`), primaire bleu marine (`#22304C`), secondaire crème (`#EBE8D5`), tertiaire indigo (`#5151E6`).
Les autres palettes suivent : bleu, rose, violet, jaune, personnalisé, puis **Material You** (couleurs du système, Android 12+).
Le choix « Auto / Clair / Sombre » de la calculatrice ne concerne que le mode clair/sombre ; Material You se choisit dans les palettes.
L'icône de la calculatrice est une icône adaptative (fond sauge, pictogramme marine, version monochrome pour les icônes thématiques).
