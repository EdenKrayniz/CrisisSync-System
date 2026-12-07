# CrisisSync – Use Case Specifications (Assignment 1)

Copy of the Assignment 1 use case specifications, kept here as context for the team's AI tools.
If this file and the submitted Visual Paradigm model differ, the model is the reference.

Lines under **Assumptions** are team decisions that the project story does not state explicitly.

★ = also used in Part B of Assignment 1 (requirements, traceability matrix, acceptance tests) and in the Assignment 2 diagrams.

## Index

| ID | Use Case | Primary actor |
|---|---|---|
| UC-01 | Log In | All human actors |
| UC-02 | Manage Accounts and Permissions | System Administrator |
| UC-03 | Load Initial Data | System Administrator |
| UC-04 | View Event History and Audit Log | System Administrator |
| UC-05 | View Reports | System Administrator |
| UC-06 | Generate Resource Utilization Report | System Administrator |
| UC-07 ★ | Generate SLA Report | System Administrator |
| UC-08 | Generate Monthly Reports | System Clock / Scheduler |
| UC-09 | Update Equipment Maintenance Status | Logistics & Resources Officer |
| UC-10 | Transfer Equipment Between Stations | Logistics & Resources Officer |
| UC-11 | Update Crew Unavailability | Logistics & Resources Officer |
| UC-12 | Open Event | Dispatcher |
| UC-13 | Build Task Tree | Dispatcher |
| UC-14 | Modify Task Dependencies | Dispatcher |
| UC-15 | Validate Task Dependencies | (included) |
| UC-16 ★ | Reserve Resource Package | Dispatcher |
| UC-17 | Auto-Allocate Resources | Dispatcher |
| UC-18 | Replace Faulty Equipment | Dispatcher |
| UC-19 | Cancel Task | Dispatcher |
| UC-20 | Cancel Event | Dispatcher |
| UC-21 | Close Event | Dispatcher |
| UC-22 | Process Billing Settlement | (included) / National Clearing & Settlement System |
| UC-23 | Track Real-Time Event Status | Dispatcher, Field Commander |
| UC-24 ★ | Report Task Completion | Field Commander |
| UC-25 | Report Equipment Fault | Field Crew Member, Field Commander |
| UC-26 | Report Shift Start and Availability | Field Crew Member |
| UC-27 | View Assigned Task Details | Field Crew Member |
| UC-28 | Reject Cyclic Dependency | (extends UC-15) |
| UC-29 | Handle Reservation Failure | (extends UC-16) |
| UC-30 | Retry with Alternative Resource | (extends UC-17) |
| UC-31 | Confirm Cascading Cancellation | (extends UC-19) |
| UC-32 | Handle Settlement Rejection | (extends UC-22) |

Terms used consistently:
- Task states: Blocked, Ready, Active, Completed, Cancelled
- Crew member status: Available, Reserved, Unavailable
- Equipment status: Available, Reserved, Faulty / In Maintenance
- Event states: Open, Closed, Cancelled

---

## UC-01 Log In

**Primary actors:** System Administrator, Logistics & Resources Officer, Dispatcher, Field Commander, Field Crew Member

**Preconditions**
- The user has an active account in the system.
- The client workstation is connected to the server over the local network.

**Success Postconditions**
- The user is authenticated.
- The main screen of the user's role is displayed, with only the functions permitted to that role.

**Failure Postconditions**
- The user is not authenticated.
- No system function is available to the user.

**Main flow**
1. The user opens the client application and enters a username and a password.
2. The system verifies the credentials against the stored user accounts.
3. The system identifies the user's role and permissions.
4. The system displays the main screen of the user's role.

**Extensions**

2.a The username or the password is incorrect.
1. The system displays an error message without indicating which field is wrong.
2. The flow returns to step 1.

2.b The server cannot be reached.
1. The system displays a connection error message.
2. The use case ends in failure.

---

## UC-02 Manage Accounts and Permissions

**Primary actor:** System Administrator

**Preconditions**
- The System Administrator is authenticated.

**Success Postconditions**
- The user account is created, updated or deactivated with the selected role and permissions.

**Failure Postconditions**
- No account data is changed.

**Main flow**
1. The System Administrator opens the user management screen.
2. The system displays the list of user accounts with their roles.
3. The System Administrator chooses to create a new account or selects an existing account to edit.
4. The System Administrator enters or updates the username, the password and the role, and saves.
5. The system validates the entered data.
6. The system saves the account and displays a confirmation.

**Extensions**

3.a The System Administrator chooses to deactivate an existing account.
1. The system asks for confirmation.
2. The System Administrator confirms.
3. The system deactivates the account so that it can no longer log in.
4. The use case ends.

5.a The username already exists.
1. The system displays an error message.
2. The flow returns to step 4.

5.b A required field is missing or invalid.
1. The system highlights the invalid fields.
2. The flow returns to step 4.

---

## UC-03 Load Initial Data

