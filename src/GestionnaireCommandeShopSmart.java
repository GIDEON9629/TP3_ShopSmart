import java.sql.SQLException;
import java.util.Map;

public class GestionnaireCommandeShopSmart {
    private final CalculateurPrix prix = new CalculateurPrix();
    private final CommandeRepository commandes = new CommandeRepository();
    private final FactureService factures = new FactureService();
    private final NotificationService notifications = new NotificationService();
    private final JournalService journal = new JournalService();
    private final Map<String, ModePaiement> modes = Map.of(
        "CB", new PaiementCB(),
        "PAYPAL", new PaiementPayPal(),
        "VIREMENT", new PaiementVirement()
    );

    public void traiterCommande(String client, String produit, String categorie,
                                 int quantite, double prixUnitaire, String modePaiement) throws SQLException {
        TotalCommande total = prix.calculerPourCategorie(categorie, quantite, prixUnitaire);
        ModePaiement paiement = modes.get(modePaiement);
        if (paiement == null) {
            throw new IllegalArgumentException("Mode de paiement inconnu : " + modePaiement);
        }
        paiement.payer(total.totalTTC());
        commandes.enregistrer(client, produit, categorie, quantite, prixUnitaire, modePaiement, total);
        factures.afficher(client, produit, categorie, quantite, total.totalHT(), total.totalTTC());
        notifications.confirmer(client, produit, total.totalTTC());
        journal.journaliser(client, produit, modePaiement);
    }

    public static void main(String[] args) throws SQLException {
        GestionnaireCommandeShopSmart gestionnaire = new GestionnaireCommandeShopSmart();
        gestionnaire.traiterCommande("Amina", "Casque Bluetooth", "ELECTRONIQUE", 3, 40.0, "CB");
        gestionnaire.traiterCommande("Karim", "T-shirt ShopSmart", "VETEMENT", 2, 15.0, "PAYPAL");
        gestionnaire.traiterCommande("Sofia", "Panier de fruits", "ALIMENTAIRE", 6, 8.0, "VIREMENT");
    }
}
