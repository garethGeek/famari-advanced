# Entity map (generated from the PHP MySQL schema)

Every PHP table (except Laravel system tables) has a JPA entity. Column names are kept the same as in MySQL.
Changes from the PHP schema:
- created_at / updated_at come from BaseEntity, which also adds created_by / updated_by (email of the user who made the change).
- Old foreign-key columns named created_by were renamed: created_by_user_id (-> users) or created_by_employee_id (-> employees).
- MySQL JSON columns are stored as TEXT holding JSON (read/write with JsonUtil).
- ENUM columns are Java enums stored as text in UPPER_CASE (e.g. 'in_use' -> IN_USE).
- users, roles, permissions and audit_logs are hand-written in uaa-module.

## Enums

| Column | Java enum | Values |
|---|---|---|
| attendances.status | com.famari.hr.enums.attendance.AttendanceStatus | PRESENT, ABSENT, LATE, EARLY_DEPARTURE, HALF_DAY, OVERTIME |
| customers.type | com.famari.customer.enums.customer.CustomerType | INDIVIDUAL, COMPANY, GOVERNMENT, NGO |
| customers.status | com.famari.customer.enums.customer.CustomerStatus | ACTIVE, INACTIVE |
| orders.status | com.famari.customer.enums.order.CustomerOrderStatus | PENDING, CONFIRMED, IN_PROGRESS, COMPLETED, CANCELLED |
| suppliers.status | com.famari.inventory.enums.supplier.SupplierStatus | ACTIVE, INACTIVE |
| stock_movements.type | com.famari.inventory.enums.movement.StockMovementType | IN, OUT, ADJUSTMENT |
| vehicles.fuel_type | com.famari.fleet.enums.vehicle.VehicleFuelType | PETROL, DIESEL, ELECTRIC, HYBRID |
| vehicles.type | com.famari.fleet.enums.vehicle.VehicleType | TRUCK, VAN, CAR, TRAILER |
| vehicles.status | com.famari.fleet.enums.vehicle.VehicleStatus | AVAILABLE, IN_USE, MAINTENANCE, OUT_OF_SERVICE |
| drivers.status | com.famari.fleet.enums.driver.DriverStatus | ACTIVE, INACTIVE, SUSPENDED |
| trips.status | com.famari.trip.enums.trip.TripStatus | SCHEDULED, IN_PROGRESS, COMPLETED, CANCELLED |
| tracking_devices.status | com.famari.tracking.enums.device.TrackingDeviceStatus | ACTIVE, INACTIVE, MAINTENANCE |
| vehicle_trips.status | com.famari.tracking.enums.vehicletrip.VehicleTripStatus | ONGOING, COMPLETED, INCOMPLETE |
| fuel_sensors.status | com.famari.tracking.enums.fuelsensor.FuelSensorStatus | ACTIVE, INACTIVE, CALIBRATION_NEEDED |
| maintenance_schedules.priority | com.famari.workshop.enums.schedule.MaintenanceSchedulePriority | NORMAL, HIGH, URGENT |
| maintenance_schedules.status | com.famari.workshop.enums.schedule.MaintenanceScheduleStatus | SCHEDULED, IN_PROGRESS, COMPLETED, CANCELLED |
| maintenance_requests.priority | com.famari.workshop.enums.request.MaintenanceRequestPriority | LOW, MEDIUM, HIGH, URGENT |
| maintenance_requests.maintenance_type | com.famari.workshop.enums.request.MaintenanceRequestMaintenanceType | PREVENTIVE, CORRECTIVE, EMERGENCY, ROUTINE |
| maintenance_requests.status | com.famari.workshop.enums.request.MaintenanceRequestStatus | PENDING, INSPECTING, PARTS_REQUESTED, APPROVED, IN_PROGRESS, COMPLETED, CANCELLED |
| maintenance_spare_part_requests.status | com.famari.workshop.enums.request.MaintenanceSparePartRequestStatus | REQUESTED, APPROVED, REJECTED, ORDERED, RECEIVED, USED |
| spare_parts.status | com.famari.workshop.enums.sparepart.SparePartStatus | ACTIVE, DISCONTINUED, OBSOLETE |
| purchase_orders.status | com.famari.workshop.enums.purchaseorder.PurchaseOrderStatus | PENDING, APPROVED, ORDERED, RECEIVED, CANCELLED |
| job_cards.priority | com.famari.workshop.enums.jobcard.JobCardPriority | LOW, MEDIUM, HIGH, URGENT |
| job_cards.status | com.famari.workshop.enums.jobcard.JobCardStatus | CREATED, ON_HOLD, IN_PROGRESS, COMPLETED, CANCELLED |
| requisition_lists.status | com.famari.workshop.enums.requisition.RequisitionListStatus | DRAFT, SUBMITTED, MANAGER_PENDING, MANAGER_REJECTED, HEAD_PENDING, HEAD_REJECTED, APPROVED, COMPLETED |
| requisition_list_items.status | com.famari.workshop.enums.requisition.RequisitionListItemStatus | PENDING, APPROVED, REJECTED, FULFILLED |
| chart_of_accounts.account_type | com.famari.accounting.enums.account.ChartOfAccountAccountType | ASSET, LIABILITY, EQUITY, REVENUE, EXPENSE |
| chart_of_accounts.account_subtype | com.famari.accounting.enums.account.ChartOfAccountAccountSubtype | CURRENT_ASSET, FIXED_ASSET, CURRENT_LIABILITY, LONG_TERM_LIABILITY, EQUITY, OPERATING_REVENUE, OTHER_REVENUE, OPERATING_EXPENSE, OTHER_EXPENSE, COST_OF_GOODS_SOLD |
| journal_entries.status | com.famari.accounting.enums.journal.JournalEntryStatus | DRAFT, POSTED, REVERSED |
| bank_accounts.account_type | com.famari.accounting.enums.bank.BankAccountAccountType | SAVINGS, CURRENT, FIXED_DEPOSIT, LOAN |
| bank_transactions.transaction_type | com.famari.accounting.enums.bank.BankTransactionTransactionType | DEPOSIT, WITHDRAWAL, TRANSFER_IN, TRANSFER_OUT |
| bank_reconciliations.status | com.famari.accounting.enums.bank.BankReconciliationStatus | DRAFT, COMPLETED, APPROVED |
| fixed_assets.depreciation_method | com.famari.accounting.enums.asset.FixedAssetDepreciationMethod | STRAIGHT_LINE, REDUCING_BALANCE, SUM_OF_YEARS |
| fixed_assets.condition | com.famari.accounting.enums.asset.FixedAssetCondition | EXCELLENT, GOOD, FAIR, POOR, DISPOSED |
| budgets.status | com.famari.accounting.enums.budget.BudgetStatus | DRAFT, ACTIVE, CLOSED |
| tax_configurations.tax_type | com.famari.accounting.enums.tax.TaxConfigurationTaxType | SALES_TAX, INCOME_TAX, WITHHOLDING_TAX, VAT, PAYE, OTHER |
| tax_transactions.transaction_type | com.famari.accounting.enums.tax.TaxTransactionTransactionType | CHARGE, PAYMENT, REFUND, ADJUSTMENT |
| supplier_bills.status | com.famari.accounting.enums.payable.SupplierBillStatus | DRAFT, PENDING, APPROVED, PAID, OVERDUE, CANCELLED |
| supplier_payments.payment_method | com.famari.accounting.enums.payable.SupplierPaymentPaymentMethod | CASH, BANK_TRANSFER, CHEQUE, CARD |
| customer_invoices.status | com.famari.accounting.enums.receivable.CustomerInvoiceStatus | DRAFT, PENDING, PARTIAL, PAID, OVERDUE, CANCELLED |
| customer_payments.payment_method | com.famari.accounting.enums.receivable.CustomerPaymentPaymentMethod | CASH, BANK_TRANSFER, CHEQUE, CARD, MOBILE_MONEY |
| expenses.payment_method | com.famari.finance.enums.expense.ExpensePaymentMethod | CASH, CARD, BANK_TRANSFER, CHECK |
| revenues.category | com.famari.finance.enums.revenue.RevenueCategory | FREIGHT, LOGISTICS, STORAGE, FUEL_SURCHARGE, HANDLING, OTHER |
| revenues.payment_status | com.famari.finance.enums.revenue.RevenuePaymentStatus | PENDING, RECEIVED, PARTIAL, OVERDUE |
| income.category | com.famari.finance.enums.income.IncomeCategory | FREIGHT_SERVICES, LOGISTICS_SERVICES, STORAGE_WAREHOUSING, FUEL_SURCHARGE, HANDLING_CHARGES, INSURANCE_SERVICES, CONSULTING_SERVICES, MAINTENANCE_SERVICES, RENTAL_INCOME, COMMISSION, INTEREST_INCOME, OTHER_INCOME |
| income.income_type | com.famari.finance.enums.income.IncomeIncomeType | RECURRING, ONE_TIME, CONTRACT_BASED |
| income.payment_status | com.famari.finance.enums.income.IncomePaymentStatus | PENDING, RECEIVED, PARTIAL, OVERDUE, CANCELLED |
| income.frequency | com.famari.finance.enums.income.IncomeFrequency | DAILY, WEEKLY, MONTHLY, QUARTERLY, ANNUALLY, ONE_TIME |
| cash_receipts.payment_method | com.famari.finance.enums.cashreceipt.CashReceiptPaymentMethod | CASH, BANK_TRANSFER, MOBILE_MONEY, CHECK |
| cash_receipts.status | com.famari.finance.enums.cashreceipt.CashReceiptStatus | PENDING, CONFIRMED, CANCELLED |

