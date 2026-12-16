package com.projectscale.projectscale.util;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Set;

public final class PaginationHelper {

    private PaginationHelper() {
        // Prevent object creation.
    }

    public static Pageable createPageable(
            int page,
            int size,
            String sortBy,
            String sortDirection,
            String defaultSortField,
            Set<String> allowedSortFields,
            int maximumPageSize
    ) {
        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative"
            );
        }

        if (size < 1 || size > maximumPageSize) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and "
                            + maximumPageSize
            );
        }

        String selectedSortField = sortBy;

        if (selectedSortField == null ||
                selectedSortField.isBlank()) {
            selectedSortField = defaultSortField;
        }

        if (!allowedSortFields.contains(selectedSortField)) {
            throw new IllegalArgumentException(
                    "Sorting is not allowed using field: "
                            + selectedSortField
            );
        }

        Sort.Direction direction = parseDirection(
                sortDirection
        );

        Sort sort = Sort.by(
                direction,
                selectedSortField
        );

        return PageRequest.of(page, size, sort);
    }

    private static Sort.Direction parseDirection(
            String sortDirection
    ) {
        if (sortDirection == null ||
                sortDirection.isBlank()) {
            return Sort.Direction.ASC;
        }

        if (sortDirection.equalsIgnoreCase("asc")) {
            return Sort.Direction.ASC;
        }

        if (sortDirection.equalsIgnoreCase("desc")) {
            return Sort.Direction.DESC;
        }

        throw new IllegalArgumentException(
                "Sort direction must be 'asc' or 'desc'"
        );
    }
}