package LastOne;
import LastOne.controller.ArticleController;
import LastOne.model.Article;
import LastOne.view.Consommateur;

import javax.swing.SwingUtilities;

public class run {
    public static void main(String[] args) {
        // Le code Swing doit idéalement être exécuté sur le thread d'expédition d'événements (EDT)
        SwingUtilities.invokeLater(() -> {
            
            // --- 1. Création du Modèle (Observable) ---
            // L'état partagé que les deux vues vont observer.
            Article articleModel = new Article(100.00,"Phito"); // Prix initial de 100.00

            // --- 2. Création du Contrôleur ---
            // Gère la logique de modification du Modèle.
            ArticleController controller = new ArticleController(articleModel);

            // --- 3. Création et affichage des Vues (Observateurs) ---
            
            // Vue 1 (Consommateur A)
            Consommateur viewA = new Consommateur("Consommateur A", controller, articleModel);
            viewA.setSize(350, 150);
            viewA.setLocation(50, 50); // Positionner la première fenêtre
            viewA.setVisible(true);

            // Vue 2 (Consommateur B)
            // Elle utilise le même Modèle et le même Contrôleur
            Consommateur viewB = new Consommateur("Consommateur B", controller, articleModel);
            viewB.setSize(350, 150);
            viewB.setLocation(450, 50); // Positionner la deuxième fenêtre à côté de la première
            viewB.setVisible(true);
            
            System.out.println("L'application est lancée avec deux vues observatrices du même Article.");
        });
    }
}
