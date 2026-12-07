#!/bin/sh
# Genera el par RSA que firma (privada) y verifica (pública) los JWT en producción.
# Quedan en deploy/secrets/, que git ignora: cada servidor tiene SU par y nunca se sube al repositorio.
set -e
cd "$(dirname "$0")"
mkdir -p secrets
if [ -f secrets/jwt-private.pem ]; then
  echo "secrets/jwt-private.pem ya existe: no se sobrescribe (borrarlo invalida todas las sesiones)."
  exit 0
fi
openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out secrets/jwt-private.pem   # PKCS#8
openssl pkey -in secrets/jwt-private.pem -pubout -out secrets/jwt-public.pem                 # X.509
chmod 644 secrets/jwt-private.pem secrets/jwt-public.pem   # el usuario "sales" del contenedor debe leerlas
echo "Listo: secrets/jwt-private.pem y secrets/jwt-public.pem"
