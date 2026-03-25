# Design Document: Admin Complaint Filters

## Overview

The Admin Complaint Filters feature enhances the AdminDashboardActivity with a Material Design 3 chip-based filtering system. This system allows administrators to efficiently filter complaints by status (All, Pending, In Progress, Resolved, Rejected) using interactive chip controls positioned at the top of the dashboard.

The design follows Android best practices with a clean separation between UI components, state management, and data access layers. The filter system integrates seamlessly with the existing AdminDashboardActivity without disrupting current functionality for updating complaint status and adding admin remarks.

### Key Design Goals

- Provide intuitive, single-tap filtering with visual feedback
- Maintain smooth RecyclerView performance during filter operations
- Preserve existing admin update functionality
- Support both light and dark themes
- Handle edge cases (empty results, network errors) gracefully

## Architecture

### High-Level Architecture

The filter system follows the Model-View-Controller (MVC) pattern integrated into the existing AdminDashboardActivity:

```
┌─────────────────────────────────────────────────────────┐
│                  AdminDashboardActivity                  │
│  ┌────────────────────────────────────────────────────┐ │
│  │              Filter UI Layer (View)                 │ │
│  │  - ChipGroup with 5 filter chips                   │ │
│  │  - Material Design 3 styling                       │ │
│  │  - Click listeners for chip selection              │ │
│  └────────────────────────────────────────────────────┘ │
│                          ↓                               │
│  ┌────────────────────────────────────────────────────┐ │
│  │         Filter State Management (Controller)        │ │
│  │  - currentFilter: String (tracks active filter)    │ │
│  │  - loadComplaintsByFilter(filter: String)          │ │
│  │  - updateUIForFilter(filter: String)               │ │
│  └────────────────────────────────────────────────────┘ │
│                          ↓                               │
│  ┌────────────────────────────────────────────────────┐ │
│  │           Firestore Query Layer (Model)             │ │
│  │  - Query builder based on filter selection         │ │
│  │  - Status-based filtering or "All" query           │ │
│  │  - Timestamp ordering (descending)                 │ │
│  └────────────────────────────────────────────────────┘ │
│                          ↓                               │
│  ┌────────────────────────────────────────────────────┐ │
│  │         RecyclerView Update Layer (View)            │ │
│  │  - AdminComplaintsAdapter notification             │ │
│  │  - Empty state handling                            │ │
│  │  - Subtitle count update                           │ │
│  └────────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────────┘
```

### Component Interaction Flow

1. **User Interaction**: Administrator taps a filter chip
2. **State Update**: Activity updates `currentFilter` variable
3. **Visual Feedback**: Selected chip styling applied, previous chip deselected
4. **Query Execution**: Firestore query built based on filter selection
5. **Data Retrieval**: Complaints fetched from Firestore with status filtering
6. **UI Update**: RecyclerView refreshed, subtitle updated, empty state handled

## Components and Interfaces

### 1. Filter Chip UI Component

**Location**: `activity_admin_dashboard.xml`

**Structure**:
```xml
<HorizontalScrollView
    android:id="@+id/filterScrollView"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:scrollbars="none"
    android:paddingHorizontal="12dp"
    android:paddingVertical="8dp">
    
    <com.google.android.material.chip.ChipGroup
        android:id="@+id/filterChipGroup"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        app:singleSelection="true"
        app:selectionRequired="true"
        app:chipSpacingHorizontal="8dp">
        
        <com.google.android.material.chip.Chip
            android:id="@+id/chipAll"
            style="@style/Widget.Material3.Chip.Filter"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="All"
            android:checked="true" />
        
        <!-- Additional chips for Pending, In Progress, Resolved, Rejected -->
    </com.google.android.material.chip.ChipGroup>
</HorizontalScrollView>
```

**Material Design 3 Specifications**:
- Chip style: `Widget.Material3.Chip.Filter`
- Height: 32dp (default Material 3 chip height)
- Horizontal spacing: 8dp between chips
- Padding: 12dp horizontal, 8dp vertical for scroll container
- Corner radius: 8dp (Material 3 default)
- Elevation: 0dp (flat design)

