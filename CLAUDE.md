# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is a full-stack audit management platform with:
- **Backend**: Java 17 + Spring Boot 3.5.4 Maven multi-module project in `server/`
- **Frontend**: Vue 3 + Ant Design Vue + Vite monorepo in `ui/`

## Backend (server/)

### Build & Run
```bash
cd server
mvn clean install                    # Build all modules
mvn -pl audit-console compile        # Compile specific module
mvn test                               # Run tests
```

### Module Structure
- `audit-console` - Main console application
- `audit-gateway` - API gateway service
- `audit-framework` - Shared framework components (security, redis, mybatis, web, etc.)
- `audit-module-system` - System management module
- `audit-module-infra` - Infrastructure module

### Docker Build
```bash
cd server/audit-gateway
docker build -t audit-gateway .
```

### Test Categories
Framework provides base test classes in `audit-spring-boot-starter-test`:
- `BaseDbUnitTest` - Database unit tests
- `BaseRedisUnitTest` - Redis unit tests
- `BaseDbAndRedisUnitTest` - Combined tests
- `BaseMockitoUnitTest` - Mock tests

## Frontend (ui/)

### Setup & Development
```bash
cd ui
pnpm install              # Install dependencies (requires pnpm >= 10.14.0, Node >= 20.12.0)
pnpm dev:antd            # Start dev server for Ant Design version
pnpm build               # Production build
pnpm build:analyze       # Build with bundle analysis
```

### Common Commands
```bash
pnpm lint                # Run ESLint + Stylelint
pnpm format              # Auto-fix linting issues
pnpm test:unit           # Run unit tests with Vitest
pnpm test:e2e            # Run E2E tests with Playwright
pnpm check:type          # TypeScript type checking
```

### Project Structure
- `apps/web-antd` - Main application (Ant Design Vue)
- `packages/` - Shared packages (hooks, layouts, request, stores, etc.)
- `internal/` - Internal build configs (vite, eslint, tsconfig, etc.)

## Architecture Notes

### Backend
- Uses Nacos for service discovery and configuration management
- SkyWalking integration for APM
- Docker deployment with docker-compose (see `server/build/docker/docker-compose.yml`)
- Main properties: revision version `2025.11-SNAPSHOT`, Java 17

### Frontend
- Turborepo monorepo managed with pnpm workspaces
- Based on vue-vben-admin template
- Uses shadcn-vue, form-create, tinymce, bpmn-js
- Tailwind CSS for styling
