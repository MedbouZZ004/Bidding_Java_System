package LastOne;

import LastOne.controller.BiddingController;
import LastOne.model.ArticleAVendre;
import LastOne.view.EncherisseurView;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDateTime;

public class RunBid {

    public static void main(String[] args) {
        
        SwingUtilities.invokeLater(() -> {
            
            // --- 1. Création du Modèle (L'Article aux Enchères) ---
            
            final double RESERVE_PRICE = 130.0; // Le prix minimum que le vendeur accepte
            
            // Constructeur: (prix_initial, nom, date_cloture, prix_reserve)
            ArticleAVendre articleToBid = new ArticleAVendre(
                50.0,                   
                "Ancien Vase Chinois",  
                LocalDateTime.now().plusHours(1),
                RESERVE_PRICE
            );

            // --- 2. Création du Contrôleur ---
            
            BiddingController controller = new BiddingController(articleToBid);

            // --- 3. Création des Vues (Les Enchérisseurs) ---
            
            EncherisseurView aliceView = new EncherisseurView(
                "Enchère en cours",      
                "Alice",                
                250.0,                  // Argent disponible
                150.0,                  // Seuil maximal initial
                articleToBid,           
                controller              
            );
            aliceView.setLocation(50, 50); 
            
            EncherisseurView bobView = new EncherisseurView(
                "Enchère en cours",
                "Bob",                  
                500.0,                  // Argent disponible
                200.0,                  // Seuil maximal initial
                articleToBid,
                controller
            );
            bobView.setLocation(650, 50); 

            // --- 4. Mise en place du Timer de Clôture (pour le test) ---
            
            // L'enchère se clôture après 15 secondes pour le test
            Timer auctionTimer = new Timer(60000, new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    articleToBid.closeAuction(); 
                    
                    System.out.println("\n--- FIN DES ENCHÈRES AUTOMATIQUE ---");
                    System.out.println("RÉSULTAT FINAL: " + articleToBid.getFinalResult());
                    System.out.println("------------------------------------");
                    
                    ((Timer)e.getSource()).stop(); 
                }
            });

            auctionTimer.setRepeats(false); 
            auctionTimer.start();
            
            System.out.println("Système d'enchères lancé. Prix de Réserve: " + RESERVE_PRICE + " €. Clôture dans 15 secondes.");
        });
    }
}
