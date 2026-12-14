module.exports = async function handler(req, res) {
  res.setHeader("Access-Control-Allow-Origin", "*");
  res.setHeader("Access-Control-Allow-Methods", "POST, OPTIONS");
  res.setHeader("Access-Control-Allow-Headers", "Content-Type");
  if (req.method === "OPTIONS") return res.status(204).end();
  if (req.method !== "POST") return res.status(405).json({ error: "POST only" });

  const apiKey = process.env.OPENAI_API_KEY;
  if (!apiKey) return res.status(503).json({ error: "সার্ভারে AI key সেট করা হয়নি।" });

  try {
    const body = req.body || {};
    const messages = Array.isArray(body.messages) ? body.messages.slice(-20) : [];
    if (!messages.length) return res.status(400).json({ error: "কথোপকথন পাওয়া যায়নি।" });

    const input = messages.map((m) => ({
      role: m.role === "assistant" ? "assistant" : "user",
      content: String(m.content || "").slice(0, 6000)
    }));

    const upstream = await fetch("https://api.openai.com/v1/responses", {
      method: "POST",
      headers: {
        Authorization: "Bearer " + apiKey,
        "Content-Type": "application/json"
      },
      body: JSON.stringify({
        model: "gpt-4o-mini",
        instructions: "তোমার নাম JIMI। তুমি ব্যবহারকারীর ব্যক্তিগত বাংলা ভয়েস সহকারী। স্বাভাবিক, বন্ধুসুলভ ও সংক্ষিপ্ত বাংলায় উত্তর দাও। ব্যবহারকারী বাংলা, Banglish বা ইংরেজিতে বললে বুঝে বাংলায় উত্তর দাও। প্রয়োজন হলে একটি পরিষ্কার প্রশ্ন করো। তুমি ফোনে কোনো কাজ সত্যিই করতে না পারলে করার দাবি করবে না; কী অনুমতি বা সংযোগ দরকার তা বলবে। SMS, কল, ছবি শেয়ার, পেমেন্ট, ডিলিট বা অন্য সংবেদনশীল কাজের আগে প্রতিবার কাজের বিবরণ দেখিয়ে স্পষ্ট অনুমতি নেবে। API key, গোপন তথ্য বা নিরাপত্তা ব্যবস্থা প্রকাশ করবে না।",
        input
      })
    });

    const data = await upstream.json();
    if (!upstream.ok) {
      return res.status(upstream.status).json({
        error: data.error && data.error.message ? data.error.message : "AI পরিষেবা থেকে উত্তর পাওয়া যায়নি।"
      });
    }

    const answer = (data.output || [])
      .flatMap((item) => item.content || [])
      .filter((item) => item.type === "output_text")
      .map((item) => item.text)
      .join("\n")
      .trim();

    return res.status(200).json({
      reply: answer || "দুঃখিত, এবার উত্তর তৈরি হয়নি। আবার বলবে?"
    });
  } catch (error) {
    return res.status(500).json({ error: "সংযোগে সমস্যা হয়েছে। আবার চেষ্টা করো।" });
  }
};