## Entities

### Employee — `employees`
- Module: `hr-module`, entity `com.famari.hr.entity.employee.Employee`, repository `com.famari.hr.repository.employee.EmployeeRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - employeeNumber: String (required)
  - cardNumber: String
  - devicePassword: String
  - biometricId: Integer
  - biometricEnrolled: Boolean (required) default false
  - lastDeviceSync: LocalDateTime
  - deviceAccess: String
  - firstName: String (required)
  - lastName: String (required)
  - email: String (required)
  - phone: String
  - department: String
  - position: String
  - hireDate: LocalDate (required)
  - basicSalary: BigDecimal (required) default new BigDecimal("0.00")
  - hourlyRate: BigDecimal
  - bankAccountNumber: String
  - taxId: String
  - isActive: Boolean (required) default true

### Attendance — `attendances`
- Module: `hr-module`, entity `com.famari.hr.entity.attendance.Attendance`, repository `com.famari.hr.repository.attendance.AttendanceRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - employee: Employee (FK employee_id -> employees, ON DELETE CASCADE)
  - employeeNumber: String
  - attendanceDate: LocalDate (required)
  - checkInTime: LocalTime
  - checkOutTime: LocalTime
  - totalHours: Integer (required) default 0
  - overtimeHours: Integer (required) default 0
  - status: AttendanceStatus default AttendanceStatus.PRESENT
  - remarks: String
  - notes: String
  - deviceId: String
  - deviceSerial: String
  - isManualEntry: Boolean (required) default false
  - createdByUser: User (FK created_by_user_id -> users, ON DELETE SET NULL)

### PayrollEntry — `payroll_entries`
- Module: `hr-module`, entity `com.famari.hr.entity.payroll.PayrollEntry`, repository `com.famari.hr.repository.payroll.PayrollEntryRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):


### Payslip — `payslips`
- Module: `hr-module`, entity `com.famari.hr.entity.payroll.Payslip`, repository `com.famari.hr.repository.payroll.PayslipRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):


### ZktecoDevice — `zkteco_devices`
- Module: `hr-module`, entity `com.famari.hr.entity.zkteco.ZktecoDevice`, repository `com.famari.hr.repository.zkteco.ZktecoDeviceRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - name: String (required)
  - deviceId: String (required)
  - serialNumber: String (required)
  - ipAddress: String (required)
  - port: Integer (required) default 4370
  - location: String
  - model: String
  - isActive: Boolean (required) default true
  - lastSyncAt: LocalDateTime
  - lastSync: LocalDateTime
  - syncSettings: String
  - notes: String

### Customer — `customers`
- Module: `customer-module`, entity `com.famari.customer.entity.customer.Customer`, repository `com.famari.customer.repository.customer.CustomerRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - name: String (required)
  - email: String
  - phone: String
  - address: String
  - type: CustomerType (required) default CustomerType.INDIVIDUAL
  - notes: String
  - status: CustomerStatus (required) default CustomerStatus.ACTIVE
  - city: String
  - postalCode: String
  - country: String (required) default "Tanzania"

