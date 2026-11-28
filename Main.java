package FrontEnd;

import BackEnd.Department;
import BackEnd.DepartmentManager;
import BackEnd.Employee;
import BackEnd.EmployeeManager;
import BackEnd.FileHandler;
import java.io.IOException;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) { }

        SwingUtilities.invokeLater(() -> {
            try {
                FileHandler fh = new FileHandler();

                DepartmentManager deptManager = new DepartmentManager(new ArrayList<Department>(), fh);
                try {
                    deptManager.load();
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(null,
                            "Could not load departments:\n" + ex.getMessage(),
                            "File Error", JOptionPane.WARNING_MESSAGE);
                }

                if (deptManager.getAllDepartments().isEmpty()) {
                    String[] names = {"IT", "Human Resources", "Finance", "Marketing", "Sales"};
                    for (int i = 0; i < names.length; i++) {
                        deptManager.addDepartment(i + 1, names[i]);
                    }
                }

                ArrayList<Employee> loaded = new ArrayList<>();
                try {
                    loaded = new ArrayList<>(fh.loadEmployees(deptManager.getAllDepartments()));
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(null,
                            "Could not load employees:\n" + ex.getMessage(),
                            "File Error", JOptionPane.WARNING_MESSAGE);
                }
                EmployeeManager empManager = new EmployeeManager(loaded, fh, deptManager);

                deptManager.setEmployeeManager(empManager);

                new MainFrame(empManager, deptManager).setVisible(true);

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(null,
                        "Failed to start the application:\n" + ex.getMessage(),
                        "Startup Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}