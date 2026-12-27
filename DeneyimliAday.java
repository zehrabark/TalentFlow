package zehrabark;

import java.time.LocalDate;

public class DeneyimliAday extends Aday {

    private int tecrubeYili;

    public DeneyimliAday(int adayNo, String adSoyad, String telefon, String ePosta,
            String pozisyon, double gecmeNotu, int tecrubeYili,
            LocalDate basvuruTarihi, String kaynak, String hesapEPosta) {
        super(adayNo, adSoyad, telefon, ePosta, pozisyon, gecmeNotu, basvuruTarihi, kaynak, hesapEPosta);
        this.tecrubeYili = tecrubeYili;
    }

    @Override
    public void ekBilgiGuncelle(String yeniEkBilgi) {
        if (yeniEkBilgi == null) return;
        try {
            int yil = Integer.parseInt(yeniEkBilgi.replaceAll("[^0-9]", ""));
            if (yil >= 1 && yil <= 50) {
                this.tecrubeYili = yil;
            }
        } catch (NumberFormatException ignored) {
        }
    }

    @Override
    public String adayTuru() {
        return "Deneyimli Uzman";
    }

    @Override
    public String ekBilgi() {
        return "Tecrübe: " + tecrubeYili + " yıl";
    }
}