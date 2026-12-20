# Questions d'exploration

Ces questions se répondent **en lisant le code et en le faisant tourner**, sans rien modifier.
Elles comptent pour 20 % (voir le [barème](BAREME.md)). Répondez en équipe, avec vos mots, en citant
les classes et les méthodes (ex. `Bus.tryBoard()`). Quand une question demande une expérience, notez
ce que vous avez fait et ce que vous avez observé.

Outils utiles dans IntelliJ : *Ctrl+B* (aller à la déclaration), *Alt+F7* (trouver les utilisations),
*Ctrl+F12* (structure du fichier), le débogueur et ses points d'arrêt.

---

## 1. `model` — les données de la ville (Mathieu)

1. Comment trouve-t-on les voisins d'un nœud ? Décrivez la structure de `CityMap.neighbors` et
   expliquez les deux passes de `buildAdjacency`. Pourquoi ne pas utiliser une `List<List<Integer>>` ?
    * Le CityMap.neighbors prend le id d’un nœud et va chercher dans la matrice de neighbors, les neighbors
      correspondant à ce nœud sont retourner. buildAdjacency quant à lui regarde les sommets et ajoute un trajet entre
      eux puis construit le tableau d’adjacence afin d’avoir les sommets et ceux qui lui sont directement raccordé. Il y
      a un nombre fix d’adjacency dans le sens ou y a un nombre fixe de nœud alors on n’a pas besoin d’une liste
      modifiable. Insérer au milieu reste plus simple dans une liste fixe par index que dans une List.
2. `CityMap` n'a aucun *setter* et ses listes sont copiées avec `List.copyOf`. Qu'est-ce que ça
   garantit ? Quel autre paquetage en profite, et sur quel thread ?
3. Quelle est la différence entre un **arrêt**, un **arrêt de correspondance** et un **terminus** ?
   Pour chacun, quelle méthode de `CityMap` le reconnaît ?
    * Un arrêt est lorsqu’il y a une ligne d’autobus qui s’arrête (ligne 143 de CityMap), comme n’importe quel arrêt
      d’autobus dans la vie. Une correspondance est un arrêt qui contient 2 lignes et donc on peut prendre le bus d’une
      ligne et transférer vers une autre ligne, comme pour le métro à Berri-UQAM on peut changer de lignes de la ligne
      orange à une autre ligne. Un terminus est le dernier arrêt d’une ligne de bus, il n’y a pas d’autres arrêts après
      et tout le monde doit y descendre.
4. *Expérience* : avec le débogueur, arrêtez-vous à la fin du constructeur de `CityMap` dans le
   scénario par défaut. Combien de nœuds ? Quel est le degré du nœud 0 ?

## 2. `settings` — les réglages (Mathieu)

