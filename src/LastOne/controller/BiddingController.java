package LastOne.controller;

import LastOne.model.ArticleAVendre;

public class BiddingController {
    
    private ArticleAVendre articleBID;

    public BiddingController(ArticleAVendre a) {
        // Le Contrôleur reçoit et stocke la référence du Modèle
        this.articleBID = a;
    }

    /**
     * Gère la soumission d'une nouvelle offre par un utilisateur.
     * C'est la méthode que la Vue (ActionListener) appellera.
     * * @param total Montant total de l'offre soumise.
     * @param bidder Nom de l'enchérisseur.
     */
    public void Let_bid(double total, String bidder) {
        
        // --- 1. Validation préliminaire (Contrôleur) ---
        if (bidder == null || bidder.trim().isEmpty()) {
            System.err.println("Le nom de l'enchérisseur ne peut pas être vide.");
            return;
        }
        if (total <= 0) {
            System.err.println("L'offre doit être un montant positif.");
            return;
        }

        this.articleBID.bid(total, bidder);
        
      
    }
}