### CustomerOrder — `orders`
- Module: `customer-module`, entity `com.famari.customer.entity.order.CustomerOrder`, repository `com.famari.customer.repository.order.CustomerOrderRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - orderNumber: String (required)
  - customer: Customer (FK customer_id -> customers, ON DELETE CASCADE)
  - pickupAddress: String (required)
  - deliveryAddress: String (required)
  - pickupDate: LocalDateTime (required)
  - deliveryDate: LocalDateTime
  - weight: BigDecimal
  - cargoDescription: String
  - amount: BigDecimal (required)
  - status: CustomerOrderStatus (required) default CustomerOrderStatus.PENDING
  - notes: String

### InventoryItem — `inventory_items`
- Module: `inventory-module`, entity `com.famari.inventory.entity.item.InventoryItem`, repository `com.famari.inventory.repository.item.InventoryItemRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - name: String (required)
  - sku: String (required)
  - description: String
  - category: String
  - quantityInStock: Integer (required) default 0
  - minimumStockLevel: Integer (required) default 0
  - unitPrice: BigDecimal
  - unitOfMeasure: String
  - location: String
  - status: String (required) default "active"

### Supplier — `suppliers`
- Module: `inventory-module`, entity `com.famari.inventory.entity.supplier.Supplier`, repository `com.famari.inventory.repository.supplier.SupplierRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - name: String (required)
  - contactPerson: String
  - email: String
  - phone: String
  - address: String
  - taxNumber: String
  - status: SupplierStatus (required) default SupplierStatus.ACTIVE

### StockMovement — `stock_movements`
- Module: `inventory-module`, entity `com.famari.inventory.entity.movement.StockMovement`, repository `com.famari.inventory.repository.movement.StockMovementRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - inventoryItem: InventoryItem (FK inventory_item_id -> inventory_items, ON DELETE CASCADE)
  - type: StockMovementType (required)
  - quantity: Integer (required)
  - reference: String
  - notes: String
  - unitCost: BigDecimal

### Vehicle — `vehicles`
- Module: `fleet-module`, entity `com.famari.fleet.entity.vehicle.Vehicle`, repository `com.famari.fleet.repository.vehicle.VehicleRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - make: String (required)
  - model: String (required)
  - year: Integer (required)
  - registrationNumber: String (required)
  - chassisNumber: String (required)
  - fuelType: VehicleFuelType (required)
  - type: VehicleType (required)
  - capacity: BigDecimal
  - status: VehicleStatus (required) default VehicleStatus.AVAILABLE
  - currentMileage: BigDecimal (required) default new BigDecimal("0.00")
  - color: String
  - engineNumber: String
  - purchasePrice: BigDecimal
  - purchaseDate: LocalDate
  - insuranceProvider: String
  - insurancePolicyNumber: String
  - insuranceExpiry: LocalDate
  - registrationExpiry: LocalDate
  - fitnessExpiry: LocalDate
  - notes: String

### Driver — `drivers`
- Module: `fleet-module`, entity `com.famari.fleet.entity.driver.Driver`, repository `com.famari.fleet.repository.driver.DriverRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - employee: Employee (FK employee_id -> employees, ON DELETE SET NULL)
  - licenseNumber: String (required)
  - firstName: String (required)
  - lastName: String (required)
  - phone: String
  - email: String
  - licenseExpiry: LocalDate (required)
  - status: DriverStatus (required) default DriverStatus.ACTIVE

### Trip — `trips`
- Module: `trip-module`, entity `com.famari.trip.entity.trip.Trip`, repository `com.famari.trip.repository.trip.TripRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - vehicle: Vehicle (FK vehicle_id -> vehicles, ON DELETE CASCADE)
  - driver: Driver (FK driver_id -> drivers, ON DELETE CASCADE)
  - customer: Customer (FK customer_id -> customers, ON DELETE CASCADE)
  - origin: String (required)
  - destination: String (required)
  - departureTime: LocalDateTime (required)
  - arrivalTime: LocalDateTime
  - distance: BigDecimal
  - fuelCost: BigDecimal
  - totalCost: BigDecimal
  - status: TripStatus (required) default TripStatus.SCHEDULED
  - notes: String

### FuelRecord — `fuel_records`
- Module: `fuel-module`, entity `com.famari.fuel.entity.record.FuelRecord`, repository `com.famari.fuel.repository.record.FuelRecordRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - vehicle: Vehicle (FK vehicle_id -> vehicles, ON DELETE CASCADE)
  - driver: Driver (FK driver_id -> drivers, ON DELETE SET NULL)
  - fuelType: String (required) default "diesel"
  - fuelDate: LocalDate (required)
  - liters: Integer (required)
  - pricePerLiter: Integer (required)
  - totalCost: Integer (required)
  - odometerReading: Integer
  - fuelStation: String
  - notes: String

### FuelStation — `fuel_stations`
- Module: `fuel-module`, entity `com.famari.fuel.entity.station.FuelStation`, repository `com.famari.fuel.repository.station.FuelStationRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - name: String (required)
  - brand: String
  - address: String (required)
  - city: String (required)
  - state: String
  - postalCode: String
  - phone: String
  - latitude: BigDecimal
  - longitude: BigDecimal
  - isActive: Boolean (required) default true
  - currentDieselPrice: BigDecimal
  - currentPetrolPrice: BigDecimal
  - services: String
  - notes: String

### TrackingDevice — `tracking_devices`
- Module: `tracking-module`, entity `com.famari.tracking.entity.device.TrackingDevice`, repository `com.famari.tracking.repository.device.TrackingDeviceRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - deviceId: String (required)
  - deviceType: String (required) default "teltonika"
  - deviceModel: String
  - simCardNumber: String
  - phoneNumber: String
  - vehicle: Vehicle (FK vehicle_id -> vehicles, ON DELETE SET NULL)
  - status: TrackingDeviceStatus (required) default TrackingDeviceStatus.ACTIVE
  - configuration: String
  - lastCommunication: LocalDateTime
  - lastLatitude: BigDecimal
  - lastLongitude: BigDecimal
  - lastSpeed: Integer
  - lastAddress: String
  - isOnline: Boolean (required) default false
  - notes: String

