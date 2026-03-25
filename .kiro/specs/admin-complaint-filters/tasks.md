# Implementation Plan: Admin Complaint Filters

## Overview

This implementation plan breaks down the admin complaint filters feature into discrete, testable tasks. The feature adds a Material Design 3 chip-based filter system to AdminDashboardActivity, enabling administrators to filter complaints by status (All, Pending, In Progress, Resolved, Rejected).

The implementation follows an incremental approach: first adding the UI components, then implementing filter state management, integrating Firestore queries, and finally wiring everything together with proper error handling and testing.

## Tasks

- [x] 1. Add filter chip UI to layout
  - Add HorizontalScrollView with ChipGroup to `activity_admin_dashboard.xml`
  - Position between toolbar and SwipeRefreshLayout
  - Add 5 filter chips: All, Pending, In Progress, Resolved, Rejected
  - Apply Material Design 3 styling (`Widget.Material3.Chip.Filter`)
  - Set "All" chip as checked by default
  - Configure ChipGroup with `singleSelection="true"` and `selectionRequired="true"`
  - _Requirements: 1.1, 1.2, 1.3, 1.4, 1.5, 2.1_

- [ ]* 1.1 Write unit tests for filter chip UI structure
  - Test that ChipGroup contains exactly 5 chips with correct labels
  - Test that "All" chip is selected by default
  - Test that ChipGroup is positioned between toolbar and SwipeRefreshLayout
  - _Requirements: 1.1, 1.2, 1.5, 2.1_

- [ ] 2. Implement filter state management
  - [x] 2.1 Add filter state variables to AdminDashboardActivity
    - Add `currentFilter: String = "All"` variable
    - Add `filterStatusMap` mapping filter labels to Firestore status values
    - _Requirements: 2.1, 3.1_

  - [x] 2.2 Implement setupFilterChips() method
    - Set up ChipGroup OnCheckedStateChangeListener
    - Update `currentFilter` when chip selection changes
    - Call `loadComplaintsByFilter(currentFilter)` on selection
    - _Requirements: 3.1, 3.2, 3.4_

  - [ ]* 2.3 Write property test for single chip selection
    - **Property 4: Single Chip Selection**
    - **Validates: Requirements 3.2, 3.3**
    - Generate random chip selection sequences
    - Verify only one chip is selected at any time

  - [ ]* 2.4 Write property test for chip selection triggers filter
    - **Property 5: Chip Selection Triggers Filter**
    - **Validates: Requirements 3.1**
    - Generate random chip selections
    - Verify each selection triggers corresponding filter query

- [ ] 3. Implement Firestore query builder for filters
  - [x] 3.1 Create loadComplaintsByFilter(filter: String) method
    - Build Firestore query based on filter selection
    - Use `filterStatusMap` to determine status value
    - For "All" filter: query without status filtering
    - For status filters: add `whereEqualTo("status", statusValue)`
    - Order all queries by timestamp descending
    - Call `executeQuery(query)` to fetch results
    - _Requirements: 4.1, 5.1, 6.1, 7.1, 8.1_

  - [x] 3.2 Refactor existing loadAllComplaints() to use loadComplaintsByFilter()
    - Replace direct Firestore query with `loadComplaintsByFilter("All")`
    - Maintain existing error handling
    - _Requirements: 4.1_

  - [ ]* 3.3 Write property test for All filter returns all complaints
    - **Property 1: All Filter Returns All Complaints**
    - **Validates: Requirements 2.2, 4.1, 4.3**
    - Generate random complaint sets with mixed statuses
    - Verify "All" filter returns all complaints without filtering

  - [ ]* 3.4 Write property test for status filter returns only matching complaints
    - **Property 2: Status Filter Returns Only Matching Complaints**
    - **Validates: Requirements 5.3, 6.3, 7.3, 8.3**
    - Generate random complaint sets with mixed statuses
    - For each status filter, verify only matching complaints returned

  - [ ]* 3.5 Write property test for timestamp ordering preserved
    - **Property 3: Timestamp Ordering Preserved**
    - **Validates: Requirements 4.2, 5.2, 6.2, 7.2, 8.2**
    - Generate random complaint sets with random timestamps
    - Verify complaints are ordered by timestamp descending

- [x] 4. Checkpoint - Ensure filter queries work correctly
  - Ensure all tests pass, ask the user if questions arise.

