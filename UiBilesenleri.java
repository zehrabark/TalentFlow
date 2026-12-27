package zehrabark;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableCellRenderer;

public class UiBilesenleri {

    // Merkezi mor/lavanta tema. Eski sabit adlari sinif uyumu icin korunur.
    public static final Color ARKA_PLAN = new Color(245, 244, 250);
    public static final Color KART_BEYAZ = Color.WHITE;
    public static final Color KART_KENAR = new Color(222, 221, 235);
    public static final Color LACIVERT = new Color(31, 35, 66);
    public static final Color LACIVERT_HOVER = new Color(47, 43, 93);
    public static final Color LACIVERT_AKTIF = new Color(65, 53, 129);
    public static final Color PETROL = new Color(90, 75, 204);
    public static final Color PETROL_HOVER = new Color(70, 57, 168);
    public static final Color TURKUAZ = new Color(219, 211, 255);
    public static final Color TURKUAZ_ACIK = new Color(242, 240, 251);
    public static final Color MAVI = new Color(37, 99, 235);
    public static final Color MAVI_ACIK = new Color(224, 242, 254);
    public static final Color AMBER = new Color(217, 119, 6);
    public static final Color AMBER_ACIK = new Color(254, 243, 199);
    public static final Color AMBER_KOYU = new Color(146, 64, 14);
    public static final Color MOR = new Color(90, 75, 204);
    public static final Color YESIL = new Color(5, 150, 105);
    public static final Color YESIL_ACIK = new Color(220, 252, 231);
    public static final Color KIRMIZI = new Color(185, 28, 28);
    public static final Color KIRMIZI_ACIK = new Color(254, 226, 226);
    public static final Color YAZI_KOYU = new Color(31, 35, 56);
    public static final Color YAZI_SOLUK = new Color(100, 110, 130);
    public static final Color PASIF_ZEMIN = new Color(241, 240, 248);

