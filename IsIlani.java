package zehrabark;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class IsIlani {

    private final String sirketAdi;
    private final String pozisyonAdi;
    private final String departman;
    private final String calismaSekli;
    private final String aciklama;
    private List<String> kriterler;
    private double gecmeNotu;
    private final LocalDate acilisTarihi;
    private LocalDate kapanisTarihi;
    private boolean ilanAktifMi;

    public IsIlani() {
        this("Genel Pozisyon", "Belirtilmedi", "Hibrit",
                "Görev tanımı henüz girilmemiştir.", new ArrayList<>(),
                70.0, LocalDate.now(), null, true);
    }

    public IsIlani(String pozisyonAdi, String departman, String calismaSekli,
            String aciklama, double gecmeNotu, LocalDate acilisTarihi) {
        this(pozisyonAdi, departman, calismaSekli, aciklama, new ArrayList<>(),
                gecmeNotu, acilisTarihi, null, true);
    }

    public IsIlani(String pozisyonAdi, String departman, String calismaSekli,
            String aciklama, double gecmeNotu, LocalDate acilisTarihi,
            LocalDate kapanisTarihi, boolean ilanAktifMi) {
        this(pozisyonAdi, departman, calismaSekli, aciklama, new ArrayList<>(),
                gecmeNotu, acilisTarihi, kapanisTarihi, ilanAktifMi);
    }

    public IsIlani(String pozisyonAdi, String departman, String calismaSekli,
            String aciklama, List<String> kriterler, double gecmeNotu, LocalDate acilisTarihi) {
        this(pozisyonAdi, departman, calismaSekli, aciklama, kriterler,
                gecmeNotu, acilisTarihi, null, true);
    }

    public IsIlani(String pozisyonAdi, String departman, String calismaSekli,
            String aciklama, List<String> kriterler, double gecmeNotu,
            LocalDate acilisTarihi, LocalDate kapanisTarihi, boolean ilanAktifMi) {
        this(SistemVerileri.VARSAYILAN_SIRKET, pozisyonAdi, departman, calismaSekli,
                aciklama, kriterler, gecmeNotu, acilisTarihi, kapanisTarihi, ilanAktifMi);
    }

    public IsIlani(String sirketAdi, String pozisyonAdi, String departman,
            String calismaSekli, String aciklama, List<String> kriterler,
            double gecmeNotu, LocalDate acilisTarihi) {
        this(sirketAdi, pozisyonAdi, departman, calismaSekli, aciklama,
                kriterler, gecmeNotu, acilisTarihi, null, true);
    }

    public IsIlani(String sirketAdi, String pozisyonAdi, String departman,
            String calismaSekli, String aciklama, List<String> kriterler,
            double gecmeNotu, LocalDate acilisTarihi, LocalDate kapanisTarihi,
            boolean ilanAktifMi) {
        this.sirketAdi = sirketAdi;
        this.pozisyonAdi = pozisyonAdi;
        this.departman = departman;
        this.calismaSekli = calismaSekli;
        this.aciklama = aciklama;
        this.kriterler = (kriterler == null) ? new ArrayList<>() : new ArrayList<>(kriterler);
        this.gecmeNotu = gecmeNotu;
        this.acilisTarihi = acilisTarihi;
        this.kapanisTarihi = kapanisTarihi;
        this.ilanAktifMi = ilanAktifMi;
    }

    public String getSirketAdi() { return sirketAdi; }
    public String getPozisyonAdi() { return pozisyonAdi; }
    public String getDepartman() { return departman; }
    public String getCalismaSekli() { return calismaSekli; }
    public String getAciklama() { return aciklama; }

    public List<String> getKriterler() {
        return new ArrayList<>(kriterler);
    }

    public void setKriterler(List<String> kriterler) {
        this.kriterler = (kriterler == null) ? new ArrayList<>() : new ArrayList<>(kriterler);
    }

    public double getGecmeNotu() { return gecmeNotu; }
    public void setGecmeNotu(double gecmeNotu) { this.gecmeNotu = gecmeNotu; }
    public LocalDate getAcilisTarihi() { return acilisTarihi; }
    public LocalDate getKapanisTarihi() { return kapanisTarihi; }
    public boolean isIlanAktifMi() { return ilanAktifMi; }

    public void ilaniKapat() {
        this.ilanAktifMi = false;
        this.kapanisTarihi = LocalDate.now();
    }

    public void ilaniAc() {
        this.ilanAktifMi = true;
        this.kapanisTarihi = null;
    }

    @Override
    public String toString() {
        return pozisyonAdi;
    }
}