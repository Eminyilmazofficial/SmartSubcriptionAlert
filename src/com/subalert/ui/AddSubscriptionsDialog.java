package com.subalert.ui;

import com.subalert.core.exceptions.InvalidSubscriptionDataException;
import com.subalert.entities.abstracts.Subscription;
import com.subalert.entities.concretes.Category;
import com.subalert.entities.concretes.DigitalSubscription;
import com.subalert.entities.concretes.EntertainmentSubscription;
import com.subalert.entities.concretes.ServiceSubscription;
import com.subalert.utils.FormatHelper;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.List;

/**
 * Modal dialog used to collect and validate fields for creating a concrete
 * {@link Subscription} subclass ({@link DigitalSubscription}, {@link EntertainmentSubscription},
 * or {@link ServiceSubscription}).
 */
public class AddSubscriptionsDialog extends JDialog {

    private static final String TYPE_DIGITAL = "Digital";
    private static final String TYPE_ENTERTAINMENT = "Entertainment";
    private static final String TYPE_SERVICE = "Service";

    private JComboBox<String> typeCombo;
    private JTextField nameField;
    private JComboBox<Category> categoryCombo;
    private JTextField priceField;
    private JTextField startDateField;
    private JTextField billingPeriodField;
    private JTextField alertDaysField;

    private CardLayout specificCardLayout;
    private JPanel specificCardPanel;

    private JTextField digitalPlatformField;
    private JTextField digitalDiscountField;

    private JTextField entertainmentPlatformField;
    private JTextField entertainmentDiscountField;
    private JTextField userCountField;
    private JTextField extraUserFeeField;

    private JTextField providerNameField;
    private JTextField setupFeeField;

    private boolean confirmed;
    private Subscription createdSubscription;

