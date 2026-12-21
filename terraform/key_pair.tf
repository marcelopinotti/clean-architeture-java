resource "aws_key_pair" "vigia" {
  key_name   = "vigia"
  public_key = file(pathexpand(var.public_key_path))
}
