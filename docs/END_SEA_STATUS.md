# End Sea — état au 13 décembre 2026 (branche `port/26.4`)

## Ce qui marche

La roue de l'off-road est close : l'angle vient de la distance parcourue par la pose interpolée
(`ClientSubLevel.renderPose()`), sans lissage, et mesure 23,892 blocs roulés pour 24,606 blocs
parcourus, soit **2,9 % d'écart** (commit `38bdbea`). Les vitesses de snapshot sont conservées côté
client (`ClientSubLevel.getLatestNetworkedVelocity()`, commits `275f587` et `3597abc`). La glue, la
physique et le composant TIRE ne sont pas touchés par ce chantier. Côté End Sea, la chaîne est
établie de bout en bout : la cible d'ombre est allouée, effacée à (0,0,0,0) et profondeur 0 à chaque
image, la passe d'ombre écrit dedans, `Sampler2` la lit (constante 0,25 lue à l'écran à 48/255 après
mélange additif), le halo de `spread` porte maintenant la profondeur du voisin le plus fort au lieu
d'une profondeur nulle (commit `582ad1a`), et l'UV d'ombre est calculé côté Java puis transporté par
l'attribut `UV2` (commit `e1ffb0a`). Le test de visibilité existe déjà dans le dépôt :
`tools/port-tests/PackagedEndSeaVisible.java`, avec ses seuils (profondeur ≥ 64, force ≥ 64, couleur
de mer ≥ 16) — il n'a pas été exécuté.

## Ce qui ne marche pas

**L'End Sea ne se peint pas.** Les couches de mer s'affichent bien (valeurs sombres entre 10 et 90),
mais elles échantillonnent la mauvaise zone de la cible, et aucune preuve de mer visible n'a pu être
obtenue. Mesures qui encadrent le défaut, toutes avec un joueur vivant (health 20) et stable à
(0,5 ; −60 ; 40,5), vérifié deux fois avant chaque capture : l'emprise des sommets soumis à la passe
d'ombre est **x [0 ; 16], y [0 ; 2], z [0 ; 16], 11 sections, 8776 sommets**, donc la plaque et non
tout le sous-niveau ; `scale = (1 ; 1 ; 1)` sur chaque section, donc **aucun facteur d'échelle à
retrouver** ; l'origine de la passe et `camera.pos` coïncident (`origin = floor(camera)`) ; l'UV
calculé côté Java vaut `uMin = −0,0020`, `uMax = 0,9980`. Mais le relevé « cible en plein écran »
donne **99,2 % de pixels non nuls, barycentre (0,4977 ; 0,5021), étendue 0 → 1 sur les deux axes**,
un chiffre identique à chaque essai et incompatible avec une plaque de 16 blocs dans une ortho de
256 (0,39 % attendu). Cette sonde est donc fausse : elle lit probablement l'écran et non la cible.
Pistes écartées par la mesure : le rayon de `spread` (10 texels = 0,98 %, il ne peut pas remplir la
cible), l'empaquetage std140 de l'uniform block (le `Layout` de Veil est std140 et les cinq `float`
tombent aux bons offsets), l'échelle des sections (1,0), et le rendu de groupe des sous-niveaux
(voir ci-dessous).

## Ce qui reste à essayer

Deux pistes seulement, dans cet ordre. **Un point de hook en amont de la frame** : en 26.4 la passe
du niveau reste ouverte de `LevelRenderer.render` HEAD jusqu'à la fin de la frame, y compris à
`VeilRenderLevelStageEvent.Stage.END_MAIN` ; appeler `SimpleSubLevelGroupRenderer.renderGroup` à
`END_MAIN` lève `IllegalStateException: Close the existing render pass before performing additional
commands`, et le même appel à HEAD lève la même exception (mesuré deux fois). Il faut donc trouver un
point où aucune passe n'est ouverte, avant `LevelRenderer.render`, et y déplacer la passe d'ombre
entière. **La copie exacte de la passe de Sable** : `SableSkyLightShadows` tourne en 26.4 au même
point (LevelRenderer HEAD) avec la même architecture que le port, et deux différences ont été
relevées : Sable tourne la vue avec `rotationX(+π/2)` là où le port utilise `−π/2`, et surtout Sable
calcule son UV avec l'axe z **inversé** —
`((pos.xz − SableShadowOrigin.xz) * vec2(1.0, -1.0) + R) / (2R)` — et lit la profondeur via
`SableShadowOrigin` passé en uniform (l'offset = origine − caméra), pas via une reconstruction depuis
`Position`. Cette formule a été appliquée au vertex shader des couches mais **pas encore validée** :
le test de la constante (0,7 ; 0,2 ; 0,1) écrit dans la passe et lu au centre de l'écran par les
couches rend **(19, 13, 26)**, c'est-à-dire du noir et non la constante, donc l'UV tombe encore à
côté du caster. Prochaine mesure à faire : écrire la constante sur toute la cible (sans dépendre de
la géométrie) pour séparer « le sampler est bon » de « l'UV est bon ».

## Addendum du 13 décembre : les trois différences de Sable, testées ensemble

Les trois écarts relevés dans `SableSkyLightShadows` ont été appliqués en une fois — rotation de vue
`+π/2` (au lieu de `−π/2`), axe z inversé dans l'UV (`vec2(1.0, -1.0)`), origine passée par l'uniform
`OriginOffset` (origine − caméra) au lieu d'une reconstruction — puis mesurés sur `simulated-test`
avec un joueur vivant en spectateur, plateforme posée, position vérifiée. Résultat : **le test du
dépôt `PackagedEndSeaVisible` n'a pas pu être lancé** — il passe par `tools/run_packaged_smoke.py`,
qui exige un `client.args` natif (`mods/veil/build/native-sodium-verification/client.args`) absent de
cette machine. La mesure a donc été faite à la place sur les trois captures `sea_-45`, `sea_-60` et
`sea_nocaster` : moyennes de la région centrale (35–65 % × 35–75 %) de **11,5 / 12,3 / 9,7** à −45,
**23,3 / 19,0 / 29,1** à −60, **11,5 / 12,3 / 9,7** sans caster. La caster change donc bien la
sortie, mais **aucune mer n'apparaît** : la capture ne montre qu'une plaque sombre sur fond noir, et
le pixel central vaut (0, 0, 0). Les trois différences ont été **retirées** ; l'état final reste
`72fcc22`. La piste « copie exacte de Sable » est donc testée et négative en l'état ; il reste la
piste du point de hook en amont de la frame, et l'exécution du test du dépôt sur une machine qui a un
`client.args`.

## Addendum 2 : le harnais du dépôt bloque sur ses propres pilotes

`mods/veil/build/native-sodium-verification/client.args` a été produit (JVM, classpath de 74 jars,
`-Dfabric.gameJarPath`, `--gameDir simulated-test`, index d'assets et identité de `tools/launch-ip.sh`),
et `tools/run_packaged_smoke.py --side client --client-checks endsea-visible` démarre. Il s'arrête
avant le jeu : **ses sources de pilote ne compilent pas sur 26.4**, 50 erreurs, dont
`CommandEncoder.copyTextureToBuffer(GpuTexture, GpuBuffer, long, int)` (signature changée) et
`ScreenEvents.afterExtract(screen).register(...)` (lambda d'arité différente). Le test
`PackagedEndSeaVisible` est donc **inutilisable en l'état** : il faudrait d'abord porter ces pilotes.
Aucun chiffre de profondeur, de force ou de couleur n'a pu être obtenu par cette voie ; les seules
mesures restent celles des captures, qui ne montrent pas la mer.

