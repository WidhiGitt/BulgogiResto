package restoran;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;

public class FrmKitchen extends javax.swing.JFrame {

    private DefaultTableModel activeModel, doneModel;
    private JTable activeTable, doneTable;
    private JLabel lblActiveCount, lblDoneCount;
    private Timer autoRefreshTimer;

    public FrmKitchen() {
        initCustomComponents();
        loadOrders();
        startAutoRefresh();
        setTitle("Bulgogi Resto - Kitchen Display");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    private void initCustomComponents() {
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(200, 30, 30));
        header.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        JLabel title = new JLabel("🍳  KITCHEN DISPLAY - BULGOGI RESTO");
        title.setForeground(Color.WHITE); title.setFont(new Font("Tahoma", Font.BOLD, 22));
        lblActiveCount = new JLabel("Active: 0");
        lblActiveCount.setForeground(Color.YELLOW); lblActiveCount.setFont(new Font("Tahoma", Font.BOLD, 16));
        header.add(title, BorderLayout.WEST);
        header.add(lblActiveCount, BorderLayout.EAST);

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Tahoma", Font.BOLD, 16));

        // Active orders
        activeModel = new DefaultTableModel(new String[]{"Order #","Meja","Items","Total","Status","Waktu"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        activeTable = new JTable(activeModel);
        styleTable(activeTable);
        // Color rows by status
        activeTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                if (!sel) {
                    String status = t.getValueAt(r, 4) != null ? t.getValueAt(r, 4).toString() : "";
                    if ("pending".equals(status)) comp.setBackground(new Color(255, 255, 200));
                    else if ("preparing".equals(status)) comp.setBackground(new Color(200, 230, 255));
                    else comp.setBackground(Color.WHITE);
                }
                return comp;
            }
        });

