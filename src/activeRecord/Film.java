package activeRecord;

import java.sql.*;
import java.util.ArrayList;

public class Film {
    private int id;
    private String titre;
    private int id_rea;

    public Film(String titre, Personne realisateur) {
        if (realisateur.getId() == -1) {
            throw new RealisateurAbsentException("Le réalisateur doit être sauvegardé dans la base avant d'être associé à un film");
        }
        this.titre = titre;
        this.id_rea = realisateur.getId();
        this.id = -1;
    }

    private Film(int id, String titre, int id_rea) {
        this.id = id;
        this.titre = titre;
        this.id_rea = id_rea;
    }

    public void save() {
        try {
            Connection db = DBConnection.getInstance().getConnection();
            if (this.id == -1) {
                String sql = "INSERT INTO Film (titre, id_rea) VALUES (?, ?)";
                PreparedStatement ps = db.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                ps.setString(1, this.titre);
                ps.setInt(2, this.id_rea);
                ps.executeUpdate();
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) this.id = rs.getInt(1);
            } else {
                String sql = "UPDATE Film SET titre=?, id_rea=? WHERE id=?";
                PreparedStatement ps = db.prepareStatement(sql);
                ps.setString(1, this.titre);
                ps.setInt(2, this.id_rea);
                ps.setInt(3, this.id);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur SQL : " + e.getMessage());
        }
    }

    public void delete() {
        try {
            if (this.id == -1) return;
            Connection db = DBConnection.getInstance().getConnection();
            String sql = "DELETE FROM Film WHERE id=?";
            PreparedStatement ps = db.prepareStatement(sql);
            ps.setInt(1, this.id);
            ps.executeUpdate();
            this.id = -1;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur SQL : " + e.getMessage());
        }
    }

    public static Film findById(int id) {
        try {
            Connection db = DBConnection.getInstance().getConnection();
            String sql = "SELECT * FROM Film WHERE id=?";
            PreparedStatement ps = db.prepareStatement(sql);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Film(rs.getInt("id"), rs.getString("titre"), rs.getInt("id_rea"));
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur SQL : " + e.getMessage());
        }
    }

    public Personne getRealisateur() {
        return Personne.findById(this.id_rea);
    }

    public static ArrayList<Film> findByRealisateur(Personne p) {
        ArrayList<Film> films = new ArrayList<>();
        try {
            Connection db = DBConnection.getInstance().getConnection();
            String sql = "SELECT * FROM Film WHERE id_rea=?";
            PreparedStatement ps = db.prepareStatement(sql);
            ps.setInt(1, p.getId());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                films.add(new Film(rs.getInt("id"), rs.getString("titre"), rs.getInt("id_rea")));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur SQL : " + e.getMessage());
        }
        return films;
    }

    public static void deleteTable() {
        try {
            Connection db = DBConnection.getInstance().getConnection();
            String sql = "DROP TABLE IF EXISTS Film";
            Statement stmt = db.createStatement();
            stmt.executeUpdate(sql);
        } catch (SQLException e) {
            System.err.println("Note: Table Film n'existait pas ou ne pouvait pas être supprimée: " + e.getMessage());
        }
    }

    public static void createTable() {
        try {
            Connection db = DBConnection.getInstance().getConnection();

            String sql = "CREATE TABLE IF NOT EXISTS Film (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY," +
                    "titre VARCHAR(40) NOT NULL," +
                    "id_rea INT," +
                    "FOREIGN KEY (id_rea) REFERENCES Personne(id)" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=latin1";
            Statement stmt = db.createStatement();
            stmt.executeUpdate(sql);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur SQL : " + e.getMessage());
        }
    }

    public int getId() { return id; }
    public String getTitre() { return titre; }

    public void setTitre(String titre) { this.titre = titre; }
}