**Theme Integration**:
- Selected state: `colorPrimary` background, `colorOnPrimary` text
- Unselected state: `colorSurfaceVariant` background, `colorOnSurfaceVariant` text
- Ripple effect: `colorPrimary` at 12% opacity

### 2. Filter State Manager

**Location**: `AdminDashboardActivity.kt`

**State Variables**:
```kotlin
private var currentFilter: String = "All"
private val filterStatusMap = mapOf(
    "All" to null,
    "Pending" to "Pending",
    "In Progress" to "In Progress",
    "Resolved" to "Resolved",
    "Rejected" to "Rejected"
)
```

**Key Methods**:

```kotlin
private fun setupFilterChips() {
    binding.filterChipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
        if (checkedIds.isEmpty()) return@setOnCheckedStateChangeListener
        
        val selectedChipId = checkedIds[0]
        val selectedChip = findViewById<Chip>(selectedChipId)
        currentFilter = selectedChip.text.toString()
        
        loadComplaintsByFilter(currentFilter)
    }
}

private fun loadComplaintsByFilter(filter: String) {
    showLoading(true)
    
    val statusValue = filterStatusMap[filter]
    val query = if (statusValue == null) {
        // "All" filter - no status filtering
        firestore.collection("complaints")
            .orderBy("timestamp", Query.Direction.DESCENDING)
    } else {
        // Status-specific filter
        firestore.collection("complaints")
            .whereEqualTo("status", statusValue)
            .orderBy("timestamp", Query.Direction.DESCENDING)
    }
    
    executeQuery(query)
}

private fun executeQuery(query: Query) {
    query.get()
        .addOnSuccessListener { documents ->
            complaintsList.clear()
            for (document in documents) {
                val complaint = document.toObject(Complaint::class.java)
                complaintsList.add(complaint)
            }
            adminComplaintsAdapter.notifyDataSetChanged()
            showLoading(false)
            updateEmptyState()
            updateSubtitleForFilter()
        }
        .addOnFailureListener { exception ->
            showLoading(false)
            handleFirestoreError(exception)
        }
}

private fun updateSubtitleForFilter() {
    val count = complaintsList.size
    supportActionBar?.subtitle = when (currentFilter) {
        "All" -> if (count == 1) "1 complaint to manage" else "$count complaints to manage"
        else -> if (count == 1) "1 $currentFilter complaint" else "$count $currentFilter complaints"
    }
}
```

### 3. Firestore Query Builder

**Query Patterns**:

| Filter | Firestore Query |
|--------|----------------|
| All | `collection("complaints").orderBy("timestamp", DESC)` |
| Pending | `collection("complaints").whereEqualTo("status", "Pending").orderBy("timestamp", DESC)` |
| In Progress | `collection("complaints").whereEqualTo("status", "In Progress").orderBy("timestamp", DESC)` |
| Resolved | `collection("complaints").whereEqualTo("status", "Resolved").orderBy("timestamp", DESC)` |
| Rejected | `collection("complaints").whereEqualTo("status", "Rejected").orderBy("timestamp", DESC)` |

**Index Requirements**:
Firestore composite index required for status + timestamp queries:
```
Collection: complaints
Fields: status (Ascending), timestamp (Descending)
```

### 4. RecyclerView Integration

**Adapter Interaction**:
- Existing `AdminComplaintsAdapter` remains unchanged
- Adapter receives filtered `complaintsList` via constructor
- `notifyDataSetChanged()` called after filter query completes
- No modifications to complaint update functionality

**Empty State Handling**:
```kotlin
private fun updateEmptyState() {
    if (complaintsList.isEmpty()) {
        binding.emptyStateText.visibility = View.VISIBLE
        binding.emptyStateText.text = when (currentFilter) {
            "All" -> "No complaints to manage"
            else -> "No $currentFilter complaints"
        }
        binding.recyclerView.visibility = View.GONE
    } else {
        binding.emptyStateText.visibility = View.GONE
        binding.recyclerView.visibility = View.VISIBLE
    }
}
```

### 5. Pull-to-Refresh Integration

