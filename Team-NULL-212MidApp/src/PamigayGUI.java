import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.LinkedHashSet;
import java.util.Set;

public class PamigayGUI extends JFrame {

    private final Set<Integer> userDistrictIds = new LinkedHashSet<>();
    private final Set<Integer> userBarangayIds = new LinkedHashSet<>();
    private final Set<Integer> userStaffIds = new LinkedHashSet<>();
    private final Set<Integer> userCrisisIds = new LinkedHashSet<>();
    private final Set<Integer> userBeneficiaryIds = new LinkedHashSet<>();
    private final Set<Integer> userPayoutIds = new LinkedHashSet<>();
    private final Set<Integer> userAnnouncementIds = new LinkedHashSet<>();
    private final Set<Integer> userReceiptIds = new LinkedHashSet<>();

    // Tab 1: District, Barangay, Staff
    private JTextField txtDistrictId, txtDistrictName, txtSearchDistrict;
    private DefaultTableModel districtModel;
    private JTable districtTable;

    private JTextField txtBarangayId, txtBarangayName, txtBarangayDistrictId, txtSearchBarangay;
    private DefaultTableModel barangaySetupModel;
    private JTable barangaySetupTable;

    private JTextField txtStaffId, txtStaffFirst, txtStaffLast, txtStaffRole, txtStaffContact, txtSearchStaff;
    private DefaultTableModel staffModel;
    private JTable staffTable;

    // Tab 2: Crisis & Barangays
    private JTextField txtCrisisId, txtCrisisType, txtDateOccured, txtSearchCrisis;
    private DefaultTableModel crisisModel;
    private JTable crisisTable;
    private JTextArea txtBarangayInfo;

    // Tab 3: Beneficiaries
    private JTextField txtBenId, txtBenFirst, txtBenLast, txtBenContact, txtBenCategory, txtBenBarangayId, txtSearchBen;
    private DefaultTableModel beneficiaryModel;
    private JTable beneficiaryTable;

    // Tab 4: Payouts & Check Allocations
    private JTextField txtPayoutId, txtPayoutBarangayId, txtPayoutCrisisId, txtPayoutStaffId, txtPayoutDate, txtPayoutAmount, txtPayoutLocation, txtPayoutTarget, txtSearchPayout;
    private DefaultTableModel payoutModel;
    private JTable payoutTable;

    private JTextField txtReceiptId, txtReceiptPayoutId, txtReceiptBenId, txtReceiptAmount, txtReceiptStatus, txtSearchReceipt;
    private DefaultTableModel receiptModel;
    private JTable receiptTable;

    // Tab 5: Announcements & Barangay Personnel View
    private JTextField txtAnnId, txtAnnContent, txtAnnPlatform, txtAnnPayoutId, txtSearchAnn;
    private DefaultTableModel announcementModel;
    private JTable announcementTable;

    private JTextField txtBarangayIdView;
    private DefaultTableModel barangayPersonnelModel;

    public PamigayGUI() {
        setTitle("Pa-Migay System");
        setSize(1280, 820);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("1. District / Barangay / Staff", createSetupPanel());
        tabbedPane.addTab("2. Crisis & Barangays", createCrisisPanel());
        tabbedPane.addTab("3. Beneficiaries", createBeneficiaryPanel());
        tabbedPane.addTab("4. Payouts & Checks", createPayoutPanel());
        tabbedPane.addTab("5. Announcements & Barangay View", createAnnouncementAndBarangayPanel());

        add(tabbedPane);
    }

    private String buildInClause(Set<Integer> ids) {
        StringBuilder sb = new StringBuilder();
        int i = 0;
        for (Integer ignored : ids) {
            if (i++ > 0) sb.append(",");
            sb.append("?");
        }
        return sb.toString();
    }

    private void bindIds(PreparedStatement pstmt, int startIndex, Set<Integer> ids) throws SQLException {
        int idx = startIndex;
        for (Integer id : ids) {
            pstmt.setInt(idx++, id);
        }
    }

    // ==================== TAB 1: DISTRICT, BARANGAY, STAFF ====================
    private JPanel createSetupPanel() {
        JPanel mainPanel = new JPanel(new GridLayout(3, 1, 8, 8));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 1A. District
        JPanel districtPanel = new JPanel(new BorderLayout(5, 5));
        districtPanel.setBorder(BorderFactory.createTitledBorder("Districts"));

        JPanel dForm = new JPanel(new FlowLayout(FlowLayout.LEFT));
        txtDistrictId = new JTextField(6);
        txtDistrictName = new JTextField(13);
        JButton btnAddDistrict = new JButton("Add");
        JButton btnUpdateDistrict = new JButton("Update Selected");
        txtSearchDistrict = new JTextField(10);
        JButton btnSearchDistrict = new JButton("Search");
        JButton btnViewAllDistrict = new JButton("View All");
        JButton btnClearDistrictSearch = new JButton("Clear");

        dForm.add(new JLabel("District ID:"));
        dForm.add(txtDistrictId);
        dForm.add(new JLabel("District Name:"));
        dForm.add(txtDistrictName);
        dForm.add(btnAddDistrict);
        dForm.add(btnUpdateDistrict);
        dForm.add(new JLabel("Search:"));
        dForm.add(txtSearchDistrict);
        dForm.add(btnSearchDistrict);
        dForm.add(btnViewAllDistrict);
        dForm.add(btnClearDistrictSearch);

        districtModel = new DefaultTableModel(new String[]{"District ID", "District Name"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        districtTable = new JTable(districtModel);
        districtTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        districtTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = districtTable.getSelectedRow();
                if (row != -1) {
                    txtDistrictId.setText(String.valueOf(districtModel.getValueAt(row, 0)));
                    txtDistrictName.setText(String.valueOf(districtModel.getValueAt(row, 1)));
                }
            }
        });
        districtPanel.add(dForm, BorderLayout.NORTH);
        districtPanel.add(new JScrollPane(districtTable), BorderLayout.CENTER);

        // 1B. Barangay
        JPanel barangayPanel = new JPanel(new BorderLayout(5, 5));
        barangayPanel.setBorder(BorderFactory.createTitledBorder("Barangays"));

        JPanel bForm = new JPanel(new FlowLayout(FlowLayout.LEFT));
        txtBarangayId = new JTextField(6);
        txtBarangayName = new JTextField(13);
        txtBarangayDistrictId = new JTextField(5);
        JButton btnAddBarangay = new JButton("Add");
        JButton btnUpdateBarangay = new JButton("Update Selected");
        txtSearchBarangay = new JTextField(10);
        JButton btnSearchBarangay = new JButton("Search");
        JButton btnViewAllBarangay = new JButton("View All");
        JButton btnClearBarangaySearch = new JButton("Clear");

        bForm.add(new JLabel("Barangay ID:"));
        bForm.add(txtBarangayId);
        bForm.add(new JLabel("Barangay Name:"));
        bForm.add(txtBarangayName);
        bForm.add(new JLabel("District ID:"));
        bForm.add(txtBarangayDistrictId);
        bForm.add(btnAddBarangay);
        bForm.add(btnUpdateBarangay);
        bForm.add(new JLabel("Search:"));
        bForm.add(txtSearchBarangay);
        bForm.add(btnSearchBarangay);
        bForm.add(btnViewAllBarangay);
        bForm.add(btnClearBarangaySearch);

