# Analyseur lexical du langage RECETTE

Analyseur lexical écrit en Java pour **RECETTE**, un mini-langage de gestion d'ingrédients en cuisine.
Il lit un programme `.rec`, le découpe en **tokens** (mots-clés, identificateurs, constantes, opérateurs, séparateurs), ignore les espaces et les commentaires `#`, et signale les erreurs lexicales avec leur ligne et leur colonne.

## Contenu du projet

| Fichier | Rôle |
|---|---|
| `TypeToken.java` | Énumération des types de tokens |
| `Token.java` | Un token : type, lexème, ligne, colonne |
| `AnalyseurLexical.java` | L'analyseur : découpe le texte en tokens |
| `Main.java` | Programme principal : lit le fichier et affiche les tokens |
| `gateau.rec` | Programme de test **correct** |
| `erreurs.rec` | Programme de test **avec des erreurs lexicales** |

## Compilation et exécution

Placez-vous dans le dossier qui contient les fichiers (par exemple `src`), puis :

```bash
javac *.java
```

Il suffit ensuite d'exécuter la classe `Main` en lui donnant le fichier à analyser :

```bash
java Main gateau.rec     # programme correct
java Main erreurs.rec    # pour voir comment l'analyseur réagit aux erreurs
```

> `javac Main.java` fonctionne aussi : Java compile automatiquement les autres classes utilisées par `Main`, à condition qu'elles soient dans le même dossier.

## Exemple 1 : programme correct

Fichier `gateau.rec` :

```
INGREDIENT farine QTE 500;
INGREDIENT sucre QTE 200;
INGREDIENT lait QTE 1000;
AJOUTER(farine, 250);
RETIRER(sucre, 50 + 25);
VERSER(lait, farine, (100 + 50) * 2);
AJOUTER(sucre, (QUANTITE(farine) + (100 * 2)) / 2);
RETIRER(lait, QUANTITE(lait) - 10 * 2.5);
AFFICHER(QUANTITE(farine));
AFFICHER(QUANTITE(sucre));
```

Commande et résultat :

```
$ java Main gateau.rec
LIGNE COL   TYPE            LEXEME
------------------------------------------
1     1     MC_INGREDIENT   INGREDIENT
1     12    IDF             farine
1     19    MC_QTE          QTE
1     23    CST_ENTIER      500
1     26    PT_VIRGULE      ;
2     1     MC_INGREDIENT   INGREDIENT
2     12    IDF             sucre
2     18    MC_QTE          QTE
2     22    CST_ENTIER      200
2     25    PT_VIRGULE      ;
3     1     MC_INGREDIENT   INGREDIENT
3     12    IDF             lait
3     17    MC_QTE          QTE
3     21    CST_ENTIER      1000
3     25    PT_VIRGULE      ;
4     1     MC_AJOUTER      AJOUTER
4     8     PAR_OUVRANTE    (
4     9     IDF             farine
4     15    VIRGULE         ,
4     17    CST_ENTIER      250
4     20    PAR_FERMANTE    )
4     21    PT_VIRGULE      ;
5     1     MC_RETIRER      RETIRER
5     8     PAR_OUVRANTE    (
5     9     IDF             sucre
5     14    VIRGULE         ,
5     16    CST_ENTIER      50
5     19    OP_PLUS         +
5     21    CST_ENTIER      25
5     23    PAR_FERMANTE    )
5     24    PT_VIRGULE      ;
6     1     MC_VERSER       VERSER
6     7     PAR_OUVRANTE    (
6     8     IDF             lait
6     12    VIRGULE         ,
6     14    IDF             farine
6     20    VIRGULE         ,
6     22    PAR_OUVRANTE    (
6     23    CST_ENTIER      100
6     27    OP_PLUS         +
6     29    CST_ENTIER      50
6     31    PAR_FERMANTE    )
6     33    OP_FOIS         *
6     35    CST_ENTIER      2
6     36    PAR_FERMANTE    )
6     37    PT_VIRGULE      ;
7     1     MC_AJOUTER      AJOUTER
7     8     PAR_OUVRANTE    (
7     9     IDF             sucre
7     14    VIRGULE         ,
7     16    PAR_OUVRANTE    (
7     17    MC_QUANTITE     QUANTITE
7     25    PAR_OUVRANTE    (
7     26    IDF             farine
7     32    PAR_FERMANTE    )
7     34    OP_PLUS         +
7     36    PAR_OUVRANTE    (
7     37    CST_ENTIER      100
7     41    OP_FOIS         *
7     43    CST_ENTIER      2
7     44    PAR_FERMANTE    )
7     45    PAR_FERMANTE    )
7     47    OP_DIVISER      /
7     49    CST_ENTIER      2
7     50    PAR_FERMANTE    )
7     51    PT_VIRGULE      ;
8     1     MC_RETIRER      RETIRER
8     8     PAR_OUVRANTE    (
8     9     IDF             lait
8     13    VIRGULE         ,
8     15    MC_QUANTITE     QUANTITE
8     23    PAR_OUVRANTE    (
8     24    IDF             lait
8     28    PAR_FERMANTE    )
8     30    OP_MOINS        -
8     32    CST_ENTIER      10
8     35    OP_FOIS         *
8     37    CST_REEL        2.5
8     40    PAR_FERMANTE    )
8     41    PT_VIRGULE      ;
9     1     MC_AFFICHER     AFFICHER
9     9     PAR_OUVRANTE    (
9     10    MC_QUANTITE     QUANTITE
9     18    PAR_OUVRANTE    (
9     19    IDF             farine
9     25    PAR_FERMANTE    )
9     26    PAR_FERMANTE    )
9     27    PT_VIRGULE      ;
10    1     MC_AFFICHER     AFFICHER
10    9     PAR_OUVRANTE    (
10    10    MC_QUANTITE     QUANTITE
10    18    PAR_OUVRANTE    (
10    19    IDF             sucre
10    24    PAR_FERMANTE    )
10    25    PAR_FERMANTE    )
10    26    PT_VIRGULE      ;
11    1     FIN             EOF
------------------------------------------
96 token(s) reconnu(s), 0 erreur(s) lexicale(s)
```

