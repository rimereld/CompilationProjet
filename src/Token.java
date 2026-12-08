//attribute of line and column are useful for error detection (error in line 2 col 3 fro exmaple , col number indicates the position of the first character of the token in that line)
public class Token {
   private TokenType type;
   private String lexeme;
   private int ligne;
   private int colonne;

   public Token(TokenType type,String lexeme,int l,int c){
       this.type=type;
       this.lexeme=lexeme;
       this.ligne=l;
       this.colonne=c;
   }
   public TokenType getType(){
       return this.type;
   }
   public String getLexeme(){
       return this.lexeme;
   }
   @Override
    public String toString(){
       return String.format("%d %d %s %s",ligne,colonne,type,lexeme);
   }
}
