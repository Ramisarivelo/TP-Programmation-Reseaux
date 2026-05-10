# TRAVAUX PRATIQUES – L3 EMIT  
# Programmation réseaux  
## Solutions théoriques et codes expliqués

---

## TP1 – Conversion du code Java multicast en C++

**Question** : Convertir en C++ le code Java des fichiers exo1.pdf (émetteur et récepteur multicast).

**Réponse** : Les programmes C++ reproduisent le comportement multicast Java en utilisant les sockets POSIX (berkeley).  
Le récepteur crée un socket UDP, active `SO_REUSEADDR`, se lie à un port, rejoint le groupe multicast via `IP_ADD_MEMBERSHIP`, puis boucle sur `recvfrom` pour recevoir des datagrammes. L’émetteur crée un socket UDP, rejoint aussi le groupe (pour faciliter le routage), lit des lignes au clavier et les envoie avec `sendto` vers l’adresse multicast.

**Explications du code** :
- L’adresse multicast (classe D) et le port sont passés en arguments.
- Le récepteur affiche l’expéditeur et le contenu.
- La gestion des erreurs est minimale (affichage avec `perror`).
- Le TTL est laissé par défaut (1), modifiable avec `setsockopt`.

---

## TP2 – Sockets TCP et processus A/B

### 1. Lecture/écriture avec Scanner et PrintStream

**a) Lire des chaînes jusqu’à "stop"**  
Code `ReadUntilStop.java` : lit avec `Scanner`, affiche chaque ligne, s’arrête quand l’utilisateur tape `"stop"` (insensible à la casse).  
**Explication** : Utilisation simple d’une boucle `while`.

**b) Copie de fichier in → out**  
Code `FileCopy.java` : demande les noms de fichiers, copie ligne par ligne avec `BufferedReader` et `PrintStream`.  
**Explication** : `PrintStream` est utilisé pour écrire dans le fichier destination, assurant un formatage texte.

### 2. Communication TCP entre A et B (port 1027)

**a) Protocole de terminaison quand A lit "stop"**  
- A envoie la chaîne `"stop"` à B avant de se terminer.
- B, en recevant `"stop"`, sort de sa boucle de réception et ferme la connexion.
- A détecte la fermeture de la socket (ou simplement termine après l’envoi).

**b) Code même machine**  
`ProcessA.java` : se connecte à `localhost:1027`, lit au clavier, envoie chaque ligne, envoie `"stop"` à la fin.  
`ProcessB.java` : écoute sur 1027, accepte une connexion, lit les lignes reçues et les affiche, s’arrête à `"stop"`.  
**Explication** : Utilisation de `PrintWriter` et `BufferedReader` pour les flux texte.

**c) Machines différentes** : Remplacer `"localhost"` par l’adresse IP de B dans `ProcessA`.

**d) Terminaison quand B lit "stop" (2 threads)**  
Protocole : Chaque processus a un thread d’envoi (clavier → socket) et un thread de réception (socket → écran).  
- Quand B tape `"stop"`, son thread d’envoi l’envoie à A, puis ferme la sortie.  
- Le thread de réception de A reçoit `"stop"`, termine et ferme la connexion.  
- Cela permet une communication bidirectionnelle simultanée.

**e) Code avec threads**  
`ProcessA_Threaded.java` : utilise deux threads, l’un pour recevoir, l’autre pour envoyer. La réception guette le signal `"stop"`. L’envoi lit le clavier et envoie les messages (on peut aussi envoyer `"stop"` si nécessaire).  
`ProcessB_Threaded.java` : même structure, mais c’est l’envoi (clavier) qui détecte `"stop"` et déclenche l’arrêt.

---

## TP3 – Client/Serveur TCP et UDP

### 1. Chat TCP avec broadcast (port 1027)

**a) Synchronisation des threads du serveur**  
Le serveur utilise une collection partagée (`CopyOnWriteArrayList<PrintWriter>`) pour stocker les flux de sortie de chaque client.  
Chaque client est géré par un thread (`ClientHandler`). Lors de la diffusion d’un message, on itère sur cette liste.  
La synchronisation est assurée par la nature thread-safe de `CopyOnWriteArrayList` (ou par un bloc `synchronized` sur une liste normale).  
L’ajout et la suppression de clients se font dans le même thread, sans conflit.

**b) Code serveur et client**  
`ChatServer.java` : accepte les connexions en boucle, lance un thread par client. Le `ClientHandler` lit les messages et les rediffuse à tous les `PrintWriter` enregistrés.  
`ChatClient.java` : un thread séparé écoute les messages entrants et les affiche ; le thread principal lit le clavier et envoie les messages. L’utilisateur tape `"stop"` pour quitter.  
**Explication** : Modèle classique de chat TCP.

