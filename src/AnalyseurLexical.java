import java.util.*;

public class AnalyseurLexical {
private Map<String,TokenType> motsCles=new HashMap<>();
private Map<Character,TokenType> symboles=new HashMap<>();
private final int maxIdf=20;
private final int maxEntier=9;
private String texte;
private int pos;
private int ligne = 1;
private int colonne = 1;
private  List<Token> tokens=new ArrayList<>();
private int nbErreurs;

public AnalyseurLexical(String texte) {
    this.texte = texte;
    remplirMotsCles();
    remplirSymboles();
}
private void remplirMotsCles(){
motsCles.put("INGREDIENT",TokenType.MC_INGREDIENT);
motsCles.put("QTE",TokenType.MC_QTE);
motsCles.put("AJOUTER",TokenType.MC_AJOUTER);
motsCles.put("RETIRER",TokenType.MC_RETIRER);
motsCles.put("VERSER",TokenType.MC_VERSER);
motsCles.put("AFFICHER",TokenType.MC_AFFICHER);
motsCles.put("QUANTITE",TokenType.MC_QUANTITE);
motsCles.put("RECIPIENT",TokenType.MC_RECIPIENT);
motsCles.put("CAPACITE",TokenType.MC_CAPACITE);
motsCles.put("METTRE",TokenType.MC_METTRE);
motsCles.put("CONTENU",TokenType.MC_CONTENU);
motsCles.put("MELANGER",TokenType.MC_MELANGER);


}
private void remplirSymboles(){
    symboles.put('+',TokenType.OP_PLUS);
    symboles.put('*',TokenType.OP_FOIS);
    symboles.put('-',TokenType.OP_MOINS);
    symboles.put('/',TokenType.OP_DIVISER);
    symboles.put('(',TokenType.PAR_OUVRANTE);
    symboles.put(')',TokenType.PAR_FERMANTE);
    symboles.put(';',TokenType.PT_VIRGULE);
    symboles.put(',',TokenType.VIRGULE);
}
    private char car(int decalage) {
        int i = pos + decalage;
        if (i < texte.length()) {
            return texte.charAt(i);
        }
        return '\0';
    }
    private char car() {
        return car(0);
    }
    private char avancer() {
        char c = texte.charAt(pos);
        pos++;
        if (c == '\n') {
            ligne++;
            colonne = 1;
        } else {
            colonne++;
        }
        return c;
    }
    private void ajouter(TokenType type, String lexeme, int l, int c) {
        tokens.add(new Token(type, lexeme, l, c));
    }
    private void erreur(String message, String lexeme, int l, int c) {
        System.out.printf(">>> Erreur lexicale ligne %d, colonne %d : %s '%s'%n", l, c, message, lexeme);
        nbErreurs++;
    }
    public List<Token> analyser() {
        while (pos < texte.length()) {
            char c = car();
            int l = ligne;
            int col = colonne;
            if (c == ' ' || c == '\t' || c == '\r' || c == '\n') {
                avancer();
            }
            else if (c == '#') {
                while (car() != '\n' && car() != '\0') {
                    avancer();
                }
            }
            else if (Character.isLetter(c)) {
                String lexeme = "";
                while (Character.isLetterOrDigit(car()) || car() == '_') {
                    lexeme += avancer();
                }
                if (motsCles.containsKey(lexeme)) {
                    ajouter(motsCles.get(lexeme), lexeme, l, col);
                } else if (lexeme.length() > maxIdf) {
                    erreur("identificateur trop long (max " + maxIdf + ")", lexeme, l, col);
                } else {
                    ajouter(TokenType.IDF, lexeme, l, col);
                }
            }
            else if (Character.isDigit(c)) {
                String lexeme = "";
                while (Character.isDigit(car())) {
                    lexeme += avancer();
                }
                if (car() == '.' && Character.isDigit(car(1))) {
                    lexeme += avancer();
                    while (Character.isDigit(car())) {
                        lexeme += avancer();
                    }
                    ajouter(TokenType.CST_REEL, lexeme, l, col);
                } else if (lexeme.length() > maxEntier) {
                    erreur("entier trop grand", lexeme, l, col);
                } else {
                    ajouter(TokenType.CST_ENTIER, lexeme, l, col);
                }
            }
            else if (symboles.containsKey(c)) {
                avancer();
                ajouter(symboles.get(c), String.valueOf(c), l, col);
            }
            else {
                avancer();
                erreur("caractere inconnu", String.valueOf(c), l, col);
            }
        }
        ajouter(TokenType.FIN, "EOF", ligne, colonne);
        return tokens;
    }
    public int getNbErreurs() {
        return nbErreurs;
    }
    public void afficherToken(List<Token> tokens){
        System.out.println("LIGNE COL TYPE LEXEME");
        System.out.println("------------------------------------------");
        for (Token t : tokens) {
            System.out.println(t);
        }
        System.out.println("------------------------------------------");
        System.out.printf("%d token(s) reconnu(s), %d erreur(s) lexicale(s)%n",
                tokens.size() - 1, this.getNbErreurs());
    }
    }


