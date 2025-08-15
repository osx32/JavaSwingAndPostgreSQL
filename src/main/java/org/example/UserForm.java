package org.example;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;


public class UserForm  extends JFrame{
    private JTextField txtFirstName, txtLastName, txtCity;
    private JFormattedTextField txtBirthDate;
    private JTable table;
    private DefaultTableModel model;

    private Connection conn;

    public UserForm(){
        // Add PostgreSQL connection
        connectDB();

        setTitle("User Registration Panel");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Up Panel (Form)
        JPanel panelForm = new JPanel(new GridLayout(5, 2, 10, 10));

        panelForm.add(new JLabel("Name:"));
        txtFirstName = new JTextField();
        panelForm.add(txtFirstName);

        panelForm.add(new JLabel("Last Name:"));
        txtLastName = new JTextField();
        panelForm.add(txtLastName);

        panelForm.add(new JLabel("City:"));
        txtCity = new JTextField();
        panelForm.add(txtCity);

        panelForm.add(new JLabel("Birth Date (YYYY-MM-DD):"));
        txtBirthDate = new JFormattedTextField();
        panelForm.add(txtBirthDate);

        add(panelForm, BorderLayout.NORTH);

        // Table
        model = new DefaultTableModel(new String[]{"ID", "First Name", "Last Name", "City", "Birth Date"}, 0);
        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // Down Panel (Buttons)
        JPanel panelButtons = new JPanel();
        JButton btnSave = new JButton("Save");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnList = new JButton("List");

        panelButtons.add(btnSave);
        panelButtons.add(btnUpdate);
        panelButtons.add(btnDelete);
        panelButtons.add(btnList);
        add(panelButtons, BorderLayout.SOUTH);

        // Buttons Actions
        btnSave.addActionListener(e -> saveUser());
        btnUpdate.addActionListener(e -> updateUser());
        btnDelete.addActionListener(e -> deleteUser());
        btnList.addActionListener(e -> listUsers());

        // Fill the form when select the table row
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e){
                int row = table.getSelectedRow();
                txtFirstName.setText(model.getValueAt(row, 1).toString());
                txtLastName.setText(model.getValueAt(row, 2).toString());
                txtCity.setText(model.getValueAt(row, 3).toString());
                txtBirthDate.setText(model.getValueAt(row, 4).toString());
            }
        });
        setVisible(true);

    }

    //PostgreSQL connection
    private void connectDB(){
        try{
            String url = "jdbc:postgresql://localhost:5432/postgres";
            String user = "postgres";
            String password = "mysecretpassword";
            Class.forName("org.postgresql.Driver");
            conn = DriverManager.getConnection(url, user, password);
            System.out.println("Connected to database successfully");
        }
        catch(SQLException | ClassNotFoundException ex){
            ex.printStackTrace();
        }
    }


    // Add Person
    private void saveUser(){
        String sql = "INSERT INTO users(first_name, last_name, city, birth_date) VALUES (?, ?, ?, ?)";
        try(PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setString(1, txtFirstName.getText());
            ps.setString(2, txtLastName.getText());
            ps.setString(3, txtCity.getText());
            ps.setDate(4, Date.valueOf(txtBirthDate.getText()));
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this,"Added successfully!");
            listUsers();
        }
        catch (SQLException ex){
            ex.printStackTrace();
        }
    }

    // Update Person
    private void updateUser(){
        int row = table.getSelectedRow();
        if(row == -1){
            JOptionPane.showMessageDialog(this, "Select the record with ID that you want to update ");
            return;
        }
        int id = Integer.parseInt(model.getValueAt(row, 0).toString());
        String sql = "UPDATE users SET first_name=?, last_name=?, city=?, birth_date=? WHERE id=?";
        try(PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setString(1, txtFirstName.getText());
            ps.setString(2, txtLastName.getText());
            ps.setString(3, txtCity.getText());
            ps.setDate(4, Date.valueOf(txtBirthDate.getText()));
            ps.setInt(5, id);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Updated successfully!");
            listUsers();
        }
        catch(SQLException ex){
            ex.printStackTrace();
        }
    }

    // Delete User
    private void deleteUser(){
        int row = table.getSelectedRow();
        if(row == -1){
            JOptionPane.showMessageDialog(this, "Select the record with ID that you want to delete ");
            return;
        }
        int id = Integer.parseInt(model.getValueAt(row, 0).toString());
        String sql = "DELETE FROM users WHERE id=?";
        try(PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setInt(1, id);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Record deleted successfully!");
            listUsers();
        }
        catch (SQLException ex){
            ex.printStackTrace();
        }
    }

    //List Users
    private void listUsers(){
        model.setRowCount(0);
        String sql = "SELECT * FROM users ORDER BY id";
        try(Statement st = conn.createStatement();ResultSet rs = st.executeQuery(sql)){
            while(rs.next()){
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("city"),
                        rs.getString("birth_date")
                });
            }
        }
        catch (SQLException ex){
            ex.printStackTrace();
        }
    }

    // Main
    public static void main(String[] args){
        SwingUtilities.invokeLater(UserForm::new);
    }
}
