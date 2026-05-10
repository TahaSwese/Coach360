const admin = require('firebase-admin');

// 1. Initialize Firebase Admin safely
if (!admin.apps.length) {
  admin.initializeApp({
    credential: admin.credential.cert({
      projectId: process.env.FIREBASE_PROJECT_ID,
      clientEmail: process.env.FIREBASE_CLIENT_EMAIL,
      privateKey: process.env.FIREBASE_PRIVATE_KEY?.replace(/\\n/g, '\n'),
    }),
  });
}

module.exports = async function handler(req, res) {
  res.setHeader('Access-Control-Allow-Origin', '*');
  if (req.method !== 'POST') return res.status(405).send('Use POST method');

  const { fcmToken, callerName, callerImage, roomName, callerId, type } = req.body;

  // Validation: Ensure we at least have the token
  if (!fcmToken) {
    return res.status(400).json({ error: 'Missing fcmToken' });
  }

  try {
    // 2. Create the Data Payload 
    const message = {
      token: fcmToken,
      data: {
        // Use the type from request body, or default to 'incoming_call'
        type: type || 'incoming_call', 
        callerName: callerName || "",
        callerImage: callerImage || "",
        roomName: roomName || "",
        callerId: callerId || ""
      },
      android: {
        priority: 'high' // Required for background wake-up
      }
    };

    const response = await admin.messaging().send(message);
    return res.status(200).json({ success: true, messageId: response });
  } catch (error) {
    console.error("FCM Error: ", error);
    return res.status(500).json({ error: error.toString() });
  }
};
