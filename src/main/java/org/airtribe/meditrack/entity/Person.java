package org.airtribe.meditrack.entity;

import org.airtribe.meditrack.exception.InvalidDataException;
import org.airtribe.meditrack.util.Validator;

import java.util.regex.Pattern;

/**
 * Common data for people in the system (patients and doctors).
 *
 * <p>Validation rules (shared by constructor and setters):</p>
 * <ul>
 *   <li>Name, phone and email are required and are stored trimmed.</li>
 *   <li>Age is 0 to 130 inclusive.</li>
 *   <li>Phone accepts digits plus common formatting characters
 *       (leading +, spaces, parentheses, dots, hyphens) and needs at least one
 *       digit. No country-specific pattern is enforced.</li>
 *   <li>Email has exactly one {@code @}, non-empty local and domain parts,
 *       no whitespace, and a dot inside the domain.</li>
 * </ul>
 */
public abstract class Person extends MedicalEntity {

    private static final long serialVersionUID = 1L;

    private static final int MAX_AGE = 130;
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?[0-9()\\s.\\-]+$");

    private String name;
    private int age;
    private String phone;
    private String email;

    /**
     * Creates a validated person.
     *
     * @param id    unique identifier
     * @param name  full name
     * @param age   age in years (0 to 130)
     * @param phone phone number
     * @param email email address
     * @throws InvalidDataException if any value is invalid
     */
    protected Person(String id, String name, int age, String phone, String email)
            throws InvalidDataException {
        super(id);
        this.name = Validator.requireText(name, "Name");
        this.age = validateAge(age);
        this.phone = validatePhone(phone);
        this.email = validateEmail(email);
    }

    /**
     * Returns the name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Updates the name.
     *
     * @param name new name; must not be null or blank
     * @throws InvalidDataException if the name is invalid
     */
    public void setName(String name) throws InvalidDataException {
        this.name = Validator.requireText(name, "Name");
    }

    /**
     * Returns the age.
     *
     * @return age in years
     */
    public int getAge() {
        return age;
    }

    /**
     * Updates the age.
     *
     * @param age new age (0 to 130)
     * @throws InvalidDataException if the age is out of range
     */
    public void setAge(int age) throws InvalidDataException {
        this.age = validateAge(age);
    }

    /**
     * Returns the phone number.
     *
     * @return the phone number
     */
    public String getPhone() {
        return phone;
    }

    /**
     * Updates the phone number.
     *
     * @param phone new phone number
     * @throws InvalidDataException if the phone number is invalid
     */
    public void setPhone(String phone) throws InvalidDataException {
        this.phone = validatePhone(phone);
    }

    /**
     * Returns the email address.
     *
     * @return the email address
     */
    public String getEmail() {
        return email;
    }

    /**
     * Updates the email address.
     *
     * @param email new email address
     * @throws InvalidDataException if the email is invalid
     */
    public void setEmail(String email) throws InvalidDataException {
        this.email = validateEmail(email);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName()
                + "{id='" + getId() + '\''
                + ", name='" + name + '\''
                + ", age=" + age
                + ", phone='" + phone + '\''
                + ", email='" + email + '\''
                + '}';
    }

    private static int validateAge(int age) throws InvalidDataException {
        int checked = Validator.requireNonNegative(age, "Age");
        if (checked > MAX_AGE) {
            throw new InvalidDataException("Age must not exceed " + MAX_AGE + " (was " + checked + ")");
        }
        return checked;
    }

    private static String validatePhone(String phone) throws InvalidDataException {
        String trimmed = Validator.requireText(phone, "Phone");
        boolean allowedCharacters = PHONE_PATTERN.matcher(trimmed).matches();
        boolean hasDigit = trimmed.chars().anyMatch(Character::isDigit);
        if (!allowedCharacters || !hasDigit) {
            throw new InvalidDataException("Phone contains invalid characters or no digits: " + trimmed);
        }
        return trimmed;
    }

    private static String validateEmail(String email) throws InvalidDataException {
        String trimmed = Validator.requireText(email, "Email");
        int at = trimmed.indexOf('@');
        boolean singleAt = at > 0 && at == trimmed.lastIndexOf('@') && at < trimmed.length() - 1;
        boolean valid = singleAt && trimmed.chars().noneMatch(Character::isWhitespace);
        if (valid) {
            String domain = trimmed.substring(at + 1);
            valid = domain.indexOf('.') >= 0 && !domain.startsWith(".") && !domain.endsWith(".");
        }
        if (!valid) {
            throw new InvalidDataException("Email is not a valid address: " + trimmed);
        }
        return trimmed;
    }
}