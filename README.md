# QR Restaurant Ordering App - Summary

## Overview

This repository contains 4 separate projects: backend and frontend for WF1 and WF2. WF1 is the initial (early-stage) version. WF2 is the complete, full-featured version.

## Version status

- **WF1 (Backend + Frontend)**: Early-stage project, only includes **Guest UI** and **Kitchen UI**, and is **not complete**.
- **WF2 (Backend + Frontend)**: **Complete** app with **full functionality** for customers and staff/management.

## Folder structure

- `qr-restaurant-backend-WF1`: WF1 backend (Quarkus, Maven), early-stage.
- `qr-restaurant-frontend-WF1/svelte-app`: WF1 frontend (Svelte), focused on Guest UI and Kitchen UI (in progress).
- `qr-restaurant-backend-WF2`: WF2 backend, complete (Java 21, Quarkus, REST, WebSocket, auth, DB).
- `qr-restaurant-frontend-WF2/svelte-app`: WF2 frontend, complete (SvelteKit + TypeScript + Tailwind CSS), includes customer and staff/manager UI.

## Core technologies

- **Backend WF1/WF2**: Quarkus, Maven
  - WF2 uses Java 21, Hibernate ORM, RESTEasy Reactive, WebSockets
  - DB: PostgreSQL (prod) and H2 (dev)
- **Frontend WF1/WF2**: Svelte/SvelteKit
  - WF2 uses TypeScript, Tailwind CSS

## Quick start

See detailed instructions in each project README:

- Backend WF1: `qr-restaurant-backend-WF1/README.md`
- Backend WF2: `qr-restaurant-backend-WF2/README.md`
- Frontend WF1: `qr-restaurant-frontend-WF1/svelte-app/README.md`
- Frontend WF2: `qr-restaurant-frontend-WF2/README.md` and `qr-restaurant-frontend-WF2/svelte-app/README.md`

Common commands (reference):

- Backend: `./mvnw quarkus:dev`
- Frontend: `npm install` -> `npm run dev`