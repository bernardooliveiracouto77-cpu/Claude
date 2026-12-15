# Photos des montres

Les photos sont dans `app/src/main/assets/photos/`, une par vue, nommées `<id>.jpg`
(vue de dos : `<id>-back.jpg`). Le fond de chaque photo est prélevé dans son coin pour que
l'écrin se confonde avec elle : garder des photos sur fond uni.

Pour ajouter une montre : déposer la photo, puis ajouter une entrée dans
`app/src/main/java/com/chronix/app/data/Catalog.kt` avec le même nom dans `photos`.
