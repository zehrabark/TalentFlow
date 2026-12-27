package zehrabark;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;

public class AnaEkran extends JFrame {

    private static final String SAYFA_GENEL = "GENEL";
    private static final String SAYFA_LISTE = "LISTE";
    private static final String SAYFA_DETAY = "DETAY";
    private static final String SAYFA_ILANLAR = "ILANLAR";

    private final String kullaniciAdi;

    private final SistemVerileri.Kurum kurum;
    private final List<IsIlani> ilanlar;
    private final AdayListesi adayListesi;

    private CardLayout sayfaDuzeni;
    private JPanel sayfalarPaneli;
    private String aktifSayfa = SAYFA_GENEL;

    private JButton btnMenuGenel;
    private JButton btnMenuListe;
    private JButton btnMenuDetay;
    private JButton btnMenuIlanlar;

    private JLabel ustBaslikEtiket;
    private JLabel ustAltBilgi;

    // Liste sayfasi
    private DefaultTableModel tabloModel;
    private JTable adayTablosu;
    private TableRowSorter<DefaultTableModel> siralayici;
    private boolean tabloYenileniyor;
    private boolean filtreGuncelleniyor;
    private JLabel listeToplamDeger;
    private JLabel listeBasvuruDeger;
    private JLabel listeMulakatDeger;
    private JLabel listeDegerlendirmeDeger;
    private JLabel listeSonuclandiDeger;
    private JLabel sonucSayacEtiketi;
    private JTextField aramaAlani;
    private JComboBox<String> asamaFiltreKutusu;
    private JComboBox<String> pozisyonFiltreKutusu;
    private JComboBox<String> kaynakFiltreKutusu;

    // Sag ozet karti
    private UiBilesenleri.AvatarPanel ozetAvatar;
    private JLabel ozetAd;
    private JLabel ozetMeta;
    private UiBilesenleri.RozetLabel ozetSonucRozet;
    private UiBilesenleri.RozetLabel ozetKaynakRozet;
    private JLabel ozetPozisyon;
    private JLabel ozetKriter;
    private JLabel ozetTarih;
    private JLabel ozetTel;
    private JLabel ozetMail;
    private UiBilesenleri.MiniAsamaPanel ozetMiniAsama;
    private JLabel ozetAsamaYazi;
    private UiBilesenleri.SkorBarPanel ozetSkorBar;
    private JLabel ozetOnElemeLbl;
    private JLabel ozetYorum;
    private JLabel linkProfilAc;

    // Aday profili
    private UiBilesenleri.AvatarPanel profilAvatar;
    private JLabel profilAd;
    private JLabel profilAlt;
    private UiBilesenleri.RozetLabel profilSonucRozet;
    private JLabel profilPozisyon;
    private JLabel profilEk;
    private JLabel profilKaynakTarih;
    private JLabel profilTel;
    private JLabel profilMail;
    private JLabel profilAsama;
    private JLabel profilSonuc;
    private UiBilesenleri.BuyukAsamaPanel ilerlemeCubugu;
    private UiBilesenleri.RozetLabel profilKriterOzetRozet;
    private JLabel profilKriterDetay;
    private JLabel profilOnYazi;
    private UiBilesenleri.SkorBarPanel profilSkorBar;
    private JLabel profilOnElemeNot;
    private JLabel profilYorumLbl;
    private JTextField profilNotAlani;
    private JTextArea profilYorumAlani;
    private JLabel profilKayitDurum;
    private JButton btnProfilIlerlet;
    private JButton btnProfilGeri;
    private JButton btnOnElemedeEle;
    private JButton btnProfilKaydet;
    private JButton btnProfilSil;

    // Genel Bakis
    private JLabel dashToplamDeger;
    private JLabel dashAcikIlanDeger;
    private JLabel dashOlumluOranDeger;
    private JLabel dashPortalDeger;
    private JPanel pozisyonGrafikPanel;
    private JPanel kararDagilimPanel;

    // Ilanlar
    private JPanel ilanKartlariPanel;

    private Aday seciliAday;

    public AnaEkran(SistemVerileri.Kurum kurum) {
        this.kurum = java.util.Objects.requireNonNull(kurum);
        this.kullaniciAdi = kurum.getYoneticiAdi();
        this.ilanlar = kurum.getIlanlar();
        this.adayListesi = kurum.getAdayListesi();

        setTitle("TalentFlow  |  " + kurum.getSirketAdi() + "  —  İK Yönetimi");
        setSize(1340, 790);
        setMinimumSize(new Dimension(1160, 680));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        arayuzuOlustur();
        verileriYenile();
        sayfayaGec(SAYFA_GENEL);
    }

    private void arayuzuOlustur() {
        JPanel anaPanel = new JPanel(new BorderLayout());
        anaPanel.setBackground(UiBilesenleri.ARKA_PLAN);

        anaPanel.add(solMenuOlustur(), BorderLayout.WEST);

        JPanel sagPanel = new JPanel(new BorderLayout(0, 14));
        sagPanel.setBackground(UiBilesenleri.ARKA_PLAN);
        sagPanel.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        sagPanel.add(ustBarOlustur(), BorderLayout.NORTH);

        sayfaDuzeni = new CardLayout();
        sayfalarPaneli = new JPanel(sayfaDuzeni);
        sayfalarPaneli.setOpaque(false);

        sayfalarPaneli.add(genelBakisSayfasiOlustur(), SAYFA_GENEL);
        sayfalarPaneli.add(listeSayfasiOlustur(), SAYFA_LISTE);
        sayfalarPaneli.add(detaySayfasiOlustur(), SAYFA_DETAY);
        sayfalarPaneli.add(ilanlarSayfasiOlustur(), SAYFA_ILANLAR);

        sagPanel.add(sayfalarPaneli, BorderLayout.CENTER);
        anaPanel.add(sagPanel, BorderLayout.CENTER);
        add(anaPanel);
    }

    private void sayfayaGec(String sayfaKodu) {
        this.aktifSayfa = sayfaKodu;
        sayfaDuzeni.show(sayfalarPaneli, sayfaKodu);

        if (SAYFA_GENEL.equals(sayfaKodu)) {
            ustBaslikEtiket.setText("Yönetim Özeti");
            genelBakisYenile();
        } else if (SAYFA_LISTE.equals(sayfaKodu)) {
            ustBaslikEtiket.setText("Aday Yönetimi");
            verileriYenile();
        } else if (SAYFA_DETAY.equals(sayfaKodu)) {
            ustBaslikEtiket.setText("Aday Profili");
            profilKayitDurum.setText("");
            profilSayfasiniGuncelle();
        } else if (SAYFA_ILANLAR.equals(sayfaKodu)) {
            ustBaslikEtiket.setText("İlan Yönetimi");
            ilanKartlariniYenile();
        }

        JButton[] butonlar = {btnMenuGenel, btnMenuListe, btnMenuDetay, btnMenuIlanlar};
        for (JButton b : butonlar) {
            if (b != null) b.repaint();
        }
    }

    private JPanel solMenuOlustur() {
        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(UiBilesenleri.LACIVERT);
        menu.setPreferredSize(new Dimension(240, 0));
        menu.setBorder(BorderFactory.createEmptyBorder(26, 16, 20, 16));

        JLabel logo = new JLabel("TalentFlow");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("SansSerif", Font.BOLD, 25));
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel altMarka = new JLabel("İK & Yönetim Paneli");
        altMarka.setForeground(UiBilesenleri.TURKUAZ);
        altMarka.setFont(new Font("SansSerif", Font.BOLD, 11));
        altMarka.setAlignmentX(Component.LEFT_ALIGNMENT);

        menu.add(logo);
        menu.add(Box.createRigidArea(new Dimension(0, 3)));
        menu.add(altMarka);
        menu.add(Box.createRigidArea(new Dimension(0, 26)));

        JButton btnEkle = UiBilesenleri.yuvarlakButon("+ Aday Ekle",
                UiBilesenleri.PETROL, UiBilesenleri.PETROL_HOVER, Color.WHITE, 40);
        btnEkle.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnEkle.addActionListener(e -> yeniAdayEklePenceresiAc());
        menu.add(btnEkle);

        JLabel ekleNot = new JLabel("Referans / dış kaynak kaydı");
        ekleNot.setForeground(new Color(148, 163, 184));
        ekleNot.setFont(new Font("SansSerif", Font.PLAIN, 10));
        ekleNot.setBorder(BorderFactory.createEmptyBorder(4, 4, 0, 0));
        ekleNot.setAlignmentX(Component.LEFT_ALIGNMENT);
        menu.add(ekleNot);
        menu.add(Box.createRigidArea(new Dimension(0, 22)));

        menu.add(bolumBasligi("ÇALIŞMA ALANI"));
        menu.add(Box.createRigidArea(new Dimension(0, 6)));

        btnMenuGenel = menuButonu("Genel Bakış", SAYFA_GENEL);
        btnMenuGenel.addActionListener(e -> sayfayaGec(SAYFA_GENEL));

        btnMenuListe = menuButonu("Aday Listesi", SAYFA_LISTE);
        btnMenuListe.addActionListener(e -> sayfayaGec(SAYFA_LISTE));

        btnMenuDetay = menuButonu("Aday Profili", SAYFA_DETAY);
        btnMenuDetay.addActionListener(e -> {
            if (seciliAday == null) {
                UiBilesenleri.showMessageDialog(this, "Önce listeden bir aday seçin.", "Bilgi", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            sayfayaGec(SAYFA_DETAY);
        });

        menu.add(btnMenuGenel);
        menu.add(Box.createRigidArea(new Dimension(0, 4)));
        menu.add(btnMenuListe);
        menu.add(Box.createRigidArea(new Dimension(0, 4)));
        menu.add(btnMenuDetay);

        menu.add(Box.createRigidArea(new Dimension(0, 22)));
        menu.add(bolumBasligi("YÖNETİM & ÇIKTI"));
        menu.add(Box.createRigidArea(new Dimension(0, 6)));

        btnMenuIlanlar = menuButonu("İlan Yönetimi", SAYFA_ILANLAR);
        btnMenuIlanlar.addActionListener(e -> sayfayaGec(SAYFA_ILANLAR));

        JButton btnRapor = menuButonu("Rapor İndir (.txt)", "RAPOR");
        btnRapor.addActionListener(e -> raporKaydet());

        JButton btnCsv = menuButonu("Excel Çıktısı (.csv)", "CSV");
        btnCsv.addActionListener(e -> csvKaydet());

        menu.add(btnMenuIlanlar);
        menu.add(Box.createRigidArea(new Dimension(0, 4)));
        menu.add(btnRapor);
        menu.add(Box.createRigidArea(new Dimension(0, 4)));
        menu.add(btnCsv);

        menu.add(Box.createVerticalGlue());

        JPanel kullaniciKarti = new JPanel(new BorderLayout(10, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UiBilesenleri.LACIVERT_HOVER);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
            }
        };
        kullaniciKarti.setOpaque(false);
        kullaniciKarti.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
        kullaniciKarti.setAlignmentX(Component.LEFT_ALIGNMENT);
        kullaniciKarti.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        UiBilesenleri.AvatarPanel kulAvatar = new UiBilesenleri.AvatarPanel(34);
        kulAvatar.setBilgi(kullaniciAdi, UiBilesenleri.PETROL);

        JPanel kulMetin = new JPanel(new GridLayout(2, 1, 0, 1));
        kulMetin.setOpaque(false);
        JLabel kAd = new JLabel(kullaniciAdi);
        kAd.setForeground(Color.WHITE);
        kAd.setFont(new Font("SansSerif", Font.BOLD, 12));
        JLabel kRol = new JLabel(kurum.getSirketAdi());
        kRol.setForeground(UiBilesenleri.TURKUAZ);
        kRol.setFont(new Font("SansSerif", Font.PLAIN, 10));
        kulMetin.add(kAd);
        kulMetin.add(kRol);

        kullaniciKarti.add(kulAvatar, BorderLayout.WEST);
        kullaniciKarti.add(kulMetin, BorderLayout.CENTER);

        menu.add(kullaniciKarti);
        menu.add(Box.createRigidArea(new Dimension(0, 10)));

        JButton btnCikis = UiBilesenleri.yuvarlakButon("Çıkış Yap",
                new Color(127, 29, 29), new Color(153, 27, 27), Color.WHITE, 36);
        btnCikis.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnCikis.addActionListener(e -> {
            new GirisEkrani().setVisible(true);
            dispose();
        });
        menu.add(btnCikis);

        return menu;
    }

    private JPanel ustBarOlustur() {
        JPanel bar = UiBilesenleri.yuvarlakKart(UiBilesenleri.KART_BEYAZ, UiBilesenleri.KART_KENAR, 12);
        bar.setLayout(new BorderLayout());
        bar.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JPanel sol = new JPanel(new GridLayout(2, 1, 0, 2));
        sol.setOpaque(false);

        ustBaslikEtiket = new JLabel("Yönetim Özeti");
        ustBaslikEtiket.setFont(new Font("SansSerif", Font.BOLD, 20));
        ustBaslikEtiket.setForeground(UiBilesenleri.YAZI_KOYU);

        ustAltBilgi = new JLabel();
        ustAltBilgi.setFont(new Font("SansSerif", Font.PLAIN, 12));

        sol.add(ustBaslikEtiket);
        sol.add(ustAltBilgi);

        JPanel sag = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        sag.setOpaque(false);
        sag.add(new UiBilesenleri.RozetLabel(
                kurum.getSirketAdi(), UiBilesenleri.TURKUAZ_ACIK, UiBilesenleri.PETROL_HOVER));
        sag.add(new UiBilesenleri.RozetLabel(
                "İK Yöneticisi",
                UiBilesenleri.MAVI_ACIK,
                new Color(12, 74, 110)));

        bar.add(sol, BorderLayout.WEST);
        bar.add(sag, BorderLayout.EAST);
        return bar;
    }

