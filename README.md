# Analyseur lexical du langage RECETTE

Analyseur lexical écrit en Java pour **RECETTE**, un mini-langage de gestion d'ingrédients en cuisine.
Il découpe un programme en **tokens** (mots-clés, identificateurs, constantes, opérateurs, séparateurs), ignore les espaces et les commentaires `#`, et signale les erreurs lexicales avec leur ligne et leur colonne.

## Contenu du projet

| Fichier | Rôle |
|---|---|
| `TypeToken.java` | Énumération des types de tokens |
| `Token.java` | Un token : type, lexème, ligne, colonne |
| `AnalyseurLexical.java` | L'analyseur : découpe le texte en tokens et les affiche |
| `Main.java` | Programme principal : lit la recette de l'utilisateur et lance les 3 analyses |

## Compilation et exécution

Placez-vous dans le dossier qui contient les fichiers (par exemple `src`), puis :

```bash
javac *.java
java Main
```

Il n'y a aucun fichier à donner en argument : les recettes de test sont écrites directement dans `Main.java`.

## Déroulement

1. Le programme vous demande d'**écrire votre propre recette**, ligne par ligne.
2. Tapez **`FIN`** seul sur une ligne pour terminer la saisie.
3. Le programme analyse et affiche ensuite **trois recettes**, chacune sous un titre :

| Titre | Recette analysée | But |
|---|---|---|
| `===== Recette gateau =====` | recette correcte, écrite dans `Main` | montrer une analyse sans erreur |
| `===== Recette avec erreurs =====` | recette avec 4 erreurs, écrite dans `Main` | montrer comment l'analyseur réagit aux erreurs |
| `===== Votre recette =====` | la recette que vous avez tapée | tester votre propre code |

## Exemple d'exécution

### 1. Saisie de la recette

```
$ java Main
Ecrivez votre recette (tapez FIN pour terminer) :
INGREDIENT oeufs QTE 6;
AJOUTER(oeufs, 2 * 3);   # deux fois trois
AFFICHER(QUANTITE(oeufs));
FIN
```

### 2. Recette gateau (extrait)

```
===== Recette gateau =====
===== Recette gateau =====
LIGNE COL   TYPE            LEXEME
------------------------------------------
2     1     MC_INGREDIENT   INGREDIENT
2     12    IDF             farine
2     19    MC_QTE          QTE
2     23    CST_ENTIER      500
2     26    PT_VIRGULE      ;
3     1     MC_INGREDIENT   INGREDIENT
3     12    IDF             sucre
3     18    MC_QTE          QTE
3     22    CST_ENTIER      200
...
11    26    PT_VIRGULE      ;
11    27    FIN             EOF
------------------------------------------
96 token(s) reconnu(s), 0 erreur(s) lexicale(s)
```

La ligne 1 de cette recette est un commentaire : il est ignoré, c'est pourquoi le premier token est à la ligne 2.

### 3. Recette avec erreurs

```
===== Recette avec erreurs =====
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
5     29    FIN             EOF
------------------------------------------
25 token(s) reconnu(s), 4 erreur(s) lexicale(s)
```

Les 4 erreurs sont détectées avec leur position, et l'analyse continue jusqu'à la fin :

| Erreur | Cause |
|---|---|
| `entier trop grand '12345678901'` | plus de 9 chiffres |
| `caractere inconnu '@'` | `@` ne fait pas partie du langage |
| `identificateur trop long` | plus de 20 caractères |
| `caractere inconnu '$'` | `$` ne fait pas partie du langage |

### 4. Votre recette

```
===== Votre recette =====
LIGNE COL   TYPE            LEXEME
------------------------------------------
1     1     MC_INGREDIENT   INGREDIENT
1     12    IDF             oeufs
1     18    MC_QTE          QTE
1     22    CST_ENTIER      6
1     23    PT_VIRGULE      ;
2     1     MC_AJOUTER      AJOUTER
2     8     PAR_OUVRANTE    (
2     9     IDF             oeufs
2     14    VIRGULE         ,
2     16    CST_ENTIER      2
2     18    OP_FOIS         *
2     20    CST_ENTIER      3
2     21    PAR_FERMANTE    )
2     22    PT_VIRGULE      ;
3     1     MC_AFFICHER     AFFICHER
3     9     PAR_OUVRANTE    (
3     10    MC_QUANTITE     QUANTITE
3     18    PAR_OUVRANTE    (
3     19    IDF             oeufs
3     24    PAR_FERMANTE    )
3     25    PAR_FERMANTE    )
3     26    PT_VIRGULE      ;
4     1     FIN             EOF
------------------------------------------
22 token(s) reconnu(s), 0 erreur(s) lexicale(s)
```

Le commentaire `# deux fois trois` a bien été ignoré.

## Unités lexicales reconnues

| Catégorie | Éléments |
|---|---|
| Mots-clés | `INGREDIENT` `QTE` `AJOUTER` `RETIRER` `VERSER` `AFFICHER` `QUANTITE` |
| Identificateurs | une lettre suivie de lettres, chiffres ou `_` (20 caractères max) |
| Constantes | entiers (`500`, 9 chiffres max) et réels (`2.5`) |
| Opérateurs | `+` `-` `*` `/` |
| Séparateurs | `(` `)` `,` `;` |
| Commentaires | de `#` jusqu'à la fin de la ligne (ignorés) |