import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class CommandeRepository {
    private static final String SQL = "INSERT INTO commandes "
        + "(client, produit, categorie, quantite, prix_unitaire, mode_paiement, total_ht, total_ttc) "
        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    public void enregistrer(String client, String produit, String categorie, int quantite,
                            double prixUnitaire, String modePaiement, TotalCommande total) throws SQLException {
        String url = System.getenv().getOrDefault("SHOPSMART_URL", "jdbc:mysql://localhost:3306/shopsmart_tp");
        String user = System.getenv().getOrDefault("SHOPSMART_USER", "shopsmart");
        String password = System.getenv("SHOPSMART_PASSWORD");
        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement stmt = conn.prepareStatement(SQL)) {
            stmt.setString(1, client);
            stmt.setString(2, produit);
            stmt.setString(3, categorie);
            stmt.setInt(4, quantite);
            stmt.setDouble(5, prixUnitaire);
            stmt.setString(6, modePaiement);
            stmt.setDouble(7, total.totalHT());
            stmt.setDouble(8, total.totalTTC());
            stmt.executeUpdate();
            System.out.println("BDD -> commande enregistrée pour " + client);
        }

    }
}
