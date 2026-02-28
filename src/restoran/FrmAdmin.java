package restoran;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class FrmAdmin extends javax.swing.JFrame {

    private DefaultTableModel userModel, menuModel, tableModel;

    public FrmAdmin() {
        initCustomComponents();
        loadUsers();
        loadMenus();
        loadTables();
        setTitle("Bulgogi Resto - Admin Panel");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    private void initCustomComponents() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Tahoma", Font.BOLD, 15));

        tabs.addTab("👤 Users", buildUsersPanel());
        tabs.addTab("🍽 Menu", buildMenuPanel());
        tabs.addTab("🪑 Tables", buildTablesPanel());

        JMenuBar mb = new JMenuBar();
        JMenu mFile = new JMenu("File");
        JMenuItem miLogout = new JMenuItem("Logout");
        miLogout.addActionListener(e -> { new FrmLogin().setVisible(true); dispose(); });
        mFile.add(miLogout);
        mb.add(mFile);
        setJMenuBar(mb);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(tabs, BorderLayout.CENTER);
    }

    // ==================== USERS PANEL ====================
    private JPanel buildUsersPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Form User"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 8, 6, 8); g.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtUserId = new JTextField(15);
        txtUserId.setEditable(false); 
        JTextField txtUname = new JTextField(15);
        JTextField txtEmail = new JTextField(15);
        JTextField txtPw = new JTextField(15);
        JComboBox<String> cmbRole = new JComboBox<>(new String[]{"cashier", "kitchen", "admin", "manager"});

        addFormRow(formPanel, g, 0, "ID User:", txtUserId);
        addFormRow(formPanel, g, 1, "Username:", txtUname);
        addFormRow(formPanel, g, 2, "Email:", txtEmail);
        addFormRow(formPanel, g, 3, "Password:", txtPw);
        g.gridx=0; g.gridy=4; formPanel.add(new JLabel("Role:"), g);
        g.gridx=1; formPanel.add(cmbRole, g);

        JButton btnTambah = new JButton("Tambah");
        JButton btnEdit = new JButton("Edit");
        JButton btnHapus = new JButton("Nonaktifkan");
        JButton btnClear = new JButton("Clear");
        styleBtn(btnTambah, new Color(0,150,0)); styleBtn(btnEdit, new Color(0,0,180));
        styleBtn(btnHapus, new Color(200,0,0)); styleBtn(btnClear, Color.GRAY);

        JPanel btnPanel = new JPanel(new FlowLayout());
        btnPanel.add(btnTambah); btnPanel.add(btnEdit); btnPanel.add(btnHapus); btnPanel.add(btnClear);
        g.gridx=0; g.gridy=5; g.gridwidth=2; formPanel.add(btnPanel, g);

        userModel = new DefaultTableModel(new String[]{"ID","Username","Email","Password","Role","Created_at"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable userTable = new JTable(userModel);
        userTable.setFont(new Font("Tahoma", Font.PLAIN, 12)); userTable.setRowHeight(26);

        userTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = userTable.getSelectedRow();
                if (row >= 0) {
                    txtUserId.setText(userModel.getValueAt(row, 0).toString());
                    txtUname.setText(userModel.getValueAt(row, 1).toString());
                    txtEmail.setText(userModel.getValueAt(row, 2).toString());
                    txtPw.setText(""); 
                    cmbRole.setSelectedItem(userModel.getValueAt(row, 4).toString());
                }
            }
        });

        btnTambah.addActionListener(e -> {
            if (txtUname.getText().isEmpty() || txtPw.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Username & Password wajib diisi!"); return;
            }
            try (Connection conn = Koneksi.koneksiDb()) {
                PreparedStatement pst = conn.prepareStatement(
                    "INSERT INTO users (username, email, password, user_role, is_active, created_at) VALUES (?,?,SHA1(?),?,1,NOW())");
                pst.setString(1, txtUname.getText());
                pst.setString(2, txtEmail.getText());
                pst.setString(3, txtPw.getText());
                pst.setString(4, cmbRole.getSelectedItem().toString());
                pst.executeUpdate();
                JOptionPane.showMessageDialog(this, "User ditambahkan!");
                loadUsers(); clearUserForm(txtUserId, txtUname, txtEmail, txtPw);
            } catch (SQLException ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
        });

        btnEdit.addActionListener(e -> {
            if (txtUserId.getText().isEmpty()) { JOptionPane.showMessageDialog(this, "Pilih user dari tabel!"); return; }
            try (Connection conn = Koneksi.koneksiDb()) {
                String sql = txtPw.getText().isEmpty() ? 
                    "UPDATE users SET username=?, email=?, user_role=? WHERE id_user=?" :
                    "UPDATE users SET username=?, email=?, password=SHA1(?), user_role=? WHERE id_user=?";
                PreparedStatement pst = conn.prepareStatement(sql);
                if(txtPw.getText().isEmpty()){
                    pst.setString(1, txtUname.getText()); pst.setString(2, txtEmail.getText()); 
                    pst.setString(3, cmbRole.getSelectedItem().toString()); pst.setInt(4, Integer.parseInt(txtUserId.getText()));
                } else {
                    pst.setString(1, txtUname.getText()); pst.setString(2, txtEmail.getText());
                    pst.setString(3, txtPw.getText()); pst.setString(4, cmbRole.getSelectedItem().toString()); 
                    pst.setInt(5, Integer.parseInt(txtUserId.getText()));
                }
                pst.executeUpdate();
                JOptionPane.showMessageDialog(this, "User diupdate!");
                loadUsers(); clearUserForm(txtUserId, txtUname, txtEmail, txtPw);
            } catch (SQLException ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
        });

        btnHapus.addActionListener(e -> {
            if (txtUserId.getText().isEmpty()) { JOptionPane.showMessageDialog(this, "Pilih user dari tabel!"); return; }
            int c = JOptionPane.showConfirmDialog(this, "Nonaktifkan user ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (c == JOptionPane.YES_OPTION) {
                try (Connection conn = Koneksi.koneksiDb()) {
                    PreparedStatement pst = conn.prepareStatement("UPDATE users SET is_active = 0 WHERE id_user = ?");
                    pst.setInt(1, Integer.parseInt(txtUserId.getText()));
                    pst.executeUpdate();
                    loadUsers(); clearUserForm(txtUserId, txtUname, txtEmail, txtPw);
                } catch (SQLException ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
            }
        });

        btnClear.addActionListener(e -> clearUserForm(txtUserId, txtUname, txtEmail, txtPw));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, formPanel, new JScrollPane(userTable));
        split.setDividerLocation(310);
        panel.add(split, BorderLayout.CENTER);
        return panel;
    }

    private void clearUserForm(JTextField id, JTextField uname, JTextField email, JTextField pw) {
        id.setText(""); uname.setText(""); email.setText(""); pw.setText("");
    }

    // ==================== MENU PANEL ====================
    private JPanel buildMenuPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Form Menu"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 8, 6, 8); g.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtMenuId = new JTextField(15);
        txtMenuId.setEditable(true); // MANUAL INPUT ID
        JTextField txtMenuName = new JTextField(15);
        JTextField txtPrice = new JTextField(15);
        JComboBox<String> cmbCat = new JComboBox<>(new String[]{"Food", "Snack", "Beverage"});
        JComboBox<String> cmbAvail = new JComboBox<>(new String[]{"Available", "Not Available"});

        addFormRow(formPanel, g, 0, "ID Menu:", txtMenuId);
        addFormRow(formPanel, g, 1, "Nama Menu:", txtMenuName);
        addFormRow(formPanel, g, 2, "Harga:", txtPrice);
        g.gridx=0; g.gridy=3; formPanel.add(new JLabel("Kategori:"), g);
        g.gridx=1; formPanel.add(cmbCat, g);
        g.gridx=0; g.gridy=4; formPanel.add(new JLabel("Tersedia:"), g);
        g.gridx=1; formPanel.add(cmbAvail, g);

        JButton btnTambah = new JButton("Tambah"); JButton btnEdit = new JButton("Edit");
        JButton btnHapus = new JButton("Hapus"); JButton btnClear = new JButton("Clear");
        styleBtn(btnTambah, new Color(0,150,0)); styleBtn(btnEdit, new Color(0,0,180));
        styleBtn(btnHapus, new Color(200,0,0)); styleBtn(btnClear, Color.GRAY);

        JPanel btnPanel = new JPanel(new FlowLayout());
        btnPanel.add(btnTambah); btnPanel.add(btnEdit); btnPanel.add(btnHapus); btnPanel.add(btnClear);
        g.gridx=0; g.gridy=5; g.gridwidth=2; formPanel.add(btnPanel, g);

        menuModel = new DefaultTableModel(new String[]{"ID","Nama Menu","Harga","Kategori","Tersedia","IDK"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable menuTable = new JTable(menuModel);
        menuTable.getColumnModel().getColumn(5).setMinWidth(0);
        menuTable.getColumnModel().getColumn(5).setMaxWidth(0);

        menuTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = menuTable.getSelectedRow();
                if (row >= 0) {
                    txtMenuId.setText(menuModel.getValueAt(row, 0).toString());
                    txtMenuName.setText(menuModel.getValueAt(row, 1).toString());
                    txtPrice.setText(menuModel.getValueAt(row, 2).toString());
                    cmbCat.setSelectedItem(menuModel.getValueAt(row, 3).toString());
                    String avail = menuModel.getValueAt(row, 4).toString();
                    cmbAvail.setSelectedItem(avail.equals("1") || avail.equals("Available") ? "Available" : "Not Available");
                }
            }
        });

        btnTambah.addActionListener(e -> {
            if (txtMenuId.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "ID Menu wajib diisi!"); return;
            }
            try (Connection conn = Koneksi.koneksiDb()) {
                int catId = cmbCat.getSelectedIndex() + 1;
                // Tambahkan updated_at ke dalam query agar tidak error default value
                String sql = "INSERT INTO menu (id_menu, nameofmenu, price, id_category, is_available, is_active, created_at, updated_at) VALUES (?, ?, ?, ?, ?, 1, NOW(), NOW())";
                PreparedStatement pst = conn.prepareStatement(sql);
                pst.setInt(1, Integer.parseInt(txtMenuId.getText()));
                pst.setString(2, txtMenuName.getText());
                pst.setDouble(3, Double.parseDouble(txtPrice.getText()));
                pst.setInt(4, catId); 
                pst.setInt(5, cmbAvail.getSelectedItem().equals("Available") ? 1 : 0);
                pst.executeUpdate();
                JOptionPane.showMessageDialog(this, "Menu Berhasil Ditambah!");
                loadMenus(); 
                txtMenuId.setText(""); txtMenuName.setText(""); txtPrice.setText("");
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
        });
        
        btnEdit.addActionListener(e -> {
            if (txtMenuId.getText().isEmpty()) return;
            try (Connection conn = Koneksi.koneksiDb()) {
                int catId = cmbCat.getSelectedIndex() + 1;
                String sql = "UPDATE menu SET nameofmenu=?, price=?, id_category=?, is_available=?, updated_at=NOW() WHERE id_menu=?";
                PreparedStatement pst = conn.prepareStatement(sql);
                pst.setString(1, txtMenuName.getText());
                pst.setDouble(2, Double.parseDouble(txtPrice.getText()));
                pst.setInt(3, catId); 
                pst.setInt(4, cmbAvail.getSelectedItem().equals("Available") ? 1 : 0);
                pst.setInt(5, Integer.parseInt(txtMenuId.getText()));                                           
                pst.executeUpdate();
                JOptionPane.showMessageDialog(this, "Menu diupdate!"); 
                loadMenus();
                txtMenuId.setText(""); txtMenuName.setText(""); txtPrice.setText("");
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
        });

        btnHapus.addActionListener(e -> {
            if (txtMenuId.getText().isEmpty()) return;
            int conf = JOptionPane.showConfirmDialog(this, "Hapus menu ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (conf == JOptionPane.YES_OPTION) {
                try (Connection conn = Koneksi.koneksiDb()) {
                    PreparedStatement pst = conn.prepareStatement("UPDATE menu SET is_active = 0 WHERE id_menu = ?");
                    pst.setInt(1, Integer.parseInt(txtMenuId.getText()));
                    pst.executeUpdate();
                    loadMenus();
                    txtMenuId.setText(""); txtMenuName.setText(""); txtPrice.setText("");
                } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
            }
        });

        btnClear.addActionListener(e -> { txtMenuId.setText(""); txtMenuName.setText(""); txtPrice.setText(""); });

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, formPanel, new JScrollPane(menuTable));
        split.setDividerLocation(310);
        panel.add(split, BorderLayout.CENTER);
        return panel;
    }

    // ==================== TABLES PANEL ====================
    private JPanel buildTablesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Form Meja"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 8, 6, 8); g.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtTableId = new JTextField(15);
        txtTableId.setEditable(true); // MANUAL INPUT ID
        JTextField txtTableNum = new JTextField(15);
        JTextField txtCapacity = new JTextField(15);
        JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"available", "occupied", "reserved"});

        addFormRow(formPanel, g, 0, "ID Meja:", txtTableId);
        addFormRow(formPanel, g, 1, "Nomor Meja:", txtTableNum);
        addFormRow(formPanel, g, 2, "Kapasitas:", txtCapacity);
        g.gridx=0; g.gridy=3; formPanel.add(new JLabel("Status:"), g);
        g.gridx=1; formPanel.add(cmbStatus, g);

        JButton btnTambah = new JButton("Tambah"); JButton btnEdit = new JButton("Edit");
        JButton btnHapus = new JButton("Hapus"); JButton btnClear = new JButton("Clear");
        styleBtn(btnTambah, new Color(0,150,0)); styleBtn(btnEdit, new Color(0,0,180));
        styleBtn(btnHapus, new Color(200,0,0)); styleBtn(btnClear, Color.GRAY);

        JPanel btnPanel = new JPanel(new FlowLayout());
        btnPanel.add(btnTambah); btnPanel.add(btnEdit); btnPanel.add(btnHapus); btnPanel.add(btnClear);
        g.gridx=0; g.gridy=4; g.gridwidth=2; formPanel.add(btnPanel, g);

        tableModel = new DefaultTableModel(new String[]{"ID","Nomor Meja","Kapasitas","Status"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tableTable = new JTable(tableModel);

        tableTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = tableTable.getSelectedRow();
                if (row >= 0) {
                    txtTableId.setText(tableModel.getValueAt(row, 0).toString());
                    txtTableNum.setText(tableModel.getValueAt(row, 1).toString());
                    txtCapacity.setText(tableModel.getValueAt(row, 2).toString());
                    cmbStatus.setSelectedItem(tableModel.getValueAt(row, 3).toString());
                }
            }
        });

        btnTambah.addActionListener(e -> {
            if(txtTableId.getText().isEmpty()){ JOptionPane.showMessageDialog(this, "ID Meja wajib diisi!"); return; }
            try (Connection conn = Koneksi.koneksiDb()) {
                PreparedStatement pst = conn.prepareStatement("INSERT INTO tables (id_table, table_number, capacity, status_table, is_active) VALUES (?,?,?,?, 1)");
                pst.setInt(1, Integer.parseInt(txtTableId.getText()));
                pst.setInt(2, Integer.parseInt(txtTableNum.getText()));
                pst.setInt(3, Integer.parseInt(txtCapacity.getText()));
                pst.setString(4, cmbStatus.getSelectedItem().toString());
                pst.executeUpdate();
                JOptionPane.showMessageDialog(this, "Meja ditambahkan!"); 
                loadTables();
                txtTableId.setText(""); txtTableNum.setText(""); txtCapacity.setText("");
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
        });

        btnEdit.addActionListener(e -> {
            if (txtTableId.getText().isEmpty()) return;
            try (Connection conn = Koneksi.koneksiDb()) {
                PreparedStatement pst = conn.prepareStatement("UPDATE tables SET table_number=?, capacity=?, status_table=? WHERE id_table=?");
                pst.setInt(1, Integer.parseInt(txtTableNum.getText()));
                pst.setInt(2, Integer.parseInt(txtCapacity.getText()));
                pst.setString(3, cmbStatus.getSelectedItem().toString());
                pst.setInt(4, Integer.parseInt(txtTableId.getText()));
                pst.executeUpdate();
                JOptionPane.showMessageDialog(this, "Meja diupdate!"); 
                loadTables();
                txtTableId.setText(""); txtTableNum.setText(""); txtCapacity.setText("");
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
        });

        btnHapus.addActionListener(e -> {
            if (txtTableId.getText().isEmpty()) return;
            int conf = JOptionPane.showConfirmDialog(this, "Hapus meja ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (conf == JOptionPane.YES_OPTION) {
                try (Connection conn = Koneksi.koneksiDb()) {
                    PreparedStatement pst = conn.prepareStatement("UPDATE tables SET is_active = 0 WHERE id_table = ?");
                    pst.setInt(1, Integer.parseInt(txtTableId.getText()));
                    pst.executeUpdate();
                    loadTables();
                    txtTableId.setText(""); txtTableNum.setText(""); txtCapacity.setText("");
                } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
            }
        });

        btnClear.addActionListener(e -> { txtTableId.setText(""); txtTableNum.setText(""); txtCapacity.setText(""); });

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, formPanel, new JScrollPane(tableTable));
        split.setDividerLocation(310);
        panel.add(split, BorderLayout.CENTER);
        return panel;
    }

    private void addFormRow(JPanel p, GridBagConstraints g, int row, String label, JComponent field) {
        g.gridx=0; g.gridy=row; g.gridwidth=1; p.add(new JLabel(label), g);
        g.gridx=1; p.add(field, g);
    }

    private void styleBtn(JButton btn, Color bg) {
        btn.setBackground(bg); btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Tahoma", Font.BOLD, 13));
    }

    private void loadUsers() {
        if (userModel == null) return;
        userModel.setRowCount(0);
        try (Connection conn = Koneksi.koneksiDb()) {
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM users WHERE is_active = 1 ORDER BY id_user");
            while (rs.next()) {
                userModel.addRow(new Object[]{rs.getInt("id_user"), rs.getString("username"),
                    rs.getString("email"), rs.getString("password"), rs.getString("user_role"), rs.getString("created_at")});
            }
        } catch (SQLException ex) { }
    }

    private void loadMenus() {
        if (menuModel == null) return;
        menuModel.setRowCount(0);
        try (Connection conn = Koneksi.koneksiDb()) {
            ResultSet rs = conn.createStatement().executeQuery(
                "SELECT m.id_menu, m.nameofmenu, m.price, IFNULL(c.nameofctgr,'') as cat, m.is_available, m.id_category FROM menu m LEFT JOIN category c ON m.id_category=c.id_category WHERE m.is_active = 1 ORDER BY m.id_menu");
            while (rs.next()) {
                menuModel.addRow(new Object[]{rs.getInt("id_menu"), rs.getString("nameofmenu"),
                    rs.getDouble("price"), rs.getString("cat"), rs.getInt("is_available"), rs.getInt("id_category")});
            }
        } catch (SQLException ex) { }
    }

    private void loadTables() {
        if (tableModel == null) return;
        tableModel.setRowCount(0);
        try (Connection conn = Koneksi.koneksiDb()) {
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM tables WHERE is_active = 1 ORDER BY table_number");
            while (rs.next()) {
                tableModel.addRow(new Object[]{rs.getInt("id_table"), rs.getInt("table_number"),
                    rs.getInt("capacity"), rs.getString("status_table")});
            }
        } catch (SQLException ex) { }
    }

    public static void main(String args[]) {
        try {
            UIManager.setLookAndFeel("com.sun.java.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception ex) { }
        java.awt.EventQueue.invokeLater(() -> new FrmAdmin().setVisible(true));
    }
}