### GpsData — `gps_data`
- Module: `tracking-module`, entity `com.famari.tracking.entity.gps.GpsData`, repository `com.famari.tracking.repository.gps.GpsDataRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - trackingDevice: TrackingDevice (FK tracking_device_id -> tracking_devices, ON DELETE CASCADE)
  - vehicle: Vehicle (FK vehicle_id -> vehicles, ON DELETE CASCADE)
  - latitude: BigDecimal (required)
  - longitude: BigDecimal (required)
  - speed: Integer (required) default 0
  - heading: Integer
  - altitude: Integer
  - satellites: Integer
  - hdop: BigDecimal
  - validFix: Boolean (required) default true
  - address: String
  - gpsTime: LocalDateTime (required) default LocalDateTime.now()
  - rawData: String
  - odometer: BigDecimal
  - fuelLevel: BigDecimal
  - fuelConsumed: BigDecimal
  - engineHours: Integer
  - ignition: Boolean
  - ioData: String

### VehicleTrip — `vehicle_trips`
- Module: `tracking-module`, entity `com.famari.tracking.entity.vehicletrip.VehicleTrip`, repository `com.famari.tracking.repository.vehicletrip.VehicleTripRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - vehicle: Vehicle (FK vehicle_id -> vehicles, ON DELETE CASCADE)
  - trackingDevice: TrackingDevice (FK tracking_device_id -> tracking_devices, ON DELETE SET NULL)
  - driver: Employee (FK driver_id -> employees, ON DELETE SET NULL)
  - startTime: LocalDateTime (required) default LocalDateTime.now()
  - endTime: LocalDateTime
  - startLatitude: BigDecimal
  - startLongitude: BigDecimal
  - startAddress: String
  - endLatitude: BigDecimal
  - endLongitude: BigDecimal
  - endAddress: String
  - distanceKm: BigDecimal (required) default new BigDecimal("0.00")
  - durationMinutes: Integer (required) default 0
  - maxSpeed: Integer (required) default 0
  - avgSpeed: Integer (required) default 0
  - fuelStart: BigDecimal
  - fuelEnd: BigDecimal
  - fuelConsumed: BigDecimal
  - fuelEfficiency: BigDecimal
  - idleTimeMinutes: Integer (required) default 0
  - engineHours: Integer (required) default 0
  - status: VehicleTripStatus (required) default VehicleTripStatus.ONGOING
  - routePoints: String
  - notes: String

### FuelSensor — `fuel_sensors`
- Module: `tracking-module`, entity `com.famari.tracking.entity.fuelsensor.FuelSensor`, repository `com.famari.tracking.repository.fuelsensor.FuelSensorRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - vehicle: Vehicle (FK vehicle_id -> vehicles, ON DELETE CASCADE)
  - trackingDevice: TrackingDevice (FK tracking_device_id -> tracking_devices, ON DELETE CASCADE)
  - sensorId: String (required)
  - sensorType: String (required) default "analog"
  - inputNumber: Integer
  - tankCapacity: BigDecimal (required)
  - minVoltage: BigDecimal (required) default new BigDecimal("0.000")
  - maxVoltage: BigDecimal (required) default new BigDecimal("5.000")
  - calibrationTable: String
  - currentLevel: BigDecimal
  - currentLiters: BigDecimal
  - lastReading: LocalDateTime
  - status: FuelSensorStatus (required) default FuelSensorStatus.ACTIVE
  - notes: String

### MaintenanceRecord — `maintenance_records`
- Module: `workshop-module`, entity `com.famari.workshop.entity.maintenance.MaintenanceRecord`, repository `com.famari.workshop.repository.maintenance.MaintenanceRecordRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - vehicle: Vehicle (FK vehicle_id -> vehicles, ON DELETE CASCADE)
  - type: String (required)
  - description: String (required)
  - serviceDate: LocalDate (required)
  - cost: BigDecimal (required)
  - serviceProvider: String
  - mileage: Integer
  - nextServiceDate: LocalDate

### MaintenanceSchedule — `maintenance_schedules`
- Module: `workshop-module`, entity `com.famari.workshop.entity.schedule.MaintenanceSchedule`, repository `com.famari.workshop.repository.schedule.MaintenanceScheduleRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - vehicle: Vehicle (FK vehicle_id -> vehicles, ON DELETE CASCADE)
  - scheduleType: String (required)
  - scheduledDate: LocalDateTime (required)
  - nextServiceDate: LocalDateTime
  - description: String
  - estimatedHours: BigDecimal
  - assignedTo: String
  - priority: MaintenanceSchedulePriority (required) default MaintenanceSchedulePriority.NORMAL
  - status: MaintenanceScheduleStatus (required) default MaintenanceScheduleStatus.SCHEDULED

### MaintenanceRequest — `maintenance_requests`
- Module: `workshop-module`, entity `com.famari.workshop.entity.request.MaintenanceRequest`, repository `com.famari.workshop.repository.request.MaintenanceRequestRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - vehicle: Vehicle (FK vehicle_id -> vehicles, ON DELETE CASCADE)
  - requestedBy: String (required)
  - assignedTo: Employee (FK assigned_to -> employees, ON DELETE SET NULL)
  - title: String (required)
  - description: String (required)
  - priority: MaintenanceRequestPriority (required) default MaintenanceRequestPriority.MEDIUM
  - maintenanceType: MaintenanceRequestMaintenanceType (required) default MaintenanceRequestMaintenanceType.ROUTINE
  - status: MaintenanceRequestStatus (required) default MaintenanceRequestStatus.PENDING
  - requestedDate: LocalDateTime (required) default LocalDateTime.now()
  - scheduledDate: LocalDateTime
  - estimatedHours: BigDecimal
  - notes: String
  - startedDate: LocalDateTime
  - completedDate: LocalDateTime
  - initialDiagnosis: String
  - finalReport: String
  - estimatedCost: BigDecimal
  - actualCost: BigDecimal
  - currentMileage: Integer
  - sparePartRequests: List<MaintenanceSparePartRequest> (read-only, mappedBy)

