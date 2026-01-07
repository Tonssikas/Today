package com.toni.datamodel;

import java.util.Objects;


/**
 * The category of an event, with primary and secondary categories.
 * Implemented as a Java record (since Java 16). Both categories
 * must be non-null and non-blank.
 */
public record Category(String primary, String secondary) implements Comparable<Category> {
    @Override
    public int compareTo(Category otherCategory) {
        // First compare by primary category

        int primaryComparison = this.primary().compareTo(otherCategory.primary());
        if (primaryComparison != 0) {
            return primaryComparison;
        }

        // If primary category is the same, compare by secondary
        if (otherCategory.secondary.isEmpty()){
            return primaryComparison;
        }

        return this.secondary().compareTo(otherCategory.secondary());
    }

    /**
     * Parse a category string in the format "primary"
     * or "primary/secondary" and make a category of them.
     * Folds the category parts to lower case.
     * Throws java.lang.IllegalArgumentException if the
     * string is of the wrong format.
     *
     * @param categoryString the string to parse
     * @return new category
     */
    public static Category parse(String categoryString) {
        Objects.requireNonNull(categoryString);

        String message = "category should be primary/secondary";
        if (categoryString.isBlank()) {
            throw new IllegalArgumentException(message);

        }

        String[] categoryParts = categoryString.split("/");
        return switch (categoryParts.length) {
            case 1 -> new Category(categoryParts[0], "");
            case 2 -> new Category(categoryParts[0], categoryParts[1]);
            default -> throw new IllegalArgumentException(message);
        };
    }

    public String getCategoryString() {

        if (this.secondary.isEmpty()) {
            return this.primary();
        }
        return this.primary() + "/" + this.secondary();
    }
}