**Primary actor:** System Administrator

**Preconditions**
- The System Administrator is authenticated.
- A data file (SQL script, JSON or CSV) containing users, crew members and equipment items is available.

**Success Postconditions**
- All users, crew members and equipment items from the file are stored in the database.

**Failure Postconditions**
- The database remains unchanged.

**Assumptions**
- Loading is all-or-nothing: either all records of the file are loaded or none.

**Main flow**
1. The System Administrator selects the data loading option.
2. The system asks for the data file.
3. The System Administrator selects the data file.
4. The system reads and validates the file contents.
5. The system displays a summary of the records to be loaded (number of users, crew members and equipment items).
6. The System Administrator confirms the loading.
7. The system loads all records into the database in a single transaction and displays a confirmation.

**Extensions**

4.a The file format is not supported or the content is invalid (for example, an equipment type that is not in the closed list).
1. The system displays the errors that were found.
2. The flow returns to step 3.

6.a The System Administrator cancels the loading.
1. The system loads no data.
2. The use case ends.

7.a A record conflicts with existing data (for example, a duplicate ID).
1. The system rolls back the transaction.
2. The system displays the conflicting records.
3. The use case ends in failure.

---

## UC-04 View Event History and Audit Log

**Primary actor:** System Administrator

**Preconditions**
- The System Administrator is authenticated.

**Success Postconditions**
- The requested event history is displayed in read-only mode.
- No data is changed.

**Failure Postconditions**
- No event history is displayed.
- No data is changed.

**Main flow**
1. The System Administrator opens the event history screen.
2. The system displays the list of events (open, closed and cancelled).
3. The System Administrator filters the list by date range, event type and event state.
4. The system displays the events that match the filter.
5. The System Administrator selects an event.
6. The system displays, in read-only mode, the event's tasks, the resources that were reserved for each task, the settlement approvals, and a full timeline of actions with the exact time and the user who performed each action.

**Extensions**

4.a No event matches the filter.
1. The system displays a message that no events were found.
2. The flow returns to step 3.

---

## UC-05 View Reports

**Primary actor:** System Administrator

**Preconditions**
- The System Administrator is authenticated.

**Success Postconditions**
- The selected report is displayed, including its graphical presentation.

**Failure Postconditions**
- No report is displayed.

**Main flow**
1. The System Administrator opens the reports screen.
2. The system displays the list of generated reports by report type and month.
3. The System Administrator selects a report.
4. The system displays the report, including its graphical presentation.

**Extensions**

2.a No report has been generated yet.
1. The system displays a message that no reports are available and that reports can be generated on demand.
2. The use case ends.

---

## UC-06 Generate Resource Utilization Report

**Primary actor:** System Administrator (on demand). Also included by UC-08 Generate Monthly Reports.

**Preconditions**
- The System Administrator is authenticated, or the use case is performed by Generate Monthly Reports.
- The selected month has ended.

**Success Postconditions**
- The resource utilization report for the selected month is stored and available in View Reports.
- The report shows the percentage of the month in which resources were reserved, by equipment type and by crew role, with a graphical presentation.

**Failure Postconditions**
- No new report is stored.
- Existing reports are unchanged.

**Main flow**
1. The System Administrator selects the resource utilization report and selects a past month.
2. The system retrieves from the database the reservation periods of all resources in the selected month.
3. The system calculates, for each resource, the share of the month during which it was reserved.
4. The system aggregates the results by equipment type and by crew role.
5. The system builds the report with a graphical presentation.
6. The system stores the report and displays it.

**Extensions**

1.a The use case is performed by Generate Monthly Reports.
1. The system uses the month that has just ended.
2. The flow continues at step 2.

1.b The selected month is the current month or a future month.
1. The system displays an error message.
2. The flow returns to step 1.

2.a No reservation was recorded in the selected month.
1. The system marks all utilization values as 0% and adds a note that no reservations were recorded.
2. The flow continues at step 5.

2.b The data cannot be retrieved from the database.
1. The system displays an error message.
2. The system stores no report.
3. The use case ends in failure.

---

## UC-07 Generate SLA Report ★

**Primary actor:** System Administrator (on demand). Also included by UC-08 Generate Monthly Reports.

**Preconditions**
- The System Administrator is authenticated, or the use case is performed by Generate Monthly Reports.
- The selected month has ended.

**Success Postconditions**
- The SLA report for the selected month is stored and available in View Reports.
- The report shows, for each event type, the average time from the opening of an event until the completion of its last task.

**Failure Postconditions**
- No new report is stored.
- Existing reports are unchanged.

**Assumptions**
- An event is counted in the month in which its last task reached a final state.
- Cancelled events are excluded from the calculation.

**Main flow**
1. The System Administrator selects the SLA report and selects a past month.
2. The system retrieves the events whose last task reached a final state in the selected month.
3. The system calculates, for each event, the time from the event's opening time until the completion time of its last task.
4. The system calculates the average time for each event type.
5. The system builds the report.
6. The system stores the report and displays it.

