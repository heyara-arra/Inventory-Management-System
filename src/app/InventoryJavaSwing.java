package app;

import item.general_item;
import item.specialized_item;
import item.InvalidExpiryDateException;
import model.Item;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;

import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class InventoryJavaSwing extends JFrame {

    // ==========================================
    // ADMIN LOGIN
    // ==========================================

    private static final String ADMIN_USERNAME = "TizLla";
    private static final String ADMIN_PASSWORD = "12345678";

    private static final String ADMIN_IMAGE =
        "image/admin.png";

    // ==========================================
    // THEME COLORS
    // ==========================================

    private static final Color NAVY =
        new Color(27, 38, 59);

    private static final Color NAVY_LIGHT =
        new Color(42, 56, 82);

    private static final Color BACKGROUND =
        new Color(244, 246, 250);

    private static final Color WHITE = Color.WHITE;

    private static final Color BLUE =
        new Color(69, 130, 245);

    private static final Color PURPLE =
        new Color(145, 102, 220);

    private static final Color ORANGE =
        new Color(245, 157, 66);

    private static final Color GREEN =
        new Color(54, 177, 132);

    private static final Color RED =
        new Color(220, 75, 85);

    private static final Color TEXT =
        new Color(42, 48, 61);

    private static final Color MUTED =
        new Color(135, 143, 157);

    private static final Color BORDER =
        new Color(229, 233, 240);

    // ==========================================
    // INVENTORY DATA
    // ==========================================

    private List<general_item> inventory =
        new ArrayList<>();

    // ==========================================
    // MAIN LAYOUT
    // ==========================================

    private CardLayout pageLayout;
    private JPanel pageContainer;

    private JButton activeNavButton;

    private JLabel pageLabel;

    // ==========================================
    // DASHBOARD LABELS
    // ==========================================

    private JLabel totalProductsValue;
    private JLabel totalQuantityValue;
    private JLabel expiringValue;
    private JLabel lowStockValue;

    private DefaultTableModel recentModel;

    // ==========================================
    // TABLES
    // ==========================================

    private DefaultTableModel productsModel;
    private DefaultTableModel inventoryModel;
    private DefaultTableModel expiringModel;

    private JTable productsTable;
    private JTable inventoryTable;
    private JTable expiringTable;

    private JTextField searchField;

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public InventoryJavaSwing() {

        setTitle("TIZLLA | Inventory Management System");
        setSize(1200, 750);
        setMinimumSize(new Dimension(1000, 650));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        try {

            inventory = InventoryFile.loadInventory();

            if (inventory == null) {
                inventory = new ArrayList<>();
            }

        } catch (Exception e) {

            inventory = new ArrayList<>();

            JOptionPane.showMessageDialog(
                this,
                "Unable to load inventory: " + e.getMessage(),
                "Loading Error",
                JOptionPane.ERROR_MESSAGE
            );
        }

        initializeModels();

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BACKGROUND);

        mainPanel.add(createSidebar(), BorderLayout.WEST);

        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(BACKGROUND);

        rightPanel.add(createTopbar(), BorderLayout.NORTH);

        pageLayout = new CardLayout();

        pageContainer = new JPanel(pageLayout);
        pageContainer.setBackground(BACKGROUND);

        pageContainer.add(
            createDashboardPage(),
            "Dashboard"
        );

        pageContainer.add(
            createProductsPage(),
            "Products"
        );

        pageContainer.add(
            createInventoryPage(),
            "Inventory"
        );

        pageContainer.add(
            createExpiringPage(),
            "Expiring Items"
        );

        pageContainer.add(
            createSettingsPage(),
            "Settings"
        );

        rightPanel.add(
            pageContainer,
            BorderLayout.CENTER
        );

        mainPanel.add(
            rightPanel,
            BorderLayout.CENTER
        );

        add(mainPanel);

        refreshAllTables();

        showPage("Dashboard", null);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    // ==========================================
    // LOGIN SCREEN
    // ==========================================

    private static boolean showLoginScreen() {

        final boolean[] authenticated = {false};

        JDialog login = new JDialog(
            (Frame) null,
            "TIZLLA | Administrator Login",
            true
        );

        login.setSize(850, 530);
        login.setResizable(false);
        login.setDefaultCloseOperation(
            JDialog.DISPOSE_ON_CLOSE
        );

        login.setLocationRelativeTo(null);

        JPanel main = new JPanel(new GridLayout(1, 2));
        main.setBackground(WHITE);

        // LEFT SIDE - BRANDING AND IMAGE

        JPanel leftPanel = new JPanel();
        leftPanel.setBackground(NAVY);
        leftPanel.setLayout(
            new BoxLayout(leftPanel, BoxLayout.Y_AXIS)
        );

        leftPanel.setBorder(
            new EmptyBorder(35, 30, 35, 30)
        );

        JLabel brand = new JLabel("TIZLLA");
        brand.setFont(
            new Font("SansSerif", Font.BOLD, 34)
        );
        brand.setForeground(WHITE);
        brand.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel(
            "INVENTORY MANAGEMENT SYSTEM"
        );

        subtitle.setFont(
            new Font("SansSerif", Font.PLAIN, 10)
        );

        subtitle.setForeground(
            new Color(180, 192, 210)
        );

        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel groupPicture = new JLabel();

        groupPicture.setAlignmentX(
            Component.CENTER_ALIGNMENT
        );

        ImageIcon originalIcon = loadAdminImage();

        if (originalIcon != null) {

            Image image = originalIcon.getImage()
                .getScaledInstance(
                    280,
                    230,
                    Image.SCALE_SMOOTH
                );

            groupPicture.setIcon(new ImageIcon(image));

        } else {

            groupPicture.setText("TIZLLA ADMIN");
            groupPicture.setForeground(WHITE);
            groupPicture.setFont(
                new Font("SansSerif", Font.BOLD, 18)
            );
        }

        JLabel welcome = new JLabel(
            "Welcome to TIZLLA"
        );

        welcome.setFont(
            new Font("SansSerif", Font.BOLD, 18)
        );

        welcome.setForeground(WHITE);
        welcome.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel description = new JLabel(
            "Manage your inventory in one place."
        );

        description.setFont(
            new Font("SansSerif", Font.PLAIN, 11)
        );

        description.setForeground(
            new Color(180, 192, 210)
        );

        description.setAlignmentX(Component.CENTER_ALIGNMENT);

        leftPanel.add(Box.createVerticalGlue());
        leftPanel.add(brand);
        leftPanel.add(Box.createVerticalStrut(5));
        leftPanel.add(subtitle);
        leftPanel.add(Box.createVerticalStrut(30));
        leftPanel.add(groupPicture);
        leftPanel.add(Box.createVerticalStrut(25));
        leftPanel.add(welcome);
        leftPanel.add(Box.createVerticalStrut(8));
        leftPanel.add(description);
        leftPanel.add(Box.createVerticalGlue());

        // RIGHT SIDE - LOGIN FORM

        JPanel rightPanel = new JPanel();
        rightPanel.setBackground(WHITE);

        rightPanel.setLayout(
            new BoxLayout(rightPanel, BoxLayout.Y_AXIS)
        );

        rightPanel.setBorder(
            new EmptyBorder(65, 45, 50, 45)
        );

        JLabel loginTitle = new JLabel("Admin Login");

        loginTitle.setFont(
            new Font("SansSerif", Font.BOLD, 27)
        );

        loginTitle.setForeground(TEXT);

        JLabel loginSubtitle = new JLabel(
            "Sign in to access your dashboard."
        );

        loginSubtitle.setFont(
            new Font("SansSerif", Font.PLAIN, 12)
        );

        loginSubtitle.setForeground(MUTED);

        JTextField usernameField = new JTextField();

        JPasswordField passwordField =
            new JPasswordField();

        styleLoginField(usernameField);
        styleLoginField(passwordField);

        JCheckBox showPassword = new JCheckBox(
            "Show password"
        );

        showPassword.setBackground(WHITE);
        showPassword.setForeground(MUTED);

        showPassword.setFont(
            new Font("SansSerif", Font.PLAIN, 11)
        );

        showPassword.addActionListener(e -> {

            if (showPassword.isSelected()) {
                passwordField.setEchoChar((char) 0);
            } else {
                passwordField.setEchoChar('•');
            }
        });

        JButton signInButton = new JButton("SIGN IN");

        signInButton.setFont(
            new Font("SansSerif", Font.BOLD, 12)
        );

        signInButton.setForeground(WHITE);
        signInButton.setBackground(BLUE);
        signInButton.setFocusPainted(false);

        signInButton.setBorder(
            new EmptyBorder(13, 15, 13, 15)
        );

        signInButton.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );

        signInButton.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        signInButton.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 45)
        );

        JLabel footer = new JLabel(
            "TIZLLA Inventory System  |  Administrator"
        );

        footer.setFont(
            new Font("SansSerif", Font.PLAIN, 10)
        );

        footer.setForeground(MUTED);

        // LOGIN VALIDATION

        ActionListener loginAction = e -> {

            String username =
                usernameField.getText().trim();

            String password =
                new String(passwordField.getPassword());

            if (username.equals(ADMIN_USERNAME)
                    && password.equals(ADMIN_PASSWORD)) {

                authenticated[0] = true;

                login.dispose();

            } else {

                JOptionPane.showMessageDialog(
                    login,
                    "Incorrect username or password.",
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE
                );

                passwordField.setText("");
                passwordField.requestFocus();
            }
        };

        signInButton.addActionListener(loginAction);

        passwordField.addActionListener(loginAction);

        rightPanel.add(loginTitle);
        rightPanel.add(Box.createVerticalStrut(8));
        rightPanel.add(loginSubtitle);

        rightPanel.add(Box.createVerticalStrut(35));

        rightPanel.add(createLoginLabel("USERNAME"));
        rightPanel.add(Box.createVerticalStrut(7));
        rightPanel.add(usernameField);

        rightPanel.add(Box.createVerticalStrut(20));

        rightPanel.add(createLoginLabel("PASSWORD"));
        rightPanel.add(Box.createVerticalStrut(7));
        rightPanel.add(passwordField);

        rightPanel.add(Box.createVerticalStrut(10));
        rightPanel.add(showPassword);

        rightPanel.add(Box.createVerticalStrut(25));
        rightPanel.add(signInButton);

        rightPanel.add(Box.createVerticalGlue());

        rightPanel.add(footer);

        main.add(leftPanel);
        main.add(rightPanel);

        login.add(main);

        login.setVisible(true);

        return authenticated[0];
    }

    private static JLabel createLoginLabel(String text) {

        JLabel label = new JLabel(text);

        label.setFont(
            new Font("SansSerif", Font.BOLD, 10)
        );

        label.setForeground(MUTED);

        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        return label;
    }

    private static void styleLoginField(JTextField field) {

        field.setFont(
            new Font("SansSerif", Font.PLAIN, 13)
        );

        field.setPreferredSize(
            new Dimension(250, 42)
        );

        field.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 42)
        );

        field.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(9, 11, 9, 11)
            )
        );
    }

    // ==========================================
    // ADMIN IMAGE
    // ==========================================

    private static ImageIcon loadAdminImage() {

        File imageFile = new File(ADMIN_IMAGE);

        if (!imageFile.exists()) {
            imageFile = new File("src/" + ADMIN_IMAGE);
        }

        if (imageFile.exists()) {
            return new ImageIcon(imageFile.getAbsolutePath());
        }

        return null;
    }

    private ImageIcon getAdminIcon(int width, int height) {

        ImageIcon icon = loadAdminImage();

        if (icon == null) {
            return null;
        }

        Image image = icon.getImage().getScaledInstance(
            width,
            height,
            Image.SCALE_SMOOTH
        );

        return new ImageIcon(image);
    }

    // ==========================================
    // ADMIN PROFILE
    // ==========================================

    private void showAdminProfile() {

        JDialog profile = new JDialog(
            this,
            "Admin Profile",
            true
        );

        profile.setSize(420, 470);
        profile.setResizable(false);
        profile.setLocationRelativeTo(this);

        JPanel main = new JPanel();
        main.setBackground(WHITE);

        main.setLayout(
            new BoxLayout(main, BoxLayout.Y_AXIS)
        );

        main.setBorder(
            new EmptyBorder(30, 35, 30, 35)
        );

        JLabel title = new JLabel("Administrator Profile");

        title.setFont(
            new Font("SansSerif", Font.BOLD, 21)
        );

        title.setForeground(TEXT);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel picture = new JLabel();

        picture.setAlignmentX(Component.CENTER_ALIGNMENT);

        ImageIcon icon = getAdminIcon(170, 150);

        if (icon != null) {
            picture.setIcon(icon);
        } else {
            picture.setText("TIZLLA ADMIN");
            picture.setForeground(MUTED);
        }

        JLabel username = new JLabel(ADMIN_USERNAME);

        username.setFont(
            new Font("SansSerif", Font.BOLD, 22)
        );

        username.setForeground(TEXT);
        username.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel role = new JLabel("Administrator");

        role.setFont(
            new Font("SansSerif", Font.PLAIN, 13)
        );

        role.setForeground(MUTED);
        role.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel details = createWhitePanel();

        details.setLayout(
            new BoxLayout(details, BoxLayout.Y_AXIS)
        );

        details.setBorder(
            new EmptyBorder(15, 20, 15, 20)
        );

        details.add(createProfileLine(
            "Username", ADMIN_USERNAME
        ));

        details.add(Box.createVerticalStrut(12));

        details.add(createProfileLine(
            "Account Type", "Administrator"
        ));

        details.add(Box.createVerticalStrut(12));

        details.add(createProfileLine(
            "System", "TIZLLA Inventory"
        ));

        JButton closeButton = createButton(
            "Close",
            BLUE,
            WHITE
        );

        closeButton.setAlignmentX(
            Component.CENTER_ALIGNMENT
        );

        closeButton.addActionListener(e ->
            profile.dispose()
        );

        main.add(title);
        main.add(Box.createVerticalStrut(25));
        main.add(picture);
        main.add(Box.createVerticalStrut(15));
        main.add(username);
        main.add(Box.createVerticalStrut(5));
        main.add(role);
        main.add(Box.createVerticalStrut(25));
        main.add(details);
        main.add(Box.createVerticalStrut(25));
        main.add(closeButton);

        profile.add(main);
        profile.setVisible(true);
    }

    private JLabel createProfileLine(
            String label,
            String value) {

        JLabel line = new JLabel(
            label + "     :     " + value
        );

        line.setFont(
            new Font("SansSerif", Font.PLAIN, 12)
        );

        line.setForeground(TEXT);

        return line;
    }

    // ==========================================
    // TABLE MODELS
    // ==========================================

    private void initializeModels() {

        productsModel = new DefaultTableModel(
            new String[]{
                "No.", "Product Name", "Quantity",
                "Price", "Expiry Date", "Type"
            }, 0
        ) {
            @Override
            public boolean isCellEditable(
                    int row,
                    int column) {
                return false;
            }
        };

        inventoryModel = new DefaultTableModel(
            new String[]{
                "No.", "Product Name", "Quantity",
                "Price", "Stock Status"
            }, 0
        ) {
            @Override
            public boolean isCellEditable(
                    int row,
                    int column) {
                return false;
            }
        };

        expiringModel = new DefaultTableModel(
            new String[]{
                "No.", "Product Name", "Quantity",
                "Price", "Expiry Date"
            }, 0
        ) {
            @Override
            public boolean isCellEditable(
                    int row,
                    int column) {
                return false;
            }
        };

        recentModel = new DefaultTableModel(
            new String[]{
                "Product Name", "Quantity", "Price"
            }, 0
        ) {
            @Override
            public boolean isCellEditable(
                    int row,
                    int column) {
                return false;
            }
        };
    }

    // ==========================================
    // SIDEBAR
    // ==========================================

    private JPanel createSidebar() {

        JPanel sidebar = new JPanel();

        sidebar.setPreferredSize(
            new Dimension(225, 0)
        );

        sidebar.setBackground(NAVY);

        sidebar.setLayout(
            new BoxLayout(sidebar, BoxLayout.Y_AXIS)
        );

        sidebar.setBorder(
            new EmptyBorder(25, 18, 20, 18)
        );

        JLabel brand = new JLabel("TIZLLA");

        brand.setFont(
            new Font("SansSerif", Font.BOLD, 27)
        );

        brand.setForeground(WHITE);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel brandSubtitle = new JLabel(
            "INVENTORY SYSTEM"
        );

        brandSubtitle.setFont(
            new Font("SansSerif", Font.PLAIN, 10)
        );

        brandSubtitle.setForeground(
            new Color(170, 182, 204)
        );

        brandSubtitle.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        sidebar.add(brand);
        sidebar.add(Box.createVerticalStrut(3));
        sidebar.add(brandSubtitle);

        sidebar.add(Box.createVerticalStrut(45));

        JLabel menuLabel = new JLabel("MAIN MENU");

        menuLabel.setFont(
            new Font("SansSerif", Font.BOLD, 10)
        );

        menuLabel.setForeground(
            new Color(150, 163, 187)
        );

        menuLabel.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        sidebar.add(menuLabel);
        sidebar.add(Box.createVerticalStrut(15));

        addNavigationButton(sidebar, "Dashboard", "▦");
        addNavigationButton(sidebar, "Products", "▤");
        addNavigationButton(sidebar, "Inventory", "▣");
        addNavigationButton(sidebar, "Expiring Items", "◷");
        addNavigationButton(sidebar, "Settings", "⚙");

        sidebar.add(Box.createVerticalGlue());

        JLabel footer = new JLabel(
            "TIZLLA Inventory v1.0"
        );

        footer.setFont(
            new Font("SansSerif", Font.PLAIN, 10)
        );

        footer.setForeground(
            new Color(150, 163, 187)
        );

        footer.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(footer);

        return sidebar;
    }

    private void addNavigationButton(
            JPanel sidebar,
            String pageName,
            String symbol) {

        JButton button = new JButton(
            symbol + "    " + pageName
        );

        button.setFont(
            new Font("SansSerif", Font.PLAIN, 13)
        );

        button.setForeground(
            new Color(210, 218, 230)
        );

        button.setBackground(NAVY);

        button.setHorizontalAlignment(
            SwingConstants.LEFT
        );

        button.setFocusPainted(false);

        button.setBorder(
            new EmptyBorder(13, 14, 13, 10)
        );

        button.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 45)
        );

        button.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        button.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );

        button.addActionListener(e ->
            showPage(pageName, button)
        );

        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(7));
    }

    private void showPage(
            String pageName,
            JButton button) {

        pageLayout.show(pageContainer, pageName);

        if (pageLabel != null) {
            pageLabel.setText("  " + pageName);
        }

        if (activeNavButton != null) {

            activeNavButton.setBackground(NAVY);

            activeNavButton.setForeground(
                new Color(210, 218, 230)
            );
        }

        if (button != null) {
            activeNavButton = button;
        }

        if (activeNavButton != null) {

            activeNavButton.setBackground(NAVY_LIGHT);
            activeNavButton.setForeground(WHITE);
        }

        refreshAllTables();
    }

    // ==========================================
    // TOPBAR
    // ==========================================

    private JPanel createTopbar() {

        JPanel topbar = new JPanel(new BorderLayout());

        topbar.setBackground(WHITE);

        topbar.setPreferredSize(
            new Dimension(0, 65)
        );

        topbar.setBorder(
            BorderFactory.createMatteBorder(
                0, 0, 1, 0, BORDER
            )
        );

        pageLabel = new JLabel(
            "  Dashboard"
        );

        pageLabel.setFont(
            new Font("SansSerif", Font.BOLD, 16)
        );

        pageLabel.setForeground(TEXT);

        // ADMIN BUTTON WITH GROUP PICTURE

        JButton adminButton = new JButton();

        adminButton.setLayout(
            new FlowLayout(FlowLayout.CENTER, 8, 5)
        );

        adminButton.setBackground(WHITE);
        adminButton.setFocusPainted(false);

        adminButton.setBorder(
            new EmptyBorder(5, 12, 5, 12)
        );

        adminButton.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );

        ImageIcon adminIcon = getAdminIcon(35, 35);

        if (adminIcon != null) {

            adminButton.add(
                new JLabel(adminIcon)
            );
        }

        JPanel adminText = new JPanel();

        adminText.setOpaque(false);

        adminText.setLayout(
            new BoxLayout(adminText, BoxLayout.Y_AXIS)
        );

        JLabel adminName = new JLabel(ADMIN_USERNAME);

        adminName.setFont(
            new Font("SansSerif", Font.BOLD, 12)
        );

        adminName.setForeground(TEXT);

        JLabel adminRole = new JLabel("Administrator");

        adminRole.setFont(
            new Font("SansSerif", Font.PLAIN, 10)
        );

        adminRole.setForeground(MUTED);

        adminText.add(adminName);
        adminText.add(adminRole);

        adminButton.add(adminText);
        adminButton.add(new JLabel("▾"));

        adminButton.addActionListener(e -> {

            JPopupMenu menu = new JPopupMenu();

            JMenuItem profile = new JMenuItem(
                "Admin Profile"
            );

            JMenuItem about = new JMenuItem(
                "About System"
            );

            JMenuItem logout = new JMenuItem(
                "Logout"
            );

            profile.addActionListener(event ->
                showAdminProfile()
            );

            about.addActionListener(event ->
                JOptionPane.showMessageDialog(
                    this,
                    "TIZLLA Inventory Management System\n"
                    + "Java Swing Desktop Application\n\n"
                    + "Administrator: " + ADMIN_USERNAME,
                    "About System",
                    JOptionPane.INFORMATION_MESSAGE
                )
            );

            logout.addActionListener(event -> logout());

            menu.add(profile);
            menu.add(about);
            menu.addSeparator();
            menu.add(logout);

            menu.show(
                adminButton,
                0,
                adminButton.getHeight()
            );
        });

        topbar.add(pageLabel, BorderLayout.WEST);
        topbar.add(adminButton, BorderLayout.EAST);

        return topbar;
    }

    // ==========================================
    // LOGOUT
    // ==========================================

    private void logout() {

        int choice = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to log out?",
            "Confirm Logout",
            JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {

            dispose();

            SwingUtilities.invokeLater(() -> {

                if (showLoginScreen()) {
                    new InventoryJavaSwing();
                }
            });
        }
    }

    // ==========================================
    // DASHBOARD PAGE
    // ==========================================

    private JPanel createDashboardPage() {

        JPanel page = createPagePanel();

        page.add(
            createPageHeading(
                "Dashboard",
                "Welcome to your inventory overview."
            ),
            BorderLayout.NORTH
        );

        JPanel content = new JPanel(
            new BorderLayout(0, 22)
        );

        content.setOpaque(false);

        JPanel cards = new JPanel(
            new GridLayout(1, 4, 15, 15)
        );

        cards.setOpaque(false);

        totalProductsValue = new JLabel("0");
        totalQuantityValue = new JLabel("0");
        expiringValue = new JLabel("0");
        lowStockValue = new JLabel("0");

        cards.add(createStatCard(
            "TOTAL PRODUCTS",
            totalProductsValue,
            BLUE,
            "▤"
        ));

        cards.add(createStatCard(
            "TOTAL QUANTITY",
            totalQuantityValue,
            PURPLE,
            "▦"
        ));

        cards.add(createStatCard(
            "EXPIRING ITEMS",
            expiringValue,
            ORANGE,
            "◷"
        ));

        cards.add(createStatCard(
            "LOW STOCK",
            lowStockValue,
            GREEN,
            "!"
        ));

        content.add(cards, BorderLayout.NORTH);

        JPanel recentPanel = createWhitePanel();

        recentPanel.setLayout(
            new BorderLayout(0, 15)
        );

        recentPanel.setBorder(
            new EmptyBorder(20, 20, 20, 20)
        );

        JLabel recentTitle = new JLabel(
            "Recent Inventory"
        );

        recentTitle.setFont(
            new Font("SansSerif", Font.BOLD, 16)
        );

        recentTitle.setForeground(TEXT);

        JTable recentTable = new JTable(recentModel);

        styleTable(recentTable);

        recentPanel.add(
            recentTitle,
            BorderLayout.NORTH
        );

        recentPanel.add(
            new JScrollPane(recentTable),
            BorderLayout.CENTER
        );

        content.add(
            recentPanel,
            BorderLayout.CENTER
        );

        page.add(content, BorderLayout.CENTER);

        return page;
    }

    private JPanel createStatCard(
            String title,
            JLabel valueLabel,
            Color accent,
            String symbol) {

        JPanel card = createWhitePanel();

        card.setLayout(
            new BorderLayout(10, 10)
        );

        card.setBorder(
            new EmptyBorder(18, 18, 18, 18)
        );

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(
            new Font("SansSerif", Font.BOLD, 10)
        );

        titleLabel.setForeground(MUTED);

        valueLabel.setFont(
            new Font("SansSerif", Font.BOLD, 28)
        );

        valueLabel.setForeground(TEXT);

        JLabel icon = new JLabel(symbol);

        icon.setFont(
            new Font("SansSerif", Font.BOLD, 22)
        );

        icon.setForeground(accent);

        icon.setHorizontalAlignment(
            SwingConstants.CENTER
        );

        JPanel bottom = new JPanel(new BorderLayout());

        bottom.setOpaque(false);

        bottom.add(valueLabel, BorderLayout.WEST);
        bottom.add(icon, BorderLayout.EAST);

        JPanel accentLine = new JPanel();

        accentLine.setBackground(accent);

        accentLine.setPreferredSize(
            new Dimension(0, 4)
        );

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(bottom, BorderLayout.CENTER);
        card.add(accentLine, BorderLayout.SOUTH);

        return card;
    }

    // ==========================================
    // PRODUCTS PAGE
    // ==========================================

    private JPanel createProductsPage() {

        JPanel page = createPagePanel();

        page.add(
            createPageHeading(
                "Products",
                "Manage, search, and organize your products."
            ),
            BorderLayout.NORTH
        );

        JPanel content = new JPanel(
            new BorderLayout(0, 15)
        );

        content.setOpaque(false);

        JPanel toolbar = new JPanel(
            new BorderLayout(10, 0)
        );

        toolbar.setOpaque(false);

        searchField = new JTextField();

        searchField.setFont(
            new Font("SansSerif", Font.PLAIN, 13)
        );

        searchField.setPreferredSize(
            new Dimension(250, 40)
        );

        searchField.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(8, 12, 8, 12)
            )
        );

        searchField.setToolTipText(
            "Search product name..."
        );

        searchField.getDocument().addDocumentListener(
            new javax.swing.event.DocumentListener() {

                private void filter() {

                    if (productsTable != null) {

                        TableRowSorter<DefaultTableModel> sorter =
                            (TableRowSorter<DefaultTableModel>)
                            productsTable.getRowSorter();

                        if (sorter != null) {

                            String text =
                                searchField.getText().trim();

                            if (text.isEmpty()) {

                                sorter.setRowFilter(null);

                            } else {

                                sorter.setRowFilter(
                                    RowFilter.regexFilter(
                                        "(?i)" +
                                        java.util.regex.Pattern.quote(text),
                                        1
                                    )
                                );
                            }
                        }
                    }
                }

                @Override
                public void insertUpdate(
                        javax.swing.event.DocumentEvent e) {
                    filter();
                }

                @Override
                public void removeUpdate(
                        javax.swing.event.DocumentEvent e) {
                    filter();
                }

                @Override
                public void changedUpdate(
                        javax.swing.event.DocumentEvent e) {
                    filter();
                }
            }
        );

        JPanel actions = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 8, 0)
        );

        actions.setOpaque(false);

        JButton addButton = createButton(
            "+ Add Product", BLUE, WHITE
        );

        JButton editButton = createButton(
            "Edit", NAVY_LIGHT, WHITE
        );

        JButton deleteButton = createButton(
            "Delete", RED, WHITE
        );

        JButton viewButton = createButton(
            "View Details",
            new Color(235, 238, 244),
            TEXT
        );

        addButton.addActionListener(e ->
            showItemDialog(-1)
        );

        editButton.addActionListener(e ->
            editSelectedProduct()
        );

        deleteButton.addActionListener(e ->
            deleteSelectedProduct()
        );

        viewButton.addActionListener(e ->
            viewSelectedProduct()
        );

        actions.add(addButton);
        actions.add(editButton);
        actions.add(deleteButton);
        actions.add(viewButton);

        toolbar.add(searchField, BorderLayout.WEST);
        toolbar.add(actions, BorderLayout.EAST);

        JPanel tablePanel = createWhitePanel();

        tablePanel.setBorder(
            new EmptyBorder(15, 15, 15, 15)
        );

        tablePanel.setLayout(new BorderLayout());

        productsTable = new JTable(productsModel);

        styleTable(productsTable);

        TableRowSorter<DefaultTableModel> sorter =
            new TableRowSorter<>(productsModel);

        productsTable.setRowSorter(sorter);

        tablePanel.add(
            new JScrollPane(productsTable),
            BorderLayout.CENTER
        );

        content.add(toolbar, BorderLayout.NORTH);
        content.add(tablePanel, BorderLayout.CENTER);

        page.add(content, BorderLayout.CENTER);

        return page;
    }

    // ==========================================
    // INVENTORY PAGE
    // ==========================================

    private JPanel createInventoryPage() {

        JPanel page = createPagePanel();

        page.add(
            createPageHeading(
                "Inventory",
                "Monitor the quantity and stock status of your items."
            ),
            BorderLayout.NORTH
        );

        JPanel content = new JPanel(
            new BorderLayout(0, 15)
        );

        content.setOpaque(false);

        JPanel toolbar = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 8, 0)
        );

        toolbar.setOpaque(false);

        JButton addButton = createButton(
            "+ Add Item", BLUE, WHITE
        );

        JButton editButton = createButton(
            "Update Selected", NAVY_LIGHT, WHITE
        );

        JButton deleteButton = createButton(
            "Delete Selected", RED, WHITE
        );

        addButton.addActionListener(e ->
            showItemDialog(-1)
        );

        editButton.addActionListener(e ->
            editSelectedInventoryItem()
        );

        deleteButton.addActionListener(e ->
            deleteSelectedInventoryItem()
        );

        toolbar.add(addButton);
        toolbar.add(editButton);
        toolbar.add(deleteButton);

        JPanel tablePanel = createWhitePanel();

        tablePanel.setBorder(
            new EmptyBorder(15, 15, 15, 15)
        );

        tablePanel.setLayout(new BorderLayout());

        inventoryTable = new JTable(inventoryModel);

        styleTable(inventoryTable);

        tablePanel.add(
            new JScrollPane(inventoryTable),
            BorderLayout.CENTER
        );

        content.add(toolbar, BorderLayout.NORTH);
        content.add(tablePanel, BorderLayout.CENTER);

        page.add(content, BorderLayout.CENTER);

        return page;
    }

    // ==========================================
    // EXPIRING ITEMS PAGE
    // ==========================================

    private JPanel createExpiringPage() {

        JPanel page = createPagePanel();

        page.add(
            createPageHeading(
                "Expiring Items",
                "Products with expiry dates within the next 30 days."
            ),
            BorderLayout.NORTH
        );

        JPanel tablePanel = createWhitePanel();

        tablePanel.setBorder(
            new EmptyBorder(15, 15, 15, 15)
        );

        tablePanel.setLayout(new BorderLayout());

        expiringTable = new JTable(expiringModel);

        styleTable(expiringTable);

        tablePanel.add(
            new JScrollPane(expiringTable),
            BorderLayout.CENTER
        );

        page.add(tablePanel, BorderLayout.CENTER);

        return page;
    }

    // ==========================================
    // SETTINGS PAGE
    // ==========================================

    private JPanel createSettingsPage() {

        JPanel page = createPagePanel();

        page.add(
            createPageHeading(
                "Settings",
                "System information and application details."
            ),
            BorderLayout.NORTH
        );

        JPanel content = new JPanel(
            new GridLayout(0, 1, 0, 15)
        );

        content.setOpaque(false);

        JPanel systemPanel = createWhitePanel();

        systemPanel.setLayout(
            new BoxLayout(
                systemPanel,
                BoxLayout.Y_AXIS
            )
        );

        systemPanel.setBorder(
            new EmptyBorder(25, 25, 25, 25)
        );

        JLabel systemTitle = new JLabel(
            "System Information"
        );

        systemTitle.setFont(
            new Font("SansSerif", Font.BOLD, 18)
        );

        systemTitle.setForeground(TEXT);

        systemPanel.add(systemTitle);
        systemPanel.add(Box.createVerticalStrut(20));

        addSettingLine(
            systemPanel,
            "System Name",
            "TIZLLA Inventory Management System"
        );

        addSettingLine(
            systemPanel,
            "Application",
            "Java Swing Desktop Application"
        );

        addSettingLine(
            systemPanel,
            "Storage File",
            "inventory.txt"
        );

        addSettingLine(
            systemPanel,
            "Data Type",
            "Text File / Pipe-separated records"
        );

        JPanel themePanel = createWhitePanel();

        themePanel.setLayout(
            new BoxLayout(
                themePanel,
                BoxLayout.Y_AXIS
            )
        );

        themePanel.setBorder(
            new EmptyBorder(25, 25, 25, 25)
        );

        JLabel themeTitle = new JLabel("Appearance");

        themeTitle.setFont(
            new Font("SansSerif", Font.BOLD, 18)
        );

        themeTitle.setForeground(TEXT);

        JLabel themeDescription = new JLabel(
            "The application uses a navy, white, and light gray theme."
        );

        themeDescription.setFont(
            new Font("SansSerif", Font.PLAIN, 13)
        );

        themeDescription.setForeground(MUTED);

        themePanel.add(themeTitle);
        themePanel.add(Box.createVerticalStrut(12));
        themePanel.add(themeDescription);

        content.add(systemPanel);
        content.add(themePanel);

        page.add(content, BorderLayout.CENTER);

        return page;
    }

    private void addSettingLine(
            JPanel panel,
            String label,
            String value) {

        JLabel line = new JLabel(
            label + "     :     " + value
        );

        line.setFont(
            new Font("SansSerif", Font.PLAIN, 13)
        );

        line.setForeground(TEXT);

        line.setBorder(
            new EmptyBorder(7, 0, 7, 0)
        );

        panel.add(line);
    }

    // ==========================================
    // PAGE DESIGN HELPERS
    // ==========================================

    private JPanel createPagePanel() {

        JPanel page = new JPanel(
            new BorderLayout(0, 20)
        );

        page.setBackground(BACKGROUND);

        page.setBorder(
            new EmptyBorder(25, 28, 25, 28)
        );

        return page;
    }

    private JPanel createPageHeading(
            String title,
            String subtitle) {

        JPanel heading = new JPanel();

        heading.setLayout(
            new BoxLayout(
                heading,
                BoxLayout.Y_AXIS
            )
        );

        heading.setOpaque(false);

        heading.setBorder(
            new EmptyBorder(0, 0, 5, 0)
        );

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(
            new Font("SansSerif", Font.BOLD, 25)
        );

        titleLabel.setForeground(TEXT);

        JLabel subtitleLabel = new JLabel(subtitle);

        subtitleLabel.setFont(
            new Font("SansSerif", Font.PLAIN, 12)
        );

        subtitleLabel.setForeground(MUTED);

        heading.add(titleLabel);
        heading.add(Box.createVerticalStrut(6));
        heading.add(subtitleLabel);

        return heading;
    }

    private JPanel createWhitePanel() {

        JPanel panel = new JPanel();

        panel.setBackground(WHITE);

        panel.setBorder(
            BorderFactory.createLineBorder(BORDER)
        );

        return panel;
    }

    private JButton createButton(
            String text,
            Color background,
            Color foreground) {

        JButton button = new JButton(text);

        button.setFont(
            new Font("SansSerif", Font.BOLD, 11)
        );

        button.setForeground(foreground);
        button.setBackground(background);

        button.setFocusPainted(false);

        button.setBorder(
            new EmptyBorder(11, 15, 11, 15)
        );

        button.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

    private void styleTable(JTable table) {

        table.setRowHeight(38);

        table.setFont(
            new Font("SansSerif", Font.PLAIN, 12)
        );

        table.setForeground(TEXT);
        table.setBackground(WHITE);
        table.setGridColor(BORDER);

        table.setSelectionBackground(
            new Color(225, 235, 252)
        );

        table.setSelectionForeground(TEXT);
        table.setShowVerticalLines(false);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();

        header.setBackground(
            new Color(242, 245, 250)
        );

        header.setForeground(TEXT);

        header.setFont(
            new Font("SansSerif", Font.BOLD, 11)
        );

        header.setPreferredSize(
            new Dimension(0, 40)
        );

        header.setReorderingAllowed(false);
    }

    // ==========================================
    // REFRESH TABLES AND DASHBOARD
    // ==========================================

    private void refreshAllTables() {

        if (productsModel == null) {
            return;
        }

        productsModel.setRowCount(0);
        inventoryModel.setRowCount(0);
        expiringModel.setRowCount(0);
        recentModel.setRowCount(0);

        int totalQuantity = 0;
        int expiringCount = 0;
        int lowStockCount = 0;

        LocalDate today = LocalDate.now();

        LocalDate nextMonth =
            today.plusDays(30);

        for (int i = 0; i < inventory.size(); i++) {

            general_item item = inventory.get(i);

            String expiry = "N/A";
            String type = "Regular";

            if (item instanceof specialized_item) {

                specialized_item special =
                    (specialized_item) item;

                expiry =
                    special.getExpiryDate().toString();

                type = "With Expiry";

                LocalDate date =
                    special.getExpiryDate();

                if (!date.isBefore(today)
                        && !date.isAfter(nextMonth)) {

                    expiringCount++;

                    expiringModel.addRow(new Object[]{
                        i + 1,
                        item.getName(),
                        item.getQuantity(),
                        String.format(
                            "%.2f",
                            item.getPrice()
                        ),
                        expiry
                    });
                }
            }

            totalQuantity += item.getQuantity();

            if (item.getQuantity() <= 10) {
                lowStockCount++;
            }

            productsModel.addRow(new Object[]{
                i + 1,
                item.getName(),
                item.getQuantity(),
                String.format(
                    "%.2f",
                    item.getPrice()
                ),
                expiry,
                type
            });

            String stockStatus;

            if (item.getQuantity() == 0) {

                stockStatus = "Out of Stock";

            } else if (item.getQuantity() <= 10) {

                stockStatus = "Low Stock";

            } else {

                stockStatus = "In Stock";
            }

            inventoryModel.addRow(new Object[]{
                i + 1,
                item.getName(),
                item.getQuantity(),
                String.format(
                    "%.2f",
                    item.getPrice()
                ),
                stockStatus
            });

            if (i < 5) {

                recentModel.addRow(new Object[]{
                    item.getName(),
                    item.getQuantity(),
                    String.format(
                        "%.2f",
                        item.getPrice()
                    )
                });
            }
        }

        if (totalProductsValue != null) {

            totalProductsValue.setText(
                String.valueOf(inventory.size())
            );

            totalQuantityValue.setText(
                String.valueOf(totalQuantity)
            );

            expiringValue.setText(
                String.valueOf(expiringCount)
            );

            lowStockValue.setText(
                String.valueOf(lowStockCount)
            );
        }

        if (productsTable != null) {
            productsTable.revalidate();
            productsTable.repaint();
        }

        if (inventoryTable != null) {
            inventoryTable.revalidate();
            inventoryTable.repaint();
        }

        if (expiringTable != null) {
            expiringTable.revalidate();
            expiringTable.repaint();
        }
    }

    // ==========================================
    // ADD / UPDATE DIALOG
    // ==========================================

    private void showItemDialog(int editIndex) {

        boolean editing = editIndex >= 0;

        JDialog dialog = new JDialog(
            this,
            editing ? "Edit Product" : "Add Product",
            true
        );

        dialog.setSize(450, 490);
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(this);

        JPanel main = new JPanel(
            new BorderLayout(0, 15)
        );

        main.setBackground(WHITE);

        main.setBorder(
            new EmptyBorder(25, 25, 25, 25)
        );

        JLabel title = new JLabel(
            editing
                ? "Edit Product Information"
                : "Add New Product"
        );

        title.setFont(
            new Font("SansSerif", Font.BOLD, 20)
        );

        title.setForeground(TEXT);

        JPanel form = new JPanel(
            new GridLayout(0, 1, 0, 8)
        );

        form.setBackground(WHITE);

        JTextField nameField = new JTextField();
        JTextField quantityField = new JTextField();
        JTextField priceField = new JTextField();
        JTextField expiryField = new JTextField();

        JCheckBox hasExpiry = new JCheckBox(
            "This product has an expiry date"
        );

        hasExpiry.setBackground(WHITE);
        hasExpiry.setForeground(TEXT);

        hasExpiry.setFont(
            new Font("SansSerif", Font.PLAIN, 12)
        );

        expiryField.setEnabled(false);

        hasExpiry.addActionListener(e ->
            expiryField.setEnabled(
                hasExpiry.isSelected()
            )
        );

        addFormField(
            form,
            "Product Name",
            nameField
        );

        addFormField(
            form,
            "Quantity",
            quantityField
        );

        addFormField(
            form,
            "Price",
            priceField
        );

        form.add(hasExpiry);

        addFormField(
            form,
            "Expiry Date (YYYY-MM-DD)",
            expiryField
        );

        if (editing) {

            general_item oldItem =
                inventory.get(editIndex);

            nameField.setText(oldItem.getName());

            quantityField.setText(
                String.valueOf(oldItem.getQuantity())
            );

            priceField.setText(
                String.valueOf(oldItem.getPrice())
            );

            if (oldItem instanceof specialized_item) {

                specialized_item special =
                    (specialized_item) oldItem;

                hasExpiry.setSelected(true);

                expiryField.setEnabled(true);

                expiryField.setText(
                    special.getExpiryDate().toString()
                );
            }
        }

        JPanel buttons = new JPanel(
            new FlowLayout(
                FlowLayout.RIGHT,
                8,
                0
            )
        );

        buttons.setBackground(WHITE);

        JButton clearButton = createButton(
            "Clear",
            new Color(235, 238, 244),
            TEXT
        );

        JButton cancelButton = createButton(
            "Cancel",
            new Color(235, 238, 244),
            TEXT
        );

        JButton saveButton = createButton(
            editing ? "Save Changes" : "Add Product",
            BLUE,
            WHITE
        );

        clearButton.addActionListener(e -> {

            nameField.setText("");
            quantityField.setText("");
            priceField.setText("");
            expiryField.setText("");

            hasExpiry.setSelected(false);
            expiryField.setEnabled(false);
        });

        cancelButton.addActionListener(e ->
            dialog.dispose()
        );

        saveButton.addActionListener(e -> {

            try {

                String name =
                    nameField.getText().trim();

                if (name.isEmpty()) {

                    throw new IllegalArgumentException(
                        "Product name is required."
                    );
                }

                int quantity = Integer.parseInt(
                    quantityField.getText().trim()
                );

                double price = Double.parseDouble(
                    priceField.getText().trim()
                );

                if (quantity < 0) {

                    throw new IllegalArgumentException(
                        "Quantity cannot be negative."
                    );
                }

                if (!Double.isFinite(price) || price < 0) {

                    throw new IllegalArgumentException(
                        "Price must be a valid non-negative number."
                    );
                }

                general_item newItem;

                if (hasExpiry.isSelected()) {

                    String expiryText =
                        expiryField.getText().trim();

                    if (expiryText.isEmpty()) {

                        throw new IllegalArgumentException(
                            "Expiry date is required."
                        );
                    }

                    LocalDate expiryDate =
                        LocalDate.parse(expiryText);

                    newItem = new specialized_item(
                        name,
                        quantity,
                        price,
                        expiryDate
                    );

                } else {

                    newItem = new Item(
                        name,
                        quantity,
                        price
                    );
                }

                general_item oldItem = null;

                if (editing) {

                    oldItem = inventory.set(
                        editIndex,
                        newItem
                    );

                } else {

                    inventory.add(newItem);
                }

                try {

                    InventoryFile.saveInventory(inventory);

                } catch (Exception saveError) {

                    if (editing) {

                        inventory.set(
                            editIndex,
                            oldItem
                        );

                    } else {

                        inventory.remove(
                            inventory.size() - 1
                        );
                    }

                    throw saveError;
                }

                refreshAllTables();

                dialog.dispose();

                JOptionPane.showMessageDialog(
                    this,
                    editing
                        ? "Product updated successfully!"
                        : "Product added successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
                );

            } catch (NumberFormatException ex) {

                JOptionPane.showMessageDialog(
                    dialog,
                    "Please enter valid numbers for quantity and price.",
                    "Invalid Input",
                    JOptionPane.ERROR_MESSAGE
                );

            } catch (DateTimeParseException ex) {

                JOptionPane.showMessageDialog(
                    dialog,
                    "Please enter the expiry date in YYYY-MM-DD format.",
                    "Invalid Date",
                    JOptionPane.ERROR_MESSAGE
                );

            } catch (
                InvalidExpiryDateException
                | IllegalArgumentException ex
            ) {

                JOptionPane.showMessageDialog(
                    dialog,
                    ex.getMessage(),
                    "Invalid Product",
                    JOptionPane.ERROR_MESSAGE
                );

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(
                    dialog,
                    "Unable to save product: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        });

        buttons.add(clearButton);
        buttons.add(cancelButton);
        buttons.add(saveButton);

        main.add(title, BorderLayout.NORTH);
        main.add(form, BorderLayout.CENTER);
        main.add(buttons, BorderLayout.SOUTH);

        dialog.add(main);

        dialog.setVisible(true);
    }

    private void addFormField(
            JPanel panel,
            String label,
            JTextField field) {

        JLabel fieldLabel = new JLabel(label);

        fieldLabel.setFont(
            new Font("SansSerif", Font.BOLD, 11)
        );

        fieldLabel.setForeground(TEXT);

        field.setFont(
            new Font("SansSerif", Font.PLAIN, 13)
        );

        field.setPreferredSize(
            new Dimension(200, 34)
        );

        field.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(7, 9, 7, 9)
            )
        );

        panel.add(fieldLabel);
        panel.add(field);
    }

    // ==========================================
    // SELECTED PRODUCT ACTIONS
    // ==========================================

    private void editSelectedProduct() {

        int selectedRow =
            productsTable.getSelectedRow();

        if (selectedRow == -1) {

            showMessage(
                "Please select a product first."
            );

            return;
        }

        int modelRow =
            productsTable.convertRowIndexToModel(
                selectedRow
            );

        int itemIndex =
            (int) productsModel.getValueAt(
                modelRow,
                0
            ) - 1;

        showItemDialog(itemIndex);
    }

    private void deleteSelectedProduct() {

        int selectedRow =
            productsTable.getSelectedRow();

        if (selectedRow == -1) {

            showMessage(
                "Please select a product first."
            );

            return;
        }

        int modelRow =
            productsTable.convertRowIndexToModel(
                selectedRow
            );

        int itemIndex =
            (int) productsModel.getValueAt(
                modelRow,
                0
            ) - 1;

        deleteItem(itemIndex);
    }

    private void viewSelectedProduct() {

        int selectedRow =
            productsTable.getSelectedRow();

        if (selectedRow == -1) {

            showMessage(
                "Please select a product first."
            );

            return;
        }

        int modelRow =
            productsTable.convertRowIndexToModel(
                selectedRow
            );

        int itemIndex =
            (int) productsModel.getValueAt(
                modelRow,
                0
            ) - 1;

        showItemDetails(itemIndex);
    }

    private void editSelectedInventoryItem() {

        int selectedRow =
            inventoryTable.getSelectedRow();

        if (selectedRow == -1) {

            showMessage(
                "Please select an inventory item first."
            );

            return;
        }

        int itemIndex =
            (int) inventoryModel.getValueAt(
                selectedRow,
                0
            ) - 1;

        showItemDialog(itemIndex);
    }

    private void deleteSelectedInventoryItem() {

        int selectedRow =
            inventoryTable.getSelectedRow();

        if (selectedRow == -1) {

            showMessage(
                "Please select an inventory item first."
            );

            return;
        }

        int itemIndex =
            (int) inventoryModel.getValueAt(
                selectedRow,
                0
            ) - 1;

        deleteItem(itemIndex);
    }

    // ==========================================
    // DELETE ITEM
    // ==========================================

    private void deleteItem(int itemIndex) {

        if (itemIndex < 0
                || itemIndex >= inventory.size()) {

            showMessage(
                "Invalid product selection."
            );

            return;
        }

        general_item deletedItem =
            inventory.get(itemIndex);

        int choice = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete "
            + deletedItem.getName() + "?",
            "Confirm Deletion",
            JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        inventory.remove(itemIndex);

        try {

            InventoryFile.saveInventory(inventory);

            refreshAllTables();

            JOptionPane.showMessageDialog(
                this,
                "Product deleted successfully!",
                "Success",
                JOptionPane.INFORMATION_MESSAGE
            );

        } catch (Exception ex) {

            inventory.add(itemIndex, deletedItem);

            JOptionPane.showMessageDialog(
                this,
                "Unable to delete product: "
                + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // ==========================================
    // VIEW ITEM DETAILS
    // ==========================================

    private void showItemDetails(int itemIndex) {

        if (itemIndex < 0
                || itemIndex >= inventory.size()) {
            return;
        }

        general_item item =
            inventory.get(itemIndex);

        String expiry = "Not applicable";

        if (item instanceof specialized_item) {

            specialized_item special =
                (specialized_item) item;

            expiry =
                special.getExpiryDate().toString();
        }

        String details =
            "Product Name: " + item.getName()
            + "\nQuantity: " + item.getQuantity()
            + "\nPrice: "
            + String.format("%.2f", item.getPrice())
            + "\nExpiry Date: " + expiry;

        JOptionPane.showMessageDialog(
            this,
            details,
            "Product Details",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    // ==========================================
    // MESSAGE HELPER
    // ==========================================

    private void showMessage(String message) {

        JOptionPane.showMessageDialog(
            this,
            message,
            "TIZLLA",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    // ==========================================
    // MAIN METHOD
    // ==========================================

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            if (showLoginScreen()) {

                new InventoryJavaSwing();
            }
        });
    }
}