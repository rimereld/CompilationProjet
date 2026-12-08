# Analyseur lexical du langage RECETTE

Analyseur lexical écrit en Java pour **RECETTE**, un mini-langage de gestion d'ingrédients et de récipients en cuisine.
Il découpe un programme en **tokens** (mots-clés, identificateurs, constantes, opérateurs, séparateurs), ignore les espaces et les commentaires `#`, et signale les erreurs lexicales avec leur ligne et leur colonne.

## Contenu du projet

| Fichier | Rôle |
|---|---|
| `src/TokenType.java` | Énumération des types de tokens |
| `src/Token.java` | Un token : type, lexème, ligne, colonne |
| `src/AnalyseurLexical.java` | L'analyseur : découpe le texte en tokens et les affiche |
| `src/Main.java` | Programme principal : lit la recette de l'utilisateur et lance les 3 analyses |

## Le langage en bref

| Instruction | Syntaxe | Rôle |
|---|---|---|
| Déclarer un ingrédient | `INGREDIENT farine QTE 500;` | crée un ingrédient avec une quantité en grammes |
| Ajouter | `AJOUTER(farine, 250);` | ajoute une quantité à un ingrédient |
| Retirer | `RETIRER(sucre, 50 + 25);` | retire une quantité d'un ingrédient |
| Verser | `VERSER(lait, farine, 300);` | fait passer une quantité d'un ingrédient à un autre |
| Déclarer un récipient | `RECIPIENT bol CAPACITE 2000;` | crée un récipient avec sa capacité maximale |
| Mettre dans un récipient | `METTRE(farine, bol, 300);` | met une quantité d'un ingrédient dans un récipient |
| Mélanger | `MELANGER(farine, sucre, pate);` | crée un nouvel ingrédient à partir de deux autres |
| Afficher | `AFFICHER(QUANTITE(farine));` | affiche une valeur |

Dans les expressions, `QUANTITE(x)` donne la quantité actuelle d'un ingrédient et `CONTENU(x)` le contenu actuel d'un récipient.

## Compilation et exécution

Depuis le dossier `src` :

```bash
javac *.java
java Main
```

Si d'anciens fichiers `.class` existent, supprimez-les d'abord avec `rm *.class`.

## Déroulement

1. Le programme vous demande d'**écrire votre propre recette**, ligne par ligne.
2. Tapez **`FIN`** seul sur une ligne pour terminer la saisie.
3. Le programme analyse trois recettes :

| Ordre | Recette analysée | But |
|---|---|---|
| 1 | recette du gâteau, écrite dans `Main` | montrer une analyse sans erreur, avec toutes les instructions |
| 2 | recette avec 4 erreurs, écrite dans `Main` | montrer comment l'analyseur réagit aux erreurs |
| 3 | la recette que vous avez tapée | tester votre propre code |

Les trois analyses sont faites avant l'affichage : les messages d'erreur s'affichent donc en premier, puis les trois tableaux de tokens.

## Exemple d'exécution

### Saisie

```
$ java Main
Ecrivez votre recette (tapez FIN pour terminer) :
INGREDIENT oeufs QTE 6;
RECIPIENT casserole CAPACITE 3000;
METTRE(oeufs, casserole, 2 * 3);   # tous les oeufs
AFFICHER(CONTENU(casserole));
FIN
```

### Messages d'erreur (recette 2)

```
>>> Erreur lexicale ligne 2, colonne 23 : entier trop grand '12345678901'
>>> Erreur lexicale ligne 3, colonne 20 : caractere inconnu '@'
>>> Erreur lexicale ligne 4, colonne 9 : identificateur trop long (max 20) 'oeufs_de_poule_bio_extra_frais'
>>> Erreur lexicale ligne 5, colonne 28 : caractere inconnu '$'
```

| Erreur | Cause |
|---|---|
| `entier trop grand '12345678901'` | plus de 9 chiffres |
| `caractere inconnu '@'` | `@` ne fait pas partie du langage |
| `identificateur trop long` | plus de 20 caractères |
| `caractere inconnu '$'` | `$` ne fait pas partie du langage |

### Recette 1 : gâteau (extrait)

La ligne 1 est un commentaire : elle est ignorée, c'est pourquoi le premier token est à la ligne 2. L'extrait montre le début, puis les nouvelles instructions (récipients et mélange).

