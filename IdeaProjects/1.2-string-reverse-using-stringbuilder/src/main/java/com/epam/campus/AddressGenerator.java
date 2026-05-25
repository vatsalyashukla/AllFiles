package com.epam.campus;

/**
 * Generates and prints a formatted address using
 * the provided address components.
 */
public class AddressGenerator {

    /** Street information of the address */
    private String street;

    /** City information of the address */
    private String city;

    /** State information of the address */
    private String state;

    /** Postal code of the address */
    private String postalCode;

    /**
     * Constructs an AddressGenerator with all required address details.
     *
     * @param street     street information
     * @param city       city name
     * @param state      state name
     * @param postalCode postal/zip code
     */
    public AddressGenerator(String street, String city, String state, String postalCode) {
        setStreet(street);
        setCity(city);
        setState(state);
        setPostalCode(postalCode);
    }

    /** @return the street */
    public String getStreet() {
        return street;
    }

    /**
     * Sets the street value.
     *
     * @param street street information
     * @throws IllegalArgumentException if null or empty
     */
    public void setStreet(String street) {
        if (street == null || street.trim().isEmpty()) {
            throw new IllegalArgumentException("Street address cannot be null or empty");
        }
        this.street = street;
    }

    /** @return the city */
    public String getCity() {
        return city;
    }

    /**
     * Sets the city value.
     *
     * @param city city name
     * @throws IllegalArgumentException if null or empty
     */
    public void setCity(String city) {
        if (city == null || city.trim().isEmpty()) {
            throw new IllegalArgumentException("City address cannot be null or empty");
        }
        this.city = city;
    }

    /** @return the state */
    public String getState() {
        return state;
    }

    /**
     * Sets the state value.
     *
     * @param state state name
     * @throws IllegalArgumentException if null or empty
     */
    public void setState(String state) {
        if (state == null || state.trim().isEmpty()) {
            throw new IllegalArgumentException("State address cannot be null or empty");
        }
        this.state = state;
    }

    /** @return the postal code */
    public String getPostalCode() {
        return postalCode;
    }

    /**
     * Sets the postal code value.
     *
     * @param postalCode postal/zip code
     * @throws IllegalArgumentException if null or empty
     */
    public void setPostalCode(String postalCode) {
        if (postalCode == null || postalCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Postal code cannot be null or empty");
        }
        this.postalCode = postalCode;
    }

    /**
     * Generates and prints the formatted address
     * using {@link StringBuffer}.
     */
    public void generateAddress() {
        StringBuffer address = new StringBuffer();
        address.append(street).append(" ")
                .append(city).append(" ")
                .append(state).append(" ")
                .append(postalCode);

        System.out.println(address.toString());
    }
}