1. Où sont les valeurs par défaut ? Que se passe-t-il, pas à pas, quand on choisit `gros-bus` dans la
   fenêtre de lancement (de `ScenarioChooser` jusqu'à `Settings.from`) ?
    * Les valeurs par défaut sont modifiées pour respecter les critères de gros bus. Alors, on commence par choisir le
      scénario avec ScénarioChooser et puis on appuie sur play. Ensuite on se retrouve dans Scenario ou on appelle
      Setting.withOverrides qui prend les propriétés de la sélection et les retournes à Scenario qui remplace les
      propriétés par défaut par ceux retourner par Setting.withOverrides. Ensuite setting crée les le jeu avec
      Setting.from en créant la map, la flotte, les clients, etc.
2. Pourquoi les scénarios sont-ils lus comme des **ressources** (`getResourceAsStream`) plutôt que
   comme des fichiers ? Qu'est-ce que ça change quand on lance avec le bouton Play ?
    * Le fait que ce soient des ressources permet des avoirs dans le projet directement parce que si c’étaient des
      fichiers il faudrait que chaque ordi qui veut rouler le code aillent les fichiers dans leur ordinateur avec le
      même chemin que celui dans le code sinon le code planterait. Avec des ressources à la place, on doit juste copier
      le code et tout peut rouler rien qu’avec le projet.
3. *Expérience* : créez un scénario avec `fleet.busCapacity = 0`. Que se passe-t-il ? Quelle classe
   l'a refusé, et pourquoi est-ce mieux qu'un plantage plus tard dans la simulation ?

## 3. `graph` — Dijkstra générique (Mathieu)

1. Expliquez le rôle de la `PriorityQueue` dans `ShortestPath.find`. Que contient chaque entrée ?
    * PriorityQueue fait un tri seulement le cout de chaque élément, du plus faible coût au plus haut coût donc en ordre
      croissant. Chaque entrée dans la PriorityQueue contient une Entry<N> qui est un node ainsi que son coût.
2. Que sont les entrées « périmées » (*stale*) ? Pourquoi les ignorer plutôt que de les retirer de la file ?
    * Une entrée périmée est une entrée qui a été placé puis on a trouvé un node moins cher plus tard alors on ne passe
      plus par la même place pour accéder à un node. Exactement comme un GPS on peut prendre le chemin de 5h ou celui de
      1h, on va vouloir prendre celui de 1h alors on ignore le chemin de 5h sachant qu’il existe bel et bien parce qu’au
      cas où on en aurait besoin plus tard.
3. `ShortestPath` ne parle jamais de bus ni d'Uber. Trouvez ses **trois** utilisations dans le projet
   et, pour chacune, dites ce qu'est un nœud et ce que coûte un pas.
    1. Dans TripPlanner, les nœuds sont des arrêts de bus puisque la destination du bus est à un stop. ShortestPath sert
       simplement à trouver le prochain nœud le plus proche.

    2. Dans Roads.fastestRoute, les nœuds sont des intersection et ShortestPath vise alors une destination et un point
       de
       départ et il s'arrange pour trouver les connexions autour, un peu comme le leetcode sur les cours prérequis, il
       cherche
       les intersections adjacentes et tente de trouver un chemin en se fiant uniquement aux nœuds adjacents

    3. Dans BusLinePlanner.drawCandidate, il utilise encore le ID de l’intersection

4. Quelle est la complexité de `find` en fonction du nombre de nœuds et de pas ?
    * Find a une complexité de O(V + E) où V est le nombre de nœuds et E est le coût donc le nombre de pas dans le
      graphique

## 4. `trip` — les trajets (Samuel)

1. Qu'est-ce qu'un `Boarding` ? Pourquoi le nœud du graphe de recherche est-il une paire
   (arrêt, ligne) et pas simplement un arrêt ? Donnez un exemple où ça change le résultat.
2. Comment `TripPlanner.toRides` transforme-t-il une suite de `Boarding` en une liste de `BusRide` ?
    * Dijkstra retourne une suite de Boarding, et la méthode toRides les regroupe par ligne. Elle garde le premier
      Boarding comme point de départ, puis parcourt le reste du chemin. Dès que le numéro de ligne change, elle crée un
      BusRide pour le tronçon qui vient de se terminer (du départ jusqu’à l’arrêt de correspondance) et redémarre une
      nouvelle course sur la nouvelle ligne à partir de ce même arrêt. Une fois la boucle terminée, elle ajoute
      simplement la dernière course.
3. Pourquoi `Ride` est-elle une interface `sealed` ? Où le projet profite-t-il du `switch` sur ses
   deux implémentations ?
    * Le mot-clé sealed limite les sous-classes possibles de Ride à BusRide et UberRide uniquement. Comme le compilateur
      connaît tous les types existants, il peut vérifier qu’un switch couvre tous les cas sans avoir besoin d’une clause
      default. C’est utilisé dans Snapshot quand on fait un switch sur le trajet actuel du client pour générer la bonne
      vue d’attente (bus ou Uber).
4. Pourquoi les tarifs (`Fares`) sont-ils en **cents** dans un `long` ? Donnez un exemple d'erreur
   que causerait un `double`.
    * Stocker un montant en cents dans un long permet d’avoir des valeurs exactes (ex. 350 pour 3,50 $). En Java, les
      nombres à virgule comme double ne représentent pas toujours les décimales exactement en binaire. À force
      d’additionner des prix, ça créerait des erreurs d’arrondi.

## 5. `agent` — les acteurs (Samuel)

1. Que fait un `Bus` quand il arrive à un terminus ? Suivez `update` et `departToNextNode`.
    * Dans Bus.update(), le bus attend d’être arrêté, puis décrémente son temps d’attente à l’arrêt (dwellTicksLeft).
      Lorsque le délai écoulé, il appelle departToNextNode ça vérifie si le prochain arrêt dépasse les limites de la
      ligne : si oui (au terminus), elle inverse la direction du bus et le fait repartir vers l’arrêt précédent.¯
2. Dessinez la machine à états d'un `Customer` (`WAITING`, `ASSIGNED`, `IN_TRANSIT`, `ARRIVED`) :
   quelles méthodes font passer d'un état à l'autre, et qui les appelle (le client ou l'Uber) ?
3. `Bus` et `Uber` possèdent un `Movement` au lieu d'hériter d'une classe `Vehicle`. Qu'est-ce que la
   composition apporte ici ? Qu'est-ce qu'on perdrait avec l'héritage ?
    * Bus et Uber ont besoin de la même mécanique pour se déplacer (Movement), mais leurs comportements sont très
      différents. Une classe parente Vehicle forcerait un couplage inutile et bloquerait l’héritage simple en Java.
4. Expliquez la boucle de `Bus.tryBoard()`. Que se passerait-il avec `if (passengers < capacity) passengers++;`
   si deux clients montent en même temps ? Faites le scénario pas à pas.
5. Même question pour `Customer.tryClaim()` et deux Uber.
    * La méthode vérifie qu’il reste de la place et incrémente le compteur de passagers de façon atomique avec
      compareAndSet (dans une boucle en cas de conflit). Avec un simple if, deux clients pourraient lire qu’il reste 1
      place en même temps et monter tous les deux, dépassant la capacité du bus.
        1. Le bus a 1 place libre (passengers = 0).
        2. Le client A lit 0 et voit qu’il y a de la place.
        3. En même temps, le client B lit aussi 0.
        4. A incrémente à 1 et monte.
        5. B incrémente à 2 et monte aussi, dépassant la capacité du bus
6. À quoi servent `VehicleView` et `CustomerView` ? Pourquoi l'interface ne lit-elle pas directement les `Bus` ?
    * Ce sont des objets immuables créés uniquement pour l’affichage (UI). L’interface lit le Snapshot généré par le
      moteur plutôt que d’accéder directement aux vrais objets Bus ou Customer.

## 6. `metrics` — les compteurs (Samuel)

1. Pourquoi `compteur++` sur un `long` perd-il des mises à jour quand plusieurs threads l'exécutent ?
   Décomposez l'instruction en étapes.
2. Pourquoi `LongAdder` plutôt que `AtomicLong` ici ? Dans quel cas `AtomicLong` serait-il meilleur ?
3. *Expérience* : lancez `MetricsRaceTest` et `BoardingRaceTest`. Remplacez temporairement le
   `LongAdder` de `delivered` par un `long` et relancez : que voyez-vous ? (Remettez le code ensuite.)

## 7. `engine` — le moteur (Camille)

1. Décrivez les 4 phases d'un tick dans `Simulation.tick()`. Lesquelles sont parallèles ? Pourquoi
   seulement celles-là ?
    * Phases d’un tick :

    1. Chaque bus avance

    2. Les ubers, en parallèles, se dirigent tous vers le client le plus proche.

    3. Les clients, en parallèles, laissent dsecendre avant de monter dans un uber.

    4. On retire les arrivés, on fait apparaître les nouveaux et on publie un snapshot.

   Seules les phases 2 et 3 sont parallèles, afin que les clients et les ubers soient localisés.

2. Comment la boucle de `Simulation.run()` garde-t-elle un rythme fixe ? Que fait-elle quand elle
   prend du retard (`MAX_LAG_NANOS`) ?
    * La boucle garde un rythme fixe en calculant le temps d’attente entre le prochain tick et le temps actuel en
      nanosecondes de l’horloge. Si ce temps est plus grand que 0 (donc qu’il y a bel et bien eu un temps d’attente),
      alors on désactive le thread pensant le temps d’attente défini. Cependant, si ce temps d’attente dépasse 250
      millions nanosecondes (soit 0.25 secondes), cela signifie qu’il y a trop de retard et donc on recalcule le
      nextTick en laissant tomber l’ancienne valeur.
3. Comment le « rythme du moteur » du tableau de bord est-il mesuré ? Que signifie un rythme sous la cible ?
4. *Expérience* : posez un point d'arrêt dans `Customer.update` et lancez en mode Debug. Dans le
   panneau *Threads*, quels threads voyez-vous ? Lequel exécute ce code ?
    * Dans le panneau *Threads*, on peut remarquer un *thread* portant le nom de `simulation-engine` et qui désigne le
      thread du moteur sur lequel se déroule la simulation. C'est à partir de ce thread que s'exécute le code, puisque
      si on effectue l'option de *freeze* le thread, l'application sera mise en pause.
5. Faites un tableau des structures partagées (`Bus.passengers`, `Customer.state`, les compteurs de
   `Metrics`, `Simulation.snapshot`, la vitesse et la pause) : pour chacune, quels threads **écrivent**,
   quels threads **lisent**, et quel mécanisme rend l'accès sûr (`AtomicInteger`, `AtomicReference`,
   `LongAdder`, `volatile`, immuabilité) ?
6. Le champ `snapshot` de `Simulation` est `volatile`, mais les objets `Snapshot` ne sont jamais
   verrouillés. Pourquoi est-ce suffisant ? Que pourrait voir l'interface si le champ n'était pas
   `volatile`, ou si `Snapshot` était modifiable ?
    * Le champ `snapshot` de `Simulation` est `volatile` puisqu'il permet d'avertir les autres threads en cas de
      modification d'un champ, donc de mettre à jour dynamiquement un champ de `snapshot` avertirait des
      instructions en attente sur d'autres threads qui attendent une réponse de `snapshot`. Si le champ n'était pas
      `volatile` ou que `Snapshot` était modifiable, l'interface ne serait capable que de lire le premier `Snapshot`
      publié par le moteur, et ne mettrait pas à jour puisqu'il ne recevrait aucun signal.

## 8. `ui` — l'interface (Camille)

1. Pourquoi la ville est-elle dessinée **une seule fois** dans une image (`MapRenderer`) ? Que se
   passerait-il si on redessinait les 1 000 tronçons 60 fois par seconde ?
    * La ville est dessinée une seule fois dans une image afin de ne pas avoir à la redessiner, puisque ce n'est pas
      l'image qui change, mais uniquement les points (clients, bus, ubers, etc.) qui changent de position. Cependant, si
      on redessinait la ville et ses 1000 tronçpns 60 fois par secondes, cela risque de ralentir le code de manière
      considérable puisqu'il y aura également le déplacement des points, ce qui demandera beaucoup de ressources
      matérielles.
2. Comment `SimulationPanel` rend-il le mouvement fluide alors que le moteur ne tourne qu'à 20 ticks
   par seconde ? Trouvez le calcul d'`alpha`.
    * Le mouvement fluide rendu possible grâce à `alpha`, une valeur de type `double` qui est calculée en fonction du
      temps actuel du système en nanosecondes (`System.nanoTime()`) moins le temps à laquelle le dernier snapshot a été
      publié en nanosecondes (`snapshot.publishedAtNanos()`), le tout divisé par le nombre de nanosecondes contenues
      dans la période du dernier `Snapshot` (`snapshot.tickPeriodNanos()`) et maintenu entre `0.0` et `1.0`.
3. Qui appelle `DashboardPanel.refresh()`, sur quel thread, et à quelle fréquence ?
    * Il s'agit d'un Timer dans `MainWindow.java` qui appelle cette méthode à chaque 16 millisecondes sur le *thread*
      `simulation-engine`
4. Où afficheriez-vous une nouvelle statistique ? Suivez le chemin complet : `Metrics` →
   `Snapshot.capture` → `Snapshot.Stats` → `StudentPanel`.

## 9. `map` — la génération et SQLite (Camille)

1. Expliquez l'échantillonnage de Poisson de `RoadLayout.sampleIntersections`. Pourquoi les
   intersections ne forment-elles pas d'amas ?
    * L'échantillonnage de Poisson de `RoadLayout.sampleIntersections` est conçu pour que chaque point soit à une
      certaine distance des autres points. Quand on crée un point, on vérifie après si tous ses voisins sont à une
      certaine distance, puis si cette distance minimale et maximale sont respectées, alors on peut ajouter ce point
      dans la liste de points qui constituent la ville.
2. En une phrase, quelle règle décide si deux intersections sont reliées par une route
   (`RoadLayout.gabrielGraph`) ? Lisez ensuite les tests `graphIsConnected` et
   `roadsNeverCrossOutsideIntersections` de `MapGeneratorTest` : que vérifient-ils, et comment ?
3. Quand `transit.db` est-il régénéré ? Qu'est-ce que l'« empreinte » stockée dans la table `meta` ;
    * `transit.db` est régénéré à la ligne 39 de `Main.java` si la méthode `MapStore.loadOrGenerate()` détecte que le
      fichier est absent. L'empreinte stockée dans la table `meta` représente l'empreinte de la ville générée.
4. Pourquoi la simulation ne fait-elle **aucun** accès à SQLite pendant qu'elle tourne ?

## 10. Questions transversales

1. Dessinez le graphe des dépendances entre les 9 paquetages. Pourquoi aucune flèche ne remonte-t-elle
   vers `ui` ?
2. Choisissez une classe que vous trouvez bien écrite et une que vous trouvez difficile à lire.
   Justifiez avec les règles de clean code de [`ETUDIANTS.md`](ETUDIANTS.md).
3. Si vous deviez ajouter un troisième mode de transport (vélo en libre-service), quelles classes
   faudrait-il créer ou modifier ?
    * Pour ajouter un troisième mode de transport je devrais créer une place dans les settings comme un fleet.bixi().
      Cette fonctions pourrait avoir des propriétés tel que le nombre de station et leur distance, le nombre de vélo par
      station etc. Ensuite il faudrait faire une classe pour gérer la station, si celle-ci a autant de vélo que de
      borne, il faudrait donc changer de station. Dans la simulation, les statistiques devraient prendre un
      bixi.amount() et un bixi.stations() pour créer les stations et répartir aléatoirement les vélos sur les stations.
      Il faudrait aussi vérifier que le nombre de bixi n'excède pas le nombre place dasn toutes les stations réuni mais
      puisse avoir un nombre inférieur. Par exemple 100 bixi dans 3 stations de 10 bixi ça ne marcherait pas mais 100
      bixi dans 20 stations de 15 bixi ça pourrait très bien marcher malgré qu'il y en a moins, ça va laisser de la
      place pour recharger et ajouter des bixi par station.
      
   En résumé, il faudrait:
      * Une classe pour les bixi (Bixi.java)
      * Une classe pour les station (BixiStation.java)
      * Une classe pour les requêtes de charge de bixi (on apport un bixi et on appelle la requête pour le mettre à
      charger) (BixiStationRequest.java)
      * Modifier la flotte pour ajouter des bixi (settings.java)
      * Ajouter un setting par défaut pour ne pas avoir à le trainer dans les scénarios (simulation.properties)