# PharmaCare — Frontend

React frontend for the Pharmacy Inventory Management System.

## Setup

```bash
npm install
```

Create `.env` (already included):
```
REACT_APP_API_URL=http://localhost:8082/api
```

```bash
npm start
```

Opens at http://localhost:3000

## Pages

| Route | Page | Description |
|-------|------|-------------|
| `/` | Dashboard | Stats, charts, alerts, expiring batches |
| `/medicines` | Medicines | Full CRUD, search, add batches |
| `/sales` | Sales | Create bill, view history |
| `/alerts` | Alerts | Active alerts, resolve |
| `/reports` | Reports | Analytics, top medicines, inventory value |
| `/suppliers` | Suppliers | Manage suppliers |

## Tech Stack
- React 18 + React Router v6
- Axios (JWT interceptor auto-attached)
- Recharts (bar + pie charts)
- Lucide React (icons)
- react-hot-toast (notifications)
- DM Sans + Syne fonts (Google Fonts)
