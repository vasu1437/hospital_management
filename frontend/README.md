# Frontend — Angular

Requires Node.js 22.12+ (22.x line) and npm.

```powershell
npm install
npm start
```

Open `http://localhost:4200`. The backend must be running at `http://localhost:8080`.

`src/app/core/api.service.ts` contains the API base URL. To use another backend host/port, update `baseUrl` there. No database credentials belong in the Angular code.
