package zehrabark;

import java.awt.*;
import java.util.function.Consumer;
import javax.swing.*;

public class GirisEkrani extends JFrame {

    public GirisEkrani() {
        setTitle("TalentFlow | Giriş");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel kok = new JPanel(new BorderLayout());
        kok.setBackground(Color.WHITE);
        kok.add(markaPaneli(), BorderLayout.WEST);
        kok.add(girisPaneli(), BorderLayout.CENTER);
        setContentPane(kok);

        setSize(1040, 690);
        setMinimumSize(new Dimension(960, 660));
        setLocationRelativeTo(null);
    }

    private JPanel markaPaneli() {
        JPanel p = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, UiBilesenleri.LACIVERT,
                        getWidth(), getHeight(), UiBilesenleri.PETROL_HOVER));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(255, 255, 255, 20));
                g2.fillOval(getWidth() - 185, -110, 310, 310);
                g2.setColor(new Color(255, 186, 151, 40));
                g2.fillOval(-115, getHeight() - 180, 280, 280);
                g2.dispose();
            }
        };
        p.setPreferredSize(new Dimension(390, 0));
        p.setBorder(BorderFactory.createEmptyBorder(40, 36, 40, 36));

        JPanel metin = dikeyPanel();
        metin.add(etiket("TalentFlow", 30, Font.BOLD, Color.WHITE));
        metin.add(Box.createVerticalStrut(25));
        metin.add(etiket("<html>Doğru yetenek,<br>doğru fırsat.</html>",
                34, Font.BOLD, Color.WHITE));
        metin.add(Box.createVerticalStrut(16));
        metin.add(etiket("<html>İşverenler için işe alım yönetimi.<br>"
                + "Adaylar için yeni kariyer fırsatları.</html>",
                15, Font.PLAIN, UiBilesenleri.TURKUAZ));
        p.add(metin);
        return p;
    }

    private JPanel girisPaneli() {
        JPanel dis = new JPanel(new GridBagLayout());
        dis.setBackground(Color.WHITE);
        dis.setBorder(BorderFactory.createEmptyBorder(26, 26, 26, 26));

        JPanel p = dikeyPanel();
        p.add(etiket("Hoş geldiniz", 29, Font.BOLD, UiBilesenleri.YAZI_KOYU));
        p.add(Box.createVerticalStrut(7));
        p.add(etiket("TalentFlow hesabınızla devam edin.",
                13, Font.PLAIN, UiBilesenleri.YAZI_SOLUK));
        p.add(Box.createVerticalStrut(20));

        CardLayout duzen = new CardLayout();
        JPanel kartlar = new JPanel(duzen);
        kartlar.setOpaque(false);
        kartlar.setAlignmentX(Component.LEFT_ALIGNMENT);
        kartlar.setPreferredSize(new Dimension(440, 346));

        Consumer<AdayHesabi> adayAc = hesap -> {
            new AdayPortali(hesap).setVisible(true);
            dispose();
        };

        kartlar.add(adayFormu(adayAc, () -> duzen.show(kartlar, "KAYIT")), "ADAY");
        kartlar.add(kurumFormu(), "KURUM");
        kartlar.add(kayitFormu(adayAc, () -> duzen.show(kartlar, "ADAY")), "KAYIT");

        JPanel sekmeler = new JPanel(new GridLayout(1, 2, 8, 0));
        sekmeler.setOpaque(false);
        JToggleButton aday = sekmeButonu("Aday girişi");
        JToggleButton kurum = sekmeButonu("Kurumsal giriş");
        ButtonGroup grup = new ButtonGroup();
        grup.add(aday);
        grup.add(kurum);
        aday.setSelected(true);
        aday.addActionListener(e -> duzen.show(kartlar, "ADAY"));
        kurum.addActionListener(e -> duzen.show(kartlar, "KURUM"));
        sekmeler.add(aday);
        sekmeler.add(kurum);
        sekmeler.setAlignmentX(Component.LEFT_ALIGNMENT);
        sekmeler.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        p.add(sekmeler);
        p.add(Box.createVerticalStrut(12));
        p.add(kartlar);

        JButton misafir = UiBilesenleri.outlineButon("İş ilanlarını incele",
                UiBilesenleri.KART_KENAR, UiBilesenleri.PETROL,
                UiBilesenleri.TURKUAZ_ACIK, 42);
        misafir.setAlignmentX(Component.LEFT_ALIGNMENT);
        misafir.addActionListener(e -> {
            new AdayPortali(null).setVisible(true);
            dispose();
        });
        p.add(Box.createVerticalStrut(9));
        p.add(misafir);
        dis.add(p);
        return dis;
    }

    private static JPanel adayFormu(Consumer<AdayHesabi> basarili, Runnable kayitAc) {
        JPanel p = dikeyPanel();
        JTextField mail = metinAlani();
        JPasswordField sifre = sifreAlani();
        alanEkle(p, "E-posta adresi", mail);
        p.add(Box.createVerticalStrut(12));
        alanEkle(p, "Şifre", sifre);

        JLabel hata = hataEtiketi();
        p.add(hata);
        JButton giris = birincilButon("Giriş yap");
        Runnable kontrol = () -> {
            if (mail.getText().trim().isEmpty() || sifre.getPassword().length == 0) {
                hata.setText("Lütfen e-posta ve şifrenizi girin.");
                return;
            }
            AdayHesabi hesap = SistemVerileri.adayGiris(
                    mail.getText().trim(), new String(sifre.getPassword()));
            if (hesap == null) {
                hata.setText("E-posta veya şifre hatalı.");
                sifre.setText("");
                sifre.requestFocusInWindow();
                return;
            }
            hata.setText(" ");
            basarili.accept(hesap);
        };
        giris.addActionListener(e -> kontrol.run());
        sifre.addActionListener(e -> kontrol.run());
        mail.addActionListener(e -> sifre.requestFocusInWindow());
        p.add(giris);
        p.add(Box.createVerticalStrut(10));

        JButton kayit = ikincilButon("Yeni hesap oluştur");
        kayit.addActionListener(e -> kayitAc.run());
        p.add(kayit);
        return p;
    }

    private JPanel kurumFormu() {
        JPanel p = dikeyPanel();
        JTextField mail = metinAlani();
        JPasswordField sifre = sifreAlani();
        alanEkle(p, "Kurumsal e-posta", mail);
        p.add(Box.createVerticalStrut(12));
        alanEkle(p, "Şifre", sifre);

        JLabel hata = hataEtiketi();
        p.add(hata);
        JButton giris = birincilButon("Kurumsal giriş yap");
        Runnable kontrol = () -> {
            SistemVerileri.Kurum kurum = SistemVerileri.kurumsalGiris(
                    mail.getText().trim(), new String(sifre.getPassword()));
            if (kurum == null) {
                hata.setText("Kurumsal e-posta veya şifre hatalı.");
                sifre.setText("");
                sifre.requestFocusInWindow();
                return;
            }
            new AnaEkran(kurum).setVisible(true);
            dispose();
        };
        giris.addActionListener(e -> kontrol.run());
        sifre.addActionListener(e -> kontrol.run());
        mail.addActionListener(e -> sifre.requestFocusInWindow());
        p.add(giris);
        return p;
    }

    // Kayit formu giris ekraninin kendi iceriginde acilir.
    // Ayrica basvuru sirasindaki giris penceresinde yeniden kullanilir.
    private static JPanel kayitFormu(Consumer<AdayHesabi> basarili, Runnable geri) {
        JPanel p = dikeyPanel();
        p.add(etiket("Yeni aday hesabı", 20, Font.BOLD, UiBilesenleri.YAZI_KOYU));
        p.add(Box.createVerticalStrut(11));

        JTextField ad = metinAlani(), mail = metinAlani(), tel = metinAlani(), ek = metinAlani();
        JPasswordField sifre = sifreAlani();
        JComboBox<String> tur = new JComboBox<>(new String[]{"Stajyer", "Deneyimli Uzman"});
        UiBilesenleri.stilComboBox(tur);
        tur.setPreferredSize(new Dimension(195, 41));
        tur.setMaximumSize(new Dimension(Integer.MAX_VALUE, 41));

        JPanel grid = new JPanel(new GridLayout(3, 2, 12, 9));
        grid.setOpaque(false);
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel adP = dikeyPanel(); alanEkle(adP, "Ad soyad", ad);
        JPanel telP = dikeyPanel(); alanEkle(telP, "Telefon", tel);
        JPanel mailP = dikeyPanel(); alanEkle(mailP, "E-posta adresi", mail);
        JPanel sifreP = dikeyPanel(); alanEkle(sifreP, "Şifre", sifre);
        JPanel turP = dikeyPanel(); alanEkle(turP, "Aday türü", tur);
        JPanel ekP = dikeyPanel();
        JLabel ekLbl = etiket("Eğitim durumu", 12, Font.BOLD, UiBilesenleri.YAZI_KOYU);
        ekP.add(ekLbl);
        ekP.add(Box.createVerticalStrut(5));
        ek.setAlignmentX(Component.LEFT_ALIGNMENT);
        ekP.add(ek);
        tur.addActionListener(e -> ekLbl.setText(tur.getSelectedIndex() == 0
                ? "Eğitim durumu" : "Tecrübe yılı (1-50)"));
        grid.add(adP); grid.add(telP); grid.add(mailP); grid.add(sifreP);
        grid.add(turP); grid.add(ekP);
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 211));
        p.add(grid);

        JLabel hata = hataEtiketi();
        p.add(hata);
        JButton olustur = birincilButon("Hesabı oluştur");
        olustur.addActionListener(e -> {
            String a = ad.getText().trim(), m = mail.getText().trim(),
                    t = tel.getText().trim(), x = ek.getText().trim();
            String s = new String(sifre.getPassword());
            if (!a.matches("^[\\p{L}\\s]{2,50}$")) hata.setText("Geçerli bir ad soyad girin.");
            else if (!m.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"))
                hata.setText("Geçerli bir e-posta adresi girin.");
            else if (SistemVerileri.adayEPostaKayitliMi(m) || SistemVerileri.kurumsalEPostaKayitliMi(m))
                hata.setText("Bu e-posta adresi zaten kayıtlı.");
            else if (!t.matches("^05[0-9]{9}$")) hata.setText("Telefon 05 ile başlayan 11 hane olmalı.");
            else if (s.length() < 4) hata.setText("Şifre en az 4 karakter olmalı.");
            else if (tur.getSelectedIndex() == 0 && x.length() < 2)
                hata.setText("Eğitim durumunu girin.");
            else if (tur.getSelectedIndex() == 1 && !x.matches("(?:[1-9]|[1-4][0-9]|50)"))
                hata.setText("Tecrübe yılı 1-50 arasında olmalı.");
            else {
                AdayHesabi hesap = SistemVerileri.adayKayitOl(
                        a, m, t, s, (String) tur.getSelectedItem(), x);
                basarili.accept(hesap);
            }
        });
        JButton don = ikincilButon("Girişe dön");
        don.addActionListener(e -> geri.run());
        JPanel butonlar = new JPanel(new GridLayout(1, 2, 8, 0));
        butonlar.setOpaque(false);
        butonlar.setAlignmentX(Component.LEFT_ALIGNMENT);
        butonlar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        butonlar.add(don); butonlar.add(olustur);
        p.add(butonlar);
        return p;
    }

    // Misafir basvuru baslattiginda sadece bu pencere acilir.
    // Kayit butonu ikinci bir popup acmaz, ayni pencerenin formunu degistirir.
    public static AdayHesabi adayGirisDialogGoster(Component parent) {
        Window owner = parent instanceof Window ? (Window) parent
                : SwingUtilities.getWindowAncestor(parent);
        JDialog dialog = new JDialog(owner, "TalentFlow | Aday hesabı",
                Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        AdayHesabi[] sonuc = {null};
        Consumer<AdayHesabi> tamam = hesap -> {
            sonuc[0] = hesap;
            dialog.dispose();
        };

        JPanel kok = new JPanel(new BorderLayout(0, 17));
        kok.setBackground(Color.WHITE);
        kok.setBorder(BorderFactory.createEmptyBorder(23, 26, 23, 26));
        JLabel bas = etiket("Kariyer yolculuğuna devam et", 21, Font.BOLD,
                UiBilesenleri.YAZI_KOYU);
        JPanel ust = dikeyPanel();
        ust.add(bas);
        ust.add(Box.createVerticalStrut(7));
        ust.add(etiket("Başvurmak için aday hesabınızla giriş yapın.",
                13, Font.PLAIN, UiBilesenleri.YAZI_SOLUK));
        kok.add(ust, BorderLayout.NORTH);

        CardLayout duzen = new CardLayout();
        JPanel kartlar = new JPanel(duzen);
        kartlar.setOpaque(false);
        kartlar.add(adayFormu(tamam, () -> duzen.show(kartlar, "KAYIT")), "ADAY");
        kartlar.add(kayitFormu(tamam, () -> duzen.show(kartlar, "ADAY")), "KAYIT");
        kok.add(kartlar, BorderLayout.CENTER);
        JButton vazgec = ikincilButon("Vazgeç");
        vazgec.addActionListener(e -> dialog.dispose());
        kok.add(vazgec, BorderLayout.SOUTH);
        dialog.setContentPane(kok);
        dialog.setSize(550, 550);
        dialog.setMinimumSize(new Dimension(515, 535));
        dialog.setLocationRelativeTo(parent);
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(),
                KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.setVisible(true);
        return sonuc[0];
    }

    private static JPanel dikeyPanel() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        return p;
    }

    private static JLabel etiket(String yazi, int boyut, int stil, Color renk) {
        JLabel l = new JLabel(yazi);
        l.setFont(new Font("SansSerif", stil, boyut));
        l.setForeground(renk);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private static JLabel hataEtiketi() {
        JLabel l = etiket(" ", 12, Font.PLAIN, UiBilesenleri.KIRMIZI);
        l.setPreferredSize(new Dimension(440, 28));
        l.setMinimumSize(new Dimension(200, 28));
        l.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        return l;
    }

    private static void alanEkle(JPanel p, String ad, JComponent alan) {
        p.add(etiket(ad, 12, Font.BOLD, UiBilesenleri.YAZI_KOYU));
        p.add(Box.createVerticalStrut(5));
        alan.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(alan);
    }

    private static JTextField metinAlani() {
        JTextField alan = UiBilesenleri.modernTextField(18);
        alan.setPreferredSize(new Dimension(195, 41));
        alan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 41));
        return alan;
    }

    private static JPasswordField sifreAlani() {
        JPasswordField alan = UiBilesenleri.modernPasswordField(18);
        alan.setPreferredSize(new Dimension(195, 41));
        alan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 41));
        return alan;
    }

    private static JButton birincilButon(String yazi) {
        JButton b = UiBilesenleri.yuvarlakButon(yazi, UiBilesenleri.PETROL,
                UiBilesenleri.PETROL_HOVER, Color.WHITE, 42);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        return b;
    }

    private static JButton ikincilButon(String yazi) {
        JButton b = UiBilesenleri.outlineButon(yazi, UiBilesenleri.KART_KENAR,
                UiBilesenleri.PETROL, UiBilesenleri.TURKUAZ_ACIK, 42);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        return b;
    }

    private static JToggleButton sekmeButonu(String yazi) {
        JToggleButton b = new JToggleButton(yazi) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isSelected() ? UiBilesenleri.PETROL
                        : UiBilesenleri.TURKUAZ_ACIK);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setForeground(UiBilesenleri.PETROL);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addItemListener(e -> {
            b.setForeground(b.isSelected() ? Color.WHITE : UiBilesenleri.PETROL);
            b.repaint();
        });
        b.setPreferredSize(new Dimension(200, 42));
        return b;
    }
}
