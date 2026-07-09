package br.com.imperiosites.crm.core.domain.valueobject;

public record Address(
        String street,
        String number,
        String complement,
        String neighborhood,
        String city,
        String state,
        String zipCode,
        String country,
        Double latitude,
        Double longitude
) {
    public Address {
        if (street == null || street.isBlank()) throw new IllegalArgumentException("street cannot be blank");
        if (city == null || city.isBlank()) throw new IllegalArgumentException("city cannot be blank");
        if (state == null || state.isBlank()) throw new IllegalArgumentException("state cannot be blank");
        if (country == null || country.isBlank()) country = "Brasil";
    }

    public String fullAddress() {
        var sb = new StringBuilder();
        sb.append(street).append(", ").append(number);
        if (complement != null && !complement.isBlank()) sb.append(" - ").append(complement);
        sb.append(", ").append(neighborhood).append(" - ").append(city).append("/").append(state);
        sb.append(" - ").append(zipCode);
        return sb.toString();
    }
}
