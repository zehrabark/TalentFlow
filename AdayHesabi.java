package zehrabark;

public class AdayHesabi {

    private String adSoyad;
    private String ePosta;
    private String telefon;
    private String sifre;
    private final String adayTuru;
    private String ekBilgi;

    public AdayHesabi(String adSoyad, String ePosta, String telefon,
                      String sifre, String adayTuru, String ekBilgi) {
        this.adSoyad = adSoyad;
        this.ePosta = ePosta;
        this.telefon = telefon;
        this.sifre = sifre;
        this.adayTuru = adayTuru;
        this.ekBilgi = ekBilgi;
    }

    public String getAdSoyad() {
        return adSoyad;
    }

    public String getEPosta() {
        return ePosta;
    }

    public String getTelefon() {
        return telefon;
    }

    public String getAdayTuru() {
        return adayTuru;
    }

    public String getEkBilgi() {
        return ekBilgi;
    }

    public boolean sifreDogruMu(String girilenSifre) {
        return sifre != null && sifre.equals(girilenSifre);
    }

    public void bilgileriGuncelle(String adSoyad, String ePosta, String telefon, String ekBilgi) {
        this.adSoyad = adSoyad;
        this.ePosta = ePosta;
        this.telefon = telefon;
        this.ekBilgi = ekBilgi;
    }

    public void setSifre(String yeniSifre) {
        this.sifre = yeniSifre;
    }
}