**Extensions**

1.a The use case is performed by Generate Monthly Reports.
1. The system uses the month that has just ended.
2. The flow continues at step 2.

1.b The selected month is the current month or a future month.
1. The system displays an error message.
2. The flow returns to step 1.

2.a No event was completed in the selected month.
1. The system adds a note to the report that no events were completed in the selected month.
2. The flow continues at step 5.

2.b The data cannot be retrieved from the database.
1. The system displays an error message.
2. The system stores no report.
3. The use case ends in failure.

---

## UC-08 Generate Monthly Reports

**Primary actor:** System Clock / Scheduler

**Preconditions**
- The system clock has reached the end of a calendar month.

**Success Postconditions**
- The resource utilization report and the SLA report for the month that ended are stored and available to the System Administrator.

**Failure Postconditions**
- A report that failed is not stored, and the System Administrator can generate it on demand.

**Main flow**
1. The System Clock / Scheduler signals the end of the month.
2. The system performs the Generate Resource Utilization Report use case for the month that ended.
3. The system performs the Generate SLA Report use case for the month that ended.
4. The system marks both reports as available to the System Administrator.

**Extensions**

2.a The resource utilization report fails.
1. The system records the failure.
2. The flow continues at step 3.

3.a The SLA report fails.
1. The system records the failure.
2. The flow continues at step 4, and only the reports that succeeded are marked as available.

---

## UC-09 Update Equipment Maintenance Status

**Primary actor:** Logistics & Resources Officer

**Preconditions**
- The Logistics & Resources Officer is authenticated.
- The equipment item exists in the resource pool.

**Success Postconditions**
- The equipment item's status is changed to Faulty / In Maintenance or to Available.
- The change is recorded in the audit log and pushed to all relevant stations.

**Failure Postconditions**
- The equipment item's status is unchanged.

**Assumptions**
- The status of an item that is reserved for a task is changed only through Report Equipment Fault.

**Main flow**
1. The Logistics & Resources Officer opens the equipment pool.
2. The system displays the equipment items with their ID, type, current location and status.
3. The Logistics & Resources Officer selects an item and selects its new status (Faulty / In Maintenance, or Available).
4. The system validates the status change.
5. The system updates the item's status and records the change in the audit log.
6. The system pushes the change to all relevant stations and displays a confirmation.

**Extensions**

4.a The item is currently reserved for a task.
1. The system rejects the change and displays the task for which the item is reserved.
2. The use case ends in failure.

---

## UC-10 Transfer Equipment Between Stations

**Primary actor:** Logistics & Resources Officer

**Preconditions**
- The Logistics & Resources Officer is authenticated.
- The equipment item exists in the resource pool.

**Success Postconditions**
- The equipment item's current location is the target station.
- The change is recorded in the audit log and pushed to all relevant stations.

**Failure Postconditions**
- The equipment item's location is unchanged.

**Assumptions**
- An item that is reserved for a task cannot be transferred.

**Main flow**
1. The Logistics & Resources Officer selects an equipment item from the pool.
2. The system displays the item's details, including its current location and status.
3. The Logistics & Resources Officer selects the target station and confirms the transfer.
4. The system verifies that the item is not reserved for a task.
5. The system updates the item's current location and records the change in the audit log.
6. The system pushes the change to all relevant stations and displays a confirmation.

**Extensions**

3.a The target station is the item's current station.
1. The system displays a message that the item is already at this station.
2. The flow returns to step 3.

4.a The item is currently reserved for a task.
1. The system rejects the transfer and displays the task for which the item is reserved.
2. The use case ends in failure.

---

## UC-11 Update Crew Unavailability

**Primary actor:** Logistics & Resources Officer

**Preconditions**
- The Logistics & Resources Officer is authenticated.
- The crew member exists in the resource pool.

**Success Postconditions**
- The crew member's status is Unavailable with the selected reason (vacation or sickness), or is returned to Available.
- An Unavailable crew member cannot be reserved.
- The change is recorded in the audit log and pushed to all relevant stations.

**Failure Postconditions**
- The crew member's status is unchanged.

**Assumptions**
- A crew member who is reserved for a task cannot be marked as Unavailable until the reservation is released.

**Main flow**
1. The Logistics & Resources Officer selects a crew member from the pool.
2. The system displays the crew member's details: ID, name, role, current location and status.
3. The Logistics & Resources Officer marks the crew member as Unavailable and selects the reason (vacation or sickness).
4. The system validates the change.
5. The system updates the crew member's status and records the change in the audit log.
6. The system pushes the change to all relevant stations and displays a confirmation.

**Extensions**

3.a The Logistics & Resources Officer returns an Unavailable crew member to Available.
1. The flow continues at step 4.

4.a The crew member is currently reserved for a task.
1. The system rejects the change and displays the task for which the crew member is reserved.
2. The use case ends in failure.

