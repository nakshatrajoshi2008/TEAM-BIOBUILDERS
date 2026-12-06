package com.healthcare.ui;

import com.healthcare.model.User;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** The window shared by all roles: sidebar on the left, pages (CardLayout) on the right. */
public abstract class BaseDashboard extends JFrame {
    protected final User user;
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final JPanel navigation = Ui.transparent(new GridLayout(0, 1, 0, 4));
    private final Map<String, Page> pages = new LinkedHashMap<>();
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private final JLabel breadcrumb = Ui.muted(" ");

    protected BaseDashboard(User user, String roleName) {
        super("Online Healthcare Management System - " + roleName);
        this.user = user;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 680));
        setSize(1280, 800);
        setLocationRelativeTo(null);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.LINE),
                BorderFactory.createEmptyBorder(16, 26, 16, 26)));
        topBar.add(breadcrumb, BorderLayout.WEST);
        topBar.add(Ui.muted("@" + user.getUsername() + "  |  " + roleName), BorderLayout.EAST);

        JPanel main = new JPanel(new BorderLayout());
        main.add(topBar, BorderLayout.NORTH);
        main.add(content, BorderLayout.CENTER);

        add(buildSidebar(), BorderLayout.WEST);
        add(main, BorderLayout.CENTER);
    }

    private JPanel buildSidebar() {
        JPanel brand = Ui.transparent(new GridLayout(2, 1));
        brand.add(Ui.label("+ CarePoint", Font.BOLD, 20, Theme.BLUE));
        brand.add(Ui.muted("Healthcare portal"));

        JPanel top = Ui.transparent(new BorderLayout(0, 28));
        top.add(brand, BorderLayout.NORTH);
        top.add(navigation, BorderLayout.CENTER);

        JButton logout = Ui.button("Log out");
        logout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(Color.WHITE);
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.LINE),
                BorderFactory.createEmptyBorder(22, 16, 18, 16)));
        sidebar.add(top, BorderLayout.NORTH);
        JPanel bottom = Ui.transparent(new FlowLayout(FlowLayout.LEFT, 0, 0));
        bottom.add(logout);
        sidebar.add(bottom, BorderLayout.SOUTH);
        return sidebar;
    }

    protected void addPage(String name, Page page) {
        pages.put(name, page);
        content.add(page, name);
        JButton button = Ui.button(name);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(BorderFactory.createEmptyBorder(11, 12, 11, 12));
        button.addActionListener(e -> showPage(name));
        navButtons.put(name, button);
        navigation.add(button);
    }

    /** Switches page and reloads it, so the data is always current. */
    public void showPage(String name) {
        cards.show(content, name);
        breadcrumb.setText("Workspace  /  " + name);
        navButtons.forEach((key, button) -> {
            boolean active = key.equals(name);
            button.setBackground(active ? Theme.BLUE_LIGHT : Color.WHITE);
            button.setForeground(active ? Theme.BLUE : Theme.MUTED);
        });
        pages.get(name).refresh();
    }
}
