# API quick start

Start local services with `docker compose up -d mysql ollama`, then download the models:

```powershell
docker compose exec ollama ollama pull qwen3:4b
docker compose exec ollama ollama pull nomic-embed-text
```

On Windows PowerShell, set the connection values in the terminal used for the backend:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/aniprognosis?useSSL=false&allowPublicKeyRetrieval=true"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "local-dev-only"
$env:OLLAMA_BASE_URL = "http://localhost:11434"
$env:JWT_SECRET = "replace-this-with-a-long-random-local-secret-at-least-32-bytes"
$env:BOOTSTRAP_ADMIN_EMAIL = "admin@example.com"
$env:BOOTSTRAP_ADMIN_PASSWORD = "change-this-admin-password-now"
mvn spring-boot:run
```

Use Postman or `Invoke-RestMethod` for API calls. Register normal pet owners first:

```powershell
$body = @{ name="Pet Owner"; email="owner@example.com"; password="ChangeMe-Owner-123!" } | ConvertTo-Json
$account = Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/auth/register -ContentType "application/json" -Body $body
$token = $account.token
$headers = @{ Authorization = "Bearer $token" }
```

Add a pet, then ask grounded AI:

```powershell
$petBody = @{ name="Milo"; species="dog"; breed="Indie"; sex="male"; notes="" } | ConvertTo-Json
$pet = Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/pets -Headers $headers -ContentType "application/json" -Body $petBody
$question = @{ petId=$pet.id; question="What warning signs in these symptoms need a vet quickly?" } | ConvertTo-Json
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/assistant/ask -Headers $headers -ContentType "application/json" -Body $question
```

Upload a vet-reviewed PDF as administrator (multipart form fields are `file`, `title`, `species`, `sourceName`, optional `sourceUrl`):

```powershell
# In Postman: POST /api/admin/knowledge, Authorization Bearer admin token,
# Body > form-data; choose file for `file`; fill the other text fields.
```

The uploaded knowledge source is unpublished until a VET/ADMIN reviews it. Publish it with `PATCH /api/admin/knowledge/{id}/publish?value=true`. Test the assistant only after one or more relevant sources are published. The embeddings and chat model must be available through Ollama.

## Account roles

Public registration creates only PET_OWNER accounts. Other users request a role using `POST /api/roles/request` with JSON such as `{"role":"VET","note":"Clinic name and verification details"}`. An admin reviews `GET /api/admin/role-requests`, then calls `PATCH /api/admin/role-requests/{id}?approve=true`. Store owners must also register their store, then wait for admin approval before publishing products.

Never upload unreviewed medical material as approved knowledge. Do not put real client health records into this learning project.
