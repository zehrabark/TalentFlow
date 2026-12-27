package zehrabark;

import java.awt.Color;
import java.awt.Font;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            UIManager.put("Panel.background", UiBilesenleri.ARKA_PLAN);
            UIManager.put("TextField.selectionBackground", UiBilesenleri.TURKUAZ);
            UIManager.put("TextField.selectionForeground", UiBilesenleri.YAZI_KOYU);
            UIManager.put("PasswordField.selectionBackground", UiBilesenleri.TURKUAZ);
            UIManager.put("Table.selectionBackground", UiBilesenleri.TURKUAZ_ACIK);
            UIManager.put("Table.selectionForeground", UiBilesenleri.YAZI_KOYU);
            UIManager.put("ComboBox.selectionBackground", UiBilesenleri.TURKUAZ_ACIK);
            UIManager.put("ComboBox.selectionForeground", UiBilesenleri.YAZI_KOYU);
            UIManager.put("OptionPane.background", Color.WHITE);
            UIManager.put("OptionPane.messageForeground", UiBilesenleri.YAZI_KOYU);
            UIManager.put("OptionPane.messageFont", new Font("SansSerif", Font.PLAIN, 13));
            UIManager.put("OptionPane.yesButtonText", "Evet");
            UIManager.put("OptionPane.noButtonText", "Hayır");
            UIManager.put("OptionPane.okButtonText", "Tamam");
            UIManager.put("OptionPane.cancelButtonText", "İptal");
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> new GirisEkrani().setVisible(true));
    }
}