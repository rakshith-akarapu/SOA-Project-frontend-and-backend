variable "aws_region" {
  description = "AWS region for deploying PrecisionAuto Care"
  type        = string
  default     = "ap-south-1"
}

variable "instance_type" {
  description = "EC2 instance type (t3.medium recommended for 7 Spring Boot + 5 Postgres containers)"
  type        = string
  default     = "t3.medium"
}

variable "allowed_ssh_cidr" {
  description = "Your public IP CIDR allowed for SSH access (e.g. 203.0.113.10/32)"
  type        = string
}

variable "key_name" {
  description = "Existing AWS EC2 Key Pair name for SSH access"
  type        = string
}

variable "db_username" {
  description = "PostgreSQL username"
  type        = string
  sensitive   = true
}

variable "db_password" {
  description = "PostgreSQL password"
  type        = string
  sensitive   = true
}

variable "jwt_secret" {
  description = "JWT signing secret (minimum 32 characters)"
  type        = string
  sensitive   = true
}

variable "frontend_origin" {
  description = "Allowed CORS origin for API Gateway"
  type        = string
  default     = "http://localhost:5173"
}

variable "admin_username" {
  description = "Optional bootstrap admin username"
  type        = string
  default     = ""
}

variable "admin_password" {
  description = "Optional bootstrap admin password"
  type        = string
  sensitive   = true
  default     = ""
}