**c) Gestion du départ d’un client**  
Lorsqu’un client se déconnecte (IOException dans le handler), le `PrintWriter` est retiré de la liste dans le bloc `finally`. Ainsi les autres clients ne tentent pas d’écrire sur un socket fermé.  
Le client détecte la fin de connexion par la levée d’exception dans son thread de réception et peut se fermer proprement.

### 2. Serveur UDP d’affichage (port 9876)

**Question** : Créer une application client/serveur UDP. Le serveur écoute sur 9876, le client envoie des chaînes lues au clavier, le serveur les affiche.

**Code** :  
`UdpServer.java` : crée un `DatagramSocket` sur le port 9876, boucle sur `receive`, affiche l’expéditeur et le message.  
`UdpClient.java` : crée un `DatagramSocket` quelconque, lit au clavier, envoie chaque ligne via un `DatagramPacket` à `localhost:9876`.  
**Explication** : Communication UDP simple, non fiable, mais adaptée à l’exercice.

---

## TP4 – Applications avancées avec InetAddress, Socket et Thread

### 1. Résolution d’adresse avec arrêt sur "stop"

**Code `AddressLookup.java`** :  
- Affiche l’adresse IP locale avec `InetAddress.getLocalHost()`.  
- Lit des noms d’hôtes au clavier, utilise `InetAddress.getByName()` pour obtenir l’IP et l’afficher.  
- Si le nom est inconnu, une exception est capturée et un message d’erreur s’affiche.  
- S’arrête à la saisie de `"stop"`.

### 2. Détection de machines actives

**a) Serveur `ActiveServer.java`** : écoute sur 1027, pour chaque connexion, envoie l’heure locale via `PrintWriter`.  
**Client `ActiveClient.java`** : se connecte à l’adresse saisie sur le port 1027, lit la réponse et l’affiche. En cas d’échec, indique "Machine inactive".

**b) Balayage de 25 machines**  
`ActiveScanClient.java` : demande une adresse IP de base, extrait le préfixe et le dernier octet, puis tente une connexion sur les 25 adresses suivantes. Timeout de 2 secondes pour éviter de bloquer. Affiche pour chaque IP si la machine est active avec le message reçu, ou inactif.

### 3. Envoi périodique après première requête

**Serveur `PeriodicServer.java`** : utilise un `ScheduledExecutorService` pour envoyer un message toutes les 5 secondes à chaque client, après réception de la première requête (le client envoie `"START"`). Le thread client reste en attente de fermeture.  
**Client `PeriodicClient.java`** : envoie `"START"`, ouvre un thread pour afficher les messages périodiques reçus, et permet à l’utilisateur de taper `"stop"` pour fermer la socket et arrêter la communication.

**Explication** : Le serveur doit gérer plusieurs clients simultanément, d’où l’utilisation d’un pool de threads (`ExecutorService`). Le `ScheduledExecutorService` par client planifie l’envoi régulier.

### 4. Architecture proxy (serveur local sur port 1026)

**a) Raisons du choix d’architecture**  
- **Sécurité** : Les clients internes ne peuvent pas initier directement des connexions vers l’extérieur ; seul le serveur proxy (dans la zone démilitarisée) est autorisé.  
- **Contrôle et logs** : Toutes les requêtes sortantes sont centralisées et journalisées.  
- **Optimisation réseau** : Le proxy peut mettre en cache les réponses, réduire le nombre de connexions sortantes.  
- **Traduction d’adresses (NAT)** : Le réseau local utilise des adresses privées, le proxy possède une adresse publique pour interroger l’extérieur.  
- **Filtrage** : Possibilité de restreindre les machines interrogées.

**b) Syntaxe de la requête**  
Le client envoie une ligne au format : `CHECK <adresse_IP>` (exemple : `CHECK 192.168.1.10`). Le proxy extrait l’adresse et interroge le serveur distant sur le port 1027.

**c) Code**  
`LocalProxyServer.java` : écoute sur le port 1026. Pour chaque client, il lit la requête, parse l’adresse, se connecte en tant que client au serveur distant (port 1027) et renvoie la réponse au client. Timeout de 3 secondes pour ne pas bloquer.  
`ProxyClient.java` : se connecte au proxy local sur 1026, envoie `CHECK <cible>`, lit et affiche la réponse.  
**Explication** : Le proxy joue le rôle d’intermédiaire transparent. Les clients ignorent l’adresse réelle des serveurs distants et passent par ce point central.

---

**Remarque finale** : Tous les codes sont prêts à être compilés et exécutés. Les explications ci-dessus couvrent les choix de conception, la synchronisation et les protocoles demandés.