# Lucky

Lucky, un spitz nain blanc, en combat de boss. Le même combat sur Forge et sur Bedrock.

Forge :

- **Minecraft 26.3**, Forge 66.1.5, Java 25 : `lucky-26.3/build/libs/lucky-26.3-1.3.3.jar`
- **Minecraft 1.20.1**, Forge 47.4.29, Java 17 : `lucky-1.20/build/libs/lucky-1.20.1-1.3.3.jar`
- **Minecraft 1.18.2**, Forge 40.3.12, Java 17 : `build/libs/lucky-1.3.3.jar`
- **Minecraft 1.16.5**, Forge 36.2.39, Java 8 : `lucky-1.16/build/libs/lucky-1.16.5-1.3.3.jar`
- **Minecraft 1.12.2**, Forge 14.23.5.2847 (ou une 14.23.5 plus récente, dont la 14.23.5.2860 recommandée), Java 8 : `lucky-1.12/build/libs/lucky-1.12.2-1.2.1.jar`
- **Minecraft 1.7.10**, Forge 10.13.4.1614, Java 8 : `lucky-1.7/build/libs/lucky-1.7.10-1.2.1.jar`

Bedrock :

- **Minecraft Bedrock 1.26.30** ou plus récent : `lucky-bedrock/Lucky-1.2.2.mcaddon`

La 26.3 ne charge pas sur 26.2 ni sur 26.4. La 1.20.1 ne charge pas sur 1.20.2, 1.20.4 ou 1.21. La 1.16.5 ne charge pas sur 1.16.1 à 1.16.4, la 1.12.2 ne charge pas sur 1.12.1, et la 1.7.10 ne charge pas sur les 1.7 plus anciennes. Le gameplay est le même : musique de boss, éclairs au corps à corps, esquives fréquentes, armure de fourrure, compagnon après la victoire. Chance et netherite existent en 26.3, comme en 1.20.1.

Il est petit, rond, et beaucoup trop sûr de lui. La barre de vie porte son nom. Sous 50 % de vie il retrousse les babines, accélère, et appelle des boules de poils. Sous 25 %, il part en zoomies. Une fois battu, le sifflet le rappelle comme compagnon. Sa fourrure se porte.

## Installer

