package com.subalert.ui;

import com.subalert.business.AlertCheckTask;
import com.subalert.business.SubscriptionManager;
import com.subalert.core.exceptions.BudgetLimitExceededException;
import com.subalert.core.exceptions.InvalidSubscriptionDataException;
import com.subalert.core.exceptions.SubscriptionNotFoundException;
import com.subalert.entities.abstracts.Subscription;
import com.subalert.entities.concretes.Category;
import com.subalert.entities.concretes.DigitalSubscription;
import com.subalert.entities.concretes.EntertainmentSubscription;
import com.subalert.entities.concretes.ServiceSubscription;
import com.subalert.utils.FormatHelper;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

/**
 * Main application window displaying subscriptions, category filtering,
 * spending totals, notification channel switches, and action controls.
 * Coordinates user actions with {@link SubscriptionManager} and runs
 * periodic due-date checks via {@link AlertCheckTask} on a background thread.
 */
public class MainFrame extends JFrame {

    // Interval between automatic background alert checks (30 seconds).
    private static final long ALERT_CHECK_INTERVAL_MS = 30_000L;

    // Core business manager and background monitoring thread components.
    private final SubscriptionManager manager;
    private final AlertCheckTask alertCheckTask;
    private final Thread alertThread;

    // Top bar filtering and spending summary components.
    private JComboBox<String> categoryFilterCombo;
    private JLabel monthlyTotalLabel;
    private JLabel yearlyTotalLabel;

    // Center subscription table and backing model.
    private DefaultTableModel tableModel;
    private JTable subscriptionTable;

    // Bottom bar notification toggles and action buttons.
    private JCheckBox popupCheckBox;
    private JCheckBox fileLogCheckBox;
    private JButton addButton;
    private JButton deleteButton;
    private JButton checkAlertsButton;

    /**
     * Constructs and initializes the main Smart Subscription Alert window,
     * wires event listeners, loads initial table data, and starts alert monitoring.
     */
    public MainFrame() {
        super("Smart Subscription Alert");

        this.manager = SubscriptionManager.getInstance();
        this.alertCheckTask = new AlertCheckTask(manager, ALERT_CHECK_INTERVAL_MS);
        this.alertThread = new Thread(alertCheckTask, "AlertCheckThread");
        // Mark as daemon so the background thread does not block JVM shutdown.
        this.alertThread.setDaemon(true);

        setSize(950, 560);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        add(createTopPanel(), BorderLayout.NORTH);
        add(createCenterPanel(), BorderLayout.CENTER);
        add(createBottomPanel(), BorderLayout.SOUTH);

        setupListeners();
        refreshTable();
        startAlertMonitoring();
    }