### MaintenanceSparePartRequest — `maintenance_spare_part_requests`
- Module: `workshop-module`, entity `com.famari.workshop.entity.request.MaintenanceSparePartRequest`, repository `com.famari.workshop.repository.request.MaintenanceSparePartRequestRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - maintenanceRequest: MaintenanceRequest (FK maintenance_request_id -> maintenance_requests, ON DELETE CASCADE)
  - sparePart: SparePart (FK spare_part_id -> spare_parts, ON DELETE CASCADE)
  - quantityRequested: Integer (required)
  - quantityApproved: Integer
  - quantityUsed: Integer
  - status: MaintenanceSparePartRequestStatus (required) default MaintenanceSparePartRequestStatus.REQUESTED
  - justification: String
  - estimatedCost: BigDecimal
  - actualCost: BigDecimal
  - requestedDate: LocalDateTime (required) default LocalDateTime.now()
  - approvedDate: LocalDateTime
  - approvedBy: Employee (FK approved_by -> employees, ON DELETE SET NULL)
  - approvalNotes: String

### SparePart — `spare_parts`
- Module: `workshop-module`, entity `com.famari.workshop.entity.sparepart.SparePart`, repository `com.famari.workshop.repository.sparepart.SparePartRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - partNumber: String (required)
  - name: String (required)
  - description: String
  - category: String (required)
  - brand: String
  - modelCompatibility: String
  - unitCost: BigDecimal (required)
  - stockQuantity: Integer (required) default 0
  - minimumStock: Integer (required) default 1
  - supplier: String
  - location: String
  - status: SparePartStatus (required) default SparePartStatus.ACTIVE

### PurchaseOrder — `purchase_orders`
- Module: `workshop-module`, entity `com.famari.workshop.entity.purchaseorder.PurchaseOrder`, repository `com.famari.workshop.repository.purchaseorder.PurchaseOrderRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - poNumber: String (required)
  - createdByEmployee: Employee (FK created_by_employee_id -> employees)
  - status: PurchaseOrderStatus (required) default PurchaseOrderStatus.PENDING
  - totalAmount: BigDecimal (required) default new BigDecimal("0.00")
  - supplierName: String
  - supplierContact: String
  - notes: String
  - orderedAt: LocalDateTime
  - receivedAt: LocalDateTime
  - items: List<PurchaseOrderSparePart> (owned, cascade ALL)

### PurchaseOrderSparePart — `purchase_order_spare_parts`
- Module: `workshop-module`, entity `com.famari.workshop.entity.purchaseorder.PurchaseOrderSparePart`, repository `com.famari.workshop.repository.purchaseorder.PurchaseOrderSparePartRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - purchaseOrder: PurchaseOrder (FK purchase_order_id -> purchase_orders, ON DELETE CASCADE)
  - sparePart: SparePart (FK spare_part_id -> spare_parts, ON DELETE CASCADE)
  - quantity: Integer (required)
  - unitPrice: BigDecimal (required)
  - totalPrice: BigDecimal (required)

### JobCard — `job_cards`
- Module: `workshop-module`, entity `com.famari.workshop.entity.jobcard.JobCard`, repository `com.famari.workshop.repository.jobcard.JobCardRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - jobCardNumber: String (required)
  - vehicle: Vehicle (FK vehicle_id -> vehicles, ON DELETE CASCADE)
  - maintenanceRequest: MaintenanceRequest (FK maintenance_request_id -> maintenance_requests, ON DELETE SET NULL)
  - createdByUser: User (FK created_by_user_id -> users, ON DELETE CASCADE)
  - assignedTo: Employee (FK assigned_to -> employees, ON DELETE SET NULL)
  - title: String (required)
  - description: String (required)
  - priority: JobCardPriority (required) default JobCardPriority.MEDIUM
  - status: JobCardStatus (required) default JobCardStatus.CREATED
  - diagnosis: String
  - workSummary: String
  - estimatedCost: BigDecimal
  - actualCost: BigDecimal
  - estimatedHours: Integer
  - actualHours: Integer
  - startedAt: LocalDateTime
  - completedAt: LocalDateTime
  - currentMileage: Integer
  - notes: String
  - requisitions: List<RequisitionList> (read-only, mappedBy)

### RequisitionList — `requisition_lists`
- Module: `workshop-module`, entity `com.famari.workshop.entity.requisition.RequisitionList`, repository `com.famari.workshop.repository.requisition.RequisitionListRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - requisitionNumber: String (required)
  - jobCard: JobCard (FK job_card_id -> job_cards, ON DELETE CASCADE)
  - createdByUser: User (FK created_by_user_id -> users, ON DELETE CASCADE)
  - managerApprovedBy: User (FK manager_approved_by -> users, ON DELETE SET NULL)
  - headApprovedBy: User (FK head_approved_by -> users, ON DELETE SET NULL)
  - status: RequisitionListStatus (required) default RequisitionListStatus.DRAFT
  - totalAmount: BigDecimal (required) default new BigDecimal("0.00")
  - description: String
  - reason: String
  - managerRemarks: String
  - headRemarks: String
  - submittedAt: LocalDateTime
  - managerApprovedAt: LocalDateTime
  - managerRejectedAt: LocalDateTime
  - headApprovedAt: LocalDateTime
  - headRejectedAt: LocalDateTime
  - completedAt: LocalDateTime
  - items: List<RequisitionListItem> (owned, cascade ALL)

### RequisitionListItem — `requisition_list_items`
- Module: `workshop-module`, entity `com.famari.workshop.entity.requisition.RequisitionListItem`, repository `com.famari.workshop.repository.requisition.RequisitionListItemRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - requisitionList: RequisitionList (FK requisition_list_id -> requisition_lists, ON DELETE CASCADE)
  - itemName: String (required)
  - description: String
  - itemType: String (required)
  - inventoryItem: InventoryItem (FK inventory_item_id -> inventory_items, ON DELETE SET NULL)
  - quantity: Integer (required)
  - unit: String (required)
  - unitPrice: BigDecimal (required)
  - totalPrice: BigDecimal (required)
  - remarks: String
  - status: RequisitionListItemStatus (required) default RequisitionListItemStatus.PENDING

### ChartOfAccount — `chart_of_accounts`
- Module: `accounting-module`, entity `com.famari.accounting.entity.account.ChartOfAccount`, repository `com.famari.accounting.repository.account.ChartOfAccountRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - accountCode: String (required)
  - accountName: String (required)
  - accountType: ChartOfAccountAccountType (required)
  - accountSubtype: ChartOfAccountAccountSubtype (required)
  - parentAccount: ChartOfAccount (FK parent_account_id -> chart_of_accounts, ON DELETE SET NULL)
  - description: String
  - openingBalance: BigDecimal (required) default new BigDecimal("0.00")
  - currentBalance: BigDecimal (required) default new BigDecimal("0.00")
  - isActive: Boolean (required) default true
  - isSystemAccount: Boolean (required) default false
  - taxSettings: String

