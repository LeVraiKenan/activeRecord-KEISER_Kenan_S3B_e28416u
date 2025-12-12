package test;

import activeRecord.DBConnection;
import org.junit.jupiter.api.Test;
import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.*;

public class TestDBConnection {

    @Test
    public void testSingletonInstance() {
        DBConnection db1 = DBConnection.getInstance();
        DBConnection db2 = DBConnection.getInstance();

        assertSame(db1, db2, "active_record.DBConnection doit être un singleton");
    }

    @Test
    public void testUniqueConnectionObject() {
        DBConnection db = DBConnection.getInstance();
        Connection c1 = db.getConnection();
        Connection c2 = db.getConnection();

        assertSame(c1, c2, "getConnection() doit retourner la même connexion");
    }

    @Test
    public void testConnectionType() {
        DBConnection db = DBConnection.getInstance();
        Connection c = db.getConnection();

        assertNotNull(c, "La connexion ne doit pas être nulle");
        assertTrue(c instanceof Connection, "La connexion doit être de type java.sql.Connection");
    }

    @Test
    public void testSetNomDBChangesConnection() {
        DBConnection db = DBConnection.getInstance();

        Connection oldConn = db.getConnection();

        db.setNomDB("test");

        Connection newConn = db.getConnection();

        assertNotSame(oldConn, newConn,
                "Changer la base via setNomDB doit créer une nouvelle connexion");

        db.setNomDB("testpersonne");
    }
}
