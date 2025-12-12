package test;

import activeRecord.Personne;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class TestPersonne {

    @Test
    public void testFindAll() {
        ArrayList<Personne> personnes = Personne.findAll();

        assertNotNull(personnes, "La liste ne doit pas être nulle");
        assertTrue(personnes.size() > 0, "La table doit contenir au moins une personne");
    }

    @Test
    public void testFindById() {
        Personne p = Personne.findById(1);

        assertNotNull(p, "findById ne doit pas retourner null");

        assertEquals("Spielberg", p.getNom(), "Le nom de l'id 1 doit être Spielberg");
        assertEquals("Steven", p.getPrenom(), "Le prénom de l'id 1 doit être Steven");
    }

    @Test
    public void testFindByName() {
        ArrayList<Personne> liste = Personne.findByName("Spielberg");

        assertNotNull(liste, "La liste ne doit pas être nulle");
        assertTrue(liste.size() > 0, "Il doit exister des personnes nommées Spielberg");

        boolean allCorrect = liste.stream()
                .allMatch(p -> p.getNom().equals("Spielberg"));

        assertTrue(allCorrect, "Tous les tuples retournés doivent avoir pour nom Spielberg");
    }

    @BeforeEach
    public void setUp() {
        Personne.createTable();

        Personne p1 = new Personne("Spielberg", "Steven");
        p1.save();

        Personne p2 = new Personne("Scott", "Ridley");
        p2.save();

        Personne p3 = new Personne("Nolan", "Christopher");
        p3.save();
    }

    @AfterEach
    public void tearDown() {
        Personne.deleteTable();
    }
}
