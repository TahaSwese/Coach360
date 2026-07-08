const crypto = require('crypto');

module.exports = function handler(req, res) {
    if (req.method !== 'POST') return res.status(405).json({ error: 'Method not allowed' });

    try {
        // Now using a simple, clean, shared password across our systems!
        const GYM_SECRET = process.env.GYM_SECRET_KEY;
        if (!GYM_SECRET) return res.status(500).json({ error: 'Missing GYM_SECRET_KEY in Vercel settings!' });

        const { uid, durationDays } = req.body;
        if (!uid || !durationDays) return res.status(400).json({ error: 'Missing uid or duration' });

        const expirationMillis = Date.now() + Math.floor(durationDays * 24 * 60 * 60 * 1000);
        const dataToSign = `${uid}|${expirationMillis}`;

        // Generating a super-fast, tiny HMAC cryptographic signature!
        const signatureBase64 = crypto.createHmac('sha256', GYM_SECRET)
            .update(dataToSign)
            .digest('base64');

        const finalToken = `${dataToSign}|${signatureBase64}`;
        return res.status(200).json({ token: finalToken });
    } catch (error) {
        return res.status(500).json({ error: 'Failed' });
    }
};
