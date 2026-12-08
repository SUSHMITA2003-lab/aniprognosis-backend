# AniPrognosis Backend

Maintainable Spring Boot API starter for a pet-care platform. It includes JWT authentication and role-based access, pet profiles, evidence-grounded AI/RAG, veterinary consultations, medicine catalog and orders, pet listings/adoption/match requests, and admin moderation.

## Medical safety

The AI assistant is an educational triage helper, not a diagnostic system. It must not diagnose disease or prescribe medication. Responses are grounded in administrator-curated, vet-reviewed knowledge chunks and return source names/pages. If retrieval finds no relevant material, it asks the user to contact a veterinarian. Image uploads are stored as consultation attachments for human review; this backend does **not** claim to classify disease from images. Never use this app to delay emergency veterinary care.

## Requirements

- Java 21+
- Maven 3.9+
- MySQL 8+
- Ollama running with a chat model and embedding model pulled

Example local Ollama setup:

```powershell
ollama pull qwen3:4b
ollama pull nomic-embed-text
ollama serve
```

Set DB and JWT environment variables using `.env.example` as a guide. `JWT_SECRET` must be a private random secret of at least 32 bytes; do not commit secrets. Configure `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` for your database. JPA uses `update` locally; use reviewed migrations and `DDL_AUTO=validate` for production. To create the first administrator, set `BOOTSTRAP_ADMIN_EMAIL` and a unique `BOOTSTRAP_ADMIN_PASSWORD` (minimum 16 characters) before the first start. Leave them unset after the first account is created.

Run from this directory:

```powershell
mvn spring-boot:run
```

Health check: `GET http://localhost:8080/actuator/health`.

## First account / roles

`POST /api/auth/register` accepts `name`, `email`, `password`; new users are always `PET_OWNER`. A signed-in user can request `VET`, `STORE`, or `SELLER` through `POST /api/roles/request`; admins review requests under `/api/admin/role-requests`. Admin accounts are bootstrapped from environment variables only. `POST /api/auth/login` returns a bearer token. Send it as `Authorization: Bearer <token>`.

## Main API

| Feature | Routes | Access |
|---|---|---|
| Register/login | `POST /api/auth/register`, `/api/auth/login` | Public |
| Profile | `GET /api/profile/me` | Signed in |
| Pets | `GET/POST /api/pets`, `GET/PUT/DELETE /api/pets/{id}` | Owner; own records only |
| AI/RAG | `POST /api/assistant/ask` | Signed in; pet ownership checked |
| Knowledge ingestion | `POST /api/admin/knowledge` (multipart PDF) | ADMIN; upload then vet-review/publish |
| Knowledge review | `PATCH /api/admin/knowledge/{id}/publish` | ADMIN or VET |
| Consultations | `POST /api/consultations`, `GET /api/consultations/mine`, vet status route | Owner/VET |
| Stores & medicines | `/api/stores`, `/api/medicines` | Public read; STORE writes own catalog |
| Orders | `POST /api/orders`, `GET /api/orders/mine`, store status route | Owner/STORE |
| Listings | `/api/listings` (sale/adoption/match) | Public read; seller manages own |
| Adoption/match interest | `POST /api/listings/{id}/interest` | Signed in |
| Admin moderation | `GET /api/admin/listings/pending`, publish route | ADMIN |

Exact request/response shapes are represented by DTO records in each feature package. All API errors use a consistent JSON error response. IDs are UUIDs. Consultation image uploads accept JPEG/PNG/WebP up to 10 MB and are only accessible to the pet owner or assigned vet; upload files are private local files and only opaque IDs are exposed. For production, replace local upload storage with a private object store, configure `FRONTEND_ORIGIN` for the deployed frontend origin, and use database migrations.

## RAG behavior

Admin uploads a PDF containing vetted educational material. The service extracts page text, splits it into overlapping chunks, computes embeddings with Ollama, and stores page number, source title, species, publication status, and embedding. Assistant queries retrieve the top semantically similar **published** chunks, with a species filter when known. The prompt instructs the LLM to use only those chunks and include source/page citations. This is a small MySQL cosine-similarity implementation suitable for a learning project; move to Qdrant/pgvector once the corpus grows.

## Structure

`auth`, `user`, `pet`, `knowledge`, `assistant`, `consultation`, `store`, `marketplace`, and `admin` each own their controllers, services, repositories, entities, and DTOs. `security`, `config`, and `common` contain cross-cutting concerns. Keep business rules in services, not controllers.

## Important production work still required

- Vet review and provenance for all knowledge material; privacy/consent and retention policies.
- Persistent private object storage, malware scanning, rate limiting, audit logs, backups, HTTPS, CORS allowlist, secret rotation, migrations, and deployment monitoring.
- Integrate a validated veterinary image model only after specialist review and evaluation; an LLM alone is not an image diagnostic model.
- Payment, order fulfilment, seller verification, and location/map provider integration are intentionally represented as domain workflows and need provider credentials/UI to become operational.


passwords
Admin :admin@example.com
password : 1234567890


pet owner:1:sidhuu b
email:sidhu123@gmail.com
password:Sidhu@123456

petOwner:2: vinu p
email:vinu123@gmail.com
password:Vinu@123456

Vet:1:abhijith r
email:abhijith@gmail.com
password:abhi@123456


vet:2:keshuraj k
email:keshu345@gmail.com
password:keshu@123456

store:petsshop 
email:petshop@gmail.com
password:petshop123456


store : animalhealth
email:animalhealth123@gmail.com
password:animalhealth123456



seller:binitha k
emil: binitha123@gmail.com
password:binitha123456


seller:vishnumaya
email:vishnumaya@gmail.com
password:vishnumaya123456