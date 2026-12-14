# JIMI AI backend (Cloudflare Worker)

এই Worker OpenAI API key সার্ভারে গোপন রাখে। কখনো API key HTML/JavaScript বা APK-তে বসাবে না।

## Deploy
1. Cloudflare account-এ Workers & Pages → Create → Worker তৈরি করো; নাম দাও `jimi-ai`.
2. Worker editor-এ এই repository-র `worker.js` ফাইলের সম্পূর্ণ কোড paste করে Deploy করো।
3. Worker → Settings → Variables and Secrets → Add → Secret:
   - Name: `OPENAI_API_KEY`
   - Value: তোমার OpenAI API key
4. Save and deploy করো। Worker URL হবে `https://jimi-ai.<তোমার-cloudflare-subdomain>.workers.dev`.

## JIMI app-এ URL বসানো
অ্যাপের Assistant পেজে AI সার্ভার URL ঘরে Worker URL বসিয়ে Save করো। `/chat` যোগ করবে না; অ্যাপ নিজে যোগ করে।

## Notes
- OpenAI API usage is billed separately from ChatGPT subscription.
- API key only belongs in the Worker Secret.
- This backend provides conversational AI only. It does not grant Android access to arbitrary apps. Phone actions require separate native Android features and explicit permission.
- CORS is open for this minimal personal prototype; protect the endpoint with rate limiting before public distribution.
