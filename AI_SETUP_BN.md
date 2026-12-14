# JIMI AI backend

JIMI-এর কথোপকথনের AI চালাতে একটি নিরাপদ server endpoint এবং OpenAI API key প্রয়োজন। API key কখনো HTML/JavaScript বা APK-তে বসাবে না।

## Vercel দিয়ে deploy (প্রস্তাবিত)
1. Vercel account-টি JIMI GitHub repository `maruf90hossain-dotcom/Jimi-1`-এর সঙ্গে connect করো।
2. Vercel-এ **Add New → Project** থেকে এই repository import করে Deploy করো।
3. Project → Settings → Environment Variables-এ:
   - Name: `OPENAI_API_KEY`
   - Value: তোমার OpenAI API key
   - Environment: Production (চাইলে Preview-ও)
4. Save করে **Redeploy** করো।
5. Endpoint হবে: `https://তোমার-project.vercel.app/api/chat`

## Cloudflare Worker দিয়ে deploy (বিকল্প)
1. Cloudflare account-এ Workers & Pages → Create → Worker তৈরি করো; নাম দাও `jimi-ai`.
2. Worker editor-এ এই repository-র `worker.js` ফাইলের সম্পূর্ণ কোড paste করে Deploy করো।
3. Worker → Settings → Variables and Secrets → Add → Secret:
   - Name: `OPENAI_API_KEY`
   - Value: তোমার OpenAI API key
4. Worker URL হবে: `https://jimi-ai.<তোমার-cloudflare-subdomain>.workers.dev`

## JIMI app-এ URL বসানো
অ্যাপের Assistant পেজে AI সার্ভার URL ঘরে deploy করা endpoint বসিয়ে Save করো। Vercel হলে সম্পূর্ণ `/api/chat` URL বসাবে; Cloudflare হলে Worker URL বসাবে।

## গুরুত্বপূর্ণ
- OpenAI API ব্যবহার ChatGPT subscription-এর বাইরে আলাদাভাবে বিল হয়।
- API key শুধু Vercel Environment Variable বা Cloudflare Secret-এ রাখবে; কাউকে chat-এ পাঠাবে না।
- এই backend কথোপকথনের AI দেয়; নিজে থেকে ফোনের সব app নিয়ন্ত্রণ করে না। কল, SMS, ছবি শেয়ার, পেমেন্ট বা delete-এর মতো কাজের জন্য আলাদা Android feature ও প্রতিবার স্পষ্ট অনুমতি প্রয়োজন।
- Public release-এর আগে rate limiting/authentication যোগ করা উচিত।