---

## UC-12 Open Event

**Primary actor:** Dispatcher

**Preconditions**
- The Dispatcher is authenticated.

**Success Postconditions**
- A new event exists in the Open state with a name, a type and a location.
- The opening time is recorded automatically.
- The event is recorded in the audit log and a live status screen is available for it.

**Failure Postconditions**
- No event is created.

**Main flow**
1. The Dispatcher chooses to open a new event.
2. The system displays the event form with the closed list of event types (building collapse, fire, road accident, hazardous materials leak, natural disaster).
3. The Dispatcher enters the event name, selects the event type, enters the location and confirms.
4. The system validates the entered data.
5. The system creates the event in the Open state, records the opening time automatically and records the action in the audit log.
6. The system opens the live status screen of the new event and pushes the new event to all relevant stations.

**Extensions**

4.a A required field is missing or invalid.
1. The system highlights the invalid fields.
2. The flow returns to step 3.

---

## UC-13 Build Task Tree

**Primary actor:** Dispatcher

**Preconditions**
- The Dispatcher is authenticated.
- The event is in the Open state.

**Success Postconditions**
- The new task exists with a name, an estimated duration, prerequisite tasks and a required resource package that includes exactly one Field Commander.
- The task is in the Blocked state if at least one of its prerequisites is not Completed; otherwise it is in the Ready state.
- The task graph of the event remains a directed acyclic graph.
- The action is recorded in the audit log and pushed to all relevant stations.

**Failure Postconditions**
- No task is added.
- The task graph is unchanged.

**Main flow**
1. The Dispatcher selects an open event and chooses to add a task.
2. The system displays the task form with the event's existing tasks.
3. The Dispatcher enters the task name and the estimated duration, selects the prerequisite tasks, defines the required resource package (crew roles and equipment types with quantities) and confirms.
4. The system validates the task data and the resource package.
5. The system performs the Validate Task Dependencies use case.
6. The system creates the task in the Blocked state if at least one prerequisite is not Completed, or in the Ready state otherwise.
7. The system records the action in the audit log, updates the task tree on the live status screen and pushes the change to all relevant stations.
8. The Dispatcher may add another task, starting again from step 1.

**Extensions**

4.a The resource package does not include exactly one Field Commander.
1. The system displays an error message.
2. The flow returns to step 3.

4.b A required field is missing or invalid (for example, an estimated duration that is not positive).
1. The system highlights the invalid fields.
2. The flow returns to step 3.

5.a The selected prerequisites would create a cycle.
1. The Reject Cyclic Dependency use case is performed.
2. The flow returns to step 3.

---

## UC-14 Modify Task Dependencies

**Primary actor:** Dispatcher

**Preconditions**
- The Dispatcher is authenticated.
- The task exists in an open event.

**Success Postconditions**
- The task's prerequisites are updated.
- The task graph of the event remains a directed acyclic graph.
- If no open prerequisites remain, the task is in the Ready state.
- The change is recorded in the audit log and pushed to all relevant stations.

**Failure Postconditions**
- The task's prerequisites and state are unchanged.

**Main flow**
1. The Dispatcher selects a task and chooses to edit its prerequisites.
2. The system verifies that the task is in the Blocked state and displays its current prerequisites and the other tasks of the event.
3. The Dispatcher adds or removes prerequisites and confirms.
4. The system performs the Validate Task Dependencies use case.
5. The system saves the new prerequisites.
6. The system checks the remaining prerequisites, and the task stays in the Blocked state because at least one prerequisite is still open.
7. The system records the change in the audit log and pushes it to all relevant stations.

**Extensions**

2.a The task is in the Ready, Active, Completed or Cancelled state.
1. The system displays a message that the dependencies of this task are locked.
2. The use case ends in failure.

4.a The new prerequisites would create a cycle.
1. The Reject Cyclic Dependency use case is performed.
2. The flow returns to step 3.

6.a No open prerequisites remain.
1. The system changes the task state to Ready.
2. The flow continues at step 7.

---

## UC-15 Validate Task Dependencies

**Included by:** UC-13 Build Task Tree, UC-14 Modify Task Dependencies

**Preconditions**
- A set of proposed prerequisites for a task was submitted by Build Task Tree or Modify Task Dependencies.

**Success Postconditions**
- The proposed prerequisites are confirmed to keep the event's task graph a directed acyclic graph.

**Failure Postconditions**
- The proposed prerequisites are rejected and the task graph is unchanged.

**Main flow**
1. The system builds the event's task graph including the proposed prerequisites.
2. The system checks the graph for directed cycles.
3. The system confirms that no cycle exists and returns control to the base use case.

**Extensions**

2.a A cycle is found.
1. The Reject Cyclic Dependency use case is performed.
2. The system returns the rejection to the base use case.

---

## UC-16 Reserve Resource Package ★

**Primary actor:** Dispatcher