### JournalEntry — `journal_entries`
- Module: `accounting-module`, entity `com.famari.accounting.entity.journal.JournalEntry`, repository `com.famari.accounting.repository.journal.JournalEntryRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - journalNumber: String (required)
  - transactionDate: LocalDate (required)
  - referenceType: String
  - referenceId: Long
  - description: String (required)
  - totalDebit: BigDecimal (required)
  - totalCredit: BigDecimal (required)
  - status: JournalEntryStatus (required) default JournalEntryStatus.DRAFT
  - createdByUser: User (FK created_by_user_id -> users)
  - approvedBy: User (FK approved_by -> users)
  - approvedAt: LocalDateTime
  - reversedBy: User (FK reversed_by -> users)
  - reversedAt: LocalDateTime
  - reversalReason: String
  - details: List<JournalEntryDetail> (owned, cascade ALL)

### JournalEntryDetail — `journal_entry_details`
- Module: `accounting-module`, entity `com.famari.accounting.entity.journal.JournalEntryDetail`, repository `com.famari.accounting.repository.journal.JournalEntryDetailRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - journalEntry: JournalEntry (FK journal_entry_id -> journal_entries, ON DELETE CASCADE)
  - account: ChartOfAccount (FK account_id -> chart_of_accounts)
  - description: String
  - debitAmount: BigDecimal (required) default new BigDecimal("0.00")
  - creditAmount: BigDecimal (required) default new BigDecimal("0.00")
  - taxCode: String
  - taxAmount: BigDecimal (required) default new BigDecimal("0.00")

### BankAccount — `bank_accounts`
- Module: `accounting-module`, entity `com.famari.accounting.entity.bank.BankAccount`, repository `com.famari.accounting.repository.bank.BankAccountRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - accountName: String (required)
  - accountNumber: String (required)
  - accountHolderName: String
  - swiftCode: String
  - bankName: String (required)
  - branch: String
  - accountType: BankAccountAccountType (required)
  - currentBalance: BigDecimal (required) default new BigDecimal("0.00")
  - openingBalance: BigDecimal (required) default new BigDecimal("0.00")
  - chartOfAccount: ChartOfAccount (FK chart_of_account_id -> chart_of_accounts, ON DELETE CASCADE)
  - isActive: Boolean (required) default true
  - isDefault: Boolean (required) default false
  - currency: String (required) default "USD"
  - notes: String
  - description: String

### BankTransaction — `bank_transactions`
- Module: `accounting-module`, entity `com.famari.accounting.entity.bank.BankTransaction`, repository `com.famari.accounting.repository.bank.BankTransactionRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - bankAccount: BankAccount (FK bank_account_id -> bank_accounts, ON DELETE CASCADE)
  - transactionDate: LocalDate (required)
  - transactionType: BankTransactionTransactionType (required)
  - amount: BigDecimal (required)
  - referenceNumber: String
  - description: String (required)
  - payeePayer: String
  - isReconciled: Boolean (required) default false
  - journalEntry: JournalEntry (FK journal_entry_id -> journal_entries, ON DELETE SET NULL)

### BankReconciliation — `bank_reconciliations`
- Module: `accounting-module`, entity `com.famari.accounting.entity.bank.BankReconciliation`, repository `com.famari.accounting.repository.bank.BankReconciliationRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - bankAccount: BankAccount (FK bank_account_id -> bank_accounts, ON DELETE CASCADE)
  - reconciliationDate: LocalDate (required)
  - statementEndingBalance: BigDecimal (required)
  - bookEndingBalance: BigDecimal (required)
  - difference: BigDecimal (required) default new BigDecimal("0.00")
  - status: BankReconciliationStatus (required) default BankReconciliationStatus.DRAFT
  - reconciledBy: User (FK reconciled_by -> users, ON DELETE SET NULL)
  - notes: String

### FixedAsset — `fixed_assets`
- Module: `accounting-module`, entity `com.famari.accounting.entity.asset.FixedAsset`, repository `com.famari.accounting.repository.asset.FixedAssetRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - assetName: String (required)
  - assetCode: String (required)
  - category: String (required)
  - description: String
  - purchaseDate: LocalDate (required)
  - purchaseCost: BigDecimal (required)
  - salvageValue: BigDecimal (required) default new BigDecimal("0.00")
  - usefulLifeYears: Integer (required) default 0
  - usefulLifeMonths: Integer (required) default 0
  - depreciationMethod: FixedAssetDepreciationMethod (required) default FixedAssetDepreciationMethod.STRAIGHT_LINE
  - currentValue: BigDecimal (required) default new BigDecimal("0.00")
  - accumulatedDepreciation: BigDecimal (required) default new BigDecimal("0.00")
  - location: String
  - condition: FixedAssetCondition (required) default FixedAssetCondition.GOOD
  - serialNumber: String
  - supplier: Supplier (FK supplier_id -> suppliers, ON DELETE SET NULL)
  - chartOfAccount: ChartOfAccount (FK chart_of_account_id -> chart_of_accounts, ON DELETE CASCADE)
  - depreciationAccount: ChartOfAccount (FK depreciation_account_id -> chart_of_accounts, ON DELETE CASCADE)
  - expenseAccount: ChartOfAccount (FK expense_account_id -> chart_of_accounts, ON DELETE CASCADE)
  - isActive: Boolean (required) default true
  - depreciations: List<AssetDepreciation> (read-only, mappedBy)

### AssetDepreciation — `asset_depreciations`
- Module: `accounting-module`, entity `com.famari.accounting.entity.asset.AssetDepreciation`, repository `com.famari.accounting.repository.asset.AssetDepreciationRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - fixedAsset: FixedAsset (FK fixed_asset_id -> fixed_assets, ON DELETE CASCADE)
  - depreciationDate: LocalDate (required)
  - depreciationAmount: BigDecimal (required)
  - accumulatedDepreciation: BigDecimal (required)
  - netBookValue: BigDecimal (required)
  - journalEntry: JournalEntry (FK journal_entry_id -> journal_entries, ON DELETE SET NULL)
  - notes: String

### Budget — `budgets`
- Module: `accounting-module`, entity `com.famari.accounting.entity.budget.Budget`, repository `com.famari.accounting.repository.budget.BudgetRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - budgetName: String (required)
  - description: String
  - startDate: LocalDate (required)
  - endDate: LocalDate (required)
  - status: BudgetStatus (required) default BudgetStatus.DRAFT
  - totalAmount: BigDecimal (required) default new BigDecimal("0.00")
  - lines: List<BudgetLine> (owned, cascade ALL)

