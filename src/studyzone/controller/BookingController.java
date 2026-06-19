package studyzone.controller;

import studyzone.model.BookingModel;
import studyzone.model.DatabaseConfig;
import studyzone.view.BookingView;

import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfWriter;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfPCell;

import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.*;
import java.io.File;
import java.io.FileOutputStream;
import java.sql.*;
import java.time.LocalDateTime;

public class BookingController {
    private BookingView view;
    private BookingModel model;
    private boolean isAdminAuthenticated = false;

    public BookingController(BookingView view) {
        this.view = view;
        this.view.addBookingListener(new CreateBookingHandler());
        this.view.addCancelListener(new SoftDeleteHandler());
        this.view.addPDFListener(new PDFGenerationHandler());
        this.view.addAdminRefreshListener(new AdminSyncHandler());
        this.view.addAdminMockDeleteListener(new AdminMockDeleteHandler());
        
        this.view.addAdminSearchListener(new AdminSearchHandler());
        this.view.addAdminUpdateListener(new AdminUpdateHandler());
        this.view.addTabChangeListener(new TabGatekeeperHandler());
        
        loadFacilities();
        loadRegisteredMembers();
        loadSearchFilterOptions();
        syncAdminLogs();
    }

    private void loadFacilities() {
        view.clearFacilityMenus();
        String sql = "SELECT facility_name FROM facilities ORDER BY facility_id ASC";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while(rs.next()) {
                view.addFacilityMenuItem(rs.getString("facility_name"));
            }
        } catch (SQLException ex) {
            view.updateDisplayError("🚨 ASSET DATABASE LOADING PIPELINE FAULT: " + ex.getMessage());
        }
    }

    private void loadSearchFilterOptions() {
        view.clearSearchDropdown();
        view.addSearchDropdownItem("SHOW ALL RECORDS"); 
        
        String sql = "SELECT user_id, username FROM users WHERE role = 'STUDENT' ORDER BY user_id ASC";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                view.addSearchDropdownItem(rs.getString("user_id") + " - " + rs.getString("username"));
            }
        } catch (SQLException ex) {
            view.updateDisplayError("🚨 SEARCH DROPDOWN ENGINE FAULT: " + ex.getMessage());
        }
    }

 
    class AdminSearchHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String filterKeyword = view.getSearchInput();
            view.clearAdminTable();
            
            String sql;
            boolean isResetOption = filterKeyword.equals("SHOW ALL RECORDS") || filterKeyword.isEmpty();
            
            if (isResetOption) {
                sql = "SELECT * FROM bookings ORDER BY start_time DESC";
            } else {
                sql = "SELECT * FROM bookings WHERE student_name LIKE ? OR resource_name LIKE ? ORDER BY start_time DESC";
            }
            
            try (Connection conn = DatabaseConfig.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                
                if (!isResetOption) {
                    String matchPattern = "%" + filterKeyword + "%";
                    ps.setString(1, matchPattern);
                    ps.setString(2, matchPattern);
                }
                
                try (ResultSet rs = ps.executeQuery()) {
                    while(rs.next()) {
                        Object[] row = {
                            rs.getString("booking_id"), rs.getString("student_name"),
                            rs.getString("resource_name"), rs.getTimestamp("start_time"),
                            rs.getTimestamp("end_time"), rs.getString("status")
                        };
                        view.addAdminRow(row);
                    }
                }
            } catch (SQLException ex) {
                view.updateDisplayError("🚨 DATABASE SEARCH PIPELINE FAULT: " + ex.getMessage());
            }
        }
    }

   
    class AdminUpdateHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int selectedRowIndex = view.getSelectedAdminRowIndex();
            if (selectedRowIndex != -1) {
                String targetBookingId = view.getAdminCellValue(selectedRowIndex, 0);
                String newSelectedRoom = view.getEditResourceInput();
                
                String sql = "UPDATE bookings SET resource_name = ? WHERE booking_id = ?";
                try (Connection conn = DatabaseConfig.getConnection();
                     PreparedStatement ps = conn.prepareStatement(sql)) {
                    
                    ps.setString(1, newSelectedRoom);
                    ps.setString(2, targetBookingId);
                    ps.executeUpdate();
                    
                    JOptionPane.showMessageDialog(view, "✨ Success: Booking Row [" + targetBookingId + "] moved to " + newSelectedRoom + " inside XAMPP!");
                    syncAdminLogs(); 
                    
                } catch (SQLException ex) {
                    view.updateDisplayError("🚨 XAMPP EDIT TRANSACTION REJECTED: " + ex.getMessage());
                }
            } else {
                JOptionPane.showMessageDialog(view, "Operational Error: Please highlight a table log entry row to modify first.", "Selection Missing", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    class TabGatekeeperHandler implements ChangeListener {
        @Override
        public void stateChanged(ChangeEvent e) {
            JTabbedPane sourceTabbedPane = (JTabbedPane) e.getSource();
            if (sourceTabbedPane.getSelectedIndex() == 1 && !isAdminAuthenticated) {
                view.selectTabPanelIndex(0);
                
                JPanel loginPanel = new JPanel(new java.awt.GridLayout(2, 2, 5, 5));
                JTextField usernameField = new JTextField();
                JPasswordField passwordField = new JPasswordField();
                loginPanel.add(new JLabel("Admin Username:")); loginPanel.add(usernameField);
                loginPanel.add(new JLabel("Security Password:")); loginPanel.add(passwordField);
                
                int option = JOptionPane.showConfirmDialog(view, loginPanel, "🛡️ Administrative Security Access Validation Required", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
                if (option == JOptionPane.OK_OPTION) {
                    if (authenticateAdmin(usernameField.getText().trim(), new String(passwordField.getPassword()))) {
                        isAdminAuthenticated = true;
                        view.selectTabPanelIndex(1);
                        syncAdminLogs();
                    } else {
                        JOptionPane.showMessageDialog(view, "❌ Access Denied: Invalid Administrative credentials.", "Security Violation Alert", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        }
    }

    private boolean authenticateAdmin(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ? AND role = 'ADMIN'";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username); ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        } catch (SQLException ex) { return false; }
    }

    class AdminMockDeleteHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int selectedRowIndex = view.getSelectedAdminRowIndex();
            if (selectedRowIndex != -1) {
                String targetId = view.getAdminCellValue(selectedRowIndex, 0);
                if (view.getAdminCellValue(selectedRowIndex, 5).equals("CANCELLED")) return;
                
                view.updateAdminRowStateValue(selectedRowIndex, "CANCELLED");
                
        
                JOptionPane.showMessageDialog(view, 
                    "🛡️ MOCK SOFT DELETE EXECUTED!\nBooking reference [" + targetId + "] mutated to CANCELLED locally.", 
                    "UI Mutated Successfully", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void loadRegisteredMembers() {
        view.clearStudentDropdown();
        String sql = "SELECT user_id, username FROM users WHERE role = 'STUDENT' ORDER BY user_id ASC";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                view.addStudentDropdownItem(rs.getString("user_id") + " - " + rs.getString("username"));
            }
        } catch (SQLException ex) {}
    }

    class CreateBookingHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if(view.getStudentNameInput().isEmpty()) return;
            String genId = "SZ-" + (int)(Math.random() * 9000 + 1000);
            LocalDateTime start = LocalDateTime.now();
            LocalDateTime end = start.plusHours(4);
            model = new BookingModel(genId, view.getStudentNameInput(), view.getResourceInput(), start, end, "ACTIVE");
            
            String sql = "INSERT INTO bookings (booking_id, student_name, resource_name, start_time, end_time, status) VALUES (?, ?, ?, ?, ?, ?)";
            try (Connection conn = DatabaseConfig.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, model.getBookingId()); ps.setString(2, model.getStudentName());
                ps.setString(3, model.getResourceName()); ps.setObject(4, start);
                ps.setObject(5, end); ps.setString(6, model.getStatus());
                ps.executeUpdate();
                
       
                String logPenaltySql = "INSERT INTO penalties (booking_id, minutes_late, penalty_amount) VALUES (?, ?, ?)";
                try(PreparedStatement psPen = conn.prepareStatement(logPenaltySql)) {
                    psPen.setString(1, model.getBookingId());
                    psPen.setInt(2, 30);
                    psPen.setDouble(3, model.calculateLatePenalty(30));
                    psPen.executeUpdate();
                }

                refreshUI();
                syncAdminLogs(); 
            } catch (SQLException ex) { view.updateDisplayError("🚨 DATABASE FAULT: " + ex.getMessage()); }
        }
    }

    class SoftDeleteHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (model == null) return;
            String sql = "UPDATE bookings SET status = 'CANCELLED' WHERE booking_id = ?";
            try (Connection conn = DatabaseConfig.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, model.getBookingId());
                ps.executeUpdate();
                model.performSoftDelete();
                syncAdminLogs(); 
            } catch (SQLException ex) {}
        }
    }

    class AdminSyncHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) { syncAdminLogs(); }
    }

    private void syncAdminLogs() {
        view.clearAdminTable();
        String sql = "SELECT * FROM bookings ORDER BY start_time DESC";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while(rs.next()) {
                Object[] row = {
                    rs.getString("booking_id"), rs.getString("student_name"),
                    rs.getString("resource_name"), rs.getTimestamp("start_time"),
                    rs.getTimestamp("end_time"), rs.getString("status")
                };
                view.addAdminRow(row); 
            }
        } catch (SQLException ex) {}
    }

    class PDFGenerationHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (model == null) return;
            try {
                String userHome = System.getProperty("user.home");
                File desktopFolder = new File(userHome, "Desktop");
                File pdfFile = new File(desktopFolder, "Booking_Pass_" + model.getBookingId() + ".pdf");
                Document document = new Document();
                PdfWriter.getInstance(document, new FileOutputStream(pdfFile));
                document.open();
                Font mainHeaderFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, Color.DARK_GRAY);
                Font sectionTitleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, new Color(13, 110, 253));
                Font tableHeaderFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);
                Font tableBodyFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);
                document.add(new Paragraph("STUDYZONE CENTRAL RESOURCE PASS", mainHeaderFont));
                document.add(new Paragraph("XAMPP Sync Pipeline Production Output\n\n"));
                Paragraph secTitle = new Paragraph("RESERVATION RECEIPT METRICS", sectionTitleFont);
                secTitle.setSpacingAfter(12);
                document.add(secTitle);
                PdfPTable dataTable = new PdfPTable(2);
                dataTable.setWidthPercentage(100f);
                addTableField(dataTable, "TRANSACTION TRACK ID", model.getBookingId(), tableHeaderFont, tableBodyFont);
                addTableField(dataTable, "STUDENT CLIENT IDENTITY", model.getStudentName(), tableHeaderFont, tableBodyFont);
                addTableField(dataTable, "RESERVED ASSET RESOURCE", model.getResourceName(), tableHeaderFont, tableBodyFont);
                addTableField(dataTable, "CURRENT SYSTEM LOG STATUS", model.getStatus(), tableHeaderFont, tableBodyFont);
                document.add(dataTable);
                document.close();
                view.updateDisplay("✨ SUCCESS: Pass written to Desktop location:\n" + pdfFile.getAbsolutePath());
            } catch (Exception ex) {}
        }
        private void addTableField(PdfPTable table, String fieldTitle, String fieldValue, Font headerStyle, Font bodyStyle) {
            PdfPCell cellHeader = new PdfPCell(new Phrase(fieldTitle, headerStyle));
            cellHeader.setBackgroundColor(new Color(60, 68, 78)); cellHeader.setPadding(6f);
            PdfPCell cellValue = new PdfPCell(new Phrase(fieldValue, bodyStyle));
            cellValue.setBackgroundColor(new Color(250, 250, 250)); cellValue.setPadding(6f);
            table.addCell(cellHeader); table.addCell(cellValue);
        }
    }

    private void refreshUI() {
        String receipt = 
              "============== STUDY ZONE CENTRAL MONITOR ==============\n"
            + " XAMPP Operational Status: Connected Natively -> Data Synced\n"
            + " Unique Transaction ID   : " + model.getBookingId() + "\n"
            + " Registered Student      : " + model.getStudentName() + "\n"
            + " Target Resource Block   : " + model.getResourceName() + "\n"
            + " Calculated Time Slots   : " + model.calculateTotalHours() + " Hours Reserve Unit\n"
            + " Evaluated Late Penalty  : RM " + model.calculateLatePenalty(30) + " (If 30m overdue)\n"
            + "========================================================";
        view.updateDisplay(receipt);
    }
}