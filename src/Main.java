
import java.util.*;


public class Main {
     public static void main(String[] args) {
         Scanner sc = new Scanner(System.in);
         System.out.println("Ecrivez votre recette (tapez FIN pour terminer) :");
         String texte = "";
         String ligne = sc.nextLine();
         while (!ligne.equals("FIN")) {
             texte += ligne + "\n";
             ligne = sc.nextLine();
         }
         String RecetteGateau = "# Préparation d'un gâteau\n" +
                 "INGREDIENT farine QTE 500;\n" +
                 "INGREDIENT sucre QTE 200;\n" +
                 "INGREDIENT lait QTE 1000;\n" +
                 "AJOUTER(farine, 250);\n" +
                 "RETIRER(sucre, 50 + 25);\n" +
                 "VERSER(lait, farine, (100 + 50) * 2);\n" +
                 "AJOUTER(sucre, (QUANTITE(farine) + (100 * 2)) / 2);   # imbrication\n" +
                 "RETIRER(lait, QUANTITE(lait) - 10 * 2.5);\n" +
                 "AFFICHER(QUANTITE(farine));\n" +
                 "AFFICHER(QUANTITE(sucre));\n" +
                 "RECIPIENT bol CAPACITE 2000;\n" +
                 "METTRE(farine, bol, 300);\n" +
                 "METTRE(sucre, bol, QUANTITE(sucre) / 2);   # la moitie du sucre\n" +
                 "MELANGER(farine, sucre, pate);\n" +
                 "AFFICHER(CONTENU(bol));\n" +
                 "AFFICHER(QUANTITE(pate));";
         String RecetteErreur = "# Programme avec des erreurs lexicales\n" +
                 "INGREDIENT beurre QTE 12345678901;\n" +
                 "AJOUTER(beurre, 50 @ 2);\n" +
                 "RETIRER(oeufs_de_poule_bio_extra_frais, 3);\n" +
                 "AFFICHER(QUANTITE(beurre)) $";

         AnalyseurLexical analyseur1 = new AnalyseurLexical(RecetteGateau);
         AnalyseurLexical analyseur2 = new AnalyseurLexical(RecetteErreur);
         AnalyseurLexical analyseur3 = new AnalyseurLexical(texte);
         List<Token> tokens1 = analyseur1.analyser();
         List<Token> tokens2 = analyseur2.analyser();
         List<Token> tokens3 = analyseur3.analyser();

         analyseur1.afficherToken(tokens1);
         analyseur2.afficherToken(tokens2);
         analyseur3.afficherToken(tokens3);

     }
}
