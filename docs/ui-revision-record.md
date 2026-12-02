# UI revision record evidence

## Case 1: Primary navigation and dashboard

Initial GenAI-oriented structure used a set of independent windows and modal
menus. That made the staff user lose context whenever they moved between room,
guest and booking work.

The final interface uses one `MainFrame`, a persistent sidebar and a
`CardLayout` workspace. `DashboardPanel` summarizes occupancy, active
bookings, revenue and room inventory while keeping navigation visible.

Checkable code: `MainFrame`, `CardLayout`, `DashboardPanel`.

## Case 2: New booking workflow

The first form-oriented proposal placed guest search, dates and room selection
on one dense screen. A returning guest could not be found before the room
availability rules were evaluated, and the form exposed details that were not
needed to start a reservation.

The final `BookingDialog` separates the task into two steps:

1. Search and select an existing guest.
2. Choose stay dates and room type, query available rooms, then create the
   reservation.

This follows the front-desk workflow and keeps room conflicts in
`BookingService` rather than the dialog.
