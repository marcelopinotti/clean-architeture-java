data "aws_ssm_parameter" "al2023" {
  name = "/aws/service/ami-amazon-linux-latest/al2023-ami-kernel-default-arm64"
}

resource "aws_instance" "vigia" {
  ami                    = data.aws_ssm_parameter.al2023.value
  instance_type          = var.instance_type
  key_name               = aws_key_pair.vigia.key_name
  subnet_id              = aws_subnet.public.id
  vpc_security_group_ids = [aws_security_group.app.id]
  # IP público de propósito: acesso direto de SSH/API, restrito a var.meu_ip no security group
  associate_public_ip_address = true


  user_data = <<-EOT
    #!/bin/bash
    set -e
    dnf install -y docker java-25-amazon-corretto-headless
    systemctl enable --now docker

    mkdir -p /opt/vigia
    cat > /opt/vigia/.env <<'ENV'
    DB_HOST=localhost
    DB_PORT=3306
    DB_NAME=vigia
    DB_USER=vigia
    DB_PASSWORD=${var.db_password}
    MARIADB_DATABASE=vigia
    MARIADB_USER=vigia
    MARIADB_PASSWORD=${var.db_password}
    MARIADB_ROOT_PASSWORD=${var.db_password}
    ENV
    chmod 600 /opt/vigia/.env

    # Banco só escuta em localhost: não fica exposto na internet
    docker run -d --name mariadb --restart unless-stopped \
      --env-file /opt/vigia/.env \
      -p 127.0.0.1:3306:3306 \
      -v mariadb-data:/var/lib/mysql \
      mariadb:11.8

    # Sobe depois que o jar for copiado; tenta de novo enquanto o banco inicia
    cat > /etc/systemd/system/vigia.service <<'UNIT'
    [Unit]
    Description=Vigia
    After=docker.service
    StartLimitIntervalSec=0

    [Service]
    EnvironmentFile=/opt/vigia/.env
    ExecStart=/usr/bin/java -jar /opt/vigia/vigia.jar
    Restart=on-failure
    RestartSec=10

    [Install]
    WantedBy=multi-user.target
    UNIT
    systemctl daemon-reload
    systemctl enable vigia
  EOT

  tags = {
    Name = "vigia"
  }
}
