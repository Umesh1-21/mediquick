package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.platform.testTag
import com.example.data.CartItem
import com.example.data.Medicine
import com.example.data.Order
import com.example.data.Prescription
import com.example.viewmodel.PharmacyViewModel
import com.example.viewmodel.AssistantState
import com.example.viewmodel.Message
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class AppLanguage(val code: String, val name: String, val nativeName: String)

val languagesList = listOf(
    AppLanguage("en", "English", "English"),
    AppLanguage("hi", "Hindi", "हिंदी"),
    AppLanguage("bn", "Bengali", "বাংলা"),
    AppLanguage("te", "Telugu", "తెలుగు"),
    AppLanguage("mr", "Marathi", "मराठी"),
    AppLanguage("ta", "Tamil", "தமிழ்"),
    AppLanguage("gu", "Gujarati", "ગુજરાતી"),
    AppLanguage("kn", "Kannada", "ಕನ್ನಡ"),
    AppLanguage("ml", "Malayalam", "മലയാളം"),
    AppLanguage("pa", "Punjabi", "ਪੰਜਾਬੀ"),
    AppLanguage("or", "Odia", "ଓଡ଼ିଆ")
)

fun getLocalizedString(key: String, lang: String): String {
    val en = mapOf(
        "DELIVERING_TO" to "DELIVERING TO",
        "ACTIVE_ORDER" to "ACTIVE ORDER #%s",
        "ORDER_DELIVERED" to "Delivered ✔",
        "ORDER_SHIPPED" to "Out for delivery • Reaching village shortly",
        "UPLOAD_PRESCRIPTION" to "UPLOAD\nPRESCRIPTION",
        "ORDER_IN_1_MIN" to "Order in 1 minute",
        "TAKE_PHOTO" to "TAKE PHOTO",
        "MEDICINE_CATEGORIES" to "MEDICINE CATEGORIES",
        "SEE_ALL" to "See All",
        "SEARCH_PLACEHOLDER" to "Dawa ka naam khoje... (Search medicines)",
        "AVAILABLE_MEDICINES" to "Available Medicines (%s found):",
        "NO_MEDICINE_FOUND" to "Koi dawa nahi mili.\nSearch another medicine or ask AI helper!",
        "YOUR_PROFILE" to "YOUR PROFILE",
        "HEALTH_DASHBOARD" to "Health Dashboard",
        "PATIENT_NAME_LABEL" to "Patient Name",
        "AGE_GENDER_LABEL" to "Age & Gender",
        "VILLAGE_ADDRESS_LABEL" to "Village Address",
        "MOBILE_NUMBER_LABEL" to "Mobile Number",
        "SELECT_LANGUAGE" to "SELECT LANGUAGE",
        "SAVE_CLOSE" to "Save & Close Details",
        "ENTER_NAME" to "Enter patient name",
        "ENTER_AGE" to "e.g. 52 Years • Male",
        "ENTER_ADDRESS" to "Enter delivery address",
        "ENTER_PHONE" to "Enter mobile number",
        "FEVER_PAIN" to "Fever & Pain",
        "VITAMINS" to "Vitamins",
        "DIGESTION" to "Digestion",
        "FIRST_AID" to "First Aid",
        "COLD_COUGH" to "Cold & Cough",
        "DIABETES" to "Diabetes",
        "BLOOD_PRESSURE" to "Blood Pressure"
    )

    val hi = mapOf(
        "DELIVERING_TO" to "यहाँ भेज रहे हैं",
        "ACTIVE_ORDER" to "सक्रिय आर्डर #%s",
        "ORDER_DELIVERED" to "पहुंच गया ✔",
        "ORDER_SHIPPED" to "डिलीवरी के लिए रवाना • गाँव पहुँचने वाला है",
        "UPLOAD_PRESCRIPTION" to "पर्चा\nअपलोड करें",
        "ORDER_IN_1_MIN" to "1 मिनट में ऑर्डर करें",
        "TAKE_PHOTO" to "पर्चे की फोटो लें",
        "MEDICINE_CATEGORIES" to "दवाइयों की श्रेणियाँ",
        "SEE_ALL" to "सभी देखें",
        "SEARCH_PLACEHOLDER" to "दवा का नाम खोजें...",
        "AVAILABLE_MEDICINES" to "उपलब्ध दवाइयां (%s मिलीं):",
        "NO_MEDICINE_FOUND" to "कोई दवा नहीं मिली।\nकृपया दूसरा नाम खोजें या हेल्पर साथी से पूछें!",
        "YOUR_PROFILE" to "आपका स्वास्थ्य प्रोफ़ाइल",
        "HEALTH_DASHBOARD" to "सुरक्षित स्वास्थ्य खाता",
        "PATIENT_NAME_LABEL" to "रोगी का नाम",
        "AGE_GENDER_LABEL" to "आयु और लिंग",
        "VILLAGE_ADDRESS_LABEL" to "गाँव का पता",
        "MOBILE_NUMBER_LABEL" to "मोबाइल नंबर",
        "SELECT_LANGUAGE" to "ऐप की भाषा चुनें",
        "SAVE_CLOSE" to "सहेजें और बंद करें",
        "ENTER_NAME" to "नाम दर्ज करें",
        "ENTER_AGE" to "जैसे: 52 Years • Male",
        "ENTER_ADDRESS" to "पता दर्ज करें",
        "ENTER_PHONE" to "मोबाइल नंबर दर्ज करें",
        "FEVER_PAIN" to "दर्द और बुखार",
        "VITAMINS" to "विटामिन्स",
        "DIGESTION" to "पाचन / पेट",
        "FIRST_AID" to "प्राथमिक उपचार",
        "COLD_COUGH" to "सर्दी और खांसी",
        "DIABETES" to "डायबिटीज",
        "BLOOD_PRESSURE" to "ब्लड प्रेशर"
    )

    val bn = mapOf(
        "DELIVERING_TO" to "এখানে ডেলিভারি হচ্ছে",
        "ACTIVE_ORDER" to "সক্রিয় অর্ডার #%s",
        "ORDER_DELIVERED" to "ডেলিভারি সম্পন্ন ✔",
        "ORDER_SHIPPED" to "ডেলিভারির জন্য পাঠানো হয়েছে • শীঘ্রই গ্রামে পৌঁছাচ্ছে",
        "UPLOAD_PRESCRIPTION" to "প্রেসক্রিপশন\nআপলোড করুন",
        "ORDER_IN_1_MIN" to "১ মিনিটে অর্ডার করুন",
        "TAKE_PHOTO" to "ফটো তুলুন",
        "MEDICINE_CATEGORIES" to "ওষুধের বিভাগসমূহ",
        "SEE_ALL" to "সব দেখুন",
        "SEARCH_PLACEHOLDER" to "ওষুধের নাম খুঁজুন...",
        "AVAILABLE_MEDICINES" to "উপলব্ধ ওষুধ (%sটি পাওয়া গেছে):",
        "NO_MEDICINE_FOUND" to "কোনো ওষুধ পাওয়া যায়নি।\nঅন্য ওষুধ খুঁজুন বা এআই হেল্পারের সাহায্য নিন!",
        "YOUR_PROFILE" to "আপনার প্রোফাইল",
        "HEALTH_DASHBOARD" to "স্বাস্থ্য ড্যাশবোর্ড",
        "PATIENT_NAME_LABEL" to "রোগীর নাম",
        "AGE_GENDER_LABEL" to "বয়স ও লিঙ্গ",
        "VILLAGE_ADDRESS_LABEL" to "গ্রামের ঠিকানা",
        "MOBILE_NUMBER_LABEL" to "মোবাইল নম্বর",
        "SELECT_LANGUAGE" to "ভাষা নির্বাচন করুন",
        "SAVE_CLOSE" to "সংরক্ষণ করুন এবং বন্ধ করুন",
        "ENTER_NAME" to "রোগীর নাম লিখুন",
        "ENTER_AGE" to "যেমন: 52 Years • Male",
        "ENTER_ADDRESS" to "ডেলিভারির ঠিকানা লিখুন",
        "ENTER_PHONE" to "মোবাইল নম্বর লিখুন",
        "FEVER_PAIN" to "জ্বর ও ব্যথা",
        "VITAMINS" to "ভিটামিন",
        "DIGESTION" to "হজম ও গ্যাস্ট্রিক",
        "FIRST_AID" to "প্রাথমিক চিকিৎসা",
        "COLD_COUGH" to "সর্দি ও কাশি",
        "DIABETES" to "ডায়াবেটিস",
        "BLOOD_PRESSURE" to "রক্তচাপ"
    )

    val te = mapOf(
        "DELIVERING_TO" to "ఇక్కడికి పంపిణీ చేయబడుతోంది",
        "ACTIVE_ORDER" to "సక్రియ ఆర్డర్ #%s",
        "ORDER_DELIVERED" to "పంపిణీ చేయబడింది ✔",
        "ORDER_SHIPPED" to "డెలివరీ కోసం బయలుదేరింది • త్వరలోనే గ్రామానికి చేరుకుంటుంది",
        "UPLOAD_PRESCRIPTION" to "ప్రిస్క్రిప్షన్\nఅప్‌లోడ్ చేయండి",
        "ORDER_IN_1_MIN" to "1 నిమిషంలో ఆర్డర్ చేయండి",
        "TAKE_PHOTO" to "ఫోటో తీయండి",
        "MEDICINE_CATEGORIES" to "మందుల వర్గాలు",
        "SEE_ALL" to "అన్నీ చూడండి",
        "SEARCH_PLACEHOLDER" to "మందుల పేరు వెతకండి...",
        "AVAILABLE_MEDICINES" to "అందుబాటులో ఉన్న మందులు (%s లభించాయి):",
        "NO_MEDICINE_FOUND" to "మందులేవీ లభించలేదు.\nమరొక మందు కోసం వెతకండి లేదా AI సహాయకుడిని అడగండి!",
        "YOUR_PROFILE" to "मी ప్రొఫైల్",
        "HEALTH_DASHBOARD" to "ఆరోగ్య డాష్‌బోర్డ్",
        "PATIENT_NAME_LABEL" to "రోగి పేరు",
        "AGE_GENDER_LABEL" to "వయస్సు & లింగం",
        "VILLAGE_ADDRESS_LABEL" to "గ్రామ చిరునామా",
        "MOBILE_NUMBER_LABEL" to "మొబైల్ సంఖ్య",
        "SELECT_LANGUAGE" to "భాషను ఎంచుకోండి",
        "SAVE_CLOSE" to "సేవ్ చేసి ముగించు",
        "ENTER_NAME" to "రోగి పేరును నమోదు చేయండి",
        "ENTER_AGE" to "ఉదా. 52 Years • Male",
        "ENTER_ADDRESS" to "చిరునామా నమోదు చేయండి",
        "ENTER_PHONE" to "మొబైల్ నంబర్ నమోదు చేయండి",
        "FEVER_PAIN" to "జ్వరం మరియు నొప్పి",
        "VITAMINS" to "విటమిన్లు",
        "DIGESTION" to "జీర్ణక్రియ",
        "FIRST_AID" to "ప్రథమ చికిత్స",
        "COLD_COUGH" to "జలుబు & దగ్గు",
        "DIABETES" to "డయాబెటిస్",
        "BLOOD_PRESSURE" to "రక్తపోటు"
    )

    val mr = mapOf(
        "DELIVERING_TO" to "येथे वितरित केले जात आहे",
        "ACTIVE_ORDER" to "सक्रिय ऑर्डर #%s",
        "ORDER_DELIVERED" to "वितरित केले ✔",
        "ORDER_SHIPPED" to "वितरणासाठी बाहेर पडले • लवकरच गावात पोहोचेल",
        "UPLOAD_PRESCRIPTION" to "प्रिस्क्रिप्शन\nअपलोड करा",
        "ORDER_IN_1_MIN" to "1 मिनिटात ऑर्डर करा",
        "TAKE_PHOTO" to "फोटो काढा",
        "MEDICINE_CATEGORIES" to "औषधांचे वर्ग",
        "SEE_ALL" to "सर्व पहा",
        "SEARCH_PLACEHOLDER" to "औषधाचे नाव शोधा...",
        "AVAILABLE_MEDICINES" to "उपलब्ध औषधे (%s आढळली):",
        "NO_MEDICINE_FOUND" to "कोणतेही औषध सापडले नाही.\nदुसरे औषध शोधा किंवा AI मदतनीसला विचारा!",
        "YOUR_PROFILE" to "तुमचे प्रोफाइल",
        "HEALTH_DASHBOARD" to "आरोग्य डॅशबोर्ड",
        "PATIENT_NAME_LABEL" to "रुग्णाचे नाव",
        "AGE_GENDER_LABEL" to "वय आणि लिंग",
        "VILLAGE_ADDRESS_LABEL" to "गावाचा पत्ता",
        "MOBILE_NUMBER_LABEL" to "मोबाईल नंबर",
        "SELECT_LANGUAGE" to "भाषा निवडा",
        "SAVE_CLOSE" to "जतन करा आणि बंद करा",
        "ENTER_NAME" to "रुग्णाचे नाव प्रविष्ट करा",
        "ENTER_AGE" to "उदा: 52 Years • Male",
        "ENTER_ADDRESS" to "पत्ता प्रविष्ट करा",
        "ENTER_PHONE" to "मोबाईल नंबर प्रविष्ट करा",
        "FEVER_PAIN" to "ताप आणि वेदना",
        "VITAMINS" to "व्हिटामिन्स",
        "DIGESTION" to "पचनक्रिया",
        "FIRST_AID" to "प्रथमोपचार",
        "COLD_COUGH" to "सर्दी आणि खोकला",
        "DIABETES" to "मधुमेह",
        "BLOOD_PRESSURE" to "रक्तदाब"
    )

    val ta = mapOf(
        "DELIVERING_TO" to "இங்கு விநியோகிக்கப்படுகிறது",
        "ACTIVE_ORDER" to "செயலில் உள்ள ஆர்டர் #%s",
        "ORDER_DELIVERED" to "விநியோகிக்கப்பட்டது ✔",
        "ORDER_SHIPPED" to "விநியோகத்திற்கு அனுப்பப்பட்டது • விரைவில் கிராமத்தை அடையும்",
        "UPLOAD_PRESCRIPTION" to "மருந்துச்சீட்டை\nபதிவேற்றவும்",
        "ORDER_IN_1_MIN" to "1 நிமிடத்தில் ஆர்டர் செய்க",
        "TAKE_PHOTO" to "புகைப்படம் எடுக்கவும்",
        "MEDICINE_CATEGORIES" to "மருந்து வகைகள்",
        "SEE_ALL" to "அனைத்தையும் பார்க்க",
        "SEARCH_PLACEHOLDER" to "மருந்தின் பெயரைத் தேடவும்...",
        "AVAILABLE_MEDICINES" to "கிடைக்கும் மருந்துகள் (%s கண்டறியப்பட்டது):",
        "NO_MEDICINE_FOUND" to "மருந்து எதுவும் கிடைக்கவில்லை.\nவேறு மருந்தைத் தேடுங்கள் அல்லது AI உதவியாளரைக் கேளுங்கள்!",
        "YOUR_PROFILE" to "உங்கள் சுயவிவரம்",
        "HEALTH_DASHBOARD" to "சுகாதார தளம்",
        "PATIENT_NAME_LABEL" to "நோயாளி பெயர்",
        "AGE_GENDER_LABEL" to "வயது & பாலினம்",
        "VILLAGE_ADDRESS_LABEL" to "கிராம முகவரி",
        "MOBILE_NUMBER_LABEL" to "கைபேசி எண்",
        "SELECT_LANGUAGE" to "மொழியைத் தேர்வுசெய்",
        "SAVE_CLOSE" to "சேமித்து மூடவும்",
        "ENTER_NAME" to "நோயாளி பெயரை உள்ளிடவும்",
        "ENTER_AGE" to "எ.கா. 52 Years • Male",
        "ENTER_ADDRESS" to "முகவரியை உள்ளிடவும்",
        "ENTER_PHONE" to "பேசி எண்ணை உள்ளிடவும்",
        "FEVER_PAIN" to "காய்ச்சல் & வலி",
        "VITAMINS" to "வைட்டமின்கள்",
        "DIGESTION" to "செரிமானம்",
        "FIRST_AID" to "முதலுதவி",
        "COLD_COUGH" to "சளி & இருமல்",
        "DIABETES" to "நீரிழிவு நோய்",
        "BLOOD_PRESSURE" to "இரத்த அழுத்தம்"
    )

    val gu = mapOf(
        "DELIVERING_TO" to "અહીં ડિલિવરી થઈ રહી છે",
        "ACTIVE_ORDER" to "સક્રિય ઓર્ડર #%s",
        "ORDER_DELIVERED" to "ડિલિવર થયું ✔",
        "ORDER_SHIPPED" to "ડિલિવરી માટે રવાના • ટૂંક સમયમાં ગામમાં પહોંચશે",
        "UPLOAD_PRESCRIPTION" to "પ્રિસ્ક્રિપ્શન\nઅપલોડ કરો",
        "ORDER_IN_1_MIN" to "1 મિનિટમાં ઓર્ડર કરો",
        "TAKE_PHOTO" to "ફોટો લો",
        "MEDICINE_CATEGORIES" to "દવાઓની શ્રેણીઓ",
        "SEE_ALL" to "બધું જુઓ",
        "SEARCH_PLACEHOLDER" to "દવાનું નામ શોધો...",
        "AVAILABLE_MEDICINES" to "ઉપલબ્ધ દવાઓ (%s મળી છે):",
        "NO_MEDICINE_FOUND" to "કોઈ દવા મળી નથી.\nબીજી દવા શોધો અથવા AI મદદનીશને પૂછો!",
        "YOUR_PROFILE" to "તમારી પ્રોફાઇલ",
        "HEALTH_DASHBOARD" to "હેલ્થ ડેશબોર્ડ",
        "PATIENT_NAME_LABEL" to "દર્દીનું નામ",
        "AGE_GENDER_LABEL" to "ઉંમર અને જાતિ",
        "VILLAGE_ADDRESS_LABEL" to "ગામનું સરનામું",
        "MOBILE_NUMBER_LABEL" to "મોબાઇલ નંબર",
        "SELECT_LANGUAGE" to "ભાષા પસંદ કરો",
        "SAVE_CLOSE" to "સાચવો અને બંધ કરો",
        "ENTER_NAME" to "દર્દીનું નામ લખો",
        "ENTER_AGE" to "દા.ત. 52 Years • Male",
        "ENTER_ADDRESS" to "ડિલિવરી સરનામું લખો",
        "ENTER_PHONE" to "મોબાઇલ નંબર લખો",
        "FEVER_PAIN" to "તાવ અને દુખાવો",
        "VITAMINS" to "વિટામિન્સ",
        "DIGESTION" to "પાચન ક્રિયા",
        "FIRST_AID" to "પ્રાથમિક સારવાર",
        "COLD_COUGH" to "શરદી અને ઉધરસ",
        "DIABETES" to "ડાયાબિટીસ",
        "BLOOD_PRESSURE" to "બ્લડ પ્રેશર"
    )

    val kn = mapOf(
        "DELIVERING_TO" to "ಇಲ್ಲಿಗೆ ತಲುಪಿಸಲಾಗುತ್ತಿದೆ",
        "ACTIVE_ORDER" to "ಸಕ್ರಿಯ ಆರ್ಡರ್ #%s",
        "ORDER_DELIVERED" to "ತಲುಪಿಸಲಾಗಿದೆ ✔",
        "ORDER_SHIPPED" to "ಡೆಲಿವರಿಗಾಗಿ ಹೊರಟಿದೆ • ಶೀಘ್ರದಲ್ಲೇ ಗ್ರಾಮಕ್ಕೆ ತಲುಪಲಿದೆ",
        "UPLOAD_PRESCRIPTION" to "ಪ್ರಿಸ್ಕ್ರಿಪ್ಷನ್\nಅಪ್ಲೋಡ್ ಮಾಡಿ",
        "ORDER_IN_1_MIN" to "1 ನಿಮಿಷದಲ್ಲಿ ಆರ್ಡರ್ ಮಾಡಿ",
        "TAKE_PHOTO" to "ಫೋಟೋ ತೆಗೆಯಿರಿ",
        "MEDICINE_CATEGORIES" to "ಔಷಧಿ ವಿಭಾಗಗಳು",
        "SEE_ALL" to "ಎಲ್ಲವನ್ನೂ ನೋಡಿ",
        "SEARCH_PLACEHOLDER" to "ಔಷಧಿಯ ಹೆಸರನ್ನು ಹುಡುಕಿ...",
        "AVAILABLE_MEDICINES" to "ಲಭ್ಯವಿರುವ ಔಷಧಿಗಳು (%s ಕಂಡುಬಂದಿವೆ):",
        "NO_MEDICINE_FOUND" to "ಯಾವ ಔಷಧಿಯೂ ಕಂಡುಬಂದಿಲ್ಲ.\nಮತ್ತೊಂದು ಔಷಧಿಯನ್ನು ಹುಡುಕಿ ಅಥವಾ AI ಸಹಾಯಕನನ್ನು ಕೇಳಿ!",
        "YOUR_PROFILE" to "ನಿಮ್ಮ ಪ್ರೊಫೈಲ್",
        "HEALTH_DASHBOARD" to "ಆರೋಗ್ಯ ಡ್ಯಾಶ್ಬೋರ್ಡ್",
        "PATIENT_NAME_LABEL" to "ರೋಗಿಯ ಹೆಸರು",
        "AGE_GENDER_LABEL" to "ವಯಸ್ಸು ಮತ್ತು ಲಿಂಗ",
        "VILLAGE_ADDRESS_LABEL" to "ಗ್ರಾಮದ ವಿಳಾಸ",
        "MOBILE_NUMBER_LABEL" to "ಮೊಬೈಲ್ ಸಂಖ್ಯೆ",
        "SELECT_LANGUAGE" to "ಭಾಷೆ ಆರಿಸಿ",
        "SAVE_CLOSE" to "ಉಳಿಸಿ ಮತ್ತು ಮುಚ್ಚಿ",
        "ENTER_NAME" to "ರೋಗಿಯ ಹೆಸರನ್ನು ನಮೂದಿಸಿ",
        "ENTER_AGE" to "ಉದಾ: 52 Years • Male",
        "ENTER_ADDRESS" to "ವಿಳಾಸ ನಮೂದಿಸಿ",
        "ENTER_PHONE" to "ಮೊಬೈಲ್ ಸಂಖ್ಯೆ ನಮೂದಿಸಿ",
        "FEVER_PAIN" to "ಜ್ವರ ಮತ್ತು ನೋವು",
        "VITAMINS" to "ವಿಟಮಿನ್‌ಗಳು",
        "DIGESTION" to "ಜೀರ್ಣಕ್ರಿಯೆ",
        "FIRST_AID" to "ಪ್ರಥಮ ಚಿಕಿತ್ಸೆ",
        "COLD_COUGH" to "ಶೀತ ಮತ್ತು ಕೆಮ್ಮು",
        "DIABETES" to "ಮಧುಮೇಹ",
        "BLOOD_PRESSURE" to "ರಕ್ತದೊತ್ತಡ"
    )

    val ml = mapOf(
        "DELIVERING_TO" to "ഇവിടെ വിതരണം ചെയ്യുന്നു",
        "ACTIVE_ORDER" to "സജീവ ഓർഡർ #%s",
        "ORDER_DELIVERED" to "ഡെലിവറി ചെയ്തു ✔",
        "ORDER_SHIPPED" to "ഡെലിവറിക്കായി ഇറങ്ങി • ഉടൻ തന്നെ ഗ്രാമത്തിൽ എത്തും",
        "UPLOAD_PRESCRIPTION" to "പ്രിസ്ക്രിപ്ഷൻ\nഅപ്‌ലോഡ് ചെയ്യുക",
        "ORDER_IN_1_MIN" to "1 മിനിറ്റിനുള്ളിൽ ഓർഡർ ചെയ്യുക",
        "TAKE_PHOTO" to "ഫോട്ടോ എടുക്കുക",
        "MEDICINE_CATEGORIES" to "മരുന്ന് വിഭാഗങ്ങൾ",
        "SEE_ALL" to "എല്ലാം കാണുക",
        "SEARCH_PLACEHOLDER" to "മരുന്നിന്റെ പേര് തിരയുക...",
        "AVAILABLE_MEDICINES" to "ലഭ്യമായ മരുന്നുകൾ (%s എണ്ണം കണ്ടെത്തി):",
        "NO_MEDICINE_FOUND" to "മരുന്നുകളൊന്നും കണ്ടെത്തിയില്ല.\nമറ്റൊരു മരുന്ന് തിരയുക അല്ലെങ്കിൽ AI സഹായിയോട് ചോദിക്കുക!",
        "YOUR_PROFILE" to "നിങ്ങളുടെ പ്രൊഫൈൽ",
        "HEALTH_DASHBOARD" to "ആരോഗ്യ ഡാഷ്ബോർഡ്",
        "PATIENT_NAME_LABEL" to "രോഗിയുടെ പേര്",
        "AGE_GENDER_LABEL" to "പ്രായവും ലിംഗവും",
        "VILLAGE_ADDRESS_LABEL" to "വിലാസം",
        "MOBILE_NUMBER_LABEL" to "മൊബൈൽ നമ്പർ",
        "SELECT_LANGUAGE" to "ഭാഷ തിരഞ്ഞെടുക്കുക",
        "SAVE_CLOSE" to "സംരക്ഷിച്ചു അടയ്ക്കുക",
        "ENTER_NAME" to "രോഗിയുടെ പേര് നൽകുക",
        "ENTER_AGE" to "ഉദാ. 52 Years • Male",
        "ENTER_ADDRESS" to "വിലാസം നൽകുക",
        "ENTER_PHONE" to "മൊബൈൽ നമ്പർ നൽകുക",
        "FEVER_PAIN" to "പനിയും വേദനയും",
        "VITAMINS" to "വിറ്റാമിനുകൾ",
        "DIGESTION" to "ദഹനം",
        "FIRST_AID" to "പ്രഥമശുശ്രൂഷ",
        "COLD_COUGH" to "ജലദോഷവും ചുമയും",
        "DIABETES" to "പ്രമേഹം",
        "BLOOD_PRESSURE" to "രക്തസമ്മർദ്ദം"
    )

    val pa = mapOf(
        "DELIVERING_TO" to "ਇੱਥੇ ਡਿਲੀਵਰ ਕੀਤਾ ਜਾ ਰਿਹਾ ਹੈ",
        "ACTIVE_ORDER" to "ਸਰਗਰਮ ਆਰਡਰ #%s",
        "ORDER_DELIVERED" to "ਡਿਲੀਵਰ ਹੋ ਗਿਆ ✔",
        "ORDER_SHIPPED" to "ਡਿਲੀਵਰੀ ਲਈ ਰਵਾਨਾ • ਜਲਦੀ ਹੀ ਪਿੰਡ ਪਹੁੰਚੇਗਾ",
        "UPLOAD_PRESCRIPTION" to "ਪਰਚਾ\nਅਪਲੋਡ ਕਰੋ",
        "ORDER_IN_1_MIN" to "1 ਮਿੰਟ ਵਿੱਚ ਆਰਡਰ ਕਰੋ",
        "TAKE_PHOTO" to "ਫੋਟੋ ਖਿੱਚੋ",
        "MEDICINE_CATEGORIES" to "ਦਵਾਈਆਂ ਦੀਆਂ ਸ਼੍ਰੇਣੀਆਂ",
        "SEE_ALL" to "ਸਭ ਦੇਖੋ",
        "SEARCH_PLACEHOLDER" to "ਦਵਾਈ ਦਾ ਨਾਮ ਖੋਜੋ...",
        "AVAILABLE_MEDICINES" to "ਉਪਲਬਧ ਦਵਾਈਆਂ (%s ਮਿਲੀਆਂ):",
        "NO_MEDICINE_FOUND" to "ਕੋਈ ਦਵਾਈ ਨਹੀਂ ਮਿਲੀ।\nਕਿਸੇ ਹੋਰ ਦਵਾਈ ਦੀ ਖੋਜ ਕਰੋ ਜਾਂ AI ਸਹਾਇਕ ਨਾਲ ਗੱਲ ਕਰੋ!",
        "YOUR_PROFILE" to "ਤੁਹਾਡਾ ਪ੍ਰੋਫਾਈਲ",
        "HEALTH_DASHBOARD" to "ਸਿਹਤ ਡੈਸ਼ਬੋਰਡ",
        "PATIENT_NAME_LABEL" to "ਮਰੀਜ਼ ਦਾ ਨਾਮ",
        "AGE_GENDER_LABEL" to "ਉਮਰ ਅਤੇ ਲਿੰਗ",
        "VILLAGE_ADDRESS_LABEL" to "ਪਿੰਡ ਦਾ ਪਤਾ",
        "MOBILE_NUMBER_LABEL" to "ਮੋਬਾਈਲ ਨੰਬਰ",
        "SELECT_LANGUAGE" to "ਭਾਸ਼ਾ ਚੁਣੋ",
        "SAVE_CLOSE" to "ਸੁਰੱਖਿਅਤ ਕਰੋ ਅਤੇ ਬੰਦ ਕਰੋ",
        "ENTER_NAME" to "ਮਰੀਜ਼ ਦਾ ਨਾਮ ਦਰਜ ਕਰੋ",
        "ENTER_AGE" to "ਜਿਵੇਂ: 52 Years • Male",
        "ENTER_ADDRESS" to "ਪਤਾ ਦਰਜ ਕਰੋ",
        "ENTER_PHONE" to "ਮੋਬਾਈਲ ਨੰਬਰ ਦਰਜ ਕਰੋ",
        "FEVER_PAIN" to "ਬੁਖਾਰ ਅਤੇ ਦਰਦ",
        "VITAMINS" to "ਵਿਟਾਮਿਨ",
        "DIGESTION" to "ਪਾਚਨ ਪ੍ਰਣਾਲੀ",
        "FIRST_AID" to "ਮੁੱਢਲੀ ਸਹਾਇਤਾ",
        "COLD_COUGH" to "ਜ਼ੁਕਾਮ ਤੇ ਖੰਘ",
        "DIABETES" to "ਸ਼ੂਗਰ",
        "BLOOD_PRESSURE" to "ਬਲੱਡ ਪ੍ਰੈਸ਼ਰ"
    )

    val or = mapOf(
        "DELIVERING_TO" to "ଏଠାରେ ବିତରଣ କରାଯାଉଛି",
        "ACTIVE_ORDER" to "ସକ୍ରିୟ ଅର୍ଡର #%s",
        "ORDER_DELIVERED" to "ବିତରଣ ହୋଇଛି ✔",
        "ORDER_SHIPPED" to "ବିତରଣ ପାଇଁ ବାହାରିଛି • ଶୀଘ୍ର ଗାଁରେ ପହଞ୍ଚିବ",
        "UPLOAD_PRESCRIPTION" to "ପ୍ରେସକ୍ରିପସନ୍\nଅପଲୋଡ୍ କରନ୍ତୁ",
        "ORDER_IN_1_MIN" to "୧ ମିନିଟ୍‌ରେ ଅର୍ଡର କରନ୍ତୁ",
        "TAKE_PHOTO" to "ଫଟੋ ଉଠାନ୍ତು",
        "MEDICINE_CATEGORIES" to "ଔଷଧ ଶ୍ରେଣୀ ସମୂହ",
        "SEE_ALL" to "ସମସ୍ତ ଦେଖନ୍ତୁ",
        "SEARCH_PLACEHOLDER" to "ଔଷଧ ନାମ ଖୋଜନ୍ତୁ...",
        "AVAILABLE_MEDICINES" to "ଉପଲବ୍ଧ ଔଷଧ ଗୁଡ଼ିକ (%s ମିଳିଛି):",
        "NO_MEDICINE_FOUND" to "କୌଣସି ଔଷଧ ମିଳିଲା ନାହିଁ।\nଅନ୍ୟ ଔଷଧ ଖୋଜନ୍ତୁ କିମ୍ବା AI ସହାୟକଙ୍କୁ ପଚାରନ୍ତୁ!",
        "YOUR_PROFILE" to "ଆପଣଙ୍କ ପ୍ରୋଫାଇଲ୍",
        "HEALTH_DASHBOARD" to "ସ୍ୱାସ୍ଥ್ಯ ଡ୍ୟାସବୋର୍ଡ",
        "PATIENT_NAME_LABEL" to "ରୋଗୀଙ୍କ ନାମ",
        "AGE_GENDER_LABEL" to "ବୟସ ଏବଂ ଲିଙ୍ଗ",
        "VILLAGE_ADDRESS_LABEL" to "ଗ୍ରାମ ଠିକଣା",
        "MOBILE_NUMBER_LABEL" to "ମୋବାଇଲ୍ ନମ୍ବਰ",
        "SELECT_LANGUAGE" to "ଭାଷା ଚୟନ କରନ୍ତୁ",
        "SAVE_CLOSE" to "ସଂରକ୍ଷଣ କରନ୍ତು ଏବଂ ବନ୍ଦ କରନ୍ତು",
        "ENTER_NAME" to "ରୋଗୀଙ୍କ ନାମ ପ୍ରବେଶ କରନ୍ତୁ",
        "ENTER_AGE" to "ଯଥା: 52 Years • Male",
        "ENTER_ADDRESS" to "ଠିକଣา ପ୍ରବେଶ କରନ୍ତୁ",
        "ENTER_PHONE" to "ମୋବାଇଲ୍ ନମ୍ବਰ ପ୍ରବେଶ କରନ୍ତୁ",
        "FEVER_PAIN" to "ଜ୍ୱର ଏବଂ ଯନ୍ତ୍ରଣା",
        "VITAMINS" to "ଭିଟାมିନ୍",
        "DIGESTION" to "ହଜମ ପ୍ରକ୍ରିୟା",
        "FIRST_AID" to "ପ୍ରାଥମିକ ଚିକିତ୍ସା",
        "COLD_COUGH" to "ଥଣ୍ଡା ଓ କାଶ",
        "DIABETES" to "ଡାଇବେଟିସ୍",
        "BLOOD_PRESSURE" to "ରକ୍ତଚାପ"
    )

    val langMap = mapOf(
        "en" to en,
        "hi" to hi,
        "bn" to bn,
        "te" to te,
        "mr" to mr,
        "ta" to ta,
        "gu" to gu,
        "kn" to kn,
        "ml" to ml,
        "pa" to pa,
        "or" to or
    )

    val currentLangMap = langMap[lang] ?: en
    return currentLangMap[key] ?: en[key] ?: key
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainDashboard(viewModel: PharmacyViewModel) {
    val coroutineScope = rememberCoroutineScope()
    var currentTab by remember { mutableStateOf("Home") } // "Home", "Prescription", "Orders", "Assistant"
    var showShopScreen by remember { mutableStateOf(false) }
    var showCartDialog by remember { mutableStateOf(false) }
    var showProfileDialog by remember { mutableStateOf(false) }

    val cartItems by viewModel.cartItems.collectAsState()
    val cartCount by viewModel.cartItemCount.collectAsState()
    val cartSubtotal by viewModel.cartSubtotal.collectAsState()

    val showSuccess by viewModel.showOrderSuccessAnimation.collectAsState()
    val selectedLanguage by viewModel.selectedLanguage.collectAsState()
    val patientAddress by viewModel.patientAddress.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (currentTab == "Home" && showShopScreen) {
                                showShopScreen = false
                            } else {
                                showProfileDialog = true
                            }
                        }
                    ) {
                        Icon(
                            imageVector = if (currentTab == "Home" && showShopScreen) Icons.Default.ArrowBack else Icons.Default.Menu,
                            contentDescription = "Menu",
                            tint = Color(0xFF1F2937)
                        )
                    }
                },
                title = {
                    Text(
                        text = "MediQuick",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF048754)
                        )
                    )
                },
                actions = {
                    if (currentTab == "Home") {
                        if (showShopScreen) {
                            IconButton(onClick = { /* Info */ }) {
                                Icon(
                                    imageVector = Icons.Default.MedicalServices,
                                    contentDescription = "Services",
                                    tint = Color(0xFF048754),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier
                                    .padding(end = 12.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color(0xFFFDE8E8))
                                    .clickable {
                                        currentTab = "Assistant"
                                        viewModel.sendUserChatMessage("Emergency Medical consultation needed!")
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Emergency,
                                    contentDescription = "Emergency",
                                    tint = Color(0xFFE02424),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Emergency",
                                    color = Color(0xFFC81E1E),
                                    fontWeight = FontWeight.Black,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            var topMenuBarExpanded by remember { mutableStateOf(false) }
                            val currentLangObj = languagesList.find { it.code == selectedLanguage } ?: languagesList[0]

                            Box {
                                FilledTonalIconButton(
                                    onClick = { topMenuBarExpanded = true },
                                    modifier = Modifier
                                        .size(40.dp)
                                        .testTag("top_bar_language_button")
                                ) {
                                    Icon(
                                        Icons.Default.Language,
                                        contentDescription = "Change Language",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                DropdownMenu(
                                    expanded = topMenuBarExpanded,
                                    onDismissRequest = { topMenuBarExpanded = false },
                                    modifier = Modifier
                                        .width(200.dp)
                                        .background(MaterialTheme.colorScheme.surface)
                                        .testTag("top_bar_language_dropdown")
                                ) {
                                    languagesList.forEach { lang ->
                                        DropdownMenuItem(
                                            text = {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = "${lang.nativeName} (${lang.name})",
                                                        fontWeight = if (selectedLanguage == lang.code) FontWeight.Bold else FontWeight.Normal,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = if (selectedLanguage == lang.code) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                            },
                                            onClick = {
                                                viewModel.selectedLanguage.value = lang.code
                                                topMenuBarExpanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier.testTag("cart_trigger_button")
                            ) {
                                FilledTonalIconButton(
                                    onClick = { showCartDialog = true },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        Icons.Outlined.ShoppingCart,
                                        contentDescription = "Cart",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                if (cartCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .align(Alignment.TopEnd)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.error),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = cartCount.toString(),
                                            color = Color.White,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFD1E4FF))
                                    .clickable { showProfileDialog = true },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Person,
                                    contentDescription = "Profile",
                                    tint = Color(0xFF001D36),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFF9FAFB),
                    titleContentColor = Color(0xFF1F2937)
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                windowInsets = WindowInsets.navigationBars
            ) {
                NavigationBarItem(
                    selected = currentTab == "Home",
                    onClick = {
                        currentTab = "Home"
                        showShopScreen = false
                    },
                    icon = {
                        Icon(
                            imageVector = if (currentTab == "Home") Icons.Filled.Home else Icons.Outlined.Home,
                            contentDescription = "Home",
                            modifier = Modifier.size(26.dp)
                        )
                    },
                    label = { Text("Home", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF048754),
                        selectedTextColor = Color(0xFF048754),
                        indicatorColor = Color(0xFFD1FAE5)
                    ),
                    modifier = Modifier.testTag("tab_button_home")
                )

                NavigationBarItem(
                    selected = currentTab == "Orders",
                    onClick = { currentTab = "Orders" },
                    icon = {
                        Icon(
                            imageVector = if (currentTab == "Orders") Icons.Filled.Inventory2 else Icons.Outlined.Inventory2,
                            contentDescription = "My Orders",
                            modifier = Modifier.size(26.dp)
                        )
                    },
                    label = { Text("My Orders", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF048754),
                        selectedTextColor = Color(0xFF048754),
                        indicatorColor = Color(0xFFD1FAE5)
                    ),
                    modifier = Modifier.testTag("tab_button_orders")
                )

                NavigationBarItem(
                    selected = currentTab == "Prescription",
                    onClick = { currentTab = "Prescription" },
                    icon = {
                        Icon(
                            imageVector = if (currentTab == "Prescription") Icons.Filled.AddAPhoto else Icons.Outlined.AddAPhoto,
                            contentDescription = "Upload",
                            modifier = Modifier.size(26.dp)
                        )
                    },
                    label = { Text("Upload", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF048754),
                        selectedTextColor = Color(0xFF048754),
                        indicatorColor = Color(0xFFD1FAE5)
                    ),
                    modifier = Modifier.testTag("tab_button_prescription")
                )

                NavigationBarItem(
                    selected = currentTab == "Assistant",
                    onClick = { currentTab = "Assistant" },
                    icon = {
                        Icon(
                            imageVector = if (currentTab == "Assistant") Icons.Filled.HelpOutline else Icons.Outlined.HelpOutline,
                            contentDescription = "Support",
                            modifier = Modifier.size(26.dp)
                        )
                    },
                    label = { Text("Support", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF048754),
                        selectedTextColor = Color(0xFF048754),
                        indicatorColor = Color(0xFFD1FAE5)
                    ),
                    modifier = Modifier.testTag("tab_button_assistant")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF9FAFB))
        ) {
            AnimatedContent(
                targetState = currentTab,
                transitionSpec = {
                    slideInHorizontally(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) { width ->
                        if (targetState == "Home") -width else width
                    } + fadeIn() togetherWith slideOutHorizontally(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) { width ->
                        if (targetState == "Home") width else -width
                    } + fadeOut()
                },
                label = "ScreenTransition"
            ) { targetScreen ->
                when (targetScreen) {
                    "Home" -> {
                        if (showShopScreen) {
                            ShopScreen(
                                viewModel = viewModel,
                                onNavigateToTab = { tab ->
                                    currentTab = tab
                                    showShopScreen = false
                                },
                                onBack = { showShopScreen = false }
                            )
                        } else {
                            HomeScreen(
                                viewModel = viewModel,
                                onNavigateToTab = { tab ->
                                    currentTab = tab
                                    showShopScreen = false
                                },
                                onOpenShop = { showShopScreen = true }
                            )
                        }
                    }
                    "Prescription" -> PrescriptionScreen(viewModel)
                    "Orders" -> OrdersScreen(viewModel)
                    "Assistant" -> AssistantScreen(viewModel)
                }
            }

            if (showCartDialog) {
                CartDialog(
                    cartItems = cartItems,
                    subtotal = cartSubtotal,
                    onClose = { showCartDialog = false },
                    onUpdateQty = { id, qty -> viewModel.updateCartQuantity(id, qty) },
                    onCheckout = { address ->
                        viewModel.checkoutCart(address)
                        showCartDialog = false
                    },
                    isPlacingOrderState = viewModel.isPlacingOrder
                )
            }

            if (showSuccess) {
                CheckoutSuccessScreen(
                    onDismiss = { viewModel.dismissOrderSuccess() }
                )
            }

            if (showProfileDialog) {
                UserProfileDialog(
                    viewModel = viewModel,
                    onClose = { showProfileDialog = false }
                )
            }
        }
    }
}

// ==========================================
// DAWA SHOP SCREEN (LEGACY)
// ==========================================
@Composable
fun LegacyShopScreen(viewModel: PharmacyViewModel, onNavigateToTab: (String) -> Unit) {
    val selectedLanguage by viewModel.selectedLanguage.collectAsState()

    val categoryPairs = listOf(
        getLocalizedString("SEE_ALL", selectedLanguage) to "All",
        getLocalizedString("FEVER_PAIN", selectedLanguage) to "Fever / Pain",
        getLocalizedString("COLD_COUGH", selectedLanguage) to "Cold & Cough",
        getLocalizedString("DIGESTION", selectedLanguage) to "Stomach / Acidity",
        getLocalizedString("DIABETES", selectedLanguage) to "Diabetes",
        getLocalizedString("BLOOD_PRESSURE", selectedLanguage) to "Blood Pressure",
        getLocalizedString("VITAMINS", selectedLanguage) to "Vitamins & Calcium"
    )

    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val medicines by viewModel.filteredMedicines.collectAsState()
    val orders by viewModel.orders.collectAsState()

    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Active Order Notification widget exactly matching design layout HTML
        val latestOrder = orders.firstOrNull()
        if (latestOrder != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clickable { onNavigateToTab("Orders") }
                    .testTag("active_order_banner"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE0E2EC)),
                border = BorderStroke(1.dp, Color(0xFFDDE2EA))
            ) {
                Row(
                    modifier = Modifier
                        .drawBehind {
                            val strokeWidth = 5.dp.toPx()
                            drawLine(
                                color = Color(0xFF0061A4),
                                start = Offset(strokeWidth / 2, 0f),
                                end = Offset(strokeWidth / 2, size.height),
                                strokeWidth = strokeWidth
                            )
                        }
                        .padding(start = 20.dp, end = 16.dp, top = 16.dp, bottom = 16.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        Icons.Default.LocalShipping,
                        contentDescription = "Active Order",
                        tint = Color(0xFF0061A4),
                        modifier = Modifier.size(24.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            getLocalizedString("ACTIVE_ORDER", selectedLanguage).format("GMP10${latestOrder.orderId}"),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF43474E),
                                letterSpacing = 1.25.sp
                            )
                        )
                        Text(
                            text = if (latestOrder.status == "Delivered") getLocalizedString("ORDER_DELIVERED", selectedLanguage) else getLocalizedString("ORDER_SHIPPED", selectedLanguage),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF191C1E)
                            )
                        )
                    }
                    Icon(
                        Icons.Default.ChevronRight,
                        contentDescription = "Detail",
                        tint = Color(0xFF0061A4),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        } else {
            // Static simulated active order widget from sandbox HTML
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clickable { onNavigateToTab("Orders") }
                    .testTag("simulated_active_order_banner"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE0E2EC)),
                border = BorderStroke(1.dp, Color(0xFFDDE2EA))
            ) {
                Row(
                    modifier = Modifier
                        .drawBehind {
                            val strokeWidth = 5.dp.toPx()
                            drawLine(
                                color = Color(0xFF0061A4),
                                start = Offset(strokeWidth / 2, 0f),
                                end = Offset(strokeWidth / 2, size.height),
                                strokeWidth = strokeWidth
                            )
                        }
                        .padding(start = 20.dp, end = 16.dp, top = 16.dp, bottom = 16.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        Icons.Default.LocalShipping,
                        contentDescription = "Active Order",
                        tint = Color(0xFF0061A4),
                        modifier = Modifier.size(24.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            getLocalizedString("ACTIVE_ORDER", selectedLanguage).format("8821"),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF43474E),
                                letterSpacing = 1.25.sp
                            )
                        )
                        Text(
                            getLocalizedString("ORDER_SHIPPED", selectedLanguage),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF191C1E)
                            )
                        )
                    }
                    Icon(
                        Icons.Default.ChevronRight,
                        contentDescription = "Detail",
                        tint = Color(0xFF0061A4),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Vibrant "UPLOAD PRESCRIPTION" card matching Design HTML
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onNavigateToTab("Prescription") }
                .testTag("upload_prescription_card"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF0061A4)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Row(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        getLocalizedString("UPLOAD_PRESCRIPTION", selectedLanguage),
                        style = MaterialTheme.typography.headlineLarge.copy(
                            color = Color.White,
                            lineHeight = 28.sp
                        )
                    )
                    Text(
                        getLocalizedString("ORDER_IN_1_MIN", selectedLanguage),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color(0xFFD1E4FF),
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { onNavigateToTab("Prescription") },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFD1E4FF),
                            contentColor = Color(0xFF001D36)
                        ),
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
                    ) {
                        Text(
                            getLocalizedString("TAKE_PHOTO", selectedLanguage),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.PhotoCamera,
                        contentDescription = "Camera",
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Categories Grid Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                getLocalizedString("MEDICINE_CATEGORIES", selectedLanguage),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-0.5).sp
                )
            )
            Text(
                getLocalizedString("SEE_ALL", selectedLanguage),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0061A4)
                ),
                modifier = Modifier
                    .clickable { viewModel.selectedCategory.value = "All" }
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 2x2 grid representing the beautiful categories from design
        val customCategories = listOf(
            Triple(getLocalizedString("FEVER_PAIN", selectedLanguage), "Fever / Pain", Pair(Color(0xFFFFDAD6), Color(0xFF410002))),
            Triple(getLocalizedString("VITAMINS", selectedLanguage), "Vitamins & Calcium", Pair(Color(0xFFD1E4FF), Color(0xFF001D36))),
            Triple(getLocalizedString("DIGESTION", selectedLanguage), "Stomach / Acidity", Pair(Color(0xFFDAE5D0), Color(0xFF131F0D))),
            Triple(getLocalizedString("FIRST_AID", selectedLanguage), "Cold & Cough", Pair(Color(0xFFF2B8B5), Color(0xFF601410)))
        )

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                val catFever = customCategories[0]
                val catVitamins = customCategories[1]

                // Fever & Pain card
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.White)
                        .border(
                            width = if (selectedCategory == catFever.second) 2.dp else 1.dp,
                            color = if (selectedCategory == catFever.second) Color(0xFF0061A4) else Color(0xFFDDE2EA),
                            shape = RoundedCornerShape(24.dp)
                        )
                        .clickable { viewModel.selectedCategory.value = catFever.second }
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(catFever.third.first),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.WbSunny,
                                contentDescription = catFever.first,
                                tint = catFever.third.second,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Text(
                            catFever.first,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }

                // Vitamins card
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.White)
                        .border(
                            width = if (selectedCategory == catVitamins.second) 2.dp else 1.dp,
                            color = if (selectedCategory == catVitamins.second) Color(0xFF0061A4) else Color(0xFFDDE2EA),
                            shape = RoundedCornerShape(24.dp)
                        )
                        .clickable { viewModel.selectedCategory.value = catVitamins.second }
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(catVitamins.third.first),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Favorite,
                                contentDescription = catVitamins.first,
                                tint = catVitamins.third.second,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Text(
                            catVitamins.first,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                val catDigestion = customCategories[2]
                val catFirstAid = customCategories[3]

                // Digestion card
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.White)
                        .border(
                            width = if (selectedCategory == catDigestion.second) 2.dp else 1.dp,
                            color = if (selectedCategory == catDigestion.second) Color(0xFF0061A4) else Color(0xFFDDE2EA),
                            shape = RoundedCornerShape(24.dp)
                        )
                        .clickable { viewModel.selectedCategory.value = catDigestion.second }
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(catDigestion.third.first),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Restaurant,
                                contentDescription = catDigestion.first,
                                tint = catDigestion.third.second,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Text(
                            catDigestion.first,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }

                // First Aid card
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.White)
                        .border(
                            width = if (selectedCategory == catFirstAid.second) 2.dp else 1.dp,
                            color = if (selectedCategory == catFirstAid.second) Color(0xFF0061A4) else Color(0xFFDDE2EA),
                            shape = RoundedCornerShape(24.dp)
                        )
                        .clickable { viewModel.selectedCategory.value = catFirstAid.second }
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(catFirstAid.third.first),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Healing,
                                contentDescription = catFirstAid.first,
                                tint = catFirstAid.third.second,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Text(
                            catFirstAid.first,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Large search bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.searchQuery.value = it },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("medicine_search_bar"),
            placeholder = { Text(getLocalizedString("SEARCH_PLACEHOLDER", selectedLanguage)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search Icon") },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.searchQuery.value = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear Search")
                    }
                }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { keyboardController?.hide() }),
            shape = RoundedCornerShape(16.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Secondary horizontal chip selector so users can still choose other categories perfectly
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categoryPairs.forEach { (displayName, categoryValue) ->
                val isSelected = selectedCategory == categoryValue
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.selectedCategory.value = categoryValue },
                    label = {
                        Text(
                            text = displayName,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF0061A4),
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier
                        .height(38.dp)
                        .testTag("category_chip_$categoryValue")
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Medicine List - Large cards, high-contrast, designed with staggered spring transitions
        Text(
            getLocalizedString("AVAILABLE_MEDICINES", selectedLanguage).format(medicines.size.toString()),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (medicines.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 40.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.SentimentDissatisfied,
                        contentDescription = "Not found",
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        getLocalizedString("NO_MEDICINE_FOUND", selectedLanguage),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        } else {
            medicines.forEachIndexed { index, medicine ->
                var cardScale by remember { mutableStateOf(1f) }
                val animatedScale by animateFloatAsState(
                    targetValue = cardScale,
                    animationSpec = spring(stiffness = Spring.StiffnessMedium)
                )

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .clickable {
                            cardScale = 0.96f
                            viewModel.addToCart(medicine, 1)
                            cardScale = 1f
                        }
                        .testTag("medicine_card_${medicine.id}"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.dp, Color(0xFFDDE2EA)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Illustrated medicine sphere
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            MaterialTheme.colorScheme.primaryContainer,
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            val color = if (medicine.requiresPrescription) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            Icon(
                                if (medicine.requiresPrescription) Icons.Default.AssignmentLate else Icons.Default.MedicalServices,
                                contentDescription = "Medicine Item",
                                tint = color,
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = medicine.name,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (medicine.requiresPrescription) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(MaterialTheme.colorScheme.errorContainer)
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            "Rx Need",
                                            fontSize = 9.sp,
                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            Text(
                                text = "Dosage: ${medicine.dosage} | Category: ${medicine.category}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.outline
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = medicine.description,
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(start = 12.dp)
                        ) {
                            Text(
                                text = "₹${"%.2f".format(medicine.price)}",
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Button(
                                onClick = {
                                    viewModel.addToCart(medicine, 1)
                                },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                modifier = Modifier
                                    .height(34.dp)
                                    .testTag("add_to_cart_btn_${medicine.id}"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Add", modifier = Modifier.size(14.dp))
                                    Text("Add", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(100.dp))
    }
}

// ==========================================
// PARCHA UPLOAD SCREEN (PRESCRIPTIONS)
// ==========================================
@Composable
fun PrescriptionScreen(viewModel: PharmacyViewModel) {
    val prescriptions by viewModel.prescriptions.collectAsState()
    val isUploading by viewModel.isUploadingPrescription.collectAsState()
    val uploadProgress by viewModel.prescriptionUploadProgress.collectAsState()

    // Preset clinics to let villagers simulation pick easily:
    val presPresets = listOf(
        Pair("Rural Medical Center Health Slip", "Patient: Geeta Patel, age 32F. \n- Paracetamol 650mg three times a day for fever.\n- Cough Syrup (Tus-D) 10ml twice daily.\nTake with warm water after eating."),
        Pair("Primary Health Centre (PHC) Prescription", "Patient: Ram Lal, age 61M. \n- Metformin 500mg (Diabetes) once daily after dinner.\n- Vikas Multivitamin 1 tablet daily (Vitamins) for strength."),
        Pair("District Specialist Signature Prescription", "Patient: Shankar Sahu, age 45M. \n- Amoxicillin 500mg three times daily (Requires Verification).\n- Ibuprofen 400mg twice daily for joint pain.")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.CloudUpload,
                    contentDescription = "Upload Header",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column {
                Text(
                    "Upload Prescription (पर्चा भेजें)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    "Our verified pharmacists will read your slip and pack meds safely.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Main Simulation Upload Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (isUploading) {
                    // Pulsating Green Prescription Scanner Animation!
                    val pulseScale by rememberInfiniteTransition().animateFloat(
                        initialValue = 0.5f,
                        targetValue = 1.5f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(1200, easing = EaseInOutQuad),
                            repeatMode = RepeatMode.Reverse
                        )
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .background(
                                MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(8.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.dp)
                                .align(Alignment.Center)
                                .offset(y = (-40 + (pulseScale * 50)).dp),
                            color = Color.Green,
                            tonalElevation = 8.dp
                        ) {}

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "Digitizing Prescription & Verifying...",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { uploadProgress },
                                modifier = Modifier
                                    .width(180.dp)
                                    .height(6.dp)
                                    .clip(CircleShape),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        }
                    }
                } else {
                    Icon(
                        Icons.Default.AddPhotoAlternate,
                        contentDescription = "Upload",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(70.dp)
                            .clickable {
                                // Default pick preset 1
                                viewModel.uploadPrescriptionSimulation(
                                    presPresets[0].first,
                                    presPresets[0].second
                                )
                            }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Tap below to select Doctor's Prescriptions",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        "Designed specifically for village slips and handwritings.",
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.outline
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Preset Buttons to simulation upload perfectly
                    Text(
                        "CHOOSE PRESET CLINIC SLIPS:",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    presPresets.forEachIndexed { idx, pair ->
                        OutlinedButton(
                            onClick = {
                                viewModel.uploadPrescriptionSimulation(pair.first, pair.second)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .testTag("prescription_preset_$idx")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.Article, contentDescription = "Article")
                                    Text(
                                        pair.first,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        modifier = Modifier.weight(1f, fill = false),
                                        overflow = TextOverflow.Ellipsis,
                                        maxLines = 1
                                    )
                                }
                                Icon(Icons.Default.ArrowForward, contentDescription = "Select")
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // History of Prescriptions
        Text(
            "Uploaded Prescriptions History:",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (prescriptions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 40.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Outlined.Assignment,
                        contentDescription = "Empty Rx",
                        modifier = Modifier.size(40.dp),
                        tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "No prescriptions uploaded yet.\nClick on a Clinic Slip above to test details!",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        } else {
            prescriptions.forEach { rx ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = rx.imageUri, // name
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )

                            // Status badge
                            val badgeColor = when (rx.status) {
                                "Verified" -> MaterialTheme.colorScheme.primaryContainer
                                else -> MaterialTheme.colorScheme.errorContainer
                            }
                            val badgeText = when (rx.status) {
                                "Verified" -> "Verified & Safe ✔"
                                else -> "Analyzing..."
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(badgeColor)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    badgeText,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when (rx.status) {
                                        "Verified" -> MaterialTheme.colorScheme.onPrimaryContainer
                                        else -> MaterialTheme.colorScheme.onErrorContainer
                                    }
                                )
                            }
                        }

                        Text(
                            text = "Uploaded at: " + java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault()).format(java.util.Date(rx.timestamp)),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Extracted medicines found by Assistant:",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.testTag("extracted_items_label")
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(10.dp)
                        ) {
                            Text(
                                rx.extractedMedicines,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        // Order direct shortcut
                        if (rx.status == "Verified") {
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    // Parse medicine and offer placement
                                    viewModel.placePresetOrder(
                                        medSummary = rx.imageUri + " Verified Medications Pack",
                                        total = 85.00
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = "Order Now")
                                    Text("Order verified medicines now ! (अभी आर्डर करें)", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(80.dp))
    }
}

// ==========================================
// MY ORDERS SCREEN (TIMELINE TRACKING)
// ==========================================
@Composable
fun OrdersScreen(viewModel: PharmacyViewModel) {
    val orders by viewModel.orders.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.LocalShipping,
                    contentDescription = "Orders Heading",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column {
                Text(
                    "Mera Order (मेरी आर्डर ट्रैकिंग)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    "Transparent delivery updates directly to your doorstep.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (orders.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 50.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Outlined.SentimentDissatisfied,
                        contentDescription = "No orders",
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.outline
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Aapka koi order abhi nahi hai.\nGo to Dawa Shop and click 'Add' to place an order!",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        } else {
            orders.forEach { order ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .testTag("order_card_${order.orderId}"),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Order ID: #GMP-10${order.orderId}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "₹${"%.2f".format(order.totalAmount)}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            )
                        }

                        Text(
                            java.text.SimpleDateFormat("dd MMM, yyyy - hh:mm a", java.util.Locale.getDefault()).format(java.util.Date(order.timestamp)),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(8.dp)
                        ) {
                            Column {
                                Text(
                                    "ITEMS:",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(order.medicinesSummary, style = MaterialTheme.typography.bodyMedium)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "DELIVERING TO:",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.outline
                                )
                                Text(order.address, style = MaterialTheme.typography.bodyMedium)
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Timeline progress tracking
                        Text(
                            "Delivery Timeline (सफ़र ट्रैकिंग):",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.outline
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        val trackingSteps = listOf("Received", "Preparing", "Out for Delivery", "Delivered")
                        val currentStepIndex = trackingSteps.indexOf(order.status).coerceAtLeast(0)

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            trackingSteps.forEachIndexed { sIdx, step ->
                                val active = sIdx <= currentStepIndex
                                val isCurrent = sIdx == currentStepIndex

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    val iconRes = when (step) {
                                        "Received" -> Icons.Default.ReceiptLong
                                        "Preparing" -> Icons.Default.Inventory2
                                        "Out for Delivery" -> Icons.Default.DirectionsBike
                                        else -> Icons.Default.Home
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (active) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.surfaceVariant
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            iconRes,
                                            contentDescription = step,
                                            tint = if (active) Color.White else MaterialTheme.colorScheme.outline,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }

                                    Column {
                                        Text(
                                            text = step,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                                color = if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline
                                            )
                                        )
                                        if (isCurrent) {
                                            Text(
                                                order.deliveryText,
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    color = MaterialTheme.colorScheme.primary,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(80.dp))
    }
}

// ==========================================
// AI ASSISTANT SCREEN (VILLAGE HELPER)
// ==========================================
@Composable
fun AssistantScreen(viewModel: PharmacyViewModel) {
    val messages by viewModel.chatMessages.collectAsState()
    val assistantState by viewModel.assistantState.collectAsState()

    var userText by remember { mutableStateOf("") }
    val keyboardController = LocalSoftwareKeyboardController.current

    // Preset questions that villagers can simply tap to trigger instant answers
    val localPrompts = listOf(
        "Is Paracetamol safe with warm tea?",
        "When does home delivery reach Ward 3?",
        "What is required to verify Amoxicillin antibiotic?"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.SupportAgent,
                    contentDescription = "AI Head",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column {
                Text(
                    "Gramin Swasthya Sathi",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    "AI Village Companion for safe medicine guide.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        // Messages Box
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                reverseLayout = false
            ) {
                items(messages) { msg ->
                    val isAssistant = msg.sender == "assistant"
                    val itemBg = if (isAssistant) {
                        MaterialTheme.colorScheme.surface
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    }
                    val alignment = if (isAssistant) Alignment.Start else Alignment.End

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = alignment
                    ) {
                        Card(
                            shape = RoundedCornerShape(
                                topStart = 12.dp,
                                topEnd = 12.dp,
                                bottomStart = if (isAssistant) 0.dp else 12.dp,
                                bottomEnd = if (isAssistant) 12.dp else 0.dp
                            ),
                            colors = CardDefaults.cardColors(containerColor = itemBg),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            modifier = Modifier.widthIn(max = 280.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = if (isAssistant) MaterialTheme.colorScheme.onSurface
                                        else MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                )
                            }
                        }
                        Text(
                            text = if (isAssistant) "Sathi Companion" else "Mera Sawaal",
                            fontSize = 9.sp,
                            color = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                }

                if (assistantState is AssistantState.Typing) {
                    item {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(8.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                "Sathi is writing carefully...",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            )
                        }
                    }
                }
            }
        }

        // Tap suggestions row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .horizontalScroll(rememberScrollState())
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            localPrompts.forEach { prompt ->
                OutlinedCard(
                    onClick = {
                        viewModel.sendUserChatMessage(prompt)
                    },
                    modifier = Modifier
                        .height(38.dp) // Large touch standard
                        .testTag("ai_suggestion_${prompt.take(15)}")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(prompt, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Input send block
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(0.dp)
        ) {
            Row(
                modifier = Modifier
                    .padding(12.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = userText,
                    onValueChange = { userText = it },
                    placeholder = { Text("Ask health helper anything...") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_input_text_field"),
                    shape = RoundedCornerShape(24.dp),
                    maxLines = 2,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = {
                        if (userText.isNotEmpty()) {
                            viewModel.sendUserChatMessage(userText)
                            userText = ""
                            keyboardController?.hide()
                        }
                    })
                )

                Button(
                    onClick = {
                        if (userText.isNotEmpty()) {
                            viewModel.sendUserChatMessage(userText)
                            userText = ""
                            keyboardController?.hide()
                        }
                    },
                    shape = CircleShape,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("chat_send_button"),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(
                        Icons.Default.Send,
                        contentDescription = "Send Message",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

// ==========================================
// CART DETAILS DIALOG
// ==========================================
@Composable
fun CartDialog(
    cartItems: List<CartItem>,
    subtotal: Double,
    onClose: () -> Unit,
    onUpdateQty: (Int, Int) -> Unit,
    onCheckout: (String) -> Unit,
    isPlacingOrderState: StateFlow<Boolean>
) {
    var deliveryAddress by remember { mutableStateOf("Gram Panchayat Ward 4, Village Center") }
    val isPlacingOrder by isPlacingOrderState.collectAsState()

    Dialog(onDismissRequest = { if (!isPlacingOrder) onClose() }) {
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Mera Cart (दवाओं की सूची)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    IconButton(onClick = onClose, enabled = !isPlacingOrder) {
                        Icon(Icons.Default.Close, contentDescription = "Close Cart")
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                if (cartItems.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Aapka cart khaali hai.\nClick 'Add' on medicines to buy.",
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .heightIn(max = 240.dp)
                    ) {
                        items(cartItems) { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            item.name,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        if (item.requiresPrescription) {
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(3.dp))
                                                    .background(MaterialTheme.colorScheme.errorContainer)
                                                    .padding(horizontal = 3.dp, vertical = 1.dp)
                                            ) {
                                                Text("Rx", fontSize = 8.sp, color = MaterialTheme.colorScheme.onErrorContainer, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                    Text(
                                        "₹${"%.2f".format(item.price)} • ${item.dosage}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                }

                                // Interactive animated quantity buttons
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    OutlinedIconButton(
                                        onClick = { onUpdateQty(item.medicineId, item.quantity - 1) },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(14.dp))
                                    }

                                    Text(
                                        text = item.quantity.toString(),
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.padding(horizontal = 4.dp)
                                    )

                                    OutlinedIconButton(
                                        onClick = { onUpdateQty(item.medicineId, item.quantity + 1) },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(14.dp))
                                    }
                                }
                            }
                            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Grand total summary
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total Amount (कुल राशि):", fontWeight = FontWeight.Medium)
                        Text(
                            "₹${"%.2f".format(subtotal)}",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Address entering field with village emphasis
                    OutlinedTextField(
                        value = deliveryAddress,
                        onValueChange = { deliveryAddress = it },
                        label = { Text("Delivery Address (घर का पता)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        enabled = !isPlacingOrder
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (isPlacingOrder) {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("Sending Order safely...", fontSize = 12.sp)
                            }
                        }
                    } else {
                        Button(
                            onClick = { onCheckout(deliveryAddress) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("checkout_order_button"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.LocalShipping, contentDescription = "Truck")
                                Text("Book Order Now (अभी बुक करें)", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// BEAUTIFUL ORDER SUCCESS ANIMATION CARD
// ==========================================
@Composable
fun CheckoutSuccessScreen(onDismiss: () -> Unit) {
    // Beautiful local driving truck translation animation
    val infiniteTransition = rememberInfiniteTransition()
    val truckOffset by infiniteTransition.animateFloat(
        initialValue = -120f,
        targetValue = 120f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Success pulsing badge
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = "Success tick",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(54.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    "Order Booked Successfully ! \nदवा आर्डर बुक हो गया है",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    "Our home delivery partner will reach your village shortly. Safety verification is complete.",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.outline
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Beautiful animating truck track representing transportation to the village!
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .background(
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(8.dp)
                        ),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Icon(
                        Icons.Default.DirectionsBike,
                        contentDescription = "Delivering",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(34.dp)
                            .offset(x = (100 + truckOffset).dp)
                    )

                    // Simple dotted track
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .align(Alignment.BottomCenter)
                    ) {
                        drawLine(
                            color = Color.LightGray,
                            start = Offset(0f, size.height),
                            end = Offset(size.width, size.height),
                            strokeWidth = 2f
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Theek Hai (समझ गया)", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ==========================================
// USER HEALTH PROFILE & LANGUAGE DIALOG
// ==========================================
@Composable
fun UserProfileDialog(
    viewModel: PharmacyViewModel,
    onClose: () -> Unit
) {
    val selectedLanguage by viewModel.selectedLanguage.collectAsState()

    val initialName by viewModel.patientName.collectAsState()
    val initialAgeGender by viewModel.patientAgeGender.collectAsState()
    val initialAddress by viewModel.patientAddress.collectAsState()
    val initialPhone by viewModel.patientPhone.collectAsState()

    var name by remember { mutableStateOf(initialName) }
    var ageGender by remember { mutableStateOf(initialAgeGender) }
    var address by remember { mutableStateOf(initialAddress) }
    var phone by remember { mutableStateOf(initialPhone) }
    
    Dialog(onDismissRequest = onClose) {
        Card(
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .testTag("user_profile_dialog"),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, Color(0xFFDDE2EA)),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = getLocalizedString("YOUR_PROFILE", selectedLanguage),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = 1.25.sp
                            )
                        )
                        Text(
                            text = getLocalizedString("HEALTH_DASHBOARD", selectedLanguage),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = (-0.5).sp
                            )
                        )
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                            .size(36.dp)
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Close",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                HorizontalDivider(color = Color(0xFFDDE2EA))

                // Patient Information Details Cards with supportive healthcare icons (Editable text fields)
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Patient Name Field
                    ProfileEditTextField(
                        icon = Icons.Default.Person,
                        label = getLocalizedString("PATIENT_NAME_LABEL", selectedLanguage) + " (${getLocalizedString("PATIENT_NAME_LABEL", "en")})",
                        value = name,
                        onValueChange = { name = it },
                        placeholder = getLocalizedString("ENTER_NAME", selectedLanguage),
                        testTag = "profile_name_input"
                    )

                    // Age / Gender Field
                    ProfileEditTextField(
                        icon = Icons.Default.CalendarToday,
                        label = getLocalizedString("AGE_GENDER_LABEL", selectedLanguage) + " (${getLocalizedString("AGE_GENDER_LABEL", "en")})",
                        value = ageGender,
                        onValueChange = { ageGender = it },
                        placeholder = getLocalizedString("ENTER_AGE", selectedLanguage),
                        testTag = "profile_age_gender_input"
                    )

                    // Address / Location Field
                    ProfileEditTextField(
                        icon = Icons.Default.Home,
                        label = getLocalizedString("VILLAGE_ADDRESS_LABEL", selectedLanguage) + " (${getLocalizedString("VILLAGE_ADDRESS_LABEL", "en")})",
                        value = address,
                        onValueChange = { address = it },
                        placeholder = getLocalizedString("ENTER_ADDRESS", selectedLanguage),
                        testTag = "profile_address_input"
                    )

                    // Mobile Number Field
                    ProfileEditTextField(
                        icon = Icons.Default.Phone,
                        label = getLocalizedString("MOBILE_NUMBER_LABEL", selectedLanguage) + " (${getLocalizedString("MOBILE_NUMBER_LABEL", "en")})",
                        value = phone,
                        onValueChange = { phone = it },
                        placeholder = getLocalizedString("ENTER_PHONE", selectedLanguage),
                        testTag = "profile_phone_input"
                    )
                }

                HorizontalDivider(color = Color(0xFFDDE2EA))

                // Language Selection Header
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = getLocalizedString("SELECT_LANGUAGE", selectedLanguage),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.outline,
                            letterSpacing = 1.sp
                        )
                    )

                    var dropdownExpanded by remember { mutableStateOf(false) }
                    val currentLangObj = languagesList.find { it.code == selectedLanguage } ?: languagesList[0]

                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedCard(
                            onClick = { dropdownExpanded = true },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFFDDE2EA)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("language_dropdown_trigger")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Language,
                                        contentDescription = "Language",
                                        tint = Color(0xFF0061A4),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "${currentLangObj.nativeName} (${currentLangObj.name})",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = if (dropdownExpanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                                    contentDescription = "Dropdown Indicator",
                                    tint = MaterialTheme.colorScheme.outline
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = dropdownExpanded,
                            onDismissRequest = { dropdownExpanded = false },
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface)
                                .testTag("language_dropdown_menu")
                        ) {
                            languagesList.forEach { lang ->
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${lang.nativeName} (${lang.name})",
                                                fontWeight = if (selectedLanguage == lang.code) FontWeight.Bold else FontWeight.Normal,
                                                color = if (selectedLanguage == lang.code) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                            )
                                            if (selectedLanguage == lang.code) {
                                                Icon(
                                                    Icons.Default.Check,
                                                    contentDescription = "Active",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    },
                                    onClick = {
                                        viewModel.selectedLanguage.value = lang.code
                                        dropdownExpanded = false
                                    },
                                    modifier = Modifier.testTag("lang_option_${lang.code}")
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Close / Confirm Button matching Bold Theme Button
                Button(
                    onClick = {
                        viewModel.patientName.value = name
                        viewModel.patientAgeGender.value = ageGender
                        viewModel.patientAddress.value = address
                        viewModel.patientPhone.value = phone
                        onClose()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("close_profile_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0061A4),
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = getLocalizedString("SAVE_CLOSE", selectedLanguage),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Black)
                    )
                }
            }
        }
    }
}

@Composable
fun ProfileEditTextField(
    icon: ImageVector,
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    testTag: String
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag),
            placeholder = { Text(placeholder) },
            leadingIcon = {
                Box(
                    modifier = Modifier
                        .padding(start = 12.dp, end = 8.dp)
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFD1E4FF)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        icon,
                        contentDescription = label,
                        tint = Color(0xFF0061A4),
                        modifier = Modifier.size(16.dp)
                    )
                }
            },
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = Color(0xFFDDE2EA),
                focusedBorderColor = Color(0xFF0061A4)
            ),
            singleLine = true
        )
    }
}

// ==========================================
// REDESIGNED SHOP & HOME COMPONENTS MATCHING DESIGN
// ==========================================

@Composable
fun ShopScreen(
    viewModel: PharmacyViewModel,
    onNavigateToTab: (String) -> Unit,
    onBack: () -> Unit = {}
) {
    val selectedLanguage by viewModel.selectedLanguage.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val medicines by viewModel.filteredMedicines.collectAsState()
    
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9FAFB))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Large search bar matching mockup
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.searchQuery.value = it },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("medicine_search_bar"),
            placeholder = { Text("Search for tablets, syrups...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search Icon", tint = Color.Gray) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.searchQuery.value = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear Search")
                    }
                }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { keyboardController?.hide() }),
            shape = RoundedCornerShape(28.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = Color(0xFFE5E7EB),
                focusedBorderColor = Color(0xFF048754)
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Categories section header
        Text(
            text = "Categories",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Horizontally scrolling category chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val cats = listOf(
                Triple("Common Ailments", "All", Icons.Default.Link),
                Triple("Daily Meds", "Vitamins & Calcium", Icons.Default.CalendarToday),
                Triple("Fever & Pain", "Fever / Pain", Icons.Default.LocalHospital),
                Triple("Cold & Cough", "Cold & Cough", Icons.Default.AcUnit),
                Triple("Digestion", "Stomach / Acidity", Icons.Default.Spa),
                Triple("Diabetes", "Diabetes", Icons.Default.Add),
                Triple("Blood Pressure", "Blood Pressure", Icons.Default.Favorite)
            )
            cats.forEach { (catLabel, catData, catIcon) ->
                val isSelected = selectedCategory == catData
                Card(
                    modifier = Modifier
                        .clickable { viewModel.selectedCategory.value = catData }
                        .testTag("category_chip_$catData"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) Color(0xFFD1FAE5) else Color(0xFFF3F4FB)
                    ),
                    border = if (isSelected) null else BorderStroke(1.dp, Color(0xFFE5E7EB))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = catIcon,
                            contentDescription = catLabel,
                            tint = if (isSelected) Color(0xFF047857) else Color(0xFF4B5563),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = catLabel,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color(0xFF065F46) else Color(0xFF374151)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Essentials Section
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Essentials",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                color = Color.Black
            )
            Text(
                text = "View All",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF047857)
                ),
                modifier = Modifier
                    .clickable { viewModel.selectedCategory.value = "All" }
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (medicines.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 40.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.SentimentDissatisfied,
                        contentDescription = "Not found",
                        modifier = Modifier.size(48.dp),
                        tint = Color.Gray.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No medicines found. Search another medicine!",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        } else {
            medicines.forEach { medicine ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .testTag("medicine_card_${medicine.id}"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE5E7EB))
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Product image top container with high-res illustration
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .background(Color(0xFFF3F4F6))
                        ) {
                            coil.compose.AsyncImage(
                                model = medicine.imageUrl,
                                contentDescription = medicine.name,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                fallback = coil.compose.rememberAsyncImagePainter(
                                    model = "https://images.unsplash.com/photo-1584017911766-d451b3d0e843?w=500"
                                ),
                                error = coil.compose.rememberAsyncImagePainter(
                                    model = "https://images.unsplash.com/photo-1584017911766-d451b3d0e843?w=500"
                                )
                            )
                            
                            // "IN STOCK" label overlay on top-right
                            Box(
                                modifier = Modifier
                                    .padding(12.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFF065F46))
                                    .align(Alignment.TopEnd)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "IN STOCK",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }

                        // Bottom details section
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = medicine.name,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                color = Color(0xFF111827)
                            )
                            Text(
                                text = medicine.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF6B7280),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth()
                            )
                            
                            Spacer(modifier = Modifier.height(4.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Price
                                Text(
                                    text = "$${"%.2f".format(medicine.price)}",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Black,
                                        color = Color(0xFF0369A1)
                                    )
                                )

                                // Floating circular + button
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF059669))
                                        .clickable {
                                            viewModel.addToCart(medicine, 1)
                                        }
                                        .testTag("add_to_cart_btn_${medicine.id}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Add medicine",
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Green prescription invitation banner at the bottom of the browse list
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
                .testTag("medicines_prescription_banner"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF025E3E))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Need Prescription Meds?",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                )
                Text(
                    text = "Quickly scan and upload your doctor's note for instant verification and home delivery.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.9f)
                )
                Button(
                    onClick = { onNavigateToTab("Prescription") },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFF025E3E)
                    ),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        text = "Upload Prescription",
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(100.dp))
    }
}

// ==========================================
// HOME screen
// ==========================================
@Composable
fun HomeScreen(
    viewModel: PharmacyViewModel,
    onNavigateToTab: (String) -> Unit,
    onOpenShop: () -> Unit
) {
    val selectedLanguage by viewModel.selectedLanguage.collectAsState()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9FAFB))
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Hello, how can we help\nyou today?",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Black,
                    lineHeight = 36.sp,
                    letterSpacing = (-1).sp
                ),
                color = Color(0xFF111827)
            )
            Text(
                text = "Reliable healthcare at your doorstep. Fast delivery of medicines and expert advice.",
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFF4B5563)
            )
        }

        // Doctor Illustration Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE2F0EC))
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.5f))
                        .align(Alignment.TopEnd)
                        .offset(x = 10.dp, y = (-10).dp)
                )
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .align(Alignment.CenterStart)
                        .offset(x = 30.dp, y = (-40).dp)
                )
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .align(Alignment.BottomStart)
                        .offset(x = 45.dp, y = (-50).dp)
                )

                coil.compose.AsyncImage(
                    model = "https://images.unsplash.com/photo-1622253692010-333f2da6031d?w=600&auto=format&fit=crop&q=80",
                    contentDescription = "Doctor Illustration",
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(220.dp)
                        .align(Alignment.Center),
                    contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                    error = coil.compose.rememberAsyncImagePainter(
                        model = "https://images.unsplash.com/photo-1559839734-2b71ea197ec2?w=600&auto=format&fit=crop&q=80"
                    ),
                    fallback = coil.compose.rememberAsyncImagePainter(
                        model = "https://images.unsplash.com/photo-1559839734-2b71ea197ec2?w=600&auto=format&fit=crop&q=80"
                    )
                )
            }
        }

        // Upload Prescription Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onNavigateToTab("Prescription") }
                .testTag("home_upload_prescription_card"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF03AB6C))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp, horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AddAPhoto,
                        contentDescription = "Camera Icon",
                        tint = Color.Black,
                        modifier = Modifier.size(32.dp)
                    )
                }
                
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Upload Prescription",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                        color = Color.Black
                    )
                    Text(
                        text = "Order faster with a photo",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Black.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // Search Medicines Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpenShop() }
                .testTag("home_search_medicines_card"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9)),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp, horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE2E8F0)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search Icon",
                        tint = Color(0xFF0D9488),
                        modifier = Modifier.size(36.dp)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Search Medicines",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                        color = Color(0xFF1F2937)
                    )
                    Text(
                        text = "Browse 10,000+ products",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF4B5563)
                    )
                }
            }
        }

        // Recent Orders and Support Actions Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onNavigateToTab("Orders") }
                    .testTag("home_recent_orders_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE5E7EB))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFD1FAE5)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Inventory2,
                            contentDescription = "Recent Orders",
                            tint = Color(0xFF059669),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Recent Orders",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF111827)
                        )
                        Text(
                            text = "View history",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF6B7280)
                        )
                    }
                }
            }

            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onNavigateToTab("Assistant") }
                    .testTag("home_pharmacist_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE5E7EB))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFFEE2E2)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.SupportAgent,
                            contentDescription = "Pharmacist Support",
                            tint = Color(0xFFEF4444),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Pharmacist",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF111827)
                        )
                        Text(
                            text = "Chat now",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF6B7280)
                        )
                    }
                }
            }
        }

        Text(
            text = "Essential Health Categories",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
            color = Color(0xFF111827)
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CategorySquareCard(
                    modifier = Modifier.weight(1f),
                    title = "Daily Meds",
                    categoryKey = "Vitamins & Calcium",
                    icon = Icons.Default.MedicalServices,
                    viewModel = viewModel,
                    onOpenShop = onOpenShop
                )
                CategorySquareCard(
                    modifier = Modifier.weight(1f),
                    title = "Baby Care",
                    categoryKey = "Stomach / Acidity",
                    icon = Icons.Default.ChildCare,
                    viewModel = viewModel,
                    onOpenShop = onOpenShop
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CategorySquareCard(
                    modifier = Modifier.weight(1f),
                    title = "Personal Care",
                    categoryKey = "Fever / Pain",
                    icon = Icons.Default.Spa,
                    viewModel = viewModel,
                    onOpenShop = onOpenShop
                )
                CategorySquareCard(
                    modifier = Modifier.weight(1f),
                    title = "Health Devices",
                    categoryKey = "Blood Pressure",
                    icon = Icons.Default.Favorite,
                    viewModel = viewModel,
                    onOpenShop = onOpenShop
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun CategorySquareCard(
    modifier: Modifier = Modifier,
    title: String,
    categoryKey: String,
    icon: ImageVector,
    viewModel: PharmacyViewModel,
    onOpenShop: () -> Unit
) {
    Card(
        modifier = modifier
            .aspectRatio(1.2f)
            .clickable {
                viewModel.selectedCategory.value = categoryKey
                onOpenShop()
            }
            .testTag("category_card_${title.lowercase().replace(" ", "_")}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE5E7EB))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = Color(0xFF047857),
                modifier = Modifier
                    .size(24.dp)
                    .align(Alignment.TopStart)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFF1F2937),
                modifier = Modifier.align(Alignment.BottomStart)
            )
        }
    }
}
