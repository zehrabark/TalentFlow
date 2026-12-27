package zehrabark;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.DefaultTableModel;

public class AdayListesi {

    private static class Dugum {
        Aday veri;
        Dugum sonraki;

        Dugum(Aday veri) {
            this.veri = veri;
        }
    }

    private Dugum bas;

    private static String guvenli(String s) {
        return s == null ? "" : s;
    }

    public void sonaEkle(Aday aday) {
        if (aday == null) return;
        Dugum yeni = new Dugum(aday);
        if (bas == null) {
            bas = yeni;
            return;
        }
        Dugum gecici = bas;
        while (gecici.sonraki != null) {
            gecici = gecici.sonraki;
        }
        gecici.sonraki = yeni;
    }

    public Aday ara(int adayNo) {
        Dugum gecici = bas;
        while (gecici != null) {
            if (gecici.veri.getAdayNo() == adayNo) {
                return gecici.veri;
            }
            gecici = gecici.sonraki;
        }
        return null;
    }

    public boolean sil(int adayNo) {
        if (bas == null) return false;
        if (bas.veri.getAdayNo() == adayNo) {
            bas = bas.sonraki;
            return true;
        }
        Dugum gecici = bas;
        while (gecici.sonraki != null) {
            if (gecici.sonraki.veri.getAdayNo() == adayNo) {
                gecici.sonraki = gecici.sonraki.sonraki;
                return true;
            }
            gecici = gecici.sonraki;
        }
        return false;
    }

    public int boyut() {
        int sayac = 0;
        Dugum gecici = bas;
        while (gecici != null) {
            sayac++;
            gecici = gecici.sonraki;
        }
        return sayac;
    }

    public int asamaSayisi(String asamaAdi) {
        int sayac = 0;
        Dugum gecici = bas;
        while (gecici != null) {
            if (gecici.veri.getAsama().equals(asamaAdi)) {
                sayac++;
            }
            gecici = gecici.sonraki;
        }
        return sayac;
    }

    public int kaynakSayisi(String kaynak) {
        int sayac = 0;
        Dugum gecici = bas;
        while (gecici != null) {
            if (gecici.veri.getKaynak().equals(kaynak)) {
                sayac++;
            }
            gecici = gecici.sonraki;
        }
        return sayac;
    }

    public List<Aday> tumAdaylar() {
        List<Aday> sonuc = new ArrayList<>();
        Dugum gecici = bas;
        while (gecici != null) {
            sonuc.add(gecici.veri);
            gecici = gecici.sonraki;
        }
        return sonuc;
    }

    public List<Aday> hesabaGoreAdaylar(String ePosta) {
        List<Aday> sonuc = new ArrayList<>();
        if (ePosta == null) return sonuc;
        String aranan = ePosta.trim();
        Dugum gecici = bas;
        while (gecici != null) {
            Aday a = gecici.veri;
            if ((a.getHesapEPosta() != null && a.getHesapEPosta().equalsIgnoreCase(aranan))
                    || (a.getEPosta() != null && a.getEPosta().equalsIgnoreCase(aranan))) {
                sonuc.add(a);
            }
            gecici = gecici.sonraki;
        }
        return sonuc;
    }

    public boolean ayniIlanBasvurusuVarMi(String ePosta, String pozisyon) {
        if (ePosta == null || pozisyon == null) return false;
        for (Aday a : hesabaGoreAdaylar(ePosta)) {
            if (pozisyon.equalsIgnoreCase(a.getPozisyon())) {
                return true;
            }
        }
        return false;
    }

    public void pozisyonBarajGuncelle(String pozisyon, double yeniBaraj) {
        if (pozisyon == null) return;
        Dugum gecici = bas;
        while (gecici != null) {
            if (pozisyon.equals(gecici.veri.getPozisyon())) {
                gecici.veri.setGecmeNotu(yeniBaraj);
            }
            gecici = gecici.sonraki;
        }
    }

    public void hesapBilgileriniSenkronla(String eskiEPosta, String yeniAdSoyad,
            String yeniTelefon, String yeniEPosta, String yeniEkBilgi) {
        if (eskiEPosta == null) return;
        String eski = eskiEPosta.trim();
        Dugum gecici = bas;
        while (gecici != null) {
            Aday a = gecici.veri;
            if ((a.getHesapEPosta() != null && a.getHesapEPosta().equalsIgnoreCase(eski))
                    || (a.getEPosta() != null && a.getEPosta().equalsIgnoreCase(eski))) {
                a.hesapBilgileriniGuncelle(yeniAdSoyad, yeniTelefon, yeniEPosta, yeniEPosta);
                a.ekBilgiGuncelle(yeniEkBilgi);
            }
            gecici = gecici.sonraki;
        }
    }

