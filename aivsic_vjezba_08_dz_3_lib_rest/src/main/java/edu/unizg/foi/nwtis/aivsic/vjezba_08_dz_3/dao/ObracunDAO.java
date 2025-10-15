package edu.unizg.foi.nwtis.aivsic.vjezba_08_dz_3.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import edu.unizg.foi.nwtis.podaci.Obracun;

public class ObracunDAO {
  private Connection vezaBP;

  public ObracunDAO(Connection vezaBP) {
    super();
    this.vezaBP = vezaBP;
  }

  public boolean dodaj(Obracun o) {
    String upit =
        "INSERT INTO obracuni (partner, id, jelo, kolicina, cijena, vrijeme) VALUES (?, ?, ?, ?, ?, ?)";
    try (PreparedStatement s = this.vezaBP.prepareStatement(upit)) {
      s.setInt(1, o.partner());
      s.setString(2, o.id());
      s.setBoolean(3, o.jelo());
      s.setFloat(4, o.kolicina());
      s.setFloat(5, o.cijena());
      s.setTimestamp(6, new Timestamp(o.vrijeme()));
      int brojAzuriranja = s.executeUpdate();
      return brojAzuriranja == 1;
    } catch (SQLException ex) {
      Logger.getLogger(ObracunDAO.class.getName()).log(Level.SEVERE, null, ex);
    }
    return false;
  }


  public List<Obracun> dohvatiSve() {
    String upit =
        "SELECT rb, partner, id, jelo, kolicina, cijena, vrijeme FROM obracuni ORDER BY vrijeme ASC";
    List<Obracun> obracuni = new ArrayList<>();
    try (PreparedStatement s = this.vezaBP.prepareStatement(upit)) {
      ResultSet rs = s.executeQuery();
      while (rs.next()) {
        int partner = rs.getInt("partner");
        String id = rs.getString("id");
        boolean jelo = rs.getBoolean("jelo");
        float kolicina = rs.getFloat("kolicina");
        float cijena = rs.getFloat("cijena");
        long vrijeme = rs.getTimestamp("vrijeme").getTime();

        Obracun o = new Obracun(partner, id, jelo, kolicina, cijena, vrijeme);
        obracuni.add(o);
      }
      return obracuni;
    } catch (SQLException ex) {
      Logger.getLogger(ObracunDAO.class.getName()).log(Level.SEVERE, null, ex);
    }
    return null;
  }


  public List<Obracun> dohvatiPoJelu(boolean jelo) {
    String upit =
        "SELECT rb, partner, id, jelo, kolicina, cijena, vrijeme FROM obracuni WHERE jelo = ? ORDER BY vrijeme ASC";
    List<Obracun> obracuni = new ArrayList<>();
    try (PreparedStatement s = this.vezaBP.prepareStatement(upit)) {
      s.setBoolean(1, jelo);
      ResultSet rs = s.executeQuery();
      while (rs.next()) {
        int partner = rs.getInt("partner");
        String id = rs.getString("id");
        boolean jelo1 = rs.getBoolean("jelo");
        float kolicina = rs.getFloat("kolicina");
        float cijena = rs.getFloat("cijena");
        long vrijeme = rs.getTimestamp("vrijeme").getTime();
        Obracun o = new Obracun(partner, id, jelo1, kolicina, cijena, vrijeme);

        obracuni.add(o);
      }
      return obracuni;
    } catch (SQLException ex) {
      Logger.getLogger(ObracunDAO.class.getName()).log(Level.SEVERE, null, ex);
    }
    return null;
  }


  public List<Obracun> dohvatiZaPartnera(int partnerId) {
    String upit =
        "SELECT rb, partner, id, jelo, kolicina, cijena, vrijeme FROM obracuni WHERE partner = ? ORDER BY vrijeme ASC";
    List<Obracun> obracuni = new ArrayList<>();
    try (PreparedStatement s = this.vezaBP.prepareStatement(upit)) {
      s.setInt(1, partnerId);
      ResultSet rs = s.executeQuery();
      while (rs.next()) {
        int partner = rs.getInt("partner");
        String id = rs.getString("id");
        boolean jelo = rs.getBoolean("jelo");
        float kolicina = rs.getFloat("kolicina");
        float cijena = rs.getFloat("cijena");
        long vrijeme = rs.getTimestamp("vrijeme").getTime();

        Obracun o = new Obracun(partner, id, jelo, kolicina, cijena, vrijeme);

        obracuni.add(o);
      }
      return obracuni;
    } catch (SQLException ex) {
      Logger.getLogger(ObracunDAO.class.getName()).log(Level.SEVERE, null, ex);
    }
    return null;
  }
}