**Modified Refresh Logic**:
```kotlin
private fun setupSwipeRefresh() {
    binding.swipeRefresh.setOnRefreshListener {
        // Reload using current filter instead of always loading all
        loadComplaintsByFilter(currentFilter)
    }
}
```

## Data Models

### Complaint Model (Existing - No Changes)

```kotlin
@Parcelize
data class Complaint(
    @DocumentId
    val complaintId: String = "",
    val userId: String = "",
    val title: String = "",
    val description: String = "",
    val imageUrl: String = "",
    val status: String = "Pending",
    val timestamp: Timestamp? = null,
    val adminRemark: String = "",
    val updatedAt: Timestamp? = null
) : Parcelable
```

**Relevant Fields for Filtering**:
- `status`: String field used for filtering (values: "Pending", "In Progress", "Resolved", "Rejected")
- `timestamp`: Timestamp field used for ordering results (descending)

### Filter State Model

```kotlin
// Simple string-based state management
private var currentFilter: String = "All"

// Mapping from UI labels to Firestore query values
private val filterStatusMap = mapOf(
    "All" to null,           // null means no status filter
    "Pending" to "Pending",
    "In Progress" to "In Progress",
    "Resolved" to "Resolved",
    "Rejected" to "Rejected"
)
```


## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system-essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

### Property Reflection

After analyzing all acceptance criteria, the following redundancies were identified and eliminated:

**Redundant Properties Removed**:
- Criteria 3.3 (single selection) is logically implied by 3.2 (deselecting previous chip)
- Criteria 4.3 (displaying all complaints) is the same as 2.2
- Criteria 4.2, 5.2, 6.2, 7.2, 8.2 (timestamp ordering) are all the same property - consolidated into one
- Criteria 9.2 and 9.3 are covered by the specific filter properties (5.3, 6.3, 7.3, 8.3)
- Criteria 11.2 (hiding RecyclerView) is part of the same empty state behavior as 11.1 - combined
- Criteria 12.3 (updating subtitle) is covered by 12.1 and 12.2
- Criteria 13.3 (updating RecyclerView after refresh) is covered by normal filter behavior
- Criteria 14.2 and 14.4 are redundant with 14.1

**Properties Combined**:
- Status filter properties (5.3, 6.3, 7.3, 8.3) can be generalized into one property about status filtering
- Loading state properties (10.1, 10.2, 10.3) can be combined into one property about loading lifecycle
- Empty state properties (11.1, 11.2, 11.4) can be combined into one comprehensive property

### Property 1: All Filter Returns All Complaints

*For any* set of complaints in Firestore, when the "All" filter is selected, the displayed complaint list should contain all complaints without status filtering.

**Validates: Requirements 2.2, 4.1, 4.3**

### Property 2: Status Filter Returns Only Matching Complaints

*For any* status value ("Pending", "In Progress", "Resolved", "Rejected") and any set of complaints in Firestore, when that status filter is selected, the displayed complaint list should contain only complaints with that exact status value.

**Validates: Requirements 5.3, 6.3, 7.3, 8.3**

### Property 3: Timestamp Ordering Preserved

*For any* filter selection and any set of complaints returned, the displayed complaints should be ordered by timestamp in descending order (newest first).

**Validates: Requirements 4.2, 5.2, 6.2, 7.2, 8.2**

### Property 4: Single Chip Selection

*For any* two different filter chips, when one chip is selected, the previously selected chip should be deselected, ensuring only one chip is selected at any time.

**Validates: Requirements 3.2, 3.3**

### Property 5: Chip Selection Triggers Filter

*For any* filter chip, when tapped, that chip should become selected and trigger the corresponding filter query.

**Validates: Requirements 3.1**

### Property 6: Loading State Lifecycle

*For any* filter selection, the progress bar should be visible when the query starts, and hidden when the query completes (either successfully or with an error).

**Validates: Requirements 10.1, 10.2, 10.3**

### Property 7: Empty State Display

*For any* filter that returns zero complaints, the empty state text should be visible and the RecyclerView should be hidden; conversely, for any filter that returns one or more complaints, the RecyclerView should be visible and the empty state text should be hidden.

