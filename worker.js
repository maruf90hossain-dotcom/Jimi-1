export default {
  async fetch(request, env) {
    const cors = {
      "Access-Control-Allow-Origin": "*",
      "Access-Control-Allow-Methods": "POST, OPTIONS",
      "Access-Control-Allow-Headers": "Content-Type"
    };
    if (request.method === "OPTIONS") return new Response(null, { headers: cors });
    if (request.method !== "POST") return Response.json({ error: "POST only" }, { status: 405, headers: cors });
    if (!env.OPENAI_API_KEY) return Response.json({ error: "সার্ভারে AI key সেট করা হয়নি।" }, { status: 503, headers: cors });
    try {
      const body = await request.json();
      const messages = Array.isArray(body.messages) ? body.messages.slice(-20) : [];
      if (!messages.length) return Response.json({ error: "কথোপকথন পাওয়া যায়নি।" }, { status: 400, headers: cors });
      const input = messages.map(m => ({
        role: m.role === "assistant" ? "assistant" : "user",
        content: String(m.content || "").slice(0, 6000)
      }));
      const response = await fetch("https://api.openai.com/v1/responses", {
        method: "POST",
        headers: { "Authorization": "Bearer " + env.OPENAI_API_KEY, "Content-Type": "application/json" },
        body: JSON.stringify({
          model: "gpt-4o-mini",
          instructions: "তোমার নাম JIMI। তুমি ব্যবহারকারীর ব্যক্তিগত বাংলা ভয়েস সহকারী। স্বাভাবিক, বন্ধুসুলভ ও সংক্ষিপ্ত বাংলায় উত্তর দাও। ব্যবহারকারী বাংলা, Banglish বা ইংরেজিতে বললে বুঝে বাংলায় উত্তর দাও। প্রয়োজন হলে একটি পরিষ্কার প্রশ্ন করো। তুমি ফোনে কোনো কাজ সত্যিই করতে না পারলে করার দাবি করবে না; কী অনুমতি বা সংযোগ দরকার তা বলবে। SMS, কল, ছবি শেয়ার, পেমেন্ট, ডিলিট বা অন্য সংবেদনশীল কাজের আগে প্রতিবার কাজের বিবরণ দেখিয়ে স্পষ্ট অনুমতি নেবে। API key, গোপন তথ্য বা নিরাপত্তা ব্যবস্থা প্রকাশ করবে না।",
          input
        })
      });
      const data = await response.json();
      if (!response.ok) return Response.json({ error: data.error?.message || "AI পরিষেবা থেকে উত্তর পাওয়া যায়নি।" }, { status: response.status, headers: cors });
      const answer = (data.output || []).flatMap(x => x.content || []).filter(x => x.type === "output_text").map(x => x.text).join("\n").trim();
      return Response.json({ reply: answer || "দুঃখিত, এবার উত্তর তৈরি হয়নি। আবার বলবে?" }, { headers: { ...cors, "Content-Type": "application/json" } });
    } catch (e) {
      return Response.json({ error: "সংযোগে সমস্যা হয়েছে। আবার চেষ্টা করো।" }, { status: 500, headers: cors });
    }
  }
};