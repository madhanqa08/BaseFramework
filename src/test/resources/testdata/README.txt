This directory contains Excel test data files (.xlsx).

Files expected:
- login_testcases.xlsx   → sheet: LoginSheet   | columns: TC ID	Module	Sub-Module	Test Case Title	Pre-Condition	Test Steps	Test Data	Expected Result	Actual Result	Status	Priority	Automation Notes	Label
- search_testcases.xlsx  → sheet: SearchSheet  | columns: TC ID	Module	Sub-Module	Test Case Title	Pre-Condition	Test Steps	Test Data	Expected Result	Actual Result	Status	Priority	Automation Notes	Label
- checkout_testcases.xlsx → sheet: CheckoutSheet | columns: TC ID	Module	Sub-Module	Test Case Title	Pre-Condition	Test Steps	Test Data	Expected Result	Actual Result	Status	Priority	Automation Notes	Label

JSON test data files:
- login_data.json        → array of { username, password, expected }
- search_data.json       → array of { query, expectedMinResults }

Row 0 in every Excel sheet is treated as a HEADER row and skipped by ExcelDataProvider.
All subsequent rows are test data rows.

Create these files before running data-driven tests.