**Validates: Requirements 11.1, 11.2, 11.4**

### Property 8: Empty State Message Context

*For any* active filter, when the empty state is displayed, the message should reference the current filter (e.g., "No Pending complaints" for Pending filter, "No complaints to manage" for All filter).

**Validates: Requirements 11.3**

### Property 9: Subtitle Format for All Filter

*For any* complaint count when the "All" filter is active, the subtitle should display in the format "X complaint(s) to manage" where X is the count.

**Validates: Requirements 12.1**

### Property 10: Subtitle Format for Status Filters

*For any* complaint count and any status filter ("Pending", "In Progress", "Resolved", "Rejected"), the subtitle should display in the format "X [Status] complaint(s)" where X is the count and [Status] is the filter name.

**Validates: Requirements 12.2**

### Property 11: Pull-to-Refresh Preserves Filter

*For any* active filter, when pull-to-refresh is triggered, the system should reload complaints using the same filter and maintain the filter chip selection.

**Validates: Requirements 13.1, 13.2**

### Property 12: Error Preserves Previous State

*For any* filter query that fails, the previously displayed complaint list should remain visible in the RecyclerView and the selected filter chip should remain active.

**Validates: Requirements 15.3, 15.4**

### Property 13: Concurrent Filter Operations

*For any* sequence of rapid filter selections, the system should handle concurrent operations gracefully without crashes or ANR errors, displaying the results of the most recent filter selection.

**Validates: Requirements 16.2, 16.3**

## Error Handling

### Network Errors

**Scenario**: Firestore query fails due to network connectivity issues

**Handling**:
1. Hide loading indicator (ProgressBar)
2. Display toast message: "Network error. Please check your connection."
3. Maintain previous complaint list in RecyclerView
4. Keep current filter chip selected
5. Allow user to retry via pull-to-refresh

**Implementation**:
```kotlin
private fun handleFirestoreError(exception: Exception) {
    val errorMessage = when {
        exception.message?.contains("network", ignoreCase = true) == true ||
        exception.message?.contains("UNAVAILABLE", ignoreCase = true) == true -> {
            getString(R.string.error_network)
        }
        exception.message?.contains("permission", ignoreCase = true) == true -> {
            "Permission denied. Please check Firestore security rules."
        }
        else -> {
            exception.message ?: getString(R.string.error_generic)
        }
    }
    
    Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
    // Do NOT clear complaintsList - preserve previous state
}
```

### Permission Errors

**Scenario**: Firestore query fails due to insufficient permissions

**Handling**:
1. Hide loading indicator
2. Display toast message: "Permission denied. Please check Firestore security rules."
3. Maintain previous complaint list
4. Keep current filter chip selected
5. Log error for debugging

### Empty Results

**Scenario**: Filter query returns zero complaints

**Handling**:
1. Hide loading indicator
2. Show empty state text with filter-specific message
3. Hide RecyclerView
4. Update subtitle to show "0 [Filter] complaints"
5. Allow user to select different filter or refresh

### Rapid Filter Switching

**Scenario**: User rapidly taps multiple filter chips in quick succession

**Handling**:
1. Cancel previous pending queries (if possible)
2. Show loading indicator for latest query
3. Display results of most recent filter selection
4. Ensure UI state matches the last selected chip
5. Prevent race conditions by tracking query timestamps

**Implementation Strategy**:
```kotlin
private var currentQueryTimestamp: Long = 0

private fun loadComplaintsByFilter(filter: String) {
    val queryTimestamp = System.currentTimeMillis()
    currentQueryTimestamp = queryTimestamp
    
    showLoading(true)
    
    // Build and execute query
    query.get()
        .addOnSuccessListener { documents ->
            // Only process if this is still the current query
            if (queryTimestamp == currentQueryTimestamp) {
                // Update UI
            }
        }
}
```

### Firestore Index Missing

**Scenario**: Composite index for status + timestamp not created

**Handling**:
1. Firestore SDK will throw an error with index creation link
2. Display error message to admin
3. Provide index creation instructions in error handling
4. Fallback: Load all complaints and filter in-memory (not recommended for production)

