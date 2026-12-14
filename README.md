# JIMI — প্রাথমিক সংস্করণ

JIMI হলো বাংলা-ভিত্তিক ব্যক্তিগত সহকারীর একটি প্রাথমিক মোবাইল-ফ্রেন্ডলি ওয়েব অ্যাপ।

## ওয়েব অ্যাপ
- GitHub Pages: https://maruf90hossain-dotcom.github.io/Jimi-1/
- Settings → Pages → Build and deployment → Source: **GitHub Actions**।
- `main` branch-এ push হলে Pages workflow সাইট প্রকাশ করে।

## Android APK
- GitHub Actions-এর **Build JIMI Android APK** workflow APK তৈরি করে।
- সফল workflow run-এর Artifacts থেকে `JIMI-Android-APK` ZIP ডাউনলোড করে `app-debug.apk` বের করে ইনস্টল করতে হবে।
- APK-টি বর্তমানে GitHub Pages-এর ওয়েব অ্যাপ WebView-তে খোলে; প্রথমবার চালাতে ইন্টারনেট প্রয়োজন।

## এই সংস্করণে আছে
- বাংলা টেক্সট ইনপুট ও সহজ ডেমো উত্তর
- সমর্থিত ব্রাউজারে বাংলা speech recognition
- মোবাইল-ফ্রেন্ডলি UI ও PWA/offline cache কাঠামো
- Android WebView wrapper ও স্বয়ংক্রিয় debug APK build

## এখনো নেই
- প্রকৃত AI backend / API সংযোগ
- ফোনের গ্যালারি, SMS, কল বা অন্য অ্যাপ নিয়ন্ত্রণ
- বাস্তব মেসেজ পাঠানো, ছবি শেয়ার বা পেমেন্ট
- Play Store release-এর জন্য signed production APK

নিরাপত্তার নিয়ম: সংবেদনশীল কাজের আগে প্রতিবার ব্যবহারকারীর স্পষ্ট অনুমতি নিতে হবে। API key কখনো frontend code-এ রাখা যাবে না; ভবিষ্যতে secure backend-এ রাখতে হবে।
