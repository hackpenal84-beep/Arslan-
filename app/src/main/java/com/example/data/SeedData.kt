package com.example.data

import java.security.MessageDigest
import java.security.SecureRandom

object PasswordHasher {
    fun generateSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun hash(password: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val input = "$salt:$password".toByteArray(Charsets.UTF_8)
        return digest.digest(input).joinToString("") { "%02x".format(it) }
    }

    fun verify(password: String, salt: String, expectedHash: String): Boolean {
        val actual = hash(password, salt)
        return actual.length == expectedHash.length &&
            actual.zip(expectedHash).fold(0) { acc, (a, b) -> acc or (a.code xor b.code) } == 0
    }
}

object SeedData {
    val categories = listOf(
        CategoryEntity(
            name = "Mobile Phones",
            iconKey = "phone",
            imageKey = "res:img_p_phone",
            subtitle = "Flagship 5G & smart devices",
            sortOrder = 1
        ),
        CategoryEntity(
            name = "Electronics",
            iconKey = "headphones",
            imageKey = "res:img_p_headphones",
            subtitle = "Audio, wearables & accessories",
            sortOrder = 2
        ),
        CategoryEntity(
            name = "Computers",
            iconKey = "laptop",
            imageKey = "res:img_p_laptop",
            subtitle = "Ultrabooks & pro workstations",
            sortOrder = 3
        ),
        CategoryEntity(
            name = "Men's Fashion",
            iconKey = "mens",
            imageKey = "res:img_p_sunglasses",
            subtitle = "Tailored essentials & eyewear",
            sortOrder = 4
        ),
        CategoryEntity(
            name = "Women's Fashion",
            iconKey = "womens",
            imageKey = "res:img_p_scarf",
            subtitle = "Silk scarves & luxury edit",
            sortOrder = 5
        ),
        CategoryEntity(
            name = "Shoes",
            iconKey = "shoes",
            imageKey = "res:img_p_shoes",
            subtitle = "Italian leather & street icons",
            sortOrder = 6
        ),
        CategoryEntity(
            name = "Watches",
            iconKey = "watch",
            imageKey = "res:img_p_watch",
            subtitle = "Gold chronographs & automatics",
            sortOrder = 7
        ),
        CategoryEntity(
            name = "Beauty Products",
            iconKey = "beauty",
            imageKey = "res:img_p_serum",
            subtitle = "Clinical serums & fragrances",
            sortOrder = 8
        ),
        CategoryEntity(
            name = "Home Appliances",
            iconKey = "home",
            imageKey = "res:img_p_espresso",
            subtitle = "Smart coffee & living tech",
            sortOrder = 9
        )
    )

    val banners = listOf(
        BannerEntity(
            title = "Obsidian Flagship Edit",
            subtitle = "Up to 25% off premium mobiles, audio & laptops with nationwide Pakistan delivery.",
            badgeText = "GRAND SALE",
            ctaText = "Shop Tech",
            targetCategory = "Mobile Phones",
            imageKey = "res:img_hero_flagship",
            isActive = true,
            sortOrder = 1
        ),
        BannerEntity(
            title = "The Gold Standard Style",
            subtitle = "Chronograph watches, full-grain leather sneakers & curated luxury apparel.",
            badgeText = "NEW SEASON",
            ctaText = "Explore Fashion",
            targetCategory = "Watches",
            imageKey = "res:img_hero_fashion",
            isActive = true,
            sortOrder = 2
        ),
        BannerEntity(
            title = "Elevated Home & Beauty",
            subtitle = "Artisan espresso makers, clinical glow serums & minimalist living pieces.",
            badgeText = "BEST OFFERS",
            ctaText = "Discover More",
            targetCategory = "Home Appliances",
            imageKey = "res:img_prod_home_beauty",
            isActive = true,
            sortOrder = 3
        )
    )

