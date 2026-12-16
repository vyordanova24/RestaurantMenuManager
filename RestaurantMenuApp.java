import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.sql.*;

public class RestaurantMenuApp extends Frame implements ActionListener {

    // ===== PERSONAL DETAILS (shown in the window title) =====
    private static final String STUDENT_NAME  = "Vanesa Boykova Yordanova";
    private static final String STUDENT_ID    = "24180116";
    private static final String PROJECT_TOPIC = "Restaurant Menu Manager";

    // ===== DATABASE CONNECTION (Windows Authentication + SQLEXPRESS) =====
    private static final String DB_URL =
    "jdbc:sqlserver://localhost:1433;"
    + "databaseName=RestaurantMenuDB;"
    + "integratedSecurity=true;"
    + "encrypt=true;"
    + "trustServerCertificate=true;";

    private Connection connection;

    // ===== GUI COMPONENTS =====
    private TextField tfId, tfName, tfPrice, tfCalories;
    private Choice chCategory;
    private TextArea taDisplay;
    private Button btnInsert, btnSelect, btnDelete, btnUpdate, btnClear;

    public RestaurantMenuApp() {
        // ---------- Window title with personal details ----------
        setTitle("Restaurant Menu Manager – " + STUDENT_NAME
                + " (" + STUDENT_ID + ") – " + PROJECT_TOPIC);

        // ---------- Menu bar ----------
        MenuBar menuBar = new MenuBar();

        Menu fileMenu = new Menu("File");
        MenuItem exitItem = new MenuItem("Exit");
        exitItem.addActionListener(e -> {
            closeConnection();
            System.exit(0);
        });
        fileMenu.add(exitItem);
        menuBar.add(fileMenu);

        Menu actionMenu = new Menu("Actions");
        MenuItem miInsert = new MenuItem("Insert Item");
        MenuItem miSelect = new MenuItem("Display All Items");
        MenuItem miDelete = new MenuItem("Delete Item");
        MenuItem miUpdate = new MenuItem("Update Item");
        miInsert.addActionListener(e -> insertItem());
        miSelect.addActionListener(e -> displayItems());
        miDelete.addActionListener(e -> deleteItem());
        miUpdate.addActionListener(e -> updateItem());
        actionMenu.add(miInsert);
        actionMenu.add(miSelect);
        actionMenu.add(miDelete);
        actionMenu.add(miUpdate);
        menuBar.add(actionMenu);

        setMenuBar(menuBar);

        // ---------- Layout ----------
        setLayout(new BorderLayout(10, 10));

        // ----- Input panel (5 rows x 2 cols) -----
        Panel inputPanel = new Panel(new GridLayout(5, 2, 5, 5));

        inputPanel.add(new Label("Item ID (for Update/Delete):"));
        tfId = new TextField(20);
        inputPanel.add(tfId);

        inputPanel.add(new Label("Name:"));
        tfName = new TextField(20);
        inputPanel.add(tfName);

        inputPanel.add(new Label("Category:"));
        chCategory = new Choice();
        chCategory.add("Starter");
        chCategory.add("Main");
        chCategory.add("Dessert");
        chCategory.add("Drink");
        inputPanel.add(chCategory);

        inputPanel.add(new Label("Price:"));
        tfPrice = new TextField(20);
        inputPanel.add(tfPrice);

        inputPanel.add(new Label("Calories:"));
        tfCalories = new TextField(20);
        inputPanel.add(tfCalories);

        add(inputPanel, BorderLayout.NORTH);

        // ----- Button panel -----
        Panel buttonPanel = new Panel(new FlowLayout());
        btnInsert = new Button("Insert");
        btnSelect = new Button("Display All");
        btnDelete = new Button("Delete");
        btnUpdate = new Button("Update");
        btnClear  = new Button("Clear Fields");

        btnInsert.addActionListener(this);
        btnSelect.addActionListener(this);
        btnDelete.addActionListener(this);
        btnUpdate.addActionListener(this);
        btnClear.addActionListener(e -> clearFields());

        buttonPanel.add(btnInsert);
        buttonPanel.add(btnSelect);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnClear);
        add(buttonPanel, BorderLayout.CENTER);

        // ----- Output area -----
        taDisplay = new TextArea(15, 90);
        taDisplay.setEditable(false);
        add(taDisplay, BorderLayout.SOUTH);