    public static final Locale TR = Locale.forLanguageTag("tr-TR");
    public static final DateTimeFormatter TARIH_FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    public static JButton yuvarlakButon(String yazi, Color normal, Color hover, Color yaziRenk, int yukseklik) {
        JButton btn = new JButton(yazi) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isEnabled() ? getBackground() : new Color(226, 232, 240));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, yukseklik));
        btn.setPreferredSize(new Dimension(130, yukseklik));
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setForeground(yaziRenk);
        btn.setBackground(normal);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(true);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addPropertyChangeListener("enabled", e -> {
            if (!btn.isEnabled()) btn.setBackground(normal);
        });
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { if (btn.isEnabled()) btn.setBackground(hover); }
            @Override public void mouseExited(MouseEvent e) { if (btn.isEnabled()) btn.setBackground(normal); }
        });
        return btn;
    }

    public static JButton outlineButon(String yazi, Color kenarRenk, Color yaziRenk, Color hoverZemin, int yukseklik) {
        JButton btn = new JButton(yazi) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.setColor(isEnabled() ? kenarRenk : KART_KENAR);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, yukseklik));
        btn.setPreferredSize(new Dimension(130, yukseklik));
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setForeground(yaziRenk);
        btn.setBackground(Color.WHITE);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(true);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addPropertyChangeListener("enabled", e -> {
            if (!btn.isEnabled()) btn.setBackground(Color.WHITE);
        });
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { if (btn.isEnabled()) btn.setBackground(hoverZemin); }
            @Override public void mouseExited(MouseEvent e) { if (btn.isEnabled()) btn.setBackground(Color.WHITE); }
        });
        return btn;
    }

    public static JPanel yuvarlakKart(Color dolgu, Color kenar, int yariCap) {
        JPanel p = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(15, 23, 42, 10));
                g2.fillRoundRect(1, 3, getWidth() - 2, getHeight() - 3, yariCap, yariCap);
                g2.setColor(dolgu);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 3, yariCap, yariCap);
                g2.setColor(kenar);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 3, yariCap, yariCap);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        return p;
    }

    public static JTextField modernTextField(int kolon) {
        JTextField tf = new JTextField(kolon);
        tf.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tf.setForeground(YAZI_KOYU);
        tf.setBackground(Color.WHITE);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(KART_KENAR, 1, true),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        odakStili(tf);
        return tf;
    }

    public static JPasswordField modernPasswordField(int kolon) {
        JPasswordField pf = new JPasswordField(kolon);
        pf.setFont(new Font("SansSerif", Font.PLAIN, 13));
        pf.setForeground(YAZI_KOYU);
        pf.setBackground(Color.WHITE);
        pf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(KART_KENAR, 1, true),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        odakStili(pf);
        return pf;
    }

    private static void odakStili(JTextField alan) {
        alan.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusGained(java.awt.event.FocusEvent e) {
                alan.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(PETROL, 1, true),
                        BorderFactory.createEmptyBorder(5, 10, 5, 10)));
            }
            @Override public void focusLost(java.awt.event.FocusEvent e) {
                alan.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(KART_KENAR, 1, true),
                        BorderFactory.createEmptyBorder(5, 10, 5, 10)));
            }
        });
    }

    public static void stilComboBox(JComboBox<?> cb) {
        cb.setFont(new Font("SansSerif", Font.PLAIN, 12));
        cb.setBackground(Color.WHITE);
        cb.setForeground(YAZI_KOYU);
        cb.setBorder(BorderFactory.createLineBorder(KART_KENAR, 1, true));
        cb.setFocusable(true);
    }

    public static JLabel formEtiketi(String metin) {
        JLabel l = new JLabel(metin);
        l.setFont(new Font("SansSerif", Font.BOLD, 11));
        l.setForeground(YAZI_SOLUK);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    public static JLabel detaySatiri(String metin) {
        JLabel l = new JLabel(metin);
        l.setFont(new Font("SansSerif", Font.PLAIN, 12));
        l.setForeground(YAZI_SOLUK);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    public static void kaydirmaStili(JScrollPane sp, Color zemin) {
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(zemin);
        sp.getVerticalScrollBar().setUnitIncrement(16);
    }

    public static String tarihFormat(LocalDate t) {
        return (t == null) ? "—" : t.format(TARIH_FMT);
    }

    public static String gunOnceMetni(LocalDate t) {
        if (t == null) return "";
        long gun = ChronoUnit.DAYS.between(t, LocalDate.now());
        if (gun <= 0) return "Bugün";
        if (gun == 1) return "1 gün önce";
        return gun + " gün önce";
    }

    public static String htmlTemizle(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    public static Color avatarRengi(String ad) {
        Color[] palet = {
            PETROL,
            new Color(29, 78, 216),
            MOR,
            new Color(180, 83, 9),
            new Color(30, 58, 95)
        };
        if (ad == null || ad.isEmpty()) return palet[0];
        return palet[Math.floorMod(ad.hashCode(), palet.length)];
    }

    public static void rozetStiliAyarla(RozetLabel rozet, String sonuc) {
        if ("Olumlu".equals(sonuc)) {
            rozet.guncelle("Olumlu", YESIL_ACIK, YESIL);
        } else if ("Olumsuz".equals(sonuc)) {
            rozet.guncelle("Olumsuz", KIRMIZI_ACIK, KIRMIZI);
        } else if ("Değerlendirmede".equals(sonuc)) {
            rozet.guncelle("Değerlendirmede", MAVI_ACIK, new Color(12, 74, 110));
        } else {
            rozet.guncelle("Beklemede", AMBER_ACIK, AMBER_KOYU);
        }
    }

    public static class AvatarPanel extends JPanel {
        private final int boyut;
        private String harfler = "?";
        private Color renk = PETROL;

        public AvatarPanel(int boyut) {
            this.boyut = boyut;
            setOpaque(false);
            setPreferredSize(new Dimension(boyut, boyut));
            setMinimumSize(new Dimension(boyut, boyut));
            setMaximumSize(new Dimension(boyut, boyut));
        }

        public void setBilgi(String adSoyad, Color renk) {
            this.renk = (renk == null) ? PETROL : renk;
            if (adSoyad == null || adSoyad.trim().isEmpty()) {
                this.harfler = "?";
            } else {
                String[] parcalar = adSoyad.trim().split("\\s+");
                String ilk = parcalar[0].substring(0, 1);
                String son = parcalar.length > 1 ? parcalar[parcalar.length - 1].substring(0, 1) : "";
                this.harfler = (ilk + son).toUpperCase(TR);
            }
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(renk);
            g2.fillOval(0, 0, boyut - 1, boyut - 1);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, Math.max(12, boyut / 3)));
            int tw = g2.getFontMetrics().stringWidth(harfler);
            int th = g2.getFontMetrics().getAscent();
            g2.drawString(harfler, (boyut - tw) / 2, (boyut + th) / 2 - 2);
            g2.dispose();
        }
    }

    public static class RozetLabel extends JLabel {
        private Color zemin;

        public RozetLabel(String metin, Color zemin, Color yaziRenk) {
            super(metin);
            this.zemin = zemin;
            setForeground(yaziRenk);
            setFont(new Font("SansSerif", Font.BOLD, 10));
            setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
            setOpaque(false);
        }

        public void guncelle(String metin, Color zemin, Color yaziRenk) {
            setText(metin);
            this.zemin = zemin;
            setForeground(yaziRenk);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(zemin);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static class PillTabloRenderer extends DefaultTableCellRenderer {
        private Color pillZemin = AMBER_ACIK;
        private Color pillYazi = AMBER_KOYU;
        private String metin = "";

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, "", isSelected, hasFocus, row, column);
            metin = (value == null) ? "" : value.toString();
            if ("Olumlu".equals(metin)) {
                pillZemin = YESIL_ACIK;
                pillYazi = YESIL;
            } else if ("Olumsuz".equals(metin)) {
                pillZemin = KIRMIZI_ACIK;
                pillYazi = KIRMIZI;
            } else if ("Değerlendirmede".equals(metin)) {
                pillZemin = MAVI_ACIK;
                pillYazi = new Color(12, 74, 110);
            } else {
                pillZemin = AMBER_ACIK;
                pillYazi = AMBER_KOYU;
            }
            if (!isSelected) {
                setBackground(row % 2 == 0 ? Color.WHITE : new Color(249, 251, 253));
            }
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setFont(new Font("SansSerif", Font.BOLD, 11));
            int tw = g2.getFontMetrics().stringWidth(metin);
            int pw = Math.min(getWidth() - 10, tw + 18);
            int ph = 22;
            int px = (getWidth() - pw) / 2;
            int py = (getHeight() - ph) / 2;
            g2.setColor(pillZemin);
            g2.fillRoundRect(px, py, pw, ph, ph, ph);
            g2.setColor(pillYazi);
            g2.drawString(metin, px + (pw - tw) / 2, py + ph / 2 + 4);
            g2.dispose();
        }
    }

    public static class MiniAsamaPanel extends JPanel {
        private int aktif = -1;

        public MiniAsamaPanel() {
            setOpaque(false);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));
            setPreferredSize(new Dimension(220, 18));
        }

        public void setAsama(int aktif) {
            this.aktif = aktif;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int parca = 4;
            int bosluk = 6;
            int w = (getWidth() - (parca - 1) * bosluk) / parca;
            for (int i = 0; i < parca; i++) {
                g2.setColor(i <= aktif ? PETROL : new Color(220, 229, 237));
                g2.fillRoundRect(i * (w + bosluk), 4, w, 8, 6, 6);
            }
            g2.dispose();
        }
    }

    public static class BuyukAsamaPanel extends JPanel {
        private int aktif = -1;

        public BuyukAsamaPanel() {
            setOpaque(false);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
            setPreferredSize(new Dimension(320, 58));
        }

        public void setAsama(int aktif) {
            this.aktif = aktif;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            if (w <= 0) {
                g2.dispose();
                return;
            }
            int y = 18;
            int bas = Math.min(44, Math.max(18, w / 8));
            int aralik = Math.max(1, (w - 2 * bas) / 3);

            g2.setStroke(new BasicStroke(4f));
            for (int i = 0; i < 3; i++) {
                g2.setColor(i < aktif ? PETROL : new Color(222, 221, 235));
                g2.drawLine(bas + i * aralik, y, bas + (i + 1) * aralik, y);
            }

            String[] etiketler = {"Başvuru", "Mülakat", "Değerlendirme", "Sonuçlandı"};
            for (int i = 0; i < 4; i++) {
                int cx = bas + i * aralik;
                g2.setColor(i <= aktif ? PETROL : new Color(203, 213, 225));
                g2.fillOval(cx - 10, y - 10, 20, 20);
                if (i <= aktif) {
                    g2.setColor(Color.WHITE);
                    g2.setFont(new Font("SansSerif", Font.BOLD, 10));
                    String no = String.valueOf(i + 1);
                    int nw = g2.getFontMetrics().stringWidth(no);
                    g2.drawString(no, cx - nw / 2, y + 4);
                }
                g2.setFont(new Font("SansSerif", Font.BOLD, 11));
                g2.setColor(i <= aktif ? YAZI_KOYU : YAZI_SOLUK);
                int tw = g2.getFontMetrics().stringWidth(etiketler[i]);
                int tx = Math.max(0, Math.min(w - tw, cx - (tw / 2)));
                g2.drawString(etiketler[i], tx, y + 30);
            }
            g2.dispose();
        }
    }

    public static class SkorBarPanel extends JPanel {
        private double skor = 0;
        private double esik = 70;
        private String sonuc = "Beklemede";

        public SkorBarPanel() {
            setOpaque(false);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
            setPreferredSize(new Dimension(240, 50));
        }

        public void setDeger(double skor, double esik, String sonuc) {
            this.skor = skor;
            this.esik = esik;
            this.sonuc = sonuc;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setFont(new Font("SansSerif", Font.BOLD, 11));
            g2.setColor(YAZI_SOLUK);
            g2.drawString("PUAN", 0, 12);

            String sag = (skor <= 0) ? "Girilmedi"
                    : (skor == (int) skor ? (int) skor + " / 100" : skor + " / 100");
            g2.setColor(YAZI_KOYU);
            int tw = g2.getFontMetrics().stringWidth(sag);
            g2.drawString(sag, getWidth() - tw, 12);

            int y = 20;
            int h = 10;
            g2.setColor(new Color(220, 229, 237));
            g2.fillRoundRect(0, y, getWidth(), h, 8, 8);

            if (skor > 0) {
                int doluluk = (int) Math.round((getWidth() * Math.min(100.0, skor)) / 100.0);
                Color renk = "Olumlu".equals(sonuc) ? YESIL : ("Olumsuz".equals(sonuc) ? KIRMIZI : PETROL);
                g2.setColor(renk);
                g2.fillRoundRect(0, y, doluluk, h, 8, 8);
            }

            int ex = (int) Math.round((getWidth() * Math.max(0, Math.min(100, esik))) / 100.0);
            g2.setColor(YAZI_KOYU);
            g2.fillRect(ex - 1, y - 2, 2, h + 4);

            String esikYazi = "Baraj: " + (esik == (int) esik ? (int) esik : esik);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
            g2.setColor(YAZI_SOLUK);
            int etw = g2.getFontMetrics().stringWidth(esikYazi);
            int tx = Math.max(0, Math.min(getWidth() - etw, ex - etw / 2));
            g2.drawString(esikYazi, tx, y + h + 14);
            g2.dispose();
        }
    }

    // Ortak modern diyaloglar. Mevcut JOptionPane sonuc kodlari korunur.
    public static void showMessageDialog(Component parent, Object mesaj) {
        showMessageDialog(parent, mesaj, "Bilgi", javax.swing.JOptionPane.INFORMATION_MESSAGE);
    }

    public static void showMessageDialog(Component parent, Object mesaj,
            String baslik, int tip) {
        dialogGoster(parent, String.valueOf(mesaj), baslik, tip, false, null);
    }

    public static int showConfirmDialog(Component parent, Object mesaj,
            String baslik, int secenek) {
        return showConfirmDialog(parent, mesaj, baslik, secenek,
                javax.swing.JOptionPane.QUESTION_MESSAGE);
    }

    public static int showConfirmDialog(Component parent, Object mesaj,
            String baslik, int secenek, int tip) {
        return dialogGoster(parent, String.valueOf(mesaj), baslik, tip, true, null) == null
                ? javax.swing.JOptionPane.NO_OPTION : javax.swing.JOptionPane.YES_OPTION;
    }

    public static String showInputDialog(Component parent, Object mesaj,
            String baslik, int tip) {
        return dialogGoster(parent, String.valueOf(mesaj), baslik, tip, true, "");
    }

    public static String showInputDialog(Component parent, Object mesaj, Object ilkDeger) {
        return dialogGoster(parent, String.valueOf(mesaj), "Bilgiyi Düzenle",
                javax.swing.JOptionPane.PLAIN_MESSAGE, true, String.valueOf(ilkDeger));
    }

    private static String dialogGoster(Component parent, String mesaj,
            String baslik, int tip, boolean iptalOlabilir, String ilkDeger) {
        java.awt.Window owner = parent instanceof java.awt.Window
                ? (java.awt.Window) parent : javax.swing.SwingUtilities.getWindowAncestor(parent);
        javax.swing.JDialog dialog = new javax.swing.JDialog(owner, baslik,
                java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(javax.swing.JDialog.DISPOSE_ON_CLOSE);

        JPanel kok = new JPanel(new java.awt.BorderLayout(0, 16));
        kok.setBackground(Color.WHITE);
        kok.setBorder(BorderFactory.createEmptyBorder(23, 25, 20, 25));

        JLabel bas = new JLabel(baslik);
        bas.setFont(new Font("SansSerif", Font.BOLD, 19));
        bas.setForeground(YAZI_KOYU);
        kok.add(bas, java.awt.BorderLayout.NORTH);

        JPanel orta = new JPanel(new java.awt.BorderLayout(0, 12));
        orta.setOpaque(false);
        javax.swing.JTextArea metin = new javax.swing.JTextArea(mesaj);
        metin.setLineWrap(true);
        metin.setWrapStyleWord(true);
        metin.setEditable(false);
        metin.setFocusable(false);
        metin.setOpaque(false);
        metin.setFont(new Font("SansSerif", Font.PLAIN, 14));
        metin.setForeground(YAZI_SOLUK);
        metin.setColumns(32);
        metin.setRows(Math.min(7, Math.max(2, (mesaj.length() + 48) / 49 + mesaj.split("\\n", -1).length - 1)));
        JScrollPane mScroll = new JScrollPane(metin);
        mScroll.setBorder(BorderFactory.createEmptyBorder());
        mScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        mScroll.setOpaque(false);
        mScroll.getViewport().setOpaque(false);
        orta.add(mScroll, java.awt.BorderLayout.CENTER);

        JTextField alan = ilkDeger == null ? null : modernTextField(26);
        if (alan != null) {
            alan.setText(ilkDeger);
            alan.setPreferredSize(new Dimension(340, 41));
            orta.add(alan, java.awt.BorderLayout.SOUTH);
        }
        kok.add(orta, java.awt.BorderLayout.CENTER);

        JPanel butonlar = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 0));
        butonlar.setOpaque(false);
        String[] sonuc = {null};
        if (iptalOlabilir) {
            JButton vazgec = outlineButon("Vazgeç", KART_KENAR, YAZI_KOYU, PASIF_ZEMIN, 39);
            vazgec.addActionListener(e -> dialog.dispose());
            butonlar.add(vazgec);
        }
        Color birincil = tip == javax.swing.JOptionPane.ERROR_MESSAGE ? KIRMIZI : PETROL;
        Color hover = tip == javax.swing.JOptionPane.ERROR_MESSAGE ? new Color(153, 27, 27) : PETROL_HOVER;
        JButton tamam = yuvarlakButon(alan != null ? "Kaydet" : (iptalOlabilir ? "Onayla" : "Tamam"),
                birincil, hover, Color.WHITE, 39);
        tamam.addActionListener(e -> {
            sonuc[0] = alan == null ? "" : alan.getText();
            dialog.dispose();
        });
        butonlar.add(tamam);
        kok.add(butonlar, java.awt.BorderLayout.SOUTH);

        dialog.setContentPane(kok);
        dialog.getRootPane().setDefaultButton(tamam);
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(),
                javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ESCAPE, 0),
                javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.pack();
        dialog.setMinimumSize(new Dimension(420, dialog.getHeight()));
        dialog.setLocationRelativeTo(parent);
        if (alan != null) javax.swing.SwingUtilities.invokeLater(() -> {
            alan.requestFocusInWindow();
            alan.selectAll();
        });
        dialog.setVisible(true);
        return sonuc[0];
    }
}