**Preconditions**
- The Dispatcher is authenticated.
- The target task is in the Ready state.
- The required resource package is defined and includes exactly one Field Commander.

**Success Postconditions**
- All required resources are reserved atomically.
- The task transitions to Active.
- The reservation is recorded in the audit log and pushed to all relevant stations.

**Failure Postconditions**
- The task is unchanged by the failed attempt (it remains Ready, unless another Dispatcher already activated it).
- No resources are reserved by the failed attempt.
- The Dispatcher receives a failure notification.
- The Dispatcher's screen is refreshed to the current state.

**Main flow**
1. The Dispatcher selects a task in the Ready state on the event's real-time status screen and requests to reserve its resource package.
2. The system displays the required resource package of the task and, for each item, the resources that are currently available.
3. The Dispatcher selects one available resource for each item in the package, including exactly one Field Commander, and confirms the reservation.
4. In a single transaction, the system changes the task to Active only if it is still Ready, locks the selected resource records in a fixed order and updates each of them to "Reserved" only if it is still available, and records the reservation in the audit log.
5. The system pushes the updated task and resource statuses to all relevant stations and displays a confirmation to the Dispatcher.

**Extensions**

3.a The Dispatcher requests automatic allocation instead of selecting resources manually.
1. The Dispatcher selects an allocation criterion.
2. The system performs the Auto-Allocate Resources use case.
3. The flow continues from step 5.

3.b The selection is incomplete or does not include exactly one Field Commander.
1. The system rejects the confirmation and indicates the missing or invalid item.
2. The flow returns to step 3.

4.a At least one of the selected resources is no longer available (for example, it was reserved by another Dispatcher at the same moment, or the Field Commander is already reserved for another task).
1. The Handle Reservation Failure use case is performed.
2. The use case ends in failure.

4.b The task is no longer in the Ready state (for example, another Dispatcher reserved a package for it, or it was cancelled while the Dispatcher was selecting).
1. The system rolls back the transaction, so no resource is reserved.
2. The system notifies the Dispatcher that the task is no longer Ready.
3. The system refreshes the Dispatcher's screen to the current state.
4. The use case ends in failure.

---

## UC-17 Auto-Allocate Resources

**Primary actor:** Dispatcher. Extends UC-16 Reserve Resource Package at step 3.

**Preconditions**
- The Dispatcher is authenticated.
- The target task is in the Ready state.
- The Dispatcher chose automatic allocation in Reserve Resource Package.

**Success Postconditions**
- An available resource was selected for each item of the package according to the chosen criterion.
- The whole package is reserved and the task is changed to Active in a single transaction.
- Control returned to Reserve Resource Package.

**Failure Postconditions**
- No resource is reserved.
- The task remains Ready.
- The Dispatcher is informed that no available alternative exists in the pool.

**Main flow**
1. The Dispatcher selects an allocation criterion (for example, the available resources nearest to the event location).
2. The system finds, for each item in the package, the best available resource according to the criterion.
3. In a single transaction, the system changes the task to Active only if it is still Ready, locks the selected resource records in a fixed order, verifies that all of them are available, and reserves them.
4. The system displays the allocated resources to the Dispatcher and returns control to Reserve Resource Package, which continues from step 5.

**Extensions**

2.a No available resource exists in the pool for at least one item.
1. The system displays a message naming the item that cannot be allocated.
2. The task remains Ready.
3. The use case ends in failure.

3.a A selected resource was taken at the same moment by another allocation.
1. The Retry with Alternative Resource use case is performed.
2. If the retry succeeds, the flow continues at step 4.

---

## UC-18 Replace Faulty Equipment

**Primary actor:** Dispatcher

**Preconditions**
- The Dispatcher is authenticated.
- An equipment item reserved for an Active task was reported as faulty (Report Equipment Fault).

**Success Postconditions**
- An available item of the same type is reserved for the task instead of the faulty item.
- The task remains Active.
- The replacement is recorded in the audit log and pushed to all relevant stations.

**Failure Postconditions**
- No replacement item is reserved.
- The task remains Active and stays marked as missing the faulty item.

**Main flow**
1. The Dispatcher selects the task that is marked with a faulty item on the live status screen.
2. The system displays the faulty item and the available items of the same type.
3. The Dispatcher selects a replacement item and confirms.
4. The system locks the selected item's record, verifies that it is available, reserves it for the task and removes the faulty item from the task, in a single transaction.
5. The system records the replacement in the audit log, pushes it to all relevant stations and displays a confirmation.

**Extensions**

2.a No available item of the same type exists in the pool.
1. The system displays a message that no replacement is currently available.
2. The use case ends in failure.

4.a The selected item is no longer available (for example, it was reserved by another Dispatcher at the same moment).
1. The system rolls back the transaction.
2. The system displays a failure message and refreshes the list of available items.
3. The flow returns to step 2.

---

## UC-19 Cancel Task

**Primary actor:** Dispatcher

