/**
 * Publications API service
 */
import { useApiService } from "./api";

export function usePublicationsService() {
  const api = useApiService();

  /**
   * Get publications with filters and pagination
   * @param {object} params - Query parameters
   * @param {string[]} params.tag - Filter by tags
   * @param {string} params.author - Filter by author username
   * @param {string} params.title - Filter by title
   * @param {boolean} params.mine - Show only user's publications
   * @param {string} params.sort_by - Sort field (filename, createdAt, averageRating)
   * @param {string} params.order - Sort order (asc, desc)
   * @param {number} params.page - Page number (0-indexed)
   * @param {number} params.size - Page size
   * @param {string} params.scientificArea
   * @returns {Promise<{data: array, page: number, size: number, totalOfPublicationsAvailable: number, totalPages: number}>}
   */
  async function getPublications(params = {}) {
    // Handle tag array
    const queryParams = { ...params };
    if (Array.isArray(queryParams.tag)) {
      // Build query string manually for array params
      const otherParams = { ...queryParams };
      delete otherParams.tag;

      const queryString = new URLSearchParams(
        Object.entries(otherParams).filter(
          ([_, v]) => v !== undefined && v !== null && v !== "",
        ),
      );

      queryParams.tag.forEach((t) => queryString.append("tag", t));

      return api.request(`/publications?${queryString.toString()}`, {
        method: "GET",
      });
    }

    return api.get("/publications", queryParams);
  }

  /**
   * Get a single publication by ID
   */
  async function getPublication(id) {
    return api.get(`/publications/${id}`);
  }

  /**
   * Upload a new publication
   * @param {File} file - The file to upload
   * @param {string[]} tags - Optional tag IDs to associate
   * @param {boolean} confidential - Whether the publication is confidential
   * @param {string} title - Optional title for the publication
   * @param {string[]} coAuthors - Optional array of co-author usernames
   */
  async function uploadPublication(
    file,
    tags = [],
    confidential = false,
    title = "",
    coAuthors = [],
  ) {
    return api.upload("/publications/upload", file, {
      tags,
      confidential,
      title,
      coAuthors,
    });
  }

  /**
   * Download a publication file
   */
  async function downloadPublication(id, filename) {
    return api.download(`/publications/download/${id}`, filename);
  }

  /**
   * Update publication visibility
   */
  async function setVisibility(id, visible) {
    return api.patch(`/publications/${id}/visibility`, { visible });
  }

  /**
   * Enable/disable comments on publication
   */
  async function setCommentsDisabled(id, disable) {
    return api.patch(`/publications/${id}/disable`, { disable });
  }

  /**
   * Update publication confidentiality
   * Confidential publications are only visible to authenticated users
   */
  async function setConfidential(id, confidential) {
    return api.patch(`/publications/${id}/confidential`, { confidential });
  }

  /**
   * Get publication tags
   */
  async function getTags(publicationId) {
    return api.get(`/publications/${publicationId}/tags`);
  }

  /**
   * Add tag to publication
   */
  async function addTag(publicationId, tagId) {
    return api.post(`/publications/${publicationId}/tags`, { id: tagId });
  }

  /**
   * Remove tag from publication
   */
  async function removeTag(publicationId, tagId) {
    return api.del(`/publications/${publicationId}/tags/${tagId}`);
  }

  // ===== AI Summary =====

  /**
   * Get AI summary status for a publication
   * @param {number} publicationId
   * @returns {Promise<{status: string, summary: string|null}>}
   */
  async function getAISummaryStatus(publicationId) {
    return api.get(`/publications/${publicationId}/ai/summary`);
  }

  /**
   * Request AI summary generation for a publication
   * @param {number} publicationId
   * @returns {Promise<{status: string}>}
   */
  async function generateAISummary(publicationId) {
    return api.post(`/publications/${publicationId}/ai/generate-summary`);
  }

  /**
   * Update/edit AI summary for a publication
   * @param {number} publicationId
   * @param {string} summary - The new summary text
   * @returns {Promise<Publication>}
   */
  async function updateAISummary(publicationId, summary) {
    return api.patch(`/publications/${publicationId}/summary`, { summary });
  }

  // ===== Authors (Collaborators) =====

  /**
   * Get all authors of a publication
   * @param {number} publicationId
   * @returns {Promise<{authors: Array<{username: string, name: string}>, originalUploader: string}>}
   */
  async function getAuthors(publicationId) {
    return api.get(`/publications/${publicationId}/authors`);
  }

  /**
   * Add a co-author to a publication
   * @param {number} publicationId
   * @param {string} username - Username of the user to add as author
   * @returns {Promise<Publication>}
   */
  async function addAuthor(publicationId, username) {
    return api.post(`/publications/${publicationId}/authors`, { username });
  }

  /**
   * Remove an author from a publication
   * @param {number} publicationId
   * @param {string} username - Username of the author to remove
   * @returns {Promise<Publication>}
   */
  async function removeAuthor(publicationId, username) {
    return api.del(`/publications/${publicationId}/authors/${username}`);
  }

  /**
   * Get publication activity history/logs
   * @param {number} publicationId
   * @param {object} params - Optional query parameters
   * @param {string} params.user - Filter by username
   * @param {string} params.action - Filter by action type
   * @param {number} params.page - Page number (0-indexed)
   * @param {number} params.size - Page size
   * @returns {Promise<{data: array, page: number, size: number, total: number, totalPages: number}>}
   */
  async function getPublicationHistory(publicationId, params = {}) {
    return api.get(`/publications/${publicationId}/history`, params);
  }

  /**
   * Update publication title
   * @param {number} publicationId
   * @param {string} title - New title
   * @returns {Promise<Publication>}
   */
  async function updateTitle(publicationId, title) {
    return api.put(`/publications/${publicationId}`, { title });
  }

  return {
    getPublications,
    getPublication,
    uploadPublication,
    downloadPublication,
    setVisibility,
    setConfidential,
    setCommentsDisabled,
    getTags,
    addTag,
    removeTag,
    // AI Summary
    getAISummaryStatus,
    generateAISummary,
    updateAISummary,
    // Authors
    getAuthors,
    addAuthor,
    removeAuthor,
    // History & Title
    getPublicationHistory,
    updateTitle,
  };
}
