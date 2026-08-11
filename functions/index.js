/**
 * Cloud Functions - Payment signatures for AIShoppingAssistant (P0.2)
 *
 * QUAN TRỌNG: Secret key KHÔNG bao giờ được nhúng vào app Android.
 * Toàn bộ chữ ký (signature / mac) được sinh tại đây bằng secret key.
 *
 * Cấu hình trước khi deploy (thay YOUR_* bằng giá trị merchant thật):
 *   firebase functions:config:set payment.momo_partner_code="YOUR_PARTNER_CODE"
 *   firebase functions:config:set payment.momo_access_key="YOUR_ACCESS_KEY"
 *   firebase functions:config:set payment.momo_secret_key="YOUR_SECRET_KEY"
 *   firebase functions:config:set payment.zalopay_app_id="YOUR_APP_ID"
 *   firebase functions:config:set payment.zalopay_key1="YOUR_KEY1"
 *   firebase functions:config:set payment.zalopay_key2="YOUR_KEY2"
 */
const functions = require('firebase-functions');
const admin = require('firebase-admin');
const crypto = require('crypto');
const axios = require('axios');

admin.initializeApp();

const REGION = 'us-central1';

// ===== MoMo (Web Payment) =====
const MOMO_ENDPOINT = 'https://payment.momo.vn/gateway/api/create';
const MOMO_PARTNER_CODE = functions.config().payment?.momo_partner_code || 'YOUR_PARTNER_CODE';
const MOMO_ACCESS_KEY = functions.config().payment?.momo_access_key || 'YOUR_ACCESS_KEY';
const MOMO_SECRET_KEY = functions.config().payment?.momo_secret_key || 'YOUR_SECRET_KEY';

/**
 * data: { amount, orderId, orderInfo, redirectUrl, ipnUrl? }
 * Trả về: { payUrl, requestId, orderId, resultCode }
 */
exports.momoSign = functions.region(REGION).https.onCall(async (data) => {
  const { amount, orderId, orderInfo, redirectUrl } = data;
  const requestId = `${orderId}-${Date.now()}`;
  const requestType = 'captureWallet';
  const extraData = '';
  const ipnUrl = data.ipnUrl || `https://${REGION}-ai-shopping-assistant-1bde2.cloudfunctions.net/momoIpn`;
  const lang = 'vi';

  const rawSignature =
    'accessKey=' + MOMO_ACCESS_KEY +
    '&amount=' + amount +
    '&extraData=' + extraData +
    '&ipnUrl=' + ipnUrl +
    '&orderId=' + orderId +
    '&orderInfo=' + orderInfo +
    '&partnerCode=' + MOMO_PARTNER_CODE +
    '&redirectUrl=' + redirectUrl +
    '&requestId=' + requestId +
    '&requestType=' + requestType;

  const signature = crypto.createHmac('sha256', MOMO_SECRET_KEY)
    .update(rawSignature).digest('hex');

  const response = await axios.post(MOMO_ENDPOINT, {
    partnerCode: MOMO_PARTNER_CODE,
    accessKey: MOMO_ACCESS_KEY,
    requestId,
    amount,
    orderId,
    orderInfo,
    redirectUrl,
    ipnUrl,
    extraData,
    requestType,
    signature,
    lang
  });

  return {
    payUrl: response.data.payUrl,
    requestId,
    orderId,
    resultCode: response.data.resultCode,
    message: response.data.message
  };
});

/**
 * HTTP endpoint nhận IPN từ MoMo (server-to-server) — ghi log trạng thái thanh toán.
 */
exports.momoIpn = functions.region(REGION).https.onRequest(async (req, res) => {
  try {
    const db = admin.firestore();
    await db.collection('payment_callbacks').add({
      provider: 'momo',
      body: req.body,
      receivedAt: admin.firestore.FieldValue.serverTimestamp()
    });
    res.status(200).json({ message: 'OK' });
  } catch (e) {
    console.error('momoIpn error', e);
    res.status(500).json({ message: 'ERROR' });
  }
});

