# 🔥💧 DuoQuest

### Jeu de plateforme coopératif distribué — Projet DAR, FSS 2026/2027

DuoQuest est un jeu de puzzle en 2D inspiré de *Fireboy & Watergirl*. Deux joueurs explorent le même niveau depuis deux ordinateurs : ils doivent coordonner leurs déplacements, éviter les pièges, ramasser les gemmes et atteindre leurs sorties. Une application Java Swing affiche le jeu; le serveur TCP exécute la simulation et reste la source de vérité.

## Capture d’écran

![](screenshots/duoquest.png)
## Fonctionnalités

- Jeu coopératif à deux joueurs avec synchronisation en temps réel.
- Gravité, saut et collisions avec les murs et les portes.
- Lave dangereuse pour Watergirl, eau dangereuse pour Fireboy et poison dangereux pour les deux.
- Gemmes à ramasser et portes de sortie propres à chaque personnage.
- Autorité de simulation côté serveur : déplacements, collisions, morts, progression et victoire sont calculés par le serveur.
- Communication TCP par sockets et service distant RMI pour validation et calcul des scores et du classement.
- Interface graphique Java Swing / Java2D.
- Reconnexion automatique du client après une coupure réseau.

## Architecture technique

```text
┌────────────────────┐          TCP : HELLO / commandes          ┌──────────────────────┐
│ Client Swing #1    │ ─────────────────────────────────────────► │                      │
│ Fireboy ou rôle 1  │ ◄───────────────────────────────────────── │ Serveur de jeu       │
└────────────────────┘          TCP : états diffusés             │ autoritaire          │
                                                                  │                      │
┌────────────────────┐          TCP : HELLO / commandes          │ Simulation du niveau │
│ Client Swing #2    │ ─────────────────────────────────────────► │ et diffusion à 60 Hz │
│ Watergirl ou rôle 2│ ◄───────────────────────────────────────── │                      │
└────────────────────┘          TCP : états diffusés             └──────────┬───────────┘
                                                                            │ RMI à la victoire
                                                                            ▼
                                                                  ┌──────────────────────┐
                                                                  │ ScoreService         │
                                                                  │ validation, score,   │
                                                                  │ rang et classement   │
                                                                  └──────────────────────┘
```

Chaque fenêtre demande le personnage à contrôler. Ouvrez deux fenêtres et choisissez **Fireboy** dans l’une et **Watergirl** dans l’autre; la partie démarre quand les deux rôles sont connectés. Les clients envoient uniquement les commandes de déplacement et de saut. Le serveur simule la partie, puis diffuse les positions, les gemmes, la phase de jeu et le score. Le client ne calcule pas la physique localement.

Le score n’est demandé au service RMI qu’une fois les deux personnages à leur sortie et toutes les gemmes ramassées. Le service conserve les meilleurs scores dans `scores.txt` dans le répertoire depuis lequel il est lancé.

## Prérequis

- JDK Java 8 ou supérieur (`java` et `javac` disponibles dans le terminal).
- Réseau accessible entre les deux postes.
- Ports TCP **5555** (jeu), **1099** (registre RMI) et **1100** (objet RMI) autorisés sur le serveur si le service RMI est séparé.

Aucune dépendance externe ni outil de compilation supplémentaire n’est requis.

## Compilation

Depuis la racine du dépôt, créez le répertoire de sortie puis compilez toutes les sources.

**Linux / macOS**

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name '*.java')
```

**Windows PowerShell**

```powershell
New-Item -ItemType Directory -Force out | Out-Null
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse -Filter *.java src | ForEach-Object FullName)
```

## Démarrage

### Option 1 — serveur et RMI sur le même ordinateur

Pour un lancement explicite, démarrez le serveur sur l’ordinateur hôte :

```bash
java -cp out server.MainServer
```

Cette commande démarre le registre RMI intégré sur le port 1099, puis le serveur de jeu sur le port 5555. Le serveur affiche ses adresses IPv4 disponibles.

Sur un même ordinateur, lancez ensuite deux clients et choisissez un personnage différent dans chaque fenêtre. Le premier client lancé avec l’adresse `localhost` démarre aussi le serveur local si nécessaire. Sur des ordinateurs distincts, démarrez le serveur sur l’hôte puis lancez chaque client avec son adresse IP ou son nom réseau :

```bash
java -cp out client.MainClient 192.168.1.20
```

Le client demande un nom de joueur. Vous pouvez aussi le fournir directement :

```bash
java -cp out client.MainClient 192.168.1.20 Alice
```

### Option 2 — service RMI sur un ordinateur distinct

Démarrez le service RMI sur la machine choisie pour les scores, en lui passant son nom réseau/IP publiable :

```bash
java -cp out rmi.ScoreServiceImpl 192.168.1.30
```

Puis démarrez le serveur TCP en précisant l’adresse de ce service :

```bash
java -cp out server.MainServer 192.168.1.30
```

Les joueurs lancent ensuite le client avec l’adresse de la machine qui exécute `server.MainServer`. Le nom/IP donné au service RMI doit être joignable depuis le serveur de jeu.

## Commandes

| Personnage | Déplacement gauche / droite | Saut |
|---|---|---|
| Fireboy | `Q` / `D` | `Z` |
| Watergirl | `←` / `→` | `↑` |

Après la victoire, appuyez sur `R` pour recommencer. Fermer la fenêtre libère le rôle du joueur sur le serveur.

## Organisation du code

- `src/client` : fenêtre Swing, rendu Java2D, saisie et reconnexion TCP.
- `src/server` : serveur TCP, gestion des clients et simulation autoritaire.
- `src/game` : définition partagée du niveau et des cases.
- `src/network` : protocole sérialisé TCP, connexion client et instantanés d’état.
- `src/rmi` : interface distante, calcul du score et stockage du classement.

## Projet universitaire

**Développement d’Applications Réparties (DAR)** — FSS, année universitaire **2026/2027**.