## Testing Strategy

### Dual Testing Approach

The admin complaint filters feature will be validated using both unit tests and property-based tests to ensure comprehensive coverage:

**Unit Tests**: Focus on specific examples, edge cases, and integration points
- Test that ChipGroup contains exactly 5 chips with correct labels
- Test that "All" chip is selected by default on activity creation
- Test that filter chip is positioned between toolbar and SwipeRefreshLayout
- Test that specific filter queries include correct status values
- Test that status update functionality remains unchanged
- Test that admin remark functionality remains unchanged
- Test network error displays correct error message (edge case)
- Test permission error displays correct error message (edge case)

**Property-Based Tests**: Verify universal properties across all inputs
- Property 1: All filter returns all complaints (100+ random complaint sets)
- Property 2: Status filter returns only matching complaints (100+ random complaint sets per status)
- Property 3: Timestamp ordering preserved (100+ random complaint sets)
- Property 4: Single chip selection (100+ random chip selection sequences)
- Property 5: Chip selection triggers filter (100+ random chip selections)
- Property 6: Loading state lifecycle (100+ random filter operations)
- Property 7: Empty state display (100+ random complaint sets including empty)
- Property 8: Empty state message context (100+ random filters)
- Property 9: Subtitle format for All filter (100+ random counts)
- Property 10: Subtitle format for status filters (100+ random counts and statuses)
- Property 11: Pull-to-refresh preserves filter (100+ random filter states)
- Property 12: Error preserves previous state (100+ random error scenarios)
- Property 13: Concurrent filter operations (100+ rapid filter sequences)

### Property-Based Testing Configuration

**Framework**: Kotest Property Testing (Kotlin)

**Configuration**:
```kotlin
// In build.gradle.kts
testImplementation("io.kotest:kotest-runner-junit5:5.8.0")
testImplementation("io.kotest:kotest-assertions-core:5.8.0")
testImplementation("io.kotest:kotest-property:5.8.0")
```

**Minimum Iterations**: 100 per property test (due to randomization)

**Test Tagging**: Each property test must reference its design document property
```kotlin
// Feature: admin-complaint-filters, Property 1: All filter returns all complaints
@Test
fun `property 1 - all filter returns all complaints`() = runTest {
    checkAll(iterations = 100, Arb.list(Arb.complaint())) { complaints ->
        // Test implementation
    }
}
```

### Test Organization

```
app/src/test/java/com/example/freelancer/
├── filters/
│   ├── AdminFilterUnitTest.kt          // Unit tests for specific examples
│   ├── AdminFilterPropertyTest.kt      // Property-based tests
│   └── AdminFilterIntegrationTest.kt   // Integration tests
```

### Key Test Scenarios

**Unit Test Examples**:
1. Verify ChipGroup structure and labels
2. Verify default "All" chip selection
3. Verify layout positioning
4. Verify specific Firestore query construction
5. Verify existing functionality preservation
6. Verify error message content

**Property Test Examples**:
1. Generate random complaint lists, verify "All" filter returns all
2. Generate random complaint lists with mixed statuses, verify status filters return only matching
3. Generate random complaint lists, verify timestamp ordering
4. Generate random chip selection sequences, verify single selection
5. Generate random filter operations, verify loading state lifecycle
6. Generate random complaint counts, verify subtitle formatting

### Mock Strategy

**Firestore Mocking**:
- Use MockK or Mockito to mock FirebaseFirestore
- Mock Query and QuerySnapshot for controlled test data
- Simulate network errors and permission errors

**UI Testing**:
- Use Espresso for UI interaction tests
- Use Robolectric for Android framework components in unit tests
- Mock RecyclerView adapter interactions

### Continuous Integration

**Test Execution**:
- Run all unit tests on every commit
- Run property-based tests on every pull request
- Minimum 100 iterations for each property test
- Fail build if any property test fails

**Coverage Goals**:
- Unit test coverage: 80%+ for filter logic
- Property test coverage: 100% of correctness properties
- Integration test coverage: All filter + adapter interactions

