package com.amparee.duplicatecontact.model;

public record Contact(
        String id,
        String firstName,
        String lastName,
        String email,
        String zipCode,
        String address
) {
}
