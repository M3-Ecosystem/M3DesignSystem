# Avis de licence

M3DesignSystem intègre du code de **ReadYou** (https://github.com/Ashinch/ReadYou, copie de travail : Draymondo/M3ReadYou-),
sous licence **GNU GPL v3.0**. L'ensemble de ce dépôt est donc distribué sous GPL-3.0 (voir `LICENSE`).

Fichiers repris de ReadYou, adaptés (paquets renommés, dépendances applicatives remplacées) :
- `theme/palette/**` : génération des palettes tonales (ZCAM), schémas de couleurs clair/sombre/AMOLED.
  Les en-têtes d'origine mentionnent Kyant0 (MusicYou, 2021) et Ashinch ; ils sont conservés. Vérifie la licence de MusicYou si tu publies.
- `motion/**` : transitions d'axe partagé (en-tête Apache-2.0, SOUP 2021, conservé).
- `readyou/**` : Banner, RYSelectionChip, RYExtensibleVisibility, RYDialog, RYSwitch, Tips, BlockButton, BlockRadioButton.
- `theme/ReadYouFonts.kt` et `res/font/google_sans_flex.ttf` : définitions de polices reprises de ReadYou ; le fichier de police a sa propre licence (à vérifier).

Fichiers écrits pour ce projet à partir de valeurs observées dans ReadYou : `M3FilterBar`, `M3ListDetail`, `M3*` (enveloppes).
