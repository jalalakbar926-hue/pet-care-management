import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.time.LocalDate;
import java.util.Arrays;

/** Animated fantasy-themed Swing interface for the pet care management system. */
public class GUI extends JFrame {
    private final FileManager files = new FileManager();
    private final UserLogin auth = new UserLogin(files);
    private final UserRegistration users = new UserRegistration(files);
    private final ForgotPassword forgot = new ForgotPassword(files);
    private final RecordManager pets = new PetProfileManager(files);
    private final RecordManager vaccines = new VaccinationManager(files);
    private final RecordManager appointments = new AppointmentManager(files);
    private final RecordManager history = new CareHistoryManager(files);
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private final Color ink = new Color(38, 58, 57);
    private final Color teal = new Color(42, 137, 119);
    private final Color cream = new Color(250, 247, 239);
    private final Color coral = new Color(235, 139, 108);
    private User current;

    public GUI() {
        super("Pet Care | Happy Tails");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1120, 720);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        root.add(authPage(), "auth");
        root.add(dashboardPage(), "dash");
        setContentPane(root);
        cards.show(root, "auth");
    }

    private JPanel authPage() {
        AnimalPanel page = new AnimalPanel();
        page.setLayout(new BorderLayout());

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 0));
        form.setPreferredSize(new Dimension(370, 350));
        JLabel welcome = new JLabel("Welcome back");
        welcome.setFont(new Font("SansSerif", Font.BOLD, 27));
        welcome.setForeground(Color.WHITE);
        welcome.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel hint = new JLabel("Sign in to care for your companions");
        hint.setForeground(new Color(240, 244, 242));
        hint.setFont(new Font("SansSerif", Font.PLAIN, 13));
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(welcome);
        form.add(Box.createVerticalStrut(5));
        form.add(hint);
        form.add(Box.createVerticalStrut(28));
        JTextField identity = new JTextField();
        styleLoginField(identity);
        JLabel identityLabel = fieldLabel("Username, Email, or Phone");
        identityLabel.setForeground(Color.WHITE);
        form.add(new PopupLoginField(identityLabel, identity, 0));
        form.add(Box.createVerticalStrut(18));
        JPasswordField password = new JPasswordField();
        styleLoginField(password);
        JLabel passwordLabel = fieldLabel("Password");
        passwordLabel.setForeground(Color.WHITE);
        form.add(new PopupLoginField(passwordLabel, password, 10));
        form.add(Box.createVerticalStrut(20));
        JButton login = link("Sign in", () -> {});
        login.setFont(new Font("SansSerif", Font.BOLD, 16));
        login.setForeground(Color.WHITE);
        login.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(login);
        login.addActionListener(e -> {
            try {
                current = auth.login(identity.getText(), new String(password.getPassword()));
                if (current == null) throw new IllegalArgumentException("Login details were not recognized.");
                cards.show(root, "dash");
            } catch (Exception ex) { error(ex); }
        });

        JPanel formPosition = new JPanel(new GridBagLayout());
        formPosition.setOpaque(false);
        formPosition.setBorder(BorderFactory.createEmptyBorder(20, 20, 50, 62));
        GridBagConstraints formConstraints = new GridBagConstraints();
        formConstraints.gridx = 0;
        formConstraints.gridy = 0;
        formConstraints.anchor = GridBagConstraints.CENTER;
        formConstraints.fill = GridBagConstraints.HORIZONTAL;
        formConstraints.weightx = 1;
        formPosition.add(form, formConstraints);
        page.add(formPosition, BorderLayout.EAST);

        JPanel links = new JPanel();
        links.setOpaque(false);
        links.setLayout(new BoxLayout(links, BoxLayout.Y_AXIS));
        links.setBorder(BorderFactory.createEmptyBorder(0, 34, 26, 0));
        JButton createAccount = link("Create an account", this::showRegister);
        JButton forgotPassword = link("Forgot password?", this::showForgot);
        for (JButton option : new JButton[]{createAccount, forgotPassword}) {
            option.setForeground(new Color(84, 224, 190));
            option.setFont(new Font("SansSerif", Font.PLAIN, 14));
            option.setAlignmentX(Component.LEFT_ALIGNMENT);
            links.add(option);
            links.add(Box.createVerticalStrut(7));
        }
        page.add(links, BorderLayout.SOUTH);
        return page;
    }

    private JPanel dashboardPage() {
        JPanel base = new JPanel(new BorderLayout());
        base.setBackground(cream);
        JPanel sidebar = new JPanel();
        sidebar.setBackground(ink);
        sidebar.setPreferredSize(new Dimension(236, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(25, 19, 20, 19));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        JLabel brand = new JLabel("  HAPPY TAILS");
        brand.setForeground(Color.WHITE);
        brand.setFont(new Font("Serif", Font.BOLD, 21));
        sidebar.add(brand);
        JLabel sub = new JLabel("  PET CARE COMPANION");
        sub.setForeground(new Color(180, 211, 193));
        sub.setFont(new Font("SansSerif", Font.BOLD, 10));
        sidebar.add(sub);
        sidebar.add(Box.createVerticalStrut(34));
        for (Object[] item : new Object[][]{{"Pet profiles", pets}, {"Vaccinations", vaccines},
                {"Appointments", appointments}, {"Care history", history}}) {
            JButton nav = navButton((String) item[0]);
            nav.addActionListener(e -> open((RecordManager) item[1]));
            sidebar.add(nav);
            sidebar.add(Box.createVerticalStrut(8));
        }
        sidebar.add(Box.createVerticalGlue());
        JButton logout = navButton("Log out");
        logout.addActionListener(e -> { current = null; cards.show(root, "auth"); });
        sidebar.add(logout);

        JPanel content = new FaceoffPanel();
        content.setLayout(new BorderLayout(0, 22));
        content.setBorder(BorderFactory.createEmptyBorder(30, 34, 30, 34));
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Your care dashboard");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Serif", Font.BOLD, 32));
        header.add(title, BorderLayout.NORTH);
        JLabel welcome = new JLabel("A happy, healthy life starts with thoughtful care.");
        welcome.setForeground(new Color(229, 235, 240));
        welcome.setFont(new Font("SansSerif", Font.PLAIN, 15));
        header.add(welcome, BorderLayout.SOUTH);
        content.add(header, BorderLayout.NORTH);

        JPanel cardsPanel = new JPanel(new GridLayout(2, 2, 16, 16));
        cardsPanel.setOpaque(false);
        cardsPanel.add(overviewCard("🐾", "Pet profiles", "Meet the stars of your family", pets));
        cardsPanel.add(overviewCard("✿", "Vaccinations", "Keep every wellness visit on track", vaccines));
        cardsPanel.add(overviewCard("♡", "Appointments", "Plan their next checkup", appointments));
        cardsPanel.add(overviewCard("☀", "Care history", "Remember every important moment", history));
        JPanel cardsWrap = new JPanel(new GridBagLayout());
        cardsWrap.setOpaque(false);
        cardsPanel.setPreferredSize(new Dimension(570, 410));
        cardsWrap.add(cardsPanel);
        content.add(cardsWrap, BorderLayout.CENTER);
        base.add(sidebar, BorderLayout.WEST);
        base.add(content, BorderLayout.CENTER);
        return base;
    }

    private JPanel overviewCard(String icon, String title, String copy, RecordManager manager) {
        JPanel card = new JPanel(new BorderLayout(10, 9)) {
            @Override protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(new Color(255, 255, 255, 205));
                g.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 22, 22));
                g.dispose();
                super.paintComponent(graphics);
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(229, 232, 221)),
                BorderFactory.createEmptyBorder(19, 20, 17, 20)));
        JLabel symbol = new JLabel(icon);
        symbol.setFont(new Font("SansSerif", Font.PLAIN, 27));
        symbol.setForeground(teal);
        JLabel heading = new JLabel(title);
        heading.setFont(new Font("SansSerif", Font.BOLD, 18));
        heading.setForeground(ink);
        JLabel description = new JLabel("<html>" + copy + "<br><b>" + manager.all().size() + "</b> records</html>");
        description.setFont(new Font("SansSerif", Font.PLAIN, 13));
        description.setForeground(new Color(106, 122, 114));
        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(heading);
        text.add(Box.createVerticalStrut(7));
        text.add(description);
        card.add(symbol, BorderLayout.WEST);
        card.add(text, BorderLayout.CENTER);
        JButton open = button("Open section", new Color(236, 245, 238));
        open.setForeground(teal);
        open.setHorizontalAlignment(SwingConstants.LEFT);
        open.addActionListener(e -> open(manager));
        card.add(open, BorderLayout.SOUTH);
        return card;
    }

    private void showRegister() {
        JTextField username = new JTextField(), email = new JTextField(), phone = new JTextField();
        JPasswordField password = new JPasswordField(), confirm = new JPasswordField();
        Object[] form = {"Username", username, "Email", email, "Phone", phone,
                "Password", password, "Confirm password", confirm};
        if (JOptionPane.showConfirmDialog(this, form, "Create account", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                users.register(username.getText(), email.getText(), phone.getText(),
                        new String(password.getPassword()), new String(confirm.getPassword()));
                info("Account created. You can sign in now.");
            } catch (Exception ex) { error(ex); }
        }
    }

    private void showForgot() {
        try {
            String email = JOptionPane.showInputDialog(this, "Registered email (Cancel to go back)");
            if (email == null) return;
            String otp = forgot.start(email);
            info("Demo OTP (not sent): " + otp);
            boolean verified = false;
            for (int i = 0; i < 3 && !verified; i++) {
                String entry = JOptionPane.showInputDialog(this, "Enter OTP (attempt " + (i + 1) + " of 3)");
                if (entry == null) return;
                verified = forgot.verify(entry);
            }
            if (!verified) throw new IllegalArgumentException("OTP expired or maximum attempts reached.");
            JPasswordField next = new JPasswordField(), confirm = new JPasswordField();
            if (JOptionPane.showConfirmDialog(this, new Object[]{"New password", next, "Confirm password", confirm},
                    "Reset password", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                forgot.reset(new String(next.getPassword()), new String(confirm.getPassword()));
                info("Password updated.");
            }
        } catch (Exception ex) { error(ex); }
    }

    private void open(RecordManager manager) {
        String[] labels = manager.labels();
        DefaultTableModel model = new DefaultTableModel(labels, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        for (CareRecord record : manager.all()) model.addRow(record.values());
        JTable table = new JTable(model);
        table.setRowHeight(30);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setSelectionBackground(new Color(211, 235, 222));
        table.setGridColor(new Color(232, 236, 229));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(235, 243, 235));

        JPanel page = new JPanel(new BorderLayout(0, 15));
        page.setBackground(cream);
        page.setBorder(BorderFactory.createEmptyBorder(24, 30, 24, 30));
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel heading = new JLabel(sectionName(manager));
        heading.setFont(new Font("Serif", Font.BOLD, 28));
        heading.setForeground(ink);
        top.add(heading, BorderLayout.WEST);
        JButton back = button("← Dashboard", ink);
        back.addActionListener(e -> cards.show(root, "dash"));
        top.add(back, BorderLayout.EAST);
        page.add(top, BorderLayout.NORTH);
        page.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 0));
        actions.setOpaque(false);
        JButton add = button("Add record", teal), edit = button("Edit", ink);
        JButton delete = button("Delete", new Color(175, 81, 75));
        JButton search = button("Search", ink), refresh = button("Refresh", ink);
        JButton reminders = button("Upcoming / completed", ink);
        for (JButton b : new JButton[]{add, edit, delete, search, refresh, reminders}) actions.add(b);
        page.add(actions, BorderLayout.SOUTH);

        add.addActionListener(e -> { if (recordDialog(manager, null)) refresh(manager, model); });
        edit.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { info("Select a record first."); return; }
            CareRecord old = manager.find(String.valueOf(model.getValueAt(row, 0)));
            if (old != null && recordDialog(manager, old)) refresh(manager, model);
        });
        delete.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { info("Select a record first."); return; }
            String id = String.valueOf(model.getValueAt(row, 0));
            if (JOptionPane.showConfirmDialog(this, "Delete " + id + "?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                try { manager.delete(id); refresh(manager, model); } catch (Exception ex) { error(ex); }
            }
        });
        search.addActionListener(e -> {
            String query = JOptionPane.showInputDialog(this, "Search records");
            if (query != null) {
                model.setRowCount(0);
                for (CareRecord r : manager.all()) {
                    if (Arrays.stream(r.values()).anyMatch(x -> x.toLowerCase().contains(query.toLowerCase()))) model.addRow(r.values());
                }
            }
        });
        refresh.addActionListener(e -> refresh(manager, model));
        reminders.addActionListener(e -> showReminders(manager, model));
        root.add(page, "records");
        cards.show(root, "records");
    }

    private void showReminders(RecordManager manager, DefaultTableModel model) {
        model.setRowCount(0);
        LocalDate today = LocalDate.now();
        for (CareRecord record : manager.all()) {
            boolean match = false;
            try {
                if (manager == vaccines) {
                    LocalDate date = LocalDate.parse(record.value(4));
                    match = !date.isBefore(today) && !date.isAfter(today.plusDays(30));
                } else if (manager == appointments) match = !LocalDate.parse(record.value(3)).isAfter(today);
            } catch (Exception ignored) { }
            if (match) model.addRow(record.values());
        }
        if (manager != vaccines && manager != appointments) info("No reminders for this section.");
    }

    private boolean recordDialog(RecordManager manager, CareRecord old) {
        String[] labels = manager.labels();
        String[] values = old == null ? new String[labels.length] : old.values();
        JTextField[] fields = new JTextField[labels.length];
        Object[] form = new Object[labels.length * 2];
        for (int i = 0; i < labels.length; i++) {
            form[i * 2] = labels[i] + (i == 0 && old == null ? " (automatic)" : "");
            fields[i] = new JTextField(old == null ? "" : values[i], 24);
            if (i == 0 && old == null) fields[i].setEditable(false);
            form[i * 2 + 1] = fields[i];
        }
        if (JOptionPane.showConfirmDialog(this, form, old == null ? "Add " + sectionName(manager) : "Update " + sectionName(manager),
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return false;
        try {
            for (int i = 0; i < fields.length; i++) values[i] = fields[i].getText().trim();
            if (old != null) values[0] = old.getId();
            manager.save(values);
            return true;
        } catch (Exception ex) { error(ex); return false; }
    }

    private void refresh(RecordManager manager, DefaultTableModel model) {
        model.setRowCount(0);
        for (CareRecord record : manager.all()) model.addRow(record.values());
    }

    private String sectionName(RecordManager manager) {
        if (manager == pets) return "Pet profiles";
        if (manager == vaccines) return "Vaccination records";
        if (manager == appointments) return "Appointments";
        return "Pet care history";
    }

    private JLabel fieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(new Color(74, 91, 84));
        label.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));
        return label;
    }

    private void styleLoginField(JTextField field) {
        field.setOpaque(false);
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setFont(new Font("SansSerif", Font.PLAIN, 16));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255, 255, 255, 185), 1),
                BorderFactory.createEmptyBorder(9, 11, 9, 11)));
        field.setMinimumSize(new Dimension(250, 44));
        field.setPreferredSize(new Dimension(320, 44));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    /** Moves each transparent label-and-field pair upward into view on startup. */
    private class PopupLoginField extends JPanel {
        private final JLabel label;
        private final JTextField field;
        private float progress;
        private int delayFrames;

        PopupLoginField(JLabel label, JTextField field, int delayFrames) {
            this.label = label;
            this.field = field;
            this.delayFrames = delayFrames;
            setOpaque(false);
            setLayout(null);
            setPreferredSize(new Dimension(320, 72));
            setMinimumSize(new Dimension(250, 72));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            label.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));
            add(label);
            add(field);

            Timer entrance = new Timer(16, e -> {
                if (this.delayFrames > 0) this.delayFrames--;
                else {
                    progress = Math.min(1f, progress + 0.07f);
                    doLayout();
                    repaint();
                    if (progress >= 1f) ((Timer) e.getSource()).stop();
                }
            });
            entrance.start();
        }

        @Override public void doLayout() {
            int slide = Math.round((1f - progress) * 76f);
            label.setBounds(0, slide, getWidth(), 24);
            field.setBounds(0, slide + 25, getWidth(), 44);
        }

        @Override protected void paintChildren(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.clipRect(0, 0, getWidth(), getHeight());
            super.paintChildren(g);
            g.dispose();
        }
    }

    /** Dragon-scale input surface with a short entrance and focus-glow animation. */
    private class ScaleInputPanel extends JPanel {
        private final JComponent input;
        private float entrance;
        private int delay;
        private boolean hovered;

        ScaleInputPanel(JComponent input, int delayFrames) {
            this.input = input;
            this.delay = delayFrames;
            setOpaque(false);
            setLayout(null);
            setPreferredSize(new Dimension(290, 46));
            setMinimumSize(new Dimension(180, 46));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            input.setOpaque(false);
            input.setForeground(new Color(244, 248, 240));
            ((JTextField) input).setCaretColor(new Color(255, 193, 91));
            input.setFont(new Font("SansSerif", Font.PLAIN, 14));
            input.setBorder(BorderFactory.createEmptyBorder(4, 1, 4, 1));
            add(input);
            input.addFocusListener(new java.awt.event.FocusAdapter() {
                @Override public void focusGained(java.awt.event.FocusEvent e) { repaint(); }
                @Override public void focusLost(java.awt.event.FocusEvent e) { repaint(); }
            });
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseEntered(java.awt.event.MouseEvent e) { hovered = true; repaint(); }
                @Override public void mouseExited(java.awt.event.MouseEvent e) { hovered = false; repaint(); }
            });
            input.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseEntered(java.awt.event.MouseEvent e) { hovered = true; repaint(); }
                @Override public void mouseExited(java.awt.event.MouseEvent e) { hovered = false; repaint(); }
            });
            Timer popup = new Timer(16, e -> {
                if (this.delay > 0) this.delay--;
                else {
                    entrance = Math.min(1f, entrance + 0.09f);
                    revalidate();
                    repaint();
                    if (entrance >= 1f) ((Timer) e.getSource()).stop();
                }
            });
            popup.start();
        }

        @Override public void doLayout() {
            int top = 5 + Math.round((1f - entrance) * 16f);
            input.setBounds(17, top, Math.max(0, getWidth() - 34), 36);
        }

        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            RoundRectangle2D shape = new RoundRectangle2D.Double(2, 2, getWidth() - 4, getHeight() - 4, 17, 17);
            g.setPaint(new GradientPaint(0, 0, new Color(50, 78, 72), 0, getHeight(), new Color(22, 39, 43)));
            g.fill(shape);
            Shape oldClip = g.getClip();
            g.clip(shape);
            for (int row = 0; row < 4; row++) {
                int y = 3 + row * 12;
                for (int x = -10 + (row % 2) * 9; x < getWidth(); x += 18) {
                    g.setColor((row + x / 18) % 2 == 0
                            ? new Color(180, 198, 153, 82) : new Color(106, 154, 126, 92));
                    g.drawArc(x, y, 19, 17, 190, 160);
                }
            }
            g.setClip(oldClip);
            boolean active = input.isFocusOwner() || hovered;
            g.setStroke(new BasicStroke(active ? 2.2f : 1.2f));
            g.setColor(active ? new Color(255, 191, 91, 235) : new Color(205, 220, 185, 150));
            g.draw(shape);
            g.dispose();
            super.paintComponent(graphics);
        }

        @Override protected void paintChildren(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.clip(new RoundRectangle2D.Double(2, 2, getWidth() - 4, getHeight() - 4, 17, 17));
            super.paintChildren(g);
            g.dispose();
        }
    }

    private JButton button(String text, Color color) {
        JButton b = new JButton(text);
        b.setBackground(color);
        b.setForeground(color.equals(new Color(236, 245, 238)) ? teal : Color.WHITE);
        b.setFocusPainted(false);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JButton navButton(String text) {
        JButton b = button("  " + text, ink);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(200, 44));
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setBorder(BorderFactory.createEmptyBorder(11, 12, 11, 8));
        return b;
    }

    private JButton link(String text, Runnable action) {
        JButton b = new JButton(text);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setForeground(teal);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            private Color restingColor;
            @Override public void mouseEntered(java.awt.event.MouseEvent e) {
                restingColor = b.getForeground();
                b.setForeground(restingColor.brighter());
            }
            @Override public void mouseExited(java.awt.event.MouseEvent e) {
                if (restingColor != null) b.setForeground(restingColor);
            }
        });
        b.addActionListener(e -> action.run());
        return b;
    }

    private void info(String message) {
        JOptionPane.showMessageDialog(this, message, "Happy Tails", JOptionPane.INFORMATION_MESSAGE);
    }

    private void error(Exception exception) {
        JOptionPane.showMessageDialog(this, exception.getMessage() == null ? "Operation failed." : exception.getMessage(),
                "Happy Tails", JOptionPane.ERROR_MESSAGE);
    }

    /** Animated storm and fire login background. */
    private class AnimalPanel extends JPanel {
        private int animationFrame;

        AnimalPanel() {
            setOpaque(false);
            new Timer(40, e -> { animationFrame++; if (isShowing()) repaint(); }).start();
        }

        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            if (getWidth() <= 0 || getHeight() <= 0) return;
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            int w = getWidth(), h = getHeight();
            g.setColor(new Color(8, 11, 21, 92));
            g.fillRect(0, 0, w, h);
            drawSkyAndSun(g, w, h);
            drawGreenMountains(g, w, h);
            drawGrassField(g, w, h);
            drawCatPlayingWithButterfly(g, w, h);
            drawDogWithFlower(g, w, h);
            g.dispose();
        }

        private void drawSkyAndSun(Graphics2D g, int w, int h) {
            Graphics2D sky = (Graphics2D) g.create();
            sky.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int horizon = (int) (h * 0.57);
            Path2D skyShape = new Path2D.Double();
            skyShape.moveTo(0, 0);
            skyShape.lineTo(w, 0);
            skyShape.lineTo(w, horizon - 14);
            skyShape.curveTo(w * 0.75, horizon + 12, w * 0.39, horizon - 18, 0, horizon + 8);
            skyShape.closePath();
            sky.setPaint(new GradientPaint(0, 0, new Color(75, 139, 207),
                    0, horizon, new Color(33, 69, 111)));
            sky.fill(skyShape);

            // A softly glowing sun warms the left side; the right stays darker for white login labels.
            int sunX = (int) (w * 0.20);
            int sunY = (int) (h * 0.19);
            float radius = Math.max(55, h * 0.17f);
            sky.setPaint(new RadialGradientPaint(new Point(sunX, sunY), radius,
                    new float[]{0f, 0.55f, 1f}, new Color[]{new Color(255, 226, 153, 110),
                    new Color(255, 211, 133, 52), new Color(255, 211, 133, 0)}));
            sky.fillOval(sunX - (int) radius, sunY - (int) radius,
                    (int) radius * 2, (int) radius * 2);
            sky.setPaint(new GradientPaint(sunX, sunY - 29, new Color(255, 239, 190),
                    sunX, sunY + 29, new Color(255, 190, 112)));
            sky.fillOval(sunX - 29, sunY - 29, 58, 58);

            double cloudScale = Math.min(w / 1120.0, h / 720.0);
            drawCloud(sky, (int) (w * 0.045), (int) (h * 0.09), cloudScale * 0.9, 210);
            drawCloud(sky, (int) (w * 0.34), (int) (h * 0.20), cloudScale * 0.75, 190);
            drawCloud(sky, (int) (w * 0.49), (int) (h * 0.065), cloudScale * 0.72, 175);
            sky.dispose();
        }

        private void drawCloud(Graphics2D g, int x, int y, double scale, int alpha) {
            Graphics2D cloud = (Graphics2D) g.create();
            cloud.translate(x, y);
            cloud.scale(scale, scale);
            cloud.setColor(new Color(238, 246, 255, alpha));
            cloud.fill(new Ellipse2D.Double(0, 30, 95, 42));
            cloud.fill(new Ellipse2D.Double(42, 11, 72, 61));
            cloud.fill(new Ellipse2D.Double(91, 27, 74, 45));
            cloud.fill(new RoundRectangle2D.Double(27, 38, 125, 34, 17, 17));
            cloud.dispose();
        }

        private void drawGreenMountains(Graphics2D g, int w, int h) {
            double base = h * 0.83;
            Path2D farRange = new Path2D.Double();
            farRange.moveTo(0, base);
            farRange.lineTo(0, h * 0.43);
            farRange.lineTo(w * 0.10, h * 0.19);
            farRange.lineTo(w * 0.23, h * 0.47);
            farRange.lineTo(w * 0.37, h * 0.14);
            farRange.lineTo(w * 0.53, h * 0.46);
            farRange.lineTo(w * 0.70, h * 0.18);
            farRange.lineTo(w * 0.84, h * 0.43);
            farRange.lineTo(w, h * 0.24);
            farRange.lineTo(w, base);
            farRange.closePath();
            g.setPaint(new GradientPaint(0, (int) (h * 0.14), new Color(106, 164, 105),
                    0, (int) base, new Color(61, 119, 76)));
            g.fill(farRange);

            Path2D nearRange = new Path2D.Double();
            nearRange.moveTo(0, base);
            nearRange.lineTo(0, h * 0.55);
            nearRange.lineTo(w * 0.16, h * 0.34);
            nearRange.lineTo(w * 0.31, h * 0.58);
            nearRange.lineTo(w * 0.48, h * 0.30);
            nearRange.lineTo(w * 0.63, h * 0.57);
            nearRange.lineTo(w * 0.79, h * 0.35);
            nearRange.lineTo(w * 0.91, h * 0.56);
            nearRange.lineTo(w, h * 0.43);
            nearRange.lineTo(w, base);
            nearRange.closePath();
            g.setPaint(new GradientPaint(0, (int) (h * 0.30), new Color(68, 132, 73),
                    0, (int) base, new Color(36, 91, 57)));
            g.fill(nearRange);

            // Sunlit green facets make the ridges read as mountains, not a flat gray wall.
            g.setColor(new Color(146, 188, 103, 210));
            Path2D slopeOne = new Path2D.Double();
            slopeOne.moveTo(w * 0.37, h * 0.14);
            slopeOne.lineTo(w * 0.31, h * 0.35);
            slopeOne.lineTo(w * 0.37, h * 0.30);
            slopeOne.lineTo(w * 0.42, h * 0.39);
            slopeOne.closePath();
            g.fill(slopeOne);
            Path2D slopeTwo = new Path2D.Double();
            slopeTwo.moveTo(w * 0.70, h * 0.18);
            slopeTwo.lineTo(w * 0.64, h * 0.38);
            slopeTwo.lineTo(w * 0.70, h * 0.32);
            slopeTwo.lineTo(w * 0.75, h * 0.42);
            slopeTwo.closePath();
            g.fill(slopeTwo);
        }

        private void drawGrassField(Graphics2D g, int w, int h) {
            Graphics2D field = (Graphics2D) g.create();
            field.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int top = (int) (h * 0.79);
            Path2D hill = new Path2D.Double();
            hill.moveTo(0, h);
            hill.lineTo(0, top + 18);
            hill.curveTo(w * 0.18, top - 20, w * 0.34, top + 32, w * 0.52, top + 8);
            hill.curveTo(w * 0.68, top - 18, w * 0.82, top + 15, w, top - 3);
            hill.lineTo(w, h);
            hill.closePath();
            field.setPaint(new GradientPaint(0, top - 20, new Color(83, 129, 99, 225),
                    0, h, new Color(37, 78, 59, 245)));
            field.fill(hill);

            // Fine blades add texture along the meadow edge without covering the pets.
            for (int i = 0; i < 115; i++) {
                int x = i * Math.max(w, 1) / 114;
                int baseY = h - (i * 37 % Math.max(35, h / 9));
                int bladeHeight = 10 + i * 19 % 26;
                field.setColor(i % 3 == 0 ? new Color(157, 190, 122, 150)
                        : new Color(102, 157, 104, 145));
                field.setStroke(new BasicStroke(i % 4 == 0 ? 2f : 1.3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                field.draw(new java.awt.geom.QuadCurve2D.Double(x, baseY, x - 4, baseY - bladeHeight / 2.0,
                        x + (i % 2 == 0 ? 5 : -5), baseY - bladeHeight));
            }

            int[] flowerX = {34, 112, 426, 484, 704, 774, 854};
            int[] flowerY = {0, 11, 4, 18, 8, 20, 6};
            Color[] petals = {new Color(255, 221, 143), new Color(239, 178, 207),
                    new Color(220, 220, 255), new Color(255, 204, 128)};
            for (int i = 0; i < flowerX.length; i++) {
                int fx = (int) (flowerX[i] * (w / 1120.0));
                int fy = (int) (h * 0.84) + flowerY[i];
                drawMeadowFlower(field, fx, fy, 0.62 + (i % 2) * 0.12, petals[i % petals.length]);
            }
            field.dispose();
        }

        private void drawMeadowFlower(Graphics2D g, int x, int y, double scale, Color petalColor) {
            Graphics2D flower = (Graphics2D) g.create();
            flower.translate(x, y);
            flower.scale(scale, scale);
            flower.setColor(new Color(122, 177, 116));
            flower.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            flower.draw(new java.awt.geom.QuadCurve2D.Double(0, 8, -2, 27, 2, 43));
            flower.draw(new java.awt.geom.QuadCurve2D.Double(0, 28, -9, 20, -14, 23));
            flower.setColor(petalColor);
            for (int i = 0; i < 6; i++) {
                double angle = i * Math.PI / 3;
                int px = (int) (10 * Math.cos(angle));
                int py = (int) (10 * Math.sin(angle));
                flower.fill(new Ellipse2D.Double(px - 5, py - 5, 10, 10));
            }
            flower.setColor(new Color(248, 207, 105));
            flower.fill(new Ellipse2D.Double(-5, -5, 10, 10));
            flower.dispose();
        }

        private void drawCatPlayingWithButterfly(Graphics2D g, int w, int h) {
            double scale = Math.max(0.72, Math.min(1.18, Math.min(w / 1120.0, h / 720.0)));
            int x = (int) (w * 0.075);
            int y = (int) (h * 0.31);
            double bob = Math.sin(animationFrame * 0.055) * 3.0;
            int pawBob = (int) (Math.sin(animationFrame * 0.075) * 17);

            Graphics2D cat = (Graphics2D) g.create();
            cat.translate(x, y + bob);
            cat.scale(scale, scale);
            cat.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Curled tail and seated body.
            cat.setColor(new Color(197, 207, 222));
            cat.setStroke(new BasicStroke(31, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            cat.draw(new java.awt.geom.QuadCurve2D.Double(117, 294, 28, 291, 41, 218));
            cat.setPaint(new GradientPaint(82, 170, new Color(255, 255, 255),
                    259, 354, new Color(213, 221, 234)));
            cat.fill(new Ellipse2D.Double(75, 174, 218, 190));
            cat.setColor(new Color(249, 250, 255));
            cat.fill(new RoundRectangle2D.Double(115, 286, 75, 80, 32, 32));
            cat.fill(new RoundRectangle2D.Double(218, 286, 73, 80, 32, 32));

            // Raised paw reaches toward the butterfly; the shoulder stays attached to the chest.
            cat.setColor(new Color(230, 235, 244));
            cat.setStroke(new BasicStroke(34, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            cat.draw(new java.awt.geom.QuadCurve2D.Double(235, 284, 280, 235 + pawBob / 2.0, 306, 169 + pawBob));
            cat.setColor(Color.WHITE);
            cat.fill(new Ellipse2D.Double(289, 143 + pawBob, 43, 39));

            // Ears, head and cheeks.
            Path2D ears = new Path2D.Double();
            ears.moveTo(149, 122); ears.lineTo(158, 48); ears.lineTo(208, 96);
            ears.lineTo(247, 91); ears.lineTo(301, 45); ears.lineTo(307, 128);
            ears.closePath();
            cat.setColor(new Color(238, 242, 249)); cat.fill(ears);
            Path2D innerEars = new Path2D.Double();
            innerEars.moveTo(166, 101); innerEars.lineTo(170, 67); innerEars.lineTo(195, 96); innerEars.closePath();
            innerEars.moveTo(263, 93); innerEars.lineTo(295, 64); innerEars.lineTo(297, 104); innerEars.closePath();
            cat.setColor(new Color(236, 166, 180)); cat.fill(innerEars);
            cat.setPaint(new GradientPaint(166, 91, Color.WHITE, 294, 238, new Color(221, 228, 239)));
            cat.fill(new Ellipse2D.Double(143, 83, 174, 166));
            cat.setColor(Color.WHITE);
            cat.fill(new Ellipse2D.Double(153, 171, 75, 57));
            cat.fill(new Ellipse2D.Double(231, 171, 75, 57));

            // Bright, alert eyes follow the butterfly, with a small nose and whiskers.
            cat.setColor(new Color(122, 157, 124));
            cat.fill(new Ellipse2D.Double(185, 145, 23, 31));
            cat.fill(new Ellipse2D.Double(253, 145, 23, 31));
            cat.setColor(new Color(35, 43, 39));
            cat.fill(new Ellipse2D.Double(193, 150, 10, 22));
            cat.fill(new Ellipse2D.Double(261, 150, 10, 22));
            cat.setColor(Color.WHITE);
            cat.fill(new Ellipse2D.Double(195, 151, 5, 6));
            cat.fill(new Ellipse2D.Double(263, 151, 5, 6));
            cat.setColor(new Color(218, 133, 151));
            Path2D nose = new Path2D.Double();
            nose.moveTo(220, 183); nose.lineTo(239, 183); nose.lineTo(230, 193); nose.closePath(); cat.fill(nose);
            cat.setColor(new Color(131, 139, 151));
            cat.setStroke(new BasicStroke(1.7f));
            cat.draw(new java.awt.geom.QuadCurve2D.Double(230, 192, 222, 206, 213, 199));
            cat.draw(new java.awt.geom.QuadCurve2D.Double(230, 192, 238, 206, 247, 199));
            cat.draw(new java.awt.geom.QuadCurve2D.Double(171, 190, 137, 181, 112, 185));
            cat.draw(new java.awt.geom.QuadCurve2D.Double(174, 202, 141, 207, 119, 219));
            cat.draw(new java.awt.geom.QuadCurve2D.Double(289, 190, 324, 181, 348, 185));
            cat.draw(new java.awt.geom.QuadCurve2D.Double(286, 202, 319, 207, 341, 219));
            cat.dispose();

            int butterflyX = x + (int) ((294 + Math.sin(animationFrame * 0.043) * 46) * scale);
            int butterflyY = y + (int) ((106 + Math.sin(animationFrame * 0.068) * 34) * scale);
            drawButterfly(g, butterflyX, butterflyY, scale, animationFrame);
        }

        private void drawButterfly(Graphics2D g, int x, int y, double scale, int frame) {
            Graphics2D b = (Graphics2D) g.create();
            b.translate(x, y);
            b.scale(scale, scale);
            double flutter = 0.35 + 0.65 * Math.abs(Math.sin(frame * 0.24));
            b.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            b.setColor(new Color(255, 183, 104, 235));
            b.fill(new Ellipse2D.Double(-27 * flutter, -20, 27 * flutter, 25));
            b.fill(new Ellipse2D.Double(0, -20, 27 * flutter, 25));
            b.setColor(new Color(170, 125, 201, 230));
            b.fill(new Ellipse2D.Double(-20 * flutter, 2, 20 * flutter, 20));
            b.fill(new Ellipse2D.Double(0, 2, 20 * flutter, 20));
            b.setColor(new Color(72, 55, 66));
            b.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            b.drawLine(0, -8, 0, 19);
            b.setStroke(new BasicStroke(1.5f));
            b.draw(new java.awt.geom.QuadCurve2D.Double(-1, -8, -12, -22, -16, -18));
            b.draw(new java.awt.geom.QuadCurve2D.Double(1, -8, 12, -22, 16, -18));
            b.dispose();
        }

        private void drawDogWithFlower(Graphics2D g, int w, int h) {
            double scale = Math.max(0.64, Math.min(0.9, Math.min(w / 1420.0, h / 820.0)));
            int x = (int) (w * 0.405);
            int y = (int) (h * 0.405);
            int wag = (int) (Math.sin(animationFrame * 0.16) * 15);

            Graphics2D dog = (Graphics2D) g.create();
            dog.translate(x, y);
            dog.scale(scale, scale);
            dog.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Curled, gently wagging tail and seated golden coat.
            dog.setColor(new Color(190, 128, 79));
            dog.setStroke(new BasicStroke(24, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            dog.draw(new java.awt.geom.QuadCurve2D.Double(68, 227, 12, 203 + wag, 47, 169));
            dog.setPaint(new GradientPaint(75, 160, new Color(202, 143, 91),
                    206, 343, new Color(158, 99, 62)));
            dog.fill(new RoundRectangle2D.Double(56, 164, 173, 187, 78, 78));
            dog.setColor(new Color(247, 229, 202));
            dog.fill(new Ellipse2D.Double(100, 207, 92, 131));
            dog.setColor(new Color(185, 122, 75));
            dog.fill(new RoundRectangle2D.Double(60, 299, 76, 54, 28, 28));
            dog.fill(new RoundRectangle2D.Double(158, 299, 76, 54, 28, 28));
            dog.setColor(new Color(239, 216, 187));
            dog.fill(new Ellipse2D.Double(66, 327, 69, 30));
            dog.fill(new Ellipse2D.Double(160, 327, 69, 30));

            // Broad puppy face and soft floppy ears.
            dog.setColor(new Color(147, 91, 57));
            Path2D ears = new Path2D.Double();
            ears.moveTo(72, 102); ears.curveTo(31, 95, 24, 160, 58, 192);
            ears.curveTo(81, 199, 91, 163, 97, 139); ears.closePath();
            ears.moveTo(190, 104); ears.curveTo(230, 93, 247, 150, 218, 188);
            ears.curveTo(196, 197, 184, 164, 178, 139); ears.closePath();
            dog.fill(ears);
            dog.setPaint(new GradientPaint(67, 76, new Color(215, 160, 108),
                    203, 228, new Color(185, 119, 72)));
            dog.fill(new Ellipse2D.Double(57, 68, 174, 166));
            dog.setColor(new Color(239, 216, 187));
            dog.fill(new Ellipse2D.Double(93, 159, 105, 63));

            // Gentle eyes, muzzle and smile.
            dog.setColor(new Color(61, 43, 34));
            dog.fill(new Ellipse2D.Double(96, 130, 13, 19));
            dog.fill(new Ellipse2D.Double(178, 130, 13, 19));
            dog.setColor(Color.WHITE);
            dog.fill(new Ellipse2D.Double(99, 132, 4, 5));
            dog.fill(new Ellipse2D.Double(181, 132, 4, 5));
            dog.setColor(new Color(55, 42, 38));
            dog.fill(new Ellipse2D.Double(135, 169, 27, 19));
            dog.setColor(new Color(116, 74, 62));
            dog.setStroke(new BasicStroke(2f));
            dog.draw(new java.awt.geom.QuadCurve2D.Double(148, 185, 139, 203, 126, 194));
            dog.draw(new java.awt.geom.QuadCurve2D.Double(148, 185, 158, 203, 172, 194));

            // A bright flower sits between the ears, with a stem and five petals.
            dog.setColor(new Color(87, 135, 85));
            dog.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            dog.draw(new java.awt.geom.QuadCurve2D.Double(145, 87, 143, 72, 150, 61));
            dog.setColor(new Color(245, 143, 178));
            for (int petal = 0; petal < 5; petal++) {
                double angle = petal * Math.PI * 2 / 5;
                int px = 151 + (int) (14 * Math.cos(angle));
                int py = 59 + (int) (14 * Math.sin(angle));
                dog.fill(new Ellipse2D.Double(px - 8, py - 8, 16, 16));
            }
            dog.setColor(new Color(255, 215, 102));
            dog.fill(new Ellipse2D.Double(144, 52, 15, 15));
            dog.dispose();
        }

    }

    /** Animated face-off background for the signed-in dashboard. */
    private class FaceoffPanel extends JPanel {
        private int animationFrame;
        private BufferedImage foxImage;
        private BufferedImage krakenImage;

        FaceoffPanel() {
            setOpaque(true);
            try { foxImage = ImageIO.read(new File("assets/fox-dashboard.jpg")); } catch (Exception ignored) { }
            try { krakenImage = ImageIO.read(new File("assets/kraken-dashboard.jpg")); } catch (Exception ignored) { }
            new Timer(45, e -> { animationFrame++; repaint(); }).start();
        }

        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g.setPaint(new GradientPaint(0, 0, new Color(13, 23, 43), w, h, new Color(42, 34, 66)));
            g.fillRect(0, 0, w, h);

            if (foxImage != null) {
                double surge = 0.5 + 0.5 * Math.sin(animationFrame * 0.075);
                double zoom = 0.99 + surge * 0.04;
                int imageH = (int) (h * 0.94 * zoom);
                int imageW = (int) ((double) foxImage.getWidth() / foxImage.getHeight() * imageH);
                int x = 4 + (int) (surge * 18);
                int y = (h - imageH) / 2 + (int) (Math.sin(animationFrame * 0.11) * 4);
                g.drawImage(foxImage, x, y, imageW, imageH, null);
            }
            if (krakenImage != null) {
                double surge = 0.5 + 0.5 * Math.sin(animationFrame * 0.075 + 0.8);
                double zoom = 0.99 + surge * 0.04;
                int imageH = (int) (h * 0.94 * zoom);
                int imageW = (int) ((double) krakenImage.getWidth() / krakenImage.getHeight() * imageH);
                int x = w - imageW - 4 - (int) (surge * 18);
                int y = (h - imageH) / 2 + (int) (Math.sin(animationFrame * 0.11 + 0.9) * 4);
                g.drawImage(krakenImage, x, y, imageW, imageH, null);
            }

            // Darken the edges and open a glowing arena where their roars collide.
            g.setPaint(new GradientPaint(0, 0, new Color(8, 14, 30, 145), w / 2f, 0,
                    new Color(8, 14, 30, 25)));
            g.fillRect(0, 0, w / 2, h);
            g.setPaint(new GradientPaint(w / 2f, 0, new Color(8, 14, 30, 25), w, 0,
                    new Color(8, 14, 30, 145)));
            g.fillRect(w / 2, 0, w / 2, h);
            drawClash(g, w, h);

            Graphics2D dragon = (Graphics2D) g.create();
            if (foxImage != null || krakenImage != null) {
                dragon.dispose();
                g.dispose();
                return;
            }
            dragon.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.22f));
            dragon.translate(0, Math.sin(animationFrame * 0.045) * 8);
            dragon.translate(w * 0.56, h * 0.18);
            dragon.scale(Math.max(0.8, Math.min(1.35, h / 620.0)), Math.max(0.8, Math.min(1.35, h / 620.0)));

            // Sweep of the wings and curling tail create a clear dragon silhouette.
            Path2D wing = new Path2D.Double();
            wing.moveTo(145, 205); wing.curveTo(220, 88, 327, 47, 383, 66);
            wing.curveTo(333, 111, 312, 150, 304, 202);
            wing.curveTo(269, 173, 239, 174, 210, 218); wing.closePath();
            dragon.setColor(new Color(54, 126, 104));
            Graphics2D movingWing = (Graphics2D) dragon.create();
            movingWing.rotate(Math.sin(animationFrame * 0.045) * 0.035, 220, 200);
            movingWing.fill(wing);
            movingWing.dispose();
            dragon.setColor(new Color(242, 247, 229)); dragon.setStroke(new BasicStroke(3f));
            dragon.draw(new java.awt.geom.QuadCurve2D.Double(220, 184, 283, 108, 356, 83));
            dragon.draw(new java.awt.geom.QuadCurve2D.Double(252, 189, 280, 139, 331, 108));
            dragon.draw(new java.awt.geom.QuadCurve2D.Double(280, 196, 298, 157, 312, 132));

            // Curled tail.
            dragon.setColor(new Color(54, 126, 104));
            dragon.setStroke(new BasicStroke(24f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            dragon.draw(new java.awt.geom.CubicCurve2D.Double(118, 277, 56, 314, 52, 373, 102, 368));
            Path2D tailTip = new Path2D.Double();
            tailTip.moveTo(109, 358); tailTip.lineTo(148, 370); tailTip.lineTo(111, 391); tailTip.closePath();
            dragon.fill(tailTip);

            // Rounded head, snout, horns and friendly eye.
            dragon.setColor(new Color(63, 144, 116));
            dragon.fill(new Ellipse2D.Double(89, 124, 178, 160));
            dragon.fill(new RoundRectangle2D.Double(203, 189, 104, 72, 35, 35));
            Path2D horn = new Path2D.Double();
            horn.moveTo(119, 157); horn.curveTo(96, 125, 103, 94, 130, 113); horn.closePath();
            dragon.fill(horn);
            horn.reset(); horn.moveTo(214, 157); horn.curveTo(240, 119, 259, 120, 243, 164); horn.closePath();
            dragon.fill(horn);
            dragon.setColor(new Color(250, 229, 161));
            dragon.fill(new Ellipse2D.Double(209, 211, 13, 17));
            dragon.setColor(new Color(43, 74, 63));
            dragon.fill(new Ellipse2D.Double(215, 214, 5, 12));
            dragon.fill(new Ellipse2D.Double(285, 218, 7, 5));
            dragon.setColor(new Color(250, 229, 161));
            dragon.fill(new RoundRectangle2D.Double(239, 245, 43, 17, 9, 9));

            // Small back spines and soft scale marks.
            dragon.setColor(new Color(233, 176, 112));
            for (int i = 0; i < 5; i++) {
                int x = 119 + i * 23;
                Path2D spine = new Path2D.Double();
                spine.moveTo(x, 143 - i * 2); spine.lineTo(x + 9, 124 - i * 2); spine.lineTo(x + 17, 147 - i * 2);
                spine.closePath(); dragon.fill(spine);
            }
            dragon.setColor(new Color(224, 244, 218));
            for (int row = 0; row < 3; row++) for (int col = 0; col < 3; col++) {
                dragon.fill(new Ellipse2D.Double(133 + col * 21, 190 + row * 20, 5, 4));
            }
            dragon.dispose();
            g.dispose();
        }

        private void drawClash(Graphics2D g, int w, int h) {
            double beat = 0.5 + 0.5 * Math.sin(animationFrame * 0.12);
            int centerX = w / 2;
            int centerY = (int) (h * 0.47);
            Graphics2D fx = (Graphics2D) g.create();
            fx.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.22f + (float) beat * 0.28f));
            int glow = (int) (100 + beat * 90);
            fx.setPaint(new RadialGradientPaint(new Point(centerX, centerY), Math.max(90, h * 0.32f),
                    new float[]{0f, 0.45f, 1f}, new Color[]{new Color(231, 202, 255, glow),
                    new Color(81, 165, 240, 95), new Color(30, 40, 70, 0)}));
            fx.fillRect(0, 0, w, h);

            // Opposing roar waves and a crackling strike meet in the middle.
            fx.setStroke(new BasicStroke(3f + (float) beat * 3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            fx.setColor(new Color(255, 151, 83, 190));
            fx.drawArc((int) (w * 0.18), centerY - 72, 130, 150, -65, 125);
            fx.setColor(new Color(103, 205, 255, 210));
            fx.drawArc((int) (w * 0.68), centerY - 72, 130, 150, 115, 125);
            Path2D bolt = new Path2D.Double();
            bolt.moveTo(centerX - 95, centerY - 20);
            bolt.lineTo(centerX - 38, centerY - 5 + Math.sin(animationFrame * 0.3) * 12);
            bolt.lineTo(centerX - 12, centerY - 51);
            bolt.lineTo(centerX + 6, centerY + 6);
            bolt.lineTo(centerX + 39, centerY - 28);
            bolt.lineTo(centerX + 94, centerY + 12);
            fx.setColor(new Color(227, 244, 255, 225));
            fx.setStroke(new BasicStroke(4f + (float) beat * 2f));
            fx.draw(bolt);
            fx.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GUI().setVisible(true));
    }
}