        // Done orders
        doneModel = new DefaultTableModel(new String[]{"Order #","Meja","Items","Total","Status","Waktu"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        doneTable = new JTable(doneModel);
        styleTable(doneTable);
        lblDoneCount = new JLabel("Done orders: 0");
        lblDoneCount.setFont(new Font("Tahoma", Font.BOLD, 14));
        lblDoneCount.setForeground(new Color(0, 120, 0));

        // Buttons for active tab
        JPanel activeBtnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        JButton btnStart = new JButton("▶ Mulai Proses");
        JButton btnDone = new JButton("✅ Selesai / DONE");
        JButton btnRefresh = new JButton("🔄 Refresh");
        JButton btnLogout = new JButton("Logout");
        styleBtn(btnStart, new Color(0, 100, 200));
        styleBtn(btnDone, new Color(0, 150, 0));
        styleBtn(btnRefresh, Color.GRAY);
        styleBtn(btnLogout, new Color(120, 0, 0));

        btnStart.addActionListener(e -> updateOrderStatus("preparing"));
        btnDone.addActionListener(e -> updateOrderStatus("done"));
        btnRefresh.addActionListener(e -> loadOrders());
        btnLogout.addActionListener(e -> { new FrmLogin().setVisible(true); stopAutoRefresh(); dispose(); });

        activeBtnPanel.add(btnStart);
        activeBtnPanel.add(btnDone);
        activeBtnPanel.add(btnRefresh);
        activeBtnPanel.add(new JLabel("   Auto-refresh setiap 15 detik"));
        activeBtnPanel.add(Box.createHorizontalStrut(20));
        activeBtnPanel.add(btnLogout);

        JPanel activePanel = new JPanel(new BorderLayout(5, 5));
        activePanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        activePanel.add(new JScrollPane(activeTable), BorderLayout.CENTER);
        activePanel.add(activeBtnPanel, BorderLayout.SOUTH);

        JPanel donePanel = new JPanel(new BorderLayout(5, 5));
        donePanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        donePanel.add(new JScrollPane(doneTable), BorderLayout.CENTER);

        JPanel doneBtnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnRefreshDone = new JButton("🔄 Refresh Done");
        styleBtn(btnRefreshDone, Color.GRAY);
        btnRefreshDone.addActionListener(e -> loadOrders());
        doneBtnPanel.add(lblDoneCount);
        doneBtnPanel.add(btnRefreshDone);
        donePanel.add(doneBtnPanel, BorderLayout.SOUTH);

        tabs.addTab("🍳 Active Orders", activePanel);
        tabs.addTab("✅ Done Orders", donePanel);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(header, BorderLayout.NORTH);
        getContentPane().add(tabs, BorderLayout.CENTER);
    }

    private void styleTable(JTable t) {
        t.setFont(new Font("Tahoma", Font.PLAIN, 14));
        t.setRowHeight(32);
        t.getTableHeader().setFont(new Font("Tahoma", Font.BOLD, 14));
        t.getTableHeader().setBackground(new Color(200, 30, 30));
        t.getTableHeader().setForeground(Color.WHITE);
        t.setGridColor(new Color(220, 220, 220));
    }

    private void styleBtn(JButton btn, Color bg) {
        btn.setBackground(bg); btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Tahoma", Font.BOLD, 13));
    }

    private void loadOrders() {
        activeModel.setRowCount(0);
        doneModel.setRowCount(0);
        try {
            Connection conn = Koneksi.koneksiDb();

            // Query Active orders (pending + preparing)
            String sqlActive = "SELECT o.id_order, t.table_number, " +
                             "GROUP_CONCAT(m.nameofmenu, ' x', oi.quantity ORDER BY m.nameofmenu SEPARATOR '\n') as items, " +
                             "o.total_price, o.order_status, o.created_at " +
                             "FROM orders o " +
                             "LEFT JOIN tables t ON o.id_table=t.id_table " + // GUNAKAN LEFT JOIN
                             "LEFT JOIN orderitems oi ON oi.id_order=o.id_order " +
                             "LEFT JOIN menu m ON m.id_menu=oi.id_menu " +
                             "WHERE o.order_status IN ('pending','preparing') " +
                             "GROUP BY o.id_order ORDER BY o.created_at ASC";

            ResultSet rs = conn.createStatement().executeQuery(sqlActive);
            int activeCount = 0;
            while (rs.next()) {
                // Logika label Meja vs Take Away
                int tNum = rs.getInt("table_number");
                String tableLabel = (rs.wasNull() || tNum == 0) ? "Take Away" : "Meja " + tNum;

                activeModel.addRow(new Object[]{
                    "#" + rs.getInt("id_order"),
                    tableLabel,
                    rs.getString("items"),
                    "Rp " + String.format("%,.0f", rs.getDouble("total_price")),
                    rs.getString("order_status"),
                    rs.getString("created_at")});
                activeCount++;
            }
            lblActiveCount.setText("Active Orders: " + activeCount);
            rs.close();

            // Query Done orders (Sama, gunakan LEFT JOIN)
            String sqlDone = "SELECT o.id_order, t.table_number, " +
                           "GROUP_CONCAT(m.nameofmenu, ' x', oi.quantity ORDER BY m.nameofmenu SEPARATOR ', ') as items, " +
                           "o.total_price, o.order_status, o.created_at " +
                           "FROM orders o " +
                           "LEFT JOIN tables t ON o.id_table=t.id_table " + // GUNAKAN LEFT JOIN
                           "LEFT JOIN orderitems oi ON oi.id_order=o.id_order " +
                           "LEFT JOIN menu m ON m.id_menu=oi.id_menu " +
                           "WHERE o.order_status='done' " +
                           "GROUP BY o.id_order ORDER BY o.created_at DESC LIMIT 50";

            rs = conn.createStatement().executeQuery(sqlDone);
            int doneCount = 0;
            while (rs.next()) {
                int tNum = rs.getInt("table_number");
                String tableLabel = (rs.wasNull() || tNum == 0) ? "Take Away" : "Meja " + tNum;

                doneModel.addRow(new Object[]{
                    "#" + rs.getInt("id_order"),
                    tableLabel,
                    rs.getString("items"),
                    "Rp " + String.format("%,.0f", rs.getDouble("total_price")),
                    rs.getString("order_status"),
                    rs.getString("created_at")});
                doneCount++;
            }
            lblDoneCount.setText("Done orders: " + doneCount);
            rs.close();
            conn.close();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void updateOrderStatus(String newStatus) {
        int row = activeTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih order terlebih dahulu!", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String orderStr = activeModel.getValueAt(row, 0).toString().replace("#", "");
        int orderId = Integer.parseInt(orderStr);
        String tableInfo = activeModel.getValueAt(row, 1).toString(); // Ambil info "Meja X" atau "Take Away"

        try {
            Connection conn = Koneksi.koneksiDb();

            // 1. Update status order
            PreparedStatement pst = conn.prepareStatement("UPDATE orders SET order_status=? WHERE id_order=?");
            pst.setString(1, newStatus); 
            pst.setInt(2, orderId);
            pst.executeUpdate();

            // 2. Jika status DONE dan bukan Take Away, bebaskan meja
            if ("done".equals(newStatus) && !tableInfo.equals("Take Away")) {
                // Query ini otomatis mencari id_table yang berhubungan dengan orderId tersebut
                String sqlFreeTable = "UPDATE tables SET status_table='available' WHERE id_table = " +
                                     "(SELECT id_table FROM orders WHERE id_order = ?)";
                PreparedStatement pstTable = conn.prepareStatement(sqlFreeTable);
                pstTable.setInt(1, orderId);
                pstTable.executeUpdate();
            }

            conn.close();

            String msg = "done".equals(newStatus) ? "Order #" + orderId + " selesai!" : "Order #" + orderId + " sedang diproses.";
            JOptionPane.showMessageDialog(this, msg, "Update", JOptionPane.INFORMATION_MESSAGE);
            loadOrders();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error Update: " + ex.getMessage());
        }
    }

    private void startAutoRefresh() {
        autoRefreshTimer = new Timer(15000, e -> loadOrders());
        autoRefreshTimer.start();
    }

    private void stopAutoRefresh() {
        if (autoRefreshTimer != null) autoRefreshTimer.stop();
    }

    public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) { javax.swing.UIManager.setLookAndFeel(info.getClassName()); break; }
            }
        } catch (Exception ex) { }
        java.awt.EventQueue.invokeLater(() -> new FrmKitchen().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel jLabel1 = new javax.swing.JLabel();
    // End of variables declaration//GEN-END:variables
}