    /**
     * Constructs a modal dialog to add a new subscription.
     *
     * @param parent     The owning main application frame.
     * @param categories Available subscription categories to choose from.
     * @throws IllegalArgumentException if {@code categories} is null or empty.
     */
    public AddSubscriptionsDialog(JFrame parent, List<Category> categories) {
        super(parent, "Yeni Abonelik Ekle", true);
        if (categories == null || categories.isEmpty()) {
            throw new IllegalArgumentException("En az bir kategori tanımlı olmalıdır.");
        }

        setLayout(new BorderLayout(10, 10));
        setResizable(false);

        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));
        contentPanel.add(createCommonFormPanel(categories), BorderLayout.NORTH);
        contentPanel.add(createSpecificFieldsPanel(), BorderLayout.CENTER);

        add(contentPanel, BorderLayout.CENTER);
        add(createButtonPanel(), BorderLayout.SOUTH);

        typeCombo.addActionListener(e -> {
            String selected = (String) typeCombo.getSelectedItem();
            if (selected != null) {
                specificCardLayout.show(specificCardPanel, selected);
            }
        });

        pack();
        setLocationRelativeTo(parent);
    }

    private JPanel createCommonFormPanel(List<Category> categories) {
        JPanel panel = new JPanel(new GridLayout(7, 2, 8, 8));

        typeCombo = new JComboBox<>(new String[]{TYPE_DIGITAL, TYPE_ENTERTAINMENT, TYPE_SERVICE});
        nameField = new JTextField(18);
        categoryCombo = new JComboBox<>(categories.toArray(new Category[0]));
        categoryCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Category) {
                    setText(((Category) value).getName());
                }
                return this;
            }
        });

        priceField = new JTextField(18);
        startDateField = new JTextField(FormatHelper.formatDate(LocalDate.now()), 18);
        billingPeriodField = new JTextField("30", 18);
        alertDaysField = new JTextField("3", 18);

        panel.add(new JLabel("Abonelik Türü:"));
        panel.add(typeCombo);

        panel.add(new JLabel("Abonelik Adı:"));
        panel.add(nameField);

        panel.add(new JLabel("Kategori:"));
        panel.add(categoryCombo);

        panel.add(new JLabel("Dönem Ücreti (₺):"));
        panel.add(priceField);

        panel.add(new JLabel("Başlangıç Tarihi (gg.aa.yyyy):"));
        panel.add(startDateField);

        panel.add(new JLabel("Ödeme Periyodu (gün):"));
        panel.add(billingPeriodField);

        panel.add(new JLabel("Uyarı Süresi (gün önce):"));
        panel.add(alertDaysField);

        return panel;
    }

    private JPanel createSpecificFieldsPanel() {
        specificCardLayout = new CardLayout();
        specificCardPanel = new JPanel(specificCardLayout);
        specificCardPanel.setBorder(BorderFactory.createTitledBorder("Türe Özel Alanlar"));

        specificCardPanel.add(createDigitalPanel(), TYPE_DIGITAL);
        specificCardPanel.add(createEntertainmentPanel(), TYPE_ENTERTAINMENT);
        specificCardPanel.add(createServicePanel(), TYPE_SERVICE);

        return specificCardPanel;
    }

    private JPanel createDigitalPanel() {
        JPanel grid = new JPanel(new GridLayout(2, 2, 8, 8));
        grid.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        digitalPlatformField = new JTextField(18);
        digitalDiscountField = new JTextField("0", 18);

        grid.add(new JLabel("Platform:"));
        grid.add(digitalPlatformField);

        grid.add(new JLabel("İndirim Oranı (%):"));
        grid.add(digitalDiscountField);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(grid, BorderLayout.NORTH);
        return wrapper;
    }

    private JPanel createEntertainmentPanel() {
        JPanel grid = new JPanel(new GridLayout(4, 2, 8, 8));
        grid.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        entertainmentPlatformField = new JTextField(18);
        entertainmentDiscountField = new JTextField("0", 18);
        userCountField = new JTextField("1", 18);
        extraUserFeeField = new JTextField("0", 18);

        grid.add(new JLabel("Platform:"));
        grid.add(entertainmentPlatformField);

        grid.add(new JLabel("İndirim Oranı (%):"));
        grid.add(entertainmentDiscountField);

        grid.add(new JLabel("Kullanıcı Sayısı:"));
        grid.add(userCountField);

        grid.add(new JLabel("Ek Kullanıcı Ücreti (₺/ay):"));
        grid.add(extraUserFeeField);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(grid, BorderLayout.NORTH);
        return wrapper;
    }

    private JPanel createServicePanel() {
        JPanel grid = new JPanel(new GridLayout(2, 2, 8, 8));
        grid.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        providerNameField = new JTextField(18);
        setupFeeField = new JTextField("0", 18);

        grid.add(new JLabel("Sağlayıcı Adı:"));
        grid.add(providerNameField);

        grid.add(new JLabel("Kurulum Ücreti (₺):"));
        grid.add(setupFeeField);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(grid, BorderLayout.NORTH);
        return wrapper;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton saveButton = new JButton("Kaydet");
        JButton cancelButton = new JButton("İptal");

        saveButton.addActionListener(e -> handleSave());
        cancelButton.addActionListener(e -> dispose());

        panel.add(saveButton);
        panel.add(cancelButton);
        return panel;
    }

    private void handleSave() {
        try {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                throw new IllegalArgumentException("Abonelik adı boş olamaz.");
            }

            Category category = (Category) categoryCombo.getSelectedItem();
            if (category == null) {
                throw new IllegalArgumentException("Lütfen bir kategori seçin.");
            }

            double price = UiHelper.parseNonNegativeDouble(priceField.getText(), "Dönem ücreti");
            LocalDate startDate = FormatHelper.parseDate(startDateField.getText().trim());
            short billingPeriodDays = UiHelper.parsePositiveShort(billingPeriodField.getText(), "Ödeme periyodu");
            byte alertDaysBefore = UiHelper.parseNonNegativeByte(alertDaysField.getText(), "Uyarı süresi");

            String selectedType = (String) typeCombo.getSelectedItem();
            Subscription subscription;

            if (TYPE_DIGITAL.equals(selectedType)) {
                String platform = digitalPlatformField.getText().trim();
                float discountRate = UiHelper.parseDiscountRate(digitalDiscountField.getText());
                subscription = new DigitalSubscription(
                        name, category, price, startDate, billingPeriodDays, platform, discountRate
                );
            } else if (TYPE_ENTERTAINMENT.equals(selectedType)) {
                String platform = entertainmentPlatformField.getText().trim();
                float discountRate = UiHelper.parseDiscountRate(entertainmentDiscountField.getText());
                int userCount = UiHelper.parsePositiveInt(userCountField.getText(), "Kullanıcı sayısı");
                double extraUserFee = UiHelper.parseNonNegativeDouble(extraUserFeeField.getText(), "Ek kullanıcı ücreti");
                subscription = new EntertainmentSubscription(
                        name, category, price, startDate, billingPeriodDays,
                        platform, discountRate, userCount, extraUserFee
                );
            } else if (TYPE_SERVICE.equals(selectedType)) {
                String providerName = providerNameField.getText().trim();
                double setupFee = UiHelper.parseNonNegativeDouble(setupFeeField.getText(), "Kurulum ücreti");
                subscription = new ServiceSubscription(
                        name, category, price, startDate, billingPeriodDays, providerName, setupFee
                );
            } else {
                throw new IllegalArgumentException("Geçersiz abonelik türü.");
            }

            subscription.setAlertDaysBefore(alertDaysBefore);
            this.createdSubscription = subscription;
            this.confirmed = true;
            dispose();
        } catch (InvalidSubscriptionDataException | IllegalArgumentException ex) {
            UiHelper.showError(this, ex.getMessage());
        }
    }

    /**
     * Indicates whether the user confirmed the dialog with valid data.
     *
     * @return {@code true} if saved successfully; {@code false} if canceled.
     */
    public boolean isConfirmed() {
        return confirmed;
    }

    /**
     * Returns the subscription instance created upon confirmation.
     *
     * @return The created {@link Subscription}, or {@code null} if the dialog was canceled.
     */
    public Subscription getCreatedSubscription() {
        return createdSubscription;
    }
}

