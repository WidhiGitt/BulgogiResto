package restoran;

import java.awt.*;
import java.awt.event.*;
import java.awt.print.*;
import java.sql.*;
import java.text.NumberFormat;
import java.util.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class FrmCashier extends javax.swing.JFrame {

    private int loggedUserId;
    private String loggedUsername;
    private DefaultTableModel orderModel;
    private double totalHarga = 0;
    private int currentOrderId = -1;
    private int selectedTableId = -1;
    private String selectedTableNum = "";
    private java.util.List<JButton> menuButtons = new ArrayList<>();
    private java.util.List<JLabel> menuLabels = new ArrayList<>();
    private NumberFormat rupiahFormat = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

    // ===== POS Tab Components =====
    private JTabbedPane mainTab;
    private JPanel posPanel, ordersPanel, reportsPanel;
    private JScrollPane menuScrollPane, orderScrollPane;
    private JPanel menuGridPanel;
    private JTable orderTable;
    private JLabel lblTotal, lblBalance, lblTableInfo, lblCashierName;
    private JTextField txtCash, txtSearch;
    private JButton btnPay, btnPrint, btnClear, btnRemoveItem;
    private JComboBox<String> cmbTable;
    private JComboBox<String> cmbOrderType;

    // ===== Orders Tab Components =====
    private JTabbedPane ordersSubTab;
    private JTable activeOrdersTable, doneOrdersTable;
    private DefaultTableModel activeOrdersModel, doneOrdersModel;
    private JButton btnDone, btnRefreshOrders;

    // ===== Reports Tab Components =====
    private JTable reportsTable;
    private DefaultTableModel reportsModel;
    private JLabel lblTotalRevenue, lblTotalOrders;
    private JButton btnRefreshReports;
    private JComboBox<String> cmbReportPeriod;

    public FrmCashier(int id_user, String username) {
        this.loggedUserId = id_user;
        this.loggedUsername = username;
        initCustomComponents();
        loadMenuButtons();
        loadTableCombo();
        loadActiveOrders();
        loadReports();
        setTitle("Bulgogi Resto - Kasir (" + username + ")");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    public FrmCashier() {
        this(0, "Cashier");
    }

    private void initCustomComponents() {
        mainTab = new JTabbedPane();
        mainTab.setFont(new Font("Tahoma", Font.BOLD, 16));

        // ========== POS PANEL ==========
        posPanel = new JPanel(new BorderLayout(10, 10));
        posPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top bar
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        topBar.setBackground(new Color(200, 30, 30));
        
        // Tambahkan kode tombol logout ini:
        JButton btnLogout = new JButton("Logout");
        btnLogout.setBackground(Color.BLACK);
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFont(new Font("Tahoma", Font.BOLD, 12));
        btnLogout.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, 
                "Apakah anda yakin ingin logout?", "Konfirmasi Logout", 
                JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                new FrmLogin().setVisible(true); // Memanggil kembali frame login
                this.dispose(); // Menutup frame kasir
            }
        });
        
        lblCashierName = new JLabel("Kasir: " + loggedUsername);
        lblCashierName.setForeground(Color.WHITE);
        lblCashierName.setFont(new Font("Tahoma", Font.BOLD, 14));
        
        // Tambahkan Label & ComboBox untuk Order Type
        JLabel lblType = new JLabel("  Tipe:");
        lblType.setForeground(Color.WHITE);
        lblType.setFont(new Font("Tahoma", Font.BOLD, 14));
        cmbOrderType = new JComboBox<>(new String[] { "Dine In", "Take Away" });
        cmbOrderType.setFont(new Font("Tahoma", Font.PLAIN, 13));

        JLabel lblTable = new JLabel("  Meja:");
        lblTable.setForeground(Color.WHITE);
        lblTable.setFont(new Font("Tahoma", Font.BOLD, 14));
        cmbTable = new JComboBox<>();
        cmbTable.setFont(new Font("Tahoma", Font.PLAIN, 13));
        
        lblTableInfo = new JLabel("Dine In"); // Default awal
        lblTableInfo.setForeground(Color.YELLOW);
        lblTableInfo.setFont(new Font("Tahoma", Font.BOLD, 13));

        JLabel lblSearch = new JLabel("  Cari Menu:");
        lblSearch.setForeground(Color.WHITE);
        lblSearch.setFont(new Font("Tahoma", Font.BOLD, 14));
        txtSearch = new JTextField(15);
        
        JButton btnSearch = new JButton("🔍");
        btnSearch.addActionListener(e -> filterMenu(txtSearch.getText()));

        // Tambah komponen ke topBar (URUTAN BARU)
        topBar.add(lblCashierName);
        topBar.add(lblType);
        topBar.add(cmbOrderType); // ComboBox Tipe dulu
        topBar.add(lblTable);
        topBar.add(cmbTable);     // Baru Meja
        topBar.add(lblTableInfo);
        topBar.add(lblSearch);
        topBar.add(txtSearch);
        topBar.add(btnSearch);
        topBar.add(new JLabel("   ")); // Spasi pemisah
        topBar.add(btnLogout);

        // ACTION LISTENER MEJA
        cmbTable.addActionListener(e -> {
            if (cmbTable.getSelectedItem() != null) {
                String sel = cmbTable.getSelectedItem().toString();
                if (!sel.equals("-- Pilih Meja --")) {
                    selectedTableNum = sel;
                    lblTableInfo.setText("Meja: " + sel);
                    loadTableId(sel);
                }
            }
        }); // Tutup listener cmbTable di sini

        // ACTION LISTENER ORDER TYPE (Sudah diperbaiki posisinya)
        cmbOrderType.addActionListener(e -> {
            String type = cmbOrderType.getSelectedItem().toString();
            if (type.equals("Take Away")) {
                cmbTable.setSelectedIndex(0); 
                cmbTable.setEnabled(false);
                selectedTableId = 0; // Gunakan 0 atau -1 tergantung setting DB-mu
                lblTableInfo.setText("Take Away");
            } else {
                cmbTable.setEnabled(true);
                lblTableInfo.setText("Dine In");
            }
        });
        
        // Left: Menu Grid
        menuGridPanel = new JPanel(new GridLayout(0, 3, 8, 8));
        menuGridPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        menuScrollPane = new JScrollPane(menuGridPanel);
        menuScrollPane.setPreferredSize(new Dimension(520, 500));
        menuScrollPane.setBorder(BorderFactory.createTitledBorder("Menu"));

        // Right: Order table + payment
        JPanel rightPanel = new JPanel(new BorderLayout(5, 5));
        rightPanel.setPreferredSize(new Dimension(480, 500));

        orderModel = new DefaultTableModel(new String[]{"ID", "Nama Menu", "Qty", "Harga", "Subtotal"}, 0) {
            public boolean isCellEditable(int row, int col) { return col == 2; }
        };
        orderTable = new JTable(orderModel);
        orderTable.setFont(new Font("Tahoma", Font.PLAIN, 13));
        orderTable.setRowHeight(28);
        orderTable.getColumnModel().getColumn(0).setMaxWidth(0);
        orderTable.getColumnModel().getColumn(0).setMinWidth(0);
        orderTable.getTableHeader().setFont(new Font("Tahoma", Font.BOLD, 13));
        orderScrollPane = new JScrollPane(orderTable);
        orderScrollPane.setBorder(BorderFactory.createTitledBorder("Pesanan"));

        // Qty edit listener
        orderModel.addTableModelListener(e -> {
            if (e.getColumn() == 2 && e.getType() == javax.swing.event.TableModelEvent.UPDATE) {
                int row = e.getFirstRow();
                try {
                    int qty = Integer.parseInt(orderModel.getValueAt(row, 2).toString());
                    if (qty <= 0) {
                        orderModel.removeRow(row);
                    } else {
                        double price = Double.parseDouble(orderModel.getValueAt(row, 3).toString().replaceAll("[^0-9.]", ""));
                        orderModel.setValueAt(rupiahFormat.format(price * qty), row, 4);
                    }
                    recalcTotal();
                } catch (NumberFormatException ex) { }
            }
        });

        // Payment panel
        JPanel payPanel = new JPanel(new GridBagLayout());
        payPanel.setBackground(new Color(200, 30, 30));
        payPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lTotal = new JLabel("Total   :");
        lTotal.setForeground(Color.WHITE); lTotal.setFont(new Font("Tahoma", Font.BOLD, 16));
        lblTotal = new JLabel("Rp 0");
        lblTotal.setForeground(Color.WHITE); lblTotal.setFont(new Font("Tahoma", Font.BOLD, 16));

        JLabel lCash = new JLabel("Cash    :");
        lCash.setForeground(Color.WHITE); lCash.setFont(new Font("Tahoma", Font.BOLD, 16));
        txtCash = new JTextField("0");
        txtCash.setFont(new Font("Tahoma", Font.BOLD, 16));

        JLabel lBalance = new JLabel("Kembalian:");
        lBalance.setForeground(Color.WHITE); lBalance.setFont(new Font("Tahoma", Font.BOLD, 16));
        lblBalance = new JLabel("Rp 0");
        lblBalance.setForeground(Color.YELLOW); lblBalance.setFont(new Font("Tahoma", Font.BOLD, 16));

        btnPay = new JButton("PAY");
        btnPay.setBackground(Color.WHITE); btnPay.setForeground(new Color(200, 30, 30));
        btnPay.setFont(new Font("Tahoma", Font.BOLD, 18));
        btnPrint = new JButton("PRINT");
        btnPrint.setBackground(Color.WHITE); btnPrint.setForeground(new Color(200, 30, 30));
        btnPrint.setFont(new Font("Tahoma", Font.BOLD, 18));
        btnClear = new JButton("CLEAR");
        btnClear.setBackground(new Color(100, 0, 0)); btnClear.setForeground(Color.WHITE);
        btnClear.setFont(new Font("Tahoma", Font.BOLD, 14));
        btnRemoveItem = new JButton("HAPUS ITEM");
        btnRemoveItem.setBackground(new Color(150, 0, 0)); btnRemoveItem.setForeground(Color.WHITE);
        btnRemoveItem.setFont(new Font("Tahoma", Font.BOLD, 13));

        txtCash.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) { calcBalance(); }
        });

        btnPay.addActionListener(e -> processPayment());
        btnPrint.addActionListener(e -> printReceipt());
        btnClear.addActionListener(e -> clearOrder());
        btnRemoveItem.addActionListener(e -> removeSelectedItem());

        gbc.gridx=0; gbc.gridy=0; payPanel.add(lTotal, gbc);
        gbc.gridx=1; payPanel.add(lblTotal, gbc);
        gbc.gridx=0; gbc.gridy=1; payPanel.add(lCash, gbc);
        gbc.gridx=1; payPanel.add(txtCash, gbc);
        gbc.gridx=0; gbc.gridy=2; payPanel.add(lBalance, gbc);
        gbc.gridx=1; payPanel.add(lblBalance, gbc);
        gbc.gridx=0; gbc.gridy=3; gbc.gridwidth=2; payPanel.add(btnPay, gbc);
        gbc.gridy=4; payPanel.add(btnPrint, gbc);
        gbc.gridy=5; payPanel.add(btnRemoveItem, gbc);
        gbc.gridy=6; payPanel.add(btnClear, gbc);

        rightPanel.add(orderScrollPane, BorderLayout.CENTER);
        rightPanel.add(payPanel, BorderLayout.SOUTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, menuScrollPane, rightPanel);
        splitPane.setDividerLocation(550);
        splitPane.setResizeWeight(0.55);

        posPanel.add(topBar, BorderLayout.NORTH);
        posPanel.add(splitPane, BorderLayout.CENTER);

        // ========== ORDERS PANEL ==========
        ordersPanel = new JPanel(new BorderLayout(5, 5));
        ordersPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        ordersSubTab = new JTabbedPane();
        ordersSubTab.setFont(new Font("Tahoma", Font.BOLD, 14));

        activeOrdersModel = new DefaultTableModel(new String[]{"Order ID","No. Meja","Items","Total","Status","Waktu"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        activeOrdersTable = new JTable(activeOrdersModel);
        activeOrdersTable.setFont(new Font("Tahoma", Font.PLAIN, 13));
        activeOrdersTable.setRowHeight(28);
        activeOrdersTable.getTableHeader().setFont(new Font("Tahoma", Font.BOLD, 13));

        doneOrdersModel = new DefaultTableModel(new String[]{"Order ID","No. Meja","Items","Total","Status","Waktu"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        doneOrdersTable = new JTable(doneOrdersModel);
        doneOrdersTable.setFont(new Font("Tahoma", Font.PLAIN, 13));
        doneOrdersTable.setRowHeight(28);
        doneOrdersTable.getTableHeader().setFont(new Font("Tahoma", Font.BOLD, 13));

        JPanel activePanel = new JPanel(new BorderLayout(5, 5));
        JPanel activeBtns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnDone = new JButton("✔ Tandai DONE");
        btnDone.setBackground(new Color(0, 150, 0)); btnDone.setForeground(Color.WHITE);
        btnDone.setFont(new Font("Tahoma", Font.BOLD, 14));
        btnRefreshOrders = new JButton("🔄 Refresh");
        btnRefreshOrders.setFont(new Font("Tahoma", Font.BOLD, 14));
        activeBtns.add(btnDone);
        activeBtns.add(btnRefreshOrders);
        activePanel.add(new JScrollPane(activeOrdersTable), BorderLayout.CENTER);
        activePanel.add(activeBtns, BorderLayout.SOUTH);

        btnDone.addActionListener(e -> markOrderDone());
        btnRefreshOrders.addActionListener(e -> loadActiveOrders());

        ordersSubTab.addTab("🍳 Active Orders", activePanel);
        ordersSubTab.addTab("✅ Done", new JScrollPane(doneOrdersTable));
        ordersPanel.add(ordersSubTab, BorderLayout.CENTER);

        // ========== REPORTS PANEL ==========
        reportsPanel = new JPanel(new BorderLayout(5, 5));
        reportsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel rTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        cmbReportPeriod = new JComboBox<>(new String[]{"Hari Ini", "7 Hari Terakhir", "Bulan Ini", "Semua"});
        cmbReportPeriod.setFont(new Font("Tahoma", Font.PLAIN, 13));
        btnRefreshReports = new JButton("🔄 Tampilkan");
        btnRefreshReports.setFont(new Font("Tahoma", Font.BOLD, 13));
        lblTotalRevenue = new JLabel("Total Revenue: Rp 0");
        lblTotalRevenue.setFont(new Font("Tahoma", Font.BOLD, 16));
        lblTotalRevenue.setForeground(new Color(0, 120, 0));
        lblTotalOrders = new JLabel("  |  Total Order: 0");
        lblTotalOrders.setFont(new Font("Tahoma", Font.BOLD, 16));
        rTop.add(new JLabel("Periode:"));
        rTop.add(cmbReportPeriod);
        rTop.add(btnRefreshReports);
        rTop.add(lblTotalRevenue);
        rTop.add(lblTotalOrders);

        reportsModel = new DefaultTableModel(new String[]{"Order ID","Tanggal","No. Meja","Kasir","Total","Metode Bayar","Status"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        reportsTable = new JTable(reportsModel);
        reportsTable.setFont(new Font("Tahoma", Font.PLAIN, 13));
        reportsTable.setRowHeight(26);
        reportsTable.getTableHeader().setFont(new Font("Tahoma", Font.BOLD, 13));

        btnRefreshReports.addActionListener(e -> loadReports());

        reportsPanel.add(rTop, BorderLayout.NORTH);
        reportsPanel.add(new JScrollPane(reportsTable), BorderLayout.CENTER);

        // Add tabs
        mainTab.addTab("🛒 POS", posPanel);
        mainTab.addTab("📋 Orders", ordersPanel);
        mainTab.addTab("📊 Laporan", reportsPanel);

        mainTab.addChangeListener(e -> {
            if (mainTab.getSelectedIndex() == 1) loadActiveOrders();
            if (mainTab.getSelectedIndex() == 2) loadReports();
        });

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(mainTab, BorderLayout.CENTER);
    }

    private void loadMenuButtons() {
        menuGridPanel.removeAll();
        menuButtons.clear();
        menuLabels.clear();
        try {
            Connection conn = Koneksi.koneksiDb();
            ResultSet rs = conn.createStatement().executeQuery(
                "SELECT id_menu, nameofmenu, price, img FROM menu WHERE is_available=1 ORDER BY nameofmenu");
            while (rs.next()) {
                int menuId = rs.getInt("id_menu");
                String name = rs.getString("nameofmenu");
                double price = rs.getDouble("price");
                String imgPath = rs.getString("img");

                JPanel card = new JPanel(new BorderLayout(3, 3));
                card.setBorder(BorderFactory.createLineBorder(new Color(200, 30, 30), 1));
                card.setBackground(Color.WHITE);

                JButton btnImg = new JButton();
                btnImg.setPreferredSize(new Dimension(140, 120));
                btnImg.setBorderPainted(false);
                btnImg.setFocusPainted(false);
                btnImg.setCursor(new Cursor(Cursor.HAND_CURSOR));
                btnImg.setBackground(new Color(245, 245, 245));

                // Load image
                if (imgPath != null && !imgPath.isEmpty()) {
                    try {
                        java.net.URL imgUrl = getClass().getResource(imgPath);
                        if (imgUrl != null) {
                            ImageIcon icon = new ImageIcon(imgUrl);
                            Image img = icon.getImage().getScaledInstance(130, 110, Image.SCALE_SMOOTH);
                            btnImg.setIcon(new ImageIcon(img));
                        } else {
                            btnImg.setText("🍽");
                            btnImg.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
                        }
                    } catch (Exception ex) {
                        btnImg.setText("🍽");
                        btnImg.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
                    }
                } else {
                    btnImg.setText("🍽");
                    btnImg.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
                }

                JLabel lblName = new JLabel("<html><center>" + name + "<br><font color='red'>" + rupiahFormat.format(price) + "</font></center></html>");
                lblName.setHorizontalAlignment(SwingConstants.CENTER);
                lblName.setFont(new Font("Tahoma", Font.BOLD, 11));

                final int fId = menuId;
                final String fName = name;
                final double fPrice = price;
                ActionListener addToOrder = e -> addToOrder(fId, fName, fPrice);
                btnImg.addActionListener(addToOrder);
                lblName.addMouseListener(new MouseAdapter() {
                    public void mouseClicked(MouseEvent e) { addToOrder(fId, fName, fPrice); }
                    public void mouseEntered(MouseEvent e) { card.setBackground(new Color(255, 230, 230)); }
                    public void mouseExited(MouseEvent e) { card.setBackground(Color.WHITE); }
                });

                menuButtons.add(btnImg);
                menuLabels.add(lblName);

                card.add(btnImg, BorderLayout.CENTER);
                card.add(lblName, BorderLayout.SOUTH);
                menuGridPanel.add(card);
            }
            rs.close();
            conn.close();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal load menu: " + ex.getMessage());
        }
        menuGridPanel.revalidate();
        menuGridPanel.repaint();
    }

    private void filterMenu(String keyword) {
        menuGridPanel.removeAll();
        Component[] comps = menuGridPanel.getComponents();
        try {
            Connection conn = Koneksi.koneksiDb();
            ResultSet rs = conn.createStatement().executeQuery(
                "SELECT id_menu, nameofmenu, price, img FROM menu WHERE is_available=1 AND nameofmenu LIKE '%" + keyword + "%' ORDER BY nameofmenu");
            while (rs.next()) {
                int menuId = rs.getInt("id_menu");
                String name = rs.getString("nameofmenu");
                double price = rs.getDouble("price");

                JPanel card = new JPanel(new BorderLayout(3, 3));
                card.setBorder(BorderFactory.createLineBorder(new Color(200, 30, 30), 1));
                card.setBackground(Color.WHITE);

                JButton btnImg = new JButton("🍽");
                btnImg.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
                btnImg.setPreferredSize(new Dimension(140, 120));
                btnImg.setBorderPainted(false);
                btnImg.setFocusPainted(false);
                btnImg.setCursor(new Cursor(Cursor.HAND_CURSOR));
                btnImg.setBackground(new Color(245, 245, 245));

                JLabel lblName = new JLabel("<html><center>" + name + "<br><font color='red'>" + rupiahFormat.format(price) + "</font></center></html>");
                lblName.setHorizontalAlignment(SwingConstants.CENTER);
                lblName.setFont(new Font("Tahoma", Font.BOLD, 11));

                final int fId = menuId;
                final String fName = name;
                final double fPrice = price;
                btnImg.addActionListener(e -> addToOrder(fId, fName, fPrice));

                card.add(btnImg, BorderLayout.CENTER);
                card.add(lblName, BorderLayout.SOUTH);
                menuGridPanel.add(card);
            }
            rs.close(); conn.close();
        } catch (SQLException ex) { }
        menuGridPanel.revalidate();
        menuGridPanel.repaint();
    }

    private void loadTableCombo() {
        cmbTable.removeAllItems();
        cmbTable.addItem("-- Pilih Meja --");
        try {
            Connection conn = Koneksi.koneksiDb();
            // Ambil data table_number, capacity, dan status_table
            ResultSet rs = conn.createStatement().executeQuery(
                "SELECT id_table, table_number, capacity, status_table FROM tables ORDER BY table_number"
            );

            while (rs.next()) {
                int nomor = rs.getInt("table_number");
                int kapasitas = rs.getInt("capacity");
                String status = rs.getString("status_table");

                // Format tampilan: Meja 1 (4) [Occupied]
                String itemTampilan = "Meja " + nomor + " (" + kapasitas + ")";

                if (!status.equalsIgnoreCase("available")) {
                    itemTampilan += " [Occupied]";
                }

                cmbTable.addItem(itemTampilan);
            }
            rs.close(); 
            conn.close();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void loadTableId(String tableStr) {
        try {
            // Jika pilihannya masih "-- Pilih Meja --", langsung reset
            if (tableStr == null || tableStr.startsWith("-")) {
                selectedTableId = -1;
                return;
            }

            // Ambil angka saja yang ada di depan kurung
            // Contoh: "Meja 1 (4)" -> kita ambil "1"
            String numStr = tableStr.replace("Meja", "").trim().split(" ")[0];

            int num = Integer.parseInt(numStr);
            Connection conn = Koneksi.koneksiDb();

            // PASTIKAN: Nama kolom di DB adalah 'id_table' dan 'table_number'
            PreparedStatement pst = conn.prepareStatement("SELECT id_table FROM tables WHERE table_number=?");
            pst.setInt(1, num);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                selectedTableId = rs.getInt("id_table"); 
                System.out.println("Meja terdeteksi: ID " + selectedTableId); // Untuk cek di console
            } else {
                selectedTableId = -1;
            }

            rs.close(); 
            pst.close(); 
            conn.close();
        } catch (Exception ex) {
            ex.printStackTrace(); // Agar kamu bisa lihat error aslinya di log
            selectedTableId = -1;
        }
    }

    private void addToOrder(int menuId, String name, double price) {
        for (int i = 0; i < orderModel.getRowCount(); i++) {
            if ((int) orderModel.getValueAt(i, 0) == menuId) {
                int qty = Integer.parseInt(orderModel.getValueAt(i, 2).toString()) + 1;
                orderModel.setValueAt(qty, i, 2);
                orderModel.setValueAt(rupiahFormat.format(price * qty), i, 4);
                recalcTotal();
                return;
            }
        }
        orderModel.addRow(new Object[]{menuId, name, 1, rupiahFormat.format(price), rupiahFormat.format(price)});
        recalcTotal();
    }

    private void recalcTotal() {
        totalHarga = 0;
        for (int i = 0; i < orderModel.getRowCount(); i++) {
            try {
                // AMBIL HARGA DARI KOLOM 3 (Harga Satuan)
                // Kita bersihkan dulu format Rp-nya, tapi abaikan 2 angka nol di belakang koma
                String priceText = orderModel.getValueAt(i, 3).toString().replaceAll("[^0-9]", "");

                // Jika menggunakan format Rp28.000,00 (ada ,00 di belakang), 
                // kita harus bagi 100 agar kembali ke angka asli 28000
                double price = Double.parseDouble(priceText);
                if (priceText.endsWith("00")) {
                    price = price / 100;
                }

                // Ambil Qty dari kolom 2
                int qty = Integer.parseInt(orderModel.getValueAt(i, 2).toString());

                // Tambahkan ke total
                totalHarga += (price * qty);

            } catch (Exception ex) {
                System.err.println("Error hitung baris ke-" + i + ": " + ex.getMessage());
            }
        }
    // Update tampilan label dengan format rupiah yang benar
    lblTotal.setText(rupiahFormat.format(totalHarga));
    calcBalance();
}

    private void calcBalance() {
        try {
            // Ambil input cash, jika kosong atau bukan angka maka anggap 0
            String cashText = txtCash.getText().replaceAll("[^0-9]", "");
            double cash = cashText.isEmpty() ? 0 : Double.parseDouble(cashText);

            // LOGIKA BARU: Jika belum ada uang masuk, kembalian tetap Rp 0
            if (cash <= 0) {
                lblBalance.setText("Rp 0");
                lblBalance.setForeground(Color.WHITE); // Sesuai permintaanmu jadi putih
                return;
            }

            double balance = cash - totalHarga;
            lblBalance.setText(rupiahFormat.format(balance));

            // Atur warna putih (sebelumnya merah/kuning)
            lblBalance.setForeground(Color.WHITE); 

        } catch (Exception ex) {
            lblBalance.setText("Rp 0");
        }
    }

    private void removeSelectedItem() {
        int row = orderTable.getSelectedRow();
        if (row >= 0) {
            orderModel.removeRow(row);
            recalcTotal();
        } else {
            JOptionPane.showMessageDialog(this, "Pilih item yang ingin dihapus!", "Info", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void clearOrder() {
        int confirm = JOptionPane.showConfirmDialog(this, "Yakin ingin hapus semua pesanan?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            orderModel.setRowCount(0);
            totalHarga = 0;
            lblTotal.setText("Rp 0");
            lblBalance.setText("Rp 0");
            txtCash.setText("0");
            currentOrderId = -1;
        }
    }

    private void processPayment() {
    // 1. Ambil tipe order dari combobox
    String orderType = cmbOrderType.getSelectedItem().toString();

    // 2. Validasi Pesanan Kosong
    if (orderModel.getRowCount() == 0) {
        JOptionPane.showMessageDialog(this, "Pesanan masih kosong!", "Peringatan", JOptionPane.WARNING_MESSAGE);
        return;
    }

    // 3. Munculkan Pilihan Metode Pembayaran
    Object[] options = {"Cash", "QRIS"};
    int choice = JOptionPane.showOptionDialog(this, 
            "Pilih Metode Pembayaran:", 
            "Konfirmasi Pembayaran",
            JOptionPane.DEFAULT_OPTION, 
            JOptionPane.QUESTION_MESSAGE, 
            null, options, options[0]);

    if (choice == -1) return; // User membatalkan pilihan
    
    String method = options[choice].toString();
    double cash = 0;

    // 4. Logika Validasi Pembayaran (Cash vs QRIS)
    if (method.equals("Cash")) {
        try {
            cash = Double.parseDouble(txtCash.getText().replaceAll("[^0-9]", ""));
        } catch (Exception ex) { 
            cash = 0;
        }

        if (cash < totalHarga) {
            JOptionPane.showMessageDialog(this, "Uang cash tidak mencukupi!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
    } else {
        // Jika QRIS, otomatis dianggap uang pas
        cash = totalHarga;
        txtCash.setText(String.valueOf((int)totalHarga));
    }
    
    // 5. Validasi Meja (Hanya jika Dine In)
    if (orderType.equals("Dine In")) {
        if (selectedTableId == -1 || cmbTable.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(this, "Untuk Dine In, silakan pilih meja terlebih dahulu!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
    }

    // 6. Proses Database
    try {
        Connection conn = Koneksi.koneksiDb();
        conn.setAutoCommit(false); // Transaksi dimulai

        // A. INSERT ORDER
        String sqlOrder = "INSERT INTO orders (id_table, id_user, notes, order_status, total_price, order_type, created_at) VALUES (?, ?, ?, ?, ?, ?, NOW())";
        PreparedStatement pstOrder = conn.prepareStatement(sqlOrder, Statement.RETURN_GENERATED_KEYS);

        if (orderType.equals("Take Away")) {
            pstOrder.setNull(1, java.sql.Types.INTEGER);
        } else {
            pstOrder.setInt(1, selectedTableId);
        }

        pstOrder.setInt(2, loggedUserId == 0 ? 1 : loggedUserId); 
        pstOrder.setString(3, ""); 
        pstOrder.setString(4, "pending");
        pstOrder.setDouble(5, totalHarga);
        pstOrder.setString(6, orderType);

        // EXECUTE SEKALI SAJA
        int affectedRows = pstOrder.executeUpdate();
        System.out.println("Orders inserted rows: " + affectedRows);

        // AMBIL GENERATED KEY SETELAH EXECUTE
        ResultSet generatedKeys = pstOrder.getGeneratedKeys();
        if (generatedKeys.next()) {
            currentOrderId = generatedKeys.getInt(1);
            System.out.println("Generated Order ID: " + currentOrderId);
        } else {
            throw new SQLException("Gagal mendapatkan ID Order.");
        }

        // C. INSERT ORDER ITEMS
        PreparedStatement pstItem = conn.prepareStatement(
            "INSERT INTO orderitems (id_order, id_menu, quantity, price) VALUES (?,?,?,?)");

        for (int i = 0; i < orderModel.getRowCount(); i++) {
            int menuId = (int) orderModel.getValueAt(i, 0);
            int qty = Integer.parseInt(orderModel.getValueAt(i, 2).toString());
            String priceStr = orderModel.getValueAt(i, 3).toString().replaceAll("[^0-9]", "");
            double rawPrice = Double.parseDouble(priceStr);

            if (orderModel.getValueAt(i, 3).toString().contains(",")) {
                rawPrice = rawPrice / 100;
            }

            pstItem.setInt(1, currentOrderId);
            pstItem.setInt(2, menuId);
            pstItem.setInt(3, qty);
            pstItem.setDouble(4, rawPrice);
            pstItem.addBatch();
        }

        pstItem.executeBatch();

        // D. INSERT PAYMENT (Gunakan variabel 'method')
        String sqlPay = "INSERT INTO payments (id_order, amount_paid, change_given, payment_method, payment_status, paid_at) VALUES (?, ?, ?, ?, ?, NOW())";
        PreparedStatement pstPay = conn.prepareStatement(sqlPay);
        pstPay.setInt(1, currentOrderId);
        pstPay.setDouble(2, cash);
        pstPay.setDouble(3, cash - totalHarga);
        pstPay.setString(4, method); // Mengikuti pilihan Cash/QRIS
        pstPay.setString(5, "Completed");
        pstPay.executeUpdate();

        // E. UPDATE TABLE STATUS
        if (orderType.equals("Dine In")) {
            PreparedStatement pstTable = conn.prepareStatement("UPDATE tables SET status_table='occupied' WHERE id_table=?");
            pstTable.setInt(1, selectedTableId);
            pstTable.executeUpdate();
        }

        conn.commit(); // Simpan permanen
        conn.setAutoCommit(true);
        conn.close();

        JOptionPane.showMessageDialog(this, "Pembayaran " + method + " Berhasil!\nKembalian: " + rupiahFormat.format(cash - totalHarga));

        // 7. CETAK STRUK & RESET
        int printNow = JOptionPane.showConfirmDialog(this, "Cetak struk sekarang?", "Print", JOptionPane.YES_NO_OPTION);
        if (printNow == JOptionPane.YES_OPTION) {
            printReceipt();
        } else {
            clearOrderAfterPayment();
        }

    } catch (SQLException ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Gagal menyimpan order: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}

    // Pastikan fungsi ini tersedia di bawahnya
    private void clearOrderAfterPayment() {
        orderModel.setRowCount(0);
        totalHarga = 0;
        lblTotal.setText("Rp 0");
        lblBalance.setText("Rp 0");
        txtCash.setText("0");
        currentOrderId = -1;
        cmbOrderType.setSelectedIndex(0); // Reset ke Dine In
        cmbTable.setEnabled(true);
        loadTableCombo();
    }

    private void printReceipt() {
        if (currentOrderId == -1 && orderModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Belum ada transaksi!", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("================================\n");
        sb.append("        BULGOGI RESTO           \n");
        sb.append("================================\n");
        sb.append("Kasir  : ").append(loggedUsername).append("\n");
        sb.append("Meja   : ").append(selectedTableNum).append("\n");
        sb.append("Waktu  : ").append(new java.util.Date()).append("\n");
        sb.append("Order# : ").append(currentOrderId).append("\n");
        sb.append("Tipe   : ").append(cmbOrderType.getSelectedItem().toString()).append("\n");
        if (cmbOrderType.getSelectedItem().toString().equals("Dine In")) {
            sb.append("Meja   : ").append(cmbTable.getSelectedItem().toString()).append("\n");
        }
        sb.append("--------------------------------\n");
        for (int i = 0; i < orderModel.getRowCount(); i++) {
            String name = orderModel.getValueAt(i, 1).toString();
            String qty = orderModel.getValueAt(i, 2).toString();
            String subtotal = orderModel.getValueAt(i, 4).toString();
            sb.append(String.format("%-18s x%s\n  %s\n", name, qty, subtotal));
        }
        sb.append("--------------------------------\n");
        sb.append("TOTAL  : ").append(rupiahFormat.format(totalHarga)).append("\n");
        try {
            double cash = Double.parseDouble(txtCash.getText().replaceAll("[^0-9]", ""));
            sb.append("CASH   : ").append(rupiahFormat.format(cash)).append("\n");
            sb.append("KEMBALIAN: ").append(rupiahFormat.format(cash - totalHarga)).append("\n");
        } catch (Exception ex) { }
        sb.append("================================\n");
        sb.append("   Terima Kasih Sudah Makan!   \n");
        sb.append("================================\n");

        // Show print dialog
        JTextArea ta = new JTextArea(sb.toString());
        ta.setFont(new Font("Monospaced", Font.PLAIN, 12));
        ta.setEditable(false);
        JScrollPane sp = new JScrollPane(ta);
        sp.setPreferredSize(new Dimension(400, 450));

        int opt = JOptionPane.showConfirmDialog(this, sp, "Preview Struk - Order #" + currentOrderId,
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (opt == JOptionPane.OK_OPTION) {
            PrinterJob pj = PrinterJob.getPrinterJob();
            pj.setJobName("Struk Bulgogi Resto");
            pj.setPrintable((graphics, pf, pageIndex) -> {
                if (pageIndex > 0) return Printable.NO_SUCH_PAGE;
                Graphics2D g2 = (Graphics2D) graphics;
                g2.setFont(new Font("Monospaced", Font.PLAIN, 10));
                String[] lines = sb.toString().split("\n");
                int y = (int) pf.getImageableY() + 15;
                for (String line : lines) {
                    g2.drawString(line, (int) pf.getImageableX(), y);
                    y += 14;
                }
                return Printable.PAGE_EXISTS;
            });
            if (pj.printDialog()) {
                try { pj.print(); } catch (PrinterException ex) {
                    JOptionPane.showMessageDialog(this, "Gagal print: " + ex.getMessage());
                }
            }
        }

        // After printing, notify kitchen and clear
        if (currentOrderId != -1) {
            try {
                Connection conn = Koneksi.koneksiDb();
                PreparedStatement pst = conn.prepareStatement("UPDATE orders SET order_status='preparing' WHERE id_order=?");
                pst.setInt(1, currentOrderId);
                pst.executeUpdate();
                conn.close();
            } catch (SQLException ex) { }
        }

        // Insert to transaction history
        try {
            Connection conn = Koneksi.koneksiDb();
            PreparedStatement pst = conn.prepareStatement(
                "INSERT INTO transactionhistories (order_id, user_id, total_amount, created_at) VALUES (?,?,?,NOW()) ON DUPLICATE KEY UPDATE total_amount=VALUES(total_amount)");
            pst.setInt(1, currentOrderId < 0 ? 0 : currentOrderId);
            pst.setInt(2, loggedUserId);
            pst.setDouble(3, totalHarga);
            pst.executeUpdate();
            conn.close();
        } catch (SQLException ex) { }

        // Clear for next order
        orderModel.setRowCount(0);
        totalHarga = 0;
        lblTotal.setText("Rp 0");
        lblBalance.setText("Rp 0");
        txtCash.setText("0");
        currentOrderId = -1;
        loadTableCombo();
    }

    private void loadActiveOrders() {
    activeOrdersModel.setRowCount(0);
    doneOrdersModel.setRowCount(0);
    try {
        Connection conn = Koneksi.koneksiDb();
        
        // 1. Query untuk Active Orders (Pending & Preparing)
        String sqlActive = "SELECT o.id_order, t.table_number, " +
                         "GROUP_CONCAT(m.nameofmenu,' x',oi.quantity SEPARATOR ', ') as items, " +
                         "o.total_price, o.order_status, o.created_at " +
                         "FROM orders o " +
                         "LEFT JOIN tables t ON o.id_table=t.id_table " + // MENGGUNAKAN LEFT JOIN
                         "LEFT JOIN orderitems oi ON oi.id_order=o.id_order " +
                         "LEFT JOIN menu m ON m.id_menu=oi.id_menu " +
                         "WHERE o.order_status IN ('pending','preparing') " +
                         "GROUP BY o.id_order ORDER BY o.created_at DESC";
                         
        ResultSet rs = conn.createStatement().executeQuery(sqlActive);
        while (rs.next()) {
            // Logika untuk menampilkan nomor meja atau Take Away
            int tableNum = rs.getInt("table_number");
            String displayTable = (rs.wasNull() || tableNum == 0) ? "Take Away" : "Meja " + tableNum;

            activeOrdersModel.addRow(new Object[]{
                rs.getInt("id_order"), 
                displayTable,
                rs.getString("items"), 
                rupiahFormat.format(rs.getDouble("total_price")),
                rs.getString("order_status"), 
                rs.getString("created_at")
            });
        }
        rs.close();

        // 2. Query untuk Done Orders
        String sqlDone = "SELECT o.id_order, t.table_number, " +
                       "GROUP_CONCAT(m.nameofmenu,' x',oi.quantity SEPARATOR ', ') as items, " +
                       "o.total_price, o.order_status, o.created_at " +
                       "FROM orders o " +
                       "LEFT JOIN tables t ON o.id_table=t.id_table " + // MENGGUNAKAN LEFT JOIN
                       "LEFT JOIN orderitems oi ON oi.id_order=o.id_order " +
                       "LEFT JOIN menu m ON m.id_menu=oi.id_menu " +
                       "WHERE o.order_status='done' " +
                       "GROUP BY o.id_order ORDER BY o.created_at DESC";

        rs = conn.createStatement().executeQuery(sqlDone);
        while (rs.next()) {
            int tableNum = rs.getInt("table_number");
            String displayTable = (rs.wasNull() || tableNum == 0) ? "Take Away" : "Meja " + tableNum;

            doneOrdersModel.addRow(new Object[]{
                rs.getInt("id_order"), 
                displayTable,
                rs.getString("items"), 
                rupiahFormat.format(rs.getDouble("total_price")),
                rs.getString("order_status"), 
                rs.getString("created_at")
            });
        }
        rs.close();
        conn.close();
        
    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, "Gagal load orders: " + ex.getMessage());
    }
}

    private void markOrderDone() {
        int row = activeOrdersTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih order terlebih dahulu!", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int orderId = (int) activeOrdersModel.getValueAt(row, 0);
        try {
            Connection conn = Koneksi.koneksiDb();
            PreparedStatement pst = conn.prepareStatement("UPDATE orders SET order_status='done' WHERE id_order=?");
            pst.setInt(1, orderId);
            pst.executeUpdate();

            // Free table
            pst = conn.prepareStatement("UPDATE tables SET status_table='available' WHERE id_table=(SELECT id_table FROM orders WHERE id_order=?)");
            pst.setInt(1, orderId);
            pst.executeUpdate();

            conn.close();
            JOptionPane.showMessageDialog(this, "Order #" + orderId + " sudah DONE!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            loadActiveOrders();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal update: " + ex.getMessage());
        }
    }

    private void loadReports() {
        reportsModel.setRowCount(0);
        String period = cmbReportPeriod != null ? cmbReportPeriod.getSelectedItem().toString() : "Hari Ini";
        String dateCondition;
        switch (period) {
            case "7 Hari Terakhir": dateCondition = "o.created_at >= DATE_SUB(NOW(), INTERVAL 7 DAY)"; break;
            case "Bulan Ini": dateCondition = "MONTH(o.created_at)=MONTH(NOW()) AND YEAR(o.created_at)=YEAR(NOW())"; break;
            case "Semua": dateCondition = "1=1"; break;
            default: dateCondition = "DATE(o.created_at)=CURDATE()"; break;
        }
        try {
            Connection conn = Koneksi.koneksiDb();
            String sql = "SELECT o.id_order, o.created_at, t.table_number, u.username, o.total_price, " +
                "IFNULL(p.payment_method,'Cash') as payment_method, o.order_status " +
                "FROM orders o " +
                "LEFT JOIN tables t ON o.id_table=t.id_table " + // PAKAI LEFT JOIN
                "JOIN users u ON o.id_user=u.id_user " +
                "LEFT JOIN payments p ON p.id_order=o.id_order " +
                "WHERE " + dateCondition + " ORDER BY o.created_at DESC";
            ResultSet rs = conn.createStatement().executeQuery(sql);
            double totalRev = 0;
            int totalOrd = 0;
            while (rs.next()) {
                double amount = rs.getDouble("total_price");
                totalRev += amount;
                totalOrd++;
                reportsModel.addRow(new Object[]{
                    rs.getInt("id_order"), rs.getString("created_at"),
                    "Meja " + rs.getInt("table_number"), rs.getString("username"),
                    rupiahFormat.format(amount), rs.getString("payment_method"), rs.getString("order_status")});
            }
            if (lblTotalRevenue != null) {
                lblTotalRevenue.setText("Total Revenue: " + rupiahFormat.format(totalRev));
                lblTotalOrders.setText("  |  Total Order: " + totalOrd);
            }
            rs.close(); conn.close();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal load laporan: " + ex.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) { javax.swing.UIManager.setLookAndFeel(info.getClassName()); break; }
            }
        } catch (Exception ex) { }
        java.awt.EventQueue.invokeLater(() -> new FrmCashier(0, "Test").setVisible(true));
    }
}
