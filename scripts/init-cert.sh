#!/usr/bin/env bash
# HTTPS 인증서 발급 + Swagger/Dozzle용 Basic Auth 계정 생성 (최초 1회)
# 첫 배포로 Nginx가 80에서 응답하는 상태에서 실행한다. 여러 번 실행해도 안전하다.
# 사용법: bash init-cert.sh 도메인 이메일 [로그인아이디, 기본값 admin]
# 실행하면 Let's Encrypt 약관에 동의하게 된다: https://letsencrypt.org/repository/
set -euo pipefail

if [ "$#" -lt 2 ] || [ "$#" -gt 3 ]; then
  echo "사용법: bash init-cert.sh 도메인 이메일 [로그인아이디]" >&2
  exit 1
fi

DOMAIN="$1"
EMAIL="$2"
AUTH_USER="${3:-admin}"
NGINX_DIR="$HOME/app/docker/dev/nginx"
WEBROOT="$NGINX_DIR/certbot"
AUTH_DIR="$NGINX_DIR/auth"
AUTH_FILE="$AUTH_DIR/.htpasswd"

if [ "$(sudo docker inspect -f '{{.State.Running}}' nginx 2>/dev/null || true)" != "true" ]; then
  echo "nginx 컨테이너가 실행 중이 아닙니다. 먼저 배포하세요." >&2
  exit 1
fi

echo "== 1. 패키지 설치"
sudo apt-get update
sudo apt-get install -y certbot apache2-utils

echo "== 2. 인증서 발급 (유효한 인증서가 있으면 건너뜀)"
mkdir -p "$WEBROOT"
sudo certbot certonly --webroot -w "$WEBROOT" \
  -d "$DOMAIN" -m "$EMAIL" \
  --agree-tos --non-interactive --keep-until-expiring \
  --deploy-hook "docker exec nginx nginx -s reload"

echo "== 3. Basic Auth 계정 생성 (이미 있으면 건너뜀)"
sudo mkdir -p "$AUTH_DIR"
sudo chown "$(id -u):$(id -g)" "$AUTH_DIR"
if [ -s "$AUTH_FILE" ]; then
  echo "이미 있습니다: $AUTH_FILE"
else
  echo "'$AUTH_USER' 계정의 비밀번호를 입력하세요."
  htpasswd -c "$AUTH_FILE" "$AUTH_USER"
fi
chmod 644 "$AUTH_FILE"   # 컨테이너 안의 Nginx가 읽을 수 있게 함 (해시만 저장됨)

echo
echo "완료. 이제 default.conf 를 HTTPS 버전으로 바꿔 push하세요."
echo "자동 갱신 확인:   sudo certbot renew --dry-run"
echo "비밀번호 변경:    htpasswd $AUTH_FILE $AUTH_USER"