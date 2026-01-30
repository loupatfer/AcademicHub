/**
 * Ratings API service
 */
import { useApiService } from "./api";

export function useRatingsService() {
  const api = useApiService();

  /**
   * Get user's rating for a publication
   */
  async function getRating(publicationId) {
    return api.get(`/publications/${publicationId}/rating`);
  }

  /**
   * Add or update rating for a publication
   * @param {number} publicationId
   * @param {number} value - Rating value (1-5)
   */
  async function setRating(publicationId, value) {
    return api.put(`/publications/${publicationId}/rating`, { value });
  }

  /**
   * Delete user's rating for a publication
   */
  async function deleteRating(publicationId) {
    return api.del(`/publications/${publicationId}/rating`);
  }

  return {
    getRating,
    setRating,
    deleteRating,
  };
}
