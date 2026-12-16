package com.travel.bahtanddong.data

import androidx.compose.ui.graphics.Color

enum class TripCountry(
    val code: String,
    val label: String,
    val symbol: String,
    val flag: String,
    val defaultRatePerEur: Double
) {
    THAILAND("THB", "Thailand", "฿", "🇹🇭", 36.44),
    VIETNAM("VND", "Vietnam", "₫", "🇻🇳", 27955.0)
}

enum class ExpenseCategory(val label: String) {
    FOOD("Food & Drink"),
    TRANSPORT("Transport"),
    STAY("Stay"),
    ACTIVITIES("Activities"),
    OTHER("Other")
}

enum class PaymentMethod(val label: String) {
    CASH("Cash"),
    CARD("Card")
}

data class ExpenseItem(
    val id: String,
    val country: TripCountry,
    val localAmount: Double,
    val eurAmount: Double,
    val category: ExpenseCategory,
    val paymentMethod: PaymentMethod,
    val note: String,
    val timestampMillis: Long
)

data class EmergencyProfile(
    val insuranceProvider: String = "Univé Reisverzekering",
    val policyNumber: String = "Add your policy #",
    val insurancePhone: String = "+31 592 349 349",
    val hotelName: String = "Current Guesthouse / Hostel",
    val hotelLocalAddress: String = "Tap Edit to save address in Thai or Vietnamese for Grab/taxi drivers"
)

data class BanknoteInfo(
    val country: TripCountry,
    val value: Double,
    val displayValue: String,
    val colorName: String,
    val cardColor: Color,
    val textColor: Color,
    val warningTag: String? = null
)

data class PhraseCard(
    val country: TripCountry,
    val english: String,
    val nativeScript: String,
    val phonetic: String,
    val category: String
)

data class FairPriceItem(
    val country: TripCountry,
    val item: String,
    val localRange: String,
    val typicalLocal: Double
)

object StaticTravelData {
    val banknotes = listOf(
        // Thailand
        BanknoteInfo(TripCountry.THAILAND, 20.0, "฿ 20", "Green", Color(0xFF2E7D32), Color.White),
        BanknoteInfo(TripCountry.THAILAND, 50.0, "฿ 50", "Blue", Color(0xFF1565C0), Color.White),
        BanknoteInfo(TripCountry.THAILAND, 100.0, "฿ 100", "Red", Color(0xFFC62828), Color.White),
        BanknoteInfo(TripCountry.THAILAND, 500.0, "฿ 500", "Purple", Color(0xFF6A1B9A), Color.White),
        BanknoteInfo(TripCountry.THAILAND, 1000.0, "฿ 1,000", "Brown / Grey", Color(0xFF5D4037), Color.White),
        // Vietnam
        BanknoteInfo(TripCountry.VIETNAM, 10000.0, "₫ 10,000", "Yellow / Brown", Color(0xFFB7950B), Color.White),
        BanknoteInfo(TripCountry.VIETNAM, 20000.0, "₫ 20,000", "Dark Blue", Color(0xFF1A5276), Color.White, "Watch out: looks like 500k"),
        BanknoteInfo(TripCountry.VIETNAM, 50000.0, "₫ 50,000", "Pink / Red", Color(0xFFAD1457), Color.White),
        BanknoteInfo(TripCountry.VIETNAM, 100000.0, "₫ 100,000", "Green", Color(0xFF1E8449), Color.White),
        BanknoteInfo(TripCountry.VIETNAM, 200000.0, "₫ 200,000", "Orange / Red", Color(0xFFD35400), Color.White),
        BanknoteInfo(TripCountry.VIETNAM, 500000.0, "₫ 500,000", "Cyan Blue", Color(0xFF00838F), Color.White, "Check zeros! ~25× a 20k note")
    )

    val phrases = listOf(
        // Thailand
        PhraseCard(TripCountry.THAILAND, "Not spicy please", "ไม่เผ็ดครับ / ค่ะ", "Mai phet khrap / kha", "Food"),
        PhraseCard(TripCountry.THAILAND, "A little spicy", "เผ็ดนิดหน่อย", "Phet nit noi", "Food"),
        PhraseCard(TripCountry.THAILAND, "No ice please", "ไม่ใส่น้ำแข็ง", "Mai sai nam khaeng", "Food"),
        PhraseCard(TripCountry.THAILAND, "How much is this?", "อันนี้เท่าไหร่?", "An nee thao rai?", "Market"),
        PhraseCard(TripCountry.THAILAND, "Check / Bill please", "เช็คบิลด้วยครับ / ค่ะ", "Check bin duay", "Food"),
        PhraseCard(TripCountry.THAILAND, "Thank you", "ขอบคุณครับ / ค่ะ", "Khob khun khrap / kha", "Basics"),
        // Vietnam
        PhraseCard(TripCountry.VIETNAM, "Not spicy please", "Không cay nhé", "Khong kai nyeh", "Food"),
        PhraseCard(TripCountry.VIETNAM, "No ice please", "Không đá nhé", "Khong dah nyeh", "Food"),
        PhraseCard(TripCountry.VIETNAM, "How much is this?", "Cái này bao nhiêu tiền?", "Kai nai bao nyew tien?", "Market"),
        PhraseCard(TripCountry.VIETNAM, "Bill please", "Tính tiền nhé", "Tinh tien nyeh", "Food"),
        PhraseCard(TripCountry.VIETNAM, "Delicious!", "Ngon quá!", "Ngon kwah!", "Food"),
        PhraseCard(TripCountry.VIETNAM, "Thank you", "Cảm ơn", "Kahm uhn", "Basics")
    )

    val fairPrices = listOf(
        FairPriceItem(TripCountry.THAILAND, "Street Pad Thai / Fried Rice", "฿ 50 – 80", 65.0),
        FairPriceItem(TripCountry.THAILAND, "Fruit Shake / Iced Coffee", "฿ 35 – 60", 45.0),
        FairPriceItem(TripCountry.THAILAND, "Thai Massage (1 hr)", "฿ 250 – 350", 300.0),
        FairPriceItem(TripCountry.THAILAND, "Scooter Rental (24h)", "฿ 200 – 300", 250.0),
        FairPriceItem(TripCountry.THAILAND, "Laundry (per kg)", "฿ 35 – 50", 40.0),
        FairPriceItem(TripCountry.VIETNAM, "Bánh Mì (Street)", "₫ 20k – 35k", 25000.0),
        FairPriceItem(TripCountry.VIETNAM, "Phở / Bún Chả Bowl", "₫ 40k – 65k", 50000.0),
        FairPriceItem(TripCountry.VIETNAM, "Cà Phê Sữa Đá (Iced Coffee)", "₫ 20k – 35k", 25000.0),
        FairPriceItem(TripCountry.VIETNAM, "Fresh Bia Hơi (Draft Beer)", "₫ 10k – 20k", 15000.0),
        FairPriceItem(TripCountry.VIETNAM, "Scooter Rental (24h)", "₫ 120k – 180k", 150000.0),
        FairPriceItem(TripCountry.VIETNAM, "Laundry (per kg)", "₫ 25k – 40k", 30000.0)
    )
}
