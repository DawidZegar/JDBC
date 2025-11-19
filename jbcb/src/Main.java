import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class Main extends JFrame {

    private static final String URL = "jdbc:mysql://localhost:3306/biblioteka";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private JTable table;
    private DefaultTableModel model;
    private JTextField tytulField;
    private JTextField autorField;
    private JTextField rokField;

    public Main() {
        setTitle("Księgozbiór – Aplikacja CRUD (Swing + MySQL)");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        model = new DefaultTableModel(new String[]{"ID", "Tytuł", "Autor", "Rok"}, 0);
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel formPanel = new JPanel(new GridLayout(4, 2));

        formPanel.add(new JLabel("Tytuł:"));
        tytulField = new JTextField();
        formPanel.add(tytulField);

        formPanel.add(new JLabel("Autor:"));
        autorField = new JTextField();
        formPanel.add(autorField);

        formPanel.add(new JLabel("Rok wydania:"));
        rokField = new JTextField();
        formPanel.add(rokField);

        add(formPanel, BorderLayout.NORTH);

        JPanel buttons = new JPanel();

        JButton addBtn = new JButton("Dodaj");
        JButton updateBtn = new JButton("Aktualizuj");
        JButton deleteBtn = new JButton("Usuń");

        buttons.add(addBtn);
        buttons.add(updateBtn);
        buttons.add(deleteBtn);

        add(buttons, BorderLayout.SOUTH);




        addBtn.addActionListener(e -> dodajKsiazke());

        updateBtn.addActionListener(e -> aktualizujKsiazke());

        deleteBtn.addActionListener(e -> usunKsiazke());

        odswiezTabele();
    }
    

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    private void dodajKsiazke() {
        String tytul = tytulField.getText();
        String autor = autorField.getText();
        String rokStr = rokField.getText();

        if (tytul.isEmpty() || autor.isEmpty() || rokStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Uzupełnij wszystkie pola.");
            return;
        }

        try {
            int rok = Integer.parseInt(rokStr);
            String sql = "INSERT INTO ksiazki (tytul, autor, rok_wydania) VALUES (?, ?, ?)";

            try (Connection conn = connect();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, tytul);
                ps.setString(2, autor);
                ps.setInt(3, rok);

                ps.executeUpdate();
            }

            odswiezTabele();
            wyczyscPola();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Rok musi być liczbą!");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Błąd bazy danych: " + ex.getMessage());
        }
    }

    private void aktualizujKsiazke() {
        int selected = table.getSelectedRow();
        if (selected == -1) {
            JOptionPane.showMessageDialog(this, "Wybierz książkę z tabeli.");
            return;
        }

        int id = Integer.parseInt(model.getValueAt(selected, 0).toString());
        String tytul = tytulField.getText();
        String autor = autorField.getText();
        String rokStr = rokField.getText();

        if (tytul.isEmpty() || autor.isEmpty() || rokStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Uzupełnij wszystkie pola.");
            return;
        }

        try {
            int rok = Integer.parseInt(rokStr);
            String sql = "UPDATE ksiazki SET tytul=?, autor=?, rok_wydania=? WHERE id=?";

            try (Connection conn = connect();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, tytul);
                ps.setString(2, autor);
                ps.setInt(3, rok);
                ps.setInt(4, id);

                ps.executeUpdate();
            }

            odswiezTabele();
            wyczyscPola();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Rok musi być liczbą!");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Błąd bazy: " + ex.getMessage());
        }
    }

    private void usunKsiazke() {
        int selected = table.getSelectedRow();
        if (selected == -1) {
            JOptionPane.showMessageDialog(this, "Wybierz książkę do usunięcia.");
            return;
        }

        int id = Integer.parseInt(model.getValueAt(selected, 0).toString());

        String sql = "DELETE FROM ksiazki WHERE id=?";

        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

            odswiezTabele();
            wyczyscPola();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Błąd bazy: " + ex.getMessage());
        }
    }

    private void odswiezTabele() {
        model.setRowCount(0); // Czyścimy tabelę

        String sql = "SELECT * FROM ksiazki";

        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("tytul"),
                        rs.getString("autor"),
                        rs.getInt("rok_wydania")
                });
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Błąd podczas odświeżania: " + ex.getMessage());
        }
    }

    private void wyczyscPola() {
        tytulField.setText("");
        autorField.setText("");
        rokField.setText("");
    }


    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}
