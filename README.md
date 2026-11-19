# M3 Design System

Bibliothèque Android native de composants et de règles visuelles partagées pour les applications de la famille M3.

**État :** fondation initiale — version `0.1.0`.

## Objectifs

- Centraliser les règles visuelles communes.
- Préserver la palette et les choix initiaux de `Tokens.kt`.
- Fournir un thème Compose cohérent, clair et sombre.
- Réutiliser les mêmes composants dans plusieurs applications Android.
- Permettre aux applications de personnaliser leur couleur d'accent sans dupliquer toute la bibliothèque.

## Structure

```text
M3DesignSystem/
├── m3-design-system/       # Bibliothèque Android réutilisable
│   └── src/main/java/com/m3/designsystem/
│       ├── components/     # Boutons, cartes, champs, dialogues, top bar
│       └── theme/          # Tokens, thème, typographie, dimensions, motion
└── demo/                   # Application de démonstration
```

Le projet utilise un seul module de bibliothèque pour rester simple à maintenir. Le module `demo` sert à visualiser et tester les composants.

## Base visuelle préservée

Le fichier source transmis a été utilisé comme référence. Les palettes clair/sombre, les formes, espacements et opacités d'origine sont conservés. Les nouveaux tokens (typographie, dimensions, mouvement et quelques couleurs de rôle complémentaires) sont des propositions d'extension, identifiées dans le code comme telles.

## Utilisation

```kotlin
M3Theme(darkTheme = isSystemInDarkTheme()) {
    M3Button(text = "Créer une note", onClick = { /* action */ })
}
```

Pour personnaliser l'accent :

```kotlin
M3Theme(darkTheme = isSystemInDarkTheme(), accentColor = Color(0xFF39FF14)) {
    // UI de l'application
}
```

## Compatibilité initiale

- Android `minSdk 30`, `compileSdk 36`.
- Kotlin 2.2.21, Jetpack Compose et Material 3.
- Gradle Android plugin 8.13.2.

Ces versions constituent une base initiale et devront être validées dans Android Studio.

## Licence

Aucune licence open source n'est définie dans cette première version. Choisir une licence avant toute publication publique.
