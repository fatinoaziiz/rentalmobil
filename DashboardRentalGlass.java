package rentalmobiloop;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.net.URL;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Tugas Pemrograman Berorientasi Objek (OOP Java)
 * Nama : Fatino Aziiz Fadhilah
 * NIM  : 2503040037
 */
public class DashboardRentalGlass extends JFrame {
    // Komponen Tab Penyewaan
    private JTextField txtPetugas, txtPeminjam, txtNoWa, txtTglSewa, txtTglKembali, txtLama;
    private JComboBox<String> cbMobil;
    private JLabel lblEstimasiSewa, lblStatusKtp;
    private File fileKtpTerpilih = null;

    // Komponen Tab Pengembalian
    private JComboBox<String> cbTransaksiAktif;
    private JTextField txtTelatKembali;
    private JLabel lblInfoSewaKembali, lblInfoBiayaAwal, lblEstimasiDendaKembali, lblEstimasiTotalAkhir;
    private boolean sedangSyncCombo = false;

    // Navigasi Tab Kustom (Gelap & Transparan)
    private CardLayout formCardLayout;
    private JPanel formCardContainer;
    private TabSwitchButton btnTabSewa, btnTabKembali;

    // Komponen Global & Tabel
    private JTextField txtCari;
    private JLabel lblTotalPendapatan, lblTotalTransaksi;
    private CarHeroBanner heroBanner;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> rowSorter;
    private JTable table;
    private double grandTotal = 0;

    // Menyimpan metadata tiap baris transaksi
    private final List<String> daftarPathKtp = new ArrayList<>();
    private final List<Mobil> daftarObjekMobil = new ArrayList<>();
    private final List<Double> daftarBiayaSewa = new ArrayList<>();

    private GlassPanel[] armadaCards = new GlassPanel[3];
    private final Color[] armadaAccents = {
        new Color(56, 189, 248),
        new Color(167, 139, 250),
        new Color(244, 114, 182)
    };

    private int currentTheme = 0;
    private final Color[][] themes = {
        {new Color(9, 13, 28), new Color(27, 22, 66), new Color(14, 165, 233, 45), new Color(139, 92, 246, 40)},
        {new Color(6, 20, 18), new Color(13, 42, 36), new Color(16, 185, 129, 45), new Color(20, 184, 166, 35)},
        {new Color(24, 11, 22), new Color(54, 21, 34), new Color(245, 158, 11, 42), new Color(244, 63, 94, 38)}
    };
    private final String[] themeNames = {"Tema: Midnight Cyber", "Tema: Emerald Dark", "Tema: Sunset Gold"};

    // Panel Kaca Transparan (Glassmorphism)
    static class GlassPanel extends JPanel {
        private final int radius;
        private final Color tintColor;
        private final Color normalBorder;
        private Color activeBorder;
        private boolean selectedState = false;

        public GlassPanel(LayoutManager layout) {
            this(layout, 20, new Color(255, 255, 255, 18), new Color(255, 255, 255, 48));
        }

        public GlassPanel(LayoutManager layout, int radius, Color tint, Color border) {
            super(layout);
            this.radius = radius;
            this.tintColor = tint;
            this.normalBorder = border;
            this.activeBorder = border;
            setOpaque(false);
        }

        public void setSelectedCard(boolean selected, Color accent) {
            this.selectedState = selected;
            this.activeBorder = selected ? accent : normalBorder;
            repaint();
        }

        public void setHovered(boolean hovered, Color accent) {
            if (!selectedState) {
                this.activeBorder = hovered ? accent : normalBorder;
                repaint();
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(selectedState ? new Color(255, 255, 255, 30) : tintColor);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), radius, radius));

            g2.setColor(activeBorder);
            g2.setStroke(new BasicStroke(selectedState ? 2.2f : 1.2f));
            g2.draw(new RoundRectangle2D.Float(0.8f, 0.8f, getWidth() - 1.6f, getHeight() - 1.6f, radius, radius));

            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Tombol Switch Tab Kustom Gelap (Menggantikan JTabbedPane Putih)
    static class TabSwitchButton extends JButton {
        private boolean activeTab = false;
        private final Color activeColor;

        public TabSwitchButton(String text, Color activeColor) {
            super(text);
            this.activeColor = activeColor;
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(8, 10, 8, 10));
        }