    val products = listOf(
        ProductEntity(
            title = "Obsidian X Pro 5G Smartphone",
            description = "6.7\" LTPO AMOLED 120Hz display, titanium-matte black chassis, 256GB UFS 4.0 storage, triple 50MP pro optics, and 80W fast charging. Official PTA-approved warranty across Pakistan.",
            pricePkr = 249999,
            originalPricePkr = 289999,
            categoryName = "Mobile Phones",
            imageKey = "res:img_p_phone",
            rating = 4.9f,
            reviewCount = 342,
            stock = 18,
            brand = "ARL Select",
            badge = "FLAGSHIP",
            isFeatured = true,
            isTrending = true,
            isBestOffer = true,
            isNewArrival = true,
            affiliateUrl = "https://www.daraz.pk/",
            sellerName = "Daraz Official Partner"
        ),
        ProductEntity(
            title = "Aurelia Studio ANC Headphones",
            description = "Brushed champagne gold hinges paired with lambskin memory-foam earcups, adaptive active noise cancellation, 45-hour battery life, and lossless Bluetooth 5.4 audio.",
            pricePkr = 38500,
            originalPricePkr = 49000,
            categoryName = "Electronics",
            imageKey = "res:img_p_headphones",
            rating = 4.8f,
            reviewCount = 219,
            stock = 24,
            brand = "Aurelia Audio",
            badge = "TOP RATED",
            isFeatured = true,
            isTrending = true,
            isBestOffer = true,
            affiliateUrl = "https://www.amazon.com/",
            sellerName = "Amazon Global Affiliate"
        ),
        ProductEntity(
            title = "NoirBook Ultra 14\" M-Series Laptop",
            description = "Featherweight CNC matte-black aluminum ultrabook featuring a 2.8K OLED panel, 16GB unified memory, 1TB NVMe SSD, backlit keyboard, and 18-hour all-day battery.",
            pricePkr = 319000,
            originalPricePkr = 355000,
            categoryName = "Computers",
            imageKey = "res:img_p_laptop",
            rating = 4.9f,
            reviewCount = 128,
            stock = 9,
            brand = "NoirTech",
            badge = "PRO PICK",
            isFeatured = true,
            isTrending = true,
            isNewArrival = true,
            affiliateUrl = "https://www.amazon.com/",
            sellerName = "Amazon Tech Partner"
        ),
        ProductEntity(
            title = "Sovereign Gold Automatic Watch",
            description = "Precision Japanese automatic movement encased in 18K PVD gold stainless steel, deep midnight navy dial, sapphire crystal glass, and 100m water resistance.",
            pricePkr = 44900,
            originalPricePkr = 59900,
            categoryName = "Watches",
            imageKey = "res:img_p_watch",
            rating = 4.9f,
            reviewCount = 412,
            stock = 15,
            brand = "Arslan Horology",
            badge = "BEST SELLER",
            isFeatured = true,
            isTrending = true,
            isBestOffer = true,
            affiliateUrl = "https://www.daraz.pk/",
            sellerName = "Daraz Mall Partner"
        ),
        ProductEntity(
            title = "Veloce Gold-Trim Wireless Earbuds",
            description = "Sculpted matte obsidian charging case accented with a fine metallic gold band. Dual-driver spatial sound, crystal-clear AI call mics, and IPX5 sweat resistance.",
            pricePkr = 14999,
            originalPricePkr = 19999,
            categoryName = "Electronics",
            imageKey = "res:img_p_earbuds",
            rating = 4.7f,
            reviewCount = 508,
            stock = 42,
            brand = "Veloce Sound",
            badge = "DEAL",
            isBestOffer = true,
            isNewArrival = true,
            affiliateUrl = "https://www.daraz.pk/",
            sellerName = "Daraz Official Partner"
        ),
        ProductEntity(
            title = "Milano Full-Grain Black Sneakers",
            description = "Handcrafted minimalist low-top sneakers cut from supple matte black calf leather with breathable leather lining, subtle gold tongue monogram, and stitched cupsole.",
            pricePkr = 18900,
            originalPricePkr = 24500,
            categoryName = "Shoes",
            imageKey = "res:img_p_shoes",
            rating = 4.8f,
            reviewCount = 286,
            stock = 30,
            brand = "Milano Club",
            badge = "TRENDING",
            isFeatured = true,
            isTrending = true,
            isBestOffer = true,
            affiliateUrl = "https://www.daraz.pk/",
            sellerName = "ARL MART Official"
        ),
        ProductEntity(
            title = "Karat Aviator Polarized Sunglasses",
            description = "Ultra-light titanium-gold aviator frames paired with UV400 smoke-polarized lenses, silicone nose pads, and a hard matte obsidian travel case.",
            pricePkr = 7499,
            originalPricePkr = 10999,
            categoryName = "Men's Fashion",
            imageKey = "res:img_p_sunglasses",
            rating = 4.7f,
            reviewCount = 174,
            stock = 55,
            brand = "Royale Optics",
            badge = "HOT",
            isTrending = true,
            isBestOffer = true,
            isNewArrival = true,
            affiliateUrl = "https://www.daraz.pk/",
            sellerName = "ARL MART Official"
        ),
        ProductEntity(
            title = "Ivory Mulberry Silk Signature Scarf",
            description = "100% pure 19-momme mulberry silk woven in a luminous ivory damask finish with hand-rolled edges. Effortless elegance for festive and everyday wear.",
            pricePkr = 6200,
            originalPricePkr = 8500,
            categoryName = "Women's Fashion",
            imageKey = "res:img_p_scarf",
            rating = 4.9f,
            reviewCount = 198,
            stock = 36,
            brand = "Zari Atelier",
            badge = "NEW",
            isFeatured = true,
            isNewArrival = true,
            affiliateUrl = "https://www.daraz.pk/",
            sellerName = "ARL MART Official"
        ),
        ProductEntity(
            title = "24K Gold Peptide Radiance Serum",
            description = "Dermatologist-tested brightening serum infused with niacinamide, hyaluronic acid, and bio-peptides in a UV-shielded matte black glass dropper bottle.",
            pricePkr = 4850,
            originalPricePkr = 6500,
            categoryName = "Beauty Products",
            imageKey = "res:img_p_serum",
            rating = 4.8f,
            reviewCount = 624,
            stock = 64,
            brand = "Lumiere Lab",
            badge = "25% OFF",
            isTrending = true,
            isBestOffer = true,
            isNewArrival = true,
            affiliateUrl = "https://www.daraz.pk/",
            sellerName = "Daraz Beauty Partner"
        ),
        ProductEntity(
            title = "Barista Noir Smart Espresso Maker",
            description = "Compact 19-bar matte black espresso machine with instant thermoblock heating, brushed steel drip tray, programmable cup volume, and whisper-quiet pump.",
            pricePkr = 42500,
            originalPricePkr = 52000,
            categoryName = "Home Appliances",
            imageKey = "res:img_p_espresso",
            rating = 4.8f,
            reviewCount = 143,
            stock = 12,
            brand = "Casa Noir",
            badge = "LIMITED",
            isFeatured = true,
            isBestOffer = true,
            affiliateUrl = "https://www.amazon.com/",
            sellerName = "Amazon Home Partner"
        ),
        ProductEntity(
            title = "Stoneware Ultrasonic Aroma Diffuser",
            description = "Hand-finished matte ceramic essential oil diffuser with oak trim, 200ml water reservoir, auto shut-off safety sensor, and warm ambient halo lighting.",
            pricePkr = 5900,
            originalPricePkr = 7900,
            categoryName = "Home Appliances",
            imageKey = "res:img_p_diffuser",
            rating = 4.6f,
            reviewCount = 97,
            stock = 28,
            brand = "Casa Noir",
            badge = "NEW",
            isNewArrival = true,
            affiliateUrl = "https://www.daraz.pk/",
            sellerName = "ARL MART Official"
        ),
        ProductEntity(
            title = "Prime Air 5G Fold-Edition Mobile",
            description = "Slim obsidian glass smartphone with 120Hz crisp display, 108MP stabilized main sensor, stereo Dolby speakers, and all-day 5200mAh fast-charge battery.",
            pricePkr = 169999,
            originalPricePkr = 194999,
            categoryName = "Mobile Phones",
            imageKey = "res:img_p_phone",
            rating = 4.7f,
            reviewCount = 164,
            stock = 20,
            brand = "ARL Select",
            badge = "VALUE",
            isBestOffer = true,
            affiliateUrl = "https://www.daraz.pk/",
            sellerName = "Daraz Mall Partner"
        )
    )

    val notifications = listOf(
        NotificationEntity(
            title = "Welcome to ARL MART",
            body = "Your Shopping, Your Choice. Enjoy express Cash on Delivery & verified partner deals across Pakistan.",
            isRead = false
        ),
        NotificationEntity(
            title = "Grand Obsidian Sale Live",
            body = "Save up to 25% on flagship smartphones, gold chronographs, and studio headphones this week.",
            isRead = false
        ),
        NotificationEntity(
            title = "Affiliate Partner Transparency",
            body = "Selected products link directly to verified original sellers with full click tracking & disclosure.",
            isRead = true
        )
    )
}
