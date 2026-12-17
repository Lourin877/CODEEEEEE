import javax.swing.*;
import java.awt.*;
import java.util.*;

public class DaliCart extends JFrame {
    private final JPanel content = new JPanel(new BorderLayout(16, 16));
    private final Color border = new Color(215, 215, 215);
    private final String[] categories = {"Snack", "Beverage", "Personal Care",
        "Laundry Care", "Baby Products", "Dairy & Eggs", "Rice & Grains",
        "Frozen Foods", "Vegetables & Tubers"};
    private final Map<String, String> products = new LinkedHashMap<>();
    private final DefaultListModel<String> grocery = new DefaultListModel<>();
    private final DefaultListModel<String> history = new DefaultListModel<>();

    public DaliCart() {
        super("DaliCart - Smart Grocery");
        String[][] samples = {{"Hansel", "Piattos"}, {"Coke", "Water"},
            {"Colgate", "Soap"}, {"Surf", "Tide"}, {"Diapers", "Baby Wipes"},
            {"Milk", "Eggs"}, {"Rice", "Oats"}, {"Frozen Chicken", "Hotdog"},
            {"Carrot", "Potato"}};
        for (int i = 0; i < categories.length; i++) {
            for (String product : samples[i]) products.put(product, categories[i]);
        }
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setSize(1000, 680);
        setMinimumSize(new Dimension(850, 570));
        setLocationRelativeTo(null);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent e) { exit(); }
        });
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(Color.WHITE);
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, border));
        JPanel menu = new JPanel(new GridLayout(0, 1, 0, 8));
        menu.setBackground(Color.WHITE);
        menu.setBorder(BorderFactory.createEmptyBorder(24, 16, 24, 16));
        menu.add(label("DaliCart", 26, true));
        menu.add(label("SMART GROCERY", 12, false));
        menu.add(button("Home", this::home));
        menu.add(button("Search Product", this::search));
        menu.add(button("Browse by Category", this::browse));
        menu.add(button("My Grocery List", this::grocery));
        menu.add(button("View Store Layout", () -> layout(Collections.emptySet())));
        menu.add(button("Search History", this::history));
        menu.add(button("Admin", this::admin));
        menu.add(button("Exit", this::exit));
        sidebar.add(menu, BorderLayout.NORTH);
        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);
        home();
    }

    // Shared GUI components
    private JLabel label(String text, int size, boolean bold) {
        JLabel l = new JLabel(text);
        l.setForeground(Color.BLACK);
        l.setFont(new Font("SansSerif", bold ? Font.BOLD : Font.PLAIN, size));
        return l;
    }

    private JButton button(String text, Runnable action) {
        JButton b = new JButton(text);
        b.setFont(new Font("SansSerif", Font.PLAIN, 14));
        b.setBackground(Color.WHITE);
        b.setForeground(Color.BLACK);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(border),
            BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> action.run());
        return b;
    }

    private JPanel panel(LayoutManager manager) {
        JPanel p = new JPanel(manager);
        p.setBackground(Color.WHITE);
        return p;
    }

    private void page(String title, String subtitle, JComponent body) {
        content.removeAll();
        content.setBackground(Color.WHITE);
        content.setBorder(BorderFactory.createEmptyBorder(28, 28, 28, 28));
        JPanel header = panel(new GridLayout(0, 1, 0, 6));
        header.add(label(title, 28, true));
        header.add(label(subtitle, 14, false));
        content.add(header, BorderLayout.NORTH);
        content.add(body, BorderLayout.CENTER);
        content.revalidate();
        content.repaint();
    }

    private JScrollPane scroll(JComponent component) {
        JScrollPane s = new JScrollPane(component);
        s.setBorder(BorderFactory.createLineBorder(border));
        s.getViewport().setBackground(Color.WHITE);
        s.getVerticalScrollBar().setUnitIncrement(16);
        return s;
    }

    private void home() {
        JPanel cards = panel(new GridLayout(2, 2, 14, 14));
        cards.add(button("Search Product", this::search));
        cards.add(button("Browse by Category", this::browse));
        cards.add(button("My Grocery List", this::grocery));
        cards.add(button("View Store Layout", () -> layout(Collections.emptySet())));
        page("Welcome to DaliCart!", "Find your groceries easily in our store.", cards);
    }

    private int aisle(String category) {
        return Arrays.asList(categories).indexOf(category) + 1;
    }

    private void addProduct(String product) {
        if (grocery.contains(product)) {
            JOptionPane.showMessageDialog(this, "Already in your grocery list.");
        } else {
            grocery.addElement(product);
            JOptionPane.showMessageDialog(this, product + " added to your grocery list.");
        }
    }

    // Product search and category browsing
    private void results(JPanel rows, String query, String category) {
        rows.removeAll();
        int count = 0;
        for (String product : products.keySet()) {
            String c = products.get(product);
            if ((category == null || category.equals(c)) &&
                product.toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT))) {
                JPanel row = panel(new BorderLayout(12, 0));
                row.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, border));
                JPanel details = panel(new GridLayout(2, 1, 0, 4));
                details.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 0));
                details.add(label(product, 16, true));
                details.add(label(c + " | Aisle " + aisle(c), 13, false));
                row.add(details, BorderLayout.CENTER);
                JPanel actions = panel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
                actions.add(button("Add", () -> addProduct(product)));
                actions.add(button("Locate", () -> layout(Collections.singleton(c))));
                row.add(actions, BorderLayout.EAST);
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));
                rows.add(row);
                count++;
            }
        }
        if (count == 0) rows.add(label("No products found.", 15, false));
        rows.revalidate();
        rows.repaint();
    }

    private JPanel productRows() {
        JPanel rows = panel(new BorderLayout());
        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
        return rows;
    }

    private void search() {
        JPanel body = panel(new BorderLayout(0, 14));
        JTextField field = new JTextField();
        field.setFont(new Font("SansSerif", Font.PLAIN, 16));
        JPanel top = panel(new BorderLayout(10, 0));
        JPanel rows = productRows();
        Runnable run = () -> {
            String q = field.getText().trim();
            if (!q.isEmpty()) history.addElement(q);
            results(rows, q, null);
        };
        top.add(field, BorderLayout.CENTER);
        top.add(button("Search", run), BorderLayout.EAST);
        field.addActionListener(e -> run.run());
        body.add(top, BorderLayout.NORTH);
        body.add(scroll(rows), BorderLayout.CENTER);
        results(rows, "", null);
        page("Search Product", "Enter a product name to find its location.", body);
    }

    private void categoryPage(String category) {
        JPanel rows = productRows();
        results(rows, "", category);
        JPanel body = panel(new BorderLayout(0, 10));
        JPanel top = panel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        top.add(button("Back to Categories", this::browse));
        body.add(top, BorderLayout.NORTH);
        body.add(scroll(rows), BorderLayout.CENTER);
        page(category, "Aisle " + aisle(category), body);
    }

    private void browse() {
        JPanel cards = panel(new GridLayout(3, 3, 12, 12));
        for (String c : categories) cards.add(button(c, () -> categoryPage(c)));
        page("Browse by Category", "Select a category to see its products.", cards);
    }

    // Grocery list and store layout
    private void grocery() {
        JPanel body = panel(new BorderLayout(0, 12));
        JList<String> list = new JList<>(grocery);
        list.setFont(new Font("SansSerif", Font.PLAIN, 16));
        list.setFixedCellHeight(38);
        body.add(scroll(list), BorderLayout.CENTER);
        JPanel actions = panel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(button("Remove Selected", () -> {
            if (list.isSelectionEmpty()) {
                JOptionPane.showMessageDialog(this, "Select a product first.");
                return;
            }
            for (String s : list.getSelectedValuesList()) grocery.removeElement(s);
        }));
        actions.add(button("Show Grocery Locations", () -> {
            Set<String> locations = new HashSet<>();
            for (int i = 0; i < grocery.size(); i++) locations.add(products.get(grocery.get(i)));
            layout(locations);
        }));
        body.add(actions, BorderLayout.SOUTH);
        page("My Grocery List", "Select items to remove or locate them in the store.", body);
    }

    private void layout(Set<String> selected) {
        JPanel body = panel(new BorderLayout(0, 16));
        JPanel cards = panel(new GridLayout(3, 3, 12, 12));
        for (int i = 0; i < categories.length; i++) {
            String c = categories[i];
            boolean marked = selected.contains(c);
            JButton b = button("<html><center><b>Aisle " + (i + 1) + "</b><br>" + c
                + (marked ? "<br><b>Selected</b>" : "") + "</center></html>", () -> categoryPage(c));
            if (marked) {
                b.setBackground(new Color(230, 230, 230));
                b.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
            }
            cards.add(b);
        }
        body.add(cards, BorderLayout.CENTER);
        JPanel doors = panel(new GridLayout(1, 2));
        JLabel exit = label("Exit", 15, true);
        JLabel entrance = label("Entrance", 15, true);
        exit.setHorizontalAlignment(SwingConstants.CENTER);
        entrance.setHorizontalAlignment(SwingConstants.CENTER);
        doors.add(exit);
        doors.add(entrance);
        body.add(doors, BorderLayout.SOUTH);
        page("Store Layout", "Select an aisle to browse its products.", body);
    }

    private void history() {
        JPanel body = panel(new BorderLayout(0, 12));
        JList<String> list = new JList<>(history);
        list.setFont(new Font("SansSerif", Font.PLAIN, 16));
        list.setFixedCellHeight(36);
        body.add(scroll(list), BorderLayout.CENTER);
        JPanel actions = panel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(button("Clear History", () -> history.clear()));
        body.add(actions, BorderLayout.SOUTH);
        page("Search History", "Your previous product searches.", body);
    }

    // Admin functions
    private void admin() {
        JPanel actions = panel(new GridLayout(3, 1, 0, 12));
        actions.add(button("Add Product", this::adminAdd));
        actions.add(button("Remove Product", this::adminRemove));
        actions.add(button("Swap Aisles", this::swapAisles));
        JPanel body = panel(new BorderLayout());
        body.add(actions, BorderLayout.NORTH);
        page("Admin Dashboard", "Manage store products and aisle assignments.", body);
    }

    private void adminAdd() {
        String name = JOptionPane.showInputDialog(this, "Product name:");
        if (name == null || name.trim().isEmpty()) return;
        name = name.trim();
        for (String existing : products.keySet()) {
            if (existing.equalsIgnoreCase(name)) {
                JOptionPane.showMessageDialog(this, "Product already exists.");
                return;
            }
        }
        String c = (String) JOptionPane.showInputDialog(this, "Category:", "Add Product",
            JOptionPane.PLAIN_MESSAGE, null, categories, categories[0]);
        if (c != null) {
            products.put(name, c);
            JOptionPane.showMessageDialog(this, "Product added.");
        }
    }

    private void adminRemove() {
        if (products.isEmpty()) return;
        String name = (String) JOptionPane.showInputDialog(this, "Choose product:", "Remove Product",
            JOptionPane.PLAIN_MESSAGE, null, products.keySet().toArray(), null);
        if (name != null && JOptionPane.showConfirmDialog(this, "Remove " + name + "?",
            "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            products.remove(name);
            grocery.removeElement(name);
            JOptionPane.showMessageDialog(this, "Product removed.");
        }
    }

    private void swapAisles() {
        JComboBox<String> first = new JComboBox<>();
        JComboBox<String> second = new JComboBox<>();
        for (int i = 0; i < categories.length; i++) {
            String item = (i + 1) + " - " + categories[i];
            first.addItem(item);
            second.addItem(item);
        }
        second.setSelectedIndex(1);
        JPanel form = panel(new GridLayout(2, 2, 8, 8));
        form.add(label("First aisle", 14, false)); form.add(first);
        form.add(label("Second aisle", 14, false)); form.add(second);
        if (JOptionPane.showConfirmDialog(this, form, "Swap Aisles",
            JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            int x = first.getSelectedIndex(), y = second.getSelectedIndex();
            if (x == y) {
                JOptionPane.showMessageDialog(this, "Choose two different aisles.");
                return;
            }
            String temp = categories[x];
            categories[x] = categories[y];
            categories[y] = temp;
            JOptionPane.showMessageDialog(this, "Aisles swapped successfully.");
            layout(Collections.emptySet());
        }
    }

    private void exit() {
        if (JOptionPane.showConfirmDialog(this, "Exit DaliCart?", "Exit",
            JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
            catch (Exception ignored) { }
            UIManager.put("Panel.background", Color.WHITE);
            UIManager.put("OptionPane.background", Color.WHITE);
            UIManager.put("Button.background", Color.WHITE);
            UIManager.put("List.selectionBackground", new Color(225, 225, 225));
            UIManager.put("List.selectionForeground", Color.BLACK);
            new DaliCart().setVisible(true);
        });
    }
}
