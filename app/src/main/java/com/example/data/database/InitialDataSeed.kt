package com.example.data.database

import com.example.data.dao.*
import com.example.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object InitialDataSeed {
    suspend fun seedDatabaseIfEmpty(database: AppDatabase) {
        withContext(Dispatchers.IO) {
            val userDao = database.userDao()
            val rotationDao = database.rotationDao()
            val dishDao = database.dishDao()
            val eventDao = database.eventDao()
            val attendanceDao = database.attendanceDao()

            // Check if users already seeded
            val existingQueue = rotationDao.getRotationQueueList()
            if (existingQueue.isNotEmpty()) return@withContext

            // 1. Seed 11 Daret Friends in exact rotation order
            val users = listOf(
                User(id = 1, fullName = "Ayoub", profileImage = "avatar_1", phoneNumber = "+212 661 112233", whatsappNumber = "+212 661 112233", email = "ayoub@example.com", foodPreferences = "Tajine de veau aux pruneaux & Pastilla", allergies = "Aucune", notes = "Prochain hôte - Vendredi 4 Septembre"),
                User(id = 2, fullName = "Aymane", profileImage = "avatar_2", phoneNumber = "+212 662 223344", whatsappNumber = "+212 662 223344", email = "aymane@example.com", foodPreferences = "Grillades beldi & Tanjia marrakchia", allergies = "Aucune", notes = "Membre #2 dans l'ordre de rotation"),
                User(id = 3, fullName = "Taha", profileImage = "avatar_3", phoneNumber = "+212 663 334455", whatsappNumber = "+212 663 334455", email = "taha@example.com", foodPreferences = "Couscous royal & Rfissa au poulet beldi", allergies = "Aucune", notes = "Amateur de grand thé à la menthe"),
                User(id = 4, fullName = "Mehdi", profileImage = "avatar_4", phoneNumber = "+212 664 445566", whatsappNumber = "+212 664 445566", email = "mehdi@example.com", foodPreferences = "Pastilla fruits de mer & Poisson", allergies = "Arachides", notes = "Master thé de menthe et pâtisseries"),
                User(id = 5, fullName = "Hatim", profileImage = "avatar_5", phoneNumber = "+212 665 556677", whatsappNumber = "+212 665 556677", email = "hatim@example.com", foodPreferences = "Méchoui d'agneau & Chwa brochettes", allergies = "Aucune", notes = "Spécialiste cuisson au feu de bois"),
                User(id = 6, fullName = "Anas", profileImage = "avatar_6", phoneNumber = "+212 666 667788", whatsappNumber = "+212 666 667788", email = "anas@example.com", foodPreferences = "Tajine de kefta aux œufs & Djaj mhamer", allergies = "Lactose modéré", notes = "Toujours très enthousiaste"),
                User(id = 7, fullName = "Brahim", profileImage = "avatar_7", phoneNumber = "+212 667 778899", whatsappNumber = "+212 667 778899", email = "brahim@example.com", foodPreferences = "Jdad mhamer bel dghmira", allergies = "Aucune", notes = "Animation musicale de la soirée"),
                User(id = 8, fullName = "Amine", profileImage = "avatar_8", phoneNumber = "+212 668 889900", whatsappNumber = "+212 668 889900", email = "amine@example.com", foodPreferences = "Seffa medfouna & Couscous tfaya", allergies = "Sensible au gluten", notes = "Joue du luth traditionnel"),
                User(id = 9, fullName = "Youssef", profileImage = "avatar_9", phoneNumber = "+212 669 990011", whatsappNumber = "+212 669 990011", email = "youssef@example.com", foodPreferences = "Tajine d'agneau aux pruneaux", allergies = "Aucune", notes = "Hôte de la précédente édition"),
                User(id = 10, fullName = "Wadia", profileImage = "avatar_10", phoneNumber = "+212 670 001122", whatsappNumber = "+212 670 001122", email = "wadia@example.com", foodPreferences = "Pastilla au poulet & Couscous aux sept légumes", allergies = "Aucune", notes = "Aime les grandes tables conviviales"),
                User(id = 11, fullName = "Aymane TL", profileImage = "avatar_11", phoneNumber = "+212 671 112233", whatsappNumber = "+212 671 112233", email = "aymane.tl@example.com", foodPreferences = "Pastilla au poulet & Chwa mixte", allergies = "Aucune", notes = "Team Lead / Coordinateur du groupe Daret")
            )
            userDao.insertUsers(users)

            // 2. Seed Rotation Queue (1 to 11)
            val rotationItems = listOf(
                RotationItem(id = 1, userId = 1, position = 1, lastHostedAt = null, hostedCount = 0), // Ayoub (Next Host)
                RotationItem(id = 2, userId = 2, position = 2, lastHostedAt = null, hostedCount = 0), // Aymane
                RotationItem(id = 3, userId = 3, position = 3, lastHostedAt = null, hostedCount = 0), // Taha
                RotationItem(id = 4, userId = 4, position = 4, lastHostedAt = null, hostedCount = 0), // Mehdi
                RotationItem(id = 5, userId = 5, position = 5, lastHostedAt = null, hostedCount = 0), // Hatim
                RotationItem(id = 6, userId = 6, position = 6, lastHostedAt = null, hostedCount = 0), // Anas
                RotationItem(id = 7, userId = 7, position = 7, lastHostedAt = null, hostedCount = 0), // Brahim
                RotationItem(id = 8, userId = 8, position = 8, lastHostedAt = null, hostedCount = 0), // Amine
                RotationItem(id = 9, userId = 9, position = 9, lastHostedAt = System.currentTimeMillis() - 30L * 24 * 3600 * 1000, hostedCount = 1), // Youssef
                RotationItem(id = 10, userId = 10, position = 10, lastHostedAt = null, hostedCount = 0), // Wadia
                RotationItem(id = 11, userId = 11, position = 11, lastHostedAt = null, hostedCount = 0)  // Aymane TL
            )
            rotationDao.insertRotationItems(rotationItems)

            // Seed initial adjustment note
            rotationDao.insertAdjustment(
                RotationAdjustment(
                    affectedUserId = 1,
                    previousPosition = 1,
                    newPosition = 1,
                    adjustmentType = "reorder",
                    reason = "Ordre de rotation fixé : Ayoub hôte le 1er vendredi de septembre (04/09/2026).",
                    changedBy = "Aymane TL (Admin)"
                )
            )

            // 3. Seed Official Moroccan Dishes requested by Daret guidelines
            val dishes = listOf(
                // Poulet / Volaille & Pastillas / Incontournables
                Dish(id = 1, nameFr = "Pastilla au poulet", nameAr = "بسطيلة بالدجاج", category = "main", description = "Feuilleté traditionnel au poulet effiloché, amandes grillées, cannelle et sucre glace", image = "img_pastilla_poulet_1784670828596", dietaryTags = "nuts,gluten", servingSize = "8-10 personnes", popularityScore = 10, timesServed = 3),
                Dish(id = 2, nameFr = "Pastilla aux fruits de mer", nameAr = "بسطيلة بالحوت", category = "main", description = "Pastilla raffinée aux crevettes, calamars, poisson blanc et vermicelle chinoise aux épices marines", image = "img_pastilla_seafood_1784723341922", dietaryTags = "seafood,spicy", servingSize = "8-10 personnes", popularityScore = 9, timesServed = 2),
                Dish(id = 3, nameFr = "Poulet aux olives et citron confit", nameAr = "دجاج محمر بالزيتون والحامض", category = "main", description = "Poulet beldi rôti au four avec dghmira onctueuse, olives vertes et citrons confits", image = "img_poulet_olives_1784723359300", dietaryTags = "gluten-free", servingSize = "6-8 personnes", popularityScore = 10, timesServed = 4),
                Dish(id = 4, nameFr = "Poulet farci", nameAr = "دجاج معمر", category = "main", description = "Poulet rôti farci à la vermicelle chinoise, champignons, foies et épices royales", image = "img_poulet_olives_1784723359300", dietaryTags = "spicy", servingSize = "6-8 personnes", popularityScore = 8, timesServed = 2),
                Dish(id = 5, nameFr = "Rfissa", nameAr = "رفيسة بالدجاج البلدي", category = "main", description = "Feuilletés de trid arrosés d'un bouillon aromatique au fenugrec, lentilles et poulet fermier", image = "img_rfissa_beldi_1784723372156", dietaryTags = "gluten", servingSize = "8 personnes", popularityScore = 9, timesServed = 3),
                Dish(id = 6, nameFr = "Seffa medfouna", nameAr = "السفة المدفونة", category = "main", description = "Dôme de vermicelles à la vapeur cachant du poulet fondant aux épices et amandes", image = "img_rfissa_beldi_1784723372156", dietaryTags = "nuts,gluten", servingSize = "8 personnes", popularityScore = 9, timesServed = 2),

                // Viandes & Plats de Fête
                Dish(id = 7, nameFr = "Méchoui", nameAr = "مشوي الغنمي", category = "main", description = "Épaule d'agneau rôtie lentement au four traditionnel avec cumin et sel", image = "img_mechoui_agneau_1784723408615", dietaryTags = "gluten-free", servingSize = "10 personnes", popularityScore = 10, timesServed = 2),
                Dish(id = 8, nameFr = "Épaule d’agneau rôtie", nameAr = "كتف الغنمي محمر", category = "main", description = "Épaule d'agneau fondante dorée au four, servie avec cumin, sel et piment doux", image = "img_mechoui_agneau_1784723408615", dietaryTags = "gluten-free", servingSize = "8-10 personnes", popularityScore = 9, timesServed = 2),
                Dish(id = 9, nameFr = "Tanjia marrakchia", nameAr = "طنجية مراكشية", category = "main", description = "Plat emblématique de Marrakech mijoté dans une jarre en terre cuite avec smen et cumin", image = "img_tanjia_marrakchia_1784723394596", dietaryTags = "gluten-free", servingSize = "6-8 personnes", popularityScore = 10, timesServed = 3),
                Dish(id = 10, nameFr = "Mrouzia", nameAr = "المروزية المغربية", category = "main", description = "Tajine d'agneau sucré-salé aux ras el hanout, amandes grillées, miel et raisins secs", image = "img_tajine_pruneaux_1784670838866", dietaryTags = "nuts,gluten-free", servingSize = "6-8 personnes", popularityScore = 9, timesServed = 1),
                Dish(id = 11, nameFr = "Viande cuite à la vapeur", nameAr = "لحم مبخر", category = "main", description = "Viande d'agneau tendre cuite à la vapeur au cumin et au sel beldi", image = "img_mechoui_agneau_1784723408615", dietaryTags = "gluten-free", servingSize = "8 personnes", popularityScore = 8, timesServed = 2),
                Dish(id = 12, nameFr = "Gigot d’agneau au four", nameAr = "فخذ الغنمي محمر", category = "main", description = "Gigot d'agneau rôti aux gousses d'ail, romarin et beurre infusé aux herbes", image = "img_mechoui_agneau_1784723408615", dietaryTags = "gluten-free", servingSize = "8-10 personnes", popularityScore = 9, timesServed = 1),

                // Poissons & Fruits de mer
                Dish(id = 13, nameFr = "Poisson farci au four", nameAr = "حوت معمر في الفرن", category = "main", description = "Grand poisson de roche farci à la chermoula, vermicelle et crevettes", image = "img_seafood_platter_1784723426985", dietaryTags = "seafood,gluten-free", servingSize = "6-8 personnes", popularityScore = 8, timesServed = 1),
                Dish(id = 14, nameFr = "Grand poisson grillé", nameAr = "سمك كبير مشوي", category = "main", description = "Poisson frais grillé aux épices méditerranéennes et citron vert", image = "img_seafood_platter_1784723426985", dietaryTags = "seafood,gluten-free", servingSize = "6-8 personnes", popularityScore = 8, timesServed = 1),
                Dish(id = 15, nameFr = "Plateau de fruits de mer", nameAr = "طبق فواكه البحر", category = "main", description = "Plateau prestigieux de crevettes royales, langoustines, calamars et crevettes grises", image = "img_seafood_platter_1784723426985", dietaryTags = "seafood", servingSize = "8 personnes", popularityScore = 9, timesServed = 1),

                // Autres grands plats à partager — pas d'entrées ni de petits accompagnements
                Dish(id = 16, nameFr = "Chwa mixte", nameAr = "الشوا مشكل", category = "main", description = "Grande sélection de viande grillée au charbon : côtelettes, kefta et brochettes", image = "img_mechoui_agneau_1784723408615", dietaryTags = "gluten-free", servingSize = "8-10 personnes", popularityScore = 10, timesServed = 4),
                Dish(id = 17, nameFr = "Tajine de viande aux pruneaux", nameAr = "طاجين اللحم بالبرقوق", category = "main", description = "Grand tajine de viande fondante aux pruneaux, amandes grillées, cannelle et sésame", image = "img_tajine_pruneaux_1784670838866", dietaryTags = "nuts,gluten-free", servingSize = "8 personnes", popularityScore = 10, timesServed = 5),
                Dish(id = 18, nameFr = "Couscous aux sept légumes", nameAr = "كسكس بسبع خضاري", category = "main", description = "Grand couscous familial à la viande, pois chiches et sept légumes", image = "img_moroccan_feast_hero_1784670818414", dietaryTags = "gluten", servingSize = "10-12 personnes", popularityScore = 10, timesServed = 5),
                Dish(id = 19, nameFr = "Djaj mhamer bel dghmira", nameAr = "دجاج محمر بالدغميرة", category = "main", description = "Poulet rôti et doré, servi avec une dghmira généreuse aux oignons et épices marocaines", image = "img_poulet_olives_1784723359300", dietaryTags = "gluten-free", servingSize = "6-8 personnes", popularityScore = 10, timesServed = 4),
                Dish(id = 20, nameFr = "Tajine de kefta aux œufs", nameAr = "طاجين الكفتة بالبيض", category = "main", description = "Grand tajine de kefta à la sauce tomate épicée, terminé avec des œufs", image = "img_tajine_pruneaux_1784670838866", dietaryTags = "gluten-free", servingSize = "6-8 personnes", popularityScore = 9, timesServed = 3),
                Dish(id = 21, nameFr = "Couscous tfaya", nameAr = "كسكس بالتفاية", category = "main", description = "Couscous de fête au poulet, oignons caramélisés, raisins secs et cannelle", image = "img_moroccan_feast_hero_1784670818414", dietaryTags = "gluten", servingSize = "8-10 personnes", popularityScore = 9, timesServed = 2)
            )
            dishDao.insertDishes(dishes)

            // 4. Seed 2 Completed Events & 1 Upcoming Event for Ayoub (04/09/2026)
            val event1 = Event(
                id = 1,
                title = "Daret #1 – Tajine d'Inauguration chez Youssef",
                slug = "ev-youssef-20260620",
                hostUserId = 9,
                eventType = "dinner",
                date = "2026-06-20",
                startTime = "20:00",
                endTime = "23:30",
                venueName = "Villa Youssef",
                address = "12 Rue des Oliviers, Souissi, Rabat",
                googleMapsUrl = "https://maps.google.com/?q=Rabat+Souissi",
                description = "Soirée d'ouverture officielle de notre rotation Daret. Ambiance chaleureuse et Tajine d'agneau mémorable !",
                coverImage = "img_moroccan_feast_hero_1784670818414",
                guestLimit = 12,
                dressCode = "Tenue traditionnelle / Beldi élégant",
                status = "completed",
                publicLinkEnabled = true,
                drinksNotes = "Thé à la menthe et jus d'orange pressé",
                dessertsNotes = "Pastilla au lait Jawhara",
                rating = 4.9f,
                totalCost = 1400.0,
                costPerPerson = 175.0
            )

            val event2 = Event(
                id = 2,
                title = "Daret #2 – Grand Couscous Vendredi chez Mehdi",
                slug = "ev-mehdi-20260705",
                hostUserId = 4,
                eventType = "lunch",
                date = "2026-07-05",
                startTime = "13:30",
                endTime = "17:00",
                venueName = "Maison Mehdi",
                address = "45 Avenue Hassan II, Agdal, Rabat",
                googleMapsUrl = "https://maps.google.com/?q=Rabat+Agdal",
                description = "Couscous royal du vendredi rassembleur avec option poisson frais d'El Jadida.",
                coverImage = "img_moroccan_feast_hero_1784670818414",
                guestLimit = 12,
                dressCode = "Décontracté",
                status = "completed",
                publicLinkEnabled = true,
                drinksNotes = "Lben frais et thé aux herbes",
                dessertsNotes = "Corbeille de fruits de saison",
                rating = 5.0f,
                totalCost = 1600.0,
                costPerPerson = 200.0
            )

            // Upcoming event: First Friday of September (04/09/2026) chez Ayoub (#1)
            val upcomingEvent = Event(
                id = 3,
                title = "Daret #3 – Grand Dîner de Rentrée chez Ayoub & Aymane",
                slug = "ev-ayoub-20260904",
                hostUserId = 1, // Ayoub
                coHostUserId = 2, // Aymane (Co-hôte)
                eventType = "dinner",
                date = "2026-09-04", // 1st Friday of September 2026
                startTime = "20:30",
                endTime = "23:45",
                venueName = "Résidence Ayoub",
                address = "Avenue Annakhil, Hay Riad, Rabat",
                googleMapsUrl = "https://maps.google.com/?q=Rabat+Hay+Riad",
                description = "Grand repas de rentrée chez Ayoub pour démarrer le nouveau cycle Daret ! Ayoub nous accueille le 1er vendredi de septembre pour une soirée gastronomique inoubliable.",
                coverImage = "img_pastilla_poulet_1784670828596",
                guestLimit = 12,
                dressCode = "Chic & Chaleureux",
                status = "confirmed",
                publicLinkEnabled = true,
                drinksNotes = "Thé à la menthe de Meknès, Citronnade artisanale",
                dessertsNotes = "Cornes de gazelle et Jawhara croustillante",
                specialInstructions = "Stationnement disponible devant la résidence."
            )

            eventDao.insertEvents(listOf(event1, event2, upcomingEvent))

            // Event 3: uniquement de grands plats marocains à partager
            val eventDishes = listOf(
                EventDish(eventId = 3, dishId = 1, dishType = "main", notes = "Pastilla au poulet traditionnelle"),
                EventDish(eventId = 3, dishId = 17, dishType = "main", notes = "Tajine de viande aux pruneaux et amandes"),
                EventDish(eventId = 3, dishId = 19, dishType = "main", notes = "Djaj mhamer bel dghmira"),
                EventDish(eventId = 3, dishId = 16, dishType = "main", notes = "Chwa mixte au charbon")
            )
            eventDao.insertEventDishes(eventDishes)

            // Seed attendances for Upcoming Event #3 (All 11 Members)
            val attendances = listOf(
                Attendance(eventId = 3, userId = 1, response = "present", additionalGuests = 0, message = "Hôte - Bienvenue à tous le vendredi 4 septembre chez moi !"),
                Attendance(eventId = 3, userId = 2, response = "present", additionalGuests = 1, message = "Aymane : Présent +1 ! Hâte d'inaugurer la rentrée chez Ayoub."),
                Attendance(eventId = 3, userId = 3, response = "present", additionalGuests = 0, message = "Taha : Présent avec plaisir, je m'occupe des fruits."),
                Attendance(eventId = 3, userId = 4, response = "present", additionalGuests = 0, message = "Mehdi : Présent ! Je ramène le thé à la menthe spé de Meknès."),
                Attendance(eventId = 3, userId = 5, response = "maybe", additionalGuests = 0, message = "Hatim : Je confirme d'ici mercredi selon mon vol."),
                Attendance(eventId = 3, userId = 6, response = "present", additionalGuests = 0, message = "Anas : Comptez sur moi !"),
                Attendance(eventId = 3, userId = 7, response = "present", additionalGuests = 0, message = "Brahim : Présent ! J'apporte mon luth pour l'ambiance."),
                Attendance(eventId = 3, userId = 8, response = "present", additionalGuests = 0, message = "Amine : Présent avec grand plaisir !"),
                Attendance(eventId = 3, userId = 9, response = "present", additionalGuests = 1, message = "Youssef : Présent + 1. Bravo Ayoub pour l'organisation !"),
                Attendance(eventId = 3, userId = 10, response = "unanswered", additionalGuests = 0),
                Attendance(eventId = 3, userId = 11, response = "present", additionalGuests = 0, message = "Aymane TL : Présent ! Ordre de rotation validé.")
            )
            attendanceDao.insertAttendances(attendances)
        }
    }
}
