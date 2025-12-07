package LastOne.model;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class ArticleAVendre extends Article {
    
    // Attributs liés à la clôture et au prix
    private final double reservePrice; // Le prix minimum en dessous duquel l'article n'est pas vendu
    private boolean isClosed = false; // Statut de l'enchère
    private LocalDateTime closingDate;
    
    // Attributs liés aux enchères
    private String currentBestBidderName;
    private Map<String, Double> allBidsHistory;
    
    // NOTE: L'attribut 'price' est hérité de la classe Article.
    
    /**
     * Constructeur
     * @param p Prix initial de l'article.
     * @param n Nom de l'article.
     * @param date Date et heure de fermeture de l'enchère.
     * @param reservePrice Prix minimum requis par le vendeur.
     */
    public ArticleAVendre(double p, String n, LocalDateTime date, double reservePrice) {
        super(p, n);
        this.closingDate = date;
        this.currentBestBidderName = "Aucun";
        this.allBidsHistory = new HashMap<>();
        this.reservePrice = reservePrice; // Initialisation du prix de réserve
    }
    
    // --- Méthode de Gestion de la Clôture ---
    
    /**
     * Passe l'état de l'enchère à fermé et notifie tous les observateurs.
     */
    public void closeAuction() {
        this.isClosed = true;
        notifyAllObservers(); // Notifie les vues que le statut a changé
    }
    
    // --- Logique d'Enchère ---
    
    public void bid(double totalBid, String bidderName) {
        // 1. Vérification de la clôture
        if (this.isClosed) {
            System.out.println("Enchère refusée: L'enchère est fermée.");
            return;
        }
        
        // 2. Vérification de l'offre minimale
        if (totalBid > this.price) {
            
            // Mise à jour de l'historique avec l'offre acceptée
            this.allBidsHistory.put(bidderName, totalBid);

            // Mise à jour du prix et de l'enchérisseur.
            this.setPrice(totalBid); // Déclenche notifyAllObservers()
            this.currentBestBidderName = bidderName;

            System.out.println("Nouvelle enchère acceptée : " + bidderName + " à " + totalBid);

        } else {
            System.out.println("Enchère refusée : " + totalBid + " est inférieur ou égal au prix actuel de " + this.price);
        }
    }
    
    // --- Logique de Détermination du Résultat ---
    
    /**
     * Détermine le gagnant de l'enchère.
     * La logique simple: celui avec la plus haute offre enregistrée dans l'historique gagne.
     * @return Le nom du gagnant, ou "Aucun gagnant..."
     */
    public String determineWinner() {
        if (this.allBidsHistory.isEmpty()) {
            return "Aucun gagnant (Pas d'offres enregistrées)";
        }
        
        String winner = "Aucun";
        double maxBid = -1;
        
        // Parcourir l'historique des offres pour trouver la plus haute
        for (Map.Entry<String, Double> entry : this.allBidsHistory.entrySet()) {
            if (entry.getValue() > maxBid) {
                maxBid = entry.getValue();
                winner = entry.getKey();
            }
        }
        
        return winner; 
    }
    
    /**
     * Détermine le résultat final de la vente, vérifiant si le prix de réserve a été atteint.
     * Ceci est généralement appelé après la clôture.
     * @return Le statut final de l'article (VENDU/NON VENDU)
     */
    public String getFinalResult() {
        if (!this.isClosed) {
            return "Enchères encore ouvertes. Ne peut pas déterminer le résultat final.";
        }
        
        // Déterminer le gagnant potentiel basé sur l'offre la plus haute
        String winner = determineWinner();
        
        if (this.price < this.reservePrice || winner.equals("Aucun gagnant (Pas d'offres enregistrées)")) {
            // Non vendu si le prix actuel est inférieur au prix de réserve
            return "NON VENDU. Le prix de réserve minimum (" + String.format("%.2f", this.reservePrice) + " €) n'a pas été atteint.";
        }
        
        // Vendu au prix actuel, qui est le prix de la plus haute offre
        return "VENDU à " + winner + " pour " + String.format("%.2f", this.price) + " €.";
    }

    // --- Getters ---

    public Map<String, Double> getAllBidsHistory() {
        // Sécurité : retourne une vue non modifiable
        return Collections.unmodifiableMap(this.allBidsHistory);
    }
    
    public LocalDateTime getClosingDate() {
        return closingDate;
    }

    public String getCurrentBestBidderName() {
        return currentBestBidderName;
    }
    
    public double getReservePrice() {
        return reservePrice;
    }
    
    public boolean isClosed() {
        return isClosed;
    }
    
    // La méthode inc() est laissée ici mais est considérée comme du code hérité ou redondant
    public void inc(int enPlus) {
        // Note: Assurez-vous que 'this.price' est accessible (protected)
        // et que notifyAllObservers() est bien dans Article ou appelé ici.
        // Si setPrice(this.price + enPlus) existe, il est préférable.
        // this.setPrice(this.price + enPlus); 
        this.price += enPlus; 
        notifyAllObservers();
    }
}