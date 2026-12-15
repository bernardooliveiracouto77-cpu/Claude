package com.chronix.app.data

import androidx.compose.ui.graphics.Color

private fun specs(
    boitier: String,
    diametre: String,
    mouvement: String,
    calibre: String,
    reserve: String,
    etancheite: String,
    cadran: String,
    bracelet: String,
    fonctions: String,
) = listOf(
    Spec("Boîtier", boitier),
    Spec("Dimensions", diametre),
    Spec("Mouvement", mouvement),
    Spec("Calibre", calibre),
    Spec("Réserve de marche", reserve),
    Spec("Étanchéité", etancheite),
    Spec("Cadran", cadran),
    Spec("Bracelet", bracelet),
    Spec("Fonctions", fonctions),
)

private val Black = Color(0xFF0E0E0E)
private val Ink = Color(0xFF16181A)
private val Silver = Color(0xFFE4E2DC)
private val Ivory = Color(0xFFF1EBDD)
private val Champagne = Color(0xFFD8C08E)
private val Gold = Color(0xFFD2AE62)
private val Red = Color(0xFFB0262B)
private val Orange = Color(0xFFE0752D)

/**
 * Catalogue de la vitrine. Prix publics conseillés en neuf (France, TTC), arrondis :
 * ils servent à la démonstration et ne constituent pas une offre.
 */
