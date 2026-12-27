package zehrabark;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SistemVerileri {

    // Demo kurumlari: her kurumun kendi ilan ve bagli aday listesi vardir.
    public static final String VARSAYILAN_SIRKET = "Atlas Yazılım";
    private static final String VARSAYILAN_ADAY_SIFRE = "1234";

    public static final class Kurum {
        private final String sirketAdi;
        private final String ePosta;
        private final String sifre;
        private final List<IsIlani> ilanlar = new ArrayList<>();
        private final AdayListesi adayListesi = new AdayListesi();

        private Kurum(String sirketAdi, String ePosta, String sifre) {
            this.sirketAdi = sirketAdi;
            this.ePosta = ePosta;
            this.sifre = sifre;
        }

        public String getSirketAdi() { return sirketAdi; }
        public String getEPosta() { return ePosta; }
        public String getYoneticiAdi() { return "İK Yöneticisi"; }
        public List<IsIlani> getIlanlar() { return ilanlar; }
        public AdayListesi getAdayListesi() { return adayListesi; }

        public int acikIlanSayisi() {
            int sayi = 0;
            for (IsIlani ilan : ilanlar) if (ilan.isIlanAktifMi()) sayi++;
            return sayi;
        }

        public IsIlani ilanBul(String pozisyon) {
            if (pozisyon == null) return null;
            for (IsIlani ilan : ilanlar) {
                if (ilan.getPozisyonAdi().trim().toLowerCase(UiBilesenleri.TR)
                        .equals(pozisyon.trim().toLowerCase(UiBilesenleri.TR))) return ilan;
            }
            return null;
        }
    }

    private static final Kurum ATLAS = new Kurum(VARSAYILAN_SIRKET,
            "ik@atlasyazilim.example", "Atlas2026!");
    private static final Kurum NOVA = new Kurum("Nova Veri Teknolojileri",
            "ik@novaveri.example", "Nova2026!");
    private static final Kurum PIKSEL = new Kurum("Piksel Dijital",
            "ik@pikseldijital.example", "Piksel2026!");
    private static final List<Kurum> kurumlar = Arrays.asList(ATLAS, NOVA, PIKSEL);

    // Mevcut Atlas baslangic verileri aynen korunur.
    private static final List<IsIlani> ilanlar = ATLAS.ilanlar;
    private static final AdayListesi adayListesi = ATLAS.adayListesi;
    private static final List<AdayHesabi> adayHesaplari = new ArrayList<>();

    private static int sonrakiAdayNo = 101;

    static {
        baslangicIlanlariniOlustur();
        baslangicAdaylariniOlustur();
        digerKurumIlanlariniOlustur();
        adayHesaplariniSenkronizeEt();
    }

    private SistemVerileri() {
    }

    private static String guvenliTrim(String s) {
        return s == null ? "" : s.trim();
    }

    public static boolean kurumsalEPostaKayitliMi(String ePosta) {
        if (ePosta == null) return false;
        for (Kurum kurum : kurumlar) {
            if (kurum.ePosta.equalsIgnoreCase(ePosta.trim())) return true;
        }
        return false;
    }

    private static void digerKurumIlanlariniOlustur() {
        NOVA.ilanlar.add(new IsIlani(NOVA.sirketAdi, "Veri Analisti",
                "Veri Analitiği", "Hibrit",
                "Müşteri ve operasyon verilerini analiz ederek karar destek raporları hazırlayacak ekip arkadaşı arıyoruz.",
                Arrays.asList("SQL ve Excel bilgisi", "Veri görselleştirme", "Analitik düşünme"),
                72, LocalDate.now().minusDays(5)));
        NOVA.ilanlar.add(new IsIlani(NOVA.sirketAdi, "Veri Mühendisi",
                "Veri Platformu", "Uzaktan",
                "Veri işleme süreçlerinin ve veri kaynakları arasındaki entegrasyonların geliştirilmesi.",
                Arrays.asList("Python bilgisi", "ETL süreçleri", "SQL"),
                78, LocalDate.now().minusDays(3)));
        PIKSEL.ilanlar.add(new IsIlani(PIKSEL.sirketAdi, "Frontend Geliştirici",
                "Ürün Geliştirme", "Uzaktan",
                "Web ürünlerimizin erişilebilir, duyarlı arayüzlerini geliştirecek takım arkadaşı arıyoruz.",
                Arrays.asList("HTML, CSS ve JavaScript", "React temelleri", "Git"),
                70, LocalDate.now().minusDays(8)));
        PIKSEL.ilanlar.add(new IsIlani(PIKSEL.sirketAdi, "UI/UX Tasarım Stajyeri",
                "Tasarım", "Hibrit",
                "Kullanıcı deneyimi araştırmalarına ve arayüz prototiplerine destek verecek stajyer arıyoruz.",
                Arrays.asList("Figma ile temel tasarım", "İletişim ve ekip çalışması", "Öğrenmeye açıklık"),
                65, LocalDate.now().minusDays(2)));

        // Ayni isimli ilanlar farkli kurumlarda bulunabilir.
        // Ornek aday hesabina iki farkli kurumda da basvuru eklenir.
        Aday novaAday = yeniDeneyimli("Ayşe Demir", "05321112233",
                "ayse@ornek.com", "Veri Analisti", 72, 4, 3, "Aday Portalı");
        NOVA.adayListesi.sonaEkle(novaAday);
        Aday pikselAday = yeniStajyer("Deniz Akın", "05321239876",
                "deniz.akin@ornek.com", "UI/UX Tasarım Stajyeri", 65,
                "Üniversite Öğrencisi", 1, "Aday Portalı");
        PIKSEL.adayListesi.sonaEkle(pikselAday);
    }

    private static void baslangicIlanlariniOlustur() {
        ilanlar.add(new IsIlani(
                "Java Backend Geliştirici",
                "Yazılım Geliştirme",
                "Hibrit",
                "Kurumsal ölçekli Spring Boot ve PostgreSQL tabanlı servislerin geliştirilmesi, API tasarımı ve performans optimizasyonu süreçlerinde görev alacak takım arkadaşı arıyoruz.",
                Arrays.asList(
                        "Java 17+ ve nesne tabanlı programlama hakimiyeti",
                        "Spring Boot ve RESTful API geliştirme deneyimi",
                        "İlişkisel veritabanı ve SQL sorgu optimizasyonu",
                        "Git ve ekip içi kod inceleme alışkanlığı"),
                75,
                LocalDate.now().minusDays(18)));

        ilanlar.add(new IsIlani(
                "Frontend Geliştirici",
                "Yazılım Geliştirme",
                "Uzaktan",
                "Modern web arayüzlerinin React ve TypeScript ile geliştirilmesi, yeniden kullanılabilir bileşen kütüphanesi oluşturulması ve kullanıcı deneyimi iyileştirmeleri.",
                Arrays.asList(
                        "HTML, CSS, JavaScript (ES6+) güçlü temel",
                        "React.js ile en az bir yayınlanmış proje",
                        "Duyarlı tasarım ve erişilebilirlik bilgisi",
                        "REST API entegrasyonu ve durum yönetimi"),
                70,
                LocalDate.now().minusDays(12)));

        ilanlar.add(new IsIlani(
                "Veri Analisti",
                "Veri ve İş Zekası",
                "Hibrit",
                "İş birimlerinin karar süreçlerini desteklemek için veri temizleme, KPI raporlama, SQL sorgulama ve görselleştirme panelleri hazırlama.",
                Arrays.asList(
                        "İleri düzey SQL ve veri modelleme bilgisi",
                        "Excel, Power BI veya Tableau ile raporlama",
                        "Python veya R ile temel veri analizi",
                        "İstatistiksel analiz ve sunum becerisi"),
                72,
                LocalDate.now().minusDays(9)));

        IsIlani stajIlani = new IsIlani(
                "Bilgi Teknolojileri Stajyeri",
                "BT Operasyon",
                "Ofisten",
                "Donanım kurulumu, kullanıcı destek talepleri, temel ağ kontrolleri ve sistem dokümantasyonu süreçlerinde ekibe destek verecek dönem içi stajyer.",
                Arrays.asList(
                        "YBS, Bilgisayar Mühendisliği veya ilgili bölüm öğrencisi",
                        "Temel bilgisayar donanımı ve işletim sistemi bilgisi",
                        "Haftada en az 3 gün ofise katılım imkanı"),
                65,
                LocalDate.now().minusDays(25));
        stajIlani.ilaniKapat();
        ilanlar.add(stajIlani);
    }

    private static void baslangicAdaylariniOlustur() {
        // Java Backend Geliştirici (baraj: 75)
        ekleMulakat(
                yeniDeneyimli("Ayşe Demir", "05321112233", "ayse@ornek.com", "Java Backend Geliştirici", 75, 4, 5, "Aday Portalı"),
                "Spring Boot ve mikroservis projelerinde aktif çalıştım; teknik ekibinizde yer almak istiyorum.",
                "İlk ön inceleme olumlu geçti, teknik mülakat planlandı.");
        ekleSonuclandi(
                yeniDeneyimli("Mehmet Kaya", "05332223344", "mehmet.kaya@ornek.com", "Java Backend Geliştirici", 75, 6, 16, "Manuel / Referans"),
                "Ekip içi yönlendirme ile paylaşılan özgeçmiş. Bankacılık projelerinde 6 yıl deneyim.",
                "Sistem tasarımı ve SQL sorularında güçlü performans gösterdi.",
                88);
        ekleDegerlendirme(
                yeniDeneyimli("Kerem Arslan", "05343334455", "kerem.arslan@ornek.com", "Java Backend Geliştirici", 75, 3, 11, "Aday Portalı"),
                "REST API ve Docker konularında deneyimliyim, yeni teknolojilere hızlı adapte olurum.",
                "Mülakat verimli geçti, son karar değerlendirmesi bekleniyor.",
                78);
        ekleBasvuru(
                yeniDeneyimli("Burcu Şahin", "05354445566", "burcu.sahin@ornek.com", "Java Backend Geliştirici", 75, 2, 2, "Aday Portalı"),
                "Java tabanlı e-ticaret uygulamasının ödeme servislerinde çalıştım.",
                "");
        ekleSonuclandi(
                yeniDeneyimli("Emre Yıldız", "05365556677", "emre.yildiz@ornek.com", "Java Backend Geliştirici", 75, 5, 14, "Manuel / Referans"),
                "Kurumsal ERP entegrasyon projelerinde backend geliştirme yaptım.",
                "Çoklu iş parçacığı ve performans optimizasyonu sorularında yetersiz kaldı.",
                62);
        ekleOnEleme(
                yeniStajyer("Deniz Aydın", "05376667788", "deniz.aydin@ornek.com", "Java Backend Geliştirici", 75, "Bilgisayar Müh. 4. Sınıf", 7, "Aday Portalı"),
                "Backend tarafında kendimi geliştirmek için başvuruyorum.",
                "Pozisyon için istenen ticari backend tecrübesi ve Spring Boot deneyimi bulunmuyor.");
        ekleMulakat(
                yeniDeneyimli("Selin Özkan", "05387778899", "selin.ozkan@ornek.com", "Java Backend Geliştirici", 75, 4, 6, "Aday Portalı"),
                "Mikroservis dönüşüm projelerinde liderlik desteği verdim.",
                "Teknik tarama olumlu, birim yöneticisi görüşmesi bekleniyor.");
        ekleSonuclandi(
                yeniDeneyimli("Okan Çelik", "05398889900", "okan.celik@ornek.com", "Java Backend Geliştirici", 75, 7, 17, "Manuel / Referans"),
                "Yüksek trafikli servislerde ölçeklenebilir Java mimarileri kurdum.",
                "Mimari derinlik ve iletişim becerisi üst düzey, teklif aşamasına uygun.",
                91);

        // Frontend Geliştirici (baraj: 70)
        ekleBasvuru(
                yeniDeneyimli("Ayşe Demir", "05321112233", "ayse@ornek.com", "Frontend Geliştirici", 70, 4, 1, "Aday Portalı"),
                "Full-stack geçmişimle React arayüz ekibine de katkı sağlayabilirim.",
                "");
        ekleSonuclandi(
                yeniDeneyimli("Zeynep Koç", "05411112233", "zeynep.koc@ornek.com", "Frontend Geliştirici", 70, 3, 10, "Aday Portalı"),
                "React ve TypeScript ile tasarım sistemi geliştirme deneyimim bulunuyor.",
                "Kod görevi temiz, erişilebilirlik ve duyarlı tasarım hakimiyeti yüksek.",
                84);
        ekleMulakat(
                yeniDeneyimli("Can Aksoy", "05422223344", "can.aksoy@ornek.com", "Frontend Geliştirici", 70, 2, 4, "Aday Portalı"),
                "Modern SaaS panelleri ve veri görselleştirme bileşenleri geliştirdim.",
                "Portföy projeleri incelendi, canlı kodlama görüşmesi planlandı.");
        ekleDegerlendirme(
                yeniStajyer("İrem Güneş", "05433334455", "irem.gunes@ornek.com", "Frontend Geliştirici", 70, "Yazılım Müh. 4. Sınıf", 8, "Aday Portalı"),
                "Bitirme projemde React tabanlı erişilebilir bir öğrenme platformu yazdım.",
                "Öğrenme hızı yüksek ve CSS tarafı güçlü; son değerlendirmede.",
                74);
        ekleOnEleme(
                yeniDeneyimli("Furkan Kurt", "05444445566", "furkan.kurt@ornek.com", "Frontend Geliştirici", 70, 1, 6, "Manuel / Referans"),
                "Web arayüzleri konusunda deneyim kazanmak istiyorum.",
                "React ve modern JavaScript projesi deneyimi aranan düzeyin altında.");
        ekleSonuclandi(
                yeniDeneyimli("Merve Erdoğan", "05455556677", "merve.erdogan@ornek.com", "Frontend Geliştirici", 70, 4, 11, "Aday Portalı"),
                "E-ticaret siteleri için arayüz geliştirme ve SEO uyumu üzerine çalıştım.",
                "Durum yönetimi ve performans testleri kısmında beklenti altında kaldı.",
                66);
        ekleBasvuru(
                yeniDeneyimli("Tolga Polat", "05466667788", "tolga.polat@ornek.com", "Frontend Geliştirici", 70, 5, 2, "Aday Portalı"),
                "Next.js ve React Query tabanlı kurumsal uygulamalar geliştirdim.",
                "");

        // Veri Analisti (baraj: 72)
        ekleSonuclandi(
                yeniDeneyimli("Elif Yılmaz", "05511112233", "elif.yilmaz@ornek.com", "Veri Analisti", 72, 3, 8, "Aday Portalı"),
                "SQL, Power BI ve Python kullanarak satış tahmin raporları hazırladım.",
                "Vaka çalışması ve görselleştirme sunumu oldukça başarılı.",
                86);
        ekleDegerlendirme(
                yeniDeneyimli("Hakan Öztürk", "05522223344", "hakan.ozturk@ornek.com", "Veri Analisti", 72, 4, 7, "Manuel / Referans"),
                "Perakende sektöründe müşteri segmentasyonu ve KPI panelleri yönettim.",
                "SQL bilgisi çok iyi, iş birimi görüşmesi notları toplandı.",
                79);
        ekleBasvuru(
                yeniStajyer("Gamze Karaca", "05533334455", "gamze.karaca@ornek.com", "Veri Analisti", 72, "İstatistik 4. Sınıf", 2, "Aday Portalı"),
                "R ve Tableau ile akademik projeler yürüttüm.",
                "");
        ekleMulakat(
                yeniDeneyimli("Barış Doğan", "05544445566", "baris.dogan@ornek.com", "Veri Analisti", 72, 2, 4, "Aday Portalı"),
                "E-ticaret dönüşüm hunisi ve kampanya analizleri yapıyorum.",
                "Ön değerlendirme olumlu, SQL teknik görüşmesi ayarlandı.");
        ekleSonuclandi(
                yeniDeneyimli("Seda Kılıç", "05555556677", "seda.kilic@ornek.com", "Veri Analisti", 72, 5, 9, "Aday Portalı"),
                "Finans raporlaması ve Excel otomasyonu alanında deneyimliyim.",
                "Python ve ileri seviye analitik modelleme tarafı geliştirilmeli.",
                68);
        ekleOnEleme(
                yeniDeneyimli("Yusuf Aslan", "05566667788", "yusuf.aslan@ornek.com", "Veri Analisti", 72, 1, 5, "Aday Portalı"),
                "Veri analizi alanına geçiş yapmak için başvuruyorum.",
                "SQL ve iş zekası raporlama araçları deneyimi yetersiz görüldü.");
        ekleMulakat(
                yeniDeneyimli("Ece Korkmaz", "05577778899", "ece.korkmaz@ornek.com", "Veri Analisti", 72, 3, 3, "Manuel / Referans"),
                "Lojistik operasyon verileri üzerinde maliyet azaltım analizleri yaptım.",
                "Referans olumlu, ilk teknik mülakat için davet gönderildi.");

        // Bilgi Teknolojileri Stajyeri (baraj: 65, kapalı ilan)
        ekleSonuclandi(
                yeniStajyer("Arda Tekin", "05051112233", "arda.tekin@ornek.com", "Bilgi Teknolojileri Stajyeri", 65, "YBS 3. Sınıf", 22, "Aday Portalı"),
                "Donanım bakımı ve temel ağ kurulumu konularında gönüllü çalışmalar yaptım.",
                "Pratik yaklaşımı ve teknik destek iletişimi çok iyi.",
                82);
        ekleDegerlendirme(
                yeniStajyer("Buse Yalçın", "05052223344", "buse.yalcin@ornek.com", "Bilgi Teknolojileri Stajyeri", 65, "YBS 4. Sınıf", 19, "Aday Portalı"),
                "Üniversite bilişim topluluğunda etkinlik ve teknik destek görevleri üstlendim.",
                "Görüşme olumlu geçti, kontenjan değerlendirmesi yapılıyor.",
                71);
        ekleMulakat(
                yeniStajyer("Kaan Bulut", "05053334455", "kaan.bulut@ornek.com", "Bilgi Teknolojileri Stajyeri", 65, "Bilgisayar Müh. 3. Sınıf", 18, "Aday Portalı"),
                "Linux kurulumu ve ağ sorun giderme konularına ilgi duyuyorum.",
                "Kısa telefon görüşmesi olumlu, yüz yüze görüşmeye çağrıldı.");
        ekleBasvuru(
                yeniStajyer("Nisa Şen", "05054445566", "nisa.sen@ornek.com", "Bilgi Teknolojileri Stajyeri", 65, "Endüstri Müh. 3. Sınıf", 17, "Manuel / Referans"),
                "BT operasyon ve süreç dokümantasyonunda katkı sağlamak istiyorum.",
                "");
        ekleOnEleme(
                yeniStajyer("Tuna Avcı", "05055556677", "tuna.avci@ornek.com", "Bilgi Teknolojileri Stajyeri", 65, "Bilişim Sistemleri 2. Sınıf", 21, "Aday Portalı"),
                "Haftada 1 gün uzaktan destek verebilirim.",
                "Haftada en az 3 gün ofisten katılım şartı sağlanmıyor.");
        ekleSonuclandi(
                yeniStajyer("Melis Aktaş", "05056667788", "melis.aktas@ornek.com", "Bilgi Teknolojileri Stajyeri", 65, "YBS 3. Sınıf", 23, "Aday Portalı"),
                "Kullanıcı destek ve envanter takibi süreçlerini yerinde öğrenmek istiyorum.",
                "Temel donanım ve sorun giderme sorularında geliştirme alanı var.",
                59);
    }

    private static void adayHesaplariniSenkronizeEt() {
        List<Aday> tumAdaylar = new ArrayList<>();
        for (Kurum kurum : kurumlar) tumAdaylar.addAll(kurum.adayListesi.tumAdaylar());
        for (Aday a : tumAdaylar) {
            if (!adayEPostaKayitliMi(a.getEPosta())) {
                String tur = (a.adayTuru() != null && a.adayTuru().toLowerCase(UiBilesenleri.TR).contains("staj"))
                        ? "Stajyer" : "Deneyimli Uzman";
                String hamEk = a.ekBilgi() == null ? "" : a.ekBilgi();
                String ek;
                if (a instanceof StajyerAdayi) {
                    ek = ((StajyerAdayi) a).getEgitimDurumu();
                } else if ("Stajyer".equals(tur)) {
                    ek = hamEk.replaceFirst("(?iu)^Eğitim\\s*:\\s*", "").trim();
                    if (ek.isEmpty()) {
                        ek = "Üniversite Öğrencisi";
                    }
                } else {
                    String sadeceSayi = hamEk.replaceAll("[^0-9]", "");
                    ek = sadeceSayi.isEmpty() ? "1" : sadeceSayi;
                }
                adayKayitOl(a.getAdSoyad(), a.getEPosta(), a.getTelefon(), VARSAYILAN_ADAY_SIFRE, tur, ek);
            }
        }
    }

    private static StajyerAdayi yeniStajyer(String ad, String tel, String mail, String pozisyon,
                                            double baraj, String egitim, int gunOnce, String kaynak) {
        return new StajyerAdayi(
                yeniAdayNoAl(), ad, tel, mail, pozisyon, baraj, egitim,
                LocalDate.now().minusDays(gunOnce), kaynak, mail);
    }

    private static DeneyimliAday yeniDeneyimli(String ad, String tel, String mail, String pozisyon,
                                               double baraj, int yil, int gunOnce, String kaynak) {
        return new DeneyimliAday(
                yeniAdayNoAl(), ad, tel, mail, pozisyon, baraj, yil,
                LocalDate.now().minusDays(gunOnce), kaynak, mail);
    }

    private static void ekleBasvuru(Aday a, String onYazi, String ikNotu) {
        a.setOnYazi(onYazi);
        a.baslangicDurumuAyarla(0, 0, ikNotu);
        adayListesi.sonaEkle(a);
    }

    private static void ekleMulakat(Aday a, String onYazi, String ikNotu) {
        a.setOnYazi(onYazi);
        a.baslangicDurumuAyarla(1, 0, ikNotu);
        adayListesi.sonaEkle(a);
    }

    private static void ekleDegerlendirme(Aday a, String onYazi, String ikNotu, double not) {
        a.setOnYazi(onYazi);
        a.baslangicDurumuAyarla(2, not, ikNotu);
        adayListesi.sonaEkle(a);
    }

    private static void ekleSonuclandi(Aday a, String onYazi, String ikNotu, double not) {
        a.setOnYazi(onYazi);
        a.baslangicDurumuAyarla(3, not, ikNotu);
        adayListesi.sonaEkle(a);
    }

    private static void ekleOnEleme(Aday a, String onYazi, String gerekce) {
        a.setOnYazi(onYazi);
        a.onElemedeEle(gerekce);
        adayListesi.sonaEkle(a);
    }

    public static List<IsIlani> getIlanlar() {
        List<IsIlani> tumIlanlar = new ArrayList<>();
        for (Kurum kurum : kurumlar) tumIlanlar.addAll(kurum.ilanlar);
        return tumIlanlar;
    }

    public static int yeniAdayNoAl() { return sonrakiAdayNo++; }

    public static int acikIlanSayisi() {
        int sayi = 0;
        for (Kurum kurum : kurumlar) sayi += kurum.acikIlanSayisi();
        return sayi;
    }

    public static Kurum kurumsalGiris(String ePosta, String sifre) {
        if (ePosta == null || sifre == null) return null;
        for (Kurum kurum : kurumlar) {
            if (kurum.ePosta.equalsIgnoreCase(ePosta.trim())
                    && kurum.sifre.equals(sifre)) return kurum;
        }
        return null;
    }

    private static Kurum ilanKurumu(IsIlani ilan) {
        if (ilan != null) {
            for (Kurum kurum : kurumlar) {
                if (kurum.ilanlar.contains(ilan)) return kurum;
            }
        }
        return null;
    }

    public static AdayHesabi adayGiris(String mail, String sifre) {
        if (mail == null || sifre == null) {
            return null;
        }
        String arananMail = mail.trim();
        for (AdayHesabi hesap : adayHesaplari) {
            if (hesap.getEPosta() != null
                    && hesap.getEPosta().equalsIgnoreCase(arananMail)
                    && hesap.sifreDogruMu(sifre)) {
                return hesap;
            }
        }
        return null;
    }

    public static boolean adayEPostaKayitliMi(String mail) {
        if (mail == null) {
            return false;
        }
        String arananMail = mail.trim();
        for (AdayHesabi hesap : adayHesaplari) {
            if (hesap.getEPosta() != null && hesap.getEPosta().equalsIgnoreCase(arananMail)) {
                return true;
            }
        }
        return false;
    }

    public static AdayHesabi adayKayitOl(String ad, String mail, String tel,
                                         String sifre, String tur, String ek) {
        AdayHesabi yeni = new AdayHesabi(
                guvenliTrim(ad), guvenliTrim(mail), guvenliTrim(tel), sifre, tur, guvenliTrim(ek));
        adayHesaplari.add(yeni);
        return yeni;
    }

    public static List<Aday> adayinBasvurulari(AdayHesabi hesap) {
        List<Aday> sonuc = new ArrayList<>();
        if (hesap == null || !adayHesaplari.contains(hesap)
                || hesap.getEPosta() == null) return sonuc;
        for (Kurum kurum : kurumlar) {
            sonuc.addAll(kurum.adayListesi.hesabaGoreAdaylar(hesap.getEPosta()));
        }
        return sonuc;
    }

    public static Aday basvuruyuBul(AdayHesabi hesap, IsIlani ilan) {
        Kurum kurum = ilanKurumu(ilan);
        if (hesap == null || !adayHesaplari.contains(hesap) || kurum == null) return null;
        for (Aday a : kurum.adayListesi.hesabaGoreAdaylar(hesap.getEPosta())) {
            if (ilan.getPozisyonAdi().equalsIgnoreCase(a.getPozisyon())) return a;
        }
        return null;
    }

    public static boolean basvuruEkle(AdayHesabi hesap, IsIlani ilan, Aday aday) {
        Kurum kurum = ilanKurumu(ilan);
        if (hesap == null || !adayHesaplari.contains(hesap)
                || !basvuruUygunMu(kurum, ilan, aday)) return false;
        if (!hesap.getEPosta().equalsIgnoreCase(aday.getHesapEPosta())
                || basvuruyuBul(hesap, ilan) != null) return false;
        kurum.adayListesi.sonaEkle(aday);
        return true;
    }

    private static boolean basvuruUygunMu(Kurum kurum, IsIlani ilan, Aday aday) {
        return kurum != null && ilan.isIlanAktifMi() && aday != null
                && ilan.getPozisyonAdi().equalsIgnoreCase(aday.getPozisyon())
                && kurum.adayListesi.ara(aday.getAdayNo()) == null;
    }

    public static String basvuruSirketi(Aday aday) {
        if (aday != null) {
            for (Kurum kurum : kurumlar) {
                if (kurum.adayListesi.ara(aday.getAdayNo()) == aday) return kurum.sirketAdi;
            }
        }
        return "Belirtilmedi";
    }

    public static boolean basvuruSil(AdayHesabi hesap, Aday aday) {
        if (hesap == null || aday == null || aday.getAsamaIndeksi() >= 3
                || !adayinBasvurulari(hesap).contains(aday)) return false;
        for (Kurum kurum : kurumlar) {
            if (kurum.adayListesi.ara(aday.getAdayNo()) == aday)
                return kurum.adayListesi.sil(aday.getAdayNo());
        }
        return false;
    }

    // Adayin sifresi dogruysa hesabi ve tum kurumlardaki basvurulari silinir.
    public static boolean adayHesabiSil(AdayHesabi hesap, String sifre) {
        if (hesap == null || !adayHesaplari.contains(hesap)
                || !hesap.sifreDogruMu(sifre)) return false;

        for (Kurum kurum : kurumlar) {
            for (Aday aday : kurum.adayListesi.hesabaGoreAdaylar(hesap.getEPosta())) {
                kurum.adayListesi.sil(aday.getAdayNo());
            }
        }

        return adayHesaplari.remove(hesap);
    }

    // Bir ilanin basvuru sayisi yalnizca kendi kurumundan hesaplanir.
    public static int ilanBasvuruSayisi(Kurum kurum, IsIlani ilan) {
        if (kurum == null || ilan == null || !kurumlar.contains(kurum)
                || !kurum.ilanlar.contains(ilan)) return 0;
        int sayi = 0;
        for (Aday aday : kurum.adayListesi.tumAdaylar()) {
            if (ilan.getPozisyonAdi().equalsIgnoreCase(aday.getPozisyon())) sayi++;
        }
        return sayi;
    }

    // Ilan silme: ilani ve yalnizca ona ait basvurulari siler.
    // Aday hesaplari ve diger kurumlarin ayni isimli ilanlari korunur.
    public static boolean ilanSil(Kurum kurum, IsIlani ilan) {
        if (kurum == null || ilan == null || !kurumlar.contains(kurum)
                || !kurum.ilanlar.contains(ilan)) return false;

        for (Aday aday : kurum.adayListesi.tumAdaylar()) {
            if (ilan.getPozisyonAdi().equalsIgnoreCase(aday.getPozisyon())) {
                kurum.adayListesi.sil(aday.getAdayNo());
            }
        }

        ilan.ilaniKapat();
        return kurum.ilanlar.remove(ilan);
    }

    public static void hesapBilgileriniSenkronla(String eskiMail, String yeniAd,
            String yeniTel, String yeniMail, String yeniEk) {
        for (Kurum kurum : kurumlar) {
            kurum.adayListesi.hesapBilgileriniSenkronla(eskiMail, yeniAd, yeniTel, yeniMail, yeniEk);
        }
    }
}