### BudgetLine — `budget_lines`
- Module: `accounting-module`, entity `com.famari.accounting.entity.budget.BudgetLine`, repository `com.famari.accounting.repository.budget.BudgetLineRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - budget: Budget (FK budget_id -> budgets, ON DELETE CASCADE)
  - chartOfAccount: ChartOfAccount (FK chart_of_account_id -> chart_of_accounts)
  - budgetedAmount: BigDecimal (required)
  - actualAmount: BigDecimal (required) default new BigDecimal("0.00")
  - variance: BigDecimal (required) default new BigDecimal("0.00")
  - notes: String

### TaxConfiguration — `tax_configurations`
- Module: `accounting-module`, entity `com.famari.accounting.entity.tax.TaxConfiguration`, repository `com.famari.accounting.repository.tax.TaxConfigurationRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - taxName: String (required)
  - taxCode: String (required)
  - taxType: TaxConfigurationTaxType (required)
  - taxRate: BigDecimal (required)
  - description: String
  - chartOfAccount: ChartOfAccount (FK chart_of_account_id -> chart_of_accounts, ON DELETE CASCADE)
  - isActive: Boolean (required) default true
  - effectiveDate: LocalDate (required)
  - endDate: LocalDate

### TaxTransaction — `tax_transactions`
- Module: `accounting-module`, entity `com.famari.accounting.entity.tax.TaxTransaction`, repository `com.famari.accounting.repository.tax.TaxTransactionRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - taxConfiguration: TaxConfiguration (FK tax_configuration_id -> tax_configurations, ON DELETE CASCADE)
  - transactionDate: LocalDate (required)
  - transactionType: TaxTransactionTransactionType (required)
  - baseAmount: BigDecimal (required)
  - taxAmount: BigDecimal (required)
  - referenceNumber: String
  - description: String (required)
  - sourceDocumentType: String
  - sourceDocumentId: Long
  - journalEntry: JournalEntry (FK journal_entry_id -> journal_entries, ON DELETE SET NULL)

### Currency — `currencies`
- Module: `accounting-module`, entity `com.famari.accounting.entity.currency.Currency`, repository `com.famari.accounting.repository.currency.CurrencyRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - currencyCode: String (required)
  - currencyName: String (required)
  - symbol: String (required)
  - isBaseCurrency: Boolean (required) default false
  - isActive: Boolean (required) default true

### ExchangeRate — `exchange_rates`
- Module: `accounting-module`, entity `com.famari.accounting.entity.currency.ExchangeRate`, repository `com.famari.accounting.repository.currency.ExchangeRateRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):


### SupplierBill — `supplier_bills`
- Module: `accounting-module`, entity `com.famari.accounting.entity.payable.SupplierBill`, repository `com.famari.accounting.repository.payable.SupplierBillRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - billNumber: String (required)
  - supplierInvoiceNumber: String (required)
  - supplier: Supplier (FK supplier_id -> suppliers)
  - billDate: LocalDate (required)
  - dueDate: LocalDate (required)
  - subtotal: BigDecimal (required)
  - taxAmount: BigDecimal (required) default new BigDecimal("0.00")
  - totalAmount: BigDecimal (required)
  - paidAmount: BigDecimal (required) default new BigDecimal("0.00")
  - outstandingAmount: BigDecimal (required)
  - status: SupplierBillStatus (required) default SupplierBillStatus.DRAFT
  - description: String
  - purchaseOrderNumber: String
  - lineItems: String (required)
  - createdByUser: User (FK created_by_user_id -> users)
  - approvedBy: User (FK approved_by -> users)
  - approvedAt: LocalDateTime
  - billLineItems: List<BillLineItem> (owned, cascade ALL)
  - payments: List<SupplierPayment> (read-only, mappedBy)

### BillLineItem — `bill_line_items`
- Module: `accounting-module`, entity `com.famari.accounting.entity.payable.BillLineItem`, repository `com.famari.accounting.repository.payable.BillLineItemRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - supplierBill: SupplierBill (FK supplier_bill_id -> supplier_bills, ON DELETE CASCADE)
  - description: String (required)
  - quantity: BigDecimal (required) default new BigDecimal("1.00")
  - unitPrice: BigDecimal (required) default new BigDecimal("0.00")
  - totalAmount: BigDecimal (required) default new BigDecimal("0.00")
  - chartOfAccount: ChartOfAccount (FK chart_of_account_id -> chart_of_accounts, ON DELETE CASCADE)

### SupplierPayment — `supplier_payments`
- Module: `accounting-module`, entity `com.famari.accounting.entity.payable.SupplierPayment`, repository `com.famari.accounting.repository.payable.SupplierPaymentRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - supplier: Supplier (FK supplier_id -> suppliers, ON DELETE CASCADE)
  - supplierBill: SupplierBill (FK supplier_bill_id -> supplier_bills, ON DELETE CASCADE)
  - paymentNumber: String (required)
  - paymentDate: LocalDate (required)
  - amount: BigDecimal (required)
  - paymentMethod: SupplierPaymentPaymentMethod (required)
  - referenceNumber: String
  - bankAccount: BankAccount (FK bank_account_id -> bank_accounts, ON DELETE SET NULL)
  - notes: String
  - currency: String (required) default "USD"
  - exchangeRate: BigDecimal (required) default new BigDecimal("1.0000")

