const crypto = require('crypto');

module.exports = function handler(req, res) {
    // Only allow POST requests
    if (req.method !== 'POST') {
        return res.status(405).json({ error: 'Method not allowed' });
    }

    try {
        // 1. Pull the secret key from Vercel's secure vault
        const RAW_PRIVATE_KEY_BASE64 = process.env.PRIVATE_KEY_BASE64;
        
        if (!RAW_PRIVATE_KEY_BASE64) {
            console.error("Missing Private Key in Vercel Environment Variables!");
            return res.status(500).json({ error: 'Server misconfiguration' });
        }

        const PRIVATE_KEY = `-----BEGIN PRIVATE KEY-----\n${RAW_PRIVATE_KEY_BASE64.match(/.{1,64}/g).join('\n')}\n-----END PRIVATE KEY-----`;

        const { uid, durationDays } = req.body;

        if (!uid || !durationDays) {
            return res.status(400).json({ error: 'Missing uid or durationDays' });
        }

        // 2. Calculate Expiration Date
        const expirationMillis = Date.now() + (durationDays * 24 * 60 * 60 * 1000);
        const dataToSign = `${uid}|${expirationMillis}`;

        // 3. Create the RSA Digital Signature
        const sign = crypto.createSign('SHA256');
        sign.update(dataToSign);
        sign.end();
        
        const signatureBase64 = sign.sign(PRIVATE_KEY, 'base64');

        // 4. Combine into final Token
        const finalToken = `${dataToSign}|${signatureBase64}`;

        return res.status(200).json({ token: finalToken });

    } catch (error) {
        console.error(error);
        return res.status(500).json({ error: 'Failed to generate token' });
    }
};
