package com.chronix.app.data

private fun specs(vararg pairs: Pair<String, String>) = pairs.map { Spec(it.first, it.second) }

const val PATEK = "Patek Philippe"
const val AP = "Audemars Piguet"
const val VC = "Vacheron Constantin"
const val MONTBLANC = "Montblanc"

/**
 * Catalogue de la vitrine.
 * Patek Philippe : prix publics relevés sur le site de la maison.
 * Audemars Piguet et Vacheron Constantin : prix non publiés, estimations TTC.
 */
object Catalog {
    val brands = listOf(PATEK, AP, VC)

    val watches: List<Watch> = listOf(
        // ——— Patek Philippe ———
        Watch(
            id = "patek-5811-1g", brand = PATEK, collection = "Nautilus", name = "Nautilus",
            reference = "5811/1G-001", caseInfo = "41 mm · or gris", price = 76_700, officialPrice = true,
            description = "Héritière de la 5711, la 5811 reprend le boîtier en forme de hublot dessiné en 1976 par Gérald Genta. " +
                "Taillée dans l'or gris, elle porte le cadran bleu soleillé dégradé noir au décor horizontal embossé qui a fait la légende de la collection.",
            specs = specs(
                "Boîtier" to "Or gris 18 carats, fond saphir",
                "Diamètre" to "41 mm",
                "Épaisseur" to "8,2 mm",
                "Mouvement" to "Mécanique à remontage automatique",
                "Calibre" to "26-330 S C",
                "Réserve de marche" to "35 à 45 heures",
                "Étanchéité" to "12 bar (120 m)",
                "Cadran" to "Bleu soleillé dégradé noir, décor horizontal embossé",
                "Bracelet" to "Or gris, boucle déployante Nautilus",
                "Fonctions" to "Heures, minutes, seconde centrale, date",
            ),
            photos = listOf("patek-5811-1g", "patek-5811-1g-back"),
        ),
        Watch(
            id = "patek-5167a", brand = PATEK, collection = "Aquanaut", name = "Aquanaut",
            reference = "5167A-001", caseInfo = "40,8 mm · acier", price = 25_500, officialPrice = true,
            description = "Lancée en 1997, l'Aquanaut prolonge la silhouette du Nautilus dans un registre plus contemporain : " +
                "cadran à motif en relief, chiffres appliqués luminescents et bracelet en composite au dessin assorti.",
            specs = specs(
                "Boîtier" to "Acier, fond saphir",
                "Diamètre" to "40,8 mm",
                "Épaisseur" to "8,1 mm",
                "Mouvement" to "Mécanique à remontage automatique",
                "Calibre" to "26-330 S C",
                "Réserve de marche" to "35 à 45 heures",
                "Étanchéité" to "12 bar (120 m)",
                "Cadran" to "Noir dégradé, motif en relief, chiffres appliqués luminescents",
                "Bracelet" to "Composite noir, boucle déployante",
                "Fonctions" to "Heures, minutes, seconde centrale, date",
            ),
            photos = listOf("patek-5167a", "patek-5167a-back"),
        ),
        Watch(
            id = "patek-6119r", brand = PATEK, collection = "Calatrava", name = "Calatrava",
            reference = "6119R-001", caseInfo = "39 mm · or rose", price = 35_100, officialPrice = true,
            description = "La Calatrava incarne depuis 1932 le dessin pur de la montre ronde. " +
                "La 6119 renoue avec la lunette clous de Paris et abrite un calibre à remontage manuel visible au travers du fond saphir.",
            specs = specs(
                "Boîtier" to "Or rose 18 carats, lunette clous de Paris, fond saphir",
                "Diamètre" to "39 mm",
                "Épaisseur" to "8,08 mm",
                "Mouvement" to "Mécanique à remontage manuel",
                "Calibre" to "30-255 PS",
                "Réserve de marche" to "Environ 65 heures",
                "Étanchéité" to "3 bar (30 m)",
                "Cadran" to "Argenté crème, index appliqués or rose",
                "Bracelet" to "Alligator brun chocolat",
                "Fonctions" to "Heures, minutes, petite seconde",
            ),
            photos = listOf("patek-6119r", "patek-6119r-back"),
        ),
        Watch(
            id = "patek-5205g", brand = PATEK, collection = "Complications", name = "Quantième Annuel",
            reference = "5205G-013", caseInfo = "40 mm · or gris", price = 62_900, officialPrice = true,
            description = "Invention de la maison en 1996, le quantième annuel n'exige qu'une correction par an, à la fin février. " +
                "Jour, date et mois s'affichent en guichets autour des phases de lune et de l'indication 24 heures.",
            specs = specs(
                "Boîtier" to "Or gris 18 carats, fond saphir",
                "Diamètre" to "40 mm",
                "Épaisseur" to "11,36 mm",
                "Mouvement" to "Mécanique à remontage automatique",
                "Calibre" to "324 S QA LU 24H/303",
                "Réserve de marche" to "35 à 45 heures",
                "Étanchéité" to "3 bar (30 m)",
                "Cadran" to "Bleu soleillé dégradé noir",
                "Bracelet" to "Alligator noir",
                "Fonctions" to "Quantième annuel : jour, date, mois ; phases de lune ; indication 24 heures",
            ),
            photos = listOf("patek-5205g", "patek-5205g-back"),
        ),
        Watch(
            id = "patek-5270p", brand = PATEK, collection = "Grandes Complications", name = "Chronographe Quantième Perpétuel",
            reference = "5270P-014", caseInfo = "41 mm · platine", price = 232_600, officialPrice = true,
            description = "Chronographe et quantième perpétuel réunis : une association que Patek Philippe cultive depuis 1941. " +
                "Boîtier en platine, cadran vert soleillé dégradé noir et calibre manufacture à remontage manuel.",
            specs = specs(
                "Boîtier" to "Platine 950, fond saphir",
                "Diamètre" to "41 mm",
                "Épaisseur" to "12,4 mm",
                "Mouvement" to "Mécanique à remontage manuel",
                "Calibre" to "CH 29-535 PS Q",
                "Réserve de marche" to "55 à 65 heures",
                "Étanchéité" to "3 bar (30 m)",
                "Cadran" to "Vert soleillé dégradé noir",
                "Bracelet" to "Alligator noir, surpiqûres vertes",
                "Fonctions" to "Chronographe, quantième perpétuel, phases de lune, jour et nuit, années bissextiles",
            ),
            photos = listOf("patek-5270p", "patek-5270p-back"),
        ),

        Watch(
            id = "patek-6300g", brand = PATEK, collection = "Grandes Complications", name = "Grandmaster Chime",
            reference = "6300G-010", caseInfo = "47,7 mm · or gris", price = 2_700_000, officialPrice = false,
            description = "La montre-bracelet la plus compliquée de Patek Philippe : vingt complications réparties sur un boîtier réversible " +
                "en or gris, côté heures et côté calendrier. Cinq modes de sonnerie, dont deux brevets mondiaux, et la première grande sonnerie " +
                "inscrite à la collection courante de la manufacture.",
            specs = specs(
                "Boîtier" to "Or gris 18 carats, réversible, décor clous de Paris",
                "Diamètre" to "47,7 mm",
                "Mouvement" to "Mécanique à remontage manuel, 20 complications",
                "Calibre" to "300 GS AL 36-750 QIS FUS IRM",
                "Cadran" to "Bleu, côté heures et côté calendrier",
                "Bracelet" to "Alligator bleu marine",
                "Fonctions" to "Grande et petite sonnerie, répétition minutes, réveil à sonnerie, répétition de la date, quantième perpétuel instantané, année à quatre chiffres, phases de lune, second fuseau horaire",
            ),
            photos = listOf("patek-6300g", "patek-6300g-back"),
            onRequest = true,
        ),

        // ——— Audemars Piguet ———
        Watch(
            id = "ap-16202st", brand = AP, collection = "Royal Oak", name = "« Jumbo » Extra-plat",
            reference = "16202ST.OO.1240ST.01", caseInfo = "39 mm · acier", price = 38_800, officialPrice = false,
            description = "Descendante directe de la Royal Oak de 1972, la « Jumbo » en conserve les proportions exactes : 39 mm et 8,1 mm d'épaisseur. " +
                "Cadran Petite Tapisserie bleu nuit et calibre extra-plat 7121.",
            specs = specs(
                "Boîtier" to "Acier, lunette octogonale à huit vis, fond saphir",
                "Diamètre" to "39 mm",
                "Épaisseur" to "8,1 mm",
                "Mouvement" to "Mécanique à remontage automatique",
                "Calibre" to "7121",
                "Réserve de marche" to "55 heures",
                "Étanchéité" to "50 m",
                "Cadran" to "Bleu nuit, motif Petite Tapisserie",
                "Bracelet" to "Acier intégré, boucle déployante AP",
                "Fonctions" to "Heures, minutes, date",
            ),
            photos = listOf("ap-16202st"),
        ),
        Watch(
            id = "ap-26240st", brand = AP, collection = "Royal Oak", name = "Chronographe Automatique",
            reference = "26240ST.OO.1320ST.01", caseInfo = "41 mm · acier", price = 47_500, officialPrice = false,
            description = "Le chronographe Royal Oak, redessiné pour les 50 ans de la collection : compteurs mieux espacés, " +
                "cadran Grande Tapisserie et calibre manufacture 4401 à roue à colonnes et fonction flyback.",
            specs = specs(
                "Boîtier" to "Acier, fond saphir",
                "Diamètre" to "41 mm",
                "Épaisseur" to "12,4 mm",
                "Mouvement" to "Chronographe à remontage automatique",
                "Calibre" to "4401",
                "Réserve de marche" to "70 heures",
                "Étanchéité" to "50 m",
                "Cadran" to "Bleu, motif Grande Tapisserie",
                "Bracelet" to "Acier intégré, boucle déployante AP",
                "Fonctions" to "Chronographe flyback, petite seconde, date",
            ),
            photos = listOf("ap-26240st"),
        ),
        Watch(
            id = "ap-77605ok", brand = AP, collection = "Royal Oak Offshore", name = "Automatique",
            reference = "77605OK.OO.A101CA.01", caseInfo = "37 mm · or rose", price = 54_000, officialPrice = false,
            description = "L'Offshore à l'échelle de 37 mm : boîtier en or rose 18 carats, lunette contrastée, " +
                "cadran Méga Tapisserie et bracelet texturé interchangeable.",
            specs = specs(
                "Boîtier" to "Or rose 18 carats, fond saphir",
                "Diamètre" to "37 mm",
                "Mouvement" to "Mécanique à remontage automatique",
                "Étanchéité" to "50 m",
                "Cadran" to "Argenté, motif Méga Tapisserie",
                "Bracelet" to "Textile gris interchangeable",
                "Fonctions" to "Heures, minutes, seconde centrale, date",
            ),
            photos = listOf("ap-77605ok"),
        ),
        Watch(
            id = "ap-royal-oak-qp", brand = AP, collection = "Royal Oak", name = "Quantième Perpétuel",
            reference = null, caseInfo = "41 mm · acier", price = 98_000, officialPrice = false,
            description = "Nouveauté de la collection : le quantième perpétuel Royal Oak accueille le calibre 7138. " +
                "Cadran bleu ton sur ton à motif Grande Tapisserie, pensé pour la lisibilité de chaque indication.",
            specs = specs(
                "Boîtier" to "Acier, fond saphir",
                "Diamètre" to "41 mm",
                "Mouvement" to "Mécanique à remontage automatique",
                "Calibre" to "7138",
                "Cadran" to "Bleu ton sur ton, motif Grande Tapisserie",
                "Bracelet" to "Acier intégré, boucle déployante AP",
                "Fonctions" to "Quantième perpétuel, phases de lune, semaine, années bissextiles",
            ),
            photos = listOf("ap-royal-oak-qp"),
        ),
        Watch(
            id = "ap-26398bc", brand = AP, collection = "Code 11.59", name = "Ultra-Complication Universelle (RD#4)",
            reference = "26398BC.OO.D002CR.02", caseInfo = "42 mm · or gris", price = 1_850_000, officialPrice = false,
            description = "La montre la plus compliquée jamais conçue par Audemars Piguet : plus de quarante fonctions et 1 140 composants " +
                "réunis dans un boîtier de 42 mm, dont une grande sonnerie, un tourbillon volant et un chronographe à rattrapante.",
            specs = specs(
                "Boîtier" to "Or gris 18 carats",
                "Diamètre" to "42 mm",
                "Mouvement" to "Mécanique à remontage manuel, 1 140 composants",
                "Calibre" to "1000",
                "Cadran" to "Squelette, rehaut noir",
                "Bracelet" to "Alligator noir",
                "Fonctions" to "Grande et petite sonnerie, répétition minutes, tourbillon volant, chronographe à rattrapante flyback, quantième perpétuel, phases de lune",
            ),
            photos = listOf("ap-26398bc"),
            onRequest = true,
        ),

        // ——— Vacheron Constantin ———
        Watch(
            id = "vc-overseas-or-rose", brand = VC, collection = "Overseas", name = "Overseas Automatique",
            reference = null, caseInfo = "41 mm · or rose", price = 64_000, officialPrice = false,
            description = "L'Overseas dans sa version la plus essentielle : boîtier et bracelet en or rose 18 carats, " +
                "cadran vert soleillé et lunette inspirée de la croix de Malte. Bracelets interchangeables sans outil.",
            specs = specs(
                "Boîtier" to "Or rose 18 carats, fond saphir",
                "Diamètre" to "41 mm",
                "Mouvement" to "Mécanique à remontage automatique, Poinçon de Genève",
                "Calibre" to "5100",
                "Réserve de marche" to "Environ 60 heures",
                "Étanchéité" to "150 m",
                "Cadran" to "Vert soleillé",
                "Bracelet" to "Or rose, interchangeable",
                "Fonctions" to "Heures, minutes, seconde centrale, date",
            ),
            photos = listOf("vc-overseas-or-rose"),
        ),
        Watch(
            id = "vc-chrono-bleu", brand = VC, collection = "Overseas", name = "Overseas Chronographe",
            reference = "5500V/110A-B148", caseInfo = "42,5 mm · acier", price = 39_400, officialPrice = false,
            description = "Le chronographe de voyage de la maison : calibre manufacture 5200 à roue à colonnes, " +
                "cadran bleu laqué translucide et système de bracelets interchangeables.",
            specs = specs(
                "Boîtier" to "Acier, fond saphir",
                "Diamètre" to "42,5 mm",
                "Mouvement" to "Chronographe à remontage automatique, Poinçon de Genève",
                "Calibre" to "5200",
                "Réserve de marche" to "Environ 52 heures",
                "Étanchéité" to "150 m",
                "Cadran" to "Bleu laqué translucide",
                "Bracelet" to "Acier, interchangeable",
                "Fonctions" to "Chronographe, petite seconde, date",
            ),
            photos = listOf("vc-chrono-bleu"),
        ),
        Watch(
            id = "vc-chrono-noir", brand = VC, collection = "Overseas", name = "Overseas Chronographe",
            reference = null, caseInfo = "42,5 mm · acier", price = 39_400, officialPrice = false,
            description = "Cadran noir et compteurs argentés : une lecture contrastée, héritée des chronographes de course, " +
                "sur le boîtier Overseas en acier.",
            specs = specs(
                "Boîtier" to "Acier, fond saphir",
                "Diamètre" to "42,5 mm",
                "Mouvement" to "Chronographe à remontage automatique, Poinçon de Genève",
                "Calibre" to "5200",
                "Réserve de marche" to "Environ 52 heures",
                "Étanchéité" to "150 m",
                "Cadran" to "Noir, compteurs argentés",
                "Bracelet" to "Acier, interchangeable",
                "Fonctions" to "Chronographe, petite seconde, date",
            ),
            photos = listOf("vc-chrono-noir"),
        ),
        Watch(
            id = "vc-chrono-blanc", brand = VC, collection = "Overseas", name = "Overseas Chronographe",
            reference = null, caseInfo = "42,5 mm · acier", price = 39_400, officialPrice = false,
            description = "La configuration « panda » : cadran argenté et compteurs noirs, la plus lisible des Overseas Chronographe.",
            specs = specs(
                "Boîtier" to "Acier, fond saphir",
                "Diamètre" to "42,5 mm",
                "Mouvement" to "Chronographe à remontage automatique, Poinçon de Genève",
                "Calibre" to "5200",
                "Réserve de marche" to "Environ 52 heures",
                "Étanchéité" to "150 m",
                "Cadran" to "Argenté, compteurs noirs",
                "Bracelet" to "Acier, interchangeable",
                "Fonctions" to "Chronographe, petite seconde, date",
            ),
            photos = listOf("vc-chrono-blanc"),
        ),
        Watch(
            id = "vc-chrono-or-rose", brand = VC, collection = "Overseas", name = "Overseas Chronographe",
            reference = null, caseInfo = "42,5 mm · or rose", price = 79_000, officialPrice = false,
            description = "Le chronographe Overseas entièrement en or rose 18 carats, boîtier et bracelet, avec cadran bleu laqué.",
            specs = specs(
                "Boîtier" to "Or rose 18 carats, fond saphir",
                "Diamètre" to "42,5 mm",
                "Mouvement" to "Chronographe à remontage automatique, Poinçon de Genève",
                "Calibre" to "5200",
                "Réserve de marche" to "Environ 52 heures",
                "Étanchéité" to "150 m",
                "Cadran" to "Bleu laqué",
                "Bracelet" to "Or rose, interchangeable",
                "Fonctions" to "Chronographe, petite seconde, date",
            ),
            photos = listOf("vc-chrono-or-rose"),
        ),
        Watch(
            id = "vc-tourbillon-acier", brand = VC, collection = "Overseas", name = "Overseas Tourbillon",
            reference = "6000V/110A-B544", caseInfo = "42,5 mm · acier", price = 152_000, officialPrice = false,
            description = "Un tourbillon extra-plat à masse périphérique, visible à 6 heures sur un cadran bleu soleillé. " +
                "Le calibre 2160 ne mesure que 5,65 mm d'épaisseur.",
            specs = specs(
                "Boîtier" to "Acier, fond saphir",
                "Diamètre" to "42,5 mm",
                "Mouvement" to "Tourbillon à remontage automatique, masse périphérique, Poinçon de Genève",
                "Calibre" to "2160",
                "Réserve de marche" to "Environ 80 heures",
                "Étanchéité" to "50 m",
                "Cadran" to "Bleu soleillé",
                "Bracelet" to "Acier, interchangeable",
                "Fonctions" to "Heures, minutes, tourbillon",
            ),
            photos = listOf("vc-tourbillon-acier"),
        ),
        Watch(
            id = "vc-tourbillon-titane", brand = VC, collection = "Overseas", name = "Overseas Tourbillon",
            reference = null, caseInfo = "42,5 mm · titane", price = 158_000, officialPrice = false,
            description = "Le tourbillon Overseas en titane : plus léger, d'un gris plus profond, avec son cadran bleu soleillé.",
            specs = specs(
                "Boîtier" to "Titane, fond saphir",
                "Diamètre" to "42,5 mm",
                "Mouvement" to "Tourbillon à remontage automatique, masse périphérique",
                "Calibre" to "2160",
                "Réserve de marche" to "Environ 80 heures",
                "Étanchéité" to "50 m",
                "Cadran" to "Bleu soleillé",
                "Bracelet" to "Titane, interchangeable",
                "Fonctions" to "Heures, minutes, tourbillon",
            ),
            photos = listOf("vc-tourbillon-titane"),
        ),
        Watch(
            id = "vc-tourbillon-titane-bordeaux", brand = VC, collection = "Overseas", name = "Overseas Tourbillon",
            reference = null, caseInfo = "42,5 mm · titane", price = 158_000, officialPrice = false,
            description = "La même architecture en titane, habillée d'un cadran bordeaux soleillé d'une grande profondeur.",
            specs = specs(
                "Boîtier" to "Titane, fond saphir",
                "Diamètre" to "42,5 mm",
                "Mouvement" to "Tourbillon à remontage automatique, masse périphérique",
                "Calibre" to "2160",
                "Réserve de marche" to "Environ 80 heures",
                "Étanchéité" to "50 m",
                "Cadran" to "Bordeaux soleillé",
                "Bracelet" to "Titane, interchangeable",
                "Fonctions" to "Heures, minutes, tourbillon",
            ),
            photos = listOf("vc-tourbillon-titane-bordeaux"),
        ),
        Watch(
            id = "vc-tourbillon-squelette-titane", brand = VC, collection = "Overseas", name = "Overseas Tourbillon Squelette",
            reference = null, caseInfo = "42,5 mm · titane", price = 186_000, officialPrice = false,
            description = "Le calibre tourbillon ajouré à l'extrême, ponts et platine traités pour laisser voir chaque rouage.",
            specs = specs(
                "Boîtier" to "Titane, fond saphir",
                "Diamètre" to "42,5 mm",
                "Mouvement" to "Tourbillon squelette à remontage automatique",
                "Calibre" to "2160 SQ",
                "Réserve de marche" to "Environ 80 heures",
                "Étanchéité" to "50 m",
                "Cadran" to "Squelette, rehaut bleu",
                "Bracelet" to "Titane, interchangeable",
                "Fonctions" to "Heures, minutes, tourbillon",
            ),
            photos = listOf("vc-tourbillon-squelette-titane"),
        ),
        Watch(
            id = "vc-tourbillon-or-rose", brand = VC, collection = "Overseas", name = "Overseas Tourbillon",
            reference = null, caseInfo = "42,5 mm · or rose", price = 182_000, officialPrice = false,
            description = "Le tourbillon Overseas en or rose 18 carats, boîtier et bracelet, cadran bleu soleillé.",
            specs = specs(
                "Boîtier" to "Or rose 18 carats, fond saphir",
                "Diamètre" to "42,5 mm",
                "Mouvement" to "Tourbillon à remontage automatique, masse périphérique",
                "Calibre" to "2160",
                "Réserve de marche" to "Environ 80 heures",
                "Étanchéité" to "50 m",
                "Cadran" to "Bleu soleillé",
                "Bracelet" to "Or rose, interchangeable",
                "Fonctions" to "Heures, minutes, tourbillon",
            ),
            photos = listOf("vc-tourbillon-or-rose"),
        ),
        Watch(
            id = "vc-tourbillon-squelette-or-rose", brand = VC, collection = "Overseas", name = "Overseas Tourbillon Squelette",
            reference = null, caseInfo = "42,5 mm · or rose", price = 205_000, officialPrice = false,
            description = "Mouvement tourbillon squelette traité gris ardoise, contrasté par l'or rose du boîtier et du bracelet.",
            specs = specs(
                "Boîtier" to "Or rose 18 carats, fond saphir",
                "Diamètre" to "42,5 mm",
                "Mouvement" to "Tourbillon squelette à remontage automatique",
                "Calibre" to "2160 SQ",
                "Réserve de marche" to "Environ 80 heures",
                "Étanchéité" to "50 m",
                "Cadran" to "Squelette",
                "Bracelet" to "Or rose, interchangeable",
                "Fonctions" to "Heures, minutes, tourbillon",
            ),
            photos = listOf("vc-tourbillon-squelette-or-rose"),
        ),
        Watch(
            id = "vc-tourbillon-joaillerie", brand = VC, collection = "Overseas", name = "Overseas Tourbillon Haute Joaillerie",
            reference = null, caseInfo = "42,5 mm · or blanc", price = 495_000, officialPrice = false,
            description = "Lunette sertie de diamants taille baguette, boîtier et bracelet en or blanc : la pièce joaillière de la collection Overseas.",
            specs = specs(
                "Boîtier" to "Or blanc 18 carats, lunette sertie de diamants taille baguette",
                "Diamètre" to "42,5 mm",
                "Mouvement" to "Tourbillon à remontage automatique, masse périphérique",
                "Calibre" to "2160",
                "Réserve de marche" to "Environ 80 heures",
                "Cadran" to "Bleu soleillé",
                "Bracelet" to "Or blanc",
                "Fonctions" to "Heures, minutes, tourbillon",
            ),
            photos = listOf("vc-tourbillon-joaillerie"),
            onRequest = true,
        ),
        Watch(
            id = "vc-celestia", brand = VC, collection = "Les Cabinotiers", name = "Celestia Astronomical Grand Complication 3600",
            reference = null, caseInfo = "45 mm · or blanc", price = 1_500_000, officialPrice = false,
            description = "Pièce unique des Cabinotiers, l'atelier des commandes spéciales de la maison. Vingt-trois complications " +
                "consacrées au temps civil, solaire et sidéral, animées par un calibre manuel offrant trois semaines de réserve de marche.",
            specs = specs(
                "Boîtier" to "Or blanc 18 carats",
                "Diamètre" to "45 mm",
                "Mouvement" to "Mécanique à remontage manuel, 514 composants",
                "Calibre" to "3600",
                "Réserve de marche" to "Trois semaines",
                "Cadran" to "Anthracite, indications astronomiques",
                "Bracelet" to "Alligator noir",
                "Fonctions" to "23 complications : quantième perpétuel, équation du temps, lever et coucher du soleil, phases et âge de la lune, marées, carte du ciel",
            ),
            photos = listOf("vc-celestia"),
            onRequest = true,
        ),

        // ——— Écriture ———
        Watch(
            id = "montblanc-meisterstuck-classique", brand = MONTBLANC, collection = "Meisterstück", name = "Classique stylo-bille",
            reference = "MB10883", caseInfo = "Résine noire · finitions dorées", price = 370, officialPrice = false,
            description = "Dessiné en 1924, le Meisterstück est l'instrument d'écriture emblématique de Montblanc. " +
                "La version Classique stylo-bille associe la résine précieuse noire aux finitions plaquées or, " +
                "avec l'emblème de la maison au sommet du capuchon.",
            specs = specs(
                "Type" to "Stylo-bille, mécanisme rotatif",
                "Matière" to "Résine précieuse noire",
                "Finitions" to "Plaquées or : anneaux, agrafe et embout",
                "Emblème" to "Étoile Montblanc en résine précieuse blanche",
                "Recharge" to "Montblanc stylo-bille, noir, pointe M",
                "Longueur" to "Environ 140 mm",
                "Gravure" to "Possible sur l'agrafe ou le corps",
            ),
            photos = listOf("montblanc-meisterstuck-classique", "montblanc-meisterstuck-classique-2", "montblanc-meisterstuck-classique-3"),
            category = Category.PEN,
        ),
    )

    /** Montres seules (le catalogue principal). */
    val timepieces get() = watches.filter { it.category == Category.WATCH }

    /** Instruments d'écriture. */
    val pens get() = watches.filter { it.category == Category.PEN }

    fun byId(id: String): Watch? = watches.firstOrNull { it.id == id }
}