    public void tabloyaDoldur(DefaultTableModel model, String asamaFiltre, String aranan) {
        tabloyaDoldur(model, asamaFiltre, "Tüm Pozisyonlar", "Tüm Kaynaklar", aranan);
    }

    public void tabloyaDoldur(DefaultTableModel model, String asamaFiltre,
            String pozisyonFiltre, String kaynakFiltre, String aranan) {
        model.setRowCount(0);
        String aramaKucuk = (aranan == null) ? "" : aranan.trim().toLowerCase(UiBilesenleri.TR);

        Dugum gecici = bas;
        while (gecici != null) {
            Aday a = gecici.veri;
            String kaynakKisa = "Aday Portalı".equals(a.getKaynak()) ? "Portal" : "Referans";

            boolean asamaUygun = (asamaFiltre == null || "Tümü".equals(asamaFiltre)
                    || a.getAsama().equals(asamaFiltre));

            boolean pozisyonUygun = (pozisyonFiltre == null || "Tüm Pozisyonlar".equals(pozisyonFiltre)
                    || guvenli(a.getPozisyon()).equalsIgnoreCase(pozisyonFiltre));

            boolean kaynakUygun = (kaynakFiltre == null || "Tüm Kaynaklar".equals(kaynakFiltre)
                    || kaynakKisa.equalsIgnoreCase(kaynakFiltre)
                    || guvenli(a.getKaynak()).equalsIgnoreCase(kaynakFiltre));

            boolean aramaUygun = aramaKucuk.isEmpty()
                    || guvenli(a.getAdSoyad()).toLowerCase(UiBilesenleri.TR).contains(aramaKucuk)
                    || guvenli(a.getPozisyon()).toLowerCase(UiBilesenleri.TR).contains(aramaKucuk)
                    || guvenli(a.adayTuru()).toLowerCase(UiBilesenleri.TR).contains(aramaKucuk)
                    || guvenli(a.getKaynak()).toLowerCase(UiBilesenleri.TR).contains(aramaKucuk)
                    || guvenli(a.getEPosta()).toLowerCase(UiBilesenleri.TR).contains(aramaKucuk)
                    || String.valueOf(a.getAdayNo()).contains(aramaKucuk);

            if (asamaUygun && pozisyonUygun && kaynakUygun && aramaUygun) {
                String notMetin;
                if (a.isOnElemedeElendi()) {
                    notMetin = "Ön El.";
                } else {
                    double not = a.getDegerlendirmeNotu();
                    notMetin = (not <= 0) ? "—" : (not == (int) not ? String.valueOf((int) not) : String.valueOf(not));
                }
                model.addRow(new Object[]{
                    a.getAdayNo(),
                    a.getAdSoyad(),
                    a.adayTuru(),
                    a.getPozisyon(),
                    a.getAsama(),
                    notMetin,
                    kaynakKisa,
                    a.degerlendirmeSonucu()
                });
            }
            gecici = gecici.sonraki;
        }
    }

    public String raporMetniOlustur(List<IsIlani> ilanlar) {
        return raporMetniOlustur(ilanlar, "");
    }

