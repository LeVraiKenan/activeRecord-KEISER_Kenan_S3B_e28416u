package activeRecord;

import java.sql.*;
import java.util.ArrayList;

public class Personne {

    private int id;
    private String nom;
    private String prenom;

    public Personne(String n, String p) {
        this.nom = n;
        this.prenom = p;
        this.id = -1;
    }

    public void save() {
        try {
            Connection db = DBConnection.getInstance().getConnection();
            if (this.id == -1) {
                saveNew(db);
            } else {
                update(db);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur SQL : " + e.getMessage());
        }
    }

    private void saveNew(Connection db) throws SQLException {
        String sql = "INSERT INTO personne (nom, prenom) VALUES (?, ?)";
        PreparedStatement ps = db.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        ps.setString(1, this.nom);
        ps.setString(2, this.prenom);
        ps.executeUpdate();
        ResultSet rs = ps.getGeneratedKeys();
        if (rs.next()) {
            this.id = rs.getInt(1);
        }
    }

    private void update(Connection db) throws SQLException {
        String sql = "UPDATE personne SET nom=?, prenom=? WHERE id=?";
        PreparedStatement ps = db.prepareStatement(sql);
        ps.setString(1, this.nom);
        ps.setString(2, this.prenom);
        ps.setInt(3, this.id);
        ps.executeUpdate();
    }


    public void delete() {
        try {
            if (this.id == -1) return;
            Connection db = DBConnection.getInstance().getConnection();
            String sql = "DELETE FROM Personne WHERE id=?";
            PreparedStatement ps = db.prepareStatement(sql);
            ps.setInt(1, this.id);
            ps.executeUpdate();
            this.id = -1;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur SQL : " + e.getMessage());
        }
    }

    public static ArrayList<Personne> findAll() {
        try {
            ArrayList<Personne> personne = new ArrayList<>();
            Connection db = DBConnection.getInstance().getConnection();

            String SQLPrep = "SELECT * FROM Personne;";
            PreparedStatement preparedStatement = db.prepareStatement(SQLPrep);
            preparedStatement.execute();
            ResultSet rs = preparedStatement.getResultSet();
            while (rs.next()) {
                String nom = rs.getString("nom");
                String prenom = rs.getString("prenom");
                int id = rs.getInt("id");
                System.out.println("-> (" + id + ") " + nom + ", " + prenom);
                personne.add(new Personne(nom, prenom));
            }
            return personne;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur SQL : " + e.getMessage());
        }
    }

    public static Personne findById(int id) {
        try {
            Connection db = DBConnection.getInstance().getConnection();
            String SQLPrep = "SELECT * FROM Personne WHERE id=?";
            PreparedStatement preparedStatement = db.prepareStatement(SQLPrep);
            preparedStatement.setInt(1, id);
            ResultSet rs = preparedStatement.executeQuery();

            if (rs.next()) {
                Personne p = new Personne(rs.getString("nom"), rs.getString("prenom"));
                p.id = rs.getInt("id");
                return p;
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur SQL : " + e.getMessage());
        }
    }

    public static ArrayList<Personne> findByName(String nom) {
        try {
            ArrayList<Personne> personne = new ArrayList<>();
            Connection db = DBConnection.getInstance().getConnection();

            String SQLPrep = "SELECT * FROM Personne WHERE nom=?;";
            PreparedStatement preparedStatement = db.prepareStatement(SQLPrep);
            preparedStatement.setString(1, nom);
            preparedStatement.execute();
            ResultSet rs = preparedStatement.getResultSet();
            while (rs.next()) {
                String prenom = rs.getString("prenom");
                int id = rs.getInt("id");
                System.out.println("-> (" + id + ") " + nom + ", " + prenom);
                personne.add(new Personne(nom, prenom));
            }
            return personne;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur SQL : " + e.getMessage());
        }
    }

    public static void deleteTable() {
        try {
            Connection db = DBConnection.getInstance().getConnection();
            String sql = "DROP TABLE IF EXISTS Personne";
            Statement stmt = db.createStatement();
            stmt.executeUpdate(sql);
        } catch (SQLException e) {
            System.err.println("Note: Table Personne n'existait pas ou ne pouvait pas être supprimée: " + e.getMessage());
        }
    }

    public static void createTable() {
        try {
            Connection db = DBConnection.getInstance().getConnection();
            String create = "CREATE TABLE IF NOT EXISTS Personne (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY," +
                    "nom VARCHAR(40) NOT NULL," +
                    "prenom VARCHAR(40) NOT NULL" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=latin1";
            Statement stmt = db.createStatement();
            stmt.executeUpdate(create);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur SQL : " + e.getMessage());
        }
    }

    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }
}