    /**
     * Starts the background alert-checking thread and registers a window-closing
     * listener to stop and interrupt it cleanly when the application exits.
     */
    private void startAlertMonitoring() {
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                alertCheckTask.stop();
                alertThread.interrupt();
            }
        });
        alertThread.start();
    }

    /**
     * Builds the top panel containing the category filter drop-down on the left
     * and the monthly/yearly spending total labels on the right.
     *
     * @return The configured top {@link JPanel}.
     */
    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filterPanel.add(new JLabel("Kategori Filtresi:"));

        categoryFilterCombo = new JComboBox<>();
        categoryFilterCombo.addItem(SubscriptionManager.FILTER_ALL);
        for (Category category : manager.getCategories()) {
            categoryFilterCombo.addItem(category.getName());
        }
        filterPanel.add(categoryFilterCombo);

        JPanel summaryPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        Font boldFont = new Font("SansSerif", Font.BOLD, 13);

        monthlyTotalLabel = new JLabel("Aylık Toplam: " + FormatHelper.formatCurrency(0.0));
        monthlyTotalLabel.setFont(boldFont);
        yearlyTotalLabel = new JLabel("Yıllık Toplam: " + FormatHelper.formatCurrency(0.0));
        yearlyTotalLabel.setFont(boldFont);

        summaryPanel.add(monthlyTotalLabel);
        summaryPanel.add(yearlyTotalLabel);

        topPanel.add(filterPanel, BorderLayout.WEST);
        topPanel.add(summaryPanel, BorderLayout.EAST);
        return topPanel;
    }

    /**
     * Builds the scrollable center table displaying subscription records.
     * Cells are read-only, single-row selection is enforced, and column reordering is disabled.
     *
     * @return A {@link JScrollPane} wrapping the subscription {@link JTable}.
     */
    private JScrollPane createCenterPanel() {
        String[] columns = {
                "ID", "Ad", "Tür", "Kategori", "Aylık Maliyet", "İndirim", "Sonraki Ödeme", "Durum"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                // Prevent direct inline editing; modifications are handled via dialogs/actions.
                return false;
            }
        };

        subscriptionTable = new JTable(tableModel);
        subscriptionTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        subscriptionTable.getTableHeader().setReorderingAllowed(false);

        return new JScrollPane(subscriptionTable);
    }

    /**
     * Builds the bottom panel containing notification channel checkboxes on the left
     * and primary action buttons (add, delete, check alerts) on the right.
     *
     * @return The configured bottom {@link JPanel}.
     */
    private JPanel createBottomPanel() {
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));

        JPanel channelPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        popupCheckBox = new JCheckBox("Pop-up Bildirimi", manager.isPopupEnabled());
        fileLogCheckBox = new JCheckBox("Dosyaya Logla", manager.isFileLogEnabled());
        channelPanel.add(popupCheckBox);
        channelPanel.add(fileLogCheckBox);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        addButton = new JButton("Abonelik Ekle");
        deleteButton = new JButton("Seçiliyi Sil");
        checkAlertsButton = new JButton("Uyarıları Kontrol Et");

        buttonPanel.add(addButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(checkAlertsButton);

        bottomPanel.add(channelPanel, BorderLayout.WEST);
        bottomPanel.add(buttonPanel, BorderLayout.EAST);
        return bottomPanel;
    }

    /**
     * Attaches action listeners for category filtering, notification channel toggles,
     * adding/deleting subscriptions (with custom exception handling), and manual alert checks.
     */
    private void setupListeners() {
        categoryFilterCombo.addActionListener(e -> refreshTable());

        popupCheckBox.addActionListener(e -> manager.setPopupEnabled(popupCheckBox.isSelected()));
        fileLogCheckBox.addActionListener(e -> manager.setFileLogEnabled(fileLogCheckBox.isSelected()));

        addButton.addActionListener(e -> {
            AddSubscriptionsDialog dialog = new AddSubscriptionsDialog(this, manager.getCategories());
            dialog.setVisible(true);

            if (dialog.isConfirmed() && dialog.getCreatedSubscription() != null) {
                try {
                    manager.addSubscription(dialog.getCreatedSubscription());
                    refreshTable();
                } catch (BudgetLimitExceededException ex) {
                    String msg = String.format(
                            "%s%nKategori Limiti: %s%nYeni Toplam: %s%nAşılan Tutar: %s",
                            ex.getMessage(),
                            FormatHelper.formatCurrency(ex.getBudgetLimit()),
                            FormatHelper.formatCurrency(ex.getAttemptedTotal()),
                            FormatHelper.formatCurrency(ex.getExceededAmount())
                    );
                    UiHelper.showError(this, msg);
                } catch (InvalidSubscriptionDataException ex) {
                    UiHelper.showError(this, ex.getMessage());
                }
            }
        });

        deleteButton.addActionListener(e -> {
            int selectedRow = subscriptionTable.getSelectedRow();
            if (selectedRow == -1) {
                UiHelper.showError(this, "Lütfen silmek için tablodan bir satır seçin.");
                return;
            }

            if (UiHelper.confirmAction(this, "Seçili aboneliği silmek istediğinize emin misiniz?")) {
                // Retrieve the subscription ID from column 0 rather than relying on row index.
                int selectedId = (Integer) tableModel.getValueAt(selectedRow, 0);
                try {
                    manager.removeSubscription(selectedId);
                    refreshTable();
                } catch (SubscriptionNotFoundException ex) {
                    UiHelper.showError(this, ex.getMessage());
                    refreshTable();
                }
            }
        });

        checkAlertsButton.addActionListener(e -> handleCheckAlerts());
    }

    /**
     * Synchronizes notification channel states with the UI checkboxes and triggers
     * an immediate manual alert check, bypassing daily duplicate suppression.
     */
    private void handleCheckAlerts() {
        manager.setPopupEnabled(popupCheckBox.isSelected());
        manager.setFileLogEnabled(fileLogCheckBox.isSelected());

        if (!manager.hasEnabledNotificationChannel()) {
            UiHelper.showInfo(this, "Lütfen en az bir bildirim kanalı seçin.");
            return;
        }

        // Pass false so manual checks still notify subscriptions already alerted today.
        List<String> sentAlerts = manager.checkAndNotifyDueSubscriptions(false);
        if (sentAlerts.isEmpty()) {
            UiHelper.showInfo(this, "Ödeme tarihi yaklaşan veya gecikmiş aktif abonelik bulunamadı.");
        }
    }

    /**
     * Reloads table rows according to the active category filter and recalculates
     * the displayed monthly and yearly spending totals.
     */
    private void refreshTable() {
        tableModel.setRowCount(0);

        String selectedCategory = (String) categoryFilterCombo.getSelectedItem();
        List<Subscription> visibleSubscriptions = manager.getSubscriptionsByCategory(selectedCategory);

        for (Subscription sub : visibleSubscriptions) {
            // Derive monthly cost from annual cost for consistency across all subscription subclasses.
            double monthlyCost = sub.calculateAnnualCost() / 12.0;

            tableModel.addRow(new Object[]{
                    sub.getId(),
                    FormatHelper.truncateText(sub.getName(), 24),
                    getSubscriptionTypeLabel(sub),
                    sub.getCategory().getName(),
                    FormatHelper.formatCurrency(monthlyCost),
                    getDiscountDisplay(sub),
                    FormatHelper.formatDate(sub.getNextPaymentDate()),
                    sub.isActive() ? "Aktif" : "Pasif"
            });
        }

        double totalYearly = manager.calculateTotalYearlyCost(selectedCategory);
        monthlyTotalLabel.setText("Aylık Toplam: " + FormatHelper.formatCurrency(totalYearly / 12.0));
        yearlyTotalLabel.setText("Yıllık Toplam: " + FormatHelper.formatCurrency(totalYearly));
    }

    /**
     * Returns a localized type label corresponding to the concrete subscription subclass.
     *
     * @param sub The subscription instance to inspect.
     * @return Display label for the subscription type.
     */
    private String getSubscriptionTypeLabel(Subscription sub) {
        // Check EntertainmentSubscription first because it extends DigitalSubscription.
        if (sub instanceof EntertainmentSubscription) {
            return "Eğlence";
        }
        if (sub instanceof DigitalSubscription) {
            return "Dijital";
        }
        if (sub instanceof ServiceSubscription) {
            return "Hizmet";
        }
        return "Abonelik";
    }

    /**
     * Formats the discount percentage for digital-based subscriptions (including entertainment).
     *
     * @param sub The subscription instance to inspect.
     * @return Formatted discount percentage string, or {@code "-"} if discounts do not apply.
     */
    private String getDiscountDisplay(Subscription sub) {
        if (sub instanceof DigitalSubscription) {
            return FormatHelper.formatPercentage(((DigitalSubscription) sub).getDiscountRate());
        }
        return "-";
    }
}






