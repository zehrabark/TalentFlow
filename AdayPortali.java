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
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class AdayPortali extends JFrame {

    private static final String SAYFA_ILANLAR = "ILANLAR";
    private static final String SAYFA_BASVURULAR = "BASVURULAR";
    private static final String SAYFA_PROFIL = "PROFIL";

    private final AdayHesabi aktifHesap;

    private CardLayout sayfaDuzeni;
    private JPanel sayfalarPaneli;
    private String aktifSayfa = SAYFA_ILANLAR;

    private JButton btnMenuIlanlar;
    private JButton btnMenuBasvurular;
    private JButton btnMenuProfil;

    private UiBilesenleri.AvatarPanel menuAvatar;
    private JLabel menuAdLbl;
    private JLabel menuRolLbl;

    private JLabel ustBaslikEtiket;
    private JLabel ustAltBilgi;

    // Ilanlar sayfasi
    private JTextField aramaAlani;
    private JComboBox<String> sekilFiltreKutusu;
    private JCheckBox sadeceAcikCheck;
    private JLabel ilanSayacEtiketi;
    private JPanel ilanAlaniSarici;

    // Basvurularim sayfasi
    private JLabel kpiToplam;
    private JLabel kpiAktif;
    private JLabel kpiOlumlu;
    private JLabel kpiOlumsuz;
    private JPanel basvuruKartlariPanel;

    // Profil sayfasi
    private UiBilesenleri.AvatarPanel profilBannerAvatar;
    private JLabel profilBannerAd;
    private JLabel profilBannerAlt;
    private JLabel profilToplamLbl;
    private JLabel profilAktifLbl;
    private JLabel profilOlumluLbl;
    private JLabel profilDegerAd;
    private JLabel profilDegerMail;
    private JLabel profilDegerTel;
    private JLabel profilDegerTur;
    private JLabel profilDegerEk;

    public AdayPortali(AdayHesabi aktifHesap) {
        this.aktifHesap = aktifHesap;

        setTitle("TalentFlow | Aday Portalı");
        setSize(1260, 770);
        setMinimumSize(new Dimension(1040, 640));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        arayuzuOlustur();
        sayfayaGec(SAYFA_ILANLAR);
    }

    private boolean girisYapildiMi() {
        return aktifHesap != null;
    }

    private void arayuzuOlustur() {
        JPanel kok = new JPanel(new BorderLayout());
        kok.setBackground(UiBilesenleri.ARKA_PLAN);

        kok.add(solMenuOlustur(), BorderLayout.WEST);

        JPanel sag = new JPanel(new BorderLayout(0, 14));
        sag.setBackground(UiBilesenleri.ARKA_PLAN);
        sag.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        sag.add(ustBarOlustur(), BorderLayout.NORTH);

        sayfaDuzeni = new CardLayout();
        sayfalarPaneli = new JPanel(sayfaDuzeni);
        sayfalarPaneli.setOpaque(false);

        sayfalarPaneli.add(ilanlarSayfasiOlustur(), SAYFA_ILANLAR);
        sayfalarPaneli.add(basvurularSayfasiOlustur(), SAYFA_BASVURULAR);
        sayfalarPaneli.add(profilSayfasiOlustur(), SAYFA_PROFIL);

        sag.add(sayfalarPaneli, BorderLayout.CENTER);
        kok.add(sag, BorderLayout.CENTER);
        add(kok);
    }

    private void sayfayaGec(String sayfaKodu) {
        if (!girisYapildiMi() && (SAYFA_BASVURULAR.equals(sayfaKodu) || SAYFA_PROFIL.equals(sayfaKodu))) {
            misafirYonlendirDialog("Bu bölümü görüntülemek için giriş yapın veya yeni bir aday hesabı oluşturun.");
            return;
        }

        this.aktifSayfa = sayfaKodu;
        sayfaDuzeni.show(sayfalarPaneli, sayfaKodu);

        if (SAYFA_ILANLAR.equals(sayfaKodu)) {
            ustBaslikEtiket.setText("Açık Pozisyonlar");
            ilanKartlariniYenile();
        } else if (SAYFA_BASVURULAR.equals(sayfaKodu)) {
            ustBaslikEtiket.setText("Başvurularım");
            basvurularimiYenile();
        } else if (SAYFA_PROFIL.equals(sayfaKodu)) {
            ustBaslikEtiket.setText("Profil Bilgilerim");
            profilSayisiniGuncelle();
            profilBilgileriniYenile();
        }

        ustBilgiGuncelle();

        JButton[] butonlar = {btnMenuIlanlar, btnMenuBasvurular, btnMenuProfil};
        for (JButton b : butonlar) {
            if (b != null) {
                b.repaint();
            }
        }
    }

    private void ustBilgiGuncelle() {
        int acik = SistemVerileri.acikIlanSayisi();
        int toplamIlan = SistemVerileri.getIlanlar().size();
        if (girisYapildiMi()) {
            int basvuruSayi = SistemVerileri.adayinBasvurulari(aktifHesap).size();
            ustAltBilgi.setText("Açık İlan: " + acik + " / " + toplamIlan + "  •  Kayıtlı Başvurun: " + basvuruSayi);
        } else {
            ustAltBilgi.setText(acik + " açık pozisyon  •  " + toplamIlan + " ilan");
        }
        ustAltBilgi.setForeground(UiBilesenleri.YAZI_SOLUK);

        setTitle("TalentFlow | Aday Portalı");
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

        JLabel altMarka = new JLabel("Kariyer & Aday Portalı");
        altMarka.setForeground(UiBilesenleri.TURKUAZ);
        altMarka.setFont(new Font("SansSerif", Font.BOLD, 11));
        altMarka.setAlignmentX(Component.LEFT_ALIGNMENT);

        menu.add(logo);
        menu.add(Box.createRigidArea(new Dimension(0, 3)));
        menu.add(altMarka);
        menu.add(Box.createRigidArea(new Dimension(0, 28)));

        menu.add(bolumBasligi("MENÜ"));
        menu.add(Box.createRigidArea(new Dimension(0, 6)));

        btnMenuIlanlar = menuButonu("Açık İlanlar", SAYFA_ILANLAR);
        btnMenuIlanlar.addActionListener(e -> sayfayaGec(SAYFA_ILANLAR));

        btnMenuBasvurular = menuButonu("Başvurularım", SAYFA_BASVURULAR);
        btnMenuBasvurular.addActionListener(e -> sayfayaGec(SAYFA_BASVURULAR));

        btnMenuProfil = menuButonu("Profilim", SAYFA_PROFIL);
        btnMenuProfil.addActionListener(e -> sayfayaGec(SAYFA_PROFIL));

        menu.add(btnMenuIlanlar);
        if (girisYapildiMi()) {
            menu.add(Box.createRigidArea(new Dimension(0, 4)));
            menu.add(btnMenuBasvurular);
            menu.add(Box.createRigidArea(new Dimension(0, 4)));
            menu.add(btnMenuProfil);
        }

        menu.add(Box.createVerticalGlue());

        if (girisYapildiMi()) {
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

            menuAvatar = new UiBilesenleri.AvatarPanel(34);
            menuAvatar.setBilgi(aktifHesap.getAdSoyad(), UiBilesenleri.avatarRengi(aktifHesap.getAdSoyad()));

            JPanel metin = new JPanel(new GridLayout(2, 1, 0, 1));
            metin.setOpaque(false);
            menuAdLbl = new JLabel(aktifHesap.getAdSoyad());
            menuAdLbl.setForeground(Color.WHITE);
            menuAdLbl.setFont(new Font("SansSerif", Font.BOLD, 12));
            menuRolLbl = new JLabel(aktifHesap.getAdayTuru());
            menuRolLbl.setForeground(UiBilesenleri.TURKUAZ);
            menuRolLbl.setFont(new Font("SansSerif", Font.PLAIN, 10));
            metin.add(menuAdLbl);
            metin.add(menuRolLbl);

            kullaniciKarti.add(menuAvatar, BorderLayout.WEST);
            kullaniciKarti.add(metin, BorderLayout.CENTER);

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
        } else {
            JButton btnGirisDon = UiBilesenleri.yuvarlakButon("Giriş Ekranına Dön",
                    UiBilesenleri.LACIVERT_HOVER, UiBilesenleri.LACIVERT_AKTIF, Color.WHITE, 36);
            btnGirisDon.setAlignmentX(Component.LEFT_ALIGNMENT);
            btnGirisDon.addActionListener(e -> {
                new GirisEkrani().setVisible(true);
                dispose();
            });

            menu.add(btnGirisDon);
        }

        return menu;
    }

    private JPanel ustBarOlustur() {
        JPanel bar = UiBilesenleri.yuvarlakKart(UiBilesenleri.KART_BEYAZ, UiBilesenleri.KART_KENAR, 12);
        bar.setLayout(new BorderLayout());
        bar.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JPanel sol = new JPanel(new GridLayout(2, 1, 0, 2));
        sol.setOpaque(false);

        ustBaslikEtiket = new JLabel("Açık Pozisyonlar");
        ustBaslikEtiket.setFont(new Font("SansSerif", Font.BOLD, 20));
        ustBaslikEtiket.setForeground(UiBilesenleri.YAZI_KOYU);

        ustAltBilgi = new JLabel("");
        ustAltBilgi.setFont(new Font("SansSerif", Font.PLAIN, 12));

        sol.add(ustBaslikEtiket);
        sol.add(ustAltBilgi);

        JPanel sag = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        sag.setOpaque(false);
        sag.add(girisYapildiMi()
                ? new UiBilesenleri.RozetLabel("ADAY HESABI", UiBilesenleri.TURKUAZ_ACIK, UiBilesenleri.PETROL_HOVER)
                : new UiBilesenleri.RozetLabel("MİSAFİR GÖRÜNÜM", UiBilesenleri.PASIF_ZEMIN, UiBilesenleri.YAZI_SOLUK));

        bar.add(sol, BorderLayout.WEST);
        bar.add(sag, BorderLayout.EAST);
        return bar;
    }

    // ==================== 1. SAYFA: ACIK ILANLAR ====================
    private JPanel ilanlarSayfasiOlustur() {
        JPanel sayfa = new JPanel(new BorderLayout(0, 14));
        sayfa.setOpaque(false);

        JPanel filtreKutu = UiBilesenleri.yuvarlakKart(UiBilesenleri.KART_BEYAZ, UiBilesenleri.KART_KENAR, 12);
        filtreKutu.setLayout(new BorderLayout(10, 0));
        filtreKutu.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        JPanel sol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        sol.setOpaque(false);

        JLabel araLbl = new JLabel("Ara:");
        araLbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        araLbl.setForeground(UiBilesenleri.YAZI_SOLUK);

        aramaAlani = UiBilesenleri.modernTextField(15);
        aramaAlani.setPreferredSize(new Dimension(175, 32));

        sekilFiltreKutusu = new JComboBox<>(new String[]{"Tümü", "Hibrit", "Ofisten", "Uzaktan"});
        UiBilesenleri.stilComboBox(sekilFiltreKutusu);
        sekilFiltreKutusu.setPreferredSize(new Dimension(108, 32));

        sadeceAcikCheck = new JCheckBox("Sadece açık ilanlar");
        sadeceAcikCheck.setOpaque(false);
        sadeceAcikCheck.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sadeceAcikCheck.setForeground(UiBilesenleri.YAZI_KOYU);
        sadeceAcikCheck.setFocusPainted(false);

        JButton btnSifirla = UiBilesenleri.yuvarlakButon("Sıfırla",
                UiBilesenleri.ARKA_PLAN, UiBilesenleri.KART_KENAR, UiBilesenleri.YAZI_KOYU, 32);
        btnSifirla.setPreferredSize(new Dimension(72, 32));

        sol.add(araLbl);
        sol.add(aramaAlani);
        sol.add(sekilFiltreKutusu);
        sol.add(sadeceAcikCheck);
        sol.add(btnSifirla);

        ilanSayacEtiketi = new JLabel("");
        ilanSayacEtiketi.setFont(new Font("SansSerif", Font.BOLD, 12));
        ilanSayacEtiketi.setForeground(UiBilesenleri.YAZI_SOLUK);

        filtreKutu.add(sol, BorderLayout.WEST);
        filtreKutu.add(ilanSayacEtiketi, BorderLayout.EAST);

        aramaAlani.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { ilanKartlariniYenile(); }
            @Override public void removeUpdate(DocumentEvent e) { ilanKartlariniYenile(); }
            @Override public void changedUpdate(DocumentEvent e) { ilanKartlariniYenile(); }
        });
        sekilFiltreKutusu.addActionListener(e -> ilanKartlariniYenile());
        sadeceAcikCheck.addActionListener(e -> ilanKartlariniYenile());
        btnSifirla.addActionListener(e -> {
            aramaAlani.setText("");
            sekilFiltreKutusu.setSelectedIndex(0);
            sadeceAcikCheck.setSelected(false);
            ilanKartlariniYenile();
        });

        ilanAlaniSarici = new JPanel(new BorderLayout());
        ilanAlaniSarici.setOpaque(false);

        JScrollPane scroll = new JScrollPane(ilanAlaniSarici);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        UiBilesenleri.kaydirmaStili(scroll, UiBilesenleri.ARKA_PLAN);

        sayfa.add(filtreKutu, BorderLayout.NORTH);
        sayfa.add(scroll, BorderLayout.CENTER);
        return sayfa;
    }

    private void ilanKartlariniYenile() {
        if (ilanAlaniSarici == null) {
            return;
        }
        ilanAlaniSarici.removeAll();

        String aranan = (aramaAlani != null) ? aramaAlani.getText().trim().toLowerCase(UiBilesenleri.TR) : "";
        String sekil = (sekilFiltreKutusu != null) ? (String) sekilFiltreKutusu.getSelectedItem() : "Tümü";
        boolean sadeceAcik = (sadeceAcikCheck != null) && sadeceAcikCheck.isSelected();

        List<IsIlani> eslesen = new ArrayList<>();
        List<IsIlani> tumIlanlar = SistemVerileri.getIlanlar();

        for (IsIlani ilan : tumIlanlar) {
            if (sadeceAcik && !ilan.isIlanAktifMi()) {
                continue;
            }
            if (!"Tümü".equals(sekil) && !ilan.getCalismaSekli().equalsIgnoreCase(sekil)) {
                continue;
            }
            if (!aranan.isEmpty()) {
                String metin = (ilan.getPozisyonAdi() + " " + ilan.getSirketAdi() + " " + ilan.getDepartman() + " " + ilan.getAciklama())
                        .toLowerCase(UiBilesenleri.TR);
                if (!metin.contains(aranan)) {
                    continue;
                }
            }
            eslesen.add(ilan);
        }

        if (ilanSayacEtiketi != null) {
            ilanSayacEtiketi.setText("Gösterilen: " + eslesen.size() + " / " + tumIlanlar.size());
        }

        if (eslesen.isEmpty()) {
            JPanel bos = UiBilesenleri.yuvarlakKart(UiBilesenleri.KART_BEYAZ, UiBilesenleri.KART_KENAR, 14);
            bos.setLayout(new GridBagLayout());
            bos.setBorder(BorderFactory.createEmptyBorder(44, 24, 44, 24));
            JLabel lbl = new JLabel("Filtreye uygun ilan bulunamadı.");
            lbl.setFont(new Font("SansSerif", Font.BOLD, 14));
            lbl.setForeground(UiBilesenleri.YAZI_SOLUK);
            bos.add(lbl);
            ilanAlaniSarici.add(bos, BorderLayout.NORTH);
        } else {
            JPanel grid = new JPanel(new GridLayout(0, 2, 16, 16));
            grid.setOpaque(false);
            for (IsIlani ilan : eslesen) {
                grid.add(ilanKartiOlustur(ilan));
            }
            ilanAlaniSarici.add(grid, BorderLayout.NORTH);
        }

        ilanAlaniSarici.revalidate();
        ilanAlaniSarici.repaint();
    }

    private JPanel ilanKartiOlustur(IsIlani ilan) {
        boolean acik = ilan.isIlanAktifMi();
        Aday mevcutBasvuru = girisYapildiMi() ? SistemVerileri.basvuruyuBul(aktifHesap, ilan) : null;
        boolean basvuruldu = (mevcutBasvuru != null);
        int kriterSayi = ilan.getKriterler().size();

        JPanel kart = UiBilesenleri.yuvarlakKart(UiBilesenleri.KART_BEYAZ, UiBilesenleri.KART_KENAR, 14);
        kart.setLayout(new BorderLayout(0, 10));
        kart.setBorder(BorderFactory.createEmptyBorder(18, 20, 16, 20));

        // ÜST: Rozetler + Pozisyon + Departman / Tarih
        JPanel ust = new JPanel();
        ust.setOpaque(false);
        ust.setLayout(new BoxLayout(ust, BoxLayout.Y_AXIS));

        JPanel rozetler = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        rozetler.setOpaque(false);
        rozetler.setAlignmentX(Component.LEFT_ALIGNMENT);
        rozetler.add(new UiBilesenleri.RozetLabel(
                acik ? "AÇIK" : "KAPALI",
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
        if (basvuruldu) {
            rozetler.add(new UiBilesenleri.RozetLabel(
                    "BAŞVURULDU",
                    UiBilesenleri.TURKUAZ_ACIK,
                    UiBilesenleri.PETROL_HOVER));
        }
        rozetler.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));

        JLabel baslik = new JLabel(ilan.getPozisyonAdi());
        baslik.setFont(new Font("SansSerif", Font.BOLD, 17));
        baslik.setForeground(UiBilesenleri.YAZI_KOYU);
        baslik.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sirket = new JLabel(ilan.getSirketAdi());
        sirket.setFont(new Font("SansSerif", Font.BOLD, 12));
        sirket.setForeground(UiBilesenleri.PETROL);
        sirket.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel meta = new JLabel(ilan.getDepartman() + "  •  " + UiBilesenleri.tarihFormat(ilan.getAcilisTarihi())
                + " (" + UiBilesenleri.gunOnceMetni(ilan.getAcilisTarihi()) + ")");
        meta.setFont(new Font("SansSerif", Font.PLAIN, 11));
        meta.setForeground(UiBilesenleri.YAZI_SOLUK);
        meta.setAlignmentX(Component.LEFT_ALIGNMENT);

        ust.add(rozetler);
        ust.add(Box.createRigidArea(new Dimension(0, 10)));
        ust.add(baslik);
        ust.add(Box.createRigidArea(new Dimension(0, 4)));
        ust.add(sirket);
        ust.add(Box.createRigidArea(new Dimension(0, 3)));
        ust.add(meta);

        // ORTA: Yalnızca kısa açıklama (nitelikler detay penceresinde gösterilir)
        String ozet = ilan.getAciklama();
        if (ozet == null) ozet = "";
        if (ozet.length() > 165) ozet = ozet.substring(0, 162).trim() + "...";
        JTextArea aciklamaAlani = sariliMetinAlani(ozet, 12, new Color(71, 85, 105), Font.PLAIN);
        aciklamaAlani.setRows(3);

        // ALT: İnce ayırıcı + Sade aksiyon butonu
        JPanel alt = new JPanel(new BorderLayout(0, 10));
        alt.setOpaque(false);

        JPanel ayirici = new JPanel();
        ayirici.setBackground(UiBilesenleri.KART_KENAR);
        ayirici.setPreferredSize(new Dimension(0, 1));

        JPanel altBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        altBtns.setOpaque(false);

        JButton btnDetay = UiBilesenleri.outlineButon("İlanı İncele",
                UiBilesenleri.PETROL, UiBilesenleri.PETROL, UiBilesenleri.TURKUAZ_ACIK, 36);
        btnDetay.setPreferredSize(new Dimension(140, 36));
        btnDetay.addActionListener(e -> ilanDetayVeBasvuruDialogAc(ilan));
        altBtns.add(btnDetay);

        alt.add(ayirici, BorderLayout.NORTH);
        alt.add(altBtns, BorderLayout.CENTER);

        kart.add(ust, BorderLayout.NORTH);
        kart.add(aciklamaAlani, BorderLayout.CENTER);
        kart.add(alt, BorderLayout.SOUTH);

        return kart;
    }

    private void ilanDetayVeBasvuruDialogAc(IsIlani ilan) {
        ilanDetayVeBasvuruDialogAc(ilan, false);
    }

    private void basvuruAkisiBaslat(IsIlani ilan) {
        if (!ilan.isIlanAktifMi()) {
            UiBilesenleri.showMessageDialog(this, "Bu ilan başvuruya kapalı.");
            return;
        }
        if (girisYapildiMi()) {
            ilanDetayVeBasvuruDialogAc(ilan, true);
            return;
        }

        AdayHesabi hesap = GirisEkrani.adayGirisDialogGoster(this);
        if (hesap == null) {
            ilanDetayVeBasvuruDialogAc(ilan);
            return;
        }

        AdayPortali portal = new AdayPortali(hesap);
        portal.setVisible(true);
        dispose();
        // Oturum acildiginda aday ayni ilana geri doner.
        javax.swing.SwingUtilities.invokeLater(
                () -> portal.ilanDetayVeBasvuruDialogAc(ilan, true));
    }

    private void ilanDetayVeBasvuruDialogAc(IsIlani ilan, boolean basvuruIstendi) {
        boolean acik = ilan.isIlanAktifMi();
        Aday mevcutBasvuru = girisYapildiMi() ? SistemVerileri.basvuruyuBul(aktifHesap, ilan) : null;
        boolean basvuruldu = (mevcutBasvuru != null);
        boolean basvuruModu = basvuruIstendi && girisYapildiMi() && acik && !basvuruldu;

        JDialog dialog = new JDialog(this,
                (basvuruModu ? "Başvuru  |  " : "İlan Detayı  |  ") + ilan.getPozisyonAdi(), true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setSize(590, basvuruModu ? 620 : 550);
        dialog.setMinimumSize(new Dimension(540, 480));
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(true);

        JPanel dis = new JPanel(new BorderLayout(0, 12));
        dis.setBackground(Color.WHITE);
        dis.setBorder(BorderFactory.createEmptyBorder(22, 26, 20, 26));

        // ÜST: Rozetler + Başlık + Açıklama
        JPanel ust = new JPanel();
        ust.setOpaque(false);
        ust.setLayout(new BoxLayout(ust, BoxLayout.Y_AXIS));

        JPanel rozetSatir = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        rozetSatir.setOpaque(false);
        rozetSatir.setAlignmentX(Component.LEFT_ALIGNMENT);
        rozetSatir.add(new UiBilesenleri.RozetLabel(
                acik ? "AÇIK" : "KAPALI",
                acik ? UiBilesenleri.YESIL_ACIK : UiBilesenleri.KIRMIZI_ACIK,
                acik ? UiBilesenleri.YESIL : UiBilesenleri.KIRMIZI));
        rozetSatir.add(new UiBilesenleri.RozetLabel(
                ilan.getCalismaSekli(), UiBilesenleri.MAVI_ACIK, new Color(12, 74, 110)));
        if (basvuruldu) {
            rozetSatir.add(new UiBilesenleri.RozetLabel(
                    "BAŞVURULDU", UiBilesenleri.TURKUAZ_ACIK, UiBilesenleri.PETROL_HOVER));
        }

        JLabel baslik = new JLabel(ilan.getPozisyonAdi());
        baslik.setFont(new Font("SansSerif", Font.BOLD, 20));
        baslik.setForeground(UiBilesenleri.YAZI_KOYU);
        baslik.setAlignmentX(Component.LEFT_ALIGNMENT);

        String tarihMetin = ilan.getDepartman() + "  •  Yayın: " + UiBilesenleri.tarihFormat(ilan.getAcilisTarihi())
                + (!acik && ilan.getKapanisTarihi() != null
                        ? "  •  Kapanış: " + UiBilesenleri.tarihFormat(ilan.getKapanisTarihi()) : "");
        JLabel alt = new JLabel(tarihMetin);
        alt.setFont(new Font("SansSerif", Font.PLAIN, 12));
        alt.setForeground(UiBilesenleri.YAZI_SOLUK);
        alt.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sirket = new JLabel(ilan.getSirketAdi());
        sirket.setFont(new Font("SansSerif", Font.BOLD, 13));
        sirket.setForeground(UiBilesenleri.PETROL);
        sirket.setAlignmentX(Component.LEFT_ALIGNMENT);

        ust.add(rozetSatir);
        ust.add(Box.createRigidArea(new Dimension(0, 8)));
        ust.add(baslik);
        ust.add(Box.createRigidArea(new Dimension(0, 5)));
        ust.add(sirket);
        ust.add(Box.createRigidArea(new Dimension(0, 4)));
        ust.add(alt);

        // ORTA: Aranan Nitelikler (+ başvuru modunda ön yazı)
        JPanel ic = new JPanel();
        ic.setBackground(Color.WHITE);
        ic.setLayout(new BoxLayout(ic, BoxLayout.Y_AXIS));

        List<String> kriterler = ilan.getKriterler();
        List<JCheckBox> checkList = new ArrayList<>();
        JTextArea onYaziAlani = new JTextArea(4, 20);

        if (!basvuruModu) {
            JLabel aciklamaBas = new JLabel("İş tanımı");
            aciklamaBas.setFont(new Font("SansSerif", Font.BOLD, 14));
            aciklamaBas.setForeground(UiBilesenleri.YAZI_KOYU);
            aciklamaBas.setAlignmentX(Component.LEFT_ALIGNMENT);
            ic.add(aciklamaBas);
            ic.add(Box.createRigidArea(new Dimension(0, 7)));

            JTextArea acikAlani = sariliMetinAlani(ilan.getAciklama(), 13,
                    new Color(71, 85, 105), Font.PLAIN);
            acikAlani.setAlignmentX(Component.LEFT_ALIGNMENT);
            acikAlani.setColumns(36);
            ic.add(acikAlani);
            ic.add(Box.createRigidArea(new Dimension(0, 20)));
        }

        if (basvuruModu) {
            JLabel kriterBas = new JLabel("Aranan nitelikler — sağladıklarını işaretle");
            kriterBas.setFont(new Font("SansSerif", Font.BOLD, 11));
            kriterBas.setForeground(UiBilesenleri.YAZI_SOLUK);
            kriterBas.setAlignmentX(Component.LEFT_ALIGNMENT);
            ic.add(kriterBas);
            ic.add(Box.createRigidArea(new Dimension(0, 6)));

            if (kriterler.isEmpty()) {
                JLabel bosLbl = new JLabel("Bu ilan için ek nitelik belirtilmemiştir.");
                bosLbl.setFont(new Font("SansSerif", Font.ITALIC, 12));
                bosLbl.setForeground(UiBilesenleri.YAZI_SOLUK);
                bosLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
                ic.add(bosLbl);
            } else {
                for (String kriter : kriterler) {
                    JCheckBox cb = new JCheckBox("<html><div style='width:380px;'>"
                            + UiBilesenleri.htmlTemizle(kriter) + "</div></html>");
                    cb.setOpaque(false);
                    cb.setFont(new Font("SansSerif", Font.PLAIN, 12));
                    cb.setForeground(UiBilesenleri.YAZI_KOYU);
                    cb.setFocusPainted(false);
                    cb.setAlignmentX(Component.LEFT_ALIGNMENT);
                    checkList.add(cb);
                    ic.add(cb);
                    ic.add(Box.createRigidArea(new Dimension(0, 6)));
                }
            }

            ic.add(Box.createRigidArea(new Dimension(0, 10)));
            JLabel onYaziBas = new JLabel("Kısa Ön Yazı (isteğe bağlı)");
            onYaziBas.setFont(new Font("SansSerif", Font.BOLD, 12));
            onYaziBas.setForeground(UiBilesenleri.YAZI_KOYU);
            onYaziBas.setAlignmentX(Component.LEFT_ALIGNMENT);
            ic.add(onYaziBas);
            ic.add(Box.createRigidArea(new Dimension(0, 4)));

            onYaziAlani.setLineWrap(true);
            onYaziAlani.setWrapStyleWord(true);
            onYaziAlani.setFont(new Font("SansSerif", Font.PLAIN, 13));
            onYaziAlani.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

            JScrollPane yaziScroll = new JScrollPane(onYaziAlani);
            yaziScroll.setBorder(BorderFactory.createLineBorder(UiBilesenleri.KART_KENAR, 1, true));
            yaziScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
            yaziScroll.setPreferredSize(new Dimension(440, 102));
            yaziScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 102));
            ic.add(yaziScroll);
        } else {
            JPanel kriterKutu = UiBilesenleri.yuvarlakKart(
                    UiBilesenleri.PASIF_ZEMIN, UiBilesenleri.KART_KENAR, 10);
            kriterKutu.setLayout(new BorderLayout(0, 6));
            kriterKutu.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
            kriterKutu.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel kriterBas = new JLabel("ARANAN NİTELİKLER");
            kriterBas.setFont(new Font("SansSerif", Font.BOLD, 11));
            kriterBas.setForeground(UiBilesenleri.YAZI_SOLUK);

            StringBuilder sb = new StringBuilder();
            if (kriterler.isEmpty()) {
                sb.append("Bu ilan için ek nitelik belirtilmemiştir.");
            } else {
                for (int i = 0; i < kriterler.size(); i++) {
                    sb.append("• ").append(kriterler.get(i));
                    if (i < kriterler.size() - 1) {
                        sb.append("\n");
                    }
                }
            }
            JTextArea listeAlani = sariliMetinAlani(sb.toString(), 12, UiBilesenleri.YAZI_KOYU, Font.PLAIN);

            kriterKutu.add(kriterBas, BorderLayout.NORTH);
            kriterKutu.add(listeAlani, BorderLayout.CENTER);
            ic.add(kriterKutu);
            ic.add(Box.createRigidArea(new Dimension(0, 12)));

            JPanel bilgi = null;
            if (basvuruldu) {
                bilgi = bilgiSeridi(
                        "BAŞVURUN ALINDI",
                        "Bu ilana #" + mevcutBasvuru.getAdayNo() + " numarası ile "
                                + UiBilesenleri.tarihFormat(mevcutBasvuru.getBasvuruTarihi())
                                + " tarihinde başvurdun. Başvuru durumunu ve değerlendirme sonucunu "
                                + "Profilim / Başvurularım ekranından takip edebilirsin.",
                        UiBilesenleri.TURKUAZ_ACIK, UiBilesenleri.PETROL_HOVER);
            } else if (!acik) {
                bilgi = bilgiSeridi(
                        "BAŞVURUYA KAPALI",
                        "Bu ilan şu anda yeni başvurulara kapalıdır.",
                        UiBilesenleri.KIRMIZI_ACIK, UiBilesenleri.KIRMIZI);
            }
            if (bilgi != null) {
                bilgi.setAlignmentX(Component.LEFT_ALIGNMENT);
                ic.add(bilgi);
            }
        }

        JPanel ortaSarici = new JPanel(new BorderLayout());
        ortaSarici.setBackground(Color.WHITE);
        ortaSarici.add(ic, BorderLayout.NORTH);

        JScrollPane ortaScroll = new JScrollPane(ortaSarici);
        ortaScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        UiBilesenleri.kaydirmaStili(ortaScroll, Color.WHITE);

        // ALT BUTONLAR
        JPanel altBtns;
        if (basvuruModu) {
            altBtns = new JPanel(new GridLayout(1, 2, 10, 0));
            altBtns.setOpaque(false);

            JButton btnIptal = UiBilesenleri.yuvarlakButon("Vazgeç",
                    UiBilesenleri.PASIF_ZEMIN, UiBilesenleri.KART_KENAR, UiBilesenleri.YAZI_KOYU, 38);
            JButton btnGonder = UiBilesenleri.yuvarlakButon("Başvuruyu Gönder",
                    UiBilesenleri.PETROL, UiBilesenleri.PETROL_HOVER, Color.WHITE, 38);

            btnIptal.addActionListener(e -> dialog.dispose());
            btnGonder.addActionListener(e -> {
                if (!ilan.isIlanAktifMi()) {
                    UiBilesenleri.showMessageDialog(dialog, "Bu ilan artık başvuruya kapalı.", "Uyarı", JOptionPane.WARNING_MESSAGE);
                    dialog.dispose();
                    ilanKartlariniYenile();
                    return;
                }
                if (SistemVerileri.basvuruyuBul(aktifHesap, ilan) != null) {
                    UiBilesenleri.showMessageDialog(dialog, "Bu ilana zaten aktif bir başvurun bulunuyor.", "Bilgi", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    return;
                }

                int saglanan = 0;
                int toplamKriter = kriterler.size();
                StringBuilder detay = new StringBuilder();
                for (int i = 0; i < toplamKriter; i++) {
                    boolean secili = checkList.get(i).isSelected();
                    if (secili) {
                        saglanan++;
                    }
                    detay.append(secili ? "✓ " : "✗ ").append(kriterler.get(i));
                    if (i < toplamKriter - 1) {
                        detay.append("\n");
                    }
                }
                String ozet = (toplamKriter == 0) ? "" : (saglanan + " / " + toplamKriter + " kriter");

                int yeniNo = SistemVerileri.yeniAdayNoAl();
                Aday yeniAday;
                if ("Stajyer".equals(aktifHesap.getAdayTuru())) {
                    yeniAday = new StajyerAdayi(
                            yeniNo,
                            aktifHesap.getAdSoyad(),
                            aktifHesap.getTelefon(),
                            aktifHesap.getEPosta(),
                            ilan.getPozisyonAdi(),
                            ilan.getGecmeNotu(),
                            aktifHesap.getEkBilgi(),
                            LocalDate.now(),
                            "Aday Portalı",
                            aktifHesap.getEPosta());
                } else {
                    int yil = 1;
                    try {
                        String sadeceSayi = aktifHesap.getEkBilgi() == null
                                ? "" : aktifHesap.getEkBilgi().replaceAll("[^0-9]", "");
                        if (!sadeceSayi.isEmpty()) {
                            yil = Integer.parseInt(sadeceSayi);
                        }
                    } catch (NumberFormatException ignored) {
                    }
                    yeniAday = new DeneyimliAday(
                            yeniNo,
                            aktifHesap.getAdSoyad(),
                            aktifHesap.getTelefon(),
                            aktifHesap.getEPosta(),
                            ilan.getPozisyonAdi(),
                            ilan.getGecmeNotu(),
                            yil,
                            LocalDate.now(),
                            "Aday Portalı",
                            aktifHesap.getEPosta());
                }

                yeniAday.setOnYazi(onYaziAlani.getText().trim());
                if (!ozet.isEmpty()) {
                    yeniAday.setKriterBilgisi(ozet, detay.toString());
                }

                if (!SistemVerileri.basvuruEkle(aktifHesap, ilan, yeniAday)) {
                    UiBilesenleri.showMessageDialog(dialog, "Başvuru oluşturulamadı. İlanı veya mevcut başvurularınızı kontrol edin.", "Bilgi", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                dialog.dispose();

                UiBilesenleri.showMessageDialog(this,
                        ilan.getPozisyonAdi() + " pozisyonuna başvurun alındı.\nBaşvuru No: #" + yeniNo,
                        "Başvuru Alındı", JOptionPane.INFORMATION_MESSAGE);
                ilanKartlariniYenile();
                basvurularimiYenile();
                profilSayisiniGuncelle();
                ustBilgiGuncelle();
            });

            altBtns.add(btnIptal);
            altBtns.add(btnGonder);
        } else if (acik && !basvuruldu) {
            altBtns = new JPanel(new GridLayout(1, 2, 10, 0));
            altBtns.setOpaque(false);

            JButton btnKapat = UiBilesenleri.outlineButon("Kapat",
                    UiBilesenleri.KART_KENAR, UiBilesenleri.YAZI_KOYU,
                    UiBilesenleri.PASIF_ZEMIN, 42);
            JButton btnBasvur = UiBilesenleri.yuvarlakButon("Başvur",
                    UiBilesenleri.PETROL, UiBilesenleri.PETROL_HOVER, Color.WHITE, 42);

            btnKapat.addActionListener(e -> dialog.dispose());
            btnBasvur.addActionListener(e -> {
                dialog.dispose();
                javax.swing.SwingUtilities.invokeLater(() -> basvuruAkisiBaslat(ilan));
            });

            altBtns.add(btnKapat);
            altBtns.add(btnBasvur);
        } else {
            altBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
            altBtns.setOpaque(false);
            JButton btnKapat = UiBilesenleri.yuvarlakButon("Kapat",
                    UiBilesenleri.PASIF_ZEMIN, UiBilesenleri.KART_KENAR, UiBilesenleri.YAZI_KOYU, 38);
            btnKapat.setPreferredSize(new Dimension(112, 38));
            btnKapat.addActionListener(e -> dialog.dispose());
            altBtns.add(btnKapat);
        }

        dis.add(ust, BorderLayout.NORTH);
        dis.add(ortaScroll, BorderLayout.CENTER);
        dis.add(altBtns, BorderLayout.SOUTH);

        dialog.setContentPane(dis);
        dialog.setVisible(true);
    }

    // ==================== 2. SAYFA: BASVURULARIM ====================
    private JPanel basvurularSayfasiOlustur() {
        JPanel sayfa = new JPanel(new BorderLayout(0, 14));
        sayfa.setOpaque(false);

        JPanel kpiSatir = new JPanel(new GridLayout(1, 4, 12, 0));
        kpiSatir.setOpaque(false);

        kpiToplam = new JLabel("0");
        kpiAktif = new JLabel("0");
        kpiOlumlu = new JLabel("0");
        kpiOlumsuz = new JLabel("0");

        kpiSatir.add(kpiKarti("TOPLAM BAŞVURU", kpiToplam, UiBilesenleri.LACIVERT));
        kpiSatir.add(kpiKarti("DEVAM EDEN", kpiAktif, UiBilesenleri.AMBER));
        kpiSatir.add(kpiKarti("OLUMLU", kpiOlumlu, UiBilesenleri.YESIL));
        kpiSatir.add(kpiKarti("OLUMSUZ", kpiOlumsuz, UiBilesenleri.KIRMIZI));

        basvuruKartlariPanel = new JPanel(new GridBagLayout());
        basvuruKartlariPanel.setOpaque(false);

        JScrollPane scroll = new JScrollPane(basvuruKartlariPanel);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        UiBilesenleri.kaydirmaStili(scroll, UiBilesenleri.ARKA_PLAN);

        sayfa.add(kpiSatir, BorderLayout.NORTH);
        sayfa.add(scroll, BorderLayout.CENTER);
        return sayfa;
    }

    private void basvurularimiYenile() {
        if (basvuruKartlariPanel == null) {
            return;
        }
        basvuruKartlariPanel.removeAll();

        List<Aday> basvurular = SistemVerileri.adayinBasvurulari(aktifHesap);
        int aktif = 0, olumlu = 0, olumsuz = 0;

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTH;
        gbc.insets = new Insets(0, 0, 12, 0);

        int satir = 0;
        for (Aday a : basvurular) {
            String s = a.adayGorunurSonuc();
            if ("Olumlu".equals(s)) {
                olumlu++;
            } else if ("Olumsuz".equals(s)) {
                olumsuz++;
            } else {
                aktif++;
            }
            gbc.gridy = satir++;
            basvuruKartlariPanel.add(basvuruKartiOlustur(a), gbc);
        }

        kpiToplam.setText(String.valueOf(basvurular.size()));
        kpiAktif.setText(String.valueOf(aktif));
        kpiOlumlu.setText(String.valueOf(olumlu));
        kpiOlumsuz.setText(String.valueOf(olumsuz));

        if (basvurular.isEmpty()) {
            JPanel bos = UiBilesenleri.yuvarlakKart(UiBilesenleri.KART_BEYAZ, UiBilesenleri.KART_KENAR, 14);
            bos.setLayout(new BorderLayout(0, 14));
            bos.setBorder(BorderFactory.createEmptyBorder(34, 26, 34, 26));

            JPanel metinler = new JPanel(new GridLayout(2, 1, 0, 4));
            metinler.setOpaque(false);

            JLabel m1 = new JLabel("Henüz aktif bir başvurun bulunmuyor.");
            m1.setFont(new Font("SansSerif", Font.BOLD, 15));
            m1.setForeground(UiBilesenleri.YAZI_KOYU);

            JLabel m2 = new JLabel("Açık ilanları inceleyerek birkaç tıklamayla başvurunu oluşturabilirsin.");
            m2.setFont(new Font("SansSerif", Font.PLAIN, 12));
            m2.setForeground(UiBilesenleri.YAZI_SOLUK);

            metinler.add(m1);
            metinler.add(m2);

            JPanel btnSatir = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            btnSatir.setOpaque(false);
            JButton btnGit = UiBilesenleri.yuvarlakButon("Açık İlanları Gör",
                    UiBilesenleri.PETROL, UiBilesenleri.PETROL_HOVER, Color.WHITE, 36);
            btnGit.setPreferredSize(new Dimension(156, 36));
            btnGit.addActionListener(e -> sayfayaGec(SAYFA_ILANLAR));
            btnSatir.add(btnGit);

            bos.add(metinler, BorderLayout.CENTER);
            bos.add(btnSatir, BorderLayout.SOUTH);

            gbc.gridy = satir++;
            basvuruKartlariPanel.add(bos, gbc);
        }

        GridBagConstraints bosluk = new GridBagConstraints();
        bosluk.gridx = 0;
        bosluk.gridy = satir;
        bosluk.weightx = 1.0;
        bosluk.weighty = 1.0;
        bosluk.fill = GridBagConstraints.BOTH;
        JPanel dolgu = new JPanel();
        dolgu.setOpaque(false);
        basvuruKartlariPanel.add(dolgu, bosluk);

        basvuruKartlariPanel.revalidate();
        basvuruKartlariPanel.repaint();
    }

    private JPanel basvuruKartiOlustur(Aday a) {
        JPanel kart = UiBilesenleri.yuvarlakKart(UiBilesenleri.KART_BEYAZ, UiBilesenleri.KART_KENAR, 14);
        kart.setLayout(new BorderLayout(0, 12));
        kart.setBorder(BorderFactory.createEmptyBorder(18, 22, 16, 22));

        JPanel ust = new JPanel(new BorderLayout(12, 0));
        ust.setOpaque(false);

        JPanel sol = new JPanel(new GridLayout(2, 1, 0, 3));
        sol.setOpaque(false);

        JLabel poz = new JLabel(a.getPozisyon() + "  •  #" + a.getAdayNo());
        poz.setFont(new Font("SansSerif", Font.BOLD, 16));
        poz.setForeground(UiBilesenleri.YAZI_KOYU);

        String metaMetin = SistemVerileri.basvuruSirketi(a) + "  •  Başvuru Tarihi: "
                + UiBilesenleri.tarihFormat(a.getBasvuruTarihi())
                + "  •  Aşama: " + a.getAsama();
        if (!a.getKriterOzeti().isEmpty()) {
            metaMetin += "  •  " + a.getKriterOzeti();
        }
        JLabel meta = new JLabel(metaMetin);
        meta.setFont(new Font("SansSerif", Font.PLAIN, 12));
        meta.setForeground(UiBilesenleri.YAZI_SOLUK);

        sol.add(poz);
        sol.add(meta);

        UiBilesenleri.RozetLabel rozet = new UiBilesenleri.RozetLabel(
                "Değerlendirmede", UiBilesenleri.MAVI_ACIK, new Color(12, 74, 110));
        if (a.isOnElemedeElendi()) {
            rozet.guncelle("Ön Eleme • Olumsuz", UiBilesenleri.KIRMIZI_ACIK, UiBilesenleri.KIRMIZI);
        } else {
            UiBilesenleri.rozetStiliAyarla(rozet, a.adayGorunurSonuc());
        }

        JPanel sag = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
        sag.setOpaque(false);
        sag.add(rozet);

        ust.add(sol, BorderLayout.WEST);
        ust.add(sag, BorderLayout.EAST);

        JPanel orta = new JPanel(new GridBagLayout());
        orta.setOpaque(false);
        GridBagConstraints mg = new GridBagConstraints();
        mg.gridx = 0;
        mg.weightx = 1.0;
        mg.fill = GridBagConstraints.HORIZONTAL;
        int mSatir = 0;

        UiBilesenleri.BuyukAsamaPanel bar = new UiBilesenleri.BuyukAsamaPanel();
        bar.setAsama(a.getAsamaIndeksi());
        mg.gridy = mSatir++;
        mg.insets = new Insets(0, 0, 8, 0);
        orta.add(bar, mg);

        if (a.isOnElemedeElendi()) {
            String not = a.getIkNotu().isEmpty()
                    ? "Başvurunuz ön eleme aşamasında olumsuz sonuçlanmıştır."
                    : "Ön eleme notu: " + a.getIkNotu();
            mg.gridy = mSatir++;
            orta.add(bilgiSeridi("ÖN ELEME SONUCU", not, UiBilesenleri.KIRMIZI_ACIK, UiBilesenleri.KIRMIZI), mg);
        } else if (a.getAsamaIndeksi() == 3) {
            boolean olumlu = "Olumlu".equals(a.adayGorunurSonuc());
            String mesaj = "Karar: " + a.kararEtiketi()
                    + (a.getIkNotu().isEmpty() ? "" : "  —  " + a.getIkNotu());
            mg.gridy = mSatir++;
            orta.add(bilgiSeridi(
                    "DEĞERLENDİRME SONUCU",
                    mesaj,
                    olumlu ? UiBilesenleri.YESIL_ACIK : UiBilesenleri.KIRMIZI_ACIK,
                    olumlu ? UiBilesenleri.YESIL : UiBilesenleri.KIRMIZI), mg);
        }

        if (!a.getOnYazi().isEmpty()) {
            mg.gridy = mSatir++;
            mg.insets = new Insets(0, 0, 0, 0);
            orta.add(bilgiSeridi("ÖN YAZIN", a.getOnYazi(), UiBilesenleri.PASIF_ZEMIN, UiBilesenleri.YAZI_SOLUK), mg);
        }

        JPanel alt = new JPanel(new BorderLayout(0, 10));
        alt.setOpaque(false);

        JPanel ayirici = new JPanel();
        ayirici.setBackground(UiBilesenleri.KART_KENAR);
        ayirici.setPreferredSize(new Dimension(0, 1));

        JPanel altSatir = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        altSatir.setOpaque(false);

        if (a.getAsamaIndeksi() < 3) {
            JButton btnGeriCek = UiBilesenleri.outlineButon("Başvuruyu Geri Çek",
                    UiBilesenleri.KIRMIZI, UiBilesenleri.KIRMIZI, UiBilesenleri.KIRMIZI_ACIK, 34);
            btnGeriCek.setPreferredSize(new Dimension(162, 34));
            btnGeriCek.addActionListener(e -> basvuruGeriCek(a));
            altSatir.add(btnGeriCek);
        } else {
            JLabel bitti = new JLabel("Bu başvuru sonuçlandığı için geri çekilemez.");
            bitti.setFont(new Font("SansSerif", Font.ITALIC, 11));
            bitti.setForeground(UiBilesenleri.YAZI_SOLUK);
            altSatir.add(bitti);
        }

        alt.add(ayirici, BorderLayout.NORTH);
        alt.add(altSatir, BorderLayout.CENTER);

        kart.add(ust, BorderLayout.NORTH);
        kart.add(orta, BorderLayout.CENTER);
        kart.add(alt, BorderLayout.SOUTH);

        return kart;
    }

    private JPanel bilgiSeridi(String baslik, String icerik, Color arkaPlan, Color baslikRenk) {
        JPanel kutu = UiBilesenleri.yuvarlakKart(arkaPlan, UiBilesenleri.KART_KENAR, 10);
        kutu.setLayout(new BorderLayout(0, 3));
        kutu.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        JLabel b = new JLabel(baslik);
        b.setFont(new Font("SansSerif", Font.BOLD, 10));
        b.setForeground(baslikRenk);

        JTextArea metin = sariliMetinAlani(icerik, 12, UiBilesenleri.YAZI_KOYU, Font.PLAIN);

        kutu.add(b, BorderLayout.NORTH);
        kutu.add(metin, BorderLayout.CENTER);
        return kutu;
    }

    private void basvuruGeriCek(Aday basvuru) {
        if (basvuru == null || basvuru.getAsamaIndeksi() >= 3) {
            return;
        }
        int onay = UiBilesenleri.showConfirmDialog(this,
                basvuru.getPozisyon() + " (#" + basvuru.getAdayNo() + ") başvurunu geri çekmek istediğine emin misin?\n"
                        + "Bu işlem başvurunu sistemden tamamen siler.",
                "Başvuruyu Geri Çek", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (onay != JOptionPane.YES_OPTION) {
            return;
        }

        if (!SistemVerileri.basvuruSil(aktifHesap, basvuru)) return;
        ilanKartlariniYenile();
        basvurularimiYenile();
        profilSayisiniGuncelle();
        ustBilgiGuncelle();

        UiBilesenleri.showMessageDialog(this,
                basvuru.getPozisyon() + " başvurun geri çekildi.",
                "İşlem Tamamlandı", JOptionPane.INFORMATION_MESSAGE);
    }

    // ==================== 3. SAYFA: PROFIL ====================
    private JPanel profilSayfasiOlustur() {
        JPanel sayfa = new JPanel(new BorderLayout(0, 14));
        sayfa.setOpaque(false);

        profilToplamLbl = new JLabel("0");
        profilAktifLbl = new JLabel("0");
        profilOlumluLbl = new JLabel("0");

        if (!girisYapildiMi()) {
            return sayfa;
        }

        JPanel banner = new JPanel(new BorderLayout(16, 0)) {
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
        banner.setOpaque(false);
        banner.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));

        profilBannerAvatar = new UiBilesenleri.AvatarPanel(58);
        JPanel kimlik = new JPanel(new GridLayout(2, 1, 0, 3));
        kimlik.setOpaque(false);

        profilBannerAd = new JLabel("");
        profilBannerAd.setFont(new Font("SansSerif", Font.BOLD, 23));
        profilBannerAd.setForeground(Color.WHITE);

        profilBannerAlt = new JLabel("");
        profilBannerAlt.setFont(new Font("SansSerif", Font.PLAIN, 13));
        profilBannerAlt.setForeground(UiBilesenleri.TURKUAZ_ACIK);

        kimlik.add(profilBannerAd);
        kimlik.add(profilBannerAlt);

        banner.add(profilBannerAvatar, BorderLayout.WEST);
        banner.add(kimlik, BorderLayout.CENTER);

        JPanel kpiSatir = new JPanel(new GridLayout(1, 3, 14, 0));
        kpiSatir.setOpaque(false);
        kpiSatir.add(kpiKarti("TOPLAM BAŞVURU", profilToplamLbl, UiBilesenleri.LACIVERT));
        kpiSatir.add(kpiKarti("DEVAM EDEN", profilAktifLbl, UiBilesenleri.AMBER));
        kpiSatir.add(kpiKarti("OLUMLU SONUÇ", profilOlumluLbl, UiBilesenleri.YESIL));

        JPanel detayKart = UiBilesenleri.yuvarlakKart(UiBilesenleri.KART_BEYAZ, UiBilesenleri.KART_KENAR, 14);
        detayKart.setLayout(new BorderLayout(0, 16));
        detayKart.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));

        JLabel bas = new JLabel("HESAP BİLGİLERİ");
        bas.setFont(new Font("SansSerif", Font.BOLD, 11));
        bas.setForeground(UiBilesenleri.YAZI_SOLUK);

        JPanel alanlar = new JPanel(new GridLayout(0, 2, 24, 14));
        alanlar.setOpaque(false);

        boolean stajyer = "Stajyer".equals(aktifHesap.getAdayTuru());
        profilDegerAd = new JLabel("");
        profilDegerMail = new JLabel("");
        profilDegerTel = new JLabel("");
        profilDegerTur = new JLabel("");
        profilDegerEk = new JLabel("");

        alanlar.add(bilgiAlani("AD SOYAD", profilDegerAd));
        alanlar.add(bilgiAlani("E-POSTA", profilDegerMail));
        alanlar.add(bilgiAlani("TELEFON", profilDegerTel));
        alanlar.add(bilgiAlani("ADAY TÜRÜ", profilDegerTur));
        alanlar.add(bilgiAlani(stajyer ? "EĞİTİM DURUMU" : "TECRÜBE YILI", profilDegerEk));

        JPanel altBolum = new JPanel(new BorderLayout(0, 12));
        altBolum.setOpaque(false);

        JPanel ayirici = new JPanel();
        ayirici.setBackground(UiBilesenleri.KART_KENAR);
        ayirici.setPreferredSize(new Dimension(0, 1));

        JPanel hizli = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        hizli.setOpaque(false);

        JButton btnDuzenle = UiBilesenleri.yuvarlakButon("Bilgileri Düzenle",
                UiBilesenleri.PETROL, UiBilesenleri.PETROL_HOVER, Color.WHITE, 36);
        btnDuzenle.setPreferredSize(new Dimension(142, 36));
        btnDuzenle.addActionListener(e -> hesapBilgisiDuzenleDialogAc());

        JButton btnSifre = UiBilesenleri.outlineButon("Şifre Değiştir",
                UiBilesenleri.PETROL, UiBilesenleri.PETROL, UiBilesenleri.TURKUAZ_ACIK, 36);
        btnSifre.setPreferredSize(new Dimension(126, 36));
        btnSifre.addActionListener(e -> sifreDegistirDialogAc());

        JButton btnBas = UiBilesenleri.outlineButon("Başvurularımı Aç",
                UiBilesenleri.KART_KENAR, UiBilesenleri.YAZI_KOYU, UiBilesenleri.PASIF_ZEMIN, 36);
        btnBas.setPreferredSize(new Dimension(138, 36));
        btnBas.addActionListener(e -> sayfayaGec(SAYFA_BASVURULAR));

        JButton btnIlan = UiBilesenleri.outlineButon("Açık İlanlara Git",
                UiBilesenleri.KART_KENAR, UiBilesenleri.YAZI_KOYU, UiBilesenleri.PASIF_ZEMIN, 36);
        btnIlan.setPreferredSize(new Dimension(134, 36));
        btnIlan.addActionListener(e -> sayfayaGec(SAYFA_ILANLAR));

        hizli.add(btnDuzenle);
        hizli.add(btnSifre);
        hizli.add(btnBas);
        hizli.add(btnIlan);

        JPanel hesapIslemleri = new JPanel(new BorderLayout(0, 8));
        hesapIslemleri.setOpaque(false);
        JPanel silSatiri = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        silSatiri.setOpaque(false);
        JButton btnHesapSil = UiBilesenleri.outlineButon("Hesabımı Sil",
                UiBilesenleri.KIRMIZI, UiBilesenleri.KIRMIZI,
                UiBilesenleri.KIRMIZI_ACIK, 36);
        btnHesapSil.setPreferredSize(new Dimension(140, 36));
        btnHesapSil.addActionListener(e -> hesapSilDialogAc());
        silSatiri.add(btnHesapSil);

        hesapIslemleri.add(hizli, BorderLayout.CENTER);
        hesapIslemleri.add(silSatiri, BorderLayout.SOUTH);
        altBolum.add(ayirici, BorderLayout.NORTH);
        altBolum.add(hesapIslemleri, BorderLayout.CENTER);

        detayKart.add(bas, BorderLayout.NORTH);
        detayKart.add(alanlar, BorderLayout.CENTER);
        detayKart.add(altBolum, BorderLayout.SOUTH);

        JPanel detaySarici = new JPanel(new BorderLayout());
        detaySarici.setOpaque(false);
        detaySarici.add(detayKart, BorderLayout.NORTH);

        JPanel ic = new JPanel(new BorderLayout(0, 14));
        ic.setOpaque(false);
        ic.add(kpiSatir, BorderLayout.NORTH);
        JScrollPane profilScroll = new JScrollPane(detaySarici);
        profilScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        UiBilesenleri.kaydirmaStili(profilScroll, UiBilesenleri.ARKA_PLAN);
        ic.add(profilScroll, BorderLayout.CENTER);

        sayfa.add(banner, BorderLayout.NORTH);
        sayfa.add(ic, BorderLayout.CENTER);

        profilBilgileriniYenile();
        return sayfa;
    }

    private void profilBilgileriniYenile() {
        if (!girisYapildiMi() || profilBannerAd == null) {
            return;
        }
        boolean stajyer = "Stajyer".equals(aktifHesap.getAdayTuru());

        profilBannerAvatar.setBilgi(aktifHesap.getAdSoyad(), UiBilesenleri.avatarRengi(aktifHesap.getAdSoyad()));
        profilBannerAd.setText(aktifHesap.getAdSoyad());
        profilBannerAlt.setText(aktifHesap.getAdayTuru() + "  •  " + aktifHesap.getEPosta());

        profilDegerAd.setText(aktifHesap.getAdSoyad());
        profilDegerMail.setText(aktifHesap.getEPosta());
        profilDegerTel.setText(aktifHesap.getTelefon());
        profilDegerTur.setText(aktifHesap.getAdayTuru());
        profilDegerEk.setText(stajyer ? aktifHesap.getEkBilgi() : aktifHesap.getEkBilgi() + " yıl");

        if (menuAvatar != null) {
            menuAvatar.setBilgi(aktifHesap.getAdSoyad(), UiBilesenleri.avatarRengi(aktifHesap.getAdSoyad()));
        }
        if (menuAdLbl != null) {
            menuAdLbl.setText(aktifHesap.getAdSoyad());
        }
        if (menuRolLbl != null) {
            menuRolLbl.setText(aktifHesap.getAdayTuru());
        }
    }

    private void hesapSilDialogAc() {
        if (!girisYapildiMi()) return;

        int basvuruSayisi = SistemVerileri.adayinBasvurulari(aktifHesap).size();
        JDialog dialog = new JDialog(this, "Hesabı Sil", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setResizable(false);

        JPanel kok = new JPanel(new BorderLayout(0, 16));
        kok.setBackground(Color.WHITE);
        kok.setBorder(BorderFactory.createEmptyBorder(23, 25, 22, 25));

        JLabel baslik = new JLabel("Hesabınızı silmek istediğinizden emin misiniz?");
        baslik.setFont(new Font("SansSerif", Font.BOLD, 16));
        baslik.setForeground(UiBilesenleri.YAZI_KOYU);
        kok.add(baslik, BorderLayout.NORTH);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);

        JTextArea bilgi = sariliMetinAlani(
                "Hesabınız ve tüm şirketlerdeki " + basvuruSayisi
                + " başvurunuz silinecek. Sonuçlanan başvurular da buna dahildir. "
                + "Bu işlem geri alınamaz.", 13, UiBilesenleri.YAZI_SOLUK, Font.PLAIN);
        bilgi.setColumns(34);
        bilgi.setRows(4);
        bilgi.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(bilgi);
        form.add(Box.createVerticalStrut(12));

        JLabel sifreEtiket = UiBilesenleri.formEtiketi("Mevcut şifreniz");
        sifreEtiket.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(sifreEtiket);
        form.add(Box.createVerticalStrut(5));
        JPasswordField sifre = UiBilesenleri.modernPasswordField(24);
        sifre.setAlignmentX(Component.LEFT_ALIGNMENT);
        sifre.setPreferredSize(new Dimension(380, 40));
        sifre.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        form.add(sifre);

        JLabel hata = new JLabel(" ");
        hata.setForeground(UiBilesenleri.KIRMIZI);
        hata.setFont(new Font("SansSerif", Font.PLAIN, 12));
        hata.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(Box.createVerticalStrut(6));
        form.add(hata);
        kok.add(form, BorderLayout.CENTER);

        JPanel butonlar = new JPanel(new GridLayout(1, 2, 10, 0));
        butonlar.setOpaque(false);
        JButton iptal = UiBilesenleri.outlineButon("Vazgeç",
                UiBilesenleri.KART_KENAR, UiBilesenleri.YAZI_KOYU,
                UiBilesenleri.PASIF_ZEMIN, 40);
        JButton sil = UiBilesenleri.yuvarlakButon("Hesabımı Sil",
                UiBilesenleri.KIRMIZI, new Color(153, 27, 27), Color.WHITE, 40);

        iptal.addActionListener(e -> dialog.dispose());
        sil.addActionListener(e -> {
            String girilenSifre = new String(sifre.getPassword());
            if (!SistemVerileri.adayHesabiSil(aktifHesap, girilenSifre)) {
                hata.setText("Şifre hatalı veya hesap artık mevcut değil.");
                sifre.setText("");
                sifre.requestFocusInWindow();
                return;
            }
            dialog.dispose();
            UiBilesenleri.showMessageDialog(this, "Hesabınız ve başvurularınız silindi.",
                    "Hesap Silindi", JOptionPane.INFORMATION_MESSAGE);
            new GirisEkrani().setVisible(true);
            dispose();
        });
        butonlar.add(iptal);
        butonlar.add(sil);
        kok.add(butonlar, BorderLayout.SOUTH);

        dialog.setContentPane(kok);
        dialog.setSize(510, 330);
        dialog.setLocationRelativeTo(this);
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(),
                javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ESCAPE, 0),
                javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.setVisible(true);
    }

    private void hesapBilgisiDuzenleDialogAc() {
        if (!girisYapildiMi()) return;
        boolean stajyer = "Stajyer".equals(aktifHesap.getAdayTuru());

        JDialog dialog = new JDialog(this, "Hesap Bilgilerini Düzenle", true);
        dialog.setSize(455, 480);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel kok = new JPanel();
        kok.setBackground(Color.WHITE);
        kok.setLayout(new BoxLayout(kok, BoxLayout.Y_AXIS));
        kok.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));

        JLabel baslik = new JLabel("Bilgilerini Güncelle");
        baslik.setFont(new Font("SansSerif", Font.BOLD, 19));
        baslik.setForeground(UiBilesenleri.YAZI_KOYU);
        baslik.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel alt = new JLabel("Aday türü (" + aktifHesap.getAdayTuru() + ") değiştirilemez. Değişiklikler başvurularına yansır.");
        alt.setFont(new Font("SansSerif", Font.PLAIN, 11));
        alt.setForeground(UiBilesenleri.YAZI_SOLUK);
        alt.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField adAlani = UiBilesenleri.modernTextField(20);
        adAlani.setText(aktifHesap.getAdSoyad());
        adAlani.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        adAlani.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField mailAlani = UiBilesenleri.modernTextField(20);
        mailAlani.setText(aktifHesap.getEPosta());
        mailAlani.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        mailAlani.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField telAlani = UiBilesenleri.modernTextField(20);
        telAlani.setText(aktifHesap.getTelefon());
        telAlani.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        telAlani.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField ekAlani = UiBilesenleri.modernTextField(20);
        ekAlani.setText(aktifHesap.getEkBilgi());
        ekAlani.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        ekAlani.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel altBtns = new JPanel(new GridLayout(1, 2, 10, 0));
        altBtns.setOpaque(false);
        altBtns.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        altBtns.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnIptal = UiBilesenleri.yuvarlakButon("Vazgeç",
                UiBilesenleri.PASIF_ZEMIN, UiBilesenleri.KART_KENAR, UiBilesenleri.YAZI_KOYU, 38);
        JButton btnKaydet = UiBilesenleri.yuvarlakButon("Değişiklikleri Kaydet",
                UiBilesenleri.PETROL, UiBilesenleri.PETROL_HOVER, Color.WHITE, 38);

        btnIptal.addActionListener(e -> dialog.dispose());
        btnKaydet.addActionListener(e -> {
            String yeniAd = adAlani.getText().trim();
            String yeniMail = mailAlani.getText().trim();
            String yeniTel = telAlani.getText().trim();
            String yeniEk = ekAlani.getText().trim();
            String eskiMail = aktifHesap.getEPosta();

            if (!yeniAd.matches("^[a-zA-ZçÇğĞıİöÖşŞüÜ\\s]{2,50}$")) {
                UiBilesenleri.showMessageDialog(dialog, "Ad soyad 2–50 harf olmalı ve rakam içermemelidir.", "Hata", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!yeniMail.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
                UiBilesenleri.showMessageDialog(dialog, "Geçerli bir e-posta adresi girin.", "Hata", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!yeniMail.equalsIgnoreCase(eskiMail)) {
                if (SistemVerileri.adayEPostaKayitliMi(yeniMail)
                        || SistemVerileri.kurumsalEPostaKayitliMi(yeniMail)) {
                    UiBilesenleri.showMessageDialog(dialog, "Bu e-posta adresi zaten kullanılıyor.", "Hata", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
            if (!yeniTel.matches("^05[0-9]{9}$")) {
                UiBilesenleri.showMessageDialog(dialog, "Telefon 05 ile başlamalı ve 11 haneli olmalıdır.", "Hata", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (stajyer) {
                if (yeniEk.length() < 2) {
                    UiBilesenleri.showMessageDialog(dialog, "Eğitim durumu boş bırakılamaz.", "Hata", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } else {
                try {
                    int yil = Integer.parseInt(yeniEk);
                    if (yil < 1 || yil > 50) throw new NumberFormatException();
                    yeniEk = String.valueOf(yil);
                } catch (NumberFormatException ex) {
                    UiBilesenleri.showMessageDialog(dialog, "Tecrübe yılı 1 ile 50 arasında tam sayı olmalıdır.", "Hata", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            aktifHesap.bilgileriGuncelle(yeniAd, yeniMail, yeniTel, yeniEk);
            SistemVerileri.hesapBilgileriniSenkronla(eskiMail, yeniAd, yeniTel, yeniMail, yeniEk);

            profilBilgileriniYenile();
            basvurularimiYenile();
            ilanKartlariniYenile();
            ustBilgiGuncelle();
            dialog.dispose();

            UiBilesenleri.showMessageDialog(this, "Hesap bilgilerin güncellendi.", "Başarılı", JOptionPane.INFORMATION_MESSAGE);
        });

        altBtns.add(btnIptal);
        altBtns.add(btnKaydet);

        kok.add(baslik);
        kok.add(Box.createRigidArea(new Dimension(0, 3)));
        kok.add(alt);
        kok.add(Box.createRigidArea(new Dimension(0, 14)));
        kok.add(UiBilesenleri.formEtiketi("Ad Soyad"));
        kok.add(Box.createRigidArea(new Dimension(0, 3)));
        kok.add(adAlani);
        kok.add(Box.createRigidArea(new Dimension(0, 10)));
        kok.add(UiBilesenleri.formEtiketi("E-Posta"));
        kok.add(Box.createRigidArea(new Dimension(0, 3)));
        kok.add(mailAlani);
        kok.add(Box.createRigidArea(new Dimension(0, 10)));
        kok.add(UiBilesenleri.formEtiketi("Telefon (05XXXXXXXXX)"));
        kok.add(Box.createRigidArea(new Dimension(0, 3)));
        kok.add(telAlani);
        kok.add(Box.createRigidArea(new Dimension(0, 10)));
        kok.add(UiBilesenleri.formEtiketi(stajyer ? "Eğitim Durumu" : "Tecrübe Yılı (1–50)"));
        kok.add(Box.createRigidArea(new Dimension(0, 3)));
        kok.add(ekAlani);
        kok.add(Box.createRigidArea(new Dimension(0, 18)));
        kok.add(altBtns);

        dialog.setContentPane(kok);
        dialog.setVisible(true);
    }

    private void sifreDegistirDialogAc() {
        if (!girisYapildiMi()) return;

        JDialog dialog = new JDialog(this, "Şifre Değiştir", true);
        dialog.setSize(410, 375);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel kok = new JPanel();
        kok.setBackground(Color.WHITE);
        kok.setLayout(new BoxLayout(kok, BoxLayout.Y_AXIS));
        kok.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));

        JLabel baslik = new JLabel("Şifre Değiştir");
        baslik.setFont(new Font("SansSerif", Font.BOLD, 19));
        baslik.setForeground(UiBilesenleri.YAZI_KOYU);
        baslik.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPasswordField mevcutAlani = sifreAlaniOlustur();
        JPasswordField yeniAlani = sifreAlaniOlustur();
        JPasswordField tekrarAlani = sifreAlaniOlustur();

        JPanel altBtns = new JPanel(new GridLayout(1, 2, 10, 0));
        altBtns.setOpaque(false);
        altBtns.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        altBtns.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnIptal = UiBilesenleri.yuvarlakButon("Vazgeç",
                UiBilesenleri.PASIF_ZEMIN, UiBilesenleri.KART_KENAR, UiBilesenleri.YAZI_KOYU, 38);
        JButton btnKaydet = UiBilesenleri.yuvarlakButon("Güncelle",
                UiBilesenleri.PETROL, UiBilesenleri.PETROL_HOVER, Color.WHITE, 38);

        btnIptal.addActionListener(e -> dialog.dispose());
        btnKaydet.addActionListener(e -> {
            String mevcut = new String(mevcutAlani.getPassword());
            String yeni = new String(yeniAlani.getPassword());
            String tekrar = new String(tekrarAlani.getPassword());

            if (!aktifHesap.sifreDogruMu(mevcut)) {
                UiBilesenleri.showMessageDialog(dialog, "Mevcut şifren hatalı.", "Hata", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (yeni.length() < 4) {
                UiBilesenleri.showMessageDialog(dialog, "Yeni şifre en az 4 karakter olmalıdır.", "Hata", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!yeni.equals(tekrar)) {
                UiBilesenleri.showMessageDialog(dialog, "Yeni şifreler birbiriyle eşleşmiyor.", "Hata", JOptionPane.ERROR_MESSAGE);
                return;
            }

            aktifHesap.setSifre(yeni);
            dialog.dispose();
            UiBilesenleri.showMessageDialog(this, "Şifren başarıyla güncellendi.", "Başarılı", JOptionPane.INFORMATION_MESSAGE);
        });

        altBtns.add(btnIptal);
        altBtns.add(btnKaydet);

        kok.add(baslik);
        kok.add(Box.createRigidArea(new Dimension(0, 14)));
        kok.add(UiBilesenleri.formEtiketi("Mevcut Şifre"));
        kok.add(Box.createRigidArea(new Dimension(0, 3)));
        kok.add(mevcutAlani);
        kok.add(Box.createRigidArea(new Dimension(0, 10)));
        kok.add(UiBilesenleri.formEtiketi("Yeni Şifre (en az 4 karakter)"));
        kok.add(Box.createRigidArea(new Dimension(0, 3)));
        kok.add(yeniAlani);
        kok.add(Box.createRigidArea(new Dimension(0, 10)));
        kok.add(UiBilesenleri.formEtiketi("Yeni Şifre (Tekrar)"));
        kok.add(Box.createRigidArea(new Dimension(0, 3)));
        kok.add(tekrarAlani);
        kok.add(Box.createRigidArea(new Dimension(0, 18)));
        kok.add(altBtns);

        dialog.setContentPane(kok);
        dialog.setVisible(true);
    }

    private JPanel bilgiAlani(String etiket, JLabel degerEtiketi) {
        JPanel p = new JPanel(new GridLayout(2, 1, 0, 2));
        p.setOpaque(false);

        JLabel e = new JLabel(etiket);
        e.setFont(new Font("SansSerif", Font.BOLD, 10));
        e.setForeground(UiBilesenleri.YAZI_SOLUK);

        degerEtiketi.setFont(new Font("SansSerif", Font.BOLD, 14));
        degerEtiketi.setForeground(UiBilesenleri.YAZI_KOYU);

        p.add(e);
        p.add(degerEtiketi);
        return p;
    }

    private void profilSayisiniGuncelle() {
        if (!girisYapildiMi() || profilToplamLbl == null) {
            return;
        }
        List<Aday> liste = SistemVerileri.adayinBasvurulari(aktifHesap);
        int aktif = 0, olumlu = 0;
        for (Aday a : liste) {
            String s = a.adayGorunurSonuc();
            if ("Olumlu".equals(s)) {
                olumlu++;
            } else if (!"Olumsuz".equals(s)) {
                aktif++;
            }
        }
        profilToplamLbl.setText(String.valueOf(liste.size()));
        profilAktifLbl.setText(String.valueOf(aktif));
        profilOlumluLbl.setText(String.valueOf(olumlu));
    }

    // ==================== YARDIMCILAR ====================
    private JPasswordField sifreAlaniOlustur() {
        JPasswordField field = new JPasswordField(20);
        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        field.setBackground(Color.WHITE);
        field.setForeground(UiBilesenleri.YAZI_KOYU);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiBilesenleri.KART_KENAR, 1, true),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        return field;
    }

    private JTextArea sariliMetinAlani(String metin, int punto, Color renk, int stil) {
        JTextArea alan = new JTextArea(metin);
        alan.setLineWrap(true);
        alan.setWrapStyleWord(true);
        alan.setEditable(false);
        alan.setFocusable(false);
        alan.setOpaque(false);
        alan.setBorder(null);
        alan.setFont(new Font("SansSerif", stil, punto));
        alan.setForeground(renk);
        return alan;
    }

    private void misafirYonlendirDialog(String mesaj) {
        AdayHesabi hesap = GirisEkrani.adayGirisDialogGoster(this);
        if (hesap != null) {
            new AdayPortali(hesap).setVisible(true);
            dispose();
        }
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

    private JPanel kpiKarti(String baslik, JLabel degerEtiket, Color vurgu) {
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
}