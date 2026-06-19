package studyzone.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import javax.swing.event.ChangeListener;

public class BookingView extends JFrame {
    private static final long serialVersionUID = 1L;

    private JComboBox<String> comboStudent = new JComboBox<>();
    private JTextArea txtDisplayArea = new JTextArea();
    private JComboBox<String> comboResource = new JComboBox<>();
    
    private JButton btnBook = new JButton("Confirm Booking");
    private JButton btnCancel = new JButton("Cancel Reservation");
    private JButton btnGeneratePDF = new JButton("Export PDF Pass");


    private JTabbedPane tabbedPane = new JTabbedPane();
    private JTable tblAdminRecords;
    private DefaultTableModel tableModel;
    private JButton btnRefreshAdmin = new JButton("Sync Database Logs");
    private JButton btnMockDelete = new JButton("Admin Mock Soft Delete");
    

    private JComboBox<String> comboSearchUser = new JComboBox<>();
    private JButton btnSearch = new JButton("Search Filter");
    private JComboBox<String> comboEditResource = new JComboBox<>();
    private JButton btnUpdateRecord = new JButton("Update Selected Room");

    public BookingView() {
        this.setTitle("StudyZone Workspace Environment");
        this.setSize(950, 720);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLocationRelativeTo(null);
        
        JPanel rootPanel = new JPanel(new BorderLayout(15, 15));
        rootPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        rootPanel.setBackground(new Color(30, 30, 30)); 
        this.setContentPane(rootPanel);


        JPanel headerContainer = new JPanel(new BorderLayout(0, 4));
        headerContainer.setOpaque(false);
        JLabel lblTitle = new JLabel("STUDYZONE CENTRAL PLATFORM");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(new Color(240, 240, 240)); 
        JLabel lblSubtitle = new JLabel("Role-Based Access Optimization & Automated XAMPP Database Sync");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSubtitle.setForeground(new Color(150, 150, 150)); 
        headerContainer.add(lblTitle, BorderLayout.NORTH);
        headerContainer.add(lblSubtitle, BorderLayout.SOUTH);
        rootPanel.add(headerContainer, BorderLayout.NORTH);


        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 12));
        tabbedPane.addTab("👤 MEMBER PORTAL", createStudentPanel());
        tabbedPane.addTab("🛡️ ADMINISTRATIVE CONSOLE", createAdminPanel());
        
        rootPanel.add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createStudentPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(15, 10, 10, 10));

        JPanel cardSurface = new JPanel(new BorderLayout(15, 15));
        cardSurface.setBackground(new Color(43, 43, 43)); 
        cardSurface.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(60, 60, 60), 1, true), 
            new EmptyBorder(20, 25, 20, 25) 
        ));

        JPanel gridForm = new JPanel(new GridBagLayout());
        gridForm.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 5, 10, 5); 
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.25;
        JLabel lblStudent = new JLabel("REGISTERED MEMBER");
        lblStudent.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblStudent.setForeground(new Color(200, 200, 200));
        gridForm.add(lblStudent, gbc);
        
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.75;
        comboStudent.setPreferredSize(new Dimension(0, 35)); 
        comboStudent.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        gridForm.add(comboStudent, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.25;
        JLabel lblResource = new JLabel("TARGET WORKSPACE");
        lblResource.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblResource.setForeground(new Color(200, 200, 200));
        gridForm.add(lblResource, gbc);
        
        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 0.75;
        comboResource.setPreferredSize(new Dimension(0, 35));
        comboResource.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        gridForm.add(comboResource, gbc);

        cardSurface.add(gridForm, BorderLayout.CENTER);

        JPanel controlAlignmentBar = new JPanel(new BorderLayout());
        controlAlignmentBar.setOpaque(false);
        JPanel leftActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftActions.setOpaque(false);
        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        rightActions.setOpaque(false);

        btnCancel.setPreferredSize(new Dimension(160, 38));
        btnGeneratePDF.setPreferredSize(new Dimension(150, 38));
        btnBook.setPreferredSize(new Dimension(160, 38));

        btnBook.putClientProperty("JButton.buttonType", "filled");
        btnBook.putClientProperty("JButton.background", new Color(13, 110, 253));
        btnBook.setForeground(Color.WHITE);
        btnGeneratePDF.putClientProperty("JButton.buttonType", "filled");
        btnGeneratePDF.putClientProperty("JButton.background", new Color(25, 135, 84));
        btnGeneratePDF.setForeground(Color.WHITE);
        btnCancel.putClientProperty("JButton.buttonType", "border"); 

        leftActions.add(btnCancel);
        leftActions.add(btnGeneratePDF);
        rightActions.add(btnBook);
        controlAlignmentBar.add(leftActions, BorderLayout.WEST);
        controlAlignmentBar.add(rightActions, BorderLayout.EAST);
        cardSurface.add(controlAlignmentBar, BorderLayout.SOUTH);
        panel.add(cardSurface, BorderLayout.NORTH);

        txtDisplayArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        txtDisplayArea.setEditable(false);
        txtDisplayArea.setBackground(new Color(22, 22, 22)); 
        txtDisplayArea.setMargin(new Insets(12, 12, 12, 12));
        JScrollPane scrollContainer = new JScrollPane(txtDisplayArea);
        panel.add(scrollContainer, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createAdminPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(15, 10, 10, 10));


        JPanel searchBarStrip = new JPanel(new BorderLayout(10, 0));
        searchBarStrip.setOpaque(false);
        comboSearchUser.setPreferredSize(new Dimension(300, 35));
        comboSearchUser.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btnSearch.setPreferredSize(new Dimension(140, 35));
        
        searchBarStrip.add(new JLabel("🔍 Target User Filter: "), BorderLayout.WEST);
        searchBarStrip.add(comboSearchUser, BorderLayout.CENTER);
        searchBarStrip.add(btnSearch, BorderLayout.EAST);
        panel.add(searchBarStrip, BorderLayout.NORTH);

        String[] columnNames = {"Booking ID", "Student Target", "Resource Block", "Start Time", "End Time", "System State"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            private static final long serialVersionUID = 1L;
       
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblAdminRecords = new JTable(tableModel);
        tblAdminRecords.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tblAdminRecords.setRowHeight(25);
        tblAdminRecords.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        JScrollPane tableScroll = new JScrollPane(tblAdminRecords);
        tableScroll.setBorder(new LineBorder(new Color(60, 60, 60), 1));
        panel.add(tableScroll, BorderLayout.CENTER);


        JPanel lowerSectionBox = new JPanel(new BorderLayout(0, 10));
        lowerSectionBox.setOpaque(false);

        JPanel editFormPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        editFormPanel.setBackground(new Color(45, 45, 45));
        editFormPanel.setBorder(new LineBorder(new Color(70, 70, 70), 1, true));
        comboEditResource.setPreferredSize(new Dimension(220, 30));
        btnUpdateRecord.setPreferredSize(new Dimension(180, 30));
        btnUpdateRecord.putClientProperty("JButton.buttonType", "filled");
        btnUpdateRecord.putClientProperty("JButton.background", new Color(255, 193, 7)); 
        btnUpdateRecord.setForeground(Color.BLACK);
        
        editFormPanel.add(new JLabel("🛠️ Allocate Selected Row To: "));
        editFormPanel.add(comboEditResource);
        editFormPanel.add(btnUpdateRecord);
        lowerSectionBox.add(editFormPanel, BorderLayout.NORTH);

        JPanel actionStrip = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionStrip.setOpaque(false);
        
        btnMockDelete.setPreferredSize(new Dimension(200, 35));
        btnMockDelete.putClientProperty("JButton.buttonType", "filled");
        btnMockDelete.putClientProperty("JButton.background", new Color(220, 53, 69)); 
        btnMockDelete.setForeground(Color.WHITE);
        
        btnRefreshAdmin.setPreferredSize(new Dimension(180, 35));
        btnRefreshAdmin.putClientProperty("JButton.buttonType", "filled");
        btnRefreshAdmin.putClientProperty("JButton.background", new Color(108, 117, 125));
        btnRefreshAdmin.setForeground(Color.WHITE);
        
        actionStrip.add(btnMockDelete);
        actionStrip.add(btnRefreshAdmin);
        lowerSectionBox.add(actionStrip, BorderLayout.SOUTH);
        
        panel.add(lowerSectionBox, BorderLayout.SOUTH);

        return panel;
    }

    public void clearFacilityMenus() {
        comboResource.removeAllItems();
        comboEditResource.removeAllItems();
    }
    
    public void addFacilityMenuItem(String roomName) {
        comboResource.addItem(roomName);
        comboEditResource.addItem(roomName);
    }

    public void clearSearchDropdown() { comboSearchUser.removeAllItems(); }
    public void addSearchDropdownItem(String optionText) { comboSearchUser.addItem(optionText); }
    
    public String getSearchInput() { 
        if (comboSearchUser.getSelectedItem() == null) return "";
        String selected = (String) comboSearchUser.getSelectedItem();
        if (selected.contains(" - ")) {
            return selected.split(" - ")[1]; 
        }
        return selected;
    }

    public int getSelectedAdminRowIndex() { return tblAdminRecords.getSelectedRow(); }
    public void updateAdminRowStateValue(int rowIndex, String newState) { tableModel.setValueAt(newState, rowIndex, 5); }
    public String getAdminCellValue(int rowIndex, int columnIndex) { return tableModel.getValueAt(rowIndex, columnIndex).toString(); }
    public void selectTabPanelIndex(int index) { tabbedPane.setSelectedIndex(index); }
    public void addTabChangeListener(ChangeListener l) { tabbedPane.addChangeListener(l); }
    public void clearStudentDropdown() { comboStudent.removeAllItems(); }
    public void addStudentDropdownItem(String info) { comboStudent.addItem(info); }
    public void updateDisplay(String text) { txtDisplayArea.setForeground(new Color(57, 255, 20)); txtDisplayArea.setText(text); }
    public void updateDisplayError(String text) { txtDisplayArea.setForeground(new Color(255, 50, 50)); txtDisplayArea.setText(text); }
    public void clearAdminTable() { tableModel.setRowCount(0); }
    public void addAdminRow(Object[] rowData) { tableModel.addRow(rowData); }

    public String getStudentNameInput() { return (comboStudent.getSelectedItem() == null) ? "" : (String) comboStudent.getSelectedItem(); }
    public String getResourceInput() { return (String) comboResource.getSelectedItem(); }
    public String getEditResourceInput() { return (String) comboEditResource.getSelectedItem(); }

    public void addBookingListener(ActionListener l) { btnBook.addActionListener(l); }
    public void addCancelListener(ActionListener l) { btnCancel.addActionListener(l); }
    public void addPDFListener(ActionListener l) { btnGeneratePDF.addActionListener(l); }
    public void addAdminRefreshListener(ActionListener l) { btnRefreshAdmin.addActionListener(l); }
    public void addAdminMockDeleteListener(ActionListener l) { btnMockDelete.addActionListener(l); }
    public void addAdminSearchListener(ActionListener l) { btnSearch.addActionListener(l); }
    public void addAdminUpdateListener(ActionListener l) { btnUpdateRecord.addActionListener(l); }
}