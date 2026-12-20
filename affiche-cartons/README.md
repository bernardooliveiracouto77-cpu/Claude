# Affiche « Cartons : pensez à les préparer ! »

- `affiche-cartons.png` : rendu final, 4800 × 3393 px (format A, imprimable en A4 ou A3 sans recadrage).
- `affiche-cartons.pdf` : version vectorielle A3 paysage pour l'impression.

Les illustrations sont dessinées en code (`src/engine.js` : mini moteur 3D vectoriel, même caméra et même lumière pour toutes les scènes ; `src/scenes.js` : les cinq scènes). La mise en page est dans `src/index.html`.

Pour régénérer les fichiers :

```sh
node render.cjs affiche-cartons.png 3 --pdf affiche-cartons.pdf
```

Polices : Gabarito (SIL Open Font License) et l'icône « recycling » de Material Symbols (Apache 2.0).

## Vidéo motion design

`video-cartons.mp4` : 1920 × 1080, 60 i/s, 26,5 s, H.264. Elle reprend les illustrations de l'affiche et les anime : découpe, deux pliages, dépôt dans le conteneur, puis la comparaison rangé / en désordre.

Sources : `src/video.html` et `src/video.js`. L'animation est calculée image par image (`renderFrame(t)`), donc le rendu est identique à chaque fois.

```sh
node render-video.cjs video-cartons.mp4 60          # vidéo complète (ffmpeg requis)
node render-video.cjs --stills 5,12,22 dossier/     # images de contrôle
```
