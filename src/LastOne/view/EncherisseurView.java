package LastOne.view;

import javax.swing.*;
import java.awt.*;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.time.LocalDateTime;

import LastOne.model.ArticleAVendre;
import LastOne.model.Observable;
import LastOne.controller.BiddingController;

public class EncherisseurView extends JFrame implements Observer {
    
    private BiddingController controller;
    private ArticleAVendre article; 
    
    private double argentDisponible; // Argent total disponible (fixe pour le test)
    private String name;             
    private double seuilMax;         // Seuil maximum personnel de l'enchérisseur
    
    // Composants de l'UI
    private JLabel articleNameLabel;
    private JLabel currentPriceLabel;
    private JTextField supplementaryBidField;
    private JButton bidButton;
    private JTextArea historyTextArea;
    
    // Nouveaux composants pour le Seuil et l'Information
    private JLabel infoLabel; 
    private JTextField newSeuilField;
    private JButton updateSeuilButton;
    private JLabel winnerLabel; // Utilisé pour le statut, les marges et le résultat final

    // Couleurs pour l'esthétique
    private static final Color BID_COLOR = new Color(77, 184, 255); // Bleu clair
    private static final Color WARNING_COLOR = new Color(255, 102, 102); // Rouge/Orange
    private static final Color SUCCESS_COLOR = new Color(0, 153, 51); // Vert