**Preconditions**
- The Dispatcher is authenticated.
- The task is in a non-final state (Blocked, Ready or Active).

**Success Postconditions**
- The task is Cancelled and its resources are released (Available).
- Every task that depends on it, directly or indirectly, and is not in a final state is also Cancelled and its resources are released.
- The changes are recorded in the audit log and pushed to all relevant stations.

**Failure Postconditions**
- No task is cancelled and no resource is released.

**Main flow**
1. The Dispatcher selects a task on the live status screen and chooses to cancel it.
2. The system verifies that the task is in a non-final state.
3. The system checks for tasks that depend on it, directly or indirectly, and finds none in a non-final state.
4. The system asks the Dispatcher to confirm the cancellation.
5. The Dispatcher confirms.
6. The system changes the task state to Cancelled and releases its resources.
7. The system records the change in the audit log and pushes it to all relevant stations.

**Extensions**

2.a The task is already Completed or Cancelled.
1. The system displays a message that the task cannot be cancelled.
2. The use case ends in failure.

3.a Non-final tasks depend on the task.
1. The Confirm Cascading Cancellation use case is performed.
2. If the Dispatcher confirms, the flow continues at step 6, where all these tasks are cancelled together.

5.a The Dispatcher declines the confirmation.
1. No change is made.
2. The use case ends.

---

## UC-20 Cancel Event

**Primary actor:** Dispatcher

**Preconditions**
- The Dispatcher is authenticated.
- The event is in the Open state.

**Success Postconditions**
- The event is Cancelled and the cancellation time is recorded automatically.
- Every task of the event that was not in a final state is Cancelled and its resources are released.
- The changes are recorded in the audit log and pushed to all relevant stations.

**Failure Postconditions**
- The event and its tasks are unchanged.

**Main flow**
1. The Dispatcher selects an open event and chooses to cancel it (for example, after a false report).
2. The system displays the number of non-final tasks that will be cancelled and asks for confirmation.
3. The Dispatcher confirms.
4. The system changes every non-final task of the event to Cancelled and releases their resources.
5. The system marks the event as Cancelled and records the cancellation time automatically.
6. The system records the changes in the audit log, pushes them to all relevant stations and removes the event from the list of open events.

**Extensions**

3.a The Dispatcher declines the confirmation.
1. No change is made.
2. The use case ends.

4.a A database error occurs during the cancellation.
1. The system rolls back all changes.
2. The system displays an error message.
3. The use case ends in failure.

---

## UC-21 Close Event

**Primary actor:** Dispatcher

**Preconditions**
- The Dispatcher is authenticated.
- The event is in the Open state.

**Success Postconditions**
- The settlement approval and its transaction token are recorded in the database.
- The event is Closed and the closing time is recorded automatically.
- The closing is recorded in the audit log and pushed to all relevant stations.

**Failure Postconditions**
- The event remains Open.
- The Dispatcher receives an alert with the reason.

**Main flow**
1. The Dispatcher selects an open event and chooses to close it.
2. The system verifies that all tasks of the event are in a final state (Completed or Cancelled).
3. The system calculates the total operating costs: active hours of the crew members, engine hours of the engineering and medical equipment, and consumables.
4. The system performs the Process Billing Settlement use case.
5. The system records the settlement approval and the transaction token, marks the event as Closed and records the closing time automatically.
6. The system records the closing in the audit log, pushes it to all relevant stations and displays a confirmation with the cost summary.

**Extensions**

2.a At least one task of the event is not in a final state.
1. The system rejects the closing and lists the tasks that are not in a final state.
2. The use case ends in failure.

4.a The settlement is rejected.
1. The Handle Settlement Rejection use case is performed.
2. The event remains Open.
3. The use case ends in failure.

---

## UC-22 Process Billing Settlement

**Included by:** UC-21 Close Event. **Secondary actor:** National Clearing & Settlement System

**Preconditions**
- Close Event has calculated the total operating costs of an event whose tasks are all in a final state.

**Success Postconditions**
- A settlement approval with a transaction token was received from the National Clearing & Settlement System and returned to Close Event.

**Failure Postconditions**
- No settlement approval was received.
- Nothing is recorded as settled.

**Assumptions**
- No response within the defined timeout is handled as a rejection.

**Main flow**
1. The system builds a billing and budget reimbursement request containing the event ID and the cost summary.
2. The system sends the request to the National Clearing & Settlement System.
3. The National Clearing & Settlement System returns a settlement approval with a transaction token.
4. The system validates the response and returns the approval and the transaction token to Close Event.

**Extensions**

3.a The National Clearing & Settlement System rejects the request.
1. The Handle Settlement Rejection use case is performed.

3.b The National Clearing & Settlement System does not respond within the defined timeout.
1. The system cancels the request.
2. The Handle Settlement Rejection use case is performed with the reason "timeout".

---

## UC-23 Track Real-Time Event Status

**Primary actors:** Dispatcher, Field Commander

