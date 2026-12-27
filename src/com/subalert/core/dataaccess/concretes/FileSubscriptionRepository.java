package com.subalert.core.dataaccess.concretes;

import com.subalert.core.dataaccess.abstracts.AbstractFileRepository;
import com.subalert.core.exceptions.EntityNotFoundException;
import com.subalert.core.exceptions.SubscriptionNotFoundException;
import com.subalert.core.interfaces.Repository;
import com.subalert.entities.abstracts.Subscription;
import com.subalert.entities.concretes.Category;
import com.subalert.entities.concretes.DigitalSubscription;
import com.subalert.entities.concretes.EntertainmentSubscription;
import com.subalert.entities.concretes.ServiceSubscription;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * File-based repository for Subscription entities.
 * Format: type|id|name|categoryId|price|startDate|nextPaymentDate|alertDaysBefore|billingPeriodDays|currencySymbol|isActive|...
 */
public class FileSubscriptionRepository extends AbstractFileRepository<Subscription> {

    private static final String TYPE_DIGITAL = "DIGITAL";
    private static final String TYPE_ENTERTAINMENT = "ENTERTAINMENT";
    private static final String TYPE_SERVICE = "SERVICE";

    private final Repository<Category> categoryRepository;

    /**
     * Constructs a FileSubscriptionRepository.
     *
     * @param filePath           path of the subscription storage file
     * @param categoryRepository repository used to find categories by id
     * @throws IllegalArgumentException if categoryRepository is null
     */
    public FileSubscriptionRepository(String filePath, Repository<Category> categoryRepository) {
        super(filePath);
        if (categoryRepository == null) {
            throw new IllegalArgumentException("Category repository must not be null.");
        }
        this.categoryRepository = categoryRepository;
    }

    /**
     * Saves a new subscription to the file.
     *
     * @param entity the subscription to save
     * @return the saved subscription
     * @throws IllegalArgumentException if entity is null or a subscription with the same id already exists
     */
    @Override
    public Subscription save(Subscription entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Subscription must not be null.");
        }

        List<Subscription> subscriptions = findAll();
        for (Subscription existing : subscriptions) {
            if (existing.getId() == entity.getId()) {
                throw new IllegalArgumentException("Subscription already exists with id: " + entity.getId());
            }
        }