// ===== ZaloPay (Gateway) =====
const ZALOPAY_ENDPOINT = 'https://sb-openapi.zalopay.vn/v2/create'; // sandbox
const ZALOPAY_APP_ID = functions.config().payment?.zalopay_app_id || 'YOUR_APP_ID';
const ZALOPAY_KEY1 = functions.config().payment?.zalopay_key1 || 'YOUR_KEY1';
const ZALOPAY_KEY2 = functions.config().payment?.zalopay_key2 || 'YOUR_KEY2';

function genTransId() {
  const now = new Date();
  const yy = String(now.getFullYear()).slice(2);
  const mm = String(now.getMonth() + 1).padStart(2, '0');
  const dd = String(now.getDate()).padStart(2, '0');
  const hh = String(now.getHours()).padStart(2, '0');
  const min = String(now.getMinutes()).padStart(2, '0');
  const ss = String(now.getSeconds()).padStart(2, '0');
  const rand = String(Math.floor(Math.random() * 1000000)).padStart(6, '0');
  return `${yy}${mm}${dd}_${hh}${min}${ss}${rand}`;
}

/**
 * data: { amount, orderId, description, redirectUrl? }
 * Trả về: { orderUrl, appTransId, orderId, returnCode }
 */
exports.zalopaySign = functions.region(REGION).https.onCall(async (data) => {
  const { amount, orderId, description } = data;
  const appTransId = genTransId();
  const appUser = 'user_' + orderId.slice(-8);
  const appTime = Date.now();
  const embedData = JSON.stringify({ orderId });
  const items = JSON.stringify([{ orderId, description }]);
  const callbackUrl = `https://${REGION}-ai-shopping-assistant-1bde2.cloudfunctions.net/zalopayCallback`;

  const dataStr =
    ZALOPAY_APP_ID + '|' + appTransId + '|' + appUser + '|' + appTime +
    '|' + amount + '|' + description + '|' + embedData + '|' + items;

  const mac = crypto.createHmac('sha256', ZALOPAY_KEY1)
    .update(dataStr).digest('hex');

  const response = await axios.post(ZALOPAY_ENDPOINT, {
    app_id: ZALOPAY_APP_ID,
    app_trans_id: appTransId,
    app_user: appUser,
    app_time: appTime,
    amount,
    description,
    embed_data: embedData,
    item: items,
    mac,
    callback_url: callbackUrl
  });

  return {
    orderUrl: response.data.order_url,
    appTransId,
    orderId,
    returnCode: response.data.return_code,
    returnMessage: response.data.return_message
  };
});

/**
 * HTTP endpoint nhận callback từ ZaloPay (server-to-server) — xác minh mac bằng key2.
 */
exports.zalopayCallback = functions.region(REGION).https.onRequest(async (req, res) => {
  try {
    const { data, mac } = req.body || {};
    const expectedMac = crypto.createHmac('sha256', ZALOPAY_KEY2)
      .update(String(data)).digest('hex');
    if (expectedMac === mac) {
      await admin.firestore().collection('payment_callbacks').add({
        provider: 'zalopay',
        data,
        mac,
        valid: true,
        receivedAt: admin.firestore.FieldValue.serverTimestamp()
      });
      res.status(200).json({ return_code: 1, return_message: 'OK' });
    } else {
      res.status(200).json({ return_code: 0, return_message: 'Invalid mac' });
    }
  } catch (e) {
    console.error('zalopayCallback error', e);
    res.status(500).json({ return_code: 0, return_message: 'ERROR' });
  }
});

/**
 * Xác minh callback trên app (khi app nhận deep link kèm data+mac).
 * data: { data, mac }
 * Trả về: { valid }
 */
exports.zalopayVerify = functions.region(REGION).https.onCall(async (data) => {
  const { data: responseData, mac } = data;
  const expectedMac = crypto.createHmac('sha256', ZALOPAY_KEY2)
    .update(String(responseData)).digest('hex');
  return { valid: expectedMac === mac };
});
