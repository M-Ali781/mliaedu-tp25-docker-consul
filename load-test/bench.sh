#!/usr/bin/env bash
# Etude de cas - comparaison RestTemplate / Feign / WebClient.
# Usage : ./bench.sh [base_url] [iterations] [concurrency]
set -euo pipefail

BASE_URL="${1:-http://localhost:8088}"
ITERATIONS="${2:-100}"
CONCURRENCY="${3:-10}"
CLIENT_ID="${CLIENT_ID:-1}"

echo "Cible : $BASE_URL | $ITERATIONS requetes | concurrence $CONCURRENCY"
printf '%-12s %10s %10s %10s\n' "client" "moyenne" "p95" "req/s"

for kind in rest feign webclient; do
  url="$BASE_URL/api/clients/$CLIENT_ID/car/$kind"
  start=$(date +%s%N)

  # Charge : $CONCURRENCY requetes en parallele, $ITERATIONS au total
  seq "$ITERATIONS" | xargs -P "$CONCURRENCY" -I{} curl -s -o /dev/null -w "%{time_total}\n" "$url" > "/tmp/tp-etude-$kind.txt"

  end=$(date +%s%N)
  total_ms=$(( (end - start) / 1000000 ))

  avg=$(awk '{s+=$1; n++} END {printf "%.1f", (s/n)*1000}' "/tmp/tp-etude-$kind.txt")
  p95=$(sort -n "/tmp/tp-etude-$kind.txt" | awk '{a[NR]=$1} END {idx=int(NR*0.95); if (idx<1) idx=1; printf "%.1f", a[idx]*1000}')
  rps=$(awk -v n="$ITERATIONS" -v ms="$total_ms" 'BEGIN {printf "%.1f", n/(ms/1000)}')

  printf '%-12s %9sms %9sms %10s\n' "$kind" "$avg" "$p95" "$rps"
done

echo
echo "Rappel : comparer uniquement les mesures faites avec la meme discovery (Eureka ou Consul)"
echo "et la meme latence simulee cote voiture (LAB_LATENCY_MS)."
