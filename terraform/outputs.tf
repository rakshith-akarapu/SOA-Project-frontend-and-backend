output "instance_public_ip" {
  description = "Public IP address of the EC2 Docker host"
  value       = aws_instance.app_server.public_ip
}

output "api_gateway_url" {
  description = "Public API Gateway URL"
  value       = "http://${aws_instance.app_server.public_ip}:8080"
}

output "ssh_command" {
  description = "SSH command to connect to the EC2 host"
  value       = "ssh -i <your-key.pem> ubuntu@${aws_instance.app_server.public_ip}"
}
