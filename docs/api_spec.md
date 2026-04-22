# API Specification & Data Model

## Data Model

### Parent
- `id`: UUID
- `email`: String (Unique)
- `password_hash`: String
- `fcm_token`: String (Optional)
- `created_at`: Timestamp

### ChildDevice
- `id`: UUID
- `parent_id`: UUID (FK to Parent)
- `alias`: String (e.g., "Child-Phone-01")
- `fcm_token`: String (Optional)
- `pairing_code`: String (Unique, short-lived)
- `last_sync`: Timestamp
- `created_at`: Timestamp

### TelemetryUsage
- `id`: UUID
- `device_id`: UUID (FK to ChildDevice)
- `app_package`: String
- `duration_ms`: Long
- `timestamp`: Timestamp

### TelemetryLocation
- `id`: UUID
- `device_id`: UUID (FK to ChildDevice)
- `latitude`: Double
- `longitude`: Double
- `timestamp`: Timestamp

### TelemetryKeystroke
- `id`: UUID
- `device_id`: UUID (FK to ChildDevice)
- `app_package`: String
- `content`: Text
- `timestamp`: Timestamp

### AlertRule
- `id`: UUID
- `parent_id`: UUID (FK to Parent)
- `device_id`: UUID (FK to ChildDevice)
- `type`: Enum (KEYWORD, GEOFENCE, USAGE_LIMIT)
- `value`: String (Keyword, Geofence coords, or Limit in ms)
- `active`: Boolean

### AlertEvent
- `id`: UUID
- `rule_id`: UUID (FK to AlertRule)
- `device_id`: UUID (FK to ChildDevice)
- `content`: Text (e.g., "Keyword detected: 'X'")
- `timestamp`: Timestamp

---

## API Endpoints

### Auth
- `POST /auth/register`: Create a parent account.
- `POST /auth/login`: Login to get a JWT.

### Device Pairing
- `POST /devices/pairing-code`: Generate a pairing code for a new device (Parent).
- `POST /devices/pair`: Pair a child device using a code (Child).

### Telemetry (Child App)
- `POST /telemetry/batch`: Upload a batch of telemetry data (Usage, Location, Keystrokes).
  - Body: `{ usage: [], location: [], keystrokes: [] }`

### Management (Parent App)
- `GET /devices`: List paired devices.
- `PATCH /devices/{id}`: Update device alias.
- `GET /telemetry/{id}`: Retrieve usage, location, and keystroke reports.
- `POST /devices/{id}/sync`: Trigger an immediate FCM sync.

### Alerts
- `GET /alerts/rules`: List alert rules.
- `POST /alerts/rules`: Create an alert rule.
- `GET /alerts/events`: List triggered alerts.

### Privacy & Data Retention
- `GET /privacy/export/{deviceId}`: Export all data associated with a device (Parent only).
- **Data Retention Policy**: 
  - All telemetry data (Usage, Location, Keystrokes) is automatically deleted after **30 days**.
  - A daily cleanup job runs on the server to enforce this policy.

---

## FCM Message Formats

### Sync Signal (Backend -> Child)
```json
{
  "to": "CHILD_FCM_TOKEN",
  "data": {
    "action": "SYNC_NOW"
  },
  "priority": "high"
}
```

### Alert Notification (Backend -> Parent)
```json
{
  "to": "PARENT_FCM_TOKEN",
  "notification": {
    "title": "Alert Triggered",
    "body": "A keyword alert was triggered on 'Child-Phone-01'."
  },
  "data": {
    "device_id": "DEVICE_ID",
    "alert_type": "KEYWORD"
  }
}
```