## Exemple 2 : programme avec erreurs

Fichier `erreurs.rec` :

```
# Programme avec des erreurs lexicales
INGREDIENT beurre QTE 12345678901;
AJOUTER(beurre, 50 @ 2);
RETIRER(oeufs_de_poule_bio_extra_frais, 3);
AFFICHER(QUANTITE(beurre)) $
```

Commande et résultat :

```
$ java Main erreurs.rec
>>> Erreur lexicale ligne 2, colonne 23 : entier trop grand '12345678901'
>>> Erreur lexicale ligne 3, colonne 20 : caractere inconnu '@'
>>> Erreur lexicale ligne 4, colonne 9 : identificateur trop long (max 20) 'oeufs_de_poule_bio_extra_frais'
>>> Erreur lexicale ligne 5, colonne 28 : caractere inconnu '$'
LIGNE COL   TYPE            LEXEME
------------------------------------------
2     1     MC_INGREDIENT   INGREDIENT
2     12    IDF             beurre
2     19    MC_QTE          QTE
2     34    PT_VIRGULE      ;
3     1     MC_AJOUTER      AJOUTER
3     8     PAR_OUVRANTE    (
3     9     IDF             beurre
3     15    VIRGULE         ,
3     17    CST_ENTIER      50
3     22    CST_ENTIER      2
3     23    PAR_FERMANTE    )
3     24    PT_VIRGULE      ;
4     1     MC_RETIRER      RETIRER
4     8     PAR_OUVRANTE    (
4     39    VIRGULE         ,
4     41    CST_ENTIER      3
4     42    PAR_FERMANTE    )
4     43    PT_VIRGULE      ;
5     1     MC_AFFICHER     AFFICHER
5     9     PAR_OUVRANTE    (
5     10    MC_QUANTITE     QUANTITE
5     18    PAR_OUVRANTE    (
5     19    IDF             beurre
5     25    PAR_FERMANTE    )
5     26    PAR_FERMANTE    )
6     1     FIN             EOF
------------------------------------------
25 token(s) reconnu(s), 4 erreur(s) lexicale(s)
```

Les 4 erreurs sont détectées avec leur position, et l'analyse continue jusqu'à la fin du fichier :

| Erreur | Cause |
|---|---|
| `entier trop grand '12345678901'` | plus de 9 chiffres |
| `caractere inconnu '@'` | `@` ne fait pas partie du langage |
| `identificateur trop long` | plus de 20 caractères |
| `caractere inconnu '$'` | `$` ne fait pas partie du langage |

## Unités lexicales reconnues

| Catégorie | Éléments |
|---|---|
| Mots-clés | `INGREDIENT` `QTE` `AJOUTER` `RETIRER` `VERSER` `AFFICHER` `QUANTITE` |
| Identificateurs | une lettre suivie de lettres, chiffres ou `_` (20 caractères max) |
| Constantes | entiers (`500`, 9 chiffres max) et réels (`2.5`) |
| Opérateurs | `+` `-` `*` `/` |
| Séparateurs | `(` `)` `,` `;` |
| Commentaires | de `#` jusqu'à la fin de la ligne (ignorés) |