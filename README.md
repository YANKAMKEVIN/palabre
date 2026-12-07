# Palabre

Les jeux de plateau de chez nous dans une seule appli : **awalé** et **dames**, contre le téléphone (quatre
niveaux), à deux sur le même écran, ou en ligne avec un ami par un simple code de salon. Sans compte, sans
publicité, hasard vérifiable.

Appli native **Kotlin Multiplatform + Compose Multiplatform** : Android (APK publié à chaque fusion dans `main`)
et iOS (compilée et lancée sur simulateur par la CI).

## Installer sur Android

Dernière version : <https://github.com/YANKAMKEVIN/palabre/releases/latest/download/palabre.apk>
(le dépôt étant privé, il faut être connecté à GitHub pour télécharger).

## Architecture

| Module | Rôle | Dépend de |
| --- | --- | --- |
| `kit:core`, `kit:ui` | Socle commun aux jeux de Kevin : sauvegarde versionnée, pile de navigation, services du téléphone | rien |
| `core` | Kotlin pur. `domain` : règles (awalé, dames), adversaire (alpha-bêta), partie rejouable, cas d'usage. `data` : sauvegarde, salons en ligne | `kit:core` |
| `presentation` | Kotlin pur. La logique de chaque écran (qui joue, pause, fin, salon), testée sans interface | `core` |
| `composeApp` | L'interface partagée : thème, composants, écrans, plateaux dessinés | `presentation`, `kit:ui` |
| `androidApp`, `iosApp` | Coquilles de plateforme | `composeApp` |

Un jeu s'ajoute en trois pièces : ses règles (`BoardGame`), la traduction de son plateau en gestes
(`BoardAdapter`) et le dessin du plateau. Tout le reste (tours, adversaire, pause, fin, en ligne, sauvegarde) est commun.

## Identité visuelle : « Natte tressée et cauris »

Tous les jeux se jouent sur une même natte de paille tressée en chevrons, bordée d'une bande violette cousue,
à l'ombre de l'arbre à palabre (le feuillage bouge doucement ; immobile si le système demande moins
d'animations). Les jeux sont des plateaux de bois posés dessus, les scores se comptent en cauris, le bouton
principal est une bande de natte teinte à l'orange (« S’asseoir »), les autres des plaquettes de bois.
Couleurs : `core/.../style/NattePalette.kt` (contrastes testés) ; dessin : `composeApp/.../ui/natte/` ;
titre en Baloo Bhai 2 (`composeResources/font`, licence OFL dans `composeApp/licences/`).

## Commandes

```bash
./gradlew ktlintCheck detekt                                    # style et analyse statique
./gradlew :core:jvmTest :presentation:jvmTest koverVerify       # moteurs, données, logique d'écran (couverture ≥ 90 %)
./gradlew :composeApp:desktopTest                               # parcours complets de l'interface, sur le bureau
./gradlew :composeApp:run                                       # l'appli dans une fenêtre de bureau
./gradlew :androidApp:assembleDebug                             # APK de développement
```

Les modules d'interface demandent le SDK Android (`ANDROID_HOME` ou `local.properties`) ; sans lui, seuls les
modules en Kotlin pur sont inclus.

## Qualité

- **Tests** : règles des deux jeux, adversaire, sauvegarde (corruptions comprises), salons en ligne (serveur
  simulé), logique de chaque écran, et six parcours d'interface joués au doigt de bout en bout. Sur Android,
  un parcours instrumenté sur émulateur avec captures d'écran.
- **Garde-fous d'ergonomie automatisés** : bouton principal sous le pouce et assez grand, cibles tactiles d'au
  moins 44 dp, contrastes WCAG de la palette, camps distincts sans la couleur, un seul toucher entre l'accueil
  et le plateau, temps jusqu'au premier geste, taille de l'APK.
- **Sauvegarde versionnée** : une partie quittée est toujours gardée, jamais écrasée sans confirmation.
- **CI bloquante** : rien n'est publié si une étape échoue.

Captures d'écran sans téléphone : `ScreenCapturesTest` (bureau) rend l'accueil, les règles, le salon, les
réglages, une partie d'awalé, la pause, le bilan et le damier en téléphone debout (390 × 844 dp, densité 2),
couché et sur ordinateur, dans `composeApp/build/reports/captures`. Quand seuls les journaux de la CI sont
lisibles, lancer le travail « Captures dans le journal » (CI lancée à la main avec `captures` = vrai ; les
autres travaux ne partent pas), puis reconstruire les images :

```bash
gh api -X POST repos/yankamkevin/palabre/actions/workflows/ci.yml/dispatches -f ref=<branche> -F 'inputs[captures]=true'
gh api repos/yankamkevin/palabre/actions/jobs/<id>/logs > journal.txt
python3 outils/captures-du-journal.py journal.txt captures/
```

## Jeu en ligne

Voir [docs/EN-LIGNE.md](docs/EN-LIGNE.md) : fonctionnement des salons et l'unique réglage à faire côté Firebase.

## Signature de l'APK

La CI signe l'APK avec la clé de Kevin si les secrets du dépôt `ANDROID_KEYSTORE_BASE64` et
`ANDROID_KEYSTORE_PASSWORD` existent (les mêmes que pour KevAwalé). Sans eux, l'APK est signé avec une clé de
debug jetable : il s'installe, mais chaque nouvelle version demande de désinstaller la précédente.

## Icône

L'emblème (l'arbre à palabres, dont le feuillage est fait de cases d'awalé) est dessiné par
`outils/embleme.py` ; `outils/exporter_icones.py` régénère toutes les tailles Android et iOS.