    // ==================== 0. SAYFA: GENEL BAKIS ====================
    private JPanel genelBakisSayfasiOlustur() {
        JPanel sayfa = new JPanel(new BorderLayout(0, 14));
        sayfa.setOpaque(false);

        JPanel banner = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, UiBilesenleri.LACIVERT, getWidth(), getHeight(), UiBilesenleri.PETROL);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
            }
        };
        banner.setOpaque(false);
        banner.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));

        JPanel bannerSol = new JPanel(new GridLayout(2, 1, 0, 4));
        bannerSol.setOpaque(false);
        JLabel b1 = new JLabel("Hoş geldin, " + kullaniciAdi);
        b1.setForeground(Color.WHITE);
        b1.setFont(new Font("SansSerif", Font.BOLD, 21));
        JLabel b2 = new JLabel(kurum.getSirketAdi() + " | İşe alım ve aday takip süreçleri");
        b2.setForeground(UiBilesenleri.TURKUAZ_ACIK);
        b2.setFont(new Font("SansSerif", Font.PLAIN, 13));
        bannerSol.add(b1);
        bannerSol.add(b2);

        JButton btnHizliIlan = UiBilesenleri.yuvarlakButon("İlanları Yönet →",
                Color.WHITE, UiBilesenleri.TURKUAZ_ACIK, UiBilesenleri.PETROL_HOVER, 36);
        btnHizliIlan.setPreferredSize(new Dimension(150, 36));
        btnHizliIlan.addActionListener(e -> sayfayaGec(SAYFA_ILANLAR));

        JPanel bannerSag = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 8));
        bannerSag.setOpaque(false);
        bannerSag.add(btnHizliIlan);

        banner.add(bannerSol, BorderLayout.WEST);
        banner.add(bannerSag, BorderLayout.EAST);

        JPanel kpiSatiri = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiSatiri.setOpaque(false);
        dashToplamDeger = new JLabel("0");
        dashAcikIlanDeger = new JLabel("0 / 0");
        dashOlumluOranDeger = new JLabel("%0");
        dashPortalDeger = new JLabel("0");

        kpiSatiri.add(kpiKarti("TOPLAM ADAY", dashToplamDeger, "Tüm pozisyonlardaki kayıt", UiBilesenleri.PETROL));
        kpiSatiri.add(kpiKarti("AÇIK İLAN", dashAcikIlanDeger, "Başvuruya açık pozisyon", new Color(2, 132, 199)));
        kpiSatiri.add(kpiKarti("OLUMLU ORANI", dashOlumluOranDeger, "Karara bağlananlar içinde", UiBilesenleri.YESIL));
        kpiSatiri.add(kpiKarti("PORTAL BAŞVURUSU", dashPortalDeger, "Adayların kendi başvurusu", UiBilesenleri.MOR));

        JPanel ustGrup = new JPanel(new BorderLayout(0, 14));
        ustGrup.setOpaque(false);
        ustGrup.add(banner, BorderLayout.NORTH);
        ustGrup.add(kpiSatiri, BorderLayout.CENTER);

        JPanel altGrup = new JPanel(new GridLayout(1, 2, 14, 0));
        altGrup.setOpaque(false);

        pozisyonGrafikPanel = new JPanel();
        pozisyonGrafikPanel.setOpaque(false);
        pozisyonGrafikPanel.setLayout(new BoxLayout(pozisyonGrafikPanel, BoxLayout.Y_AXIS));

        JPanel solKart = UiBilesenleri.yuvarlakKart(UiBilesenleri.KART_BEYAZ, UiBilesenleri.KART_KENAR, 14);
        solKart.setLayout(new BorderLayout(0, 12));
        solKart.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));
        JLabel sBas = new JLabel("Pozisyon Bazlı Başvuru ve Baraj Özeti");
        sBas.setFont(new Font("SansSerif", Font.BOLD, 15));
        sBas.setForeground(UiBilesenleri.YAZI_KOYU);
        solKart.add(sBas, BorderLayout.NORTH);
        solKart.add(pozisyonGrafikPanel, BorderLayout.CENTER);

        kararDagilimPanel = new JPanel();
        kararDagilimPanel.setOpaque(false);
        kararDagilimPanel.setLayout(new BoxLayout(kararDagilimPanel, BoxLayout.Y_AXIS));

        JPanel sagKart = UiBilesenleri.yuvarlakKart(UiBilesenleri.KART_BEYAZ, UiBilesenleri.KART_KENAR, 14);
        sagKart.setLayout(new BorderLayout(0, 12));
        sagKart.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));
        JLabel rBas = new JLabel("Karar ve Aşama Dağılımı");
        rBas.setFont(new Font("SansSerif", Font.BOLD, 15));
        rBas.setForeground(UiBilesenleri.YAZI_KOYU);
        sagKart.add(rBas, BorderLayout.NORTH);
        sagKart.add(kararDagilimPanel, BorderLayout.CENTER);

        altGrup.add(solKart);
        altGrup.add(sagKart);

        sayfa.add(ustGrup, BorderLayout.NORTH);
        sayfa.add(altGrup, BorderLayout.CENTER);
        return sayfa;
    }

    private void genelBakisYenile() {
        if (pozisyonGrafikPanel == null) return;

        List<Aday> tum = adayListesi.tumAdaylar();
        int toplam = tum.size();
        int olumlu = 0, olumsuz = 0, onElemeSayi = 0, beklemede = 0;
        Map<String, Integer> pozSayilari = new HashMap<>();
        Map<String, Integer> pozOlumlu = new HashMap<>();

        for (Aday a : tum) {
            pozSayilari.put(a.getPozisyon(), pozSayilari.getOrDefault(a.getPozisyon(), 0) + 1);
            String s = a.degerlendirmeSonucu();
            if ("Olumlu".equals(s)) {
                olumlu++;
                pozOlumlu.put(a.getPozisyon(), pozOlumlu.getOrDefault(a.getPozisyon(), 0) + 1);
            } else if ("Olumsuz".equals(s)) {
                olumsuz++;
                if (a.isOnElemedeElendi()) onElemeSayi++;
            } else {
                beklemede++;
            }
        }

        int kararVerilen = olumlu + olumsuz;
        int oran = (kararVerilen == 0) ? 0 : (int) Math.round((olumlu * 100.0) / kararVerilen);

        dashToplamDeger.setText(String.valueOf(toplam));
        dashAcikIlanDeger.setText(kurum.acikIlanSayisi() + " / " + ilanlar.size());
        dashOlumluOranDeger.setText("%" + oran);
        dashPortalDeger.setText(String.valueOf(adayListesi.kaynakSayisi("Aday Portalı")));

        int maxSayi = 1;
        for (IsIlani ilan : ilanlar) {
            maxSayi = Math.max(maxSayi, pozSayilari.getOrDefault(ilan.getPozisyonAdi(), 0));
        }

        pozisyonGrafikPanel.removeAll();
        for (IsIlani ilan : ilanlar) {
            int sayi = pozSayilari.getOrDefault(ilan.getPozisyonAdi(), 0);
            int ol = pozOlumlu.getOrDefault(ilan.getPozisyonAdi(), 0);
            Color renk = ilan.isIlanAktifMi() ? UiBilesenleri.PETROL : new Color(148, 163, 184);
            String durum = ilan.isIlanAktifMi() ? "Açık" : "Kapalı";
            pozisyonGrafikPanel.add(grafikSatiri(
                    ilan.getPozisyonAdi() + " (" + durum + " • Baraj: " + (int) ilan.getGecmeNotu() + ")",
                    sayi + " aday • " + ol + " olumlu",
                    sayi, maxSayi, renk));
            pozisyonGrafikPanel.add(Box.createRigidArea(new Dimension(0, 12)));
        }
        pozisyonGrafikPanel.add(Box.createVerticalGlue());
        pozisyonGrafikPanel.revalidate();
        pozisyonGrafikPanel.repaint();

        kararDagilimPanel.removeAll();
        int max = Math.max(1, toplam);
        kararDagilimPanel.add(grafikSatiri("Olumlu", olumlu + " aday", olumlu, max, UiBilesenleri.YESIL));
        kararDagilimPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        String olumsuzMetin = olumsuz + " aday" + (onElemeSayi > 0 ? " (" + onElemeSayi + " ön eleme)" : "");
        kararDagilimPanel.add(grafikSatiri("Olumsuz", olumsuzMetin, olumsuz, max, UiBilesenleri.KIRMIZI));
        kararDagilimPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        kararDagilimPanel.add(grafikSatiri("Beklemede", beklemede + " aday", beklemede, max, UiBilesenleri.AMBER));
        kararDagilimPanel.add(Box.createRigidArea(new Dimension(0, 14)));

        JLabel asamaBas = new JLabel("AŞAMA DAĞILIMI");
        asamaBas.setFont(new Font("SansSerif", Font.BOLD, 10));
        asamaBas.setForeground(UiBilesenleri.YAZI_SOLUK);
        asamaBas.setAlignmentX(Component.LEFT_ALIGNMENT);
        kararDagilimPanel.add(asamaBas);
        kararDagilimPanel.add(Box.createRigidArea(new Dimension(0, 8)));

        Color[] renkler = {UiBilesenleri.MAVI, UiBilesenleri.AMBER, UiBilesenleri.MOR, UiBilesenleri.YESIL};
        for (int i = 0; i < Aday.ASAMALAR.length; i++) {
            int s = adayListesi.asamaSayisi(Aday.ASAMALAR[i]);
            kararDagilimPanel.add(grafikSatiri(Aday.ASAMALAR[i], s + " kişi", s, max, renkler[i]));
            kararDagilimPanel.add(Box.createRigidArea(new Dimension(0, 6)));
        }
        kararDagilimPanel.add(Box.createVerticalGlue());
        kararDagilimPanel.revalidate();
        kararDagilimPanel.repaint();
    }

    private JPanel grafikSatiri(String solBaslik, String sagBilgi, int deger, int maks, Color renk) {
        JPanel satir = new JPanel(new BorderLayout(0, 4));
        satir.setOpaque(false);
        satir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        satir.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel ust = new JPanel(new BorderLayout());
        ust.setOpaque(false);
        JLabel s = new JLabel(solBaslik);
        s.setFont(new Font("SansSerif", Font.BOLD, 12));
        s.setForeground(UiBilesenleri.YAZI_KOYU);
        JLabel r = new JLabel(sagBilgi);
        r.setFont(new Font("SansSerif", Font.PLAIN, 11));
        r.setForeground(UiBilesenleri.YAZI_SOLUK);
        ust.add(s, BorderLayout.WEST);
        ust.add(r, BorderLayout.EAST);

        JPanel bar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(226, 232, 240));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                int doluluk = (maks <= 0) ? 0 : (int) Math.round((getWidth() * (double) deger) / maks);
                if (deger > 0 && doluluk < 8) doluluk = 8;
                g2.setColor(renk);
                g2.fillRoundRect(0, 0, doluluk, getHeight(), 8, 8);
                g2.dispose();
            }
        };
        bar.setOpaque(false);
        bar.setPreferredSize(new Dimension(100, 9));

        satir.add(ust, BorderLayout.NORTH);
        satir.add(bar, BorderLayout.CENTER);
        return satir;
    }

    // ==================== 1. SAYFA: ADAY LISTESI ====================
    private JPanel listeSayfasiOlustur() {
        JPanel orta = new JPanel(new BorderLayout(0, 14));
        orta.setOpaque(false);

        JPanel kartlar = new JPanel(new GridLayout(1, 5, 12, 0));
        kartlar.setOpaque(false);

        listeToplamDeger = new JLabel("0");
        listeBasvuruDeger = new JLabel("0");
        listeMulakatDeger = new JLabel("0");
        listeDegerlendirmeDeger = new JLabel("0");
        listeSonuclandiDeger = new JLabel("0");

        kartlar.add(istatistikKarti("TOPLAM", listeToplamDeger, UiBilesenleri.LACIVERT));
        kartlar.add(istatistikKarti("BAŞVURU", listeBasvuruDeger, UiBilesenleri.MAVI));
        kartlar.add(istatistikKarti("MÜLAKAT", listeMulakatDeger, UiBilesenleri.AMBER));
        kartlar.add(istatistikKarti("DEĞERLENDİRME", listeDegerlendirmeDeger, UiBilesenleri.MOR));
        kartlar.add(istatistikKarti("SONUÇLANDI", listeSonuclandiDeger, UiBilesenleri.YESIL));

        JPanel icerik = new JPanel(new BorderLayout(14, 0));
        icerik.setOpaque(false);
        icerik.add(tabloPaneliniOlustur(), BorderLayout.CENTER);
        icerik.add(sagOzetKartiOlustur(), BorderLayout.EAST);

        orta.add(kartlar, BorderLayout.NORTH);
        orta.add(icerik, BorderLayout.CENTER);
        return orta;
    }

    private JPanel tabloPaneliniOlustur() {
        JPanel tabloKutu = UiBilesenleri.yuvarlakKart(UiBilesenleri.KART_BEYAZ, UiBilesenleri.KART_KENAR, 14);
        tabloKutu.setLayout(new BorderLayout(0, 12));
        tabloKutu.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JPanel filtreAlani = new JPanel();
        filtreAlani.setOpaque(false);
        filtreAlani.setLayout(new BoxLayout(filtreAlani, BoxLayout.Y_AXIS));

        JPanel satir1 = new JPanel(new BorderLayout());
        satir1.setOpaque(false);
        JPanel satir1Sol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        satir1Sol.setOpaque(false);

        aramaAlani = UiBilesenleri.modernTextField(18);
        aramaAlani.setPreferredSize(new Dimension(245, 32));

        JButton btnTemizle = UiBilesenleri.yuvarlakButon("Sıfırla",
                UiBilesenleri.ARKA_PLAN, UiBilesenleri.KART_KENAR, UiBilesenleri.YAZI_KOYU, 32);
        btnTemizle.setPreferredSize(new Dimension(76, 32));

        satir1Sol.add(etk("Ara:"));
        satir1Sol.add(aramaAlani);
        satir1Sol.add(btnTemizle);

        sonucSayacEtiketi = new JLabel("");
        sonucSayacEtiketi.setFont(new Font("SansSerif", Font.BOLD, 12));
        sonucSayacEtiketi.setForeground(UiBilesenleri.YAZI_SOLUK);

        satir1.add(satir1Sol, BorderLayout.WEST);
        satir1.add(sonucSayacEtiketi, BorderLayout.EAST);

        JPanel satir2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        satir2.setOpaque(false);

        asamaFiltreKutusu = new JComboBox<>(new String[]{
            "Tümü", "Başvuru Alındı", "Mülakat", "Değerlendirme", "Sonuçlandı"
        });
        UiBilesenleri.stilComboBox(asamaFiltreKutusu);
        asamaFiltreKutusu.setPreferredSize(new Dimension(136, 32));

        pozisyonFiltreKutusu = new JComboBox<>();
        UiBilesenleri.stilComboBox(pozisyonFiltreKutusu);
        pozisyonFiltreKutusu.setPreferredSize(new Dimension(180, 32));
        pozisyonFiltreSecenekleriniGuncelle();

        kaynakFiltreKutusu = new JComboBox<>(new String[]{
            "Tüm Kaynaklar", "Portal", "Referans"
        });
        UiBilesenleri.stilComboBox(kaynakFiltreKutusu);
        kaynakFiltreKutusu.setPreferredSize(new Dimension(126, 32));

        JLabel siralaIpucu = new JLabel("Başlığa tıklayarak sırala");
        siralaIpucu.setFont(new Font("SansSerif", Font.ITALIC, 11));
        siralaIpucu.setForeground(UiBilesenleri.YAZI_SOLUK);

        satir2.add(etk("Aşama:"));
        satir2.add(asamaFiltreKutusu);
        satir2.add(etk("Pozisyon:"));
        satir2.add(pozisyonFiltreKutusu);
        satir2.add(etk("Kaynak:"));
        satir2.add(kaynakFiltreKutusu);
        satir2.add(siralaIpucu);

        filtreAlani.add(satir1);
        filtreAlani.add(Box.createRigidArea(new Dimension(0, 8)));
        filtreAlani.add(satir2);

        btnTemizle.addActionListener(e -> {
            filtreGuncelleniyor = true;
            aramaAlani.setText("");
            asamaFiltreKutusu.setSelectedIndex(0);
            pozisyonFiltreKutusu.setSelectedIndex(0);
            kaynakFiltreKutusu.setSelectedIndex(0);
            if (siralayici != null) {
                siralayici.setSortKeys(null);
            }
            filtreGuncelleniyor = false;
            verileriYenile();
        });

        aramaAlani.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { if (!filtreGuncelleniyor) verileriYenile(); }
            @Override public void removeUpdate(DocumentEvent e) { if (!filtreGuncelleniyor) verileriYenile(); }
            @Override public void changedUpdate(DocumentEvent e) { if (!filtreGuncelleniyor) verileriYenile(); }
        });
        asamaFiltreKutusu.addActionListener(e -> { if (!filtreGuncelleniyor) verileriYenile(); });
        pozisyonFiltreKutusu.addActionListener(e -> { if (!filtreGuncelleniyor) verileriYenile(); });
        kaynakFiltreKutusu.addActionListener(e -> { if (!filtreGuncelleniyor) verileriYenile(); });

        String[] kolonlar = {"ID", "Ad Soyad", "Tür", "Pozisyon", "Aşama", "Not", "Kaynak", "Sonuç"};
        tabloModel = new DefaultTableModel(kolonlar, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
            @Override public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 0 ? Integer.class : String.class;
            }
        };

        adayTablosu = new JTable(tabloModel);
        adayTablosu.setRowHeight(40);
        adayTablosu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        adayTablosu.setFont(new Font("SansSerif", Font.PLAIN, 12));
        adayTablosu.setShowVerticalLines(false);
        adayTablosu.setGridColor(UiBilesenleri.ARKA_PLAN);
        adayTablosu.setSelectionBackground(UiBilesenleri.TURKUAZ_ACIK);
        adayTablosu.setSelectionForeground(UiBilesenleri.YAZI_KOYU);

        siralayici = new TableRowSorter<>(tabloModel);
        siralayici.setComparator(5, (o1, o2) -> Double.compare(notSiralaDeger(o1), notSiralaDeger(o2)));
        adayTablosu.setRowSorter(siralayici);

        JTableHeader header = adayTablosu.getTableHeader();
        header.setFont(new Font("SansSerif", Font.BOLD, 11));
        header.setBackground(UiBilesenleri.PASIF_ZEMIN);
        header.setForeground(UiBilesenleri.YAZI_SOLUK);
        header.setPreferredSize(new Dimension(0, 38));
        header.setReorderingAllowed(false);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UiBilesenleri.KART_KENAR));

        adayTablosu.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setBorder(BorderFactory.createEmptyBorder(0, 7, 0, 7));
                setHorizontalAlignment((column == 0 || column == 5 || column == 6) ? SwingConstants.CENTER : SwingConstants.LEFT);
                setFont(getFont().deriveFont(column == 1 ? Font.BOLD : Font.PLAIN));
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : UiBilesenleri.ARKA_PLAN);
                    c.setForeground((column == 0 || column == 6) ? UiBilesenleri.YAZI_SOLUK : UiBilesenleri.YAZI_KOYU);
                }
                return c;
            }
        });
        adayTablosu.getColumnModel().getColumn(0).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
                setHorizontalAlignment(SwingConstants.CENTER);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : UiBilesenleri.ARKA_PLAN);
                    c.setForeground(UiBilesenleri.YAZI_SOLUK);
                }
                return c;
            }
        });
        adayTablosu.getColumnModel().getColumn(7).setCellRenderer(new UiBilesenleri.PillTabloRenderer());

        int[] genislikler = {48, 122, 98, 146, 108, 56, 68, 92};
        for (int i = 0; i < genislikler.length; i++) {
            adayTablosu.getColumnModel().getColumn(i).setPreferredWidth(genislikler[i]);
        }

        adayTablosu.getSelectionModel().addListSelectionListener(e -> {
            if (tabloYenileniyor || e.getValueIsAdjusting()) return;
            int viewSatir = adayTablosu.getSelectedRow();
            if (viewSatir != -1) {
                int modelSatir = adayTablosu.convertRowIndexToModel(viewSatir);
                int adayNo = (int) tabloModel.getValueAt(modelSatir, 0);
                seciliAday = adayListesi.ara(adayNo);
                ozetKartiniGuncelle();
            }
        });

        adayTablosu.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && seciliAday != null) {
                    sayfayaGec(SAYFA_DETAY);
                }
            }
        });

        JScrollPane scroll = new JScrollPane(adayTablosu);
        UiBilesenleri.kaydirmaStili(scroll, Color.WHITE);

        tabloKutu.add(filtreAlani, BorderLayout.NORTH);
        tabloKutu.add(scroll, BorderLayout.CENTER);
        return tabloKutu;
    }

    private double notSiralaDeger(Object o) {
        if (o == null) return -2.0;
        String s = o.toString().trim();
        if (s.equals("—") || s.isEmpty()) return -1.0;
        if (s.equals("Ön El.")) return -2.0;
        try {
            return Double.parseDouble(s.replace(',', '.'));
        } catch (NumberFormatException ex) {
            return -2.0;
        }
    }

    private void pozisyonFiltreSecenekleriniGuncelle() {
        if (pozisyonFiltreKutusu == null) return;
        filtreGuncelleniyor = true;
        Object secili = pozisyonFiltreKutusu.getSelectedItem();
        pozisyonFiltreKutusu.removeAllItems();
        pozisyonFiltreKutusu.addItem("Tüm Pozisyonlar");
        for (IsIlani ilan : ilanlar) {
            pozisyonFiltreKutusu.addItem(ilan.getPozisyonAdi());
        }
        if (secili != null && ("Tüm Pozisyonlar".equals(secili)
                || kurum.ilanBul(String.valueOf(secili)) != null)) {
            pozisyonFiltreKutusu.setSelectedItem(secili);
        } else {
            pozisyonFiltreKutusu.setSelectedIndex(0);
        }
        filtreGuncelleniyor = false;
    }

    private JPanel sagOzetKartiOlustur() {
        JPanel kart = UiBilesenleri.yuvarlakKart(UiBilesenleri.KART_BEYAZ, UiBilesenleri.KART_KENAR, 14);
        kart.setPreferredSize(new Dimension(288, 0));
        kart.setLayout(new BoxLayout(kart, BoxLayout.Y_AXIS));
        kart.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel baslik = new JLabel("ADAY ÖZETİ");
        baslik.setFont(new Font("SansSerif", Font.BOLD, 10));
        baslik.setForeground(UiBilesenleri.YAZI_SOLUK);
        baslik.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel ustProfil = new JPanel(new BorderLayout(12, 0));
        ustProfil.setOpaque(false);
        ustProfil.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        ustProfil.setAlignmentX(Component.LEFT_ALIGNMENT);

        ozetAvatar = new UiBilesenleri.AvatarPanel(48);
        JPanel isimKutusu = new JPanel();
        isimKutusu.setOpaque(false);
        isimKutusu.setLayout(new BoxLayout(isimKutusu, BoxLayout.Y_AXIS));

        ozetAd = new JLabel("Aday Seçin");
        ozetAd.setFont(new Font("SansSerif", Font.BOLD, 16));
        ozetAd.setForeground(UiBilesenleri.YAZI_KOYU);
        ozetMeta = UiBilesenleri.detaySatiri("Satıra tıklayın");

        isimKutusu.add(ozetAd);
        isimKutusu.add(Box.createRigidArea(new Dimension(0, 2)));
        isimKutusu.add(ozetMeta);

        ustProfil.add(ozetAvatar, BorderLayout.WEST);
        ustProfil.add(isimKutusu, BorderLayout.CENTER);

        JPanel rozetSatir = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        rozetSatir.setOpaque(false);
        rozetSatir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        rozetSatir.setAlignmentX(Component.LEFT_ALIGNMENT);

        ozetSonucRozet = new UiBilesenleri.RozetLabel("Beklemede", UiBilesenleri.AMBER_ACIK, UiBilesenleri.AMBER_KOYU);
        ozetKaynakRozet = new UiBilesenleri.RozetLabel("Portal", UiBilesenleri.MAVI_ACIK, new Color(12, 74, 110));
        rozetSatir.add(ozetSonucRozet);
        rozetSatir.add(ozetKaynakRozet);

        ozetPozisyon = UiBilesenleri.detaySatiri("Pozisyon: —");
        ozetKriter = UiBilesenleri.detaySatiri("Kriterler: —");
        ozetKriter.setForeground(UiBilesenleri.PETROL);
        ozetKriter.setFont(new Font("SansSerif", Font.BOLD, 11));
        ozetTarih = UiBilesenleri.detaySatiri("Başvuru: —");
        ozetTel = UiBilesenleri.detaySatiri("Telefon: —");
        ozetMail = UiBilesenleri.detaySatiri("E-Posta: —");

        ozetAsamaYazi = new JLabel("Aşama: —");
        ozetAsamaYazi.setFont(new Font("SansSerif", Font.BOLD, 12));
        ozetAsamaYazi.setForeground(UiBilesenleri.PETROL);
        ozetAsamaYazi.setAlignmentX(Component.LEFT_ALIGNMENT);

        ozetMiniAsama = new UiBilesenleri.MiniAsamaPanel();
        ozetMiniAsama.setAlignmentX(Component.LEFT_ALIGNMENT);

        ozetSkorBar = new UiBilesenleri.SkorBarPanel();
        ozetSkorBar.setAlignmentX(Component.LEFT_ALIGNMENT);

        ozetOnElemeLbl = new JLabel("<html><div style='color:#b91c1c;font-size:11px;width:210px;'>"
                + "Aday ön eleme aşamasında sonlandırıldı (mülakata çağrılmadı).</div></html>");
        ozetOnElemeLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        ozetOnElemeLbl.setVisible(false);

        JLabel yorumBas = new JLabel("İK NOTU");
        yorumBas.setFont(new Font("SansSerif", Font.BOLD, 10));
        yorumBas.setForeground(UiBilesenleri.YAZI_SOLUK);
        yorumBas.setAlignmentX(Component.LEFT_ALIGNMENT);

        ozetYorum = new JLabel("");
        ozetYorum.setAlignmentX(Component.LEFT_ALIGNMENT);

        linkProfilAc = new JLabel("<html><u>Tam profili görüntüle →</u></html>");
        linkProfilAc.setFont(new Font("SansSerif", Font.BOLD, 12));
        linkProfilAc.setForeground(UiBilesenleri.PETROL);
        linkProfilAc.setCursor(new Cursor(Cursor.HAND_CURSOR));
        linkProfilAc.setAlignmentX(Component.LEFT_ALIGNMENT);
        linkProfilAc.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (seciliAday != null) sayfayaGec(SAYFA_DETAY);
            }
            @Override public void mouseEntered(MouseEvent e) { linkProfilAc.setForeground(UiBilesenleri.PETROL_HOVER); }
            @Override public void mouseExited(MouseEvent e) { linkProfilAc.setForeground(UiBilesenleri.PETROL); }
        });

        kart.add(baslik);
        kart.add(Box.createRigidArea(new Dimension(0, 12)));
        kart.add(ustProfil);
        kart.add(Box.createRigidArea(new Dimension(0, 8)));
        kart.add(rozetSatir);
        kart.add(Box.createRigidArea(new Dimension(0, 10)));
        kart.add(ozetPozisyon);
        kart.add(Box.createRigidArea(new Dimension(0, 3)));
        kart.add(ozetKriter);
        kart.add(Box.createRigidArea(new Dimension(0, 3)));
        kart.add(ozetTarih);
        kart.add(Box.createRigidArea(new Dimension(0, 3)));
        kart.add(ozetTel);
        kart.add(Box.createRigidArea(new Dimension(0, 3)));
        kart.add(ozetMail);
        kart.add(Box.createRigidArea(new Dimension(0, 12)));
        kart.add(ozetAsamaYazi);
        kart.add(Box.createRigidArea(new Dimension(0, 6)));
        kart.add(ozetMiniAsama);
        kart.add(Box.createRigidArea(new Dimension(0, 12)));
        kart.add(ozetSkorBar);
        kart.add(ozetOnElemeLbl);
        kart.add(Box.createRigidArea(new Dimension(0, 12)));
        kart.add(yorumBas);
        kart.add(Box.createRigidArea(new Dimension(0, 4)));
        kart.add(ozetYorum);
        kart.add(Box.createVerticalGlue());
        kart.add(linkProfilAc);

        ozetKartiniGuncelle();
        return kart;
    }

    private void ozetKartiniGuncelle() {
        boolean var = (seciliAday != null);
        linkProfilAc.setVisible(var);
        ozetSonucRozet.setVisible(var);
        ozetKaynakRozet.setVisible(var);
        if (!var) {
            ozetAvatar.setBilgi("?", new Color(148, 163, 184));
            ozetAd.setText("Aday Seçin");
            ozetMeta.setText("Satıra tıklayarak özeti görün");
            ozetPozisyon.setText("Pozisyon: —");
            ozetKriter.setText("Kriterler: —");
            ozetTarih.setText("Başvuru: —");
            ozetTel.setText("Telefon: —");
            ozetMail.setText("E-Posta: —");
            ozetAsamaYazi.setText("Aşama: —");
            ozetMiniAsama.setAsama(-1);
            ozetSkorBar.setVisible(true);
            ozetSkorBar.setDeger(0, 70, "Beklemede");
            ozetOnElemeLbl.setVisible(false);
            ozetYorum.setText("");
            return;
        }

        ozetAvatar.setBilgi(seciliAday.getAdSoyad(), UiBilesenleri.avatarRengi(seciliAday.getAdSoyad()));
        ozetAd.setText(seciliAday.getAdSoyad());
        ozetMeta.setText("#" + seciliAday.getAdayNo() + "  •  " + seciliAday.adayTuru());

        String sonuc = seciliAday.degerlendirmeSonucu();
        if (seciliAday.isOnElemedeElendi()) {
            ozetSonucRozet.guncelle("Ön Eleme • Olumsuz", UiBilesenleri.KIRMIZI_ACIK, UiBilesenleri.KIRMIZI);
        } else {
            UiBilesenleri.rozetStiliAyarla(ozetSonucRozet, sonuc);
        }
        ozetKaynakRozet.guncelle(seciliAday.getKaynak(), UiBilesenleri.MAVI_ACIK, new Color(12, 74, 110));

        ozetPozisyon.setText("Pozisyon: " + seciliAday.getPozisyon());
        String kOzet = seciliAday.getKriterOzeti();
        ozetKriter.setText("Kriterler: " + (kOzet.isEmpty() ? "—" : kOzet));
        ozetTarih.setText("Başvuru: " + UiBilesenleri.tarihFormat(seciliAday.getBasvuruTarihi()));
        ozetTel.setText("Tel: " + seciliAday.getTelefon());
        ozetMail.setText("Mail: " + seciliAday.getEPosta());
        ozetAsamaYazi.setText("Aşama: " + seciliAday.getAsama());
        ozetMiniAsama.setAsama(seciliAday.getAsamaIndeksi());

        boolean onEleme = seciliAday.isOnElemedeElendi();
        ozetSkorBar.setVisible(!onEleme);
        ozetOnElemeLbl.setVisible(onEleme);
        if (!onEleme) {
            ozetSkorBar.setDeger(seciliAday.getDegerlendirmeNotu(), seciliAday.getGecmeNotu(), sonuc);
        }

        String yorum = seciliAday.getIkNotu().isEmpty() ? "—" : UiBilesenleri.htmlTemizle(seciliAday.getIkNotu());
        ozetYorum.setText("<html><div style='color:#475569;font-size:11px;width:205px;'>" + yorum + "</div></html>");
    }

    // ==================== 2. SAYFA: ADAY PROFILI ====================
    private JPanel detaySayfasiOlustur() {
        JPanel sayfa = new JPanel(new BorderLayout(0, 12));
        sayfa.setOpaque(false);

        JPanel ustSatir = new JPanel(new BorderLayout());
        ustSatir.setOpaque(false);
        JButton btnGeriListeye = UiBilesenleri.yuvarlakButon("← Aday Listesine Dön",
                UiBilesenleri.KART_BEYAZ, UiBilesenleri.KART_KENAR, UiBilesenleri.YAZI_KOYU, 34);
        btnGeriListeye.setPreferredSize(new Dimension(176, 34));
        btnGeriListeye.addActionListener(e -> sayfayaGec(SAYFA_LISTE));
        ustSatir.add(btnGeriListeye, BorderLayout.WEST);

        JPanel profilBanner = new JPanel(new BorderLayout(16, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, UiBilesenleri.LACIVERT, getWidth(), 0, UiBilesenleri.PETROL);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
            }
        };
        profilBanner.setOpaque(false);
        profilBanner.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));

        profilAvatar = new UiBilesenleri.AvatarPanel(58);
        JPanel profilKimlik = new JPanel();
        profilKimlik.setOpaque(false);
        profilKimlik.setLayout(new BoxLayout(profilKimlik, BoxLayout.Y_AXIS));

        profilAd = new JLabel("—");
        profilAd.setFont(new Font("SansSerif", Font.BOLD, 23));
        profilAd.setForeground(Color.WHITE);
        profilAlt = new JLabel("—");
        profilAlt.setFont(new Font("SansSerif", Font.PLAIN, 13));
        profilAlt.setForeground(UiBilesenleri.TURKUAZ_ACIK);
        profilKimlik.add(profilAd);
        profilKimlik.add(Box.createRigidArea(new Dimension(0, 2)));
        profilKimlik.add(profilAlt);

        profilSonucRozet = new UiBilesenleri.RozetLabel("Beklemede", UiBilesenleri.AMBER_ACIK, UiBilesenleri.AMBER_KOYU);
        JPanel bannerSag = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 12));
        bannerSag.setOpaque(false);
        bannerSag.add(profilSonucRozet);

        profilBanner.add(profilAvatar, BorderLayout.WEST);
        profilBanner.add(profilKimlik, BorderLayout.CENTER);
        profilBanner.add(bannerSag, BorderLayout.EAST);

        JPanel govde = new JPanel(new GridLayout(1, 2, 16, 0));
        govde.setOpaque(false);

        JPanel solKart = UiBilesenleri.yuvarlakKart(UiBilesenleri.KART_BEYAZ, UiBilesenleri.KART_KENAR, 14);
        solKart.setLayout(new BoxLayout(solKart, BoxLayout.Y_AXIS));
        solKart.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JLabel k1 = new JLabel("İLETİŞİM VE SÜREÇ");
        k1.setFont(new Font("SansSerif", Font.BOLD, 10));
        k1.setForeground(UiBilesenleri.YAZI_SOLUK);
        k1.setAlignmentX(Component.LEFT_ALIGNMENT);

        profilPozisyon = UiBilesenleri.detaySatiri("—");
        profilEk = UiBilesenleri.detaySatiri("—");
        profilKaynakTarih = UiBilesenleri.detaySatiri("—");
        profilTel = UiBilesenleri.detaySatiri("—");
        profilMail = UiBilesenleri.detaySatiri("—");

        ilerlemeCubugu = new UiBilesenleri.BuyukAsamaPanel();
        ilerlemeCubugu.setAlignmentX(Component.LEFT_ALIGNMENT);

        profilAsama = new JLabel("Aşama: —");
        profilAsama.setFont(new Font("SansSerif", Font.BOLD, 14));
        profilAsama.setForeground(UiBilesenleri.PETROL);
        profilAsama.setAlignmentX(Component.LEFT_ALIGNMENT);

        profilSonuc = new JLabel("Sonuç: —");
        profilSonuc.setFont(new Font("SansSerif", Font.BOLD, 13));
        profilSonuc.setForeground(UiBilesenleri.YAZI_KOYU);
        profilSonuc.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel asamaBtns = new JPanel(new GridLayout(1, 2, 10, 0));
        asamaBtns.setOpaque(false);
        asamaBtns.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        asamaBtns.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnProfilGeri = UiBilesenleri.yuvarlakButon("← Geri Al",
                UiBilesenleri.ARKA_PLAN, UiBilesenleri.KART_KENAR, UiBilesenleri.YAZI_KOYU, 36);
        btnProfilIlerlet = UiBilesenleri.yuvarlakButon("Mülakata Al →",
                UiBilesenleri.PETROL, UiBilesenleri.PETROL_HOVER, Color.WHITE, 36);

        btnProfilGeri.addActionListener(e -> profilGeriAlIslemi());
        btnProfilIlerlet.addActionListener(e -> profilIlerletIslemi());

        asamaBtns.add(btnProfilGeri);
        asamaBtns.add(btnProfilIlerlet);

        btnOnElemedeEle = UiBilesenleri.outlineButon("Ön Elemede Ele (Olumsuz)",
                UiBilesenleri.KIRMIZI, UiBilesenleri.KIRMIZI, UiBilesenleri.KIRMIZI_ACIK, 34);
        btnOnElemedeEle.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnOnElemedeEle.addActionListener(e -> onElemedeEleIslemi());

        btnProfilSil = UiBilesenleri.yuvarlakButon("Aday Kaydını Sil",
                UiBilesenleri.KIRMIZI_ACIK, new Color(252, 165, 165), UiBilesenleri.KIRMIZI, 34);
        btnProfilSil.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnProfilSil.addActionListener(e -> adaySil());

        solKart.add(k1);
        solKart.add(Box.createRigidArea(new Dimension(0, 8)));
        solKart.add(profilPozisyon);
        solKart.add(Box.createRigidArea(new Dimension(0, 3)));
        solKart.add(profilEk);
        solKart.add(Box.createRigidArea(new Dimension(0, 3)));
        solKart.add(profilKaynakTarih);
        solKart.add(Box.createRigidArea(new Dimension(0, 3)));
        solKart.add(profilTel);
        solKart.add(Box.createRigidArea(new Dimension(0, 3)));
        solKart.add(profilMail);
        solKart.add(Box.createRigidArea(new Dimension(0, 12)));
        solKart.add(ilerlemeCubugu);
        solKart.add(Box.createRigidArea(new Dimension(0, 6)));
        solKart.add(profilAsama);
        solKart.add(Box.createRigidArea(new Dimension(0, 2)));
        solKart.add(profilSonuc);
        solKart.add(Box.createRigidArea(new Dimension(0, 10)));
        solKart.add(asamaBtns);
        solKart.add(Box.createRigidArea(new Dimension(0, 8)));
        solKart.add(btnOnElemedeEle);
        solKart.add(Box.createVerticalGlue());
        solKart.add(Box.createRigidArea(new Dimension(0, 8)));
        solKart.add(btnProfilSil);

        JPanel sagDis = UiBilesenleri.yuvarlakKart(UiBilesenleri.KART_BEYAZ, UiBilesenleri.KART_KENAR, 14);
        sagDis.setLayout(new BorderLayout());
        sagDis.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 14));

        JPanel sagIcerik = new JPanel();
        sagIcerik.setBackground(UiBilesenleri.KART_BEYAZ);
        sagIcerik.setLayout(new BoxLayout(sagIcerik, BoxLayout.Y_AXIS));
        sagIcerik.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 8));

        JPanel basvuruUst = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        basvuruUst.setOpaque(false);
        basvuruUst.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel kBas = new JLabel("BAŞVURU BİLGİLERİ");
        kBas.setFont(new Font("SansSerif", Font.BOLD, 10));
        kBas.setForeground(UiBilesenleri.YAZI_SOLUK);
        profilKriterOzetRozet = new UiBilesenleri.RozetLabel("—", UiBilesenleri.PASIF_ZEMIN, UiBilesenleri.YAZI_SOLUK);
        basvuruUst.add(kBas);
        basvuruUst.add(Box.createRigidArea(new Dimension(10, 0)));
        basvuruUst.add(profilKriterOzetRozet);

        JPanel kriterKutu = new JPanel(new BorderLayout());
        kriterKutu.setBackground(UiBilesenleri.PASIF_ZEMIN);
        kriterKutu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiBilesenleri.KART_KENAR, 1, true),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        kriterKutu.setAlignmentX(Component.LEFT_ALIGNMENT);
        profilKriterDetay = new JLabel("");
        kriterKutu.add(profilKriterDetay, BorderLayout.CENTER);

        JLabel onYaziBas = new JLabel("Aday Ön Yazısı");
        onYaziBas.setFont(new Font("SansSerif", Font.BOLD, 11));
        onYaziBas.setForeground(UiBilesenleri.YAZI_KOYU);
        onYaziBas.setAlignmentX(Component.LEFT_ALIGNMENT);

        profilOnYazi = new JLabel("");
        profilOnYazi.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel ayirici = new JPanel();
        ayirici.setBackground(UiBilesenleri.KART_KENAR);
        ayirici.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        ayirici.setPreferredSize(new Dimension(100, 1));
        ayirici.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel k2 = new JLabel("DEĞERLENDİRME");
        k2.setFont(new Font("SansSerif", Font.BOLD, 10));
        k2.setForeground(UiBilesenleri.YAZI_SOLUK);
        k2.setAlignmentX(Component.LEFT_ALIGNMENT);

        profilSkorBar = new UiBilesenleri.SkorBarPanel();
        profilSkorBar.setAlignmentX(Component.LEFT_ALIGNMENT);

        profilOnElemeNot = new JLabel("<html><div style='color:#b91c1c;font-size:11px;width:360px;'>"
                + "Aday ön eleme aşamasında olumsuz sonuçlandırıldığı için mülakat puanı girilmedi.</div></html>");
        profilOnElemeNot.setAlignmentX(Component.LEFT_ALIGNMENT);
        profilOnElemeNot.setVisible(false);

        JLabel notLbl = new JLabel("Puan (1 – 100)");
        notLbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        notLbl.setForeground(UiBilesenleri.YAZI_KOYU);
        notLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        profilNotAlani = UiBilesenleri.modernTextField(20);
        profilNotAlani.setFont(new Font("SansSerif", Font.PLAIN, 13));
        profilNotAlani.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        profilNotAlani.setAlignmentX(Component.LEFT_ALIGNMENT);

        profilYorumLbl = new JLabel("İK Yorumu");
        profilYorumLbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        profilYorumLbl.setForeground(UiBilesenleri.YAZI_KOYU);
        profilYorumLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        profilYorumAlani = new JTextArea(4, 25);
        profilYorumAlani.setLineWrap(true);
        profilYorumAlani.setWrapStyleWord(true);
        profilYorumAlani.setFont(new Font("SansSerif", Font.PLAIN, 13));
        profilYorumAlani.setBorder(BorderFactory.createEmptyBorder(7, 10, 7, 10));

        JScrollPane yorumScroll = new JScrollPane(profilYorumAlani);
        yorumScroll.setBorder(BorderFactory.createLineBorder(UiBilesenleri.KART_KENAR, 1, true));
        yorumScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        yorumScroll.setPreferredSize(new Dimension(360, 92));
        yorumScroll.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel kaydetSatir = new JPanel(new BorderLayout(10, 0));
        kaydetSatir.setOpaque(false);
        kaydetSatir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        kaydetSatir.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnProfilKaydet = UiBilesenleri.yuvarlakButon("Kaydet",
                UiBilesenleri.PETROL, UiBilesenleri.PETROL_HOVER, Color.WHITE, 38);
        btnProfilKaydet.setPreferredSize(new Dimension(125, 38));
        btnProfilKaydet.addActionListener(e -> profilKaydet(true));

        profilKayitDurum = new JLabel("");
        profilKayitDurum.setFont(new Font("SansSerif", Font.BOLD, 12));
        profilKayitDurum.setForeground(UiBilesenleri.YESIL);

        kaydetSatir.add(btnProfilKaydet, BorderLayout.WEST);
        kaydetSatir.add(profilKayitDurum, BorderLayout.CENTER);

        sagIcerik.add(basvuruUst);
        sagIcerik.add(Box.createRigidArea(new Dimension(0, 6)));
        sagIcerik.add(kriterKutu);
        sagIcerik.add(Box.createRigidArea(new Dimension(0, 8)));
        sagIcerik.add(onYaziBas);
        sagIcerik.add(Box.createRigidArea(new Dimension(0, 3)));
        sagIcerik.add(profilOnYazi);
        sagIcerik.add(Box.createRigidArea(new Dimension(0, 12)));
        sagIcerik.add(ayirici);
        sagIcerik.add(Box.createRigidArea(new Dimension(0, 12)));
        sagIcerik.add(k2);
        sagIcerik.add(Box.createRigidArea(new Dimension(0, 8)));
        sagIcerik.add(profilSkorBar);
        sagIcerik.add(profilOnElemeNot);
        sagIcerik.add(Box.createRigidArea(new Dimension(0, 10)));
        sagIcerik.add(notLbl);
        sagIcerik.add(Box.createRigidArea(new Dimension(0, 4)));
        sagIcerik.add(profilNotAlani);
        sagIcerik.add(Box.createRigidArea(new Dimension(0, 10)));
        sagIcerik.add(profilYorumLbl);
        sagIcerik.add(Box.createRigidArea(new Dimension(0, 4)));
        sagIcerik.add(yorumScroll);
        sagIcerik.add(Box.createRigidArea(new Dimension(0, 12)));
        sagIcerik.add(kaydetSatir);

        JPanel sagSarici = new JPanel(new BorderLayout());
        sagSarici.setBackground(UiBilesenleri.KART_BEYAZ);
        sagSarici.add(sagIcerik, BorderLayout.NORTH);

        JScrollPane sagScroll = new JScrollPane(sagSarici);
        sagScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        UiBilesenleri.kaydirmaStili(sagScroll, UiBilesenleri.KART_BEYAZ);
        sagDis.add(sagScroll, BorderLayout.CENTER);

        govde.add(solKart);
        govde.add(sagDis);

        JPanel ustKisim = new JPanel(new BorderLayout(0, 12));
        ustKisim.setOpaque(false);
        ustKisim.add(ustSatir, BorderLayout.NORTH);
        ustKisim.add(profilBanner, BorderLayout.CENTER);

        sayfa.add(ustKisim, BorderLayout.NORTH);
        sayfa.add(govde, BorderLayout.CENTER);
        return sayfa;
    }

    private void profilSayfasiniGuncelle() {
        if (seciliAday == null) return;

        profilAvatar.setBilgi(seciliAday.getAdSoyad(), UiBilesenleri.avatarRengi(seciliAday.getAdSoyad()));
        profilAd.setText(seciliAday.getAdSoyad());
        profilAlt.setText("ID #" + seciliAday.getAdayNo() + "  •  " + seciliAday.adayTuru() + "  •  " + seciliAday.getPozisyon());

        String sonuc = seciliAday.degerlendirmeSonucu();
        boolean onEleme = seciliAday.isOnElemedeElendi();
        if (onEleme) {
            profilSonucRozet.guncelle("Ön Eleme • Olumsuz", UiBilesenleri.KIRMIZI_ACIK, UiBilesenleri.KIRMIZI);
        } else {
            UiBilesenleri.rozetStiliAyarla(profilSonucRozet, sonuc);
        }

        profilPozisyon.setText("Pozisyon: " + seciliAday.getPozisyon());
        profilEk.setText(seciliAday.ekBilgi());
        profilKaynakTarih.setText("Kaynak: " + seciliAday.getKaynak() + "  •  " + UiBilesenleri.tarihFormat(seciliAday.getBasvuruTarihi()));
        profilTel.setText("Telefon: " + seciliAday.getTelefon());
        profilMail.setText("E-Posta: " + seciliAday.getEPosta());
        profilAsama.setText("Aşama: " + seciliAday.getAsama());
        profilSonuc.setText("Sonuç: " + seciliAday.kararEtiketi());

        int idx = seciliAday.getAsamaIndeksi();
        ilerlemeCubugu.setAsama(idx);

        btnProfilIlerlet.setEnabled(idx < 3);
        if (idx == 0) btnProfilIlerlet.setText("Mülakata Al →");
        else if (idx == 1) btnProfilIlerlet.setText("Değerlendirmeye Al →");
        else if (idx == 2) btnProfilIlerlet.setText("Sonuçlandır →");
        else btnProfilIlerlet.setText("Tamamlandı");

        btnProfilGeri.setEnabled(idx > 0);
        if (idx == 3 && onEleme) {
            btnProfilGeri.setText("← Yeniden Aç");
        } else if (idx == 3) {
            btnProfilGeri.setText("← Kararı Yeniden Aç");
        } else {
            btnProfilGeri.setText("← Geri Al");
        }
        btnOnElemedeEle.setVisible(idx == 0);

        String kOzet = seciliAday.getKriterOzeti();
        if (kOzet.isEmpty()) {
            profilKriterOzetRozet.guncelle("Belirtilmedi", UiBilesenleri.PASIF_ZEMIN, UiBilesenleri.YAZI_SOLUK);
        } else if (kOzet.startsWith("0 /")) {
            profilKriterOzetRozet.guncelle(kOzet, UiBilesenleri.KIRMIZI_ACIK, UiBilesenleri.KIRMIZI);
        } else {
            String kDet = seciliAday.getKriterDetayi();
            if (kDet.contains("✗")) {
                profilKriterOzetRozet.guncelle(kOzet, UiBilesenleri.AMBER_ACIK, UiBilesenleri.AMBER_KOYU);
            } else {
                profilKriterOzetRozet.guncelle(kOzet, UiBilesenleri.TURKUAZ_ACIK, UiBilesenleri.PETROL_HOVER);
            }
        }

        String kDetay = seciliAday.getKriterDetayi();
        if (kDetay.isEmpty()) {
            profilKriterDetay.setText("<html><div style='color:#64748b;font-size:11px;font-style:italic;'>Kriter uygunluğu bilgisi girilmedi.</div></html>");
        } else {
            StringBuilder sb = new StringBuilder("<html><div style='width:340px;font-size:11px;'>");
            for (String satir : kDetay.split("\\R")) {
                String t = satir.trim();
                if (t.isEmpty()) continue;
                String renk = t.startsWith("✓") ? "#059669" : (t.startsWith("✗") ? "#b91c1c" : "#334155");
                sb.append("<div style='margin-bottom:3px;color:").append(renk).append(";'>")
                  .append(UiBilesenleri.htmlTemizle(t))
                  .append("</div>");
            }
            sb.append("</div></html>");
            profilKriterDetay.setText(sb.toString());
        }

        String onYazi = seciliAday.getOnYazi();
        if (onYazi.isEmpty()) {
            profilOnYazi.setText("<html><div style='color:#64748b;font-size:11px;font-style:italic;width:360px;'>Ön yazı eklenmedi.</div></html>");
        } else {
            profilOnYazi.setText("<html><div style='color:#334155;font-size:12px;width:360px;'>"
                    + UiBilesenleri.htmlTemizle(onYazi) + "</div></html>");
        }

        profilSkorBar.setVisible(!onEleme);
        profilOnElemeNot.setVisible(onEleme);
        if (!onEleme) {
            profilSkorBar.setDeger(seciliAday.getDegerlendirmeNotu(), seciliAday.getGecmeNotu(), sonuc);
        }

        if (idx == 0) profilYorumLbl.setText("Ön İnceleme / İK Notu (mülakata almak için)");
        else if (idx == 1) profilYorumLbl.setText("Mülakat Görüşme Notu");
        else if (idx == 2) profilYorumLbl.setText("İK Değerlendirme Yorumu (sonuçlandırmak için)");
        else profilYorumLbl.setText("İK Notu / Karar Açıklaması");

        boolean notAcik = seciliAday.notDuzenlenebilirMi() && !onEleme;
        profilNotAlani.setEnabled(notAcik);
        profilNotAlani.setBackground(notAcik ? Color.WHITE : UiBilesenleri.PASIF_ZEMIN);
        profilNotAlani.setText((!onEleme && seciliAday.getDegerlendirmeNotu() > 0)
                ? String.valueOf(seciliAday.getDegerlendirmeNotu()) : "");

        profilYorumAlani.setEnabled(true);
        profilYorumAlani.setBackground(Color.WHITE);
        profilYorumAlani.setText(seciliAday.getIkNotu());
        btnProfilKaydet.setEnabled(true);

        sayfalarPaneli.revalidate();
        sayfalarPaneli.repaint();
    }

    private boolean profilKaydet(boolean durumGoster) {
        if (seciliAday == null) return false;
        if (seciliAday.notDuzenlenebilirMi() && !seciliAday.isOnElemedeElendi()) {
            String giris = profilNotAlani.getText().trim().replace(',', '.');
            if (!giris.isEmpty()) {
                try {
                    double not = Double.parseDouble(giris);
                    if (not <= 0 || not > 100) throw new IllegalArgumentException();
                    seciliAday.setDegerlendirmeNotu(not);
                } catch (IllegalArgumentException ex) {
                    UiBilesenleri.showMessageDialog(this, "Lütfen 1 ile 100 arasında geçerli bir puan girin.", "Hata", JOptionPane.ERROR_MESSAGE);
                    profilNotAlani.requestFocus();
                    return false;
                }
            }
        }
        seciliAday.setIkNotu(profilYorumAlani.getText());
        if (durumGoster) {
            profilKayitDurum.setText("✓ Kaydedildi");
        }
        profilSayfasiniGuncelle();
        verileriYenile();
        return true;
    }

    private void profilIlerletIslemi() {
        if (seciliAday == null) return;
        if (!profilKaydet(false)) return;

        String hata = seciliAday.ilerlemeKontrol();
        if (hata != null) {
            UiBilesenleri.showMessageDialog(this, hata, "Aşama Geçiş Şartı", JOptionPane.WARNING_MESSAGE);
            if (seciliAday.getAsamaIndeksi() == 1) profilNotAlani.requestFocus();
            else profilYorumAlani.requestFocus();
            return;
        }
        seciliAday.asamaIlerlet();
        profilKayitDurum.setText("✓ Aşama güncellendi");
        profilSayfasiniGuncelle();
        verileriYenile();
    }

    private void onElemedeEleIslemi() {
        if (seciliAday == null || seciliAday.getAsamaIndeksi() != 0) return;
        String gerekce = UiBilesenleri.showInputDialog(this,
                seciliAday.getAdSoyad() + " adayını ön elemede olumsuz sonuçlandırmak için\ngerekçeyi girin (örn. Zorunlu kriterler karşılanmıyor):",
                "Ön Elemede Ele", JOptionPane.WARNING_MESSAGE);
        if (gerekce == null) return;
        if (gerekce.trim().length() < 3) {
            UiBilesenleri.showMessageDialog(this,
                    "Lütfen en az 3 karakterlik bir ön eleme gerekçesi girin.",
                    "Eksik Bilgi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (seciliAday.onElemedeEle(gerekce)) {
            profilKayitDurum.setText("✓ Ön elemede sonlandırıldı");
            profilSayfasiniGuncelle();
            verileriYenile();
        }
    }

    private void profilGeriAlIslemi() {
        if (seciliAday == null) return;
        int idx = seciliAday.getAsamaIndeksi();
        boolean onEleme = seciliAday.isOnElemedeElendi();
        if (idx == 3) {
            int onay = UiBilesenleri.showConfirmDialog(this,
                    onEleme
                            ? "Ön elemede elenen aday \"Başvuru Alındı\" aşamasına geri alınsın mı?"
                            : "Sonuçlanmış karar yeniden değerlendirme aşamasına açılsın mı?",
                    "Kararı Yeniden Aç", JOptionPane.YES_NO_OPTION);
            if (onay != JOptionPane.YES_OPTION) return;
        } else if (idx == 2) {
            int onay = UiBilesenleri.showConfirmDialog(this,
                    "Aday mülakat aşamasına geri alınsın mı?",
                    "Geri Alma Onayı", JOptionPane.YES_NO_OPTION);
            if (onay != JOptionPane.YES_OPTION) return;
        }

        if (seciliAday.asamaGeriAl()) {
            profilKayitDurum.setText("✓ Geri alındı");
            profilSayfasiniGuncelle();
            verileriYenile();
        }
    }

    // ==================== 3. SAYFA: ILAN YONETIMI ====================
    private JPanel ilanlarSayfasiOlustur() {
        JPanel sayfa = new JPanel(new BorderLayout(0, 14));
        sayfa.setOpaque(false);

        JPanel ust = new JPanel(new BorderLayout());
        ust.setOpaque(false);

        JLabel aciklama = new JLabel("Kapatma başvuruları korur. Silme, ilanı ve bağlı başvuruları kaldırır.");
        aciklama.setFont(new Font("SansSerif", Font.PLAIN, 13));
        aciklama.setForeground(UiBilesenleri.YAZI_SOLUK);

        JButton btnYeniIlan = UiBilesenleri.yuvarlakButon("+ Yeni İlan Aç",
                UiBilesenleri.PETROL, UiBilesenleri.PETROL_HOVER, Color.WHITE, 36);
        btnYeniIlan.setPreferredSize(new Dimension(145, 36));
        btnYeniIlan.addActionListener(e -> yeniIlanDialogAc());

        ust.add(aciklama, BorderLayout.WEST);
        ust.add(btnYeniIlan, BorderLayout.EAST);

        ilanKartlariPanel = new JPanel(new GridLayout(0, 2, 16, 16));
        ilanKartlariPanel.setOpaque(false);
        JPanel sarici = new JPanel(new BorderLayout());
        sarici.setOpaque(false);
        sarici.add(ilanKartlariPanel, BorderLayout.NORTH);

        JScrollPane sp = new JScrollPane(sarici);
        UiBilesenleri.kaydirmaStili(sp, UiBilesenleri.ARKA_PLAN);

        sayfa.add(ust, BorderLayout.NORTH);
        sayfa.add(sp, BorderLayout.CENTER);
        ilanKartlariniYenile();
        return sayfa;
    }

    private void ilanKartlariniYenile() {
        if (ilanKartlariPanel == null) return;
        ilanKartlariPanel.removeAll();

        List<Aday> tum = adayListesi.tumAdaylar();
        Map<String, Integer> basvuruMap = new HashMap<>();
        Map<String, Integer> olumluMap = new HashMap<>();
        for (Aday a : tum) {
            basvuruMap.put(a.getPozisyon(), basvuruMap.getOrDefault(a.getPozisyon(), 0) + 1);
            if ("Olumlu".equals(a.degerlendirmeSonucu())) {
                olumluMap.put(a.getPozisyon(), olumluMap.getOrDefault(a.getPozisyon(), 0) + 1);
            }
        }

        for (IsIlani ilan : ilanlar) {
            boolean acik = ilan.isIlanAktifMi();
            int basvuruSayi = basvuruMap.getOrDefault(ilan.getPozisyonAdi(), 0);
            int olumluSayi = olumluMap.getOrDefault(ilan.getPozisyonAdi(), 0);
            int kriterSayi = ilan.getKriterler().size();

            JPanel kart = UiBilesenleri.yuvarlakKart(UiBilesenleri.KART_BEYAZ, UiBilesenleri.KART_KENAR, 14);
            kart.setLayout(new BoxLayout(kart, BoxLayout.Y_AXIS));
            kart.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

            JPanel rozetler = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
            rozetler.setOpaque(false);
            rozetler.setAlignmentX(Component.LEFT_ALIGNMENT);
            rozetler.add(new UiBilesenleri.RozetLabel(
                    acik ? "AÇIK İLAN" : "KAPALI İLAN",
                    acik ? UiBilesenleri.YESIL_ACIK : UiBilesenleri.KIRMIZI_ACIK,
                    acik ? UiBilesenleri.YESIL : UiBilesenleri.KIRMIZI));
            rozetler.add(new UiBilesenleri.RozetLabel(
                    ilan.getCalismaSekli(),
                    UiBilesenleri.MAVI_ACIK,
                    new Color(12, 74, 110)));
            rozetler.add(new UiBilesenleri.RozetLabel(
                    kriterSayi + " kriter",
                    UiBilesenleri.PASIF_ZEMIN,
                    UiBilesenleri.YAZI_SOLUK));

            JLabel ad = new JLabel(ilan.getPozisyonAdi());
            ad.setFont(new Font("SansSerif", Font.BOLD, 19));
            ad.setForeground(UiBilesenleri.YAZI_KOYU);
            ad.setAlignmentX(Component.LEFT_ALIGNMENT);

            String tarihBilgi = "Yayın: " + UiBilesenleri.tarihFormat(ilan.getAcilisTarihi())
                    + " (" + UiBilesenleri.gunOnceMetni(ilan.getAcilisTarihi()) + ")"
                    + (acik ? "" : "  •  Kapanış: " + UiBilesenleri.tarihFormat(ilan.getKapanisTarihi()));
            JLabel tarihLbl = new JLabel(tarihBilgi);
            tarihLbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
            tarihLbl.setForeground(UiBilesenleri.YAZI_SOLUK);
            tarihLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel ist = new JLabel(basvuruSayi + " başvuru  •  " + olumluSayi + " olumlu  •  Geçme barajı: " + (int) ilan.getGecmeNotu());
            ist.setFont(new Font("SansSerif", Font.BOLD, 12));
            ist.setForeground(UiBilesenleri.PETROL);
            ist.setAlignmentX(Component.LEFT_ALIGNMENT);

            JPanel altBtns = new JPanel(new GridLayout(1, 4, 6, 0));
            altBtns.setOpaque(false);
            altBtns.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
            altBtns.setAlignmentX(Component.LEFT_ALIGNMENT);

            JButton btnBaraj = UiBilesenleri.outlineButon("Baraj",
                    UiBilesenleri.KART_KENAR, UiBilesenleri.YAZI_KOYU, UiBilesenleri.PASIF_ZEMIN, 36);
            btnBaraj.addActionListener(e -> {
                String giris = UiBilesenleri.showInputDialog(this,
                        ilan.getPozisyonAdi() + " için yeni geçme barajını girin (1–100):",
                        String.valueOf((int) ilan.getGecmeNotu()));
                if (giris == null) return;
                try {
                    double yeni = Double.parseDouble(giris.trim().replace(',', '.'));
                    if (!Double.isFinite(yeni) || yeni < 1 || yeni > 100) throw new IllegalArgumentException();
                    ilan.setGecmeNotu(yeni);
                    adayListesi.pozisyonBarajGuncelle(ilan.getPozisyonAdi(), yeni);
                    ilanKartlariniYenile();
                    verileriYenile();
                    genelBakisYenile();
                } catch (IllegalArgumentException ex) {
                    UiBilesenleri.showMessageDialog(this, "Lütfen 1 ile 100 arasında geçerli bir sayı girin.", "Hata", JOptionPane.ERROR_MESSAGE);
                }
            });

            JButton btnKriter = UiBilesenleri.outlineButon("Kriterler",
                    UiBilesenleri.PETROL, UiBilesenleri.PETROL, UiBilesenleri.TURKUAZ_ACIK, 36);
            btnKriter.addActionListener(e -> kriterDuzenleDialogAc(ilan));

            JButton btnDurum = UiBilesenleri.yuvarlakButon(
                    acik ? "İlanı Kapat" : "İlanı Aç",
                    acik ? UiBilesenleri.AMBER_ACIK : UiBilesenleri.YESIL_ACIK,
                    acik ? new Color(253, 230, 138) : new Color(187, 247, 208),
                    acik ? UiBilesenleri.AMBER_KOYU : UiBilesenleri.YESIL,
                    36);
            btnDurum.addActionListener(e -> {
                if (ilan.isIlanAktifMi()) ilan.ilaniKapat();
                else ilan.ilaniAc();
                ilanKartlariniYenile();
                verileriYenile();
                genelBakisYenile();
            });

            JButton btnIlanSil = UiBilesenleri.outlineButon("İlanı Sil",
                    UiBilesenleri.KIRMIZI, UiBilesenleri.KIRMIZI,
                    UiBilesenleri.KIRMIZI_ACIK, 36);
            btnIlanSil.addActionListener(e -> ilanSilIslemi(ilan));

            altBtns.add(btnBaraj);
            altBtns.add(btnKriter);
            altBtns.add(btnDurum);
            altBtns.add(btnIlanSil);

            kart.add(rozetler);
            kart.add(Box.createRigidArea(new Dimension(0, 10)));
            kart.add(ad);
            kart.add(Box.createRigidArea(new Dimension(0, 4)));
            kart.add(tarihLbl);
            kart.add(Box.createRigidArea(new Dimension(0, 8)));
            kart.add(ist);
            kart.add(Box.createRigidArea(new Dimension(0, 16)));
            kart.add(altBtns);

            ilanKartlariPanel.add(kart);
        }

        if (ilanlar.isEmpty()) {
            JPanel bos = UiBilesenleri.yuvarlakKart(UiBilesenleri.KART_BEYAZ,
                    UiBilesenleri.KART_KENAR, 14);
            bos.setLayout(new java.awt.GridBagLayout());
            bos.setBorder(BorderFactory.createEmptyBorder(32, 24, 32, 24));
            JLabel mesaj = new JLabel("Henüz ilan bulunmuyor.");
            mesaj.setFont(new Font("SansSerif", Font.PLAIN, 14));
            mesaj.setForeground(UiBilesenleri.YAZI_SOLUK);
            bos.add(mesaj);
            ilanKartlariPanel.add(bos);
        }
        ilanKartlariPanel.revalidate();
        ilanKartlariPanel.repaint();
    }

    private void ilanSilIslemi(IsIlani ilan) {
        int basvuruSayisi = SistemVerileri.ilanBasvuruSayisi(kurum, ilan);
        int onay = UiBilesenleri.showConfirmDialog(this,
                ilan.getPozisyonAdi() + " ilanı ve bu ilana ait " + basvuruSayisi
                + " başvuru kalıcı olarak silinecek. Aday hesapları ve diğer ilanlar korunacak. "
                + "Bu işlem geri alınamaz.",
                "İlanı Sil", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (onay != JOptionPane.YES_OPTION) return;

        if (!SistemVerileri.ilanSil(kurum, ilan)) {
            UiBilesenleri.showMessageDialog(this, "İlan silinemedi.", "Bilgi",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (seciliAday != null && adayListesi.ara(seciliAday.getAdayNo()) == null) {
            seciliAday = null;
        }
        pozisyonFiltreSecenekleriniGuncelle();
        ilanKartlariniYenile();
        verileriYenile();
        genelBakisYenile();
        UiBilesenleri.showMessageDialog(this, "İlan ve bağlı başvurular silindi.",
                "İşlem Tamamlandı", JOptionPane.INFORMATION_MESSAGE);
    }

    private void kriterDuzenleDialogAc(IsIlani ilan) {
        JDialog dialog = new JDialog(this, "Kriterleri Düzenle  |  " + ilan.getPozisyonAdi(), true);
        dialog.setSize(450, 340);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel kok = new JPanel(new BorderLayout(0, 12));
        kok.setBackground(Color.WHITE);
        kok.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPanel ust = new JPanel();
        ust.setOpaque(false);
        ust.setLayout(new BoxLayout(ust, BoxLayout.Y_AXIS));
        JLabel baslik = new JLabel(ilan.getPozisyonAdi() + " — Kriterler");
        baslik.setFont(new Font("SansSerif", Font.BOLD, 16));
        baslik.setForeground(UiBilesenleri.YAZI_KOYU);
        JLabel bilgi = new JLabel("Her satıra bir aranan nitelik yazın.");
        bilgi.setFont(new Font("SansSerif", Font.PLAIN, 12));
        bilgi.setForeground(UiBilesenleri.YAZI_SOLUK);
        ust.add(baslik);
        ust.add(Box.createRigidArea(new Dimension(0, 3)));
        ust.add(bilgi);

        JTextArea alan = new JTextArea(String.join("\n", ilan.getKriterler()));
        alan.setFont(new Font("SansSerif", Font.PLAIN, 13));
        alan.setLineWrap(true);
        alan.setWrapStyleWord(true);
        alan.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        JScrollPane sp = new JScrollPane(alan);
        sp.setBorder(BorderFactory.createLineBorder(UiBilesenleri.KART_KENAR, 1, true));

        JPanel alt = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        alt.setOpaque(false);
        JButton btnIptal = UiBilesenleri.yuvarlakButon("İptal",
                UiBilesenleri.PASIF_ZEMIN, UiBilesenleri.KART_KENAR, UiBilesenleri.YAZI_KOYU, 36);
        btnIptal.setPreferredSize(new Dimension(96, 36));
        JButton btnKaydet = UiBilesenleri.yuvarlakButon("Kaydet",
                UiBilesenleri.PETROL, UiBilesenleri.PETROL_HOVER, Color.WHITE, 36);
        btnKaydet.setPreferredSize(new Dimension(110, 36));

        btnIptal.addActionListener(e -> dialog.dispose());
        btnKaydet.addActionListener(e -> {
            List<String> liste = new ArrayList<>();
            for (String satir : alan.getText().split("\\R")) {
                String temiz = satir.trim();
                if (!temiz.isEmpty()) liste.add(temiz);
            }
            ilan.setKriterler(liste);
            dialog.dispose();
            ilanKartlariniYenile();
        });

        alt.add(btnIptal);
        alt.add(btnKaydet);

        kok.add(ust, BorderLayout.NORTH);
        kok.add(sp, BorderLayout.CENTER);
        kok.add(alt, BorderLayout.SOUTH);

        dialog.setContentPane(kok);
        dialog.setVisible(true);
    }

    private void yeniIlanDialogAc() {
        JDialog dialog = new JDialog(this, "Yeni İş İlanı Aç", true);
        dialog.setSize(455, 585);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel kok = new JPanel();
        kok.setBackground(Color.WHITE);
        kok.setLayout(new BoxLayout(kok, BoxLayout.Y_AXIS));
        kok.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));

        JLabel baslik = new JLabel("Yeni İlan Oluştur");
        baslik.setFont(new Font("SansSerif", Font.BOLD, 19));
        baslik.setForeground(UiBilesenleri.YAZI_KOYU);
        baslik.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField adAlani = UiBilesenleri.modernTextField(20);
        adAlani.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        adAlani.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField deptAlani = UiBilesenleri.modernTextField(20);
        deptAlani.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        deptAlani.setAlignmentX(Component.LEFT_ALIGNMENT);

        JComboBox<String> sekilKutusu = new JComboBox<>(new String[]{"Hibrit", "Ofisten", "Uzaktan"});
        UiBilesenleri.stilComboBox(sekilKutusu);
        sekilKutusu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        sekilKutusu.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField barajAlani = UiBilesenleri.modernTextField(20);
        barajAlani.setText("70");
        barajAlani.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        barajAlani.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextArea acikAlani = new JTextArea(3, 20);
        acikAlani.setLineWrap(true);
        acikAlani.setWrapStyleWord(true);
        acikAlani.setFont(new Font("SansSerif", Font.PLAIN, 13));
        acikAlani.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        JScrollPane acikSp = new JScrollPane(acikAlani);
        acikSp.setBorder(BorderFactory.createLineBorder(UiBilesenleri.KART_KENAR, 1, true));
        acikSp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));
        acikSp.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextArea kriterAlani = new JTextArea(4, 20);
        kriterAlani.setLineWrap(true);
        kriterAlani.setWrapStyleWord(true);
        kriterAlani.setFont(new Font("SansSerif", Font.PLAIN, 13));
        kriterAlani.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        JScrollPane kriterSp = new JScrollPane(kriterAlani);
        kriterSp.setBorder(BorderFactory.createLineBorder(UiBilesenleri.KART_KENAR, 1, true));
        kriterSp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));
        kriterSp.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel altBtns = new JPanel(new GridLayout(1, 2, 10, 0));
        altBtns.setOpaque(false);
        altBtns.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        altBtns.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnIptal = UiBilesenleri.yuvarlakButon("İptal",
                UiBilesenleri.PASIF_ZEMIN, UiBilesenleri.KART_KENAR, UiBilesenleri.YAZI_KOYU, 38);
        JButton btnKaydet = UiBilesenleri.yuvarlakButon("İlanı Yayınla",
                UiBilesenleri.PETROL, UiBilesenleri.PETROL_HOVER, Color.WHITE, 38);

        btnIptal.addActionListener(e -> dialog.dispose());
        btnKaydet.addActionListener(e -> {
            String ad = adAlani.getText().trim();
            String dept = deptAlani.getText().trim();
            String acik = acikAlani.getText().trim();
            if (ad.length() < 3 || dept.length() < 2) {
                UiBilesenleri.showMessageDialog(dialog, "Pozisyon adı ve departman boş olamaz.", "Hata", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (kurum.ilanBul(ad) != null) {
                UiBilesenleri.showMessageDialog(dialog, "Bu isimde bir ilan zaten mevcut.", "Hata", JOptionPane.ERROR_MESSAGE);
                return;
            }
            double baraj;
            try {
                baraj = Double.parseDouble(barajAlani.getText().trim().replace(',', '.'));
                if (!Double.isFinite(baraj) || baraj < 1 || baraj > 100) throw new IllegalArgumentException();
            } catch (IllegalArgumentException ex) {
                UiBilesenleri.showMessageDialog(dialog, "Geçme barajı 1–100 arasında olmalıdır.", "Hata", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (acik.isEmpty()) acik = "Detaylı görev tanımı görüşme sürecinde paylaşılacaktır.";

            List<String> kriterler = new ArrayList<>();
            for (String satir : kriterAlani.getText().split("\\R")) {
                String temiz = satir.trim();
                if (!temiz.isEmpty()) kriterler.add(temiz);
            }

            ilanlar.add(new IsIlani(kurum.getSirketAdi(), ad, dept, (String) sekilKutusu.getSelectedItem(), acik, kriterler, baraj, LocalDate.now()));
            pozisyonFiltreSecenekleriniGuncelle();
            dialog.dispose();
            ilanKartlariniYenile();
            verileriYenile();
            genelBakisYenile();
        });

        altBtns.add(btnIptal);
        altBtns.add(btnKaydet);

        kok.add(baslik);
        kok.add(Box.createRigidArea(new Dimension(0, 12)));
        kok.add(UiBilesenleri.formEtiketi("Pozisyon Adı"));
        kok.add(Box.createRigidArea(new Dimension(0, 3)));
        kok.add(adAlani);
        kok.add(Box.createRigidArea(new Dimension(0, 8)));
        kok.add(UiBilesenleri.formEtiketi("Departman"));
        kok.add(Box.createRigidArea(new Dimension(0, 3)));
        kok.add(deptAlani);
        kok.add(Box.createRigidArea(new Dimension(0, 8)));
        kok.add(UiBilesenleri.formEtiketi("Çalışma Şekli"));
        kok.add(Box.createRigidArea(new Dimension(0, 3)));
        kok.add(sekilKutusu);
        kok.add(Box.createRigidArea(new Dimension(0, 8)));
        kok.add(UiBilesenleri.formEtiketi("Geçme Barajı (1–100)"));
        kok.add(Box.createRigidArea(new Dimension(0, 3)));
        kok.add(barajAlani);
        kok.add(Box.createRigidArea(new Dimension(0, 8)));
        kok.add(UiBilesenleri.formEtiketi("İlan Açıklaması"));
        kok.add(Box.createRigidArea(new Dimension(0, 3)));
        kok.add(acikSp);
        kok.add(Box.createRigidArea(new Dimension(0, 8)));
        kok.add(UiBilesenleri.formEtiketi("Aranan Nitelikler / Kriterler (her satıra bir madde)"));
        kok.add(Box.createRigidArea(new Dimension(0, 3)));
        kok.add(kriterSp);
        kok.add(Box.createRigidArea(new Dimension(0, 14)));
        kok.add(altBtns);

        dialog.setContentPane(kok);
        dialog.setVisible(true);
    }

    // ==================== MANUEL ADAY EKLE DIALOG ====================
    private void yeniAdayEklePenceresiAc() {
        if (kurum.acikIlanSayisi() == 0) {
            UiBilesenleri.showMessageDialog(this, "Şu anda başvuruya açık ilan bulunmuyor.", "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog(this, "Manuel Aday Girişi", true);
        dialog.setSize(445, 555);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel kok = new JPanel();
        kok.setBackground(Color.WHITE);
        kok.setLayout(new BoxLayout(kok, BoxLayout.Y_AXIS));
        kok.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));

        JLabel baslik = new JLabel("Manuel Aday Kaydı");
        baslik.setFont(new Font("SansSerif", Font.BOLD, 19));
        baslik.setForeground(UiBilesenleri.YAZI_KOYU);
        baslik.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel alt = new JLabel("Referans veya dış kanallardan gelen adaylar için.");
        alt.setFont(new Font("SansSerif", Font.PLAIN, 12));
        alt.setForeground(UiBilesenleri.YAZI_SOLUK);
        alt.setAlignmentX(Component.LEFT_ALIGNMENT);

        JComboBox<IsIlani> pozisyonKutusu = new JComboBox<>();
        for (IsIlani ilan : ilanlar) {
            if (ilan.isIlanAktifMi()) pozisyonKutusu.addItem(ilan);
        }
        UiBilesenleri.stilComboBox(pozisyonKutusu);
        pozisyonKutusu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        pozisyonKutusu.setAlignmentX(Component.LEFT_ALIGNMENT);

        JComboBox<String> turKutusu = new JComboBox<>(new String[]{"Stajyer", "Deneyimli Uzman"});
        UiBilesenleri.stilComboBox(turKutusu);
        turKutusu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        turKutusu.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField adAlani = UiBilesenleri.modernTextField(20);
        adAlani.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        adAlani.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField telAlani = UiBilesenleri.modernTextField(20);
        telAlani.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        telAlani.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField mailAlani = UiBilesenleri.modernTextField(20);
        mailAlani.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        mailAlani.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel ekEtiket = UiBilesenleri.formEtiketi("Eğitim Durumu");
        JTextField ekAlani = UiBilesenleri.modernTextField(20);
        ekAlani.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        ekAlani.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField onNotAlani = UiBilesenleri.modernTextField(20);
        onNotAlani.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        onNotAlani.setAlignmentX(Component.LEFT_ALIGNMENT);

        turKutusu.addActionListener(e -> ekEtiket.setText(
                "Stajyer".equals(turKutusu.getSelectedItem()) ? "Eğitim Durumu" : "Tecrübe Yılı (1–50)"));

        JPanel altBtns = new JPanel(new GridLayout(1, 2, 10, 0));
        altBtns.setOpaque(false);
        altBtns.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        altBtns.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnIptal = UiBilesenleri.yuvarlakButon("İptal",
                UiBilesenleri.ARKA_PLAN, UiBilesenleri.KART_KENAR, UiBilesenleri.YAZI_KOYU, 38);
        JButton btnKaydet = UiBilesenleri.yuvarlakButon("Kaydet",
                UiBilesenleri.PETROL, UiBilesenleri.PETROL_HOVER, Color.WHITE, 38);

        btnIptal.addActionListener(e -> dialog.dispose());
        btnKaydet.addActionListener(e -> {
            IsIlani seciliIlan = (IsIlani) pozisyonKutusu.getSelectedItem();
            if (seciliIlan == null || !seciliIlan.isIlanAktifMi()) {
                UiBilesenleri.showMessageDialog(dialog, "Seçilen ilan şu an kapalı.", "Hata", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String ad = adAlani.getText().trim();
            String tel = telAlani.getText().trim();
            String mail = mailAlani.getText().trim();
            String ek = ekAlani.getText().trim();

            if (!ad.matches("^[a-zA-ZçÇğĞıİöÖşŞüÜ\\s]{2,50}$")) {
                UiBilesenleri.showMessageDialog(dialog, "Ad soyad 2–50 harf olmalı ve rakam içermemelidir.", "Hata", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!tel.matches("^05[0-9]{9}$")) {
                UiBilesenleri.showMessageDialog(dialog, "Telefon 05 ile başlamalı ve 11 haneli olmalıdır.", "Hata", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!mail.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
                UiBilesenleri.showMessageDialog(dialog, "Geçerli bir e-posta adresi girin.", "Hata", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (adayListesi.ayniIlanBasvurusuVarMi(mail, seciliIlan.getPozisyonAdi())) {
                UiBilesenleri.showMessageDialog(dialog, "Bu aday bu ilana zaten başvurmuş.", "Bilgi", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            int yeniNo = SistemVerileri.yeniAdayNoAl();
            Aday yeniAday;
            if ("Stajyer".equals(turKutusu.getSelectedItem())) {
                if (ek.length() < 2) {
                    UiBilesenleri.showMessageDialog(dialog, "Eğitim durumu boş bırakılamaz.", "Hata", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                yeniAday = new StajyerAdayi(yeniNo, ad, tel, mail, seciliIlan.getPozisyonAdi(),
                        seciliIlan.getGecmeNotu(), ek, LocalDate.now(), "Manuel / Referans", mail);
            } else {
                try {
                    int yil = Integer.parseInt(ek);
                    if (yil < 1 || yil > 50) throw new NumberFormatException();
                    yeniAday = new DeneyimliAday(yeniNo, ad, tel, mail, seciliIlan.getPozisyonAdi(),
                            seciliIlan.getGecmeNotu(), yil, LocalDate.now(), "Manuel / Referans", mail);
                } catch (NumberFormatException ex) {
                    UiBilesenleri.showMessageDialog(dialog, "Tecrübe yılı 1 ile 50 arasında tam sayı olmalıdır.", "Hata", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            String onNot = onNotAlani.getText().trim();
            if (!onNot.isEmpty()) {
                yeniAday.setOnYazi(onNot);
            }

            adayListesi.sonaEkle(yeniAday);
            seciliAday = yeniAday;
            dialog.dispose();
            sayfayaGec(SAYFA_LISTE);
        });

        altBtns.add(btnIptal);
        altBtns.add(btnKaydet);

        kok.add(baslik);
        kok.add(Box.createRigidArea(new Dimension(0, 2)));
        kok.add(alt);
        kok.add(Box.createRigidArea(new Dimension(0, 12)));
        kok.add(UiBilesenleri.formEtiketi("Açık Pozisyon"));
        kok.add(Box.createRigidArea(new Dimension(0, 2)));
        kok.add(pozisyonKutusu);
        kok.add(Box.createRigidArea(new Dimension(0, 7)));
        kok.add(UiBilesenleri.formEtiketi("Aday Türü"));
        kok.add(Box.createRigidArea(new Dimension(0, 2)));
        kok.add(turKutusu);
        kok.add(Box.createRigidArea(new Dimension(0, 7)));
        kok.add(UiBilesenleri.formEtiketi("Ad Soyad"));
        kok.add(Box.createRigidArea(new Dimension(0, 2)));
        kok.add(adAlani);
        kok.add(Box.createRigidArea(new Dimension(0, 7)));
        kok.add(UiBilesenleri.formEtiketi("Telefon (05XXXXXXXXX)"));
        kok.add(Box.createRigidArea(new Dimension(0, 2)));
        kok.add(telAlani);
        kok.add(Box.createRigidArea(new Dimension(0, 7)));
        kok.add(UiBilesenleri.formEtiketi("E-Posta"));
        kok.add(Box.createRigidArea(new Dimension(0, 2)));
        kok.add(mailAlani);
        kok.add(Box.createRigidArea(new Dimension(0, 7)));
        kok.add(ekEtiket);
        kok.add(Box.createRigidArea(new Dimension(0, 2)));
        kok.add(ekAlani);
        kok.add(Box.createRigidArea(new Dimension(0, 7)));
        kok.add(UiBilesenleri.formEtiketi("Referans / Ön Not (isteğe bağlı)"));
        kok.add(Box.createRigidArea(new Dimension(0, 2)));
        kok.add(onNotAlani);
        kok.add(Box.createRigidArea(new Dimension(0, 14)));
        kok.add(altBtns);

        dialog.setContentPane(kok);
        dialog.setVisible(true);
    }

    // ==================== VERI & YARDIMCILAR ====================
    private void verileriYenile() {
        tabloYenileniyor = true;
        String asamaFiltre = (asamaFiltreKutusu != null) ? (String) asamaFiltreKutusu.getSelectedItem() : "Tümü";
        String pozisyonFiltre = (pozisyonFiltreKutusu != null) ? (String) pozisyonFiltreKutusu.getSelectedItem() : "Tüm Pozisyonlar";
        String kaynakFiltre = (kaynakFiltreKutusu != null) ? (String) kaynakFiltreKutusu.getSelectedItem() : "Tüm Kaynaklar";
        String aranan = (aramaAlani != null) ? aramaAlani.getText() : "";

        adayListesi.tabloyaDoldur(tabloModel, asamaFiltre, pozisyonFiltre, kaynakFiltre, aranan);

        listeToplamDeger.setText(String.valueOf(adayListesi.boyut()));
        listeBasvuruDeger.setText(String.valueOf(adayListesi.asamaSayisi("Başvuru Alındı")));
        listeMulakatDeger.setText(String.valueOf(adayListesi.asamaSayisi("Mülakat")));
        listeDegerlendirmeDeger.setText(String.valueOf(adayListesi.asamaSayisi("Değerlendirme")));
        listeSonuclandiDeger.setText(String.valueOf(adayListesi.asamaSayisi("Sonuçlandı")));

        int acikSayi = kurum.acikIlanSayisi();
        ustAltBilgi.setText("Açık İlan: " + acikSayi + " / " + ilanlar.size() + "  •  Toplam " + adayListesi.boyut() + " aday");
        ustAltBilgi.setForeground(acikSayi > 0 ? UiBilesenleri.YAZI_SOLUK : UiBilesenleri.KIRMIZI);

        if (sonucSayacEtiketi != null) {
            sonucSayacEtiketi.setText("Gösterilen: " + tabloModel.getRowCount() + " / " + adayListesi.boyut());
        }

        if (seciliAday != null) {
            int hedef = seciliAday.getAdayNo();
            for (int i = 0; i < tabloModel.getRowCount(); i++) {
                if ((int) tabloModel.getValueAt(i, 0) == hedef) {
                    int viewSatir = adayTablosu.convertRowIndexToView(i);
                    if (viewSatir != -1) {
                        adayTablosu.setRowSelectionInterval(viewSatir, viewSatir);
                    }
                    break;
                }
            }
        }
        tabloYenileniyor = false;
        ozetKartiniGuncelle();
    }

    private void adaySil() {
        if (seciliAday == null) return;
        int onay = UiBilesenleri.showConfirmDialog(this,
                "#" + seciliAday.getAdayNo() + " " + seciliAday.getAdSoyad() + " kaydı silinsin mi?",
                "Silme Onayı", JOptionPane.YES_NO_OPTION);
        if (onay == JOptionPane.YES_OPTION) {
            adayListesi.sil(seciliAday.getAdayNo());
            seciliAday = null;
            sayfayaGec(SAYFA_LISTE);
        }
    }

    private void raporKaydet() {
        JFileChooser secici = new JFileChooser();
        secici.setDialogTitle("Aday Raporunu Kaydet");
        secici.setFileFilter(new FileNameExtensionFilter("Metin Dosyası (*.txt)", "txt"));
        secici.setSelectedFile(new File("TalentFlow_Aday_Raporu.txt"));
        if (secici.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File dosya = secici.getSelectedFile();
        if (!dosya.getName().toLowerCase(UiBilesenleri.TR).endsWith(".txt")) {
            dosya = new File(dosya.getAbsolutePath() + ".txt");
        }

        try (OutputStreamWriter writer = new OutputStreamWriter(new FileOutputStream(dosya), StandardCharsets.UTF_8)) {
            writer.write(adayListesi.raporMetniOlustur(ilanlar, kurum.getSirketAdi()));
            UiBilesenleri.showMessageDialog(this, "Rapor kaydedildi:\n" + dosya.getAbsolutePath(), "Rapor Hazır", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            UiBilesenleri.showMessageDialog(this, "Rapor kaydedilirken hata oluştu: " + ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void csvKaydet() {
        JFileChooser secici = new JFileChooser();
        secici.setDialogTitle("Excel CSV Çıktısını Kaydet");
        secici.setFileFilter(new FileNameExtensionFilter("CSV Dosyası (*.csv)", "csv"));
        secici.setSelectedFile(new File("TalentFlow_Aday_Listesi.csv"));
        if (secici.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File dosya = secici.getSelectedFile();
        if (!dosya.getName().toLowerCase(UiBilesenleri.TR).endsWith(".csv")) {
            dosya = new File(dosya.getAbsolutePath() + ".csv");
        }

        try (OutputStreamWriter writer = new OutputStreamWriter(new FileOutputStream(dosya), StandardCharsets.UTF_8)) {
            writer.write('\uFEFF'); // Excel'de Türkçe karakter uyumu için UTF-8 BOM
            writer.write(adayListesi.csvMetniOlustur());
            UiBilesenleri.showMessageDialog(this, "CSV dosyası kaydedildi:\n" + dosya.getAbsolutePath(), "Excel Çıktısı Hazır", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            UiBilesenleri.showMessageDialog(this, "CSV kaydedilirken hata oluştu: " + ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JLabel etk(String metin) {
        JLabel l = new JLabel(metin);
        l.setFont(new Font("SansSerif", Font.BOLD, 12));
        l.setForeground(UiBilesenleri.YAZI_SOLUK);
        return l;
    }

    private JLabel bolumBasligi(String yazi) {
        JLabel lbl = new JLabel(yazi);
        lbl.setForeground(new Color(148, 163, 184));
        lbl.setFont(new Font("SansSerif", Font.BOLD, 10));
        lbl.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JButton menuButonu(String yazi, String sayfaKodu) {
        JButton btn = new JButton(yazi) {
            @Override
            protected void paintComponent(Graphics g) {
                boolean aktif = sayfaKodu.equals(aktifSayfa);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (aktif) {
                    g2.setColor(UiBilesenleri.LACIVERT_AKTIF);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                    g2.setColor(UiBilesenleri.TURKUAZ);
                    g2.fillRoundRect(0, 8, 4, getHeight() - 16, 4, 4);
                } else {
                    g2.setColor(getBackground());
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                }
                g2.dispose();
                setForeground(aktif ? UiBilesenleri.TURKUAZ : new Color(226, 232, 240));
                super.paintComponent(g);
            }
        };
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btn.setPreferredSize(new Dimension(204, 38));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setForeground(new Color(226, 232, 240));
        btn.setBackground(UiBilesenleri.LACIVERT);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 10));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btn.setBackground(UiBilesenleri.LACIVERT_HOVER); }
            @Override public void mouseExited(MouseEvent e) { btn.setBackground(UiBilesenleri.LACIVERT); }
        });
        return btn;
    }

    private JPanel istatistikKarti(String baslik, JLabel degerEtiket, Color vurgu) {
        JPanel kart = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UiBilesenleri.KART_BEYAZ);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 2, 12, 12);
                g2.setColor(vurgu);
                g2.fillRoundRect(0, 0, getWidth() - 1, 4, 4, 4);
                g2.setColor(UiBilesenleri.KART_KENAR);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 2, 12, 12);
                g2.dispose();
            }
        };
        kart.setOpaque(false);
        kart.setLayout(new BoxLayout(kart, BoxLayout.Y_AXIS));
        kart.setBorder(BorderFactory.createEmptyBorder(14, 16, 12, 16));

        JLabel ust = new JLabel(baslik);
        ust.setFont(new Font("SansSerif", Font.BOLD, 10));
        ust.setForeground(UiBilesenleri.YAZI_SOLUK);

        degerEtiket.setFont(new Font("SansSerif", Font.BOLD, 25));
        degerEtiket.setForeground(vurgu);

        kart.add(ust);
        kart.add(Box.createRigidArea(new Dimension(0, 3)));
        kart.add(degerEtiket);
        return kart;
    }

    private JPanel kpiKarti(String baslik, JLabel degerEtiket, String altNot, Color vurgu) {
        JPanel kart = istatistikKarti(baslik, degerEtiket, vurgu);
        JLabel alt = new JLabel(altNot);
        alt.setFont(new Font("SansSerif", Font.PLAIN, 11));
        alt.setForeground(UiBilesenleri.YAZI_SOLUK);
        kart.add(Box.createRigidArea(new Dimension(0, 2)));
        kart.add(alt);
        return kart;
    }
}