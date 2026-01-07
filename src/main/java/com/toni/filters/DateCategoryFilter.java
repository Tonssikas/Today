package com.toni.filters;

import java.time.MonthDay;

import com.toni.datamodel.Event;
import com.toni.datamodel.Category;

/**
 * Filters events by both their month-day and category.
 */
public class DateCategoryFilter extends DateFilter {
    private final Category category;

    /**
     * Constructs a new filter with the given month-day and category.
     *
     * @param monthDay the month-day
     * @param category the category
     */
    public DateCategoryFilter(MonthDay monthDay, Category category) {
        super(monthDay);
        this.category = category;
    }

    /**
     * Predicate for accepting or rejecting the specified event.
     *
     * @param event the event to accept or reject
     * @return <code>true</code> if the event is accepted,
     * <code>false</code> if not
     */
    @Override
    public boolean accepts(Event event) {
        boolean monthDayMatches = this.getMonthDay().equals(event.getMonthDay());

        boolean categoryMatches;

        // If primary matches and secondary is empty, ignore secondary
        // If secondary is not empty do the comparison
        if (this.category.secondary().isEmpty()){
             categoryMatches = event.getCategory().primary().equals(this.category.primary());
        } else {
            categoryMatches = this.category.equals(event.getCategory());
        }


        return monthDayMatches && categoryMatches;
    }

    /**
     * Gets a string representation of this filter.
     *
     * @return descriptive string
     */
    @Override
    public String toString() {
        return String.format("monthDay = %s  category = '%s'", this.getMonthDay(), this.getCategory());
    }

    /**
     * Gets the category used by this filter.
     *
     * @return a category
     */
    public Category getCategory() {
        return this.category;
    }

}