        public void setActiveTab(boolean active) {
            this.activeTab = active;
            setForeground(active ? Color.WHITE : new Color(148, 163, 184));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (activeTab) {
                g2.setColor(activeColor);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 11, 11));
            } else {
                g2.setColor(new Color(15, 23, 42, 160));
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 11, 11));
                g2.setColor(new Color(255, 255, 255, 30));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, 11, 11));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Thumbnail Foto Mobil untuk Kartu Atas
    static class CarThumbPanel extends JPanel {
        private final int carType;
        private Image externalImg;

        public CarThumbPanel(int carType, int w, int h) {
            this.carType = carType;
            setPreferredSize(new Dimension(w, h));
            setMinimumSize(new Dimension(w, h));
            setOpaque(false);
            externalImg = loadCarAsset(carType);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

            int w = getWidth(), h = getHeight();
            g2.setClip(new RoundRectangle2D.Float(0, 0, w, h, 14, 14));

            if (externalImg != null) {
                g2.drawImage(externalImg, 0, 0, w, h, this);
            } else {
                g2.setColor(new Color(15, 23, 42));
                g2.fillRect(0, 0, w, h);
                g2.setColor(Color.WHITE);
                g2.drawString("Unit " + (carType + 1), 16, h / 2 + 4);
            }

            g2.setClip(null);
            g2.setColor(new Color(255, 255, 255, 65));
            g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, 14, 14));
            g2.dispose();
        }
    }

    // Banner Hero Foto Mobil
    static class CarHeroBanner extends JPanel {
        private int carType = 0;
        private Image externalImg;

        public CarHeroBanner() {
            setPreferredSize(new Dimension(0, 98));
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setToolTipText("Klik banner foto untuk memperbesar");
            externalImg = loadCarAsset(0);
        }

        public void setCarType(int type) {
            this.carType = type;
            this.externalImg = loadCarAsset(type);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

            int w = getWidth(), h = getHeight();
            g2.setClip(new RoundRectangle2D.Float(0, 0, w, h, 16, 16));

            if (externalImg != null) {
                int iw = externalImg.getWidth(null);
                int ih = externalImg.getHeight(null);
                if (iw > 0 && ih > 0) {
                    double scale = Math.max((double) w / iw, (double) h / ih);
                    int nw = (int) (iw * scale);
                    int nh = (int) (ih * scale);
                    g2.drawImage(externalImg, (w - nw) / 2, (h - nh) / 2, nw, nh, this);
                } else {
                    g2.drawImage(externalImg, 0, 0, w, h, this);
                }
            } else {
                g2.setPaint(new GradientPaint(0, 0, new Color(30, 41, 59), w, h, new Color(15, 23, 42)));
                g2.fillRect(0, 0, w, h);
            }

            GradientPaint overlay = new GradientPaint(0, h * 0.20f, new Color(9, 13, 28, 30), 0, h, new Color(9, 13, 28, 235));
            g2.setPaint(overlay);
            g2.fillRect(0, 0, w, h);

            String[] namaMobil = {"TOYOTA AVANZA", "TOYOTA INNOVA", "ISUZU ELF PARIWISATA"};
            String[] spekMobil = {
                "7 Kursi • MPV Keluarga • Rp 100.000/hari",
                "7 Kursi • Executive Comfort • Rp 150.000/hari",
                "16 Kursi • Rombongan & Tour • Rp 200.000/hari"
            };
            Color[] badgeColors = {
                new Color(14, 165, 233),
                new Color(139, 92, 246),
                new Color(236, 72, 153)
            };

            g2.setColor(new Color(15, 23, 42, 180));
            g2.fillRoundRect(w - 86, 8, 76, 20, 10, 10);
            g2.setColor(new Color(226, 232, 240));
            g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
            g2.drawString("Perbesar Foto", w - 80, 21);

            g2.setColor(badgeColors[carType]);
            g2.fillRoundRect(12, h - 42, 6, 30, 4, 4);

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
            g2.drawString(namaMobil[carType], 24, h - 27);

            g2.setColor(new Color(203, 213, 225));
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            g2.drawString(spekMobil[carType], 24, h - 13);

            g2.setClip(null);
            g2.setColor(new Color(255, 255, 255, 65));
            g2.setStroke(new BasicStroke(1.2f));
            g2.draw(new RoundRectangle2D.Float(0.6f, 0.6f, w - 1.2f, h - 1.2f, 16, 16));
            g2.dispose();
        }
    }

    private static Image loadCarAsset(int carType) {
        String[][] candidates = {
            {"avanza.jpg", "avanza.jpg.jpeg", "avanza.png"},
            {"innova.png", "innova.png.jpeg", "innova.jpg"},
            {"elf.jpg", "elf.jpg.jpeg", "elf.png"}
        };
        for (String fileName : candidates[carType]) {
            URL url = DashboardRentalGlass.class.getResource("/rentalmobiloop/" + fileName);
            if (url != null) {
                return new ImageIcon(url).getImage();
            }
        }
        return null;
    }

    static class RoundedTextField extends JTextField {
        private final String placeholder;

        public RoundedTextField(String text) {
            this(text, "");
        }

        public RoundedTextField(String text, String placeholder) {
            super(text);
            this.placeholder = placeholder;
            setOpaque(false);
            setForeground(Color.WHITE);
            setCaretColor(new Color(56, 189, 248));
            setFont(new Font("Segoe UI", Font.PLAIN, 12));
            setBorder(new EmptyBorder(4, 12, 4, 12));
            setPreferredSize(new Dimension(0, 34));
            setMinimumSize(new Dimension(0, 34));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(15, 23, 42, 210));
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 11, 11));
            g2.setColor(isFocusOwner() ? new Color(56, 189, 248) : new Color(255, 255, 255, 45));
            g2.setStroke(new BasicStroke(isFocusOwner() ? 1.5f : 1f));
            g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, 11, 11));
            g2.dispose();
            super.paintComponent(g);

            if (getText().isEmpty() && !placeholder.isEmpty()) {
                Graphics2D g3 = (Graphics2D) g.create();
                g3.setColor(new Color(148, 163, 184, 150));
                g3.setFont(getFont().deriveFont(Font.ITALIC));
                g3.drawString(placeholder, 12, getHeight() / 2 + 4);
                g3.dispose();
            }
        }
    }

    static class ModernButton extends JButton {
        private final Color bgNormal;
        private final Color bgHover;

        public ModernButton(String text, Color normal, Color hover) {
            super(text);
            this.bgNormal = normal;
            this.bgHover = hover;
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(7, 13, 7, 13));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getModel().isRollover() ? bgHover : bgNormal);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 11, 11));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public DashboardRentalGlass() {
        setTitle("Sistem Rental Mobil — Fatino Aziiz Fadhilah (2503040037)");
        setSize(1260, 795);
        setMinimumSize(new Dimension(1140, 730));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel bgPanel = new JPanel(new BorderLayout(16, 12)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                Color[] t = themes[currentTheme];
                GradientPaint gp = new GradientPaint(0, 0, t[0], getWidth(), getHeight(), t[1]);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.setColor(t[2]);
                g2.fillOval(-90, -90, 420, 420);
                g2.setColor(t[3]);
                g2.fillOval(getWidth() - 350, -40, 390, 390);
                g2.setColor(new Color(16, 185, 129, 25));
                g2.fillOval(getWidth() / 2 - 200, getHeight() - 240, 400, 340);
            }
        };
        bgPanel.setBorder(new EmptyBorder(14, 18, 12, 18));
        setContentPane(bgPanel);

        // ================= BAGIAN ATAS: HEADER + KARTU ARMADA =================
        JPanel topSection = new JPanel(new BorderLayout(0, 12));
        topSection.setOpaque(false);

        GlassPanel headerPanel = new GlassPanel(new BorderLayout());
        headerPanel.setBorder(new EmptyBorder(10, 20, 10, 20));

        JLabel lblBadge = new JLabel("OOP JAVA • INTERFACE & POLYMORPHISM");
        lblBadge.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblBadge.setForeground(new Color(125, 211, 252));

        JLabel lblTitle = new JLabel("DASHBOARD ADMIN RENTAL MOBIL");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 21));
        lblTitle.setForeground(Color.WHITE);

        JPanel titleLeft = new JPanel(new GridLayout(2, 1, 0, 2));
        titleLeft.setOpaque(false);
        titleLeft.add(lblBadge);
        titleLeft.add(lblTitle);

        JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        headerRight.setOpaque(false);

        ModernButton btnTheme = new ModernButton(themeNames[0], new Color(51, 65, 85), new Color(71, 85, 105));
        btnTheme.addActionListener(e -> {
            currentTheme = (currentTheme + 1) % themes.length;
            btnTheme.setText(themeNames[currentTheme]);
            bgPanel.repaint();
        });

        GlassPanel profileBadge = new GlassPanel(
            new GridLayout(2, 1, 0, 1), 14,
            new Color(56, 189, 248, 25), new Color(56, 189, 248, 90)
        );
        profileBadge.setBorder(new EmptyBorder(6, 14, 6, 14));
        JLabel lblNamaMhs = new JLabel("Fatino Aziiz Fadhilah", SwingConstants.RIGHT);
        lblNamaMhs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblNamaMhs.setForeground(Color.WHITE);
        JLabel lblNimMhs = new JLabel("NIM: 2503040037 • Teknik Informatika", SwingConstants.RIGHT);
        lblNimMhs.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblNimMhs.setForeground(new Color(125, 211, 252));
        profileBadge.add(lblNamaMhs);
        profileBadge.add(lblNimMhs);

        headerRight.add(btnTheme);
        headerRight.add(profileBadge);

        headerPanel.add(titleLeft, BorderLayout.WEST);
        headerPanel.add(headerRight, BorderLayout.EAST);
        topSection.add(headerPanel, BorderLayout.NORTH);

        // 4 Kartu Atas
        JPanel statsGrid = new JPanel(new GridLayout(1, 4, 14, 0));
        statsGrid.setOpaque(false);

        lblTotalPendapatan = new JLabel("Rp 0");
        lblTotalTransaksi = new JLabel("0 Transaksi • Denda Rp 50.000/jam");

        armadaCards[0] = createClickableCarCard("TOYOTA AVANZA", "Rp 100.000 / hari", "Avanza extends Mobil", armadaAccents[0], 0);
        armadaCards[1] = createClickableCarCard("TOYOTA INNOVA", "Rp 150.000 / hari", "Innova extends Mobil", armadaAccents[1], 1);
        armadaCards[2] = createClickableCarCard("ISUZU ELF", "Rp 200.000 / hari", "Elf extends Mobil", armadaAccents[2], 2);

        statsGrid.add(createStatCard("TOTAL PENDAPATAN", lblTotalPendapatan, lblTotalTransaksi, new Color(52, 211, 153)));
        statsGrid.add(armadaCards[0]);
        statsGrid.add(armadaCards[1]);
        statsGrid.add(armadaCards[2]);

        topSection.add(statsGrid, BorderLayout.CENTER);
        bgPanel.add(topSection, BorderLayout.NORTH);

        // ================= KONTEN UTAMA: KIRI (2 TAB GELAP) + KANAN (TABEL) =================
        JPanel centerGrid = new JPanel(new GridBagLayout());
        centerGrid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;

        GlassPanel leftContainer = new GlassPanel(new BorderLayout(0, 10));
        leftContainer.setBorder(new EmptyBorder(12, 16, 12, 16));

        JPanel leftTop = new JPanel(new BorderLayout(0, 10));
        leftTop.setOpaque(false);

        heroBanner = new CarHeroBanner();
        heroBanner.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                tampilkanZoomFotoMobil();
            }
        });
        leftTop.add(heroBanner, BorderLayout.NORTH);

        // Tombol Switch Tab Kustom (Transparan & Kontras Tinggi)
        JPanel tabBar = new JPanel(new GridLayout(1, 2, 8, 0));
        tabBar.setOpaque(false);

        btnTabSewa = new TabSwitchButton("1. Penyewaan Mobil", new Color(14, 165, 233));
        btnTabKembali = new TabSwitchButton("2. Pengembalian & Denda", new Color(16, 185, 129));
        btnTabSewa.setActiveTab(true);
        btnTabKembali.setActiveTab(false);

        tabBar.add(btnTabSewa);
        tabBar.add(btnTabKembali);
        leftTop.add(tabBar, BorderLayout.SOUTH);

        leftContainer.add(leftTop, BorderLayout.NORTH);

        // Container Isi Tab dengan CardLayout (100% Transparan)
        formCardLayout = new CardLayout();
        formCardContainer = new JPanel(formCardLayout);
        formCardContainer.setOpaque(false);

        formCardContainer.add(buildPanelPenyewaan(), "SEWA");
        formCardContainer.add(buildPanelPengembalian(), "KEMBALI");

        btnTabSewa.addActionListener(e -> pindahTab("SEWA"));
        btnTabKembali.addActionListener(e -> pindahTab("KEMBALI"));

        leftContainer.add(formCardContainer, BorderLayout.CENTER);

        gbc.gridx = 0;
        gbc.weightx = 0.37;
        gbc.insets = new Insets(0, 0, 0, 14);
        centerGrid.add(leftContainer, gbc);

        // --- KANAN: TABEL RIWAYAT ---
        GlassPanel tableCard = new GlassPanel(new BorderLayout(0, 10));
        tableCard.setBorder(new EmptyBorder(14, 18, 14, 18));

        JPanel tableHeaderBar = new JPanel(new BorderLayout(8, 0));
        tableHeaderBar.setOpaque(false);

        JLabel lblTableTitle = new JLabel("Data Penyewaan & Pengembalian");
        lblTableTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTableTitle.setForeground(Color.WHITE);

        JPanel tableActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        tableActions.setOpaque(false);

        txtCari = new RoundedTextField("", "Cari nama / status / mobil...");
        txtCari.setPreferredSize(new Dimension(165, 32));

        ModernButton btnLihatKtp = new ModernButton("Lihat KTP", new Color(16, 185, 129), new Color(5, 150, 105));
        ModernButton btnStruk = new ModernButton("Struk", new Color(99, 102, 241), new Color(79, 70, 229));
        ModernButton btnHapus = new ModernButton("Hapus", new Color(225, 29, 72), new Color(190, 18, 60));

        tableActions.add(txtCari);
        tableActions.add(btnLihatKtp);
        tableActions.add(btnStruk);
        tableActions.add(btnHapus);

        tableHeaderBar.add(lblTableTitle, BorderLayout.WEST);
        tableHeaderBar.add(tableActions, BorderLayout.EAST);
        tableCard.add(tableHeaderBar, BorderLayout.NORTH);

        String[] kolom = {"Status", "Peminjam", "No. WA", "KTP", "Unit Mobil", "Periode Sewa", "Biaya Sewa", "Denda Telat", "Total Bayar"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        rowSorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(rowSorter);

        table.setRowHeight(35);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setBackground(new Color(15, 23, 42));
        table.setForeground(new Color(241, 245, 249));
        table.setSelectionBackground(new Color(14, 165, 233, 95));
        table.setSelectionForeground(Color.WHITE);
        table.setGridColor(new Color(30, 41, 59));
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        table.getTableHeader().setPreferredSize(new Dimension(0, 36));
        table.getTableHeader().setBackground(new Color(30, 41, 59));
        table.getTableHeader().setForeground(new Color(125, 211, 252));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 11));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                setHorizontalAlignment(col >= 6 ? JLabel.RIGHT : (col == 0 || col == 3 ? JLabel.CENTER : JLabel.LEFT));
                setBorder(new EmptyBorder(0, 8, 0, 8));
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? new Color(15, 23, 42) : new Color(21, 31, 54));
                }

                if (col == 0) {
                    boolean masihSewa = value != null && value.toString().equals("Disewa");
                    c.setForeground(masihSewa ? new Color(251, 191, 36) : new Color(52, 211, 153));
                    setFont(getFont().deriveFont(Font.BOLD));
                } else if (col == 8) {
                    c.setForeground(new Color(52, 211, 153));
                    setFont(getFont().deriveFont(Font.BOLD));
                } else if (col == 3) {
                    boolean adaKtp = value != null && value.toString().equals("Terlampir");
                    c.setForeground(adaKtp ? new Color(56, 189, 248) : new Color(148, 163, 184));
                    setFont(getFont().deriveFont(adaKtp ? Font.BOLD : Font.PLAIN));
                } else if (col == 7 && value != null && !value.toString().equals("Rp 0")) {
                    c.setForeground(new Color(248, 113, 113));
                    setFont(getFont().deriveFont(Font.BOLD));
                } else {
                    c.setForeground(new Color(241, 245, 249));
                }
                return c;
            }
        });

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int viewRow = table.getSelectedRow();
                if (viewRow != -1) {
                    int modelRow = table.convertRowIndexToModel(viewRow);
                    if (tableModel.getValueAt(modelRow, 0).toString().equals("Disewa")) {
                        pilihTransaksiDiComboKembali(modelRow);
                    }
                }
                if (e.getClickCount() == 2) {
                    tampilkanStrukTerpilih();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(new Color(15, 23, 42));
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(255, 255, 255, 35)));
        tableCard.add(scrollPane, BorderLayout.CENTER);

        JLabel lblHint = new JLabel("Tips: Input sewa baru di Tab 1 (status 'Disewa'), lalu proses pengembalian & keterlambatan di Tab 2.");
        lblHint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblHint.setForeground(new Color(148, 163, 184));
        tableCard.add(lblHint, BorderLayout.SOUTH);

        gbc.gridx = 1;
        gbc.weightx = 0.63;
        gbc.insets = new Insets(0, 0, 0, 0);
        centerGrid.add(tableCard, gbc);

        bgPanel.add(centerGrid, BorderLayout.CENTER);

        // ================= FOOTER =================
        JLabel lblFooter = new JLabel("Fatino Aziiz Fadhilah (NIM: 2503040037) • Pemrograman Berorientasi Objek", SwingConstants.RIGHT);
        lblFooter.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblFooter.setForeground(new Color(148, 163, 184));
        bgPanel.add(lblFooter, BorderLayout.SOUTH);

        // Data awal contoh (Amir)
        tambahSewaBaru("Fatino Aziiz Fadhilah", "Amir", "0812-3456-7890", null, new innova(), "4/12-2026 s/d 5/12-2026", 2);
        updatePilihanMobilDanBiayaSewa();

        btnHapus.addActionListener(e -> hapusBarisTerpilih());
        btnStruk.addActionListener(e -> tampilkanStrukTerpilih());
        btnLihatKtp.addActionListener(e -> tampilkanFotoKtpTerpilih());

        txtCari.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filterTabel(); }
            public void removeUpdate(DocumentEvent e) { filterTabel(); }
            public void changedUpdate(DocumentEvent e) { filterTabel(); }
        });
    }

    private void pindahTab(String namaTab) {
        formCardLayout.show(formCardContainer, namaTab);
        boolean isSewa = namaTab.equals("SEWA");
        btnTabSewa.setActiveTab(isSewa);
        btnTabKembali.setActiveTab(!isSewa);
    }

    // ================= TAB 1: PANEL PENYEWAAN (TANPA KETERLAMBATAN) =================
    private JPanel buildPanelPenyewaan() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setOpaque(false);

        JPanel formFields = new JPanel(new GridBagLayout());
        formFields.setOpaque(false);
        GridBagConstraints fg = new GridBagConstraints();
        fg.fill = GridBagConstraints.HORIZONTAL;
        fg.insets = new Insets(3, 0, 3, 0);

        txtPetugas = new RoundedTextField("Fatino Aziiz Fadhilah");
        txtPeminjam = new RoundedTextField("", "Nama lengkap penyewa...");
        txtNoWa = new RoundedTextField("", "Contoh: 081234567890");

        JPanel ktpUploadRow = new JPanel(new BorderLayout(8, 0));
        ktpUploadRow.setOpaque(false);
        ktpUploadRow.setPreferredSize(new Dimension(0, 34));
        ktpUploadRow.setMinimumSize(new Dimension(0, 34));

        ModernButton btnUploadKtp = new ModernButton("Upload KTP", new Color(79, 70, 229), new Color(67, 56, 202));
        btnUploadKtp.setBorder(new EmptyBorder(6, 12, 6, 12));
        btnUploadKtp.setFont(new Font("Segoe UI", Font.BOLD, 11));

        lblStatusKtp = new JLabel("Belum ada file");
        lblStatusKtp.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblStatusKtp.setForeground(new Color(148, 163, 184));

        ktpUploadRow.add(btnUploadKtp, BorderLayout.WEST);
        ktpUploadRow.add(lblStatusKtp, BorderLayout.CENTER);

        cbMobil = new JComboBox<>(new String[]{
            "Toyota Avanza — Rp 100.000/hari",
            "Toyota Innova — Rp 150.000/hari",
            "Isuzu Elf — Rp 200.000/hari"
        });
        styleComboBox(cbMobil);

        txtTglSewa = new RoundedTextField("4/12-2026");
        txtTglKembali = new RoundedTextField("5/12-2026");
        txtLama = new RoundedTextField("2");

        addFormRow(formFields, fg, 0, "Nama Petugas", txtPetugas);
        addFormRow(formFields, fg, 1, "Nama Peminjam", txtPeminjam);
        addFormRow(formFields, fg, 2, "Nomor WhatsApp", txtNoWa);
        addFormRow(formFields, fg, 3, "Foto KTP", ktpUploadRow);
        addFormRow(formFields, fg, 4, "Pilihan Mobil", cbMobil);
        addFormRow(formFields, fg, 5, "Tanggal Sewa", txtTglSewa);
        addFormRow(formFields, fg, 6, "Tanggal Kembali", txtTglKembali);
        addFormRow(formFields, fg, 7, "Lama Sewa (Hari)", txtLama);

        panel.add(formFields, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(0, 8));
        bottom.setOpaque(false);

        GlassPanel previewBox = new GlassPanel(
            new GridLayout(2, 2, 4, 3), 14,
            new Color(15, 23, 42, 185), new Color(255, 255, 255, 35)
        );
        previewBox.setBorder(new EmptyBorder(8, 14, 8, 14));

        lblEstimasiSewa = createValueLabel("Rp 200.000", new Color(52, 211, 153), Font.BOLD);
        JLabel lblStatusAwal = createValueLabel("Disewa (Aktif)", new Color(251, 191, 36), Font.BOLD);

        previewBox.add(createMutedLabel("Biaya Sewa Awal:"));
        previewBox.add(lblEstimasiSewa);
        previewBox.add(createMutedLabel("Status Transaksi:"));
        previewBox.add(lblStatusAwal);

        ModernButton btnSimpanSewa = new ModernButton(
            "+ Simpan Transaksi Penyewaan",
            new Color(14, 165, 233),
            new Color(2, 132, 199)
        );
        btnSimpanSewa.setFont(new Font("Segoe UI", Font.BOLD, 13));

        bottom.add(previewBox, BorderLayout.CENTER);
        bottom.add(btnSimpanSewa, BorderLayout.SOUTH);
        panel.add(bottom, BorderLayout.SOUTH);

        btnUploadKtp.addActionListener(e -> pilihFileKtp());
        btnSimpanSewa.addActionListener(e -> prosesInputPenyewaan());
        cbMobil.addActionListener(e -> updatePilihanMobilDanBiayaSewa());
        txtLama.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { updatePilihanMobilDanBiayaSewa(); }
            public void removeUpdate(DocumentEvent e) { updatePilihanMobilDanBiayaSewa(); }
            public void changedUpdate(DocumentEvent e) { updatePilihanMobilDanBiayaSewa(); }
        });

        return panel;
    }

    // ================= TAB 2: PANEL PENGEMBALIAN & KETERLAMBATAN =================
    private JPanel buildPanelPengembalian() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);

        JPanel formFields = new JPanel(new GridBagLayout());
        formFields.setOpaque(false);
        GridBagConstraints fg = new GridBagConstraints();
        fg.fill = GridBagConstraints.HORIZONTAL;
        fg.insets = new Insets(5, 0, 5, 0);

        cbTransaksiAktif = new JComboBox<>();
        styleComboBox(cbTransaksiAktif);

        lblInfoSewaKembali = new JLabel("-");
        lblInfoSewaKembali.setForeground(Color.WHITE);
        lblInfoSewaKembali.setFont(new Font("Segoe UI", Font.BOLD, 12));

        lblInfoBiayaAwal = new JLabel("Rp 0");
        lblInfoBiayaAwal.setForeground(new Color(125, 211, 252));
        lblInfoBiayaAwal.setFont(new Font("Segoe UI", Font.BOLD, 12));

        txtTelatKembali = new RoundedTextField("0");

        addFormRow(formFields, fg, 0, "Pilih Penyewa Aktif", cbTransaksiAktif);
        addFormRow(formFields, fg, 1, "Unit & Periode", lblInfoSewaKembali);
        addFormRow(formFields, fg, 2, "Biaya Sewa Awal", lblInfoBiayaAwal);
        addFormRow(formFields, fg, 3, "Keterlambatan (Jam)", txtTelatKembali);

        JLabel lblNote = new JLabel("<html><i>*Isi <b>0</b> jika mobil dikembalikan tepat waktu. Denda keterlambatan dihitung otomatis Rp 50.000/jam.</i></html>");
        lblNote.setForeground(new Color(203, 213, 225));
        lblNote.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        fg.gridy = 4;
        fg.gridx = 0;
        fg.gridwidth = 2;
        formFields.add(lblNote, fg);
        fg.gridwidth = 1;

        panel.add(formFields, BorderLayout.NORTH);

        JPanel bottom = new JPanel(new BorderLayout(0, 10));
        bottom.setOpaque(false);

        GlassPanel ringkasanKembali = new GlassPanel(
            new GridLayout(3, 2, 4, 4), 14,
            new Color(15, 23, 42, 185), new Color(255, 255, 255, 35)
        );
        ringkasanKembali.setBorder(new EmptyBorder(10, 14, 10, 14));

        lblEstimasiDendaKembali = createValueLabel("Rp 0", new Color(251, 191, 36), Font.BOLD);
        lblEstimasiTotalAkhir = createValueLabel("Rp 0", new Color(52, 211, 153), Font.BOLD);

        ringkasanKembali.add(createMutedLabel("Denda Keterlambatan:"));
        ringkasanKembali.add(lblEstimasiDendaKembali);
        ringkasanKembali.add(createMutedLabel("Status Setelah Proses:"));
        ringkasanKembali.add(createValueLabel("Selesai / Dikembalikan", new Color(56, 189, 248), Font.PLAIN));
        ringkasanKembali.add(createMutedLabel("Total Akhir Pembayaran:"));
        ringkasanKembali.add(lblEstimasiTotalAkhir);

        ModernButton btnProsesKembali = new ModernButton(
            "✓ Selesaikan Pengembalian Mobil",
            new Color(16, 185, 129),
            new Color(5, 150, 105)
        );
        btnProsesKembali.setFont(new Font("Segoe UI", Font.BOLD, 13));

        bottom.add(ringkasanKembali, BorderLayout.CENTER);
        bottom.add(btnProsesKembali, BorderLayout.SOUTH);
        panel.add(bottom, BorderLayout.SOUTH);

        cbTransaksiAktif.addActionListener(e -> {
            if (!sedangSyncCombo) {
                updatePreviewPengembalian();
            }
        });
        txtTelatKembali.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { updatePreviewPengembalian(); }
            public void removeUpdate(DocumentEvent e) { updatePreviewPengembalian(); }
            public void changedUpdate(DocumentEvent e) { updatePreviewPengembalian(); }
        });
        btnProsesKembali.addActionListener(e -> prosesPengembalianMobil());

        return panel;
    }

    // ================= LOGIKA PENYEWAAN & PENGEMBALIAN =================
    private void updatePilihanMobilDanBiayaSewa() {
        int idx = cbMobil.getSelectedIndex();
        heroBanner.setCarType(idx);

        for (int i = 0; i < armadaCards.length; i++) {
            if (armadaCards[i] != null) {
                armadaCards[i].setSelectedCard(i == idx, armadaAccents[i]);
            }
        }

        try {
            Mobil mobil = getMobilTerpilih();
            int lama = txtLama.getText().trim().isEmpty() ? 0 : Integer.parseInt(txtLama.getText().trim());
            double sewa = mobil.hitungBiayaSewa(Math.max(0, lama));
            lblEstimasiSewa.setText(formatRupiah(sewa));
        } catch (NumberFormatException ignored) {
            lblEstimasiSewa.setText("Input angka tidak valid");
        }
    }

    private void prosesInputPenyewaan() {
        try {
            String petugas = txtPetugas.getText().trim();
            String peminjam = txtPeminjam.getText().trim();
            String noWa = txtNoWa.getText().trim();

            if (peminjam.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nama peminjam wajib diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                txtPeminjam.requestFocus();
                return;
            }
            if (noWa.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nomor WhatsApp peminjam wajib diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                txtNoWa.requestFocus();
                return;
            }

            Mobil mobil = getMobilTerpilih();
            String periode = txtTglSewa.getText() + " s/d " + txtTglKembali.getText();
            int lama = Integer.parseInt(txtLama.getText().trim());
            String pathKtp = (fileKtpTerpilih != null) ? fileKtpTerpilih.getAbsolutePath() : "";

            tambahSewaBaru(petugas, peminjam, noWa, pathKtp, mobil, periode, lama);

            txtPeminjam.setText("");
            txtNoWa.setText("");
            fileKtpTerpilih = null;
            lblStatusKtp.setText("Belum ada file");
            lblStatusKtp.setForeground(new Color(148, 163, 184));
            lblStatusKtp.setFont(new Font("Segoe UI", Font.ITALIC, 11));
            updatePilihanMobilDanBiayaSewa();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Lama sewa harus berupa angka!", "Error Input", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void tambahSewaBaru(String petugas, String peminjam, String noWa, String pathKtp, Mobil mobil, String periode, int lama) {
        double sewa = mobil.hitungBiayaSewa(lama);
        boolean adaKtp = (pathKtp != null && !pathKtp.isEmpty());

        daftarPathKtp.add(adaKtp ? pathKtp : "");
        daftarObjekMobil.add(mobil);
        daftarBiayaSewa.add(sewa);

        tableModel.addRow(new Object[]{
            "Disewa",
            peminjam + " (Ptg: " + petugas + ")",
            noWa,
            adaKtp ? "Terlampir" : "-",
            mobil.getNamaMobil(),
            periode + " (" + lama + " hr)",
            formatRupiah(sewa),
            "Rp 0",
            formatRupiah(sewa)
        });

        refreshDropdownPengembalian();
        hitungUlangTotal();
    }

    private void refreshDropdownPengembalian() {
        sedangSyncCombo = true;
        cbTransaksiAktif.removeAllItems();
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            if (tableModel.getValueAt(i, 0).toString().equals("Disewa")) {
                String peminjam = tableModel.getValueAt(i, 1).toString();
                String mobil = tableModel.getValueAt(i, 4).toString();
                cbTransaksiAktif.addItem("Baris #" + (i + 1) + " — " + peminjam + " [" + mobil + "]");
            }
        }
        if (cbTransaksiAktif.getItemCount() == 0) {
            cbTransaksiAktif.addItem("-- Tidak ada mobil yang sedang disewa --");
        }
        sedangSyncCombo = false;
        updatePreviewPengembalian();
    }

    private void pilihTransaksiDiComboKembali(int modelRow) {
        String prefix = "Baris #" + (modelRow + 1) + " —";
        for (int i = 0; i < cbTransaksiAktif.getItemCount(); i++) {
            if (cbTransaksiAktif.getItemAt(i).startsWith(prefix)) {
                cbTransaksiAktif.setSelectedIndex(i);
                pindahTab("KEMBALI");
                break;
            }
        }
    }

    private int getModelRowDariComboKembali() {
        if (cbTransaksiAktif == null || cbTransaksiAktif.getSelectedItem() == null) return -1;
        String item = cbTransaksiAktif.getSelectedItem().toString();
        if (!item.startsWith("Baris #")) return -1;
        try {
            int dashIdx = item.indexOf(" —");
            int nomor = Integer.parseInt(item.substring(7, dashIdx).trim());
            return nomor - 1;
        } catch (Exception e) {
            return -1;
        }
    }

    private void updatePreviewPengembalian() {
        int row = getModelRowDariComboKembali();
        if (row == -1 || row >= tableModel.getRowCount()) {
            lblInfoSewaKembali.setText("-");
            lblInfoBiayaAwal.setText("Rp 0");
            lblEstimasiDendaKembali.setText("Rp 0");
            lblEstimasiTotalAkhir.setText("Rp 0");
            return;
        }

        String mobilNama = tableModel.getValueAt(row, 4).toString();
        String periode = tableModel.getValueAt(row, 5).toString();
        double biayaAwal = daftarBiayaSewa.get(row);
        Mobil mobilObj = daftarObjekMobil.get(row);

        lblInfoSewaKembali.setText(mobilNama + " (" + periode + ")");
        lblInfoBiayaAwal.setText(formatRupiah(biayaAwal));

        try {
            int telat = txtTelatKembali.getText().trim().isEmpty() ? 0 : Integer.parseInt(txtTelatKembali.getText().trim());
            double denda = mobilObj.hitungDenda(Math.max(0, telat));
            lblEstimasiDendaKembali.setText(formatRupiah(denda));
            lblEstimasiTotalAkhir.setText(formatRupiah(biayaAwal + denda));
        } catch (NumberFormatException ignored) {
            lblEstimasiDendaKembali.setText("Angka tidak valid");
        }
    }

    private void prosesPengembalianMobil() {
        int row = getModelRowDariComboKembali();
        if (row == -1 || row >= tableModel.getRowCount()) {
            JOptionPane.showMessageDialog(this, "Tidak ada unit mobil aktif yang sedang disewa untuk dikembalikan!", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        try {
            int telat = Integer.parseInt(txtTelatKembali.getText().trim());
            if (telat < 0) telat = 0;

            Mobil mobilObj = daftarObjekMobil.get(row);
            double biayaAwal = daftarBiayaSewa.get(row);
            double denda = mobilObj.hitungDenda(telat);
            double totalAkhir = biayaAwal + denda;

            tableModel.setValueAt("Selesai", row, 0);
            String periodeLama = tableModel.getValueAt(row, 5).toString();
            tableModel.setValueAt(periodeLama + " • Telat " + telat + " jam", row, 5);
            tableModel.setValueAt(formatRupiah(denda), row, 7);
            tableModel.setValueAt(formatRupiah(totalAkhir), row, 8);

            txtTelatKembali.setText("0");
            refreshDropdownPengembalian();
            hitungUlangTotal();

            JOptionPane.showMessageDialog(this,
                "Pengembalian mobil berhasil diproses!\n" +
                "Denda Keterlambatan : " + formatRupiah(denda) + "\n" +
                "Total Pembayaran    : " + formatRupiah(totalAkhir),
                "Pengembalian Selesai", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Jam keterlambatan harus berupa angka!", "Error Input", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ================= HELPER UI & AKSI TABEL =================
    private void pilihFileKtp() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Pilih Foto KTP Peminjam");
        chooser.setFileFilter(new FileNameExtensionFilter("File Gambar (JPG, JPEG, PNG)", "jpg", "jpeg", "png"));
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            fileKtpTerpilih = chooser.getSelectedFile();
            lblStatusKtp.setText(fileKtpTerpilih.getName());
            lblStatusKtp.setForeground(new Color(52, 211, 153));
            lblStatusKtp.setFont(new Font("Segoe UI", Font.BOLD, 11));
        }
    }

    private void tampilkanFotoKtpTerpilih() {
        int viewRow = table.getSelectedRow();
        if (viewRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris transaksi di tabel terlebih dahulu!", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        String namaPeminjam = tableModel.getValueAt(modelRow, 1).toString();
        String noWa = tableModel.getValueAt(modelRow, 2).toString();
        String pathKtp = daftarPathKtp.get(modelRow);

        if (pathKtp == null || pathKtp.isEmpty() || !new File(pathKtp).exists()) {
            JOptionPane.showMessageDialog(this,
                "Transaksi atas nama " + namaPeminjam + " (" + noWa + ") belum melampirkan file foto KTP.",
                "Foto KTP Tidak Tersedia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        ImageIcon rawIcon = new ImageIcon(pathKtp);
        Image scaled = rawIcon.getImage().getScaledInstance(460, 290, Image.SCALE_SMOOTH);
        JLabel imgLabel = new JLabel(new ImageIcon(scaled));
        imgLabel.setBorder(BorderFactory.createLineBorder(new Color(56, 189, 248), 2));

        JOptionPane.showMessageDialog(this, imgLabel, "Foto KTP — " + namaPeminjam + " (WA: " + noWa + ")", JOptionPane.PLAIN_MESSAGE);
    }

    private void filterTabel() {
        String text = txtCari.getText().trim();
        if (text.isEmpty()) {
            rowSorter.setRowFilter(null);
        } else {
            rowSorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
        }
    }

    private GlassPanel createStatCard(String title, JLabel mainVal, JLabel subVal, Color accent) {
        GlassPanel card = new GlassPanel(new GridLayout(3, 1, 0, 2));
        card.setBorder(new EmptyBorder(10, 16, 10, 16));

        JLabel lblT = new JLabel(title);
        lblT.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblT.setForeground(accent);

        mainVal.setFont(new Font("Segoe UI", Font.BOLD, 19));
        mainVal.setForeground(Color.WHITE);

        subVal.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subVal.setForeground(new Color(148, 163, 184));

        card.add(lblT);
        card.add(mainVal);
        card.add(subVal);
        return card;
    }

    private GlassPanel createClickableCarCard(String title, String harga, String sub, Color accent, int carType) {
        GlassPanel card = new GlassPanel(new BorderLayout(10, 0));
        card.setBorder(new EmptyBorder(9, 14, 9, 12));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JPanel textCol = new JPanel(new GridLayout(3, 1, 0, 2));
        textCol.setOpaque(false);

        JLabel lblT = new JLabel(title);
        lblT.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblT.setForeground(accent);

        JLabel lblH = new JLabel(harga);
        lblH.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblH.setForeground(Color.WHITE);

        JLabel lblS = new JLabel(sub);
        lblS.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lblS.setForeground(new Color(148, 163, 184));

        textCol.add(lblT);
        textCol.add(lblH);
        textCol.add(lblS);

        CarThumbPanel thumb = new CarThumbPanel(carType, 92, 56);

        card.add(textCol, BorderLayout.CENTER);
        card.add(thumb, BorderLayout.EAST);

        MouseAdapter interaction = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                pindahTab("SEWA");
                cbMobil.setSelectedIndex(carType);
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                card.setHovered(true, accent);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.setHovered(false, accent);
            }
        };

        card.addMouseListener(interaction);
        thumb.addMouseListener(interaction);
        return card;
    }

    private void tampilkanZoomFotoMobil() {
        int idx = cbMobil.getSelectedIndex();
        String[] judul = {
            "Toyota Avanza — Rp 100.000 / hari",
            "Toyota Innova — Rp 150.000 / hari",
            "Isuzu Elf — Rp 200.000 / hari"
        };
        CarThumbPanel largeView = new CarThumbPanel(idx, 520, 320);
        JOptionPane.showMessageDialog(this, largeView, judul[idx], JOptionPane.PLAIN_MESSAGE);
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, JComponent field) {
        gbc.gridy = row;
        gbc.weighty = 1.0;
        gbc.gridx = 0;
        gbc.weightx = 0.38;
        JLabel lbl = new JLabel(labelText);
        lbl.setForeground(new Color(226, 232, 240));
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.62;
        panel.add(field, gbc);
    }

    private void styleComboBox(JComboBox<String> combo) {
        combo.setPreferredSize(new Dimension(0, 34));
        combo.setMinimumSize(new Dimension(0, 34));
        combo.setBackground(new Color(15, 23, 42));
        combo.setForeground(Color.WHITE);
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        combo.setBorder(BorderFactory.createLineBorder(new Color(255, 255, 255, 45), 1, true));
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                lbl.setBorder(new EmptyBorder(6, 10, 6, 10));
                lbl.setBackground(isSelected ? new Color(14, 165, 233) : new Color(15, 23, 42));
                lbl.setForeground(Color.WHITE);
                return lbl;
            }
        });
    }

    private JLabel createMutedLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(new Color(148, 163, 184));
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        return lbl;
    }

    private JLabel createValueLabel(String text, Color color, int style) {
        JLabel lbl = new JLabel(text, SwingConstants.RIGHT);
        lbl.setForeground(color);
        lbl.setFont(new Font("Segoe UI", style, 13));
        return lbl;
    }

    private Mobil getMobilTerpilih() {
        int idx = cbMobil.getSelectedIndex();
        if (idx == 0) return new Avanza();
        if (idx == 1) return new innova();
        return new Elf();
    }

    private String formatRupiah(double angka) {
        NumberFormat nf = NumberFormat.getInstance(new Locale("id", "ID"));
        return "Rp " + nf.format((long) angka);
    }

    private void hapusBarisTerpilih() {
        int viewRow = table.getSelectedRow();
        if (viewRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris transaksi di tabel terlebih dahulu!", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        tableModel.removeRow(modelRow);
        daftarPathKtp.remove(modelRow);
        daftarObjekMobil.remove(modelRow);
        daftarBiayaSewa.remove(modelRow);
        refreshDropdownPengembalian();
        hitungUlangTotal();
    }

    private void tampilkanStrukTerpilih() {
        int viewRow = table.getSelectedRow();
        if (viewRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih salah satu baris di tabel untuk melihat struk!", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int row = table.convertRowIndexToModel(viewRow);
        String struk = "========================================\n"
                     + "          STRUK RENTAL MOBIL            \n"
                     + "========================================\n"
                     + "Status      : " + tableModel.getValueAt(row, 0) + "\n"
                     + "Peminjam    : " + tableModel.getValueAt(row, 1) + "\n"
                     + "No. WA      : " + tableModel.getValueAt(row, 2) + "\n"
                     + "Status KTP  : " + tableModel.getValueAt(row, 3) + "\n"
                     + "Unit Mobil  : " + tableModel.getValueAt(row, 4) + "\n"
                     + "Periode     : " + tableModel.getValueAt(row, 5) + "\n"
                     + "Biaya Sewa  : " + tableModel.getValueAt(row, 6) + "\n"
                     + "Denda Telat : " + tableModel.getValueAt(row, 7) + "\n"
                     + "----------------------------------------\n"
                     + "TOTAL BAYAR : " + tableModel.getValueAt(row, 8) + "\n"
                     + "========================================\n"
                     + "Admin: Fatino Aziiz Fadhilah (2503040037)";

        JTextArea area = new JTextArea(struk);
        area.setFont(new Font("Consolas", Font.PLAIN, 13));
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Struk Transaksi", JOptionPane.PLAIN_MESSAGE);
    }

    private void hitungUlangTotal() {
        grandTotal = 0;
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String val = tableModel.getValueAt(i, 8).toString().replace("Rp ", "").replace(".", "");
            grandTotal += Double.parseDouble(val);
        }
        lblTotalPendapatan.setText(formatRupiah(grandTotal));
        lblTotalTransaksi.setText(tableModel.getRowCount() + " Transaksi • Denda Rp 50.000/jam");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new DashboardRentalGlass().setVisible(true));
    }
}