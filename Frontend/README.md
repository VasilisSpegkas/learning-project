# Frontend

React frontend for the learning project. It calls the Spring Boot backend over HTTP.

## Stack

- **React** for the UI
- **Vite** as the dev server and build tool

## Requirements

- Node.js 18 or newer (`node --version` to check)
- The backend running at http://localhost:8080 (see the root README)

## Run it

```
npm install
npm run dev
```

`npm install` is only needed the first time, or when `package.json` changes.
The app runs at http://localhost:5173. Press Ctrl+C in the terminal to stop it.

## Structure

```
Frontend/
├── index.html        # page shell, loads src/main.jsx
├── vite.config.js    # Vite + React plugin config
├── package.json      # dependencies and scripts
└── src/
    ├── main.jsx      # mounts the React app
    └── App.jsx       # main component, calls the backend
```

## How it talks to the backend

`App.jsx` uses `fetch()` to call the Spring API at `http://localhost:8080`.
Spring allows this through CORS, with the frontend origin (`http://localhost:5173`) allowed.

## Current status

The backend now requires a valid Keycloak token on its endpoints, so calls
without one return **401**. The frontend does not log users in yet, so the page
shows an error until Keycloak login is added.

## Scripts

| Command | What it does |
|---|---|
| `npm run dev` | Start the dev server |
