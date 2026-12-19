# TP 25 : Docker et découverte Consul

Le projet contient les services Client, Voiture et Gateway, leurs Dockerfiles et une composition avec MySQL, Consul et phpMyAdmin.

## Exécution

```powershell
docker compose --profile consul config --quiet
docker compose --profile consul up -d --build
docker compose --profile consul ps
```

Consul écoute sur 8500, la passerelle sur 8888, phpMyAdmin sur 8081. Les services Client et Voiture sont exposés sur 8089 et 8082 avec ce profil. Docker doit être démarré pour lancer les conteneurs.

## Captures des commandes

### 01 gateway maven

![Sortie de commande locale](screenshots/01-gateway-maven.png)

### 02 client maven

![Sortie de commande locale](screenshots/02-client-maven.png)

### 03 voiture maven

![Sortie de commande locale](screenshots/03-voiture-maven.png)

### 05 compose config

![Sortie de commande locale](screenshots/05-compose-config.png)

Les images sont des rendus de sorties de commandes exécutées sur cette machine. Les commandes Docker et Kubernetes nécessitent leurs moteurs respectifs.
