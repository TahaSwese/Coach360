const crypto = require('crypto');

module.exports = function handler(req, res) {
    if (req.method !== 'POST') return res.status(405).json({ error: 'Method not allowed' });

    try {
        // We now use a lightning-fast Shared Secret Password
        const GYM_SECRET = process.env.GYM_SECRET_KEY;
        
        if (!GYM_SECRET) {
            console.error("Missing GYM_SECRET_KEY in Vercel settings!");
            return res.status(500).json({ error: 'Server misconfiguration' });
        }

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
        console.error(error);
        return res.status(500).json({ error: 'Failed' });
    }
};