- [ ] 5. Update RecyclerView and UI components for filtered results
  - [x] 5.1 Implement updateSubtitleForFilter() method
    - For "All" filter: display "X complaint(s) to manage"
    - For status filters: display "X [Status] complaint(s)"
    - Handle singular/plural correctly
    - _Requirements: 12.1, 12.2_

  - [x] 5.2 Update updateEmptyState() method for filter context
    - For "All" filter: display "No complaints to manage"
    - For status filters: display "No [Status] complaints"
    - Show/hide RecyclerView and empty state text appropriately
    - _Requirements: 11.1, 11.2, 11.3, 11.4_

  - [x] 5.3 Update executeQuery() to call updateSubtitleForFilter()
    - Replace existing `updateComplaintCount()` call with `updateSubtitleForFilter()`
    - _Requirements: 12.1, 12.2_

  - [ ]* 5.4 Write property test for empty state display
    - **Property 7: Empty State Display**
    - **Validates: Requirements 11.1, 11.2, 11.4**
    - Generate random complaint sets including empty sets
    - Verify empty state shown when zero complaints, hidden otherwise

  - [ ]* 5.5 Write property test for empty state message context
    - **Property 8: Empty State Message Context**
    - **Validates: Requirements 11.3**
    - Generate random filters with empty results
    - Verify empty state message references current filter

  - [ ]* 5.6 Write property test for subtitle format with All filter
    - **Property 9: Subtitle Format for All Filter**
    - **Validates: Requirements 12.1**
    - Generate random complaint counts
    - Verify subtitle format "X complaint(s) to manage"

  - [ ]* 5.7 Write property test for subtitle format with status filters
    - **Property 10: Subtitle Format for Status Filters**
    - **Validates: Requirements 12.2**
    - Generate random complaint counts and status filters
    - Verify subtitle format "X [Status] complaint(s)"

- [ ] 6. Integrate filter with pull-to-refresh
  - [x] 6.1 Update setupSwipeRefresh() to use current filter
    - Replace `loadAllComplaints()` call with `loadComplaintsByFilter(currentFilter)`
    - Preserve selected chip state after refresh
    - _Requirements: 13.1, 13.2_

  - [ ]* 6.2 Write property test for pull-to-refresh preserves filter
    - **Property 11: Pull-to-Refresh Preserves Filter**
    - **Validates: Requirements 13.1, 13.2**
    - Generate random active filters
    - Simulate pull-to-refresh
    - Verify filter selection and query preserved

- [ ] 7. Implement loading state management
  - [x] 7.1 Ensure showLoading() is called at start of loadComplaintsByFilter()
    - Verify ProgressBar visibility set to VISIBLE
    - _Requirements: 10.1_

  - [x] 7.2 Ensure showLoading(false) is called in executeQuery() success and failure
    - Verify ProgressBar hidden on query completion
    - _Requirements: 10.2, 10.3_

  - [ ]* 7.3 Write property test for loading state lifecycle
    - **Property 6: Loading State Lifecycle**
    - **Validates: Requirements 10.1, 10.2, 10.3**
    - Generate random filter operations
    - Verify loading indicator shown during query, hidden after completion

- [ ] 8. Implement error handling for filter operations
  - [x] 8.1 Update handleFirestoreError() to preserve previous state
    - Ensure complaintsList is NOT cleared on error
    - Maintain selected filter chip
    - Display appropriate error message
    - _Requirements: 15.1, 15.2, 15.3, 15.4_

  - [x] 8.2 Add query timestamp tracking for concurrent operations
    - Add `currentQueryTimestamp: Long` variable
    - Update timestamp at start of each query
    - Only process query results if timestamp matches current
    - _Requirements: 16.2, 16.3_

  - [ ]* 8.3 Write property test for error preserves previous state
    - **Property 12: Error Preserves Previous State**
    - **Validates: Requirements 15.3, 15.4**
    - Generate random error scenarios
    - Verify previous complaint list and filter selection preserved

  - [ ]* 8.4 Write property test for concurrent filter operations
    - **Property 13: Concurrent Filter Operations**
    - **Validates: Requirements 16.2, 16.3**
    - Generate rapid filter selection sequences
    - Verify system handles gracefully without crashes

- [ ] 9. Wire all components together and initialize
  - [x] 9.1 Call setupFilterChips() in onCreate()
    - Add call after setupSwipeRefresh()
    - Ensure filter chips are initialized before loading complaints
    - _Requirements: 1.1, 2.1_

  - [x] 9.2 Update onResume() to use loadComplaintsByFilter()
    - Replace `loadAllComplaints()` with `loadComplaintsByFilter(currentFilter)`
    - Preserve filter state across activity lifecycle
    - _Requirements: 2.1, 13.1_

  - [x] 9.3 Verify existing admin functionality preserved
    - Ensure AdminComplaintsAdapter status update functionality unchanged
    - Ensure admin remark functionality unchanged
    - Test complaint detail navigation still works
    - _Requirements: 14.1, 14.2, 14.3_

- [ ]* 10. Write integration tests for complete filter workflow
  - Test complete flow: chip selection → query → RecyclerView update
  - Test filter + pull-to-refresh integration
  - Test filter + error handling integration
  - Test filter + empty state integration
  - _Requirements: All requirements_

- [x] 11. Final checkpoint - Ensure all tests pass
  - Ensure all tests pass, ask the user if questions arise.

## Notes

- Tasks marked with `*` are optional and can be skipped for faster MVP
- Each task references specific requirements for traceability
- Checkpoints ensure incremental validation at key milestones
- Property tests validate universal correctness properties across 100+ random inputs
- Unit tests validate specific examples and edge cases
- All code uses Kotlin as specified in the design document
- Filter system integrates seamlessly with existing AdminDashboardActivity functionality
- Material Design 3 styling ensures modern, consistent UI across light and dark themes
