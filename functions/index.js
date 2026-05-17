/* eslint-disable max-len */

const {initializeApp} = require("firebase-admin/app");
const {getMessaging} = require("firebase-admin/messaging");
const {onValueCreated} = require("firebase-functions/database");

initializeApp();

exports.sendNotificationToAdmin = onValueCreated(
    "/OrderDetails/{orderId}",
    async (event) => {
      const snapshot = event.data;
      const order = snapshot.val();

      if (!order) return null;

      const payload = {
        notification: {
          title: "🧵 New Order",
          body: `Order from ${order.name || "a user"} received.`,
        },
        topic: "admin",
      };

      try {
        const res = await getMessaging().send(payload);
        console.log("Sent:", res);
      } catch (err) {
        console.error("Error sending notification:", err);
      }

      return null;
    },
);
