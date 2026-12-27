package zehrabark;

import java.time.LocalDate;

public class StajyerAdayi extends Aday {

    private String egitimDurumu;

    public StajyerAdayi(int adayNo, String adSoyad, String telefon, String ePosta,
            String pozisyon, double gecmeNotu, String egitimDurumu,
            LocalDate basvuruTarihi, String kaynak, String hesapEPosta) {
        super(adayNo, adSoyad, telefon, ePosta, pozisyon, gecmeNotu, basvuruTarihi, kaynak, hesapEPosta);
        this.egitimDurumu = (egitimDurumu == null || egitimDurumu.trim().isEmpty())
                ? "Belirtilmedi" : egitimDurumu.trim();
    }

    public String getEgitimDurumu() {
        return egitimDurumu;
    }

    @Override
    public void ekBilgiGuncelle(String yeniEkBilgi) {
        if (yeniEkBilgi != null && yeniEkBilgi.trim().length() >= 2) {
            this.egitimDurumu = yeniEkBilgi.trim();
        }
    }

    @Override
    public String adayTuru() {
        return "Stajyer";
    }

    @Override
    public String ekBilgi() {
        return "Eğitim: " + egitimDurumu;
    }
}