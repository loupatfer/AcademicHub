import { defineStore } from "pinia";

export const useAuthStore = defineStore("authStore", () => {
  // State - Using cookies for SSR compatibility (server can read cookies)
  const tokenCookie = useCookie("auth_token", {
    maxAge: 60 * 60 * 24 * 7, // 1 week
    sameSite: "lax",
  });

  const userCookie = useCookie("auth_user", {
    maxAge: 60 * 60 * 24 * 7, // 1 week
    sameSite: "lax",
  });

  // Reactive refs that sync with cookies
  const token = computed({
    get: () => tokenCookie.value,
    set: (val) => {
      tokenCookie.value = val;
    },
  });

  const user = computed({
    get: () => userCookie.value,
    set: (val) => {
      userCookie.value = val;
    },
  });

  // Always initialized with cookies
  const isInitialized = ref(true);

  // Getters
  const isAuthenticated = computed(() => !!token.value);

  const isCollaborator = computed(() => {
    return (
      !!user.value &&
      ["Collaborator", "Responsible", "Administrator"].includes(user.value.role)
    );
  });

  const isResponsible = computed(() => {
    return (
      !!user.value && ["Responsible", "Administrator"].includes(user.value.role)
    );
  });

  const isAdmin = computed(() => {
    return !!user.value && user.value.role === "Administrator";
  });

  const userRole = computed(() => user.value?.role || null);
  const username = computed(() => user.value?.username || null);
  const displayName = computed(
    () => user.value?.name || user.value?.username || "User",
  );

  // Actions
  function setAuth(newToken, newUser) {
    tokenCookie.value = newToken;
    userCookie.value = newUser;
  }

  function setToken(newToken) {
    tokenCookie.value = newToken;
  }

  function setUser(newUser) {
    userCookie.value = newUser;
  }

  function logout() {
    tokenCookie.value = null;
    userCookie.value = null;
  }

  // No-op for backwards compatibility, cookies auto-initialize
  function initialize() {
    // Cookies are already available on both server and client
  }

  // Check if user has a specific role or higher
  function hasRole(role) {
    if (!user.value) return false;

    const roleHierarchy = ["Collaborator", "Responsible", "Administrator"];
    const userRoleIndex = roleHierarchy.indexOf(user.value.role);
    const requiredRoleIndex = roleHierarchy.indexOf(role);

    return userRoleIndex >= requiredRoleIndex;
  }

  // Check if token is likely expired (basic check)
  function isTokenExpired() {
    if (!token.value) return true;

    try {
      // JWT tokens have 3 parts separated by dots
      const parts = token.value.split(".");
      if (parts.length !== 3) return true;

      // Decode the payload (second part)
      const payload = JSON.parse(atob(parts[1]));

      // Check exp claim
      if (payload.exp) {
        const expirationTime = payload.exp * 1000; // Convert to milliseconds
        return Date.now() >= expirationTime;
      }

      return false;
    } catch (e) {
      console.error("Failed to check token expiration:", e);
      return true;
    }
  }

  return {
    // State
    token,
    user,
    isInitialized,

    // Getters
    isAuthenticated,
    isCollaborator,
    isResponsible,
    isAdmin,
    userRole,
    username,
    displayName,

    // Actions
    setAuth,
    setToken,
    setUser,
    logout,
    initialize,
    hasRole,
    isTokenExpired,
  };
});
