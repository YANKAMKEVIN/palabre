# Jeu en ligne : les salons privés

Palabre joue en ligne sans compte : un joueur ouvre un salon, reçoit un code de six caractères, et son ami
tape ce code pour le rejoindre. Les coups passent par la base **Firebase Realtime Database** du projet
`kevfamille`, que l'appli lit et écrit par son interface REST (aucun SDK, aucune dépendance Google dans l'APK).

## Ce que Kevin doit faire une fois

Tant que cette étape n'est pas faite, l'écran « En ligne » répond « Le salon a refusé la demande » : le reste
de l'appli (contre le téléphone, à deux) fonctionne normalement.

1. Ouvrir la [console Firebase](https://console.firebase.google.com/), projet **kevfamille**.
2. Menu **Créer > Realtime Database**, onglet **Règles**.
3. Dans l'objet `"rules"`, à côté des entrées existantes (`foyer`, `panier`…), ajouter l'entrée `"palabre"`
   copiée telle quelle depuis [regles-firebase.json](regles-firebase.json). Ne rien retirer de ce qui existe.
4. Cliquer **Publier**.

Aucune clé, aucun secret : l'adresse de la base est publique par nature, ce sont les règles qui la protègent.

## Ce que les règles garantissent

| Règle | Effet |
| --- | --- |
| Lecture seulement salon par salon | Personne ne peut lister les salons : il faut connaître le code. |
| Un salon ne se crée qu'une fois | Un code déjà pris ne peut pas être écrasé. |
| `invite` écrit une seule fois | Le salon est plein dès que le premier ami s'assoit. |
| `coups/<n>` écrit une seule fois | Un coup publié ne peut plus être modifié ni effacé : la partie est vérifiable. |
| Formes et longueurs validées | Rien d'autre qu'une partie de Palabre ne peut être stocké là. |

## Hasard vérifiable

Le seul tirage au sort d'une partie en ligne est le joueur qui commence (`premier`), écrit dans le salon à sa
création, avant que l'ami n'arrive. Ensuite tout est déterministe : chaque téléphone rejoue la liste des coups
du salon avec le même moteur de règles et refuse un coup illégal. Aucun des deux joueurs ne peut donc tricher
sur une règle ni réécrire un coup.

## Format d'un salon

Chemin : `palabre/salons/<CODE>` (alphabet sans O, 0, I ni 1, facile à dicter).

| Champ | Écrit par | Contenu |
| --- | --- | --- |
| `jeu` | l'hôte, à la création | `awale` ou `dames` |
| `hote` | l'hôte, à la création | son prénom (16 caractères au plus) |
| `premier` | l'hôte, à la création | siège qui commence : `0` (hôte) ou `1` (invité) |
| `invite` | l'invité | son prénom |
| `coups/<n>` | le joueur dont c'est le tour | notation du coup numéro `n` |
| `abandon` | le joueur qui abandonne | son siège |

L'appli interroge le salon toutes les 1,5 seconde pendant une partie : c'est suffisant pour un jeu au tour par
tour, et cela marche sur tous les réseaux mobiles.

## Limites connues

- Les salons terminés restent dans la base (un salon pèse moins d'un kilo-octet). Un ménage périodique pourra
  être ajouté si le volume le demande.
- Pour changer de serveur, modifier `OnlineConfig.DATABASE_URL` ; une adresse vide ferme le jeu en ligne.