        barangaySetupModel = new DefaultTableModel(new String[]{"Barangay ID", "Barangay Name", "District ID", "District Name"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        barangaySetupTable = new JTable(barangaySetupModel);
        barangaySetupTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        barangaySetupTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = barangaySetupTable.getSelectedRow();
                if (row != -1) {
                    txtBarangayId.setText(String.valueOf(barangaySetupModel.getValueAt(row, 0)));
                    txtBarangayName.setText(String.valueOf(barangaySetupModel.getValueAt(row, 1)));
                    txtBarangayDistrictId.setText(String.valueOf(barangaySetupModel.getValueAt(row, 2)));
                }
            }
        });
        barangayPanel.add(bForm, BorderLayout.NORTH);
        barangayPanel.add(new JScrollPane(barangaySetupTable), BorderLayout.CENTER);

        // 1C. Staff
        JPanel staffPanel = new JPanel(new BorderLayout(5, 5));
        staffPanel.setBorder(BorderFactory.createTitledBorder("Staff"));

        JPanel sForm = new JPanel(new FlowLayout(FlowLayout.LEFT));
        txtStaffId = new JTextField(5);
        txtStaffFirst = new JTextField(8);
        txtStaffLast = new JTextField(8);
        txtStaffRole = new JTextField(9);
        txtStaffContact = new JTextField(10);
        JButton btnAddStaff = new JButton("Add");
        JButton btnUpdateStaff = new JButton("Update Selected");
        txtSearchStaff = new JTextField(9);
        JButton btnSearchStaff = new JButton("Search");
        JButton btnViewAllStaff = new JButton("View All");
        JButton btnClearStaffSearch = new JButton("Clear");

        sForm.add(new JLabel("Staff ID:"));
        sForm.add(txtStaffId);
        sForm.add(new JLabel("First:"));
        sForm.add(txtStaffFirst);
        sForm.add(new JLabel("Last:"));
        sForm.add(txtStaffLast);
        sForm.add(new JLabel("Role:"));
        sForm.add(txtStaffRole);
        sForm.add(new JLabel("Contact:"));
        sForm.add(txtStaffContact);
        sForm.add(btnAddStaff);
        sForm.add(btnUpdateStaff);
        sForm.add(new JLabel("Search:"));
        sForm.add(txtSearchStaff);
        sForm.add(btnSearchStaff);
        sForm.add(btnViewAllStaff);
        sForm.add(btnClearStaffSearch);

        staffModel = new DefaultTableModel(new String[]{"Staff ID", "First Name", "Last Name", "Role", "Contact Info"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        staffTable = new JTable(staffModel);
        staffTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        staffTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = staffTable.getSelectedRow();
                if (row != -1) {
                    txtStaffId.setText(String.valueOf(staffModel.getValueAt(row, 0)));
                    txtStaffFirst.setText(String.valueOf(staffModel.getValueAt(row, 1)));
                    txtStaffLast.setText(String.valueOf(staffModel.getValueAt(row, 2)));
                    txtStaffRole.setText(String.valueOf(staffModel.getValueAt(row, 3)));
                    txtStaffContact.setText(String.valueOf(staffModel.getValueAt(row, 4)));
                }
            }
        });
        staffPanel.add(sForm, BorderLayout.NORTH);
        staffPanel.add(new JScrollPane(staffTable), BorderLayout.CENTER);

        mainPanel.add(districtPanel);
        mainPanel.add(barangayPanel);
        mainPanel.add(staffPanel);

        btnAddDistrict.addActionListener(e -> addDistrict());
        btnUpdateDistrict.addActionListener(e -> updateDistrict());
        btnSearchDistrict.addActionListener(e -> loadDistricts(txtSearchDistrict.getText().trim()));
        btnViewAllDistrict.addActionListener(e -> viewAllDistrictsFromDB());
        btnClearDistrictSearch.addActionListener(e -> clearDistrictView());

        btnAddBarangay.addActionListener(e -> addBarangay());
        btnUpdateBarangay.addActionListener(e -> updateBarangay());
        btnSearchBarangay.addActionListener(e -> loadBarangaysSetup(txtSearchBarangay.getText().trim()));
        btnViewAllBarangay.addActionListener(e -> viewAllBarangaysFromDB());
        btnClearBarangaySearch.addActionListener(e -> clearBarangayView());

        btnAddStaff.addActionListener(e -> addStaff());
        btnUpdateStaff.addActionListener(e -> updateStaff());
        btnSearchStaff.addActionListener(e -> loadStaff(txtSearchStaff.getText().trim()));
        btnViewAllStaff.addActionListener(e -> viewAllStaffFromDB());
        btnClearStaffSearch.addActionListener(e -> clearStaffView());

        return mainPanel;
    }

    private void viewAllDistrictsFromDB() {
        txtSearchDistrict.setText("");
        districtModel.setRowCount(0);
        userDistrictIds.clear();
        String sql = "SELECT district_id, district_name FROM DISTRICT ORDER BY district_id";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                int id = rs.getInt("district_id");
                userDistrictIds.add(id);
                districtModel.addRow(new Object[]{id, rs.getString("district_name")});
            }
        } catch (SQLException ex) {
            showError("Failed to view districts: " + ex.getMessage());
        }
    }

    private void clearDistrictView() {
        txtSearchDistrict.setText("");
        loadDistricts("");
    }

    private void addDistrict() {
        String idStr = txtDistrictId.getText().trim();
        String name = txtDistrictName.getText().trim();
        if (idStr.isEmpty() || name.isEmpty()) {
            showError("Enter both District ID and District Name.");
            return;
        }
        try {
            int id = Integer.parseInt(idStr);
            String sql = "INSERT INTO DISTRICT (district_id, district_name) VALUES (?, ?)";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, id);
                pstmt.setString(2, name);
                pstmt.executeUpdate();
                userDistrictIds.add(id);
                txtDistrictId.setText("");
                txtDistrictName.setText("");
                loadDistricts("");
                showInfo("District added with ID: " + id);
            }
        } catch (NumberFormatException ex) {
            showError("District ID must be a valid integer.");
        } catch (SQLException ex) {
            showError("Failed to add district: " + ex.getMessage());
        }
    }

    private void updateDistrict() {
        int row = districtTable.getSelectedRow();
        if (row == -1) { showError("Select a district row to update."); return; }
        int currentId = (int) districtModel.getValueAt(row, 0);
        String idStr = txtDistrictId.getText().trim();
        String name = txtDistrictName.getText().trim();
        if (idStr.isEmpty() || name.isEmpty()) { showError("Enter both District ID and District Name."); return; }
        try {
            int newId = Integer.parseInt(idStr);
            String sql = "UPDATE DISTRICT SET district_id = ?, district_name = ? WHERE district_id = ?";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, newId);
                pstmt.setString(2, name);
                pstmt.setInt(3, currentId);
                pstmt.executeUpdate();
                userDistrictIds.remove(currentId);
                userDistrictIds.add(newId);
                loadDistricts("");
                showInfo("District updated.");
            }
        } catch (NumberFormatException ex) {
            showError("District ID must be a valid integer.");
        } catch (SQLException ex) {
            showError("Failed to update district: " + ex.getMessage());
        }
    }

    private void loadDistricts(String keyword) {
        districtModel.setRowCount(0);
        if (userDistrictIds.isEmpty()) return;
        String inClause = buildInClause(userDistrictIds);
        String sql = keyword.isEmpty()
                ? "SELECT district_id, district_name FROM DISTRICT WHERE district_id IN (" + inClause + ") ORDER BY district_id DESC"
                : "SELECT district_id, district_name FROM DISTRICT WHERE district_id IN (" + inClause + ") AND (district_name LIKE ? OR CAST(district_id AS CHAR) LIKE ?) ORDER BY district_id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            bindIds(pstmt, 1, userDistrictIds);
            if (!keyword.isEmpty()) {
                String p = "%" + keyword + "%";
                int idx = userDistrictIds.size() + 1;
                pstmt.setString(idx, p);
                pstmt.setString(idx + 1, p);
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    districtModel.addRow(new Object[]{rs.getInt("district_id"), rs.getString("district_name")});
                }
            }
        } catch (SQLException ex) {
            showError("Failed to load districts: " + ex.getMessage());
        }
    }

    private void viewAllBarangaysFromDB() {
        txtSearchBarangay.setText("");
        barangaySetupModel.setRowCount(0);
        userBarangayIds.clear();
        String sql = "SELECT b.barangay_id, b.barangay_name, b.district_id, d.district_name FROM BARANGAY b JOIN DISTRICT d ON b.district_id = d.district_id ORDER BY b.barangay_id";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                int id = rs.getInt("barangay_id");
                userBarangayIds.add(id);
                barangaySetupModel.addRow(new Object[]{id, rs.getString("barangay_name"), rs.getInt("district_id"), rs.getString("district_name")});
            }
        } catch (SQLException ex) {
            showError("Failed to view barangays: " + ex.getMessage());
        }
    }

    private void clearBarangayView() {
        txtSearchBarangay.setText("");
        loadBarangaysSetup("");
    }

    private void addBarangay() {
        String idStr = txtBarangayId.getText().trim();
        String name = txtBarangayName.getText().trim();
        String dIdStr = txtBarangayDistrictId.getText().trim();
        if (idStr.isEmpty() || name.isEmpty() || dIdStr.isEmpty()) {
            showError("Enter Barangay ID, Barangay Name, and District ID.");
            return;
        }
        try {
            int id = Integer.parseInt(idStr);
            int districtId = Integer.parseInt(dIdStr);
            String sql = "INSERT INTO BARANGAY (barangay_id, barangay_name, district_id) VALUES (?, ?, ?)";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, id);
                pstmt.setString(2, name);
                pstmt.setInt(3, districtId);
                pstmt.executeUpdate();
                userBarangayIds.add(id);
                txtBarangayId.setText("");
                txtBarangayName.setText("");
                txtBarangayDistrictId.setText("");
                loadBarangaysSetup("");
                showInfo("Barangay added with ID: " + id);
            }
        } catch (NumberFormatException ex) {
            showError("Barangay ID and District ID must be valid integers.");
        } catch (SQLException ex) {
            showError("Failed to add barangay: " + ex.getMessage());
        }
    }

    private void updateBarangay() {
        int row = barangaySetupTable.getSelectedRow();
        if (row == -1) { showError("Select a barangay row to update."); return; }
        int currentId = (int) barangaySetupModel.getValueAt(row, 0);
        String idStr = txtBarangayId.getText().trim();
        String name = txtBarangayName.getText().trim();
        String dIdStr = txtBarangayDistrictId.getText().trim();
        if (idStr.isEmpty() || name.isEmpty() || dIdStr.isEmpty()) { showError("Enter Barangay ID, Barangay Name, and District ID."); return; }
        try {
            int newId = Integer.parseInt(idStr);
            int districtId = Integer.parseInt(dIdStr);
            String sql = "UPDATE BARANGAY SET barangay_id = ?, barangay_name = ?, district_id = ? WHERE barangay_id = ?";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, newId);
                pstmt.setString(2, name);
                pstmt.setInt(3, districtId);
                pstmt.setInt(4, currentId);
                pstmt.executeUpdate();
                userBarangayIds.remove(currentId);
                userBarangayIds.add(newId);
                loadBarangaysSetup("");
                showInfo("Barangay updated.");
            }
        } catch (NumberFormatException ex) {
            showError("Barangay ID and District ID must be valid integers.");
        } catch (SQLException ex) {
            showError("Failed to update barangay: " + ex.getMessage());
        }
    }

    private void loadBarangaysSetup(String keyword) {
        barangaySetupModel.setRowCount(0);
        if (userBarangayIds.isEmpty()) return;
        String inClause = buildInClause(userBarangayIds);
        String sql = keyword.isEmpty()
                ? "SELECT b.barangay_id, b.barangay_name, b.district_id, d.district_name FROM BARANGAY b JOIN DISTRICT d ON b.district_id = d.district_id WHERE b.barangay_id IN (" + inClause + ") ORDER BY b.barangay_id DESC"
                : "SELECT b.barangay_id, b.barangay_name, b.district_id, d.district_name FROM BARANGAY b JOIN DISTRICT d ON b.district_id = d.district_id WHERE b.barangay_id IN (" + inClause + ") AND (b.barangay_name LIKE ? OR d.district_name LIKE ? OR CAST(b.barangay_id AS CHAR) LIKE ?) ORDER BY b.barangay_id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            bindIds(pstmt, 1, userBarangayIds);
            if (!keyword.isEmpty()) {
                String p = "%" + keyword + "%";
                int idx = userBarangayIds.size() + 1;
                pstmt.setString(idx, p);
                pstmt.setString(idx + 1, p);
                pstmt.setString(idx + 2, p);
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    barangaySetupModel.addRow(new Object[]{rs.getInt("barangay_id"), rs.getString("barangay_name"), rs.getInt("district_id"), rs.getString("district_name")});
                }
            }
        } catch (SQLException ex) {
            showError("Failed to load barangays: " + ex.getMessage());
        }
    }

    private void viewAllStaffFromDB() {
        txtSearchStaff.setText("");
        staffModel.setRowCount(0);
        userStaffIds.clear();
        String sql = "SELECT staff_id, first_name, last_name, role, contact_info FROM STAFF ORDER BY staff_id";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                int id = rs.getInt("staff_id");
                userStaffIds.add(id);
                staffModel.addRow(new Object[]{id, rs.getString("first_name"), rs.getString("last_name"), rs.getString("role"), rs.getString("contact_info")});
            }
        } catch (SQLException ex) {
            showError("Failed to view staff: " + ex.getMessage());
        }
    }

    private void clearStaffView() {
        txtSearchStaff.setText("");
        loadStaff("");
    }

    private void addStaff() {
        String idStr = txtStaffId.getText().trim();
        String first = txtStaffFirst.getText().trim();
        String last = txtStaffLast.getText().trim();
        String role = txtStaffRole.getText().trim();
        String contact = txtStaffContact.getText().trim();
        if (idStr.isEmpty() || first.isEmpty() || last.isEmpty() || role.isEmpty() || contact.isEmpty()) {
            showError("Fill in Staff ID, First Name, Last Name, Role, and Contact Info.");
            return;
        }
        try {
            int id = Integer.parseInt(idStr);
            String sql = "INSERT INTO STAFF (staff_id, first_name, last_name, role, contact_info) VALUES (?, ?, ?, ?, ?)";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, id);
                pstmt.setString(2, first);
                pstmt.setString(3, last);
                pstmt.setString(4, role);
                pstmt.setString(5, contact);
                pstmt.executeUpdate();
                userStaffIds.add(id);
                clearStaffFields();
                loadStaff("");
                showInfo("Staff added with ID: " + id);
            }
        } catch (NumberFormatException ex) {
            showError("Staff ID must be a valid integer.");
        } catch (SQLException ex) {
            showError("Failed to add staff: " + ex.getMessage());
        }
    }

    private void updateStaff() {
        int row = staffTable.getSelectedRow();
        if (row == -1) { showError("Select a staff row to update."); return; }
        int currentId = (int) staffModel.getValueAt(row, 0);
        String idStr = txtStaffId.getText().trim();
        String first = txtStaffFirst.getText().trim();
        String last = txtStaffLast.getText().trim();
        String role = txtStaffRole.getText().trim();
        String contact = txtStaffContact.getText().trim();
        if (idStr.isEmpty() || first.isEmpty() || last.isEmpty() || role.isEmpty() || contact.isEmpty()) {
            showError("Fill in Staff ID, First Name, Last Name, Role, and Contact Info.");
            return;
        }
        try {
            int newId = Integer.parseInt(idStr);
            String sql = "UPDATE STAFF SET staff_id = ?, first_name = ?, last_name = ?, role = ?, contact_info = ? WHERE staff_id = ?";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, newId);
                pstmt.setString(2, first);
                pstmt.setString(3, last);
                pstmt.setString(4, role);
                pstmt.setString(5, contact);
                pstmt.setInt(6, currentId);
                pstmt.executeUpdate();
                userStaffIds.remove(currentId);
                userStaffIds.add(newId);
                loadStaff("");
                showInfo("Staff updated.");
            }
        } catch (NumberFormatException ex) {
            showError("Staff ID must be a valid integer.");
        } catch (SQLException ex) {
            showError("Failed to update staff: " + ex.getMessage());
        }
    }

    private void loadStaff(String keyword) {
        staffModel.setRowCount(0);
        if (userStaffIds.isEmpty()) return;
        String inClause = buildInClause(userStaffIds);
        String sql = keyword.isEmpty()
                ? "SELECT staff_id, first_name, last_name, role, contact_info FROM STAFF WHERE staff_id IN (" + inClause + ") ORDER BY staff_id DESC"
                : "SELECT staff_id, first_name, last_name, role, contact_info FROM STAFF WHERE staff_id IN (" + inClause + ") AND (first_name LIKE ? OR last_name LIKE ? OR role LIKE ? OR contact_info LIKE ? OR CAST(staff_id AS CHAR) LIKE ?) ORDER BY staff_id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            bindIds(pstmt, 1, userStaffIds);
            if (!keyword.isEmpty()) {
                String p = "%" + keyword + "%";
                int idx = userStaffIds.size() + 1;
                pstmt.setString(idx, p);
                pstmt.setString(idx + 1, p);
                pstmt.setString(idx + 2, p);
                pstmt.setString(idx + 3, p);
                pstmt.setString(idx + 4, p);
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    staffModel.addRow(new Object[]{rs.getInt("staff_id"), rs.getString("first_name"), rs.getString("last_name"), rs.getString("role"), rs.getString("contact_info")});
                }
            }
        } catch (SQLException ex) {
            showError("Failed to load staff: " + ex.getMessage());
        }
    }

    private void clearStaffFields() {
        txtStaffId.setText("");
        txtStaffFirst.setText("");
        txtStaffLast.setText("");
        txtStaffRole.setText("");
        txtStaffContact.setText("");
    }

    // ==================== TAB 2: CRISIS & BARANGAYS ====================
    private JPanel createCrisisPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel addPanel = new JPanel(new GridLayout(2, 4, 8, 6));
        addPanel.setBorder(BorderFactory.createTitledBorder("Record / Update Crisis"));
        txtCrisisId = new JTextField();
        txtCrisisType = new JTextField();
        txtDateOccured = new JTextField();
        JButton btnAddCrisis = new JButton("Add Crisis");

        addPanel.add(new JLabel("Crisis ID:"));
        addPanel.add(new JLabel("Crisis Type:"));
        addPanel.add(new JLabel("Date Occurred (YYYY-MM-DD):"));
        addPanel.add(new JLabel("Create Action:"));
        addPanel.add(txtCrisisId);
        addPanel.add(txtCrisisType);
        addPanel.add(txtDateOccured);
        addPanel.add(btnAddCrisis);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        txtSearchCrisis = new JTextField(16);
        JButton btnSearch = new JButton("Search");
        JButton btnViewAll = new JButton("View All");
        JButton btnClearSearch = new JButton("Clear");
        JButton btnUpdate = new JButton("Update Selected");

        searchPanel.add(new JLabel("Search ID / Type / Date:"));
        searchPanel.add(txtSearchCrisis);
        searchPanel.add(btnSearch);
        searchPanel.add(btnViewAll);
        searchPanel.add(btnClearSearch);
        searchPanel.add(btnUpdate);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(addPanel, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.SOUTH);

        crisisModel = new DefaultTableModel(new String[]{"Crisis ID", "Crisis Type", "Date Occurred"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        crisisTable = new JTable(crisisModel);
        crisisTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        crisisTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = crisisTable.getSelectedRow();
                if (row != -1) {
                    txtCrisisId.setText(String.valueOf(crisisModel.getValueAt(row, 0)));
                    txtCrisisType.setText(String.valueOf(crisisModel.getValueAt(row, 1)));
                    txtDateOccured.setText(String.valueOf(crisisModel.getValueAt(row, 2)));
                }
            }
        });

        txtBarangayInfo = new JTextArea(6, 50);
        txtBarangayInfo.setEditable(false);
        txtBarangayInfo.setBorder(BorderFactory.createTitledBorder("Barangay Summary"));

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(crisisTable), BorderLayout.CENTER);
        panel.add(new JScrollPane(txtBarangayInfo), BorderLayout.SOUTH);

        btnAddCrisis.addActionListener(e -> addCrisis());
        btnSearch.addActionListener(e -> loadCrises(txtSearchCrisis.getText().trim()));
        btnViewAll.addActionListener(e -> viewAllCrisesFromDB());
        btnClearSearch.addActionListener(e -> clearCrisisView());
        btnUpdate.addActionListener(e -> updateCrisis());
        return panel;
    }

    private void viewAllCrisesFromDB() {
        txtSearchCrisis.setText("");
        crisisModel.setRowCount(0);
        userCrisisIds.clear();
        String sql = "SELECT crisis_id, crisis_type, date_occured FROM CRISIS ORDER BY crisis_id";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                int id = rs.getInt("crisis_id");
                userCrisisIds.add(id);
                crisisModel.addRow(new Object[]{id, rs.getString("crisis_type"), rs.getDate("date_occured")});
            }
            loadBarangaySummaryFromDB();
        } catch (SQLException ex) {
            showError("Failed to view crises: " + ex.getMessage());
        }
    }

    private void clearCrisisView() {
        txtSearchCrisis.setText("");
        loadCrises("");
    }

    private void addCrisis() {
        String idStr = txtCrisisId.getText().trim();
        String type = txtCrisisType.getText().trim();
        String dateStr = txtDateOccured.getText().trim();
        if (idStr.isEmpty() || type.isEmpty() || dateStr.isEmpty()) {
            showError("Enter Crisis ID, Crisis Type, and Date Occurred.");
            return;
        }
        try {
            int id = Integer.parseInt(idStr);
            Date d = Date.valueOf(dateStr);
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement("INSERT INTO CRISIS (crisis_id, crisis_type, date_occured) VALUES (?, ?, ?)")) {
                pstmt.setInt(1, id);
                pstmt.setString(2, type);
                pstmt.setDate(3, d);
                pstmt.executeUpdate();
                userCrisisIds.add(id);
                txtCrisisId.setText("");
                txtCrisisType.setText("");
                txtDateOccured.setText("");
                loadCrises("");
                showInfo("Crisis recorded with ID: " + id);
            }
        } catch (NumberFormatException ex) {
            showError("Crisis ID must be a valid integer.");
        } catch (IllegalArgumentException ex) {
            showError("Invalid date format. Use YYYY-MM-DD.");
        } catch (SQLException ex) {
            showError("Failed to record crisis: " + ex.getMessage());
        }
    }

    private void updateCrisis() {
        int row = crisisTable.getSelectedRow();
        if (row == -1) { showError("Select a crisis row to update."); return; }
        int currentId = (int) crisisModel.getValueAt(row, 0);
        String idStr = txtCrisisId.getText().trim();
        String type = txtCrisisType.getText().trim();
        String dateStr = txtDateOccured.getText().trim();
        if (idStr.isEmpty() || type.isEmpty() || dateStr.isEmpty()) {
            showError("Enter Crisis ID, Crisis Type, and Date Occurred.");
            return;
        }
        try {
            int newId = Integer.parseInt(idStr);
            Date d = Date.valueOf(dateStr);
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement("UPDATE CRISIS SET crisis_id = ?, crisis_type = ?, date_occured = ? WHERE crisis_id = ?")) {
                pstmt.setInt(1, newId);
                pstmt.setString(2, type);
                pstmt.setDate(3, d);
                pstmt.setInt(4, currentId);
                pstmt.executeUpdate();
                userCrisisIds.remove(currentId);
                userCrisisIds.add(newId);
                loadCrises("");
                showInfo("Crisis updated.");
            }
        } catch (NumberFormatException ex) {
            showError("Crisis ID must be a valid integer.");
        } catch (IllegalArgumentException ex) {
            showError("Invalid date format. Use YYYY-MM-DD.");
        } catch (SQLException ex) {
            showError("Failed to update crisis: " + ex.getMessage());
        }
    }

    private void loadCrises(String keyword) {
        crisisModel.setRowCount(0);
        if (userCrisisIds.isEmpty()) return;
        String inClause = buildInClause(userCrisisIds);
        String sql = keyword.isEmpty()
                ? "SELECT crisis_id, crisis_type, date_occured FROM CRISIS WHERE crisis_id IN (" + inClause + ") ORDER BY crisis_id DESC"
                : "SELECT crisis_id, crisis_type, date_occured FROM CRISIS WHERE crisis_id IN (" + inClause + ") AND (crisis_type LIKE ? OR CAST(date_occured AS CHAR) LIKE ? OR CAST(crisis_id AS CHAR) LIKE ?) ORDER BY crisis_id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            bindIds(pstmt, 1, userCrisisIds);
            if (!keyword.isEmpty()) {
                String p = "%" + keyword + "%";
                int idx = userCrisisIds.size() + 1;
                pstmt.setString(idx, p);
                pstmt.setString(idx + 1, p);
                pstmt.setString(idx + 2, p);
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    crisisModel.addRow(new Object[]{rs.getInt("crisis_id"), rs.getString("crisis_type"), rs.getDate("date_occured")});
                }
            }
        } catch (SQLException ex) {
            showError("Failed to load crises: " + ex.getMessage());
        }
    }

    private void loadBarangaySummaryFromDB() {
        txtBarangayInfo.setText("");
        StringBuilder sb = new StringBuilder();
        String sql = "SELECT b.barangay_id, b.barangay_name, d.district_name, COUNT(ben.beneficiary_id) AS ben_count " +
                "FROM BARANGAY b JOIN DISTRICT d ON b.district_id = d.district_id " +
                "LEFT JOIN BENEFICIARY ben ON b.barangay_id = ben.barangay_id " +
                "GROUP BY b.barangay_id, b.barangay_name, d.district_name ORDER BY b.barangay_id";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                sb.append("Barangay ID: ").append(rs.getInt("barangay_id"))
                        .append(" | Name: ").append(rs.getString("barangay_name"))
                        .append(" | District: ").append(rs.getString("district_name"))
                        .append(" | Beneficiaries: ").append(rs.getInt("ben_count"))
                        .append("\n");
            }
        } catch (SQLException ex) {
            sb.append("Error loading barangay info: ").append(ex.getMessage());
        }
        txtBarangayInfo.setText(sb.toString());
    }

    // ==================== TAB 3: BENEFICIARIES ====================
    private JPanel createBeneficiaryPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel form = new JPanel(new GridLayout(3, 4, 8, 6));
        form.setBorder(BorderFactory.createTitledBorder("Beneficiaries"));

        txtBenId = new JTextField();
        txtBenFirst = new JTextField();
        txtBenLast = new JTextField();
        txtBenContact = new JTextField();
        txtBenCategory = new JTextField();
        txtBenBarangayId = new JTextField();
        JButton btnAdd = new JButton("Add Beneficiary");

        form.add(new JLabel("Beneficiary ID:"));
        form.add(txtBenId);
        form.add(new JLabel("First Name:"));
        form.add(txtBenFirst);
        form.add(new JLabel("Last Name:"));
        form.add(txtBenLast);
        form.add(new JLabel("Contact Number:"));
        form.add(txtBenContact);
        form.add(new JLabel("Category:"));
        form.add(txtBenCategory);
        form.add(new JLabel("Barangay ID:"));
        form.add(txtBenBarangayId);
        form.add(new JLabel("Create Action:"));
        form.add(btnAdd);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        txtSearchBen = new JTextField(16);
        JButton btnSearch = new JButton("Search");
        JButton btnViewAll = new JButton("View All");
        JButton btnClearSearch = new JButton("Clear");
        JButton btnUpdate = new JButton("Update Selected");

        actions.add(new JLabel("Search Name / Category / ID:"));
        actions.add(txtSearchBen);
        actions.add(btnSearch);
        actions.add(btnViewAll);
        actions.add(btnClearSearch);
        actions.add(btnUpdate);

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.NORTH);
        top.add(actions, BorderLayout.SOUTH);

        beneficiaryModel = new DefaultTableModel(new String[]{"Beneficiary ID", "First Name", "Last Name", "Contact", "Category", "Barangay ID", "Barangay Name"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        beneficiaryTable = new JTable(beneficiaryModel);
        beneficiaryTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        beneficiaryTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = beneficiaryTable.getSelectedRow();
                if (row != -1) {
                    txtBenId.setText(String.valueOf(beneficiaryModel.getValueAt(row, 0)));
                    txtBenFirst.setText(String.valueOf(beneficiaryModel.getValueAt(row, 1)));
                    txtBenLast.setText(String.valueOf(beneficiaryModel.getValueAt(row, 2)));
                    Object contact = beneficiaryModel.getValueAt(row, 3);
                    txtBenContact.setText(contact == null ? "" : String.valueOf(contact));
                    Object cat = beneficiaryModel.getValueAt(row, 4);
                    txtBenCategory.setText(cat == null ? "" : String.valueOf(cat));
                    txtBenBarangayId.setText(String.valueOf(beneficiaryModel.getValueAt(row, 5)));
                }
            }
        });

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(beneficiaryTable), BorderLayout.CENTER);

        btnAdd.addActionListener(e -> addBeneficiary());
        btnSearch.addActionListener(e -> loadBeneficiaries(txtSearchBen.getText().trim()));
        btnViewAll.addActionListener(e -> viewAllBeneficiariesFromDB());
        btnClearSearch.addActionListener(e -> clearBeneficiaryView());
        btnUpdate.addActionListener(e -> updateBeneficiary());
        return panel;
    }

    private void viewAllBeneficiariesFromDB() {
        txtSearchBen.setText("");
        beneficiaryModel.setRowCount(0);
        userBeneficiaryIds.clear();
        String sql = "SELECT ben.beneficiary_id, ben.first_name, ben.last_name, ben.contact_number, ben.category, ben.barangay_id, bar.barangay_name " +
                "FROM BENEFICIARY ben JOIN BARANGAY bar ON ben.barangay_id = bar.barangay_id ORDER BY ben.beneficiary_id";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                int id = rs.getInt("beneficiary_id");
                userBeneficiaryIds.add(id);
                beneficiaryModel.addRow(new Object[]{id, rs.getString("first_name"), rs.getString("last_name"), rs.getString("contact_number"), rs.getString("category"), rs.getInt("barangay_id"), rs.getString("barangay_name")});
            }
        } catch (SQLException ex) {
            showError("Failed to view beneficiaries: " + ex.getMessage());
        }
    }

    private void clearBeneficiaryView() {
        txtSearchBen.setText("");
        loadBeneficiaries("");
    }

    private void addBeneficiary() {
        String idStr = txtBenId.getText().trim();
        String first = txtBenFirst.getText().trim();
        String last = txtBenLast.getText().trim();
        String contact = txtBenContact.getText().trim();
        String category = txtBenCategory.getText().trim();
        String bIdStr = txtBenBarangayId.getText().trim();
        if (idStr.isEmpty() || first.isEmpty() || last.isEmpty() || bIdStr.isEmpty()) {
            showError("Enter Beneficiary ID, First Name, Last Name, and Barangay ID.");
            return;
        }
        try {
            int id = Integer.parseInt(idStr);
            int barangayId = Integer.parseInt(bIdStr);
            String sql = "INSERT INTO BENEFICIARY (beneficiary_id, first_name, last_name, contact_number, category, barangay_id) VALUES (?, ?, ?, ?, ?, ?)";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, id);
                pstmt.setString(2, first);
                pstmt.setString(3, last);
                pstmt.setString(4, contact.isEmpty() ? null : contact);
                pstmt.setString(5, category.isEmpty() ? null : category);
                pstmt.setInt(6, barangayId);
                pstmt.executeUpdate();
                userBeneficiaryIds.add(id);
                clearBeneficiaryFields();
                loadBeneficiaries("");
                showInfo("Beneficiary added with ID: " + id);
            }
        } catch (NumberFormatException ex) {
            showError("Beneficiary ID and Barangay ID must be valid integers.");
        } catch (SQLException ex) {
            showError("Failed to add beneficiary: " + ex.getMessage());
        }
    }

    private void updateBeneficiary() {
        int row = beneficiaryTable.getSelectedRow();
        if (row == -1) { showError("Select a beneficiary row to update."); return; }
        int currentId = (int) beneficiaryModel.getValueAt(row, 0);
        String idStr = txtBenId.getText().trim();
        String first = txtBenFirst.getText().trim();
        String last = txtBenLast.getText().trim();
        String contact = txtBenContact.getText().trim();
        String category = txtBenCategory.getText().trim();
        String bIdStr = txtBenBarangayId.getText().trim();
        if (idStr.isEmpty() || first.isEmpty() || last.isEmpty() || bIdStr.isEmpty()) {
            showError("Enter Beneficiary ID, First Name, Last Name, and Barangay ID.");
            return;
        }
        try {
            int newId = Integer.parseInt(idStr);
            int barangayId = Integer.parseInt(bIdStr);
            String sql = "UPDATE BENEFICIARY SET beneficiary_id = ?, first_name = ?, last_name = ?, contact_number = ?, category = ?, barangay_id = ? WHERE beneficiary_id = ?";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, newId);
                pstmt.setString(2, first);
                pstmt.setString(3, last);
                pstmt.setString(4, contact.isEmpty() ? null : contact);
                pstmt.setString(5, category.isEmpty() ? null : category);
                pstmt.setInt(6, barangayId);
                pstmt.setInt(7, currentId);
                pstmt.executeUpdate();
                userBeneficiaryIds.remove(currentId);
                userBeneficiaryIds.add(newId);
                loadBeneficiaries("");
                showInfo("Beneficiary updated.");
            }
        } catch (NumberFormatException ex) {
            showError("Beneficiary ID and Barangay ID must be valid integers.");
        } catch (SQLException ex) {
            showError("Failed to update beneficiary: " + ex.getMessage());
        }
    }

    private void loadBeneficiaries(String keyword) {
        beneficiaryModel.setRowCount(0);
        if (userBeneficiaryIds.isEmpty()) return;
        String inClause = buildInClause(userBeneficiaryIds);
        String sql = keyword.isEmpty()
                ? "SELECT ben.beneficiary_id, ben.first_name, ben.last_name, ben.contact_number, ben.category, ben.barangay_id, bar.barangay_name FROM BENEFICIARY ben JOIN BARANGAY bar ON ben.barangay_id = bar.barangay_id WHERE ben.beneficiary_id IN (" + inClause + ") ORDER BY ben.beneficiary_id DESC"
                : "SELECT ben.beneficiary_id, ben.first_name, ben.last_name, ben.contact_number, ben.category, ben.barangay_id, bar.barangay_name FROM BENEFICIARY ben JOIN BARANGAY bar ON ben.barangay_id = bar.barangay_id WHERE ben.beneficiary_id IN (" + inClause + ") AND (ben.first_name LIKE ? OR ben.last_name LIKE ? OR ben.category LIKE ? OR CAST(ben.beneficiary_id AS CHAR) LIKE ?) ORDER BY ben.beneficiary_id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            bindIds(pstmt, 1, userBeneficiaryIds);
            if (!keyword.isEmpty()) {
                String p = "%" + keyword + "%";
                int idx = userBeneficiaryIds.size() + 1;
                pstmt.setString(idx, p);
                pstmt.setString(idx + 1, p);
                pstmt.setString(idx + 2, p);
                pstmt.setString(idx + 3, p);
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    beneficiaryModel.addRow(new Object[]{rs.getInt("beneficiary_id"), rs.getString("first_name"), rs.getString("last_name"), rs.getString("contact_number"), rs.getString("category"), rs.getInt("barangay_id"), rs.getString("barangay_name")});
                }
            }
        } catch (SQLException ex) {
            showError("Failed to load beneficiaries: " + ex.getMessage());
        }
    }

    private void clearBeneficiaryFields() {
        txtBenId.setText("");
        txtBenFirst.setText("");
        txtBenLast.setText("");
        txtBenContact.setText("");
        txtBenCategory.setText("");
        txtBenBarangayId.setText("");
    }

    // ==================== TAB 4: PAYOUTS & CHECK ALLOCATIONS ====================
    private JPanel createPayoutPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel payoutSection = new JPanel(new BorderLayout(6, 6));
        payoutSection.setBorder(BorderFactory.createTitledBorder("Payout Allocations"));

        JPanel pForm = new JPanel(new GridLayout(4, 4, 6, 5));
        txtPayoutId = new JTextField();
        txtPayoutBarangayId = new JTextField();
        txtPayoutCrisisId = new JTextField();
        txtPayoutStaffId = new JTextField();
        txtPayoutDate = new JTextField();
        txtPayoutAmount = new JTextField();
        txtPayoutLocation = new JTextField();
        txtPayoutTarget = new JTextField();
        JButton btnCreatePayout = new JButton("Add Payout");

        pForm.add(new JLabel("Payout ID:"));
        pForm.add(txtPayoutId);
        pForm.add(new JLabel("Barangay ID:"));
        pForm.add(txtPayoutBarangayId);
        pForm.add(new JLabel("Crisis ID:"));
        pForm.add(txtPayoutCrisisId);
        pForm.add(new JLabel("Staff ID:"));
        pForm.add(txtPayoutStaffId);
        pForm.add(new JLabel("Payout Date (YYYY-MM-DD):"));
        pForm.add(txtPayoutDate);
        pForm.add(new JLabel("Amount:"));
        pForm.add(txtPayoutAmount);
        pForm.add(new JLabel("Distribution Location:"));
        pForm.add(txtPayoutLocation);
        pForm.add(new JLabel("Target Group:"));
        pForm.add(txtPayoutTarget);

        JPanel pActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        txtSearchPayout = new JTextField(12);
        JButton btnSearchPayout = new JButton("Search");
        JButton btnViewAllPayout = new JButton("View All");
        JButton btnClearPayoutSearch = new JButton("Clear");
        JButton btnUpdatePayout = new JButton("Update Selected");

        pActions.add(btnCreatePayout);
        pActions.add(new JLabel("Search Location / Target:"));
        pActions.add(txtSearchPayout);
        pActions.add(btnSearchPayout);
        pActions.add(btnViewAllPayout);
        pActions.add(btnClearPayoutSearch);
        pActions.add(btnUpdatePayout);

        JPanel pTop = new JPanel(new BorderLayout());
        pTop.add(pForm, BorderLayout.NORTH);
        pTop.add(pActions, BorderLayout.SOUTH);

        payoutModel = new DefaultTableModel(new String[]{"Payout ID", "Date", "Amount", "Location", "Target Group", "Barangay ID", "Crisis ID", "Staff ID"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        payoutTable = new JTable(payoutModel);
        payoutTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        payoutTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = payoutTable.getSelectedRow();
                if (row != -1) {
                    txtPayoutId.setText(String.valueOf(payoutModel.getValueAt(row, 0)));
                    txtPayoutDate.setText(String.valueOf(payoutModel.getValueAt(row, 1)));
                    txtPayoutAmount.setText(String.valueOf(payoutModel.getValueAt(row, 2)));
                    txtPayoutLocation.setText(String.valueOf(payoutModel.getValueAt(row, 3)));
                    Object tgt = payoutModel.getValueAt(row, 4);
                    txtPayoutTarget.setText(tgt == null ? "" : String.valueOf(tgt));
                    txtPayoutBarangayId.setText(String.valueOf(payoutModel.getValueAt(row, 5)));
                    txtPayoutCrisisId.setText(String.valueOf(payoutModel.getValueAt(row, 6)));
                    txtPayoutStaffId.setText(String.valueOf(payoutModel.getValueAt(row, 7)));
                }
            }
        });
        payoutSection.add(pTop, BorderLayout.NORTH);
        payoutSection.add(new JScrollPane(payoutTable), BorderLayout.CENTER);

        JPanel rPanel = new JPanel(new BorderLayout(6, 6));
        rPanel.setBorder(BorderFactory.createTitledBorder("Beneficiary Check Allocations / Receipts"));

        JPanel rForm = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        txtReceiptId = new JTextField(5);
        txtReceiptPayoutId = new JTextField(5);
        txtReceiptBenId = new JTextField(5);
        txtReceiptAmount = new JTextField(7);
        txtReceiptStatus = new JTextField(8);
        JButton btnRecordCheck = new JButton("Add Check");
        JButton btnUpdateReceipt = new JButton("Update Selected");
        txtSearchReceipt = new JTextField(9);
        JButton btnSearchReceipt = new JButton("Search");
        JButton btnRefresh = new JButton("View All");
        JButton btnClearReceiptSearch = new JButton("Clear");

        rForm.add(new JLabel("Receipt ID:"));
        rForm.add(txtReceiptId);
        rForm.add(new JLabel("Payout ID:"));
        rForm.add(txtReceiptPayoutId);
        rForm.add(new JLabel("Beneficiary ID:"));
        rForm.add(txtReceiptBenId);
        rForm.add(new JLabel("Amount:"));
        rForm.add(txtReceiptAmount);
        rForm.add(new JLabel("Status:"));
        rForm.add(txtReceiptStatus);
        rForm.add(btnRecordCheck);
        rForm.add(btnUpdateReceipt);
        rForm.add(new JLabel("Search:"));
        rForm.add(txtSearchReceipt);
        rForm.add(btnSearchReceipt);
        rForm.add(btnRefresh);
        rForm.add(btnClearReceiptSearch);

        receiptModel = new DefaultTableModel(new String[]{"Receipt ID", "Payout ID", "Beneficiary ID", "Beneficiary Name", "Amount", "Status", "Date Issued"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        receiptTable = new JTable(receiptModel);
        receiptTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        receiptTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = receiptTable.getSelectedRow();
                if (row != -1) {
                    txtReceiptId.setText(String.valueOf(receiptModel.getValueAt(row, 0)));
                    txtReceiptPayoutId.setText(String.valueOf(receiptModel.getValueAt(row, 1)));
                    txtReceiptBenId.setText(String.valueOf(receiptModel.getValueAt(row, 2)));
                    txtReceiptAmount.setText(String.valueOf(receiptModel.getValueAt(row, 4)));
                    txtReceiptStatus.setText(String.valueOf(receiptModel.getValueAt(row, 5)));
                }
            }
        });
        rPanel.add(rForm, BorderLayout.NORTH);
        rPanel.add(new JScrollPane(receiptTable), BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, payoutSection, rPanel);
        splitPane.setResizeWeight(0.5);
        panel.add(splitPane, BorderLayout.CENTER);

        btnCreatePayout.addActionListener(e -> createPayout());
        btnSearchPayout.addActionListener(e -> loadPayouts(txtSearchPayout.getText().trim()));
        btnViewAllPayout.addActionListener(e -> viewAllPayoutsFromDB());
        btnClearPayoutSearch.addActionListener(e -> clearPayoutView());
        btnUpdatePayout.addActionListener(e -> updatePayout());

        btnRecordCheck.addActionListener(e -> recordCheck());
        btnUpdateReceipt.addActionListener(e -> updateReceipt());
        btnSearchReceipt.addActionListener(e -> loadReceipts(txtSearchReceipt.getText().trim()));
        btnRefresh.addActionListener(e -> viewAllReceiptsFromDB());
        btnClearReceiptSearch.addActionListener(e -> clearReceiptView());
        return panel;
    }

    private void viewAllPayoutsFromDB() {
        txtSearchPayout.setText("");
        payoutModel.setRowCount(0);
        userPayoutIds.clear();
        String sql = "SELECT payout_id, payout_date, amount, distribution_location, target_group, barangay_id, crisis_id, staff_id FROM PAYOUT ORDER BY payout_id";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                int id = rs.getInt("payout_id");
                userPayoutIds.add(id);
                payoutModel.addRow(new Object[]{id, rs.getDate("payout_date"), rs.getDouble("amount"), rs.getString("distribution_location"), rs.getString("target_group"), rs.getInt("barangay_id"), rs.getInt("crisis_id"), rs.getInt("staff_id")});
            }
        } catch (SQLException ex) {
            showError("Failed to view payouts: " + ex.getMessage());
        }
    }

    private void clearPayoutView() {
        txtSearchPayout.setText("");
        loadPayouts("");
    }

    private void viewAllReceiptsFromDB() {
        txtSearchReceipt.setText("");
        receiptModel.setRowCount(0);
        userReceiptIds.clear();
        String sql = "SELECT r.receipt_id, r.payout_id, r.beneficiary_id, CONCAT(b.first_name, ' ', b.last_name) AS ben_name, r.amount_received, r.status, r.date_issued " +
                "FROM RECEIPT r JOIN BENEFICIARY b ON r.beneficiary_id = b.beneficiary_id ORDER BY r.receipt_id";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                int id = rs.getInt("receipt_id");
                userReceiptIds.add(id);
                receiptModel.addRow(new Object[]{id, rs.getInt("payout_id"), rs.getInt("beneficiary_id"), rs.getString("ben_name"), rs.getDouble("amount_received"), rs.getString("status"), rs.getTimestamp("date_issued")});
            }
        } catch (SQLException ex) {
            showError("Failed to view receipts: " + ex.getMessage());
        }
    }

    private void clearReceiptView() {
        txtSearchReceipt.setText("");
        loadReceipts("");
    }

    private void createPayout() {
        try {
            int id = Integer.parseInt(txtPayoutId.getText().trim());
            int barangayId = Integer.parseInt(txtPayoutBarangayId.getText().trim());
            int crisisId = Integer.parseInt(txtPayoutCrisisId.getText().trim());
            int staffId = Integer.parseInt(txtPayoutStaffId.getText().trim());
            Date date = Date.valueOf(txtPayoutDate.getText().trim());
            double amount = Double.parseDouble(txtPayoutAmount.getText().trim());
            String location = txtPayoutLocation.getText().trim();
            String target = txtPayoutTarget.getText().trim();
            if (amount <= 0 || location.isEmpty()) {
                showError("Provide positive Amount and Distribution Location.");
                return;
            }
            String sql = "INSERT INTO PAYOUT (payout_id, payout_date, amount, distribution_location, target_group, barangay_id, crisis_id, staff_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, id);
                pstmt.setDate(2, date);
                pstmt.setDouble(3, amount);
                pstmt.setString(4, location);
                pstmt.setString(5, target.isEmpty() ? null : target);
                pstmt.setInt(6, barangayId);
                pstmt.setInt(7, crisisId);
                pstmt.setInt(8, staffId);
                pstmt.executeUpdate();
                userPayoutIds.add(id);
                clearPayoutFields();
                loadPayouts("");
                showInfo("Payout created with ID: " + id);
            }
        } catch (IllegalArgumentException ex) {
            showError("Invalid ID, number, or date (use YYYY-MM-DD).");
        } catch (SQLException ex) {
            showError("Failed to create payout: " + ex.getMessage());
        }
    }

    private void updatePayout() {
        int row = payoutTable.getSelectedRow();
        if (row == -1) { showError("Select a payout row to update."); return; }
        int currentId = (int) payoutModel.getValueAt(row, 0);
        try {
            int newId = Integer.parseInt(txtPayoutId.getText().trim());
            int barangayId = Integer.parseInt(txtPayoutBarangayId.getText().trim());
            int crisisId = Integer.parseInt(txtPayoutCrisisId.getText().trim());
            int staffId = Integer.parseInt(txtPayoutStaffId.getText().trim());
            Date date = Date.valueOf(txtPayoutDate.getText().trim());
            double amount = Double.parseDouble(txtPayoutAmount.getText().trim());
            String location = txtPayoutLocation.getText().trim();
            String target = txtPayoutTarget.getText().trim();
            if (amount <= 0 || location.isEmpty()) {
                showError("Provide positive Amount and Distribution Location.");
                return;
            }
            String sql = "UPDATE PAYOUT SET payout_id = ?, payout_date = ?, amount = ?, distribution_location = ?, target_group = ?, barangay_id = ?, crisis_id = ?, staff_id = ? WHERE payout_id = ?";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, newId);
                pstmt.setDate(2, date);
                pstmt.setDouble(3, amount);
                pstmt.setString(4, location);
                pstmt.setString(5, target.isEmpty() ? null : target);
                pstmt.setInt(6, barangayId);
                pstmt.setInt(7, crisisId);
                pstmt.setInt(8, staffId);
                pstmt.setInt(9, currentId);
                pstmt.executeUpdate();
                userPayoutIds.remove(currentId);
                userPayoutIds.add(newId);
                loadPayouts("");
                showInfo("Payout updated.");
            }
        } catch (IllegalArgumentException ex) {
            showError("Invalid ID, number, or date (use YYYY-MM-DD).");
        } catch (SQLException ex) {
            showError("Failed to update payout: " + ex.getMessage());
        }
    }

    private void clearPayoutFields() {
        txtPayoutId.setText("");
        txtPayoutBarangayId.setText("");
        txtPayoutCrisisId.setText("");
        txtPayoutStaffId.setText("");
        txtPayoutDate.setText("");
        txtPayoutAmount.setText("");
        txtPayoutLocation.setText("");
        txtPayoutTarget.setText("");
    }

    private void loadPayouts(String keyword) {
        payoutModel.setRowCount(0);
        if (userPayoutIds.isEmpty()) return;
        String inClause = buildInClause(userPayoutIds);
        String sql = keyword.isEmpty()
                ? "SELECT payout_id, payout_date, amount, distribution_location, target_group, barangay_id, crisis_id, staff_id FROM PAYOUT WHERE payout_id IN (" + inClause + ") ORDER BY payout_id DESC"
                : "SELECT payout_id, payout_date, amount, distribution_location, target_group, barangay_id, crisis_id, staff_id FROM PAYOUT WHERE payout_id IN (" + inClause + ") AND (distribution_location LIKE ? OR target_group LIKE ? OR CAST(payout_id AS CHAR) LIKE ?) ORDER BY payout_id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            bindIds(pstmt, 1, userPayoutIds);
            if (!keyword.isEmpty()) {
                String p = "%" + keyword + "%";
                int idx = userPayoutIds.size() + 1;
                pstmt.setString(idx, p);
                pstmt.setString(idx + 1, p);
                pstmt.setString(idx + 2, p);
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    payoutModel.addRow(new Object[]{rs.getInt("payout_id"), rs.getDate("payout_date"), rs.getDouble("amount"), rs.getString("distribution_location"), rs.getString("target_group"), rs.getInt("barangay_id"), rs.getInt("crisis_id"), rs.getInt("staff_id")});
                }
            }
        } catch (SQLException ex) {
            showError("Failed to load payouts: " + ex.getMessage());
        }
    }

    private void recordCheck() {
        try {
            int id = Integer.parseInt(txtReceiptId.getText().trim());
            int payoutId = Integer.parseInt(txtReceiptPayoutId.getText().trim());
            int benId = Integer.parseInt(txtReceiptBenId.getText().trim());
            double amount = Double.parseDouble(txtReceiptAmount.getText().trim());
            String status = txtReceiptStatus.getText().trim();
            if (amount <= 0 || status.isEmpty()) {
                showError("Provide positive Amount and Status.");
                return;
            }
            String sql = "INSERT INTO RECEIPT (receipt_id, date_issued, amount_received, status, payout_id, beneficiary_id) VALUES (?, NOW(), ?, ?, ?, ?)";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, id);
                pstmt.setDouble(2, amount);
                pstmt.setString(3, status);
                pstmt.setInt(4, payoutId);
                pstmt.setInt(5, benId);
                pstmt.executeUpdate();
                userReceiptIds.add(id);
                clearReceiptFields();
                loadReceipts("");
                showInfo("Check recorded with Receipt ID: " + id);
            }
        } catch (NumberFormatException ex) {
            showError("Enter valid numeric values.");
        } catch (SQLException ex) {
            showError("Failed to record check: " + ex.getMessage());
        }
    }

    private void updateReceipt() {
        int row = receiptTable.getSelectedRow();
        if (row == -1) { showError("Select a receipt row to update."); return; }
        int currentId = (int) receiptModel.getValueAt(row, 0);
        try {
            int newId = Integer.parseInt(txtReceiptId.getText().trim());
            int payoutId = Integer.parseInt(txtReceiptPayoutId.getText().trim());
            int benId = Integer.parseInt(txtReceiptBenId.getText().trim());
            double amount = Double.parseDouble(txtReceiptAmount.getText().trim());
            String status = txtReceiptStatus.getText().trim();
            if (amount <= 0 || status.isEmpty()) {
                showError("Provide positive Amount and Status.");
                return;
            }
            String sql = "UPDATE RECEIPT SET receipt_id = ?, amount_received = ?, status = ?, payout_id = ?, beneficiary_id = ? WHERE receipt_id = ?";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, newId);
                pstmt.setDouble(2, amount);
                pstmt.setString(3, status);
                pstmt.setInt(4, payoutId);
                pstmt.setInt(5, benId);
                pstmt.setInt(6, currentId);
                pstmt.executeUpdate();
                userReceiptIds.remove(currentId);
                userReceiptIds.add(newId);
                loadReceipts("");
                showInfo("Receipt updated.");
            }
        } catch (NumberFormatException ex) {
            showError("Enter valid numeric values.");
        } catch (SQLException ex) {
            showError("Failed to update receipt: " + ex.getMessage());
        }
    }

    private void clearReceiptFields() {
        txtReceiptId.setText("");
        txtReceiptPayoutId.setText("");
        txtReceiptBenId.setText("");
        txtReceiptAmount.setText("");
        txtReceiptStatus.setText("");
    }

    private void loadReceipts(String keyword) {
        receiptModel.setRowCount(0);
        if (userReceiptIds.isEmpty()) return;
        String inClause = buildInClause(userReceiptIds);
        String sql = keyword.isEmpty()
                ? "SELECT r.receipt_id, r.payout_id, r.beneficiary_id, CONCAT(b.first_name, ' ', b.last_name) AS ben_name, r.amount_received, r.status, r.date_issued FROM RECEIPT r JOIN BENEFICIARY b ON r.beneficiary_id = b.beneficiary_id WHERE r.receipt_id IN (" + inClause + ") ORDER BY r.receipt_id DESC"
                : "SELECT r.receipt_id, r.payout_id, r.beneficiary_id, CONCAT(b.first_name, ' ', b.last_name) AS ben_name, r.amount_received, r.status, r.date_issued FROM RECEIPT r JOIN BENEFICIARY b ON r.beneficiary_id = b.beneficiary_id WHERE r.receipt_id IN (" + inClause + ") AND (b.first_name LIKE ? OR b.last_name LIKE ? OR r.status LIKE ? OR CAST(r.receipt_id AS CHAR) LIKE ?) ORDER BY r.receipt_id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            bindIds(pstmt, 1, userReceiptIds);
            if (!keyword.isEmpty()) {
                String p = "%" + keyword + "%";
                int idx = userReceiptIds.size() + 1;
                pstmt.setString(idx, p);
                pstmt.setString(idx + 1, p);
                pstmt.setString(idx + 2, p);
                pstmt.setString(idx + 3, p);
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    receiptModel.addRow(new Object[]{rs.getInt("receipt_id"), rs.getInt("payout_id"), rs.getInt("beneficiary_id"), rs.getString("ben_name"), rs.getDouble("amount_received"), rs.getString("status"), rs.getTimestamp("date_issued")});
                }
            }
        } catch (SQLException ex) {
            showError("Failed to load receipts: " + ex.getMessage());
        }
    }

    // ==================== TAB 5: ANNOUNCEMENTS & BARANGAY VIEW ====================
    private JPanel createAnnouncementAndBarangayPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel annPanel = new JPanel(new BorderLayout(6, 6));
        annPanel.setBorder(BorderFactory.createTitledBorder("Announcements"));

        JPanel aForm = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        txtAnnId = new JTextField(5);
        txtAnnContent = new JTextField(16);
        txtAnnPlatform = new JTextField(9);
        txtAnnPayoutId = new JTextField(5);
        JButton btnAddAnn = new JButton("Add");
        JButton btnUpdateAnn = new JButton("Update Selected");
        txtSearchAnn = new JTextField(9);
        JButton btnSearchAnn = new JButton("Search");
        JButton btnViewAllAnn = new JButton("View All");
        JButton btnClearAnnSearch = new JButton("Clear");

        aForm.add(new JLabel("Ann ID:"));
        aForm.add(txtAnnId);
        aForm.add(new JLabel("Content:"));
        aForm.add(txtAnnContent);
        aForm.add(new JLabel("Platform:"));
        aForm.add(txtAnnPlatform);
        aForm.add(new JLabel("Payout ID:"));
        aForm.add(txtAnnPayoutId);
        aForm.add(btnAddAnn);
        aForm.add(btnUpdateAnn);
        aForm.add(new JLabel("Search:"));
        aForm.add(txtSearchAnn);
        aForm.add(btnSearchAnn);
        aForm.add(btnViewAllAnn);
        aForm.add(btnClearAnnSearch);

        announcementModel = new DefaultTableModel(new String[]{"Announcement ID", "Content", "Date Posted", "Platform", "Payout ID"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        announcementTable = new JTable(announcementModel);
        announcementTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        announcementTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = announcementTable.getSelectedRow();
                if (row != -1) {
                    txtAnnId.setText(String.valueOf(announcementModel.getValueAt(row, 0)));
                    txtAnnContent.setText(String.valueOf(announcementModel.getValueAt(row, 1)));
                    Object plat = announcementModel.getValueAt(row, 3);
                    txtAnnPlatform.setText(plat == null ? "" : String.valueOf(plat));
                    txtAnnPayoutId.setText(String.valueOf(announcementModel.getValueAt(row, 4)));
                }
            }
        });
        annPanel.add(aForm, BorderLayout.NORTH);
        annPanel.add(new JScrollPane(announcementTable), BorderLayout.CENTER);

        JPanel bViewPanel = new JPanel(new BorderLayout(6, 6));
        bViewPanel.setBorder(BorderFactory.createTitledBorder("Barangay Personnel: Beneficiaries & Check Allocations"));

        JPanel bTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        txtBarangayIdView = new JTextField(6);
        JButton btnLoad = new JButton("View Records");
        JButton btnClearBarangayView = new JButton("Clear View");

        bTop.add(new JLabel("Barangay ID:"));
        bTop.add(txtBarangayIdView);
        bTop.add(btnLoad);
        bTop.add(btnClearBarangayView);

        barangayPersonnelModel = new DefaultTableModel(new String[]{"Beneficiary ID", "Name", "Category", "Receipt ID", "Allocated Amount", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable bTable = new JTable(barangayPersonnelModel);
        bViewPanel.add(bTop, BorderLayout.NORTH);
        bViewPanel.add(new JScrollPane(bTable), BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, annPanel, bViewPanel);
        splitPane.setResizeWeight(0.5);
        panel.add(splitPane, BorderLayout.CENTER);

        btnAddAnn.addActionListener(e -> addAnnouncement());
        btnUpdateAnn.addActionListener(e -> updateAnnouncement());
        btnSearchAnn.addActionListener(e -> loadAnnouncements(txtSearchAnn.getText().trim()));
        btnViewAllAnn.addActionListener(e -> viewAllAnnouncementsFromDB());
        btnClearAnnSearch.addActionListener(e -> clearAnnouncementView());
        btnLoad.addActionListener(e -> loadBarangayPersonnelRecords());
        btnClearBarangayView.addActionListener(e -> {
            txtBarangayIdView.setText("");
            barangayPersonnelModel.setRowCount(0);
        });
        return panel;
    }

    private void viewAllAnnouncementsFromDB() {
        txtSearchAnn.setText("");
        announcementModel.setRowCount(0);
        userAnnouncementIds.clear();
        String sql = "SELECT announcement_id, content, date_posted, platform, payout_id FROM ANNOUNCEMENT ORDER BY announcement_id";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                int id = rs.getInt("announcement_id");
                userAnnouncementIds.add(id);
                announcementModel.addRow(new Object[]{id, rs.getString("content"), rs.getTimestamp("date_posted"), rs.getString("platform"), rs.getInt("payout_id")});
            }
        } catch (SQLException ex) {
            showError("Failed to view announcements: " + ex.getMessage());
        }
    }

    private void clearAnnouncementView() {
        txtSearchAnn.setText("");
        loadAnnouncements("");
    }

    private void addAnnouncement() {
        String idStr = txtAnnId.getText().trim();
        String content = txtAnnContent.getText().trim();
        String platform = txtAnnPlatform.getText().trim();
        String pIdStr = txtAnnPayoutId.getText().trim();
        if (idStr.isEmpty() || content.isEmpty() || pIdStr.isEmpty()) {
            showError("Enter Announcement ID, Content, and Payout ID.");
            return;
        }
        try {
            int id = Integer.parseInt(idStr);
            int payoutId = Integer.parseInt(pIdStr);
            String sql = "INSERT INTO ANNOUNCEMENT (announcement_id, content, date_posted, platform, payout_id) VALUES (?, ?, NOW(), ?, ?)";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, id);
                pstmt.setString(2, content);
                pstmt.setString(3, platform.isEmpty() ? null : platform);
                pstmt.setInt(4, payoutId);
                pstmt.executeUpdate();
                userAnnouncementIds.add(id);
                clearAnnouncementFields();
                loadAnnouncements("");
                showInfo("Announcement added with ID: " + id);
            }
        } catch (NumberFormatException ex) {
            showError("Announcement ID and Payout ID must be valid integers.");
        } catch (SQLException ex) {
            showError("Failed to add announcement: " + ex.getMessage());
        }
    }

    private void updateAnnouncement() {
        int row = announcementTable.getSelectedRow();
        if (row == -1) { showError("Select an announcement row to update."); return; }
        int currentId = (int) announcementModel.getValueAt(row, 0);
        String idStr = txtAnnId.getText().trim();
        String content = txtAnnContent.getText().trim();
        String platform = txtAnnPlatform.getText().trim();
        String pIdStr = txtAnnPayoutId.getText().trim();
        if (idStr.isEmpty() || content.isEmpty() || pIdStr.isEmpty()) {
            showError("Enter Announcement ID, Content, and Payout ID.");
            return;
        }
        try {
            int newId = Integer.parseInt(idStr);
            int payoutId = Integer.parseInt(pIdStr);
            String sql = "UPDATE ANNOUNCEMENT SET announcement_id = ?, content = ?, platform = ?, payout_id = ? WHERE announcement_id = ?";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, newId);
                pstmt.setString(2, content);
                pstmt.setString(3, platform.isEmpty() ? null : platform);
                pstmt.setInt(4, payoutId);
                pstmt.setInt(5, currentId);
                pstmt.executeUpdate();
                userAnnouncementIds.remove(currentId);
                userAnnouncementIds.add(newId);
                loadAnnouncements("");
                showInfo("Announcement updated.");
            }
        } catch (NumberFormatException ex) {
            showError("Announcement ID and Payout ID must be valid integers.");
        } catch (SQLException ex) {
            showError("Failed to update announcement: " + ex.getMessage());
        }
    }

    private void clearAnnouncementFields() {
        txtAnnId.setText("");
        txtAnnContent.setText("");
        txtAnnPlatform.setText("");
        txtAnnPayoutId.setText("");
    }

    private void loadAnnouncements(String keyword) {
        announcementModel.setRowCount(0);
        if (userAnnouncementIds.isEmpty()) return;
        String inClause = buildInClause(userAnnouncementIds);
        String sql = keyword.isEmpty()
                ? "SELECT announcement_id, content, date_posted, platform, payout_id FROM ANNOUNCEMENT WHERE announcement_id IN (" + inClause + ") ORDER BY announcement_id DESC"
                : "SELECT announcement_id, content, date_posted, platform, payout_id FROM ANNOUNCEMENT WHERE announcement_id IN (" + inClause + ") AND (content LIKE ? OR platform LIKE ? OR CAST(announcement_id AS CHAR) LIKE ?) ORDER BY announcement_id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            bindIds(pstmt, 1, userAnnouncementIds);
            if (!keyword.isEmpty()) {
                String p = "%" + keyword + "%";
                int idx = userAnnouncementIds.size() + 1;
                pstmt.setString(idx, p);
                pstmt.setString(idx + 1, p);
                pstmt.setString(idx + 2, p);
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    announcementModel.addRow(new Object[]{rs.getInt("announcement_id"), rs.getString("content"), rs.getTimestamp("date_posted"), rs.getString("platform"), rs.getInt("payout_id")});
                }
            }
        } catch (SQLException ex) {
            showError("Failed to load announcements: " + ex.getMessage());
        }
    }

    private void loadBarangayPersonnelRecords() {
        barangayPersonnelModel.setRowCount(0);
        String idText = txtBarangayIdView.getText().trim();
        if (idText.isEmpty()) return;
        try {
            int barangayId = Integer.parseInt(idText);
            String sql = "SELECT ben.beneficiary_id, CONCAT(ben.first_name, ' ', ben.last_name) AS full_name, ben.category, r.receipt_id, r.amount_received, r.status " +
                    "FROM BENEFICIARY ben LEFT JOIN RECEIPT r ON ben.beneficiary_id = r.beneficiary_id " +
                    "WHERE ben.barangay_id = ? ORDER BY ben.beneficiary_id";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, barangayId);
                try (ResultSet rs = pstmt.executeQuery()) {
                    while (rs.next()) {
                        Object rId = rs.getObject("receipt_id");
                        Object amt = rs.getObject("amount_received");
                        String st = rs.getString("status");
                        barangayPersonnelModel.addRow(new Object[]{rs.getInt("beneficiary_id"), rs.getString("full_name"), rs.getString("category"), rId == null ? "None" : rId, amt == null ? 0.00 : amt, st == null ? "Unallocated" : st});
                    }
                }
            }
        } catch (NumberFormatException ex) {
            showError("Barangay ID must be a valid integer.");
        } catch (SQLException ex) {
            showError("Failed to load barangay records: " + ex.getMessage());
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showInfo(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Information", JOptionPane.INFORMATION_MESSAGE);
    }
}