        subscriptions.add(entity);
        writeAll(subscriptions);
        return entity;
    }

    /**
     * Finds a subscription by id.
     *
     * @param id the subscription id
     * @return the matching subscription or null if not found
     */
    @Override
    public Subscription findById(int id) {
        for (Subscription subscription : findAll()) {
            if (subscription.getId() == id) {
                return subscription;
            }
        }
        return null;
    }

    /**
     * Deletes a subscription by id if it exists.
     *
     * @param id the subscription id to delete
     * @return true if deleted, false otherwise
     */
    @Override
    public boolean deleteById(int id) {
        List<Subscription> subscriptions = findAll();
        boolean removed = subscriptions.removeIf(s -> s.getId() == id);
        if (!removed) {
            return false;
        }
        writeAll(subscriptions);
        return true;
    }

    /**
     * Returns all subscriptions stored in the file.
     *
     * @return list of subscriptions
     */
    @Override
    public List<Subscription> findAll() {
        List<String> lines = readLines();
        List<Subscription> subscriptions = new ArrayList<>();
        for (String line : lines) {
            subscriptions.add(fromLine(line));
        }
        return subscriptions;
    }

    /**
     * Updates an existing subscription matched by id.
     *
     * @param entity the updated subscription
     * @return the updated subscription
     * @throws IllegalArgumentException      if entity is null
     * @throws SubscriptionNotFoundException if no subscription exists with the given id
     */
    @Override
    public Subscription update(Subscription entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Subscription must not be null.");
        }

        List<Subscription> subscriptions = findAll();
        for (int i = 0; i < subscriptions.size(); i++) {
            if (subscriptions.get(i).getId() == entity.getId()) {
                subscriptions.set(i, entity);
                writeAll(subscriptions);
                return entity;
            }
        }

        throw new SubscriptionNotFoundException("Subscription not found with id: " + entity.getId());
    }

    private void writeAll(List<Subscription> subscriptions) {
        List<String> lines = new ArrayList<>();
        for (Subscription subscription : subscriptions) {
            lines.add(toLine(subscription));
        }
        writeLines(lines);
    }

    /**
     * Converts a subscription object into a single file line.
     *
     * @param subscription the subscription to convert
     * @return serialized line string
     * @throws IllegalArgumentException if subscription is null or unsupported
     */
    private String toLine(Subscription subscription) {
        if (subscription == null) {
            throw new IllegalArgumentException("Subscription must not be null.");
        }

        String id = String.valueOf(subscription.getId());
        String name = subscription.getName();
        String categoryId = String.valueOf(subscription.getCategory().getId());
        String price = String.valueOf(subscription.getPrice());
        String startDate = subscription.getStartDate().toString();
        String nextPaymentDate = subscription.getNextPaymentDate().toString();
        String alertDaysBefore = String.valueOf(subscription.getAlertDaysBefore());
        String billingPeriodDays = String.valueOf(subscription.getBillingPeriodDays());
        String currencySymbol = String.valueOf(subscription.getCurrencySymbol());
        String isActive = String.valueOf(subscription.isActive());

        // Check Entertainment before Digital because Entertainment extends Digital.
        if (subscription instanceof EntertainmentSubscription) {
            EntertainmentSubscription entertainment = (EntertainmentSubscription) subscription;
            return joinFields(
                    TYPE_ENTERTAINMENT, id, name, categoryId, price, startDate,
                    nextPaymentDate, alertDaysBefore, billingPeriodDays, currencySymbol, isActive,
                    entertainment.getPlatform(),
                    String.valueOf(entertainment.getDiscountRate()),
                    String.valueOf(entertainment.getUserCount()),
                    String.valueOf(entertainment.getExtraUserFee())
            );
        } else if (subscription instanceof DigitalSubscription) {
            DigitalSubscription digital = (DigitalSubscription) subscription;
            return joinFields(
                    TYPE_DIGITAL, id, name, categoryId, price, startDate,
                    nextPaymentDate, alertDaysBefore, billingPeriodDays, currencySymbol, isActive,
                    digital.getPlatform(),
                    String.valueOf(digital.getDiscountRate())
            );
        } else if (subscription instanceof ServiceSubscription) {
            ServiceSubscription service = (ServiceSubscription) subscription;
            return joinFields(
                    TYPE_SERVICE, id, name, categoryId, price, startDate,
                    nextPaymentDate, alertDaysBefore, billingPeriodDays, currencySymbol, isActive,
                    service.getProviderName(),
                    String.valueOf(service.getSetupFee())
            );
        }

        throw new IllegalArgumentException("Unsupported subscription type: " + subscription.getClass().getSimpleName());
    }

    /**
     * Rebuilds a subscription object from a single file line.
     *
     * @param line serialized line read from the file
     * @return reconstructed subscription
     * @throws IllegalArgumentException if the line format, field count, or type is invalid
     * @throws EntityNotFoundException  if the referenced category id is not found
     */
    private Subscription fromLine(String line) {
        List<String> fields = splitLine(line);
        if (fields.size() < 11) {
            throw new IllegalArgumentException("Invalid subscription line: " + line);
        }

        String type = fields.get(0);
        String name = fields.get(2);

        String currencyText = fields.get(9);
        if (currencyText.length() != 1) {
            throw new IllegalArgumentException("Invalid currency symbol in line: " + line);
        }
        char currencySymbol = currencyText.charAt(0);

        // Strict check so invalid text does not silently become false.
        String activeText = fields.get(10);
        boolean isActive;
        if ("true".equalsIgnoreCase(activeText)) {
            isActive = true;
        } else if ("false".equalsIgnoreCase(activeText)) {
            isActive = false;
        } else {
            throw new IllegalArgumentException("Invalid active value in line: " + line);
        }

        try {
            int id = Integer.parseInt(fields.get(1));
            int categoryId = Integer.parseInt(fields.get(3));
            double price = Double.parseDouble(fields.get(4));
            LocalDate startDate = LocalDate.parse(fields.get(5));
            LocalDate nextPaymentDate = LocalDate.parse(fields.get(6));
            byte alertDaysBefore = Byte.parseByte(fields.get(7));
            short billingPeriodDays = Short.parseShort(fields.get(8));

            Category category = categoryRepository.findById(categoryId);
            if (category == null) {
                throw new EntityNotFoundException("Category not found with id: " + categoryId);
            }

            Subscription subscription;
            switch (type) {
                case TYPE_DIGITAL:
                    if (fields.size() != 13) {
                        throw new IllegalArgumentException("Invalid field count for DIGITAL: " + fields.size());
                    }
                    String digitalPlatform = fields.get(11);
                    float digitalDiscount = Float.parseFloat(fields.get(12));
                    subscription = new DigitalSubscription(
                            id, name, category, price, startDate, billingPeriodDays,
                            digitalPlatform, digitalDiscount
                    );
                    break;
                case TYPE_ENTERTAINMENT:
                    if (fields.size() != 15) {
                        throw new IllegalArgumentException("Invalid field count for ENTERTAINMENT: " + fields.size());
                    }
                    String entertainmentPlatform = fields.get(11);
                    float entertainmentDiscount = Float.parseFloat(fields.get(12));
                    int userCount = Integer.parseInt(fields.get(13));
                    double extraUserFee = Double.parseDouble(fields.get(14));
                    subscription = new EntertainmentSubscription(
                            id, name, category, price, startDate, billingPeriodDays,
                            entertainmentPlatform, entertainmentDiscount, userCount, extraUserFee
                    );
                    break;
                case TYPE_SERVICE:
                    if (fields.size() != 13) {
                        throw new IllegalArgumentException("Invalid field count for SERVICE: " + fields.size());
                    }
                    String providerName = fields.get(11);
                    double setupFee = Double.parseDouble(fields.get(12));
                    subscription = new ServiceSubscription(
                            id, name, category, price, startDate, billingPeriodDays,
                            providerName, setupFee
                    );
                    break;
                default:
                    throw new IllegalArgumentException("Unknown subscription type: " + type);
            }

            // Restore saved state after constructor defaults.
            subscription.setNextPaymentDate(nextPaymentDate);
            subscription.setAlertDaysBefore(alertDaysBefore);
            subscription.setCurrencySymbol(currencySymbol);
            subscription.setActive(isActive);
            return subscription;
        } catch (NumberFormatException | DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid field format in line: " + line, e);
        }
    }
}