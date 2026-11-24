# US03 - Update household profile

These are Katalon Studio 11 / Cucumber UI tests. They follow the existing
repository layout: Gherkin in `Include/features`, Groovy steps in
`Include/scripts/groovy`, plus a runnable Katalon test case.

## Scope and requirements

The project description requires household profile editing (serving sizes,
dietary restrictions and excluded ingredients), local data ownership, and BDD
acceptance tests driving the interface. It does not list numbered US03 acceptance
criteria. No AC numbers have been invented here.

The tests additionally cover the implemented item-by-item allergy/ingredient
controls and the later profile-name editing fix. Profile switching, creation
and deletion have their own stories and are not implemented by these tests.

## Run

1. Start a version of SmartPantry that includes US03 and the profile-name fix:
   `yarn install --frozen-lockfile`, then `yarn dev` in the application repo.
2. Confirm the app is available at `http://localhost:5173`. If Vite selects a
   different port, stop the other server or set the JVM system property
   `smartpantry.baseUrl` to the address to test.
3. Refresh the Katalon project (right-click the project > Refresh / F5).
4. Open `Test Cases/US03/Run Update Profile`, and run with Chrome.
5. Review Pass/Fail outcomes in Katalon's execution log and BDD report.

Each scenario opens a separate browser, seeds two known households and uses a
390 x 844 viewport. All actual profile edits go through the UI. Persisted data
is also checked to detect changes made before Save, lost updates, or mutations
to unrelated households. The browser is closed after each scenario, even if it
fails. The tests do not use or clear the user's regular browser session.

The `@ProfileName` scenarios require the later name-editing fix. They must fail,
not silently skip, on an older application without the `profileName` input.
Gherkin examples trim padding around table cells, so the whitespace-only case
is a separate explicit step.

## Coverage

- Open Update Profile from the active profile page; check loaded values.
- Save every supported serving count (1, 2, 4, 6) and lifestyle.
- Add/remove individual allergies and excluded ingredients; button and Enter.
- Trim list entries; ignore empty and exact duplicate entries.
- Save empty lists and show None on the profile page.
- Save a combined edit, show confirmation, refresh and reopen the editor.
- Preserve profile identity, creation time, active selection and other profiles.
- Edit an inactive household without modifying or activating the current one.
- Cancel changes without saving or retaining list mutations.
- Show a storage error, keep persisted data intact, and allow a retry.
- Handle a nonexistent profile without changing saved households.
- Save/normalize/clear a profile name, persist it, and cancel a rename.

## Validation limits

Static validation is separate from running the browser suite. Passing Groovy
compilation / Gherkin parsing does not establish a passing Katalon execution.
Record actual Katalon execution results before approving the test PR.
