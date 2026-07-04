const crypto = require('crypto');

module.exports = function handler(req, res) {
    if (req.method !== 'POST') {
        return res.status(405).json({ error: 'Method not allowed' });
    }

    try {
        const rawEnvKey = process.env.PRIVATE_KEY_BASE64;
        
        if (!rawEnvKey) {
            console.error("Missing Private Key in Vercel Environment Variables!");
            return res.status(500).json({ error: 'Server misconfiguration' });
        }

        // THE FIX: Destroy any invisible spaces/newlines caused by copying from the console
        const cleanBase64 = rawEnvKey.replace(/\s+/g, '');
        
        const PRIVATE_KEY = `-----BEGIN PRIVATE KEY-----\n${cleanBase64.match(/.{1,64}/g).join('\n')}\n-----END PRIVATE KEY-----`;

        const { uid, durationDays } = req.body;

        if (!uid || !durationDays) {
            return res.status(400).json({ error: 'Missing uid or durationDays' });
        }

        // Calculate Expiration Date
        const expirationMillis = Date.now() + (durationDays * 24 * 60 * 60 * 1000);
        const dataToSign = `${uid}|${expirationMillis}`;

        // Create the RSA Digital Signature
        const sign = crypto.createSign('SHA256');
        sign.update(dataToSign);
        sign.end();
        
        const signatureBase64 = sign.sign(PRIVATE_KEY, 'base64');

        // Combine into final Token
        const finalToken = `${dataToSign}|${signatureBase64}`;

        return res.status(200).json({ token: finalToken });

    } catch (error) {
        console.error(error);
        return res.status(500).json({ error: 'Failed to generate token' });
    }
};
