variable "aws_region" {
  type    = string
  default = "us-east-1"
}

variable "project" {
  type    = string
  default = "Clean Architecture"
}

variable "meu_ip" {
  type = string
}


variable "public_key_path" {
  type    = string
  default = "~/.ssh/id_ed25519.pub"
}

variable "instance_type" {
  type    = string
  default = "t4g.small"
}

variable "db_password" {
  type      = string
  sensitive = true
}
