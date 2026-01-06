Deployment & GitHub CI

1) Create a new GitHub repository and push your code

   git init
   git add .
   git commit -m "Initial commit"
   git branch -M main
   git remote add origin <git-url>
   git push -u origin main

2) Branch strategy for environments
   - `dev` branch -> development builds
   - `int` branch -> integration builds
   - `qa` branch -> QA builds
   - `main` branch -> production builds

3) GitHub Actions & Container Registry
   - The workflow `.github/workflows/ci-build-and-push.yml` builds and pushes images to GitHub Container Registry (GHCR) as:
     - `ghcr.io/<OWNER>/abs-backend:<branch>` and `ghcr.io/<OWNER>/abs-frontend:<branch>`
   - No extra secrets are required for GHCR when using `GITHUB_TOKEN` in Actions, but for pushing from local machines you may create a `GHCR_PAT` and use `docker login ghcr.io`.

4) Environment variables
   - Templates are provided: `.env.dev.template`, `.env.int.template`, `.env.qa.template`, `.env.prod.template`
   - Do NOT commit real secrets; instead store them in GitHub Actions secrets or your deployment platform's secret store.

5) Deployment
   - For simple testing, run `docker compose up --build` locally.
   - For Kubernetes (Rancher Desktop), create manifests that reference GHCR images (or load local images into your cluster).
