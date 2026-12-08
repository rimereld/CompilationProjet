import java.io.IOException;
import java.nio.file.*;
import java.util.*;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) throws IOException {
        if (args.length < 1) {
            System.out.println("Utilisation : java Main programme.rec");
            return;
        }
        String texte = new String(Files.readAllBytes(Paths.get(args[0])), "UTF-8");
        AnalyseurLexical analyseur = new AnalyseurLexical(texte);
        List<Token> tokens = analyseur.analyser();
        System.out.println("LIGNE COL TYPE LEXEME");
        System.out.println("------------------------------------------");
        for (Token t : tokens) {
            System.out.println(t);
        }
        System.out.println("------------------------------------------");
        System.out.printf("%d token(s) reconnu(s), %d erreur(s) lexicale(s)%n",
                tokens.size() - 1, analyseur.getNbErreurs());
    }
}