object Catalog {
    val watches: List<Watch> = listOf(
        Watch(
            id = "rolex-submariner-date",
            brand = "Rolex", model = "Submariner Date", reference = "126610LN",
            price = 11_200, category = Category.PLONGEE,
            tagline = "La référence absolue de la montre de plongée.",
            description = "Née en 1953, la Submariner a fixé les codes de la montre de plongée moderne. " +
                "Cette génération en acier Oystersteel associe une lunette tournante unidirectionnelle Cerachrom " +
                "en céramique noire, inaltérable, au nouveau calibre 3235 de la manufacture.",
            specs = specs(
                "Oyster, acier Oystersteel, couronne vissée Triplock", "41 mm",
                "Automatique, manufacture", "3235", "Environ 70 heures", "300 mètres",
                "Noir, index Chromalight", "Oyster, fermoir Oysterlock avec rallonge Glidelock",
                "Heures, minutes, secondes, date, lunette tournante graduée 60 minutes",
            ),
            art = WatchArt(bezel = Bezel.DIVER, bezelColors = Black to Black, dial = Black,
                texture = DialTexture.PLAIN, indices = Indices.DIVER, date = true),
        ),
        Watch(
            id = "rolex-daytona",
            brand = "Rolex", model = "Cosmograph Daytona", reference = "126500LN",
            price = 16_300, category = Category.CHRONOGRAPHE,
            tagline = "Le chronographe des pilotes d'endurance.",
            description = "Conçue en 1963 pour mesurer des temps de course, la Daytona porte une lunette Cerachrom " +
                "noire à échelle tachymétrique. Le calibre 4131, de nouvelle génération, anime son chronographe " +
                "à roue à colonnes.",
            specs = specs(
                "Oyster, acier Oystersteel, poussoirs vissés", "40 mm",
                "Automatique, chronographe, manufacture", "4131", "Environ 72 heures", "100 mètres",
                "Blanc, compteurs noirs", "Oyster, fermoir Oysterlock",
                "Heures, minutes, petite seconde, chronographe, échelle tachymétrique",
            ),
            art = WatchArt(bezel = Bezel.TACHY, bezelColors = Black to Black, dial = Color(0xFFF4F3EF),
                texture = DialTexture.PLAIN, indices = Indices.BATON, subdials = 3,
                hands = Color(0xFF222222)),
        ),
        Watch(
            id = "rolex-day-date-40",
            brand = "Rolex", model = "Day-Date 40", reference = "228238",
            price = 43_900, category = Category.HABILLEE,
            tagline = "La montre des présidents, en or jaune 18 carats.",
            description = "Première montre à afficher la date et le jour en toutes lettres, la Day-Date n'existe " +
                "qu'en métaux précieux. Lunette cannelée, bracelet President et cadran champagne en font l'emblème " +
                "de la maison.",
            specs = specs(
                "Oyster, or jaune 18 ct", "40 mm",
                "Automatique, manufacture", "3255", "Environ 70 heures", "100 mètres",
                "Champagne, index appliqués en or", "President, fermoir Crownclasp invisible",
                "Heures, minutes, secondes, jour en toutes lettres, date",
            ),
            art = WatchArt(metal = Metal.YELLOW_GOLD, bezel = Bezel.FLUTED, dial = Champagne,
                texture = DialTexture.SUNBURST, indices = Indices.BATON, date = true),
        ),
        Watch(
            id = "rolex-gmt-master-ii",
            brand = "Rolex", model = "GMT-Master II", reference = "126710BLRO",
            price = 11_900, category = Category.SPORT_CHIC,
            tagline = "Deux fuseaux horaires, une lunette bicolore légendaire.",
            description = "Créée pour les équipages de long-courriers, la GMT-Master II affiche simultanément deux " +
                "fuseaux horaires. Sa lunette Cerachrom rouge et bleue, sur bracelet Jubilee, est l'une des plus " +
                "reconnaissables au monde.",
            specs = specs(
                "Oyster, acier Oystersteel", "40 mm",
                "Automatique, manufacture", "3285", "Environ 70 heures", "100 mètres",
                "Noir, aiguille 24 h rouge", "Jubilee, fermoir Oysterlock",
                "Heures, minutes, secondes, second fuseau horaire, date",
            ),
            art = WatchArt(bezel = Bezel.GMT, bezelColors = Color(0xFF9E1B22) to Color(0xFF1B3F7A),
                dial = Black, texture = DialTexture.PLAIN, indices = Indices.DIVER, date = true,
                seconds = Red, strap = Strap.JUBILEE),
        ),
        Watch(
            id = "rolex-datejust-36",
            brand = "Rolex", model = "Datejust 36", reference = "126233",
            price = 14_650, category = Category.HABILLEE,
            tagline = "L'élégance Rolesor, acier et or jaune.",
            description = "Classique parmi les classiques, la Datejust réunit depuis 1945 la date à guichet et la " +
                "loupe Cyclope. Cette version Rolesor jaune marie l'acier et l'or 18 carats.",
            specs = specs(
                "Oyster, Rolesor jaune (acier Oystersteel et or jaune)", "36 mm",
                "Automatique, manufacture", "3235", "Environ 70 heures", "100 mètres",
                "Champagne, index diamants", "Jubilee, fermoir Crownclasp",
                "Heures, minutes, secondes, date instantanée",
            ),
            art = WatchArt(metal = Metal.ROLESOR, bezel = Bezel.FLUTED, dial = Champagne,
                indices = Indices.BATON, date = true, strap = Strap.JUBILEE),
        ),
        Watch(
            id = "patek-nautilus-5811",
            brand = "Patek Philippe", model = "Nautilus", reference = "5811/1G-001",
            price = 77_400, category = Category.SPORT_CHIC,
            tagline = "Le hublot de Gérald Genta, désormais en or gris.",
            description = "Héritière de la 5711, la 5811 reprend le boîtier en forme de hublot dessiné en 1976 par " +
                "Gérald Genta, avec son cadran à décor horizontal embossé. Elle est taillée dans l'or gris 18 carats.",
            specs = specs(
                "Or gris 18 ct", "41 mm",
                "Automatique, manufacture", "26-330 S C", "35 à 45 heures", "120 mètres",
                "Bleu soleillé dégradé noir, décor horizontal embossé", "Or gris, fermoir déployant",
                "Heures, minutes, secondes, date",
            ),
            art = WatchArt(shape = CaseShape.CUSHION, metal = Metal.WHITE_GOLD, dial = Color(0xFF1E2F4A),
                texture = DialTexture.EMBOSSED_LINES, indices = Indices.BATON, date = true),
        ),
        Watch(
            id = "patek-aquanaut-5167",
            brand = "Patek Philippe", model = "Aquanaut", reference = "5167A-001",
            price = 28_800, category = Category.SPORT_CHIC,
            tagline = "La sportive contemporaine de Patek Philippe.",
            description = "Lancée en 1997, l'Aquanaut décline la silhouette du Nautilus avec un cadran à motif " +
                "« tropical » et un bracelet en composite au même dessin.",
            specs = specs(
                "Acier", "40,8 mm",
                "Automatique, manufacture", "26-330 S C", "35 à 45 heures", "120 mètres",
                "Noir, motif en relief", "Composite noir, fermoir déployant",
                "Heures, minutes, secondes, date",
            ),
            art = WatchArt(shape = CaseShape.CUSHION, dial = Color(0xFF1C1C1C), texture = DialTexture.TAPISSERIE,
                indices = Indices.ARABIC, date = true, strap = Strap.RUBBER_BLACK),
        ),
        Watch(
            id = "patek-calatrava-6119",
            brand = "Patek Philippe", model = "Calatrava", reference = "6119R-001",
            price = 36_500, category = Category.HABILLEE,
            tagline = "L'essence même de la montre ronde.",
            description = "La Calatrava incarne depuis 1932 le dessin pur de la montre habillée. La 6119 renoue avec " +
                "la lunette clous de Paris et abrite un calibre à remontage manuel.",
            specs = specs(
                "Or rose 18 ct, lunette clous de Paris", "39 mm",
                "Mécanique à remontage manuel", "30-255 PS", "Environ 65 heures", "30 mètres",
                "Argenté grainé, index appliqués en or", "Alligator brun",
                "Heures, minutes, petite seconde",
            ),
            art = WatchArt(metal = Metal.ROSE_GOLD, bezel = Bezel.FLUTED, dial = Silver,
                texture = DialTexture.PLAIN, indices = Indices.BATON, subdials = 1,
                hands = Color(0xFF8C5640), strap = Strap.LEATHER_BROWN),
        ),
        Watch(
            id = "patek-5270p",
            brand = "Patek Philippe", model = "Chronographe Quantième Perpétuel", reference = "5270P-014",
            price = 212_000, category = Category.COMPLICATION,
            tagline = "Le sommet de la grande complication.",
            description = "Chronographe et quantième perpétuel réunis dans un boîtier en platine : la 5270 perpétue " +
                "une tradition de la maison remontant aux années 1940, avec affichage des phases de lune.",
            specs = specs(
                "Platine 950, diamant serti à 6 h", "41 mm",
                "Mécanique à remontage manuel", "CH 29-535 PS Q", "55 à 65 heures", "30 mètres",
                "Saumon, chiffres appliqués en or", "Alligator noir",
                "Chronographe, quantième perpétuel, phases de lune, jour/nuit, années bissextiles",
            ),
            art = WatchArt(metal = Metal.PLATINUM, dial = Color(0xFFE6B8A0), texture = DialTexture.PLAIN,
                indices = Indices.BREGUET, subdials = 2, moonphase = true, hands = Color(0xFF4A2E22),
                strap = Strap.LEATHER_BLACK),
            limited = true,
        ),
        Watch(
            id = "ap-royal-oak-15510",
            brand = "Audemars Piguet", model = "Royal Oak Selfwinding", reference = "15510ST",
            price = 33_400, category = Category.SPORT_CHIC,
            tagline = "L'octogone qui a inventé le luxe en acier.",
            description = "Présentée en 1972, la Royal Oak a fait de l'acier un métal précieux. Lunette octogonale à " +
                "huit vis, bracelet intégré et cadran Grande Tapisserie en restent les signatures.",
            specs = specs(
                "Acier, lunette octogonale à vis", "41 mm",
                "Automatique, manufacture", "4302", "Environ 70 heures", "50 mètres",
                "Noir, motif Grande Tapisserie", "Acier intégré, boucle déployante AP",
                "Heures, minutes, secondes, date",
            ),
            art = WatchArt(shape = CaseShape.OCTAGON, bezel = Bezel.SCREWS, dial = Color(0xFF1A1A1C),
                texture = DialTexture.TAPISSERIE, indices = Indices.BATON, date = true),
        ),
        Watch(
            id = "ap-royal-oak-offshore",
            brand = "Audemars Piguet", model = "Royal Oak Offshore Chronographe", reference = "26420SO",
            price = 36_800, category = Category.CHRONOGRAPHE,
            tagline = "La Royal Oak en version puissante.",
            description = "Plus large, plus sculptée, l'Offshore pousse le dessin Royal Oak vers l'univers sportif. " +
                "Le calibre 4404 intègre un chronographe flyback à roue à colonnes.",
            specs = specs(
                "Acier, poussoirs en céramique", "43 mm",
                "Automatique, chronographe flyback, manufacture", "4404", "Environ 70 heures", "100 mètres",
                "Noir, motif Méga Tapisserie", "Caoutchouc noir interchangeable",
                "Chronographe flyback, date, petite seconde",
            ),
            art = WatchArt(shape = CaseShape.OCTAGON, bezel = Bezel.SCREWS, dial = Color(0xFF161616),
                texture = DialTexture.TAPISSERIE, indices = Indices.ARABIC, subdials = 3, date = true,
                strap = Strap.RUBBER_BLACK),
        ),
        Watch(
            id = "vc-overseas",
            brand = "Vacheron Constantin", model = "Overseas Automatique", reference = "4520V/210A-B126",
            price = 29_700, category = Category.SPORT_CHIC,
            tagline = "Le voyageur de la plus ancienne manufacture.",
            description = "Lunette inspirée de la croix de Malte, bracelets interchangeables sans outil et calibre " +
                "certifié Poinçon de Genève : l'Overseas porte l'élégance de Vacheron Constantin vers le voyage.",
            specs = specs(
                "Acier, lunette à six pans", "41 mm",
                "Automatique, manufacture, Poinçon de Genève", "5100", "Environ 60 heures", "150 mètres",
                "Argenté opalin", "Acier interchangeable, plus cuir et caoutchouc fournis",
                "Heures, minutes, secondes, date",
            ),
            art = WatchArt(bezel = Bezel.FLUTED, dial = Silver, texture = DialTexture.SUNBURST,
                indices = Indices.BATON, date = true),
        ),
        Watch(
            id = "vc-patrimony",
            brand = "Vacheron Constantin", model = "Patrimony Automatique", reference = "85180/000R-9248",
            price = 27_800, category = Category.HABILLEE,
            tagline = "Le minimalisme à la genevoise.",
            description = "Un boîtier en or rose d'une grande finesse, un cadran légèrement bombé et des index bâtons " +
                "effilés : la Patrimony est une leçon d'épure.",
            specs = specs(
                "Or rose 18 ct", "40 mm",
                "Automatique, manufacture, Poinçon de Genève", "2450 Q6", "Environ 40 heures", "30 mètres",
                "Argenté opalin", "Alligator brun",
                "Heures, minutes, secondes, date",
            ),
            art = WatchArt(metal = Metal.ROSE_GOLD, dial = Ivory, texture = DialTexture.PLAIN,
                indices = Indices.BATON, date = true, hands = Color(0xFF8C5640), strap = Strap.LEATHER_BROWN),
        ),
        Watch(
            id = "lange-1",
            brand = "A. Lange & Söhne", model = "Lange 1", reference = "191.032",
            price = 46_300, category = Category.COMPLICATION,
            tagline = "L'asymétrie parfaite de Glashütte.",
            description = "Icône de la renaissance de l'horlogerie saxonne en 1994, la Lange 1 inaugure la grande date " +
                "et une composition décentrée d'une rare harmonie. Finitions main, pont trois-quarts en maillechort.",
            specs = specs(
                "Or rose 18 ct", "38,5 mm",
                "Mécanique à remontage manuel, manufacture", "L121.1", "72 heures", "30 mètres",
                "Argenté massif", "Alligator brun",
                "Grande date, petite seconde, indicateur de réserve de marche",
            ),
            art = WatchArt(metal = Metal.ROSE_GOLD, dial = Silver, texture = DialTexture.PLAIN,
                indices = Indices.ROMAN, subdials = 2, date = true, hands = Color(0xFF8C5640),
                strap = Strap.LEATHER_BROWN),
        ),
        Watch(
            id = "omega-speedmaster",
            brand = "Omega", model = "Speedmaster Moonwatch Professional", reference = "310.30.42.50.01.002",
            price = 7_700, category = Category.CHRONOGRAPHE,
            tagline = "La première montre portée sur la Lune.",
            description = "Qualifiée par la NASA en 1965, la Speedmaster accompagnait les astronautes d'Apollo 11. " +
                "Le calibre 3861 Master Chronometer perpétue le chronographe à remontage manuel.",
            specs = specs(
                "Acier, verre saphir", "42 mm",
                "Chronographe à remontage manuel, Master Chronometer", "3861", "50 heures", "50 mètres",
                "Noir mat", "Acier, fermoir déployant",
                "Chronographe, petite seconde, échelle tachymétrique",
            ),
            art = WatchArt(bezel = Bezel.TACHY, bezelColors = Black to Black, dial = Black,
                texture = DialTexture.PLAIN, indices = Indices.BATON, subdials = 3),
        ),
        Watch(
            id = "omega-seamaster-300",
            brand = "Omega", model = "Seamaster Diver 300M", reference = "210.30.42.20.01.001",
            price = 6_400, category = Category.PLONGEE,
            tagline = "Le cadran à vagues des agents secrets.",
            description = "Lunette en céramique, cadran céramique gravé de vagues et valve à hélium : la Seamaster " +
                "300M est une plongeuse professionnelle certifiée Master Chronometer.",
            specs = specs(
                "Acier, valve à hélium", "42 mm",
                "Automatique, Master Chronometer", "8800", "55 heures", "300 mètres",
                "Céramique noire gravée de vagues", "Acier, fermoir à rallonge",
                "Heures, minutes, secondes, date, lunette de plongée",
            ),
            art = WatchArt(bezel = Bezel.DIVER, bezelColors = Black to Black, dial = Color(0xFF141414),
                texture = DialTexture.EMBOSSED_LINES, indices = Indices.DIVER, date = true),
        ),
        Watch(
            id = "cartier-santos",
            brand = "Cartier", model = "Santos de Cartier, grand modèle", reference = "WSSA0018",
            price = 8_050, category = Category.SPORT_CHIC,
            tagline = "La première montre-bracelet moderne pour homme.",
            description = "Dessinée en 1904 pour l'aviateur Alberto Santos-Dumont, la Santos assume ses vis apparentes " +
                "et son carré adouci. Système QuickSwitch pour changer de bracelet en un geste.",
            specs = specs(
                "Acier, vis apparentes", "39,8 × 47,5 mm",
                "Automatique, manufacture", "1847 MC", "Environ 42 heures", "100 mètres",
                "Argenté opalin, chiffres romains", "Acier SmartLink, plus cuir fourni",
                "Heures, minutes, secondes",
            ),
            art = WatchArt(shape = CaseShape.SQUARE, bezel = Bezel.SCREWS, dial = Ivory,
                texture = DialTexture.SUNBURST, indices = Indices.ROMAN, hands = Color(0xFF1C2C5A)),
        ),
        Watch(
            id = "cartier-tank-louis",
            brand = "Cartier", model = "Tank Louis Cartier, grand modèle", reference = "WGTA0067",
            price = 13_700, category = Category.HABILLEE,
            tagline = "Le rectangle parfait, depuis 1917.",
            description = "Inspirée des chars d'assaut vus du ciel, la Tank est devenue l'emblème de l'élégance " +
                "parisienne. Brancards arrondis, chiffres romains et cabochon de saphir sur la couronne.",
            specs = specs(
                "Or jaune 18 ct, couronne ornée d'un saphir cabochon", "33,7 × 25,5 mm",
                "Mécanique à remontage manuel, manufacture", "1917 MC", "Environ 38 heures", "30 mètres",
                "Argenté, chiffres romains, chemin de fer", "Alligator brun",
                "Heures, minutes",
            ),
            art = WatchArt(shape = CaseShape.RECTANGLE, metal = Metal.YELLOW_GOLD, dial = Ivory,
                texture = DialTexture.PLAIN, indices = Indices.ROMAN, hands = Color(0xFF1C2C5A),
                strap = Strap.LEATHER_BROWN),
        ),
        Watch(
            id = "cartier-panthere",
            brand = "Cartier", model = "Panthère de Cartier, moyen modèle", reference = "WGPN0039",
            price = 29_500, category = Category.JOAILLERIE,
            tagline = "Le félin de la maison, en or et diamants.",
            description = "Lancée en 1983, la Panthère se porte comme un bijou : un bracelet fluide aux maillons " +
                "souples, un boîtier carré adouci et une lunette sertie de diamants.",
            specs = specs(
                "Or jaune 18 ct, lunette sertie de diamants", "27 × 37 mm",
                "Quartz", "Cartier", "Pile, environ 6 ans", "30 mètres",
                "Argenté, chiffres romains", "Or jaune maillons Panthère",
                "Heures, minutes",
            ),
            art = WatchArt(shape = CaseShape.SQUARE, metal = Metal.YELLOW_GOLD, bezel = Bezel.DIAMONDS,
                dial = Ivory, texture = DialTexture.PLAIN, indices = Indices.ROMAN, hands = Color(0xFF1C2C5A)),
        ),
        Watch(
            id = "jlc-reverso-tribute",
            brand = "Jaeger-LeCoultre", model = "Reverso Tribute Small Seconds", reference = "Q713858J",
            price = 9_900, category = Category.HABILLEE,
            tagline = "Le boîtier réversible, né sur les terrains de polo.",
            description = "Imaginée en 1931 pour protéger le verre des joueurs de polo, la Reverso pivote sur elle-même. " +
                "Son verso en acier poli attend une gravure, un émail ou des initiales.",
            specs = specs(
                "Acier, boîtier réversible", "45,6 × 27,4 mm",
                "Mécanique à remontage manuel, manufacture", "822/2", "Environ 42 heures", "30 mètres",
                "Argenté, rainures horizontales Art déco", "Cuir de veau noir Casa Fagliano",
                "Heures, minutes, petite seconde",
            ),
            art = WatchArt(shape = CaseShape.RECTANGLE, dial = Silver, texture = DialTexture.EMBOSSED_LINES,
                indices = Indices.ARABIC, subdials = 1, hands = Color(0xFF1C1C1C), strap = Strap.LEATHER_BLACK),
        ),
        Watch(
            id = "breguet-classique-5177",
            brand = "Breguet", model = "Classique", reference = "5177BR/12/9V6",
            price = 26_900, category = Category.HABILLEE,
            tagline = "Le guilloché et les aiguilles qu'Abraham-Louis a inventés.",
            description = "Cadran guilloché à la main, chiffres arabes et aiguilles à pomme évidée : la Classique " +
                "conserve le vocabulaire défini par Abraham-Louis Breguet à la fin du XVIIIe siècle.",
            specs = specs(
                "Or rose 18 ct, carrure cannelée", "38 mm",
                "Automatique, rotor en or, spiral silicium", "777Q", "55 heures", "30 mètres",
                "Argenté guilloché main, chiffres Breguet", "Alligator brun",
                "Heures, minutes, secondes, date",
            ),
            art = WatchArt(metal = Metal.ROSE_GOLD, dial = Silver, texture = DialTexture.GUILLOCHE,
                indices = Indices.BREGUET, date = true, hands = Color(0xFF1C2C5A), strap = Strap.LEATHER_BROWN),
        ),
        Watch(
            id = "richard-mille-rm-11-03",
            brand = "Richard Mille", model = "RM 11-03 Chronographe Flyback", reference = "RM 11-03 Titane",
            price = 245_000, category = Category.COMPLICATION,
            tagline = "Une machine de course au poignet.",
            description = "Boîtier tonneau, mouvement squelette en titane grade 5 et chronographe flyback à totaliseur " +
                "annuel : la RM 11-03 résume la vision de Richard Mille, inspirée de la Formule 1.",
            specs = specs(
                "Titane grade 5, boîtier tonneau", "44,5 × 49,9 mm",
                "Automatique squelette, rotor à géométrie variable", "RMAC3", "Environ 55 heures", "50 mètres",
                "Squelette, saphir", "Caoutchouc noir",
                "Chronographe flyback, quantième annuel, indicateur de fonction",
            ),
            art = WatchArt(shape = CaseShape.TONNEAU, metal = Metal.TITANIUM, bezel = Bezel.SCREWS,
                dial = Color(0xFF2A2A2A), texture = DialTexture.SKELETON, indices = Indices.ARABIC, subdials = 2,
                seconds = Orange, strap = Strap.RUBBER_BLACK),
            limited = true,
        ),
        Watch(
            id = "iwc-portugieser-chrono",
            brand = "IWC Schaffhausen", model = "Portugieser Chronographe", reference = "IW371605",
            price = 8_950, category = Category.CHRONOGRAPHE,
            tagline = "Le chronographe aux compteurs verticaux.",
            description = "Grand cadran épuré, chiffres arabes appliqués et compteurs alignés à 6 h et 12 h : la " +
                "Portugieser Chronographe est l'une des signatures de la manufacture de Schaffhouse.",
            specs = specs(
                "Acier", "41 mm",
                "Automatique, chronographe, manufacture", "69355", "46 heures", "30 mètres",
                "Argenté, chiffres appliqués", "Alligator noir Santoni",
                "Chronographe, petite seconde",
            ),
            art = WatchArt(dial = Silver, texture = DialTexture.PLAIN, indices = Indices.ARABIC,
                subdials = 2, hands = Color(0xFF1C2C5A), strap = Strap.LEATHER_BLACK),
        ),
        Watch(
            id = "panerai-luminor-marina",
            brand = "Panerai", model = "Luminor Marina", reference = "PAM01312",
            price = 8_200, category = Category.PLONGEE,
            tagline = "Le pont protège-couronne de la marine italienne.",
            description = "Héritée des instruments fournis à la Regia Marina, la Luminor arbore son pont " +
                "protège-couronne breveté et un cadran sandwich lumineux.",
            specs = specs(
                "Acier, pont protège-couronne", "44 mm",
                "Automatique, manufacture", "P.9010", "3 jours", "300 mètres",
                "Noir, cadran sandwich", "Cuir de veau brun",
                "Heures, minutes, petite seconde, date",
            ),
            art = WatchArt(shape = CaseShape.CUSHION, dial = Black, texture = DialTexture.PLAIN,
                indices = Indices.ARABIC, subdials = 1, date = true, strap = Strap.LEATHER_BROWN),
        ),
        Watch(
            id = "hublot-big-bang-unico",
            brand = "Hublot", model = "Big Bang Unico Titane", reference = "441.NX.1170.RX",
            price = 23_700, category = Category.CHRONOGRAPHE,
            tagline = "L'art de la fusion.",
            description = "Six vis en H, structure en sandwich et cadran squelette : la Big Bang Unico expose son " +
                "chronographe flyback de manufacture à roue à colonnes.",
            specs = specs(
                "Titane satiné et poli", "42 mm",
                "Automatique, chronographe flyback, manufacture", "HUB1280 Unico", "72 heures", "100 mètres",
                "Squelette mat", "Caoutchouc noir, système One Click",
                "Chronographe flyback, date, petite seconde",
            ),
            art = WatchArt(metal = Metal.TITANIUM, bezel = Bezel.SCREWS, dial = Color(0xFF262626),
                texture = DialTexture.SKELETON, indices = Indices.BATON, subdials = 2, date = true,
                seconds = Red, strap = Strap.RUBBER_BLACK),
        ),
        Watch(
            id = "grand-seiko-snowflake",
            brand = "Grand Seiko", model = "Snowflake", reference = "SBGA211",
            price = 6_400, category = Category.HABILLEE,
            tagline = "La neige de Shinshu figée sur un cadran.",
            description = "Cadran texturé évoquant la neige des Alpes japonaises, aiguille des secondes qui glisse " +
                "sans à-coups grâce au Spring Drive et boîtier en titane poli Zaratsu.",
            specs = specs(
                "Titane brillant, polissage Zaratsu", "41 mm",
                "Spring Drive, manufacture", "9R65", "72 heures", "100 mètres",
                "Blanc texture « flocon de neige »", "Titane, fermoir déployant",
                "Heures, minutes, secondes, date, indicateur de réserve de marche",
            ),
            art = WatchArt(metal = Metal.TITANIUM, dial = Color(0xFFF6F6F4), texture = DialTexture.SNOWFLAKE,
                indices = Indices.BATON, date = true, seconds = Color(0xFF2F4C8C)),
        ),
        Watch(
            id = "tudor-black-bay-58",
            brand = "Tudor", model = "Black Bay 58", reference = "M79030N-0001",
            price = 4_150, category = Category.PLONGEE,
            tagline = "Les proportions des plongeuses des années 1950.",
            description = "Avec 39 mm de diamètre, la Black Bay 58 reprend les dimensions des premières Tudor de " +
                "plongée. Calibre manufacture certifié COSC, aiguilles « snowflake ».",
            specs = specs(
                "Acier", "39 mm",
                "Automatique, manufacture, COSC", "MT5402", "Environ 70 heures", "200 mètres",
                "Noir bombé, index dorés", "Acier rivé, fermoir T-fit",
                "Heures, minutes, secondes, lunette de plongée",
            ),
            art = WatchArt(bezel = Bezel.DIVER, bezelColors = Black to Black, dial = Black,
                texture = DialTexture.PLAIN, indices = Indices.DIVER, hands = Gold),
        ),
        Watch(
            id = "blancpain-fifty-fathoms",
            brand = "Blancpain", model = "Fifty Fathoms Automatique", reference = "5015-1130-52A",
            price = 17_300, category = Category.PLONGEE,
            tagline = "La première montre de plongée moderne, 1953.",
            description = "Conçue avec les nageurs de combat français, la Fifty Fathoms a précédé toutes les autres. " +
                "Lunette bombée en saphir, cinq jours de réserve de marche.",
            specs = specs(
                "Acier, lunette en saphir", "45 mm",
                "Automatique, manufacture", "1315", "120 heures", "300 mètres",
                "Noir soleillé", "Toile voile noire",
                "Heures, minutes, secondes, date",
            ),
            art = WatchArt(bezel = Bezel.DIVER, bezelColors = Black to Black, dial = Color(0xFF151515),
                texture = DialTexture.SUNBURST, indices = Indices.ARABIC, date = true, strap = Strap.CANVAS),
        ),
        Watch(
            id = "zenith-chronomaster-sport",
            brand = "Zenith", model = "Chronomaster Sport", reference = "03.3100.3600/69.M3100",
            price = 12_600, category = Category.CHRONOGRAPHE,
            tagline = "Le dixième de seconde, en El Primero.",
            description = "Le calibre El Primero bat à 5 Hz depuis 1969. Sur la Chronomaster Sport, il mesure le " +
                "dixième de seconde, lisible sur la lunette en céramique noire. Compteurs tricolores.",
            specs = specs(
                "Acier, lunette en céramique", "41 mm",
                "Automatique, chronographe 1/10e de seconde", "El Primero 3600", "60 heures", "100 mètres",
                "Blanc mat, compteurs tricolores", "Acier",
                "Chronographe au 1/10e de seconde, date",
            ),
            art = WatchArt(bezel = Bezel.TACHY, bezelColors = Black to Black, dial = Color(0xFFF5F5F2),
                texture = DialTexture.PLAIN, indices = Indices.BATON, subdials = 3, date = true,
                hands = Color(0xFF222222)),
        ),
        Watch(
            id = "breitling-navitimer-b01",
            brand = "Breitling", model = "Navitimer B01 Chronographe 43", reference = "AB0138211B1P1",
            price = 9_750, category = Category.CHRONOGRAPHE,
            tagline = "La règle à calcul des pilotes depuis 1952.",
            description = "Avec sa règle à calcul circulaire, la Navitimer était l'ordinateur de bord des pilotes. " +
                "Le calibre manufacture B01 est certifié chronomètre par le COSC.",
            specs = specs(
                "Acier, lunette crantée", "43 mm",
                "Automatique, chronographe, manufacture, COSC", "Breitling B01", "Environ 70 heures", "30 mètres",
                "Noir, compteurs argentés", "Alligator noir",
                "Chronographe, date, règle à calcul circulaire",
            ),
            art = WatchArt(bezel = Bezel.FLUTED, dial = Black, texture = DialTexture.PLAIN,
                indices = Indices.BATON, subdials = 3, date = true, strap = Strap.LEATHER_BLACK),
        ),
    )

    fun byId(id: String): Watch? = watches.firstOrNull { it.id == id }

    val brands: List<String> get() = watches.map { it.brand }.distinct()

    /** Pièces mises en avant sur l'accueil. */
    val featured = listOf("patek-nautilus-5811", "ap-royal-oak-15510", "rolex-day-date-40", "lange-1", "cartier-tank-louis")
        .mapNotNull { byId(it) }
}
