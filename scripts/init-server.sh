#!/usr/bin/env bash
# 서버 최초 1회 설정 (Ubuntu). 여러 번 실행해도 안전하다.
# 사용법: bash init-server.sh
set -euo pipefail

if [ "$(id -u)" -eq 0 ]; then
  echo "root가 아닌 배포용 계정(ubuntu 등)으로 실행하세요." >&2
  exit 1
fi

APP_DIR="$HOME/app/docker/dev"
USER_NAME="$(id -un)"

echo "== 1. 시간대 설정"
sudo timedatectl set-timezone Asia/Seoul

echo "== 2. swap 2GB (없을 때만)"
if [ -z "$(swapon --show --noheadings)" ] && [ ! -e /swapfile ]; then
  sudo dd if=/dev/zero of=/swapfile bs=1M count=2048 status=none
  sudo chmod 600 /swapfile
  sudo mkswap /swapfile
  sudo swapon /swapfile
  echo '/swapfile none swap sw 0 0' | sudo tee -a /etc/fstab >/dev/null
fi

echo "== 3. Docker 로그 크기 제한 (설정 파일이 없을 때만)"
if [ ! -e /etc/docker/daemon.json ]; then
  sudo mkdir -p /etc/docker
  sudo tee /etc/docker/daemon.json >/dev/null <<'JSON'
{
  "log-driver": "json-file",
  "log-opts": { "max-size": "10m", "max-file": "3" }
}
JSON
fi

echo "== 4. Docker 설치 (없을 때만)"
if ! command -v docker >/dev/null 2>&1; then
  installer="$(mktemp)"
  curl -fsSL https://get.docker.com -o "$installer"
  sudo sh "$installer"
  rm -f "$installer"
fi
sudo systemctl enable --now docker
sudo usermod -aG docker "$USER_NAME"

echo "== 5. 네트워크와 폴더 생성"
sudo docker network inspect takit-network >/dev/null 2>&1 \
  || sudo docker network create takit-network
mkdir -p "$APP_DIR/nginx/conf.d" "$APP_DIR/nginx/certbot"

echo
echo "완료. CPU 아키텍처: $(uname -m)"
echo "  x86_64  → CD의 build job은 ubuntu-latest 그대로"
echo "  aarch64 → CD의 build job을 ubuntu-24.04-arm 으로 변경"
echo "docker 그룹 적용을 위해 SSH를 끊고 다시 접속하세요."