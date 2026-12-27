package zehrabark;

import java.time.LocalDate;

public abstract class Aday implements Degerlendirilebilir {

    public static final String[] ASAMALAR = {
        "Başvuru Alındı", "Mülakat", "Değerlendirme", "Sonuçlandı"
    };

    private final int adayNo;
    private String adSoyad;
    private String telefon;
    private String ePosta;
    private final String pozisyon;
    private final LocalDate basvuruTarihi;
    private final String kaynak;
    private String hesapEPosta;

    private int asamaIndeksi;
    private double degerlendirmeNotu;
    private double gecmeNotu;
    private String ikNotu;
    private boolean onElemedeElendi;
    private String onYazi;
    private String kriterOzeti;
    private String kriterDetayi;

    public Aday() {
        this(0, "Belirtilmedi", "05000000000", "belirtilmedi@ornek.com",
                "Genel Pozisyon", 70.0, LocalDate.now(), "Manuel / Referans", "belirtilmedi@ornek.com");
    }

    public Aday(int adayNo, String adSoyad, String telefon, String ePosta,
            String pozisyon, double gecmeNotu, LocalDate basvuruTarihi,
            String kaynak, String hesapEPosta) {
        this.adayNo = adayNo;
        this.adSoyad = adSoyad;
        this.telefon = telefon;
        this.ePosta = ePosta;
        this.pozisyon = pozisyon;
        this.gecmeNotu = gecmeNotu;
        this.basvuruTarihi = (basvuruTarihi == null) ? LocalDate.now() : basvuruTarihi;
        this.kaynak = (kaynak == null || kaynak.trim().isEmpty()) ? "Manuel / Referans" : kaynak;
        this.hesapEPosta = (hesapEPosta == null) ? ePosta : hesapEPosta;
        this.asamaIndeksi = 0;
        this.degerlendirmeNotu = 0;
        this.ikNotu = "";
        this.onElemedeElendi = false;
        this.onYazi = "";
        this.kriterOzeti = "";
        this.kriterDetayi = "";
    }

    public abstract String adayTuru();
    public abstract String ekBilgi();

    public void hesapBilgileriniGuncelle(String adSoyad, String telefon,
            String ePosta, String hesapEPosta) {
        if (adSoyad != null && !adSoyad.trim().isEmpty()) {
            this.adSoyad = adSoyad.trim();
        }
        if (telefon != null && !telefon.trim().isEmpty()) {
            this.telefon = telefon.trim();
        }
        if (ePosta != null && !ePosta.trim().isEmpty()) {
            this.ePosta = ePosta.trim();
        }
        if (hesapEPosta != null && !hesapEPosta.trim().isEmpty()) {
            this.hesapEPosta = hesapEPosta.trim();
        }
    }

    public void ekBilgiGuncelle(String yeniEkBilgi) {
        // Alt sınıflarda (StajyerAdayi / DeneyimliAday) override edilir.
    }

    public int getAdayNo() { return adayNo; }
    public String getAdSoyad() { return adSoyad; }
    public String getTelefon() { return telefon; }
    public String getEPosta() { return ePosta; }
    public String getPozisyon() { return pozisyon; }
    public LocalDate getBasvuruTarihi() { return basvuruTarihi; }
    public String getKaynak() { return kaynak; }
    public String getHesapEPosta() { return hesapEPosta; }
    public int getAsamaIndeksi() { return asamaIndeksi; }
    public String getAsama() { return ASAMALAR[asamaIndeksi]; }
    public double getDegerlendirmeNotu() { return degerlendirmeNotu; }
    public void setDegerlendirmeNotu(double degerlendirmeNotu) { this.degerlendirmeNotu = degerlendirmeNotu; }
    public double getGecmeNotu() { return gecmeNotu; }
    public void setGecmeNotu(double gecmeNotu) { this.gecmeNotu = gecmeNotu; }
    public String getIkNotu() { return ikNotu; }
    public void setIkNotu(String ikNotu) { this.ikNotu = (ikNotu == null) ? "" : ikNotu.trim(); }
    public boolean isOnElemedeElendi() { return onElemedeElendi; }
    public String getOnYazi() { return onYazi; }
    public void setOnYazi(String onYazi) { this.onYazi = (onYazi == null) ? "" : onYazi.trim(); }
    public String getKriterOzeti() { return kriterOzeti; }
    public String getKriterDetayi() { return kriterDetayi; }

