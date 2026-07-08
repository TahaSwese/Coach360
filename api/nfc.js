const crypto = require('crypto');

module.exports = function handler(req, res) {
    if (req.method !== 'POST') return res.status(405).json({ error: 'Method not allowed' });

    try {
        const GYM_SECRET = process.env.GYM_SECRET_KEY;
        if (!GYM_SECRET) return res.status(500).json({ error: 'Missing GYM_SECRET_KEY!' });

        const { uid, durationDays } = req.body;
        if (!uid || !durationDays) return res.status(400).json({ error: 'Missing Data' });

        const expirationMillis = Date.now() + Math.floor(durationDays * 24 * 60 * 60 * 1000);
        const dataToSign = `${uid}|${expirationMillis}`;

        const fullSignature = crypto.createHmac('sha256', GYM_SECRET).update(dataToSign).digest('base64');
        
        // THE FIX: Shrink the token so it fits perfectly in a single 64-byte radio burst!
        const ultraFastSignature = fullSignature.substring(0, 16); 

        const finalToken = `${dataToSign}|${ultraFastSignature}`;
        return res.status(200).json({ token: finalToken });
        
    } catch (error) {
        return res.status(500).json({ error: 'Failed' });
    }
};
