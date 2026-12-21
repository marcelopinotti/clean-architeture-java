output "ip_publico" {
  value = aws_instance.vigia.public_ip
}

output "api_url" {
  value = "http://${aws_instance.vigia.public_ip}:8081"
}

output "ssh" {
  value = "ssh -i ~/.ssh/id_ed25519 ec2-user@${aws_instance.vigia.public_ip}"
}
