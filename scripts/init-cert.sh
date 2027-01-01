#!/usr/bin/env bash
# HTTPS 인증서 최초 발급. 첫 배포로 Nginx가 80에서 응답하는 상태에서 실행한다.
# 사용법: bash init-cert.sh 도메인 이메일
# 실행하면 Let's Encrypt 약관에 동의하게 된다: https://letsencrypt.org/repository/
set -euo pipefail

if [ "$#" -ne 2 ]; then
  echo "사용법: bash init-cert.sh 도메인 이메일" >&2
  exit 1
fi

DOMAIN="$1"
EMAIL="$2"
WEBROOT="$HOME/app/docker/dev/nginx/certbot"

if [ "$(sudo docker inspect -f '{{.State.Running}}' nginx 2>/dev/null || true)" != "true" ]; then
  echo "nginx 컨테이너가 실행 중이 아닙니다. 먼저 배포하세요." >&2
  exit 1
fi

sudo apt-get update
sudo apt-get install -y certbot
mkdir -p "$WEBROOT"

sudo certbot certonly --webroot -w "$WEBROOT" \
  -d "$DOMAIN" -m "$EMAIL" \
  --agree-tos --non-interactive --keep-until-expiring \
  --deploy-hook "docker exec nginx nginx -s reload"

echo
echo "발급 완료. 이제 default.conf 를 HTTPS 버전으로 바꿔 push하세요."
echo "자동 갱신 확인: sudo certbot renew --dry-run"