### CustomerInvoice — `customer_invoices`
- Module: `accounting-module`, entity `com.famari.accounting.entity.receivable.CustomerInvoice`, repository `com.famari.accounting.repository.receivable.CustomerInvoiceRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - customer: Customer (FK customer_id -> customers, ON DELETE CASCADE)
  - trip: Trip (FK trip_id -> trips, ON DELETE SET NULL)
  - order: CustomerOrder (FK order_id -> orders, ON DELETE SET NULL)
  - invoiceNumber: String (required)
  - invoiceDate: LocalDate (required)
  - dueDate: LocalDate (required)
  - subtotal: BigDecimal (required) default new BigDecimal("0.00")
  - taxAmount: BigDecimal (required) default new BigDecimal("0.00")
  - discountAmount: BigDecimal (required) default new BigDecimal("0.00")
  - totalAmount: BigDecimal (required) default new BigDecimal("0.00")
  - amountPaid: BigDecimal (required) default new BigDecimal("0.00")
  - amountDue: BigDecimal (required) default new BigDecimal("0.00")
  - status: CustomerInvoiceStatus (required) default CustomerInvoiceStatus.DRAFT
  - paidDate: LocalDate
  - paymentTerms: String
  - notes: String
  - currency: String (required) default "USD"
  - exchangeRate: BigDecimal (required) default new BigDecimal("1.0000")
  - chartOfAccount: ChartOfAccount (FK chart_of_account_id -> chart_of_accounts, ON DELETE CASCADE)
  - lineItems: List<InvoiceLineItem> (owned, cascade ALL)
  - payments: List<CustomerPayment> (read-only, mappedBy)

### InvoiceLineItem — `invoice_line_items`
- Module: `accounting-module`, entity `com.famari.accounting.entity.receivable.InvoiceLineItem`, repository `com.famari.accounting.repository.receivable.InvoiceLineItemRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - customerInvoice: CustomerInvoice (FK customer_invoice_id -> customer_invoices, ON DELETE CASCADE)
  - description: String (required)
  - quantity: BigDecimal (required) default new BigDecimal("1.00")
  - unitPrice: BigDecimal (required) default new BigDecimal("0.00")
  - totalAmount: BigDecimal (required) default new BigDecimal("0.00")
  - chartOfAccount: ChartOfAccount (FK chart_of_account_id -> chart_of_accounts, ON DELETE CASCADE)

### CustomerPayment — `customer_payments`
- Module: `accounting-module`, entity `com.famari.accounting.entity.receivable.CustomerPayment`, repository `com.famari.accounting.repository.receivable.CustomerPaymentRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - customer: Customer (FK customer_id -> customers, ON DELETE CASCADE)
  - customerInvoice: CustomerInvoice (FK customer_invoice_id -> customer_invoices, ON DELETE CASCADE)
  - paymentNumber: String (required)
  - paymentDate: LocalDate (required)
  - amount: BigDecimal (required)
  - paymentMethod: CustomerPaymentPaymentMethod (required)
  - referenceNumber: String
  - bankAccount: BankAccount (FK bank_account_id -> bank_accounts, ON DELETE SET NULL)
  - notes: String
  - currency: String (required) default "USD"
  - exchangeRate: BigDecimal (required) default new BigDecimal("1.0000")

### Expense — `expenses`
- Module: `finance-module`, entity `com.famari.finance.entity.expense.Expense`, repository `com.famari.finance.repository.expense.ExpenseRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - category: String (required)
  - description: String (required)
  - amount: BigDecimal (required)
  - expenseDate: LocalDate (required)
  - vehicle: Vehicle (FK vehicle_id -> vehicles, ON DELETE SET NULL)
  - receiptNumber: String
  - vendor: String
  - paymentMethod: ExpensePaymentMethod

### Revenue — `revenues`
- Module: `finance-module`, entity `com.famari.finance.entity.revenue.Revenue`, repository `com.famari.finance.repository.revenue.RevenueRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - revenueNumber: String (required)
  - customer: Customer (FK customer_id -> customers, ON DELETE SET NULL)
  - trip: Trip (FK trip_id -> trips, ON DELETE SET NULL)
  - order: CustomerOrder (FK order_id -> orders, ON DELETE SET NULL)
  - description: String (required)
  - category: RevenueCategory (required)
  - amount: BigDecimal (required)
  - taxAmount: BigDecimal (required) default new BigDecimal("0.00")
  - totalAmount: BigDecimal (required)
  - revenueDate: LocalDate (required)
  - paymentStatus: RevenuePaymentStatus (required) default RevenuePaymentStatus.PENDING
  - amountReceived: BigDecimal (required) default new BigDecimal("0.00")
  - amountDue: BigDecimal (required)
  - paymentMethod: String
  - referenceNumber: String
  - currency: String (required) default "TZS"
  - exchangeRate: BigDecimal (required) default new BigDecimal("1.0000")
  - notes: String

### Income — `income`
- Module: `finance-module`, entity `com.famari.finance.entity.income.Income`, repository `com.famari.finance.repository.income.IncomeRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - incomeNumber: String (required)
  - title: String (required)
  - description: String
  - customer: Customer (FK customer_id -> customers, ON DELETE SET NULL)
  - trip: Trip (FK trip_id -> trips, ON DELETE SET NULL)
  - order: CustomerOrder (FK order_id -> orders, ON DELETE SET NULL)
  - category: IncomeCategory (required)
  - incomeType: IncomeIncomeType (required)
  - grossAmount: BigDecimal (required)
  - taxAmount: BigDecimal (required) default new BigDecimal("0.00")
  - discountAmount: BigDecimal (required) default new BigDecimal("0.00")
  - netAmount: BigDecimal (required)
  - incomeDate: LocalDate (required)
  - dueDate: LocalDate
  - paymentStatus: IncomePaymentStatus (required) default IncomePaymentStatus.PENDING
  - amountReceived: BigDecimal (required) default new BigDecimal("0.00")
  - amountDue: BigDecimal (required)
  - paymentMethod: String
  - referenceNumber: String
  - invoiceNumber: String
  - currency: String (required) default "TZS"
  - exchangeRate: BigDecimal (required) default new BigDecimal("1.0000")
  - frequency: IncomeFrequency (required) default IncomeFrequency.ONE_TIME
  - nextOccurrence: LocalDate
  - isRecurring: Boolean (required) default false
  - isActive: Boolean (required) default true
  - notes: String
  - metadata: String

### CashReceipt — `cash_receipts`
- Module: `finance-module`, entity `com.famari.finance.entity.cashreceipt.CashReceipt`, repository `com.famari.finance.repository.cashreceipt.CashReceiptRepository`
- Fields (plus id, createdAt, createdBy, updatedAt, updatedBy from BaseEntity):
  - receiptNumber: String (required)
  - receiptDate: LocalDate (required)
  - receivedFrom: String (required)
  - amount: BigDecimal (required)
  - paymentMethod: CashReceiptPaymentMethod (required)
  - bankAccount: BankAccount (FK bank_account_id -> bank_accounts, ON DELETE SET NULL)
  - referenceNumber: String
  - status: CashReceiptStatus (required) default CashReceiptStatus.PENDING
  - description: String
