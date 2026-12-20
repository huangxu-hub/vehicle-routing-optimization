# Optimisation combinatoire — Vehicle Routing Problem (CVRP)

**Université de Tours — Master 1 Informatique (ISA), 2025–2026**

Travaux pratiques de programmation et d'optimisation combinatoire : représentation d'une instance CVRP, modélisation des tournées, construction de solutions et recherche locale. Les sept fichiers Java ci-dessous et l'instance de test sont issus de l'archive `vrp.zip` et sont conservés sans modification.

## Organisation du code

| Fichier | Rôle |
| --- | --- |
| [Instance.java](src/vrp/Instance.java) | Lecture de l'instance, demandes, capacité, distances euclidiennes |
| [Node.java](src/vrp/Node.java) | Représentation d'un sommet et de ses liens |
| [Route.java](src/vrp/Route.java) | Tournées, chargement, insertion et distance |
| [VRPSolution.java](src/vrp/VRPSolution.java) | Construction PPV, Clarke–Wright, opérations de voisinage et vérification |
| [Saving.java](src/vrp/Saving.java) | Calcul et classement des économies |
| [Solver.java](src/vrp/Solver.java) | Paramètres, orchestration, statistiques et export CSV |
| [Main.java](src/vrp/Main.java) | Point d'entrée de l'archive historique |
| [E-n22-k4.vrp.txt](E-n22-k4.vrp.txt) | Instance CVRP de Christophides et Eilon, 21 clients et un dépôt, capacité 6000 |

## Vérification lors de l'archivage

Les sources originales ont été compilées avec OpenJDK 21. Les deux heuristiques de construction ont été exécutées séparément sur l'instance fournie, au moyen d'un test temporaire extérieur aux sources historiques.

| Heuristique | Distance totale | Clients visités une fois | Capacité respectée | Liens des tournées cohérents | Tournées utilisées |
| --- | ---: | --- | --- | --- | ---: |
| Plus proche voisin (PPV) | 589,42 | Oui | Oui | Oui | 4 |
| Clarke–Wright (économies) | 388,77 | Oui | Oui | Oui | 4 |

Sur cette instance, la distance calculée par Clarke–Wright est environ 34 % inférieure à celle obtenue par PPV. Ce résultat porte uniquement sur cette instance et sur le calcul euclidien non arrondi du code original ; il ne constitue pas un résultat optimal garanti.

**Limite connue :** le point d'entrée historique lance une recherche locale après Clarke–Wright. Lors de la vérification, cette exécution n'a pas terminé dans la limite de 15 secondes (première itération de recherche locale). Les deux heuristiques de construction, exécutées séparément, ont terminé normalement. Le code historique est conservé tel quel, sans correction silencieuse.

## Compilation et utilisation

Avec un JDK installé (Java 17 ou version compatible plus récente), depuis le répertoire du projet :

```bash
mkdir -p build
javac -encoding UTF-8 -d build src/vrp/*.java
```

Pour tester séparément la construction sans la recherche locale, lancer `jshell --class-path build`, puis saisir :

```java
import vrp.*;
Instance.readFile("E-n22-k4.vrp.txt");
VRPSolution ppv = new VRPSolution();
ppv.constructPPV();
System.out.println(ppv.evaluate());
System.out.println(ppv.check());
VRPSolution cw = new VRPSolution();
cw.clarkeAndWright();
System.out.println(cw.evaluate());
System.out.println(cw.check());
```

Les binaires précompilés, fichiers d'IDE et métadonnées macOS de l'archive ne sont pas inclus ; seuls les fichiers source, l'instance et cette documentation sont conservés.