**Preconditions**
- The user is authenticated as a Dispatcher or a Field Commander.

**Success Postconditions**
- The live status screen of the selected event is displayed and kept up to date by server push.
- No data is changed by viewing.

**Failure Postconditions**
- The live status screen is not displayed.

**Main flow**
1. The user opens the list of open events.
2. The system displays the open events that the user is allowed to see: all open events for a Dispatcher, or the events in which the Field Commander is responsible for a task.
3. The user selects an event.
4. The system displays the live status screen: event name, type, location and time elapsed since opening; the number of completed tasks out of all tasks; the task tree and its dependencies; and, for each task, its state with a clear visual distinction, its Field Commander, its reserved resources and its elapsed time compared with its estimated duration.
5. The system pushes every change in a task or resource state to the screen immediately, without polling by the client.
6. The system highlights every task whose elapsed time exceeds its estimated duration.

**Extensions**

2.a The Field Commander is not responsible for a task in any open event.
1. The system displays a message that there are no events to show.
2. The use case ends.

5.a The connection to the server is lost.
1. The system displays a connection warning and marks the displayed data as not up to date.
2. When the connection is restored, the system reloads the current state.
3. The flow continues at step 5.

---

## UC-24 Report Task Completion ★

**Primary actor:** Field Commander

**Preconditions**
- The Field Commander is authenticated.
- The task is in the Active state.
- The Field Commander is the commander assigned to the task.

**Success Postconditions**
- The task is Completed.
- All resources of the task are released immediately (Available), including the Field Commander.
- Every dependent task whose prerequisites are all Completed is in the Ready state.
- The changes are recorded in the audit log and pushed to all relevant stations.

**Failure Postconditions**
- The task remains Active.
- The resources of the task remain reserved.

**Assumptions**
- Steps 5 to 7 are performed in a single transaction.

**Main flow**
1. The Field Commander opens the live status screen of the event and selects their task.
2. The system displays the task details.
3. The Field Commander reports that the task is completed.
4. The system verifies that the user is the commander of the task and that the task is Active.
5. The system changes the task state to Completed and records the completion time.
6. The system releases all resources reserved for the task.
7. The system checks the tasks that depend on the completed task and changes to Ready every task whose prerequisites are all Completed.
8. The system records the changes in the audit log, pushes them to all relevant stations and displays a confirmation.

**Extensions**

4.a The user is not the commander of the task.
1. The system rejects the report and displays an error message.
2. The use case ends in failure.

4.b The task is no longer Active (for example, it was cancelled by the Dispatcher).
1. The system displays a message with the current state of the task and refreshes the screen.
2. The use case ends in failure.

5.a A database error occurs during the update.
1. The system rolls back all changes of steps 5 to 7.
2. The system displays an error message.
3. The use case ends in failure.

---

## UC-25 Report Equipment Fault

**Primary actors:** Field Crew Member, Field Commander

**Preconditions**
- The user is authenticated.
- The equipment item is reserved for an Active task to which the user is assigned.

**Success Postconditions**
- The equipment item's status is Faulty / In Maintenance.
- The Dispatcher is alerted that a replacement item is required for the task.
- The fault is recorded in the audit log and pushed to all relevant stations.

**Failure Postconditions**
- The equipment item's status is unchanged.

**Main flow**
1. The user opens the details of the assigned task.
2. The system displays the task details, including the reserved equipment.
3. The user selects the faulty item and reports the fault, optionally with a short description.
4. The system immediately changes the item's status to Faulty / In Maintenance.
5. The system records the fault in the audit log.
6. The system alerts the Dispatcher that a replacement item is required for the task and pushes the change to all relevant stations.
7. The system displays a confirmation to the user.

**Extensions**

4.a The item was already reported as faulty.
1. The system displays a message that the fault was already reported.
2. The use case ends.

---

## UC-26 Report Shift Start and Availability

**Primary actor:** Field Crew Member

**Preconditions**
- The Field Crew Member is authenticated.

**Success Postconditions**
- The shift start time is recorded.
- The crew member's status is Available or Unavailable, according to the report.
- The change is pushed to all relevant stations.

**Failure Postconditions**
- The crew member's status is unchanged.

**Assumptions**
- Unavailability set by the Logistics & Resources Officer (vacation, sickness) cannot be overridden by the crew member.

**Main flow**
1. The Field Crew Member reports the start of the shift.
2. The system records the shift start time.
3. The system asks for the crew member's readiness.
4. The Field Crew Member selects Available or Unavailable.
5. The system updates the crew member's status, records the change in the audit log, pushes it to all relevant stations and displays a confirmation.

**Extensions**

4.a The crew member is currently reserved for a task and selects Unavailable.
1. The system rejects the change and displays the task for which the crew member is reserved.
2. The use case ends in failure.

4.b The crew member was marked as Unavailable by the Logistics & Resources Officer and selects Available.
1. The system keeps the status Unavailable and displays the reason.
2. The use case ends in failure.

---

## UC-27 View Assigned Task Details

**Primary actor:** Field Crew Member

**Preconditions**
- The Field Crew Member is authenticated.

**Success Postconditions**
- The details of the task to which the crew member is assigned are displayed.
- No data is changed.

**Failure Postconditions**
- No task details are displayed.

**Main flow**
1. The Field Crew Member opens the current assignment screen.
2. The system finds the task for which the crew member is reserved.
3. The system displays the task details: event name, type and location; task name; Field Commander; the other reserved resources; estimated duration and elapsed time.
4. The system pushes every change in the task to the screen while it is open.

**Extensions**

2.a The crew member is not reserved for any task.
1. The system displays a message that there is no current assignment.
2. The use case ends.

---

## UC-28 Reject Cyclic Dependency

**Extends:** UC-15 Validate Task Dependencies at step 2 (a cycle is found)

**Preconditions**
- A proposed prerequisite would create a directed cycle in the event's task graph.

**Success Postconditions**
- The proposed change is rejected and the task graph is unchanged.
- The Dispatcher is informed which tasks form the cycle.

**Failure Postconditions**
- Not applicable: this use case always ends with the change rejected.

**Main flow**
1. The system cancels the proposed dependency change.
2. The system displays a message that the change would create a cycle and names the tasks in the cycle.
3. The system returns control to the base use case.

**Extensions**

(none)

---

## UC-29 Handle Reservation Failure

**Extends:** UC-16 Reserve Resource Package at step 4 (a resource is not available)

**Preconditions**
- During the reservation transaction, at least one selected resource is not available: reserved by another Dispatcher, Faulty / In Maintenance, Unavailable, or a Field Commander already reserved for another task.

**Success Postconditions**
- The transaction is rolled back and no resource is reserved.
- The task remains Ready.
- The Dispatcher is informed and the Dispatcher's screen shows the current state.

**Failure Postconditions**
- Not applicable: this use case always ends with the reservation cancelled.

**Main flow**
1. The system rolls back the whole transaction.
2. The system keeps the task in the Ready state.
3. The system displays a clear failure message naming the unavailable resources.
4. The system refreshes the Dispatcher's screen to the current state of the resources.

**Extensions**

(none)

---

## UC-30 Retry with Alternative Resource

**Extends:** UC-17 Auto-Allocate Resources at step 3 (a selected resource was taken by a concurrent allocation)

**Preconditions**
- A resource selected by automatic allocation was reserved at the same moment by another allocation.

**Success Postconditions**
- An alternative resource was selected and the whole package is reserved.

**Failure Postconditions**
- No resource is reserved and the task remains Ready.
- The Dispatcher is informed that no available alternative exists.

**Main flow**
1. The system rolls back the failed transaction.
2. The system selects, for the item that was taken, the next best available resource according to the same criterion.
3. The system retries the reservation automatically, without the Dispatcher repeating the request and without delaying the server for other users.
4. The reservation succeeds and control returns to step 4 of Auto-Allocate Resources.

**Extensions**

2.a No available alternative exists in the pool, or two alternative attempts have already failed.
1. The system displays a message that the allocation failed.
2. The task remains Ready.
3. The use case ends in failure.

3.a The alternative resource is also taken by another allocation.
1. The flow returns to step 1.

---

## UC-31 Confirm Cascading Cancellation

**Extends:** UC-19 Cancel Task at step 3 (non-final tasks depend on the task)

**Preconditions**
- At least one non-final task depends, directly or indirectly, on the task being cancelled.

**Success Postconditions**
- The Dispatcher confirmed, and the task and all its non-final dependent tasks are marked for cancellation.

**Failure Postconditions**
- The Dispatcher declined and no task is cancelled.

**Main flow**
1. The system finds all non-final tasks that depend on the task, directly or indirectly.
2. The system displays a message stating how many tasks will be cancelled and lists them.
3. The Dispatcher confirms.
4. The flow returns to step 6 of Cancel Task, which cancels these tasks together with the selected task and releases their resources.

**Extensions**

3.a The Dispatcher declines.
1. No task is cancelled.
2. Cancel Task ends.

---

## UC-32 Handle Settlement Rejection

**Extends:** UC-22 Process Billing Settlement at step 3 (the request is rejected or times out)

**Preconditions**
- The National Clearing & Settlement System rejected the settlement request or did not respond within the defined timeout.

**Success Postconditions**
- The event remains Open and no settlement is recorded.
- The rejection is recorded in the audit log.
- The Dispatcher is alerted with the reason.

**Failure Postconditions**
- Not applicable: this use case always ends with the event left Open.

**Main flow**
1. The system records the rejection and its reason in the audit log.
2. The system keeps the event in the Open state.
3. The system alerts the Dispatcher with the rejection reason.
4. The use case ends, and the Dispatcher can try to close the event again later.

**Extensions**

(none)
