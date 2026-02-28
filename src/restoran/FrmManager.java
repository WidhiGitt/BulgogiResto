package restoran;

import java.awt.*;
import java.sql.*;
import java.text.NumberFormat;
import java.util.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class FrmManager extends javax.swing.JFrame {

    private NumberFormat rupiahFormat = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
    private DefaultTableModel userModel, menuModel, tableModel;

    public FrmManager() {
        initCustomComponents();
        setTitle("Bulgogi Resto - Manager Dashboard");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    private void initCustomComponents() {
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(45, 45, 45));
        header.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        JLabel title = new JLabel("📊 MANAGER DASHBOARD - BULGOGI RESTO");
        title.setForeground(Color.WHITE); title.setFont(new Font("Tahoma", Font.BOLD, 22));
        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> { new FrmLogin().setVisible(true); dispose(); });
        header.add(title, BorderLayout.WEST);
        header.add(btnLogout, BorderLayout.EAST);

        // Main tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Tahoma", Font.BOLD, 15));
        tabs.addTab("📈 Statistik", buildStatsPanel());
        tabs.addTab("📋 Laporan Transaksi", buildReportPanel());
        tabs.addTab("🍽 Performa Menu", buildMenuStatsPanel());
        tabs.addTab("🪑 Status Meja", buildTableStatusPanel());
        tabs.addTab("🛠 Manage Data", buildCRUDPanel());

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(header, BorderLayout.NORTH);
        getContentPane().add(tabs, BorderLayout.CENTER);
    }

    private JPanel buildCRUDPanel() {
        JTabbedPane innerTabs = new JTabbedPane();
        innerTabs.setTabPlacement(JTabbedPane.LEFT);
        innerTabs.setFont(new Font("Tahoma", Font.PLAIN, 13));

        innerTabs.addTab("Users", buildUsersCRUD());
        innerTabs.addTab("Menu Items", buildMenuCRUD());
        innerTabs.addTab("Tables", buildTablesCRUD());

        JPanel p = new JPanel(new BorderLayout());
        p.add(innerTabs, BorderLayout.CENTER);
        return p;
    }

    // ==================== CRUD USERS ====================
    private JPanel buildUsersCRUD() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        JTextField txtId = new JTextField(); 
        JTextField txtUname = new JTextField(); JTextField txtEmail = new JTextField();
        JTextField txtPw = new JTextField(); JComboBox<String> cmbRole = new JComboBox<>(new String[]{"cashier", "kitchen", "admin", "manager"});

        JPanel form = new JPanel(new GridLayout(5, 2, 5, 5));
        form.add(new JLabel("ID User (Manual):")); form.add(txtId);
        form.add(new JLabel("Username:")); form.add(txtUname);
        form.add(new JLabel("Email:")); form.add(txtEmail);
        form.add(new JLabel("Password:")); form.add(txtPw);
        form.add(new JLabel("Role:")); form.add(cmbRole);

        userModel = new DefaultTableModel(new String[]{"ID","Username","Email","Password","Role"}, 0);
        JTable table = new JTable(userModel);
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int r = table.getSelectedRow();
                txtId.setText(userModel.getValueAt(r,0).toString());
                txtUname.setText(userModel.getValueAt(r,1).toString());
                txtEmail.setText(userModel.getValueAt(r,2).toString());
                txtPw.setText(""); 
                cmbRole.setSelectedItem(userModel.getValueAt(r,4).toString());
            }
        });

        JButton btnAdd = new JButton("Tambah");
        btnAdd.addActionListener(e -> {
            if(txtId.getText().isEmpty()) { JOptionPane.showMessageDialog(null, "ID User tidak boleh kosong!"); return; }
            try (Connection conn = Koneksi.koneksiDb()) {
                PreparedStatement pst = conn.prepareStatement("INSERT INTO users (id_user, username, email, password, user_role, created_at, updated_at) VALUES (?, ?, ?, SHA1(?), ?, NOW(), NOW())");
                pst.setInt(1, Integer.parseInt(txtId.getText()));
                pst.setString(2, txtUname.getText()); 
                pst.setString(3, txtEmail.getText());
                pst.setString(4, txtPw.getText()); 
                pst.setString(5, cmbRole.getSelectedItem().toString());
                pst.executeUpdate(); 
                loadUsers(); clearFields(txtId, txtUname, txtEmail, txtPw);
                JOptionPane.showMessageDialog(null, "User Berhasil Ditambahkan!");
            } catch (Exception ex) { JOptionPane.showMessageDialog(null, "Gagal: " + ex.getMessage()); }
        });

        JButton btnEdit = new JButton("Update");
        btnEdit.addActionListener(e -> {
            if(txtId.getText().isEmpty()) return;
            try (Connection conn = Koneksi.koneksiDb()) {
                String sql = txtPw.getText().isEmpty() ? 
                    "UPDATE users SET username=?, email=?, user_role=?, updated_at=NOW() WHERE id_user=?" : 
                    "UPDATE users SET username=?, email=?, password=SHA1(?), user_role=?, updated_at=NOW() WHERE id_user=?";
                PreparedStatement pst = conn.prepareStatement(sql);
                if(txtPw.getText().isEmpty()){
                    pst.setString(1, txtUname.getText()); pst.setString(2, txtEmail.getText()); pst.setString(3, cmbRole.getSelectedItem().toString()); pst.setInt(4, Integer.parseInt(txtId.getText()));
                } else {
                    pst.setString(1, txtUname.getText()); pst.setString(2, txtEmail.getText()); pst.setString(3, txtPw.getText()); pst.setString(4, cmbRole.getSelectedItem().toString()); pst.setInt(5, Integer.parseInt(txtId.getText()));
                }
                pst.executeUpdate(); loadUsers();
                JOptionPane.showMessageDialog(null, "User Berhasil Diupdate!");
            } catch (Exception ex) { JOptionPane.showMessageDialog(null, "Gagal Update: " + ex.getMessage()); }
        });

        JButton btnDel = new JButton("Hapus");
            btnDel.addActionListener(e -> {
                if(txtId.getText().isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Pilih user yang akan dinonaktifkan!");
                    return;
                }
                int conf = JOptionPane.showConfirmDialog(null, "Nonaktifkan user ini? (Data tetap ada di laporan tapi tidak bisa login)", "Konfirmasi", JOptionPane.YES_NO_OPTION);
                if(conf == JOptionPane.YES_OPTION){
                    try (Connection conn = Koneksi.koneksiDb()) {
                        // GANTI DELETE MENJADI UPDATE is_active
                        PreparedStatement pst = conn.prepareStatement("UPDATE users SET is_active = 0 WHERE id_user = ?");
                        pst.setInt(1, Integer.parseInt(txtId.getText()));
                        pst.executeUpdate(); 
                        loadUsers(); 
                        clearFields(txtId, txtUname, txtEmail, txtPw);
                        JOptionPane.showMessageDialog(null, "User Berhasil Dinonaktifkan!");
                    } catch (SQLException ex) { 
                        JOptionPane.showMessageDialog(null, "Gagal: " + ex.getMessage()); 
                    }
                }
            });
            
        JButton btnClear = new JButton("Clear");
        btnClear.addActionListener(e -> clearFields(txtId, txtUname, txtEmail, txtPw));

        JPanel btns = new JPanel(); btns.add(btnAdd); btns.add(btnEdit); btns.add(btnDel); btns.add(btnClear);
        panel.add(form, BorderLayout.NORTH); panel.add(new JScrollPane(table), BorderLayout.CENTER); panel.add(btns, BorderLayout.SOUTH);
        loadUsers();
        return panel;
    }

    // ==================== CRUD MENU ====================
    private JPanel buildMenuCRUD() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        JTextField txtId = new JTextField(); 
        JTextField txtName = new JTextField(); JTextField txtPrice = new JTextField();
        JTextField txtCat = new JTextField(); JComboBox<String> cmbAvail = new JComboBox<>(new String[]{"1", "0"});

        JPanel form = new JPanel(new GridLayout(5, 2, 5, 5));
        form.add(new JLabel("ID Menu (Manual):")); form.add(txtId);
        form.add(new JLabel("Nama Menu:")); form.add(txtName);
        form.add(new JLabel("Harga:")); form.add(txtPrice);
        form.add(new JLabel("ID Kategori:")); form.add(txtCat);
        form.add(new JLabel("Status (1=Ada, 0=Habis):")); form.add(cmbAvail);

        menuModel = new DefaultTableModel(new String[]{"ID","Nama","Harga","Kategori","Tersedia","IDK"}, 0);
        JTable table = new JTable(menuModel);
        table.getColumnModel().getColumn(5).setMinWidth(0); table.getColumnModel().getColumn(5).setMaxWidth(0);
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int r = table.getSelectedRow();
                txtId.setText(menuModel.getValueAt(r,0).toString());
                txtName.setText(menuModel.getValueAt(r,1).toString());
                txtPrice.setText(menuModel.getValueAt(r,2).toString());
                cmbAvail.setSelectedItem(menuModel.getValueAt(r,4).toString());
                txtCat.setText(menuModel.getValueAt(r,5).toString());
            }
        });

        JButton btnAdd = new JButton("Tambah");
        btnAdd.addActionListener(e -> {
            if(txtId.getText().isEmpty()) { JOptionPane.showMessageDialog(null, "ID Menu tidak boleh kosong!"); return; }
            try (Connection conn = Koneksi.koneksiDb()) {
                PreparedStatement pst = conn.prepareStatement("INSERT INTO menu (id_menu, nameofmenu, price, id_category, is_available, created_at, updated_at) VALUES (?, ?, ?, ?, ?, NOW(), NOW())");
                pst.setInt(1, Integer.parseInt(txtId.getText()));
                pst.setString(2, txtName.getText()); 
                pst.setDouble(3, Double.parseDouble(txtPrice.getText()));
                pst.setInt(4, Integer.parseInt(txtCat.getText())); 
                pst.setInt(5, Integer.parseInt(cmbAvail.getSelectedItem().toString()));
                pst.executeUpdate(); 
                loadMenuData(); clearFields(txtId, txtName, txtPrice, txtCat);
                JOptionPane.showMessageDialog(null, "Menu Berhasil Ditambahkan!");
            } catch (Exception ex) { JOptionPane.showMessageDialog(null, "Gagal: " + ex.getMessage()); }
        });

        JButton btnEdit = new JButton("Update");
        btnEdit.addActionListener(e -> {
            if(txtId.getText().isEmpty()) return;
            try (Connection conn = Koneksi.koneksiDb()) {
                PreparedStatement pst = conn.prepareStatement("UPDATE menu SET nameofmenu=?, price=?, id_category=?, is_available=?, updated_at=NOW() WHERE id_menu=?");
                pst.setString(1, txtName.getText()); pst.setDouble(2, Double.parseDouble(txtPrice.getText()));
                pst.setInt(3, Integer.parseInt(txtCat.getText())); pst.setInt(4, Integer.parseInt(cmbAvail.getSelectedItem().toString()));
                pst.setInt(5, Integer.parseInt(txtId.getText()));
                pst.executeUpdate(); loadMenuData();
                JOptionPane.showMessageDialog(null, "Menu Berhasil Diupdate!");
            } catch (Exception ex) { JOptionPane.showMessageDialog(null, "Gagal Update: " + ex.getMessage()); }
        });

        JButton btnDel = new JButton("Hapus");
            btnDel.addActionListener(e -> {
                if(txtId.getText().isEmpty()) return;
                int conf = JOptionPane.showConfirmDialog(null, "Hapus menu dari daftar aktif?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
                if(conf == JOptionPane.YES_OPTION){
                    try (Connection conn = Koneksi.koneksiDb()) {
                        // GANTI DELETE MENJADI UPDATE is_active
                        PreparedStatement pst = conn.prepareStatement("UPDATE menu SET is_active = 0 WHERE id_menu = ?");
                        pst.setInt(1, Integer.parseInt(txtId.getText()));
                        pst.executeUpdate(); 
                        loadMenuData(); 
                        clearFields(txtId, txtName, txtPrice, txtCat);
                        JOptionPane.showMessageDialog(null, "Menu Berhasil Dinonaktifkan!");
                    } catch (SQLException ex) { 
                        JOptionPane.showMessageDialog(null, "Gagal: " + ex.getMessage()); 
                    }
                }
            });

        JButton btnClear = new JButton("Clear");
        btnClear.addActionListener(e -> clearFields(txtId, txtName, txtPrice, txtCat));

        JPanel btns = new JPanel(); btns.add(btnAdd); btns.add(btnEdit); btns.add(btnDel); btns.add(btnClear);
        panel.add(form, BorderLayout.NORTH); panel.add(new JScrollPane(table), BorderLayout.CENTER); panel.add(btns, BorderLayout.SOUTH);
        loadMenuData();
        return panel;
    }

    // ==================== CRUD TABLES (DENGAN SOFT DELETE) ====================
    private JPanel buildTablesCRUD() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        JTextField txtId = new JTextField(); 
        JTextField txtNum = new JTextField(); JTextField txtCap = new JTextField();
        JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"available", "occupied", "reserved"});

        JPanel form = new JPanel(new GridLayout(4, 2, 5, 5));
        form.add(new JLabel("ID Meja (Manual):")); form.add(txtId);
        form.add(new JLabel("No Meja:")); form.add(txtNum);
        form.add(new JLabel("Kapasitas:")); form.add(txtCap);
        form.add(new JLabel("Status:")); form.add(cmbStatus);

        tableModel = new DefaultTableModel(new String[]{"ID","Nomor","Kapasitas","Status"}, 0);
        JTable table = new JTable(tableModel);
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int r = table.getSelectedRow();
                txtId.setText(tableModel.getValueAt(r,0).toString());
                txtNum.setText(tableModel.getValueAt(r,1).toString());
                txtCap.setText(tableModel.getValueAt(r,2).toString());
                cmbStatus.setSelectedItem(tableModel.getValueAt(r,3).toString());
            }
        });

        JButton btnAdd = new JButton("Tambah");
        btnAdd.addActionListener(e -> {
            if(txtId.getText().isEmpty()) { JOptionPane.showMessageDialog(null, "ID Meja tidak boleh kosong!"); return; }
            try (Connection conn = Koneksi.koneksiDb()) {
                // Tambahkan is_active = 1 secara default saat tambah baru
                PreparedStatement pst = conn.prepareStatement("INSERT INTO tables (id_table, table_number, capacity, status_table, is_active) VALUES (?,?,?,?,1)");
                pst.setInt(1, Integer.parseInt(txtId.getText()));
                pst.setInt(2, Integer.parseInt(txtNum.getText())); 
                pst.setInt(3, Integer.parseInt(txtCap.getText())); 
                pst.setString(4, cmbStatus.getSelectedItem().toString());
                pst.executeUpdate(); loadTableData(); clearFields(txtId, txtNum, txtCap);
                JOptionPane.showMessageDialog(null, "Meja Berhasil Ditambahkan!");
            } catch (Exception ex) { JOptionPane.showMessageDialog(null, "Error: " + ex.getMessage()); }
        });

        JButton btnEdit = new JButton("Update");
        btnEdit.addActionListener(e -> {
            if(txtId.getText().isEmpty()) return;
            try (Connection conn = Koneksi.koneksiDb()) {
                PreparedStatement pst = conn.prepareStatement("UPDATE tables SET table_number=?, capacity=?, status_table=? WHERE id_table=?");
                pst.setInt(1, Integer.parseInt(txtNum.getText())); pst.setInt(2, Integer.parseInt(txtCap.getText()));
                pst.setString(3, cmbStatus.getSelectedItem().toString()); pst.setInt(4, Integer.parseInt(txtId.getText()));
                pst.executeUpdate(); loadTableData();
                JOptionPane.showMessageDialog(null, "Meja Berhasil Diupdate!");
            } catch (Exception ex) { JOptionPane.showMessageDialog(null, "Error Update!"); }
        });

        JButton btnDel = new JButton("Hapus");
        btnDel.addActionListener(e -> {
            if(txtId.getText().isEmpty()) return;
            int conf = JOptionPane.showConfirmDialog(null, "Meja akan dinonaktifkan agar tidak merusak laporan transaksi. Lanjutkan?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if(conf == JOptionPane.YES_OPTION){
                try (Connection conn = Koneksi.koneksiDb()) {
                    // MENGGUNAKAN SOFT DELETE (is_active = 0)
                    PreparedStatement pst = conn.prepareStatement("UPDATE tables SET is_active = 0 WHERE id_table = ?");
                    pst.setInt(1, Integer.parseInt(txtId.getText()));
                    pst.executeUpdate(); 
                    loadTableData(); clearFields(txtId, txtNum, txtCap);
                    JOptionPane.showMessageDialog(null, "Meja Berhasil Dinonaktifkan!");
                } catch (SQLException ex) { 
                    JOptionPane.showMessageDialog(null, "Error: " + ex.getMessage());
                }
            }
        });

        JButton btnClear = new JButton("Clear");
        btnClear.addActionListener(e -> clearFields(txtId, txtNum, txtCap));

        JPanel btns = new JPanel(); btns.add(btnAdd); btns.add(btnEdit); btns.add(btnDel); btns.add(btnClear);
        panel.add(form, BorderLayout.NORTH); panel.add(new JScrollPane(table), BorderLayout.CENTER); panel.add(btns, BorderLayout.SOUTH);
        loadTableData();
        return panel;
    }

    private void clearFields(JTextField... fields) {
        for (JTextField f : fields) f.setText("");
    }

    private void loadUsers() {
        userModel.setRowCount(0);
        try (Connection conn = Koneksi.koneksiDb()) {
            ResultSet rs = conn.createStatement().executeQuery("SELECT id_user, username, email, password, user_role FROM users");
            while(rs.next()) userModel.addRow(new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5)});
        } catch (Exception e) {}
    }

    private void loadMenuData() {
        menuModel.setRowCount(0);
        try (Connection conn = Koneksi.koneksiDb()) {
            ResultSet rs = conn.createStatement().executeQuery("SELECT m.id_menu, m.nameofmenu, m.price, c.nameofctgr, m.is_available, m.id_category FROM menu m LEFT JOIN category c ON m.id_category=c.id_category");
            while(rs.next()) menuModel.addRow(new Object[]{rs.getInt(1), rs.getString(2), rs.getDouble(3), rs.getString(4), rs.getInt(5), rs.getInt(6)});
        } catch (Exception e) {}
    }

    private void loadTableData() {
        tableModel.setRowCount(0);
        try (Connection conn = Koneksi.koneksiDb()) {
            // FILTER: Hanya ambil meja yang is_active = 1
            ResultSet rs = conn.createStatement().executeQuery("SELECT id_table, table_number, capacity, status_table FROM tables WHERE is_active = 1");
            while(rs.next()) tableModel.addRow(new Object[]{rs.getInt(1), rs.getInt(2), rs.getInt(3), rs.getString(4)});
        } catch (Exception e) {}
    }

    private JPanel buildStatsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        JPanel kpiPanel = new JPanel(new GridLayout(1, 4, 15, 0));
        JLabel[] kpiValues = new JLabel[4];
        String[] kpiTitles = {"Revenue Hari Ini", "Order Hari Ini", "Revenue Bulan Ini", "Total Menu Aktif"};
        Color[] kpiColors = {new Color(0, 120, 0), new Color(0, 80, 180), new Color(180, 80, 0), new Color(100, 0, 150)};

        for (int i = 0; i < 4; i++) {
            JPanel card = new JPanel(new GridLayout(2, 1, 0, 5));
            card.setBackground(kpiColors[i]);
            card.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
            JLabel title = new JLabel(kpiTitles[i], SwingConstants.CENTER);
            title.setForeground(Color.WHITE); title.setFont(new Font("Tahoma", Font.BOLD, 13));
            kpiValues[i] = new JLabel("...", SwingConstants.CENTER);
            kpiValues[i].setForeground(Color.WHITE); kpiValues[i].setFont(new Font("Tahoma", Font.BOLD, 20));
            card.add(title); card.add(kpiValues[i]);
            kpiPanel.add(card);
        }

        JTextArea chartArea = new JTextArea();
        chartArea.setEditable(false);
        chartArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        chartArea.setBorder(BorderFactory.createTitledBorder("Revenue 7 Hari Terakhir"));

        JButton btnRefresh = new JButton("🔄 Refresh Statistik");
        btnRefresh.addActionListener(e -> loadKPIStats(kpiValues, chartArea));

        panel.add(kpiPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(chartArea), BorderLayout.CENTER);
        panel.add(btnRefresh, BorderLayout.SOUTH);

        loadKPIStats(kpiValues, chartArea);
        return panel;
    }

    private void loadKPIStats(JLabel[] vals, JTextArea chartArea) {
        try (Connection conn = Koneksi.koneksiDb()) {
            ResultSet rs = conn.createStatement().executeQuery("SELECT IFNULL(SUM(total_price),0) FROM orders WHERE DATE(created_at)=CURDATE()");
            if(rs.next()) vals[0].setText(rupiahFormat.format(rs.getDouble(1)));
            rs = conn.createStatement().executeQuery("SELECT COUNT(*) FROM orders WHERE DATE(created_at)=CURDATE()");
            if(rs.next()) vals[1].setText(rs.getInt(1) + " order");
            rs = conn.createStatement().executeQuery("SELECT IFNULL(SUM(total_price),0) FROM orders WHERE MONTH(created_at)=MONTH(NOW())");
            if(rs.next()) vals[2].setText(rupiahFormat.format(rs.getDouble(1)));
            rs = conn.createStatement().executeQuery("SELECT COUNT(*) FROM menu WHERE is_available=1");
            if(rs.next()) vals[3].setText(rs.getInt(1) + " menu");

            rs = conn.createStatement().executeQuery("SELECT DATE(created_at) as day, SUM(total_price) as rev FROM orders WHERE created_at >= DATE_SUB(NOW(), INTERVAL 7 DAY) GROUP BY DATE(created_at)");
            StringBuilder sb = new StringBuilder("Tanggal\t\tRevenue\n" + "-".repeat(50) + "\n");
            while(rs.next()) sb.append(rs.getString("day")).append("\t").append(rupiahFormat.format(rs.getDouble("rev"))).append("\n");
            chartArea.setText(sb.toString());
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    private JPanel buildReportPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        DefaultTableModel model = new DefaultTableModel(new String[]{"Order#", "Tanggal", "Meja", "Kasir", "Total", "Status"}, 0);
        JTable table = new JTable(model);
        JButton btnShow = new JButton("Refresh Laporan");
        btnShow.addActionListener(e -> {
            model.setRowCount(0);
            try (Connection conn = Koneksi.koneksiDb()) {
                ResultSet rs = conn.createStatement().executeQuery("SELECT o.id_order, o.created_at, t.table_number, u.username, o.total_price, o.order_status FROM orders o LEFT JOIN tables t ON o.id_table=t.id_table LEFT JOIN users u ON o.id_user=u.id_user ORDER BY o.id_order DESC");
                while(rs.next()) model.addRow(new Object[]{"#"+rs.getInt(1), rs.getString(2), rs.getInt(3), rs.getString(4), rupiahFormat.format(rs.getDouble(5)), rs.getString(6)});
            } catch (Exception ex) {}
        });
        panel.add(new JScrollPane(table), BorderLayout.CENTER); panel.add(btnShow, BorderLayout.NORTH);
        return panel;
    }

    private JPanel buildMenuStatsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        DefaultTableModel model = new DefaultTableModel(new String[]{"Nama Menu", "Terjual", "Revenue"}, 0);
        JTable table = new JTable(model);
        JButton btn = new JButton("Load Performa");
        btn.addActionListener(e -> {
            model.setRowCount(0);
            try (Connection conn = Koneksi.koneksiDb()) {
                ResultSet rs = conn.createStatement().executeQuery("SELECT m.nameofmenu, SUM(oi.quantity), SUM(oi.quantity*oi.price) as rev FROM menu m JOIN orderitems oi ON m.id_menu=oi.id_menu GROUP BY m.id_menu ORDER BY rev DESC");
                while(rs.next()) model.addRow(new Object[]{rs.getString(1), rs.getInt(2), rupiahFormat.format(rs.getDouble(3))});
            } catch (Exception ex) {}
        });
        panel.add(new JScrollPane(table), BorderLayout.CENTER); panel.add(btn, BorderLayout.NORTH);
        return panel;
    }

    private JPanel buildTableStatusPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JPanel grid = new JPanel(new GridLayout(0, 4, 10, 10));
        JButton btn = new JButton("Refresh Meja");
        btn.addActionListener(e -> {
            grid.removeAll();
            try (Connection conn = Koneksi.koneksiDb()) {
                // FILTER: Hanya tampilkan kartu meja yang aktif (is_active = 1)
                ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM tables WHERE is_active = 1");
                while(rs.next()){
                    JPanel card = new JPanel(new BorderLayout());
                    card.setBorder(BorderFactory.createLineBorder(Color.GRAY));
                    card.setBackground(rs.getString("status_table").equals("available") ? new Color(200, 255, 200) : new Color(255, 200, 200));
                    JLabel lbl = new JLabel("Meja " + rs.getInt("table_number"), SwingConstants.CENTER);
                    lbl.setFont(new Font("Tahoma", Font.BOLD, 14));
                    JLabel lblStat = new JLabel(rs.getString("status_table").toUpperCase(), SwingConstants.CENTER);
                    card.add(lbl, BorderLayout.CENTER); card.add(lblStat, BorderLayout.SOUTH);
                    grid.add(card);
                }
            } catch (Exception ex) {}
            grid.revalidate(); grid.repaint();
        });
        panel.add(new JScrollPane(grid), BorderLayout.CENTER); panel.add(btn, BorderLayout.NORTH);
        return panel;
    }

    public static void main(String args[]) {
        try { UIManager.setLookAndFeel("com.sun.java.swing.plaf.nimbus.NimbusLookAndFeel"); } catch (Exception e) {}
        java.awt.EventQueue.invokeLater(() -> new FrmManager().setVisible(true));
    }
}