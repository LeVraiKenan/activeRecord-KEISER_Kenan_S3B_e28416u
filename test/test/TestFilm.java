package test;

import activeRecord.Film;
import activeRecord.Personne;
import org.junit.jupiter.api.*;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class TestFilm {

    @BeforeEach
    public void setUp() {
        Film.deleteTable();
        Personne.deleteTable();

        Personne.createTable();
        Film.createTable();

        Personne p1 = new Personne("Spielberg", "Steven");
        p1.save();
        Personne p2 = new Personne("Scott", "Ridley");
        p2.save();

        Film f1 = new Film("Jurassic Park", p1);
        f1.save();
        Film f2 = new Film("Alien", p2);
        f2.save();
    }

    @AfterEach
    public void tearDown() {
        Film.deleteTable();

        Personne.deleteTable();
    }

    @Test
    public void testFindById() {
        Film f = Film.findById(1);
        assertNotNull(f, "Le film avec id=1 ne devrait pas être null");
        assertEquals("Jurassic Park", f.getTitre(), "Le titre du film devrait être 'Jurassic Park'");
    }

    @Test
    public void testGetRealisateur() {
        Film f = Film.findById(1);
        Personne rea = f.getRealisateur();
        assertNotNull(rea, "Le réalisateur ne devrait pas être null");
        assertEquals("Spielberg", rea.getNom(), "Le nom du réalisateur devrait être 'Spielberg'");
        assertEquals("Steven", rea.getPrenom(), "Le prénom du réalisateur devrait être 'Steven'");
    }

    @Test
    public void testFindByRealisateur() {
        Personne p = Personne.findById(1);
        ArrayList<Film> films = Film.findByRealisateur(p);
        assertNotNull(films, "La liste de films ne devrait pas être null");
        assertFalse(films.isEmpty(), "Spielberg devrait avoir au moins un film");

        boolean foundJurassicPark = films.stream()
                .anyMatch(f -> f.getTitre().equals("Jurassic Park"));
        assertTrue(foundJurassicPark, "La liste devrait contenir 'Jurassic Park'");
    }
}