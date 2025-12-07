package LastOne.view;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.FlowLayout;

import LastOne.controller.ArticleController;
import LastOne.model.Article;
import LastOne.model.Observable;

// On renomme la classe Consommateur pour plus de clarté
public class Consommateur extends JFrame implements Observer {
    
    private ArticleController control;
    private Article article; // Le Modèle (Observable)
    
    // Ce champ sert à la fois d'affichage du prix actuel ET de zone de saisie
    private JTextField priceTextField = new JTextField(10); 
    
    // Le constructeur est renommé pour correspondre à la classe Consommateur
    public Consommateur(String title, ArticleController controller, Article a) {
        super(title);
        this.control = controller;
        this.article = a;
        
        // 1. La Vue s'enregistre auprès du Modèle (Observable)
        this.article.addObservers(this);

        // --- Configuration de l'interface ---
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new FlowLayout()); 

        // Section Affichage/Saisie du Prix
        JPanel pricePanel = new JPanel();
        pricePanel.add(new JLabel("Prix de l'Article: "));
        
        // Affichage initial du prix
        priceTextField.setText(this.article.getPrice() + "");
        priceTextField.setEditable(true); // Permet à l'utilisateur de saisir un nouveau prix
        pricePanel.add(priceTextField);
        add(pricePanel);
        
        // Section Boutons
        JPanel buttonPanel = new JPanel();
        
        JButton setPriceButton = new JButton("Définir le Prix");
        JButton exitJButton = new JButton("Quitter");

        // --- 2. Logique des Actions (Événements) ---
        
        // ActionListener pour définir un nouveau prix
        setPriceButton.addActionListener(e -> {
            try {
                // Récupérer la valeur saisie
                String newPriceText = priceTextField.getText();
                double newPrice = Double.parseDouble(newPriceText);
                
                // 3. Appel du Contrôleur pour modifier le Modèle
                // Si la modification est acceptée, le Modèle notifiera cette Vue et les autres.
                control.handleSetNewPrice(newPrice);
                
            } catch (NumberFormatException ex) {
                // Gérer l'erreur si l'entrée n'est pas un nombre
                JOptionPane.showMessageDialog(this, 
                    "Erreur : Veuillez entrer un nombre valide pour le prix.", 
                    "Erreur d'entrée", 
                    JOptionPane.ERROR_MESSAGE);
                    
                // Réafficher la valeur correcte du Modèle en cas d'erreur de saisie
                priceTextField.setText(this.article.getPrice() + ""); 
            }
        });
        
        exitJButton.addActionListener(e -> System.exit(0));

        // Ajout des composants
        buttonPanel.add(setPriceButton);
        buttonPanel.add(exitJButton);
        add(buttonPanel);
        
        pack(); // Ajuste la taille de la fenêtre aux composants
        setLocationRelativeTo(null); // Centre la fenêtre
        setVisible(true);
    }

    // --- 4. Mise à jour (Réaction aux changements du Modèle) ---
    /**
     * Cette méthode est appelée par l'Observable (Article) chaque fois que 
     * son prix change. Elle met à jour l'affichage de cette Vue.
     * * @param obs L'objet Observable (qui est l'Article dans ce cas).
     */
    @Override
    public void update(Observable obs) {
        // Vérification de l'Observable pour s'assurer que c'est bien l'Article
        if (obs == this.article) {
            // Mettre à jour le JTextField avec le nouveau prix du Modèle
            this.priceTextField.setText(this.article.getPrice() + "");
            System.out.println("Vue " + getTitle() + " mise à jour. Nouveau prix: " + this.article.getPrice());
        }
    }
}