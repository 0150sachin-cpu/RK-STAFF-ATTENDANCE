RK STAFF ATTENDANCE - Android wrapper

यह Android Studio project आपके Google Apps Script Web App को WebView के अंदर खोलता है।

APK बनाने के लिए:
1. Android Studio में यह project खोलें।
2. Gradle sync पूरा होने दें (Android Gradle Plugin 8.7.3 और SDK 35 डाउनलोड हो सकते हैं)।
3. Build > Build Bundle(s) / APK(s) > Build APK(s) चुनें।
4. APK app/build/outputs/apk/debug/app-debug.apk में मिलेगा।

ध्यान दें:
- यह WebView wrapper है; मूल वेब ऐप और इंटरनेट कनेक्शन जरूरी हैं।
- Google Apps Script deployment को Anyone/उचित उपयोगकर्ताओं के लिए access देना होगा।
- अगर वेब ऐप Google sign-in, camera, file upload या notifications जैसी विशेष सुविधाएँ इस्तेमाल करता है, तो उनके लिए अतिरिक्त Android permissions/implementation की जरूरत पड़ सकती है।
- इस वातावरण में Android SDK/Gradle उपलब्ध नहीं था, इसलिए यहाँ सीधे APK compile नहीं किया जा सका।

App का नाम: RK STAFF ATTENDANCE
Launcher icon: आपके दिए हुए RK ENTERPRISES लोगो से बनाया गया है।

APK अपने आप बनाने का आसान तरीका (GitHub Actions):
1. इस ZIP को extract करके GitHub पर नया repository बनाकर सभी files upload करें।
2. Repository में Actions tab खोलें।
3. "Build RK STAFF ATTENDANCE APK" workflow चुनकर Run workflow दबाएँ।
4. Build पूरा होने पर Artifacts में RK-STAFF-ATTENDANCE-APK.zip से app-debug.apk डाउनलोड करें।