26.3 : installe [Forge 26.3](https://files.minecraftforge.net/net/minecraftforge/forge/index_26.3.html) (compilé pour **Forge 66.1.5**), lance le jeu une fois, puis copie `lucky-26.3/build/libs/lucky-26.3-1.3.3.jar` dans `mods`. Java 25.

1.20.1 : installe [Forge 1.20.1](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html) (compilé pour **Forge 47.4.29**), lance le jeu une fois, puis copie `lucky-1.20/build/libs/lucky-1.20.1-1.3.3.jar` dans `mods`. Java 17.

1.18.2 : installe [Forge 1.18.2](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.18.2.html) (compilé pour **Forge 40.3.12**), lance le jeu une fois, puis copie `build/libs/lucky-1.3.3.jar` dans `mods`. Java 17.

1.16.5 : installe [Forge 1.16.5](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.16.5.html) (compilé pour **Forge 36.2.39**), lance le jeu une fois, puis copie `lucky-1.16/build/libs/lucky-1.16.5-1.3.3.jar` dans `mods`. Java 8.

1.12.2 : installe [Forge 1.12.2](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.12.2.html) (la **14.23.5.2860** convient), lance le jeu une fois, puis copie `lucky-1.12/build/libs/lucky-1.12.2-1.2.1.jar` dans `mods`. Pas le jar `*-dev.jar`. Java 8.

1.7.10 : installe [Forge 1.7.10](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.7.10.html) (la **10.13.4.1614** convient), lance le jeu une fois, puis copie `lucky-1.7/build/libs/lucky-1.7.10-1.2.1.jar` dans `mods`. Pas le jar `*-dev.jar`. Java 8.

Bedrock : double-clique sur `lucky-bedrock/Lucky-1.2.2.mcaddon` (Windows), ou ouvre le fichier sur téléphone. Sur la console, importe le fichier depuis le stockage. Active le pack de comportement **Lucky** sur le monde : le pack de ressources vient avec. Minecraft Bedrock **1.26.30** ou plus récent. L'API `@minecraft/server` **2.9.0** est stable, il n'y a pas d'expérience « API bêta » à cocher. Si le jeu demande d'autoriser les scripts, accepte. Si une ancienne copie du pack est encore dans le monde, enlève-la avant d'activer la 1.2.2.

Le pack se reconstruit avec les deux dossiers déjà dans `lucky-bedrock` :

```bash
cd lucky-bedrock
zip -r Lucky-1.2.2.mcaddon Lucky_BP Lucky_RP
```

## Lancer le combat

En survie, fabrique un **sifflet** :

- 2 lingots de fer
- 1 pépite d'or
- 1 os

Utilise-le. Lucky apparaît devant toi et te prend pour un jouet. Le sifflet est consommé. En mode Paisible, il refuse de venir.

Le coup fatal rend le sifflet. Ensuite :

- **Utiliser** le sifflet rappelle Lucky comme compagnon. Il te suit, mord les monstres, aboie, et revient si tu le rappelles de loin. Un clic droit le fait s'asseoir.
- **Accroupi + utiliser** relance le combat. Le sifflet n'est plus consommé.

En créatif, l'œuf d'apparition `Lucky` est dans l'onglet du même nom. `/summon lucky:lucky` marche en 1.12.2 et après, et aussi sur Bedrock. En 1.7.10, la commande est `/summon Lucky`. Un joueur en créatif n'est pas une cible : passe en survie pour le combat. Sur Bedrock, il n'y a pas d'onglet créatif « Lucky » : le sifflet et l'armure sont dans Équipement, les poils et la balle dans Objets, les œufs avec les autres œufs. `/give @s lucky:whistle` donne le sifflet.

## Le combat

| Attaque | Ce que ça fait |
| --- | --- |
| Morsure | Au contact, rapide. Plus encore quand il est furieux. |
| Bond | Il se jette et mord plus fort à l'arrivée. |
| Aboiement | Onde qui blesse, repousse et ralentit. |
| Tornade de poils | Il tourne sur lui-même et blesse autour. Les coups portés pendant la tornade sont réduits. |
| Balle qui couine | Projectile qui rebondit. Trois balles d'un coup une fois furieux. |
| Zoomies | Sous 25 % de vie : il file en cercle et mord au passage. |
| Éclair | Toutes les quelques secondes, même au corps à corps. Un cercle d'étincelles marque le sol, puis la foudre tombe. Écarte-toi. Une fois furieux, un second cercle apparaît devant toi. |
| Esquive | Il disparaît souvent pour éviter un coup, et aussi de lui-même pendant le combat. La tornade de poils et l'incantation de l'éclair l'en empêchent. |
| Boules de poils | Petits spitz invoqués à 50 %, puis encore à 25 %. Ils disparaissent avec lui, ou au bout de 45 secondes. |

Tant que Lucky le boss est vivant dans les environs, sa musique de combat se lance et boucle. Elle s'éteint quand le combat se termine. Le compagnon ne la déclenche pas. En 1.7.10, la musique du jeu se tait pendant le combat, et les messages du boss arrivent dans le chat : cette version n'a pas de barre d'action. La barre de vie du boss ne change pas de couleur, seul le nom change.

Les éclairs choquent et enflamment ce qui reste dans le cercle. Ils ne mettent pas le feu aux blocs.

Il ne brûle pas au soleil, ne subit pas les dégâts de chute, ignore sa propre foudre, et ne disparaît pas si tu t'éloignes. La difficulté du monde change ses points de vie et ses dégâts. Par défaut il a 250 cœurs, une morsure lourde, beaucoup d'armure, et il en gagne encore sous 50 % de vie.

Butin : collier (si tu portes le coup fatal), une bonne poignée de poils de spitz, des balles, et un sifflet. Le collier, gardé dans l'inventaire, donne Chance I. Il ne se fabrique pas. En 1.7.10, l'effet Chance n'existe pas encore : le collier donne Saut I à la place.

## Armure de fourrure

Les poils se cousent comme du cuir. Le set complet coûte 24 poils : 5 pour le casque, 8 pour le plastron, 7 pour les jambières, 4 pour les bottes.

Chaque pièce dépasse le netherite, ajoute deux cœurs, et ne brûle pas. Les quatre ensemble donnent Force II, Vitesse II, Résistance II, Régénération et Chance II. On la répare avec des poils. En 1.7.10, le netherite et la Chance n'existent pas : la fourrure dépasse le diamant, et le set complet donne Saut II à la place de Chance II.

Réglages dans `config/lucky-common.toml` en 26.3, 1.16.5, 1.18.2 et 1.20.1, et dans `config/lucky.cfg` en 1.12.2 et 1.7.10 (vie, dégâts, armure, nombre de boules de poils). Un redémarrage est nécessaire. Si le fichier existe déjà, les anciennes valeurs restent : monte `maxHealth`, `attackDamage` et `armor` à la main, ou supprime le fichier pour reprendre les défauts.

Sur Bedrock, il n'y a pas de fichier toml. Le nombre de boules de poils est `PUP_COUNT` dans `lucky-bedrock/Lucky_BP/scripts/config.js`. La vie, la morsure et l'armure de base sont dans `lucky-bedrock/Lucky_BP/entities/lucky.json` (groupes `lucky:health_*` et `lucky:stats_*`). `ATTACK_DAMAGE` dans `config.js` doit rester aligné : la morsure lit le JSON, le bond et les zoomies lisent le script. Facile : 400 points de vie et morsure 11,9. Normal : 500 et 14. Difficile : 625 et 16,1. Sous 50 %, la morsure est multipliée par 1,45, l'armure passe à 18 et il accélère.

Bedrock n'a pas la robustesse d'armure (toughness) ni le recul par pièce du netherite Java. Chaque pièce reste au-dessus du netherite en protection (6, 10, 12 et 6), ajoute deux cœurs, et ne brûle pas. Le set complet donne les mêmes effets, Chance comprise. La barre de boss change de nom (Lucky, Lucky furieux, Lucky zoomies) mais pas de couleur. L'éclair est une frappe d'étincelles : il choque et enflamme les créatures dans le cercle, pas les blocs.

## Statue de laine

Sur **26.3**, **1.20.1**, **1.18.2** et **1.16.5**, une statue géante de Lucky en laine blanche apparaît très rarement sur la terre ferme de l'Overworld. Les chunks déjà générés ne la reçoivent pas : il faut explorer des terres nouvelles. Le socle en briques de pierre a trois coffres au butin volontairement trop fort (netherite enchantée bien au-delà du niveau normal, totems, pommes d'or enchantées, armure de fourrure, sifflet) et quatre spawners de boules de poils, qui marchent même en plein jour. En moyenne, une statue dans un disque de 50 000 blocs de rayon sur la terre ferme.

