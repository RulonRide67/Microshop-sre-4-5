output "public_ip" {
  description = "Public IP address of the EC2 instance"
  value       = aws_eip.microservices_eip.public_ip
}

output "instance_id" {
  description = "EC2 Instance ID"
  value       = aws_instance.microservices_vm.id
}

output "ssh_command" {
  description = "Command to SSH into the server"
  value       = "ssh -i ~/.ssh/id_rsa ubuntu@${aws_eip.microservices_eip.public_ip}"
}

output "frontend_url" {
  description = "URL of the frontend application"
  value       = "http://${aws_eip.microservices_eip.public_ip}"
}

output "grafana_url" {
  description = "URL of the Grafana dashboard"
  value       = "http://${aws_eip.microservices_eip.public_ip}:3000"
}

output "prometheus_url" {
  description = "URL of Prometheus"
  value       = "http://${aws_eip.microservices_eip.public_ip}:9090"
}