    /**
     * Constructeur de la Vue Enchérisseur
     */
    public EncherisseurView(String title, String name, double argent, double seuil, 
                            ArticleAVendre article, BiddingController controller) {
        super(title + " - Enchérisseur: " + name);
        this.name = name;
        this.argentDisponible = argent;
        this.seuilMax = seuil;
        this.article = article;
        this.controller = controller;

        this.article.addObservers(this);

        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLayout(new BorderLayout(15, 15)); 
        this.getContentPane().setBackground(Color.WHITE);

        // --- 1. Label du Nom de l'Article (HAUT - NORTH) ---
        articleNameLabel = new JLabel("Article: " + article.getName(), JLabel.CENTER);
        articleNameLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        articleNameLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));
        this.add(articleNameLabel, BorderLayout.NORTH);

        // --- 2. Conteneur Central pour Prix et Historique ---
        JPanel centerPanel = new JPanel(new GridLayout(2, 1, 10, 10)); // Prix en haut, Historique en bas
        centerPanel.setBackground(Color.WHITE);
        
        // Label du Prix Actuel
        currentPriceLabel = new JLabel(String.format("%.2f €", this.article.getPrice()), JLabel.CENTER);
        currentPriceLabel.setFont(new Font("SansSerif", Font.BOLD, 32));
        currentPriceLabel.setForeground(SUCCESS_COLOR);
        currentPriceLabel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));
        centerPanel.add(currentPriceLabel);
        
        // Historique des Enchères
        historyTextArea = new JTextArea(); 
        historyTextArea.setEditable(false);
        historyTextArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        historyTextArea.setBackground(new Color(245, 245, 245));
        
        JScrollPane scrollPane = new JScrollPane(historyTextArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Historique des Meilleures Offres"));
        centerPanel.add(scrollPane);
        
        this.add(centerPanel, BorderLayout.CENTER);

        // --- 3. Panneau Sud (Saisie, Seuil, Statut) ---
        JPanel southPanel = new JPanel();
        southPanel.setLayout(new BoxLayout(southPanel, BoxLayout.Y_AXIS));
        southPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        southPanel.setBackground(Color.WHITE);
        
        // A. Information et Modification du Seuil
        JPanel infoSeuilPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        infoSeuilPanel.setBackground(new Color(230, 240, 255)); // Fond bleu très clair
        infoSeuilPanel.setBorder(BorderFactory.createLineBorder(BID_COLOR, 1));
        
        // L'infoLabel sera mis à jour dynamiquement dans update() avec l'argent et le seuil max
        infoLabel = new JLabel(); 
        infoLabel.setFont(new Font("SansSerif", Font.BOLD, 12));

        newSeuilField = new JTextField(6);
        newSeuilField.setText(String.format("%.2f", seuilMax));
        
        updateSeuilButton = new JButton("Modifier Seuil");
        updateSeuilButton.setBackground(BID_COLOR);
        updateSeuilButton.setForeground(Color.WHITE);
        updateSeuilButton.setFocusPainted(false);
        updateSeuilButton.addActionListener(e -> handleUpdateSeuil());

        infoSeuilPanel.add(infoLabel);
        infoSeuilPanel.add(new JLabel("Nouveau Seuil:"));
        infoSeuilPanel.add(newSeuilField);
        infoSeuilPanel.add(updateSeuilButton);
        southPanel.add(infoSeuilPanel);
        
        // B. Panneau de Saisie et Bouton Enchérir
        JPanel bidInputPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        bidInputPanel.setBackground(Color.WHITE);
        
        supplementaryBidField = new JTextField(6); 
        supplementaryBidField.setText("1.0"); 
        bidInputPanel.add(new JLabel("Mise supplémentaire (s) :"));
        bidInputPanel.add(supplementaryBidField);
        
        bidButton = new JButton("ENCHÉRIR (p+s)");
        bidButton.setBackground(SUCCESS_COLOR);
        bidButton.setForeground(Color.WHITE);
        bidButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        bidButton.setFocusPainted(false);
        bidButton.addActionListener(e -> handleBidAction());

        bidInputPanel.add(bidButton);
        southPanel.add(bidInputPanel);

        // C. Label de Statut/Gagnant (Utilisé pour les marges/seuils)
        winnerLabel = new JLabel("Statut: Enchères en cours...", JLabel.CENTER);
        winnerLabel.setFont(new Font("SansSerif", Font.PLAIN, 12)); 
        winnerLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        southPanel.add(winnerLabel);
        
        this.add(southPanel, BorderLayout.SOUTH);

        this.update(this.article); // Initialiser l'affichage
        this.pack();
        this.setSize(750, 500); // Taille ajustée pour les nouvelles infos
        this.setVisible(true);
    }
    
    // --- Méthode de Gestion de l'Action d'Enchérir ---
    private void handleBidAction() {
        if (this.article.isClosed()) {
             JOptionPane.showMessageDialog(this, "L'enchère est fermée.", "Enchère Fermée", JOptionPane.WARNING_MESSAGE);
             return;
        }

        try {
            String sText = supplementaryBidField.getText();
            double supplementaryBid = Double.parseDouble(sText);
            
            double currentPrice = this.article.getPrice();
            double totalBid = currentPrice + supplementaryBid;
            
            // Validation côté Vue (basée sur l'enchérisseur)
            if (totalBid <= currentPrice) {
                 JOptionPane.showMessageDialog(this, 
                    "Votre mise doit augmenter le prix actuel.", 
                    "Erreur d'enchère", JOptionPane.WARNING_MESSAGE);
                 return;
            }
            if (totalBid > this.seuilMax) {
                 JOptionPane.showMessageDialog(this, 
                     "Offre rejetée : Dépasse votre seuil maximal personnel (" + String.format("%.2f", this.seuilMax) + " €).", 
                     "Erreur d'enchère", JOptionPane.ERROR_MESSAGE);
                 return;
            }
            if (totalBid > this.argentDisponible) {
                 JOptionPane.showMessageDialog(this, 
                     "Offre rejetée : Vous n'avez pas assez d'argent (" + String.format("%.2f", this.argentDisponible) + " €).", 
                     "Erreur d'enchère", JOptionPane.ERROR_MESSAGE);
                 return;
            }

            controller.Let_bid(totalBid, this.name);
            
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Veuillez entrer une valeur numérique valide.", "Erreur d'entrée", JOptionPane.ERROR_MESSAGE);
        }
    }

    // --- Nouvelle Méthode de Gestion de la Modification du Seuil ---
    private void handleUpdateSeuil() {
        try {
            double newSeuil = Double.parseDouble(newSeuilField.getText());
            
            // Validation du nouveau seuil
            if (newSeuil < this.article.getPrice()) {
                JOptionPane.showMessageDialog(this, "Le nouveau seuil doit être supérieur au prix actuel de l'article.", "Erreur", JOptionPane.WARNING_MESSAGE);
                newSeuilField.setText(String.format("%.2f", this.seuilMax));
                return;
            }
            if (newSeuil > this.argentDisponible) {
                JOptionPane.showMessageDialog(this, "Le seuil ne peut pas dépasser votre argent disponible (" + String.format("%.2f", this.argentDisponible) + " €).", "Erreur", JOptionPane.ERROR_MESSAGE);
                newSeuilField.setText(String.format("%.2f", this.seuilMax));
                return;
            }
            
            this.seuilMax = newSeuil;
            this.update(this.article); // Mettre à jour l'affichage après modification du seuil
            System.out.println(this.name + " a mis à jour son seuil maximal à " + newSeuil + " €.");
            
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Veuillez entrer un nombre valide pour le seuil.", "Erreur d'entrée", JOptionPane.ERROR_MESSAGE);
        }
    }


    // --- Rôle d'Observer : Mise à jour de l'affichage ---
    @Override
    public void update(Observable obs) {
        if (obs instanceof ArticleAVendre) {
            ArticleAVendre updatedArticle = (ArticleAVendre) obs;
            
            double newPrice = updatedArticle.getPrice();
            String currentBidder = updatedArticle.getCurrentBestBidderName();
            Map<String, Double> history = updatedArticle.getAllBidsHistory(); 
            
            // Calcul des différences pour l'affichage des marges
            double reservePrice = updatedArticle.getReservePrice();
            
            // Marge Seuil Max Personnel : Combien il reste avant d'atteindre le seuil maximal de l'enchérisseur
            double margeSeuilMax = this.seuilMax - newPrice;
            
            // Marge Prix de Réserve : Combien il reste (ou dépasse) avant d'atteindre le prix de réserve du vendeur
            double margeReserve = reservePrice - newPrice; 
            
            // 1. Mettre à jour les labels principaux (Prix)
            articleNameLabel.setText("Article: " + updatedArticle.getName() + 
                                     " | Meilleur Enchérisseur: " + currentBidder);
            currentPriceLabel.setText(String.format("%.2f €", newPrice)); // Affichage en gros
            
            // Mettre en évidence si l'utilisateur est le meilleur enchérisseur
            currentPriceLabel.setForeground(currentBidder.equals(this.name) ? SUCCESS_COLOR : WARNING_COLOR);
            
            // 2. Mise à jour du panneau d'information (Argent et Seuil Max Personnel)
            // L'argent ne diminue pas ici, mais nous montrons ce qu'il reste pour l'information
            String infoText = String.format("<html>" + 
                "<b>Argent Disponible:</b> <span style='color:green;'>%.2f €</span> | " +
                "<b>Seuil Max Personnel:</b> <span style='color:blue;'>%.2f €</span>" +
                "</html>", this.argentDisponible, this.seuilMax);
            
            infoLabel.setText(infoText);


            // 3. Mise à jour de l'historique des enchères
            StringBuilder sb = new StringBuilder();
            
            List<Map.Entry<String, Double>> sortedBids = new ArrayList<>(history.entrySet());
            sortedBids.sort(Map.Entry.<String, Double>comparingByValue(Comparator.reverseOrder()));
            
            for (Map.Entry<String, Double> entry : sortedBids) {
                String name = entry.getKey();
                double bid = entry.getValue();
                String status = name.equals(currentBidder) ? " (MEILLEUR)" : "";
                sb.append(String.format("%-10s: %.2f €%s\n", name, bid, status));
            }
            historyTextArea.setText(sb.toString());
            
            // 4. Gestion de la Clôture et Affichage des Marges (winnerLabel)
            if (updatedArticle.isClosed()) {
                // Afficher le résultat final
                winnerLabel.setText("🚨 FIN DES ENCHÈRES: " + updatedArticle.getFinalResult() + " 🚨");
                winnerLabel.setForeground(updatedArticle.getPrice() >= updatedArticle.getReservePrice() ? SUCCESS_COLOR : WARNING_COLOR);
                
                // Désactiver toutes les interactions
                bidButton.setEnabled(false);
                updateSeuilButton.setEnabled(false);
                supplementaryBidField.setEnabled(false);
                newSeuilField.setEnabled(false);
            } else {
                // Enchères en cours : Affichage des marges
                
                // Marge Seuil Max : Reste combien avant d'atteindre le seuil Max personnel (Bleu si positif, Rouge si déjà atteint/dépassé, bien que la validation l'empêche)
                String seuilMaxDisplay = String.format("Reste Seuil Max: <span style='color:%s;'>%.2f €</span>", 
                                                       margeSeuilMax > 0 ? "blue" : "red", margeSeuilMax);
                
                // Marge Réserve : Reste combien avant d'atteindre le prix de réserve du vendeur (Rouge si pas atteint, Vert si atteint/dépassé)
                String reserveColor = margeReserve > 0 ? "red" : "green";
                // Afficher la différence (négative si atteinte) ou le montant restant
                String reserveDisplay = String.format("Reste Prix Réserve: <span style='color:%s;'>%.2f €</span>", 
                                                      reserveColor, margeReserve);

                String newStatus = String.format("<html>Statut: Enchères en cours | %s | %s</html>", 
                                                  seuilMaxDisplay, reserveDisplay);
                
                winnerLabel.setText(newStatus);
                winnerLabel.setForeground(Color.BLACK); // Le statut complet est stylisé en HTML
                
                // S'assurer que les interactions sont activées
                bidButton.setEnabled(true);
                updateSeuilButton.setEnabled(true);
                supplementaryBidField.setEnabled(true);
                newSeuilField.setEnabled(true);
            }
        }
    }
}