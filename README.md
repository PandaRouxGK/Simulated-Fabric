# Create Aeronautics — Fabric 26.4.1

Le projet Simulated, Aeronautics et Offroad est un seul ensemble : il s'installe avec un
seul jar, l'Aeronautics Bundle. Le bundle contient Simulated (blocs et composants),
Aeronautics (aéronefs) et Offroad (véhicules terrestres).

## Le portage

Ce dépôt est un fork de Killian (PandaRouxGK). La branche de travail est `port/26.4`.
Elle porte l'ensemble de Minecraft 26.3 vers Minecraft 26.4.1 sur Fabric. Rien n'est
fusionné dans la branche par défaut (`26.3`).

## L'amont

- Projet d'origine : Simulated Team (Simulated, Aeronautics, Offroad), licence dans
  `LICENSE.md`.
- Modèle de dépôt : `nedogimov-m/Simulated-Fabric`, branche 26.3.
- Repris : les trois composants, leurs namespaces et leurs points d'entrée Fabric, la
  physique Rapier via Sable, et la configuration par monde.
- Ce projet ne reconstruit jamais Create. Il lui faut le jar Create 26.4.1 déjà construit.

## Versions du parc

Minecraft 26.4.1, Fabric Loader 0.20.1, Loom 1.19.7, Fabric API 0.170.0+26.4.1, Sodium
mc26.4-0.9.4-fabric, Java 25, backend Vulkan, GPU Intel Arc A750. Version du mod :
1.3.2-port.1+mc26.4.1.

## Build

```sh
(cd ../sable && ./gradlew assemble --no-configuration-cache)
./gradlew assemble --no-configuration-cache
```

Il faut le jar Create 26.4.1 dans `../create/build/libs/`, ou le passer avec
`-Pcreate_jar=/chemin/vers/create-fabric.jar`. Sortie :
`build/libs/aeronautics-bundle-fabric-26.4.1-1.3.2-port.1+mc26.4.1.jar`.

## Le jar

- Fichier : `build/libs/aeronautics-bundle-fabric-26.4.1-1.3.2-port.1+mc26.4.1.jar`
- Copie de test : `jars-26.4/aeronautics-bundle-fabric-26.4.1-1.3.2-port.1+mc26.4.1.jar`
- Taille : 32 466 509 octets
- SHA-256 : `8b9083db34cacc5e5aa95dcef704019469da2564e429680e4a71998173bcbf0d`

Le jar est déjà construit. Il n'a pas été reconstruit pour ce README. Le bundle contient
Sable, Companion, Veil et ImGuiMC. Il faut donc retirer les jars Simulated, Aeronautics
et Offroad installés séparément.

## Changements du port

- `fa04883` — enregistre le composant TIRE et transporte la profondeur d'ombre de la mer
  dans la couleur.
- `467a8cf` — calcule la profondeur d'ombre de la mer depuis la distance de vue.
- `e1ffb0a` — transporte l'UV d'ombre dans l'attribut de lightmap.
- `582ad1a` — étale la profondeur de la mer avec la force de `spread`.
- `3597abc` — lit la vitesse de roue depuis le paquet de snapshot.
- `38f45e8` — mesure la vitesse de roue entre deux pas de pose du client.
- `5a39f4d` — intègre l'angle de roue avec une seule convention d'unité.
- `38bdbea` — prend l'angle de roue depuis la distance parcourue par la pose dessinée.
- `72fcc22`, `cbb1200`, `c2c1041` — documentent l'état de l'End Sea, les trois
  différences testées avec Sable, et le test emballé qui ne compile pas.
- `edfdcfc` — cible Minecraft 26.4.1 sur Fabric (Fabric API 0.170.0+26.4.1, version
  1.3.2-port.1+mc26.4.1).

## Tests fonctionnels 26.4.1

- Lance-plongeur et corde : OK.
- Assemblage (assembler + honey glue + deployer) : l'ensemble tombe.
- Swivel bearing : tourne.
- Moteur à charbon + propeller bearing : pousse le joueur.
- Redstone accumulator, laser, optical sensor, rope winch, springs et diodes : OK.
- 32 shaders natifs chargés.
- Aucune exception dans le journal.

Incertain : les interactions souris réelles (creative physics staff, honey glue en main,
overlays) ne sont pas testables via MCP. L'End Sea n'est toujours pas peint.

Mesures de la session 26.4, avant la passe 26.4.1 :

- Roue (commit `38bdbea`) : l'angle vient de la distance parcourue par la pose interpolée
  (`ClientSubLevel.renderPose()`), sans lissage. Mesure en jeu : **23,892 blocs roulés
  pour 24,606 blocs parcourus, soit 2,9 % d'écart**. Les vitesses de snapshot sont
  conservées côté client (`ClientSubLevel.getLatestNetworkedVelocity()`).
- End Sea : la cible d'ombre est allouée, effacée à (0,0,0,0) avec profondeur 0 à chaque
  image, la passe d'ombre écrit dedans, et `Sampler2` la lit. La constante 0,25 lue à
  l'écran vaut 48/255 après mélange additif. L'emprise des sommets soumis à la passe est
  x [0 ; 16], y [0 ; 2], z [0 ; 16], 11 sections, 8776 sommets. Les couches de mer
  s'affichent (valeurs sombres de 10 à 90), mais **aucune mer visible n'a pu être obtenue**.
  À −45 : moyennes de la région centrale 11,5 / 12,3 / 9,7 ; à −60 : 23,3 / 19,0 / 29,1 ;
  sans caster : 11,5 / 12,3 / 9,7. Le caster change la sortie, mais le pixel central reste
  (0, 0, 0). Le test du dépôt `PackagedEndSeaVisible` n'a pas pu être lancé : ses pilotes
  ne compilent pas sur 26.4 (50 erreurs, dont `CommandEncoder.copyTextureToBuffer` et
  `ScreenEvents.afterExtract`).
- L'audit de gameplay complet (`GAMEPLAY_AUDIT.md`) date de la 26.3 et n'a pas été
  rejoué sur 26.4 ni sur 26.4.1.

## Ce qui reste ouvert

- L'End Sea ne se peint pas. Les couches échantillonnent la mauvaise zone de la cible.
- Piste restante : déplacer la passe d'ombre avant `LevelRenderer.render`, à un point où
  aucune passe n'est ouverte. `SimpleSubLevelGroupRenderer.renderGroup` lève
  `IllegalStateException` à `END_MAIN` et à HEAD.
- Le test `PackagedEndSeaVisible` demande des pilotes portés en 26.4, et un `client.args`
  qui existe désormais mais dont les sources ne compilent pas.
- La copie exacte de la passe de Sable a été testée et retirée : elle ne peint pas la mer.
- Non testé : les interactions souris réelles (creative physics staff, honey glue en main,
  overlays), un vol complet et Ponder sur 26.4.1.

## Rappel

Rien n'est fusionné dans la branche par défaut. Ce fork vit sur `port/26.4`.

Original work: Simulated Team. Preserve `LICENSE.md` and upstream attribution.
