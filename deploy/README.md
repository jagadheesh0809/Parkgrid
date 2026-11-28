# Render free demo deployment

The root `render.yaml` Blueprint defines the six Java services and a PostgreSQL database. All application services use Render's free web-service plan and Singapore region.

## Important limitations

- This is a temporary demo setup, not production hosting. Render free web services sleep after 15 minutes without inbound traffic and may take about a minute to wake.
- The workspace receives 750 free instance hours per month, shared across all free services. Six Java services can use those hours quickly.
- Free PostgreSQL is limited to 1 GB and expires 30 days after creation. Export any demo data you need before expiry.
- Render free web services cannot receive private-network traffic. The microservices therefore register their public HTTPS endpoints with Eureka; every service endpoint is internet-accessible.
- Do not use real accounts, reused passwords, or sensitive data. This app's current password hashing is not suitable for real users.

Read Render's current [free-plan limits](https://render.com/docs/free) before continuing. Render's documentation says that without a payment method, usage beyond some included limits suspends services rather than charging; if signup asks for a card, stop and do not enter payment details.

## 1. Create a project-only Git repository

Render deploys this Blueprint from a Git repository. Create a **private** repository containing only the contents of this ParkGrid project folder. Do not connect or publish the broader home folder. Do not commit `.env`, database files, credentials, or personal files.

The repository root must contain `render.yaml`, `pom.xml`, `docker-compose.yml`, and the service folders. Confirm the repository contains only project files before pushing it to your Git provider.

## 2. Create the Render Blueprint

1. Sign in to Render and choose **New → Blueprint**.
2. Connect the private repository containing this project.
3. Keep the Blueprint path as `render.yaml`.
4. Review the Blueprint: all six web services and the database must use the `Free` plan and `Singapore` region.
5. Apply the Blueprint. Render generates a shared JWT secret and database credentials; do not paste secrets into source files or chat.

The gateway URL is `https://parkgrid-gateway.onrender.com` if that service name is available. If Render assigns a different URL, use the URL shown on the gateway service page.

## 3. Verify

Wait for all six services and PostgreSQL to finish deploying. Open the gateway URL, then check the parking availability and account-registration flows. The first request after an idle period may take about a minute while Render wakes services.

This creates a new, empty Render database; it does not migrate local PostgreSQL data or the deleted booking records. Back up any Render demo data before the free database expires.

## Security and cost guardrails

- Keep all services and PostgreSQL on the Free plan. Do not add a payment method or upgrade a service for this demo.
- If Render asks for a payment card at signup, stop; no card information is needed for this deployment guide.
- Keep the PostgreSQL IP allowlist private as defined in `render.yaml`.
- Every Java web service is publicly reachable on Render's free plan. Do not treat Eureka or internal APIs as private.
- Review Render's current billing and free-plan terms before applying the Blueprint. This setup has no uptime or data-retention guarantee.
