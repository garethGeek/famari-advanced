# Port report: HR + ZKTeco (hr-module)

## Endpoints (/api/v1/hr; permissions identified)
- Employees: GET /employees — HRController@employees; GET /stats; GET /lookup (active, id/full name/employee no.); GET /departments; GET /next-number — @getNextEmployeeNumber; GET /{id} — @showEmployee/@editEmployee; GET /{id}/attendance-summary — Employee::getAttendanceSummary; POST — @storeEmployee; PUT /{id} — @updateEmployee; DELETE /{id} — @destroyEmployee
- Attendance: GET /attendance — @attendance; GET /stats — @attendanceStats; GET /export — @exportAttendance; GET /{id} — @editAttendance; POST — @storeAttendance; PUT /{id} — @updateAttendance; DELETE /{id} — @destroyAttendance
- Payroll: GET /payroll — @payroll; GET /stats; POST /preview; POST — @storePayroll; GET /{payrollNumber}; POST /{payrollNumber}/process, /cancel; DELETE /{payrollNumber} (new; PHP payroll was a placeholder)
- Payslips: GET /payslips, GET /payslips/{id} (new, from Payslip model)
- ZKTeco (/zkteco-devices): GET, GET /{id}, GET /{id}/detail — index/edit/show; GET /{id}/attendance — getAttendanceData; POST, PUT /{id}, DELETE /{id}, POST /{id}/toggle-status; POST /{id}/test-connection; GET /{id}/real-time-status; GET /{id}/info; GET /status, /statistics, /health; GET /sync-status; POST /{id}/sync-attendance (alias /{id}/sync); POST /sync-all; POST /{id}/clear-attendance; GET /{id}/employees; POST /{id}/add-employee; POST /{id}/sync-users; POST /{id}/import-users; POST /employees/{employeeId}/generate-credentials

## Screens (/hr redirects to /hr/employees)
- /hr/employees, /new, /:id/edit, /:id (credentials, attendance summary)
- /hr/attendance (stats refresh 5 min, filters, CSV export), /new, /:id/edit
- /hr/payroll (run detail dialog: process/cancel/delete), /hr/payroll/new (employee selection, preview)
- /hr/zkteco (settings/zkteco/index + hr/zkteco/index merged: stats, health, device cards, sync log, date-range sync, manage users), /new, /:id/edit, /:id, /:id/attendance

## Pending
- Payslip screen: no PHP view (API only).
- Payslip PDF and sending: columns exist, PHP never implemented.
- Posting payroll to accounting: journal_entry_id kept as plain id (hr-module cannot depend on accounting).
- ZK protocol not tested on a real device.

## Differences from PHP
- ZKTeco: PHP protocol was simulated/broken; real ZK TCP protocol implemented (timeouts, one session per device, 502 on failure). Status via TCP connect + handshake (not ICMP ping).
- Attendance sync honors date range (PHP ignored it); matches device users by biometricId, then employee number, then id; punch codes 0/3/4 in, 1/2/5 out; existing days updated; counts returned.
- Clear attendance clears the device log, keeps local records (PHP deleted DB rows using the wrong column).
- Import users updates matching employees only, returns unmatched (PHP created incomplete employees); card numbers padded to 10 digits.
- Push users reuses device slots; aborts on lost connection; last-sync set only after confirmed write.
- Devices: serialNumber required (NOT NULL); description -> notes; "maintenance" status dropped; device code rename re-links attendance; delete by device code (PHP used id); counts use check-in/out (attendance_time/type columns do not exist).
- Payroll (PHP placeholder): basic = salary for REGULAR runs; overtime = overtime minutes / 60 x hourly rate; MoneyUtil totals; zero gross / negative net rejected; overlapping runs rejected; PAY-yyyyMM-NNNN runs, PS-yyyyMM-NNNNN payslips.
- Employees: "On Leave" card -> Departments count; address/emergency contact/manager/photo dropped (no columns); delete blocked with payroll, otherwise attendance deleted too.
- Attendance: manual entries compute totals and record creator; form suggests status with PHP's 08:30 rule, server uses 09:00; CSV built client-side.
- Scheduled sync app.zkteco.sync-cron new, off by default.

## Entity / repository changes
- PayrollEntry rewritten (run number, type, period, pay breakdown, status, notes, processedAt; unique payroll number + employee). Payslip rewritten (unique entry, payslip number). PHP tables had no business columns.
- New enums PayrollStatus, PayrollType, DeviceConnectionStatus.
- Repository additions (device counts, renameDeviceId, overtime sums, biometric queries, run summaries).
- Employee, Attendance, ZktecoDevice entities unchanged. Local HrPaging, ZkConnectionException.

## Build
- Backend compile hr-module: OK. Frontend build: OK.

## Integrator notes
- Optional app.zkteco.*: connect-timeout-ms 5000, read-timeout-ms 10000, comm-key 0, device-lock-wait-ms 60000, sync-cron "-" (off), sync-default-days 30.
- Server needs TCP access to devices (port 4370).
- Settings > Integrations could link to /hr/zkteco.
- Permission choices: hr.approve (process/cancel payroll), settings.edit (device config, clear log), hr.edit (device data exchange).
- Scheduled sync audit rows have no user.
