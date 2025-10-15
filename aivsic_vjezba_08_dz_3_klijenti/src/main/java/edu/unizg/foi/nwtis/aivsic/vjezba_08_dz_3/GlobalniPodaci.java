package edu.unizg.foi.nwtis.aivsic.vjezba_08_dz_3;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class GlobalniPodaci {
  private int brojObracuna = 0;
  private Map<Integer, Integer> brojOtvorenihNarudzbi = new ConcurrentHashMap<>();
  private Map<Integer, Integer> brojRacuna = new ConcurrentHashMap<>();


  public int getBrojObracuna() {
    return brojObracuna;
  }

  public void setBrojObracuna(int broj) {
    this.brojObracuna = broj;
  }

  public int getBrojOtvorenihNarudzbi(Integer partner) {
    return brojOtvorenihNarudzbi.getOrDefault(partner, 0);
  }

  public void setBrojOtvorenihNarudzbi(Integer partner, int broj) {
    brojOtvorenihNarudzbi.put(partner, broj);
  }

  public int getBrojRacuna(Integer partner) {
    return brojRacuna.getOrDefault(partner, 0);
  }

  public void setBrojRacuna(Integer partner, int broj) {
    brojRacuna.put(partner, broj);
  }

  public void povecajBrojObracuna() {
    brojObracuna++;
  }

  public void povecajBrojOtvorenihNarudzbi(Integer partner) {
    brojOtvorenihNarudzbi.merge(partner, 1, Integer::sum);
  }

  public void smanjiBrojOtvorenihNarudzbi(Integer partner) {
    brojOtvorenihNarudzbi.computeIfPresent(partner, (k, v) -> v > 0 ? v - 1 : 0);
  }

  public void povecajBrojRacuna(Integer partner) {
    brojRacuna.merge(partner, 1, Integer::sum);
  }

}