        // ---------- Window closing ----------
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                closeConnection();
                System.exit(0);
            }
        });

        setSize(950, 750);
        setVisible(true);

        // ---------- Connect ----------
        connectToDatabase();
    }

    // ================= DATABASE CONNECTION =================
    private void connectToDatabase() {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            connection = DriverManager.getConnection(DB_URL);
            taDisplay.append("✅ Connected to RestaurantMenuDB.\n");
        } catch (Exception ex) {
            taDisplay.append("❌ Connection failed: " + ex.getMessage() + "\n");
            ex.printStackTrace();
        }
    }

    private void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    // ================= INSERT =================
    private void insertItem() {
        String name     = tfName.getText().trim();
        String category = chCategory.getSelectedItem();
        String priceTxt = tfPrice.getText().trim();
        String calTxt   = tfCalories.getText().trim();

        if (name.isEmpty() || priceTxt.isEmpty() || calTxt.isEmpty()) {
            taDisplay.append("⚠ Please fill in Name, Price and Calories.\n");
            return;
        }

        BigDecimal price;
        int calories;
        try {
            price    = new BigDecimal(priceTxt);
            calories = Integer.parseInt(calTxt);
        } catch (NumberFormatException ex) {
            taDisplay.append("⚠ Price must be a number and Calories must be an integer.\n");
            return;
        }

        String sql = "INSERT INTO MenuItems (Name, Category, Price, Calories) "
                   + "VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, category);
            ps.setBigDecimal(3, price);
            ps.setInt(4, calories);

            int rows = ps.executeUpdate();
            taDisplay.append("✅ Inserted " + rows + " menu item(s).\n");
            clearFields();
            displayItems();
        } catch (SQLException ex) {
            taDisplay.append("❌ Insert error: " + ex.getMessage() + "\n");
        }
    }

    // ================= SELECT =================
    private void displayItems() {
        String sql = "SELECT ItemID, Name, Category, Price, Calories "
                   + "FROM MenuItems ORDER BY ItemID";
        try (Statement stmt = connection.createStatement();
             ResultSet rs   = stmt.executeQuery(sql)) {

            StringBuilder sb = new StringBuilder();
            sb.append(String.format("%-6s %-28s %-12s %-10s %-8s%n",
                    "ID", "Name", "Category", "Price", "Calories"));
            sb.append("-".repeat(72)).append("\n");

            while (rs.next()) {
                sb.append(String.format("%-6d %-28s %-12s %-10.2f %-8d%n",
                        rs.getInt("ItemID"),
                        rs.getString("Name"),
                        rs.getString("Category"),
                        rs.getBigDecimal("Price"),
                        rs.getInt("Calories")));
            }
            taDisplay.setText(sb.toString());
        } catch (SQLException ex) {
            taDisplay.append("❌ Select error: " + ex.getMessage() + "\n");
        }
    }

    // ================= DELETE =================
    private void deleteItem() {
        String idTxt = tfId.getText().trim();
        if (idTxt.isEmpty()) {
            taDisplay.append("⚠ Please enter an Item ID to delete.\n");
            return;
        }

        int id;
        try {
            id = Integer.parseInt(idTxt);
        } catch (NumberFormatException ex) {
            taDisplay.append("⚠ Item ID must be an integer.\n");
            return;
        }

        String sql = "DELETE FROM MenuItems WHERE ItemID = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            taDisplay.append("🗑 Deleted " + rows + " menu item(s).\n");
            clearFields();
            displayItems();
        } catch (SQLException ex) {
            taDisplay.append("❌ Delete error: " + ex.getMessage() + "\n");
        }
    }

    // ================= UPDATE (optional advanced part) =================
    private void updateItem() {
        String idTxt    = tfId.getText().trim();
        String name     = tfName.getText().trim();
        String category = chCategory.getSelectedItem();
        String priceTxt = tfPrice.getText().trim();
        String calTxt   = tfCalories.getText().trim();

        if (idTxt.isEmpty() || name.isEmpty()
                || priceTxt.isEmpty() || calTxt.isEmpty()) {
            taDisplay.append("⚠ For Update, fill in Item ID, Name, Price and Calories.\n");
            return;
        }

        int id, calories;
        BigDecimal price;
        try {
            id       = Integer.parseInt(idTxt);
            price    = new BigDecimal(priceTxt);
            calories = Integer.parseInt(calTxt);
        } catch (NumberFormatException ex) {
            taDisplay.append("⚠ ID/Calories must be integers and Price a number.\n");
            return;
        }

        String sql = "UPDATE MenuItems SET Name = ?, Category = ?, Price = ?, Calories = ? "
                   + "WHERE ItemID = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, category);
            ps.setBigDecimal(3, price);
            ps.setInt(4, calories);
            ps.setInt(5, id);

            int rows = ps.executeUpdate();
            taDisplay.append("✏ Updated " + rows + " menu item(s).\n");
            clearFields();
            displayItems();
        } catch (SQLException ex) {
            taDisplay.append("❌ Update error: " + ex.getMessage() + "\n");
        }
    }

    // ================= CLEAR FIELDS =================
    private void clearFields() {
        tfId.setText("");
        tfName.setText("");
        tfPrice.setText("");
        tfCalories.setText("");
        chCategory.select(0);
    }

    // ================= BUTTON HANDLER =================
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnInsert)      insertItem();
        else if (e.getSource() == btnSelect) displayItems();
        else if (e.getSource() == btnDelete) deleteItem();
        else if (e.getSource() == btnUpdate) updateItem();
    }

    // ================= MAIN =================
    public static void main(String[] args) {
        new RestaurantMenuApp();
    }
}