## Compiler

26.3, Java 25, dans `lucky-26.3`. Gradle peut démarrer avec Java 21 : le build télécharge ensuite le JDK 25.

```bash
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64   # ou un JDK 25
cd lucky-26.3
./gradlew build
```

Le jar est `lucky-26.3/build/libs/lucky-26.3-1.3.3.jar`.

1.20.1, Java 17, dans `lucky-1.20` :

```bash
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64   # adapte le chemin
cd lucky-1.20
./gradlew build
```

Le jar est `lucky-1.20/build/libs/lucky-1.20.1-1.3.3.jar`.

1.18.2, Java 17, à la racine du projet :

```bash
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64   # adapte le chemin
./gradlew build
```

Le jar est `build/libs/lucky-1.3.3.jar`. `./gradlew runClient` ouvre le jeu de développement.

1.16.5, Java 8, dans `lucky-1.16` :

```bash
export JAVA_HOME=/usr/lib/jvm/java-8-openjdk-amd64
cd lucky-1.16
./gradlew build
```

Le jar est `lucky-1.16/build/libs/lucky-1.16.5-1.3.3.jar`.

1.12.2, dans `lucky-1.12`. Gradle se lance avec Java 17, le mod produit reste en Java 8 :

```bash
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64
cd lucky-1.12
./gradlew build
```

Le jar à mettre dans `mods` est `lucky-1.12/build/libs/lucky-1.12.2-1.2.1.jar`.

1.7.10, dans `lucky-1.7`. Gradle se lance avec Java 17, le mod produit reste en Java 8 :

```bash
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64
cd lucky-1.7
./gradlew build
```

Le jar à mettre dans `mods` est `lucky-1.7/build/libs/lucky-1.7.10-1.2.1.jar`.

Les textures se régénèrent avec `python3 tools/gen_textures.py`. L'aperçu du modèle (hors jeu) est `python3 tools/preview_model.py`.

Le code du mod est sous licence MIT. Lucky appartient à NiferX.