```
LIGNE COL TYPE LEXEME
------------------------------------------
2 1 MC_INGREDIENT INGREDIENT
2 12 IDF farine
2 19 MC_QTE QTE
2 23 CST_ENTIER 500
2 26 PT_VIRGULE ;
3 1 MC_INGREDIENT INGREDIENT
...
11 26 PT_VIRGULE ;
12 1 MC_RECIPIENT RECIPIENT
12 11 IDF bol
12 15 MC_CAPACITE CAPACITE
12 24 CST_ENTIER 2000
12 28 PT_VIRGULE ;
13 1 MC_METTRE METTRE
13 7 PAR_OUVRANTE (
13 8 IDF farine
13 14 VIRGULE ,
13 16 IDF bol
13 19 VIRGULE ,
13 21 CST_ENTIER 300
13 24 PAR_FERMANTE )
13 25 PT_VIRGULE ;
14 1 MC_METTRE METTRE
14 7 PAR_OUVRANTE (
14 8 IDF sucre
14 13 VIRGULE ,
14 15 IDF bol
14 18 VIRGULE ,
14 20 MC_QUANTITE QUANTITE
14 28 PAR_OUVRANTE (
14 29 IDF sucre
14 34 PAR_FERMANTE )
14 36 OP_DIVISER /
14 38 CST_ENTIER 2
14 39 PAR_FERMANTE )
14 40 PT_VIRGULE ;
15 1 MC_MELANGER MELANGER
15 9 PAR_OUVRANTE (
15 10 IDF farine
15 16 VIRGULE ,
15 18 IDF sucre
15 23 VIRGULE ,
15 25 IDF pate
15 29 PAR_FERMANTE )
15 30 PT_VIRGULE ;
16 1 MC_AFFICHER AFFICHER
16 9 PAR_OUVRANTE (
16 10 MC_CONTENU CONTENU
16 17 PAR_OUVRANTE (
16 18 IDF bol
16 21 PAR_FERMANTE )
16 22 PAR_FERMANTE )
16 23 PT_VIRGULE ;
17 1 MC_AFFICHER AFFICHER
17 9 PAR_OUVRANTE (
17 10 MC_QUANTITE QUANTITE
17 18 PAR_OUVRANTE (
17 19 IDF pate
17 23 PAR_FERMANTE )
17 24 PAR_FERMANTE )
17 25 PT_VIRGULE ;
17 26 FIN EOF
------------------------------------------
149 token(s) reconnu(s), 0 erreur(s) lexicale(s)
```

### Recette 2 : avec erreurs

Les éléments en erreur n'apparaissent pas dans le tableau ; l'analyse continue après chaque erreur.

```
LIGNE COL TYPE LEXEME
------------------------------------------
2 1 MC_INGREDIENT INGREDIENT
2 12 IDF beurre
2 19 MC_QTE QTE
2 34 PT_VIRGULE ;
3 1 MC_AJOUTER AJOUTER
3 8 PAR_OUVRANTE (
3 9 IDF beurre
3 15 VIRGULE ,
3 17 CST_ENTIER 50
3 22 CST_ENTIER 2
3 23 PAR_FERMANTE )
3 24 PT_VIRGULE ;
4 1 MC_RETIRER RETIRER
4 8 PAR_OUVRANTE (
4 39 VIRGULE ,
4 41 CST_ENTIER 3
4 42 PAR_FERMANTE )
4 43 PT_VIRGULE ;
5 1 MC_AFFICHER AFFICHER
5 9 PAR_OUVRANTE (
5 10 MC_QUANTITE QUANTITE
5 18 PAR_OUVRANTE (
5 19 IDF beurre
5 25 PAR_FERMANTE )
5 26 PAR_FERMANTE )
5 29 FIN EOF
------------------------------------------
25 token(s) reconnu(s), 4 erreur(s) lexicale(s)
```

### Recette 3 : votre recette

```
LIGNE COL TYPE LEXEME
------------------------------------------
1 1 MC_INGREDIENT INGREDIENT
1 12 IDF oeufs
1 18 MC_QTE QTE
1 22 CST_ENTIER 6
1 23 PT_VIRGULE ;
2 1 MC_RECIPIENT RECIPIENT
2 11 IDF casserole
2 21 MC_CAPACITE CAPACITE
2 30 CST_ENTIER 3000
2 34 PT_VIRGULE ;
3 1 MC_METTRE METTRE
3 7 PAR_OUVRANTE (
3 8 IDF oeufs
3 13 VIRGULE ,
3 15 IDF casserole
3 24 VIRGULE ,
3 26 CST_ENTIER 2
3 28 OP_FOIS *
3 30 CST_ENTIER 3
3 31 PAR_FERMANTE )
3 32 PT_VIRGULE ;
4 1 MC_AFFICHER AFFICHER
4 9 PAR_OUVRANTE (
4 10 MC_CONTENU CONTENU
4 17 PAR_OUVRANTE (
4 18 IDF casserole
4 27 PAR_FERMANTE )
4 28 PAR_FERMANTE )
4 29 PT_VIRGULE ;
5 1 FIN EOF
------------------------------------------
29 token(s) reconnu(s), 0 erreur(s) lexicale(s)
```

Le commentaire `# tous les oeufs` a bien été ignoré.

## Unités lexicales reconnues

| Catégorie | Éléments |
|---|---|
| Mots-clés | `INGREDIENT` `QTE` `AJOUTER` `RETIRER` `VERSER` `AFFICHER` `QUANTITE` `RECIPIENT` `CAPACITE` `METTRE` `CONTENU` `MELANGER` |
| Identificateurs | une lettre suivie de lettres, chiffres ou `_` (20 caractères max) |
| Constantes | entiers (`500`, 9 chiffres max) et réels (`2.5`) |
| Opérateurs | `+` `-` `*` `/` |
| Séparateurs | `(` `)` `,` `;` |
| Commentaires | de `#` jusqu'à la fin de la ligne (ignorés) |
