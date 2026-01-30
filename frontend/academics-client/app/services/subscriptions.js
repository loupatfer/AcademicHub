/**
 * Subscriptions API service
 */
import { useApiService } from "./api";

export function useSubscriptionsService() {
  const api = useApiService();

  /**
   * Get user's tag subscriptions
   */
  async function getSubscriptions() {
    return api.get("/subscriptions");
  }

  /**
   * Subscribe to a tag
   */
  async function subscribe(tagId) {
    return api.post("/subscriptions", { id: tagId });
  }

  /**
   * Unsubscribe from a tag
   */
  async function unsubscribe(tagId) {
    return api.del(`/subscriptions/${tagId}`);
  }

  /**
   * Check if user is subscribed to a tag
   */
  async function isSubscribed(tagId) {
    try {
      const subscriptions = await getSubscriptions();
      return subscriptions.some((sub) => sub.id === tagId);
    } catch {
      return false;
    }
  }

  return {
    getSubscriptions,
    subscribe,
    unsubscribe,
    isSubscribed,
  };
}
