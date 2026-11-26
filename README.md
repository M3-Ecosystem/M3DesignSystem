# M3 Design System

Bibliothèque Android native de composants et de règles visuelles partagées pour les applications de la famille M3.

**État :** fondation évolutive — version de développement 0.3.0.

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

Chaque thème accepte un `accentColor` facultatif. Cette surcharge ne remplace que les rôles primaires ; les fonds, surfaces et couleurs secondaires restent propres au thème sélectionné.

## Composants

- Boutons pleins et contour
- Cartes et cartes extensibles animées
- Dialogues adaptés à chaque identité
- Champs de texte
- Barre supérieure
- Barre de navigation inférieure
- Chips de sélection
- Bannières de contenu
- Transition de visibilité réutilisable

## Mouvement

Les objets `M3Motion` et `ReadYouMotion` exposent des durées et courbes d'interpolation distinctes. Les composants animés sélectionnent automatiquement les paramètres correspondant au thème actif.

## Principes d'implémentation

- Palette M3 originale préservée.
- Thèmes clair/sombre séparés pour chaque identité.
- Pas de dépendance aux modules RSS, base de données ou préférences de ReadYou.
- Pas de code Kotlin GPL-3.0 copié depuis ReadYou dans cette bibliothèque.
- Typographie basée sur la police système pour le moment ; aucune police tierce n'est embarquée.
- Les composants héritent du thème Compose actif.
- Les destinations de navigation et le contenu métier restent sous le contrôle de chaque application.

## Compatibilité initiale

- Android `minSdk 30`, `compileSdk 36`.
- Kotlin 2.2.21, Jetpack Compose et Material 3.
- Java 17.

La compilation doit être validée par Android Gradle Plugin et GitHub Actions avant de considérer cette version comme stable.

## Licence

Aucune licence open source n'est définie pour M3 Design System à ce stade. Choisir une licence avant toute publication publique.
