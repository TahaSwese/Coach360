const { AccessToken } = require('livekit-server-sdk');

module.exports = async function handler(req, res) {
  // Allow cross-origin requests
  res.setHeader('Access-Control-Allow-Origin', '*');

  const roomName = req.query.roomName;
  const participantName = req.query.participantName;

  if (!roomName || !participantName) {
    return res.status(400).json({ error: 'Missing roomName or participantName' });
  }

  // YOUR SECRETS HERE - DO NOT FORGET TO CHANGE THESE!
  const apiKey = "API9gCKMkATUcYU";
  const apiSecret = "eWD5enQooHRuxQPfdbsuDEGYp34CWWvsDDXyK7ArzENB";

  try {
    const at = new AccessToken(apiKey, apiSecret, {
      identity: participantName,
    });

    at.addGrant({ roomJoin: true, room: roomName, canPublish: true, canSubscribe: true });
    at.ttl = '2h';

    // Force the token to resolve completely as a String
    const tokenString = String(await at.toJwt());

    return res.status(200).json({ token: tokenString });
  } catch (error) {
    return res.status(500).json({ error: error.toString() });
  }
};