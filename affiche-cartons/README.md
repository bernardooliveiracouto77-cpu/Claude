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

### Son

- `video-cartons.mp4` : voix off, bruitages et musique.
- `video-cartons-sans-musique.mp4` : voix off et bruitages seulement.

La voix (voix française « Voix pour Claude. » créée avec Voice Design, modèle multilingue), les bruitages et la boucle musicale sont générés avec l'API ElevenLabs. Les fichiers bruts sont dans `audio/sources/`, le texte dans `audio/lines.json`, les instants de calage dans `audio/mix.py`.

Pour remixer : `audio/mix.py` attend les clips débarrassés de leur silence de début dans un dossier `trim/` (en WAV, via `ffmpeg … -af silenceremove=start_periods=1:start_threshold=-45dB`), puis `python3 mix.py sortie.wav music`.

## QR code vers la vidéo

L'affiche porte en haut à droite un QR code, sans légende, qui ouvre la version légère de la vidéo (`video-cartons-leger.mp4` : 960 × 540, 30 i/s, son mono, environ 600 Ko). Elle est servie par jsDelivr, un CDN gratuit qui reprend les fichiers publics de GitHub. Le lien vise un commit précis, donc il ne change pas :

https://cdn.jsdelivr.net/gh/bernardooliveiracouto77-cpu/Claude@c3e7c9fef23d37d2de029feed57eb97fd7d6c1aa/affiche-cartons/video-cartons-leger.mp4

Le QR code seul est dans `qr-video.svg`. Le lien ne marche que si le dépôt reste public.

### Versions A4 séparées

- `affiche-cartons-A4.pdf` : l'affiche en A4 paysage, sans QR code (`node render.cjs x.png 1 --pdf affiche-cartons-A4.pdf --a4 --no-qr`).
- `qr-code-A4.pdf` : le QR code seul, 12 cm, centré sur une page A4 portrait (`node render-qr.cjs qr-video.svg qr-code-A4.pdf 120`).
- `qr-code-2cm.pdf` : trois QR codes de 2 × 2 cm alignés en haut d'une page A4, chacun dans un cadre de découpe en pointillés, à coller sur la fiche (`node render-qr.cjs qr-video.svg qr-code-2cm.pdf 20 --coin --n=3`). Imprimer à 100 %.
