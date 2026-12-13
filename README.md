# Create Aeronautics — Fabric 26.4

Le projet Simulated, Aeronautics et Offroad est un seul ensemble : il s'installe avec un
seul jar, l'Aeronautics Bundle. Le bundle contient Simulated (blocs et composants),
Aeronautics (aéronefs) et Offroad (véhicules terrestres).

## Le portage

Ce dépôt est un fork de Killian (PandaRouxGK). La branche de travail est `port/26.4`.
Elle porte l'ensemble de Minecraft 26.3 vers Minecraft 26.4 sur Fabric. Rien n'est
fusionné dans la branche par défaut (`26.3`).

## L'amont

- Projet d'origine : Simulated Team (Simulated, Aeronautics, Offroad), licence dans
  `LICENSE.md`.
- Modèle de dépôt : `nedogimov-m/Simulated-Fabric`, branche 26.3.
- Repris : les trois composants, leurs namespaces et leurs points d'entrée Fabric, la
  physique Rapier via Sable, et la configuration par monde.
- Ce projet ne reconstruit jamais Create. Il lui faut le jar Create 26.4 déjà construit.

## Versions du parc

Minecraft 26.4, Fabric Loader 0.20.1, Loom 1.19.7, Fabric API 0.169.3+26.4, Sodium
mc26.4-0.9.4-fabric, Java 25, backend Vulkan, GPU Intel Arc A750.

## Build

```sh
(cd ../sable && ./gradlew assemble --no-configuration-cache)
./gradlew assemble --no-configuration-cache
```

Il faut le jar Create 26.4 dans `../26_3_porting/build/libs/`, ou le passer avec
`-Pcreate_jar=/chemin/vers/create-fabric.jar`. Sortie :
`build/libs/aeronautics-bundle-fabric-26.4-1.3.2-port.1+mc26.4.jar`.

## Le jar

- Fichier : `build/libs/aeronautics-bundle-fabric-26.4-1.3.2-port.1+mc26.4.jar`
- Taille : 32 457 553 octets
- SHA-256 : `6e5ea1d38a0583f57877232bd7dd2663ae164e9960f6ac1888fdf06a1972f9a9`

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

## Tests en jeu

Roue (commit `38bdbea`) : l'angle vient de la distance parcourue par la pose interpolée
(`ClientSubLevel.renderPose()`), sans lissage. Mesure en jeu : **23,892 blocs roulés pour
24,606 blocs parcourus, soit 2,9 % d'écart**. Les vitesses de snapshot sont conservées
côté client (`ClientSubLevel.getLatestNetworkedVelocity()`).

End Sea : la cible d'ombre est allouée, effacée à (0,0,0,0) avec profondeur 0 à chaque
image, la passe d'ombre écrit dedans, et `Sampler2` la lit. La constante 0,25 lue à
l'écran vaut 48/255 après mélange additif. L'emprise des sommets soumis à la passe est
x [0 ; 16], y [0 ; 2], z [0 ; 16], 11 sections, 8776 sommets. Les couches de mer
s'affichent (valeurs sombres de 10 à 90), mais **aucune mer visible n'a pu être obtenue**.

À −45 : moyennes de la région centrale 11,5 / 12,3 / 9,7 ; à −60 : 23,3 / 19,0 / 29,1 ;
sans caster : 11,5 / 12,3 / 9,7. Le caster change la sortie, mais le pixel central reste
(0, 0, 0). Le test du dépôt `PackagedEndSeaVisible` n'a pas pu être lancé : ses pilotes
ne compilent pas sur 26.4 (50 erreurs, dont `CommandEncoder.copyTextureToBuffer` et
`ScreenEvents.afterExtract`).

Vérifié aussi : la glue, la physique et le composant TIRE ne sont pas touchés par ce
chantier. L'audit de gameplay complet (`GAMEPLAY_AUDIT.md`) date de la 26.3 et n'a pas
été rejoué sur 26.4.

Non vérifié sur 26.4 : un vol complet, les interactions item en main, Ponder et la
conservation de source.

## Ce qui reste ouvert

- L'End Sea ne se peint pas. Les couches échantillonnent la mauvaise zone de la cible.
- Piste restante : déplacer la passe d'ombre avant `LevelRenderer.render`, à un point où
  aucune passe n'est ouverte. `SimpleSubLevelGroupRenderer.renderGroup` lève
  `IllegalStateException` à `END_MAIN` et à HEAD.
- Le test `PackagedEndSeaVisible` demande des pilotes portés en 26.4, et un `client.args`
  qui existe désormais mais dont les sources ne compilent pas.
- La copie exacte de la passe de Sable a été testée et retirée : elle ne peint pas la mer.

## Rappel

Rien n'est fusionné dans la branche par défaut. Ce fork vit sur `port/26.4`.

Original work: Simulated Team. Preserve `LICENSE.md` and upstream attribution.
