package com.healthcare.ui;

import com.healthcare.model.Appointment;
import com.healthcare.model.DashboardData;
import com.healthcare.model.Role;
import com.healthcare.model.User;
import com.healthcare.service.StatsService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.table.DefaultTableModel;

/** Statistics cards, recent appointments and today's schedule. */
public class OverviewPage extends Page {
    private static final Color[] ACCENTS = {
        Theme.BLUE, new Color(0x8761C9), new Color(0x3C9A70), new Color(0xD08A42)
    };

    private final User user;
    private final StatsService statsService = new StatsService();
    private final JPanel statsRow = Ui.transparent(new GridLayout(1, 4, 14, 0));
    private final DefaultTableModel recent =
            Ui.tableModel("Patient", "Doctor", "Date & time", "Department", "Status");
    private final JPanel todayList = new JPanel();
    private final JLabel greeting = Ui.title(" ");

    public OverviewPage(User user, BaseDashboard dashboard) {
        this.user = user;

        JPanel heading = Ui.transparent(new GridLayout(3, 1, 0, 2));
        String date = LocalDate.now().format(
                DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.ENGLISH));
        heading.add(Ui.label(date.toUpperCase(Locale.ENGLISH), Font.BOLD, 11, Theme.MUTED));
        heading.add(greeting);
        heading.add(Ui.muted("Here is your overview."));

        JPanel top = Ui.transparent(new BorderLayout(0, 18));
        JPanel welcome = Ui.transparent(new BorderLayout());
        welcome.add(heading, BorderLayout.WEST);
        if (user.getRole() != Role.DOCTOR) {
            JButton book = Ui.primaryButton("+ New appointment");
            book.addActionListener(e -> {
                if (BookingForm.open(this, user)) {
                    refresh();
                }
            });
            JPanel holder = Ui.transparent(new java.awt.GridBagLayout());
            holder.add(book);
            welcome.add(holder, BorderLayout.EAST);
        }
        top.add(welcome, BorderLayout.NORTH);
        top.add(statsRow, BorderLayout.SOUTH);

        JPanel recentCard = Ui.card();
        JPanel recentHead = Ui.transparent(new BorderLayout());
        recentHead.add(Ui.label("Recent appointments", Font.BOLD, 15, Theme.INK), BorderLayout.WEST);
        JButton viewAll = Ui.button("View all");
        viewAll.addActionListener(e -> dashboard.showPage("Appointments"));
        recentHead.add(viewAll, BorderLayout.EAST);
        recentCard.add(recentHead, BorderLayout.NORTH);
        recentCard.add(Ui.scroll(Ui.table(recent)), BorderLayout.CENTER);

        JPanel todayCard = Ui.card();
        todayCard.add(Ui.label("Today's schedule", Font.BOLD, 15, Theme.INK), BorderLayout.NORTH);
        todayList.setBackground(Color.WHITE);
        todayList.setLayout(new BoxLayout(todayList, BoxLayout.Y_AXIS));
        JPanel todayHolder = new JPanel(new BorderLayout());
        todayHolder.setBackground(Color.WHITE);
        todayHolder.add(todayList, BorderLayout.NORTH);
        JScrollPane todayScroll = Ui.scroll(todayHolder);
        todayScroll.setBorder(null);
        todayCard.add(todayScroll, BorderLayout.CENTER);
        todayCard.setPreferredSize(new Dimension(270, 300));

        JPanel middle = Ui.transparent(new BorderLayout(14, 0));
        middle.add(recentCard, BorderLayout.CENTER);
        middle.add(todayCard, BorderLayout.EAST);

        add(top, BorderLayout.NORTH);
        add(middle, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        greeting.setText("Welcome, " + user.getFullName());
        Ui.attempt(this, () -> {
            DashboardData data = statsService.load(user);
            statsRow.removeAll();
            for (int i = 0; i < data.getStats().size(); i++) {
                statsRow.add(statCard(data.getStats().get(i), ACCENTS[i % ACCENTS.length]));
            }
            recent.setRowCount(0);
            for (Appointment a : data.getRecent()) {
                recent.addRow(new Object[] {a.getPatientName(), a.getDoctorName(),
                        a.getDateTime().format(Ui.DATE_TIME), a.getDepartment(), a.getStatus().toString()});
            }
            todayList.removeAll();
            if (data.getToday().isEmpty()) {
                todayList.add(Ui.muted("No appointments today."));
            }
            for (Appointment a : data.getToday()) {
                todayList.add(scheduleEntry(a));
            }
            revalidate();
            repaint();
        });
    }

    private JPanel statCard(DashboardData.Stat stat, Color accent) {
        JPanel card = Ui.card();
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 0, 0, 0, accent), card.getBorder()));
        card.add(Ui.muted(stat.getTitle()), BorderLayout.NORTH);
        card.add(Ui.label(String.valueOf(stat.getValue()), Font.BOLD, 28, Theme.INK), BorderLayout.CENTER);
        card.add(Ui.muted(stat.getNote()), BorderLayout.SOUTH);
        return card;
    }

    private JPanel scheduleEntry(Appointment a) {
        JPanel entry = Ui.transparent(new GridLayout(3, 1));
        entry.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0, 0, 12, 0),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 3, 0, 0, Theme.BLUE),
                        BorderFactory.createEmptyBorder(0, 10, 0, 0))));
        String other = user.getRole() == Role.PATIENT ? a.getDoctorName() : a.getPatientName();
        entry.add(Ui.label(a.getTime() + "  " + other, Font.BOLD, 12, Theme.INK));
        entry.add(Ui.muted((user.getRole() == Role.ADMIN ? a.getDoctorName() + " - " : "")
                + a.getDepartment()));
        entry.add(Ui.label(a.getStatus().toString(), Font.BOLD, 11,
                Ui.statusColour(a.getStatus().toString())));
        entry.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        entry.setAlignmentX(LEFT_ALIGNMENT);
        return entry;
    }
}