    public String raporMetniOlustur(List<IsIlani> ilanlar, String sirketAdi) {
        StringBuilder sb = new StringBuilder();
        String kurum = (sirketAdi == null || sirketAdi.trim().isEmpty())
                ? "TALENTFLOW"
                : "TALENTFLOW  |  " + sirketAdi.trim().toUpperCase(UiBilesenleri.TR);
        sb.append(kurum).append(" — İŞE ALIM VE ADAY DEĞERLENDİRME RAPORU\n");
        sb.append("Rapor Tarihi: ").append(UiBilesenleri.tarihFormat(LocalDate.now())).append("\n");
        sb.append("============================================================\n\n");

        sb.append("1. İLAN DURUMLARI\n");
        for (IsIlani ilan : ilanlar) {
            sb.append(" - ").append(ilan.getPozisyonAdi())
              .append(" [").append(ilan.isIlanAktifMi() ? "AÇIK" : "KAPALI").append("]")
              .append(" | Açılış: ").append(UiBilesenleri.tarihFormat(ilan.getAcilisTarihi()));
            if (!ilan.isIlanAktifMi() && ilan.getKapanisTarihi() != null) {
                sb.append(" | Kapanış: ").append(UiBilesenleri.tarihFormat(ilan.getKapanisTarihi()));
            }
            sb.append(" | Baraj: ").append((int) ilan.getGecmeNotu()).append("\n");
            if (!ilan.getKriterler().isEmpty()) {
                sb.append("   Kriterler: ").append(String.join(", ", ilan.getKriterler())).append("\n");
            }
        }

        sb.append("\n2. GENEL ÖZET\n");
        sb.append(" - Toplam Aday: ").append(boyut()).append("\n");
        sb.append(" - Aday Portalı Başvurusu: ").append(kaynakSayisi("Aday Portalı")).append("\n");
        sb.append(" - Manuel / Referans Kayıt: ").append(kaynakSayisi("Manuel / Referans")).append("\n");
        for (String asama : Aday.ASAMALAR) {
            sb.append(" - ").append(asama).append(": ").append(asamaSayisi(asama)).append("\n");
        }

        sb.append("\n3. ADAY LİSTESİ\n");
        for (Aday a : tumAdaylar()) {
            sb.append("#").append(a.getAdayNo()).append(" | ")
              .append(a.getAdSoyad()).append(" (").append(a.adayTuru()).append(") | ")
              .append(a.getPozisyon()).append(" | ")
              .append(a.getAsama()).append(" | ")
              .append("Not: ").append(a.isOnElemedeElendi() ? "Ön Eleme"
                      : (a.getDegerlendirmeNotu() > 0 ? a.getDegerlendirmeNotu() : "—"))
              .append(" (Baraj: ").append((int) a.getGecmeNotu()).append(") | ")
              .append("Sonuç: ").append(a.kararEtiketi()).append(" | ")
              .append("Kaynak: ").append(a.getKaynak()).append(" | ")
              .append("Tarih: ").append(UiBilesenleri.tarihFormat(a.getBasvuruTarihi())).append("\n");
            if (!a.getKriterOzeti().isEmpty()) {
                sb.append("    Kriter Uyumu: ").append(a.getKriterOzeti()).append("\n");
            }
            if (!a.getOnYazi().isEmpty()) {
                sb.append("    Ön Yazı: ").append(a.getOnYazi()).append("\n");
            }
            if (!a.getIkNotu().isEmpty()) {
                sb.append("    İK Notu: ").append(a.getIkNotu()).append("\n");
            }
        }
        return sb.toString();
    }

    public String csvMetniOlustur() {
        StringBuilder sb = new StringBuilder();
        sb.append("ID;Ad Soyad;Aday Türü;Pozisyon;Eğitim / Tecrübe;Aşama;Puan;Baraj;Sonuç;Kaynak;Başvuru Tarihi;E-Posta;Telefon;Kriter Uyumu;Ön Yazı;İK Notu\n");
        for (Aday a : tumAdaylar()) {
            String puan = a.isOnElemedeElendi() ? "Ön Eleme" : csvSayiFormat(a.getDegerlendirmeNotu());
            sb.append(a.getAdayNo()).append(';')
              .append(csvTemizle(a.getAdSoyad())).append(';')
              .append(csvTemizle(a.adayTuru())).append(';')
              .append(csvTemizle(a.getPozisyon())).append(';')
              .append(csvTemizle(a.ekBilgi())).append(';')
              .append(csvTemizle(a.getAsama())).append(';')
              .append(csvTemizle(puan)).append(';')
              .append(csvSayiFormat(a.getGecmeNotu())).append(';')
              .append(csvTemizle(a.kararEtiketi())).append(';')
              .append(csvTemizle(a.getKaynak())).append(';')
              .append(csvTemizle(UiBilesenleri.tarihFormat(a.getBasvuruTarihi()))).append(';')
              .append(csvTemizle(a.getEPosta())).append(';')
              .append(csvTemizle(a.getTelefon())).append(';')
              .append(csvTemizle(a.getKriterOzeti())).append(';')
              .append(csvTemizle(a.getOnYazi())).append(';')
              .append(csvTemizle(a.getIkNotu())).append('\n');
        }
        return sb.toString();
    }

    private String csvSayiFormat(double d) {
        if (d <= 0) return "";
        if (d == (int) d) return String.valueOf((int) d);
        return String.valueOf(d).replace('.', ',');
    }

    private String csvTemizle(String metin) {
        if (metin == null) return "";
        String tekSatir = metin.replace("\r\n", " ").replace('\n', ' ').replace('\r', ' ').trim();
        if (tekSatir.contains(";") || tekSatir.contains("\"")) {
            return "\"" + tekSatir.replace("\"", "\"\"") + "\"";
        }
        return tekSatir;
    }
}