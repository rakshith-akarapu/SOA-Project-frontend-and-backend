# AWS Terraform Infrastructure — PrecisionAuto Care

Provisions an isolated AWS VPC, public subnet, Internet Gateway, restricted Security Group (`80`, `443`, `8080` public; `22` restricted to `allowed_ssh_cidr`; PostgreSQL `5432` and internal service ports `8081`–`8085`, `8761` kept **private** inside Docker), and an encrypted `gp3` EBS-backed EC2 host with Docker & Compose preinstalled.

## Estimated Monthly Cost (`ap-south-1`, on-demand)
- **EC2 `t3.medium`** (2 vCPU, 4 GB RAM): ~\$30–\$33 / month
- **EBS `gp3` 30 GB**: ~\$2.40 / month
- **Data transfer**: ~\$1–\$5 / month (low traffic)
- **Total estimate:** ~\$33–\$40 / month *(or lower if stopped between demos)*.

## Deploy Steps
```bash
cd terraform
cp terraform.tfvars.example terraform.tfvars
# Edit terraform.tfvars with your IP CIDR, key pair, and secrets

terraform init
terraform plan
terraform apply
```

After `terraform apply`, copy the repository to `/opt/precisionauto` (preserving `/opt/precisionauto/.env`) and start the stack:
```bash
ssh -i <your-key.pem> ubuntu@<instance_public_ip>
git clone <your-repo-url> /opt/precisionauto/app
cp /opt/precisionauto/.env /opt/precisionauto/app/.env
cd /opt/precisionauto/app
docker compose up --build -d
```

## HTTPS & Backups
- **HTTPS:** Point a domain A record to `instance_public_ip` and run Caddy or Nginx + Certbot on ports `80`/`443` proxying to `localhost:8080`.
- **Database Backups:** Schedule `pg_dump` via cron inside `/opt/precisionauto/backups` (e.g. `docker exec precisionauto-auth-db pg_dump -U $DB_USERNAME auth_db > /opt/precisionauto/backups/auth_$(date +%F).sql`).

## Cleanup (Avoid Ongoing Charges)
```bash
cd terraform
terraform destroy
```