    public void setKriterBilgisi(String ozet, String detay) {
        this.kriterOzeti = (ozet == null) ? "" : ozet.trim();
        this.kriterDetayi = (detay == null) ? "" : detay.trim();
    }

    public boolean notDuzenlenebilirMi() {
        return asamaIndeksi == 1 || asamaIndeksi == 2;
    }

    @Override
    public String degerlendirmeSonucu() {
        if (onElemedeElendi) {
            return "Olumsuz";
        }
        if (degerlendirmeNotu <= 0) {
            return "Beklemede";
        }
        return (degerlendirmeNotu >= gecmeNotu) ? "Olumlu" : "Olumsuz";
    }

    public String kararEtiketi() {
        if (onElemedeElendi) {
            return "Olumsuz (Ön Eleme)";
        }
        return degerlendirmeSonucu();
    }

    public String adayGorunurSonuc() {
        if (asamaIndeksi < 3) {
            return "Değerlendirmede";
        }
        return degerlendirmeSonucu();
    }

    public boolean onElemedeEle(String gerekce) {
        if (asamaIndeksi != 0) {
            return false;
        }
        if (gerekce == null || gerekce.trim().length() < 3) {
            return false;
        }
        this.onElemedeElendi = true;
        this.asamaIndeksi = 3;
        this.degerlendirmeNotu = 0;
        this.ikNotu = "Ön Eleme Gerekçesi: " + gerekce.trim();
        return true;
    }

    public String ilerlemeKontrol() {
        if (asamaIndeksi == 0) {
            if (ikNotu.trim().length() < 3) {
                return "Mülakat aşamasına almak için önce kısa bir ön inceleme notu girin.";
            }
            return null;
        }
        if (asamaIndeksi == 1) {
            if (degerlendirmeNotu <= 0) {
                return "Değerlendirmeye geçirmek için mülakat puanı (1–100) girilmelidir.";
            }
            return null;
        }
        if (asamaIndeksi == 2) {
            if (degerlendirmeNotu <= 0) {
                return "Sonuçlandırmak için geçerli bir puan (1–100) gereklidir.";
            }
            if (ikNotu.trim().length() < 3) {
                return "Sonuçlandırmak için İK değerlendirme yorumu girilmelidir.";
            }
            return null;
        }
        return "Aday zaten son aşamadadır.";
    }

    public boolean asamaIlerlet() {
        if (ilerlemeKontrol() != null) {
            return false;
        }
        asamaIndeksi++;
        return true;
    }

    public boolean asamaGeriAl() {
        if (asamaIndeksi <= 0) {
            return false;
        }
        if (asamaIndeksi == 3 && onElemedeElendi) {
            onElemedeElendi = false;
            asamaIndeksi = 0;
            return true;
        }
        asamaIndeksi--;
        return true;
    }

    void baslangicDurumuAyarla(int asamaIndeksi, double not, String ikNotu) {
        this.asamaIndeksi = Math.max(0, Math.min(3, asamaIndeksi));
        this.degerlendirmeNotu = not;
        this.ikNotu = (ikNotu == null) ? "" : ikNotu;
    }

    void baslangicBasvuruBilgisi(String onYazi, String kriterOzeti, String kriterDetayi) {
        this.onYazi = (onYazi == null) ? "" : onYazi;
        this.kriterOzeti = (kriterOzeti == null) ? "" : kriterOzeti;
        this.kriterDetayi = (kriterDetayi == null) ? "" : kriterDetayi;
    }
}