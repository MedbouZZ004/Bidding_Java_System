package LastOne.controller;

import LastOne.model.Article;

public class ArticleController {
private Article article;

public ArticleController(Article a){
    this.article=a;
}
public void handleSetNewPrice(double newPrice) {
        // Logique de validation métier (exemple : le prix ne peut pas être négatif)
        if (newPrice >= 0) {
            // Le Contrôleur modifie le Modèle (Article)
            // L'appel de setPrice() déclenchera notifyAllObservers() dans l'Article.
            this.article.setPrice(newPrice); 
        } else {
            System.err.println("Le prix ne peut pas être négatif.");
        }
    }
public void handlePriceUp(double amount){
    this.article.addPrice(amount);
}
public void handlePriceDown(double amount){
    this.article.reducePrice(amount);
}
public double getArticlePrice(){
  return this.article.getPrice();
}
}
