package FrontEnd;

import BackEnd.DepartmentManager;
import BackEnd.EmployeeManager;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.function.Supplier;
import javax.swing.*;

public class MainFrame extends JFrame {

    public static final String LOGIN     = "Login";
    public static final String DASHBOARD = "Dashboard";
    public static final String ADD       = "Add Employee";
    public static final String VIEW      = "View All Employees";
    public static final String SEARCH    = "Search / Update Employee";
    public static final String DEPT      = "Manage Departments";

    private final EmployeeManager empManager;
    private final DepartmentManager deptManager;

    private final CardLayout cl = new CardLayout();
    private final JPanel cardPanel = new JPanel(cl);

    private final JTextField txtUser = new JTextField(15);
    private final JPasswordField txtPass = new JPasswordField(15);

    public MainFrame(EmployeeManager empManager, DepartmentManager deptManager) {
        this.empManager = empManager;
        this.deptManager = deptManager;

        setTitle("Employee Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);

        cardPanel.add(buildLoginPage(), LOGIN);        
        cardPanel.add(buildDashboardPage(), DASHBOARD);

        
      
     addPage(ADD, false, () -> new AddEmployeePanel(empManager, deptManager, () -> cl.show(cardPanel, DASHBOARD)));
        addPage(VIEW, false, () -> new viewEmployeesPanel(cl, cardPanel, empManager));
        addPage(SEARCH, true, () -> new SearchUpdatePanel(empManager, deptManager));
        addPage(DEPT, true, () -> new DepartmentPanel(deptManager));

        add(cardPanel);
        cl.show(cardPanel, LOGIN);
    }

   
    private JPanel buildLoginPage() {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);

        JLabel title = new JLabel("Employee Management System");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2; p.add(title, c);

        c.gridwidth = 1;
        c.gridy = 1; c.gridx = 0; p.add(new JLabel("Username:"), c);
        c.gridx = 1; p.add(txtUser, c);
        c.gridy = 2; c.gridx = 0; p.add(new JLabel("Password:"), c);
        c.gridx = 1; p.add(txtPass, c);

        JButton btnLogin = new JButton("Login");
        JButton btnExit = new JButton("Exit");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttons.add(btnLogin);
        buttons.add(btnExit);
        c.gridy = 3; c.gridx = 0; c.gridwidth = 2; p.add(buttons, c);

        btnLogin.addActionListener(e -> doLogin());
        btnExit.addActionListener(e -> System.exit(0));
        getRootPane().setDefaultButton(btnLogin);       

        p.addComponentListener(new ComponentAdapter() {
            @Override public void componentShown(ComponentEvent e) {
                txtUser.setText("");
                txtPass.setText("");
                txtUser.requestFocusInWindow();
            }
        });
        return p;
    }

    private void doLogin() {
        String user = txtUser.getText().trim();
        String pass = new String(txtPass.getPassword());
        if (user.equals("admin") && pass.equals("admin123")) {
            cl.show(cardPanel, DASHBOARD);
        } else {
            JOptionPane.showMessageDialog(this, "Incorrect username or password.",
                    "Login Failed", JOptionPane.ERROR_MESSAGE);
            txtPass.setText("");
        }
    }

   
    private JPanel buildDashboardPage() {
        JPanel page = new JPanel(new BorderLayout());
        JLabel welcome = new JLabel("Welcome, Mo3ed/a!", SwingConstants.CENTER);
        welcome.setFont(welcome.getFont().deriveFont(Font.BOLD, 28f));
        welcome.setBorder(BorderFactory.createEmptyBorder(30, 0, 0, 0));
        page.add(welcome, BorderLayout.NORTH);

        JPanel holder = new JPanel(new GridBagLayout());   
        holder.add(new DashboardPanel(cl, cardPanel, this));
        page.add(holder, BorderLayout.CENTER);
        return page;
    }

   
    private void addPage(String name, boolean backBar, Supplier<JComponent> factory) {
        JPanel page = new JPanel(new BorderLayout());

        Runnable rebuild = () -> {
            page.removeAll();
            if (backBar) page.add(buildBackBar(), BorderLayout.NORTH);
            try {
                JScrollPane sp = new JScrollPane(factory.get());
                sp.setBorder(null);
                sp.getVerticalScrollBar().setUnitIncrement(16);
                page.add(sp, BorderLayout.CENTER);
            } catch (RuntimeException ex) {
                ex.printStackTrace();
                page.add(new JLabel("Could not open this page: " + ex.getMessage(),
                        SwingConstants.CENTER), BorderLayout.CENTER);
            }
            page.revalidate();
            page.repaint();
        };

        page.addComponentListener(new ComponentAdapter() {
            @Override public void componentShown(ComponentEvent e) { rebuild.run(); }
        });

        rebuild.run();
        cardPanel.add(page, name);
    }

    private JPanel buildBackBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        JButton back = new JButton("<- Back to Dashboard");
        back.addActionListener(e -> cl.show(cardPanel, DASHBOARD));
        bar.add(back);
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.GRAY));
        return